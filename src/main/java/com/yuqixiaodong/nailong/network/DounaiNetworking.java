package com.yuqixiaodong.nailong.network;

import com.yuqixiaodong.nailong.Nailoong;
import com.yuqixiaodong.nailong.entity.DounaiEntity;
import com.yuqixiaodong.nailong.item.ModItems;
import com.yuqixiaodong.nailong.screen.DounaiTradeScreenHandler;
import com.yuqixiaodong.nailong.sound.ModSounds;
import com.yuqixiaodong.nailong.trade.DounaiTradeOffer;
import com.yuqixiaodong.nailong.trade.DounaiTradeOffers;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.network.packet.s2c.play.StopSoundS2CPacket;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;

/**
 * Common C2S/S2C networking for Dounai's fixed trade stall and gamble mechanic.
 */
public final class DounaiNetworking {
	public static final int FEEDBACK_NONE = 0;
	public static final int FEEDBACK_TRADE_SUCCESS = 1;
	public static final int FEEDBACK_TRADE_FREE_CLAIMED = 2;
	public static final int FEEDBACK_FAKE_GAG = 3;
	public static final int FEEDBACK_GAMBLE_WIN = 4;
	public static final int FEEDBACK_GAMBLE_LOSE = 5;
	public static final int FEEDBACK_LEVEL_UP = 6;
	public static final int FEEDBACK_INSUFFICIENT_ITEMS = 7;
	public static final int FEEDBACK_NO_GAMBLE_ITEM = 8;
	public static final int FEEDBACK_LOCKED = 9;
	public static final int FEEDBACK_COMING_SOON = 10;
	public static final int FEEDBACK_ALREADY_FREE = 11;
	public static final int FEEDBACK_NOT_GAMBLEABLE = 12;

	private DounaiNetworking() {
	}

	public static void registerCommon() {
		PayloadTypeRegistry.playC2S().register(SelectTradeC2SPayload.ID, SelectTradeC2SPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(ExecuteTradeC2SPayload.ID, ExecuteTradeC2SPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(GambleTradeC2SPayload.ID, GambleTradeC2SPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(DounaiSyncStateS2CPayload.ID, DounaiSyncStateS2CPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(RaidBgmPayload.ID, RaidBgmPayload.CODEC);

		ServerPlayNetworking.registerGlobalReceiver(SelectTradeC2SPayload.ID, (payload, context) ->
			context.server().execute(() -> handleSelect(context.player(), payload.syncId(), payload.tradeIndex()))
		);
		ServerPlayNetworking.registerGlobalReceiver(ExecuteTradeC2SPayload.ID, (payload, context) ->
			context.server().execute(() -> handleExecute(context.player(), payload.syncId(), payload.tradeIndex()))
		);
		ServerPlayNetworking.registerGlobalReceiver(GambleTradeC2SPayload.ID, (payload, context) ->
			context.server().execute(() -> handleGamble(context.player(), payload.syncId(), payload.tradeIndex()))
		);
	}

	private static void handleSelect(ServerPlayerEntity player, int syncId, int tradeIndex) {
		DounaiTradeScreenHandler handler = validateActiveHandler(player, syncId);
		if (handler == null || DounaiTradeOffers.getOffer(tradeIndex) == null) {
			return;
		}
		handler.setSelectedOfferIndex(tradeIndex);
	}

	private static void handleExecute(ServerPlayerEntity player, int syncId, int tradeIndex) {
		DounaiTradeScreenHandler handler = validateActiveHandler(player, syncId);
		if (handler == null) {
			return;
		}
		DounaiEntity dounai = handler.getDounai();
		DounaiTradeOffer offer = DounaiTradeOffers.getOffer(tradeIndex);
		if (dounai == null || offer == null || !(dounai.getWorld() instanceof ServerWorld serverWorld)) {
			return;
		}

		handler.setSelectedOfferIndex(tradeIndex);

		if (offer.unlockLevel() > dounai.getDounaiLevel()) {
			syncToPlayer(player, handler, dounai, FEEDBACK_LOCKED, tradeIndex);
			return;
		}
		if (offer.isComingSoon()) {
			syncToPlayer(player, handler, dounai, FEEDBACK_COMING_SOON, tradeIndex);
			return;
		}

		PlayerInventory inv = player.getInventory();

		if (offer.isFakeGag()) {
			ItemStack costA = offer.createCostA();
			if (costA.isEmpty() || countItem(inv, costA.getItem()) < 1) {
				syncToPlayer(player, handler, dounai, FEEDBACK_INSUFFICIENT_ITEMS, tradeIndex);
				return;
			}
			// Consume strictly 1 Nai Block regardless of Shift/repeat clicks, grant nothing & 0 XP.
			consumeItem(inv, costA.getItem(), 1);
			inv.markDirty();
			handler.sendContentUpdates();

			dounai.triggerCheekyAction(40);
			StopSoundS2CPacket stopPacket = new StopSoundS2CPacket(ModSounds.DOUNAI_JOKE.getId(), SoundCategory.NEUTRAL);
			for (ServerPlayerEntity listener : serverWorld.getPlayers(p -> p.squaredDistanceTo(dounai) <= 48.0 * 48.0)) {
				listener.networkHandler.sendPacket(stopPacket);
			}
			serverWorld.playSound(
				null,
				dounai.getX(),
				dounai.getY(),
				dounai.getZ(),
				ModSounds.DOUNAI_JOKE,
				SoundCategory.NEUTRAL,
				1.0f,
				1.0f
			);
			syncToPlayer(player, handler, dounai, FEEDBACK_FAKE_GAG, tradeIndex);
			return;
		}

		boolean isFree = dounai.isTradeFree(tradeIndex);
		ItemStack costA = offer.createCostA();
		ItemStack costB = offer.createCostB();

		if (!isFree) {
			if (!hasMaterials(inv, costA, costB)) {
				syncToPlayer(player, handler, dounai, FEEDBACK_INSUFFICIENT_ITEMS, tradeIndex);
				return;
			}
			if (!costA.isEmpty()) {
				consumeItem(inv, costA.getItem(), costA.getCount());
			}
			if (!costB.isEmpty()) {
				consumeItem(inv, costB.getItem(), costB.getCount());
			}
		} else {
			dounai.clearTradeFree(tradeIndex);
		}

		ItemStack output = offer.createOutput();
		if (!output.isEmpty() && !inv.insertStack(output) && !output.isEmpty()) {
			player.dropItem(output, false);
		}
		inv.markDirty();
		handler.sendContentUpdates();

		boolean leveledUp = dounai.addTradeXp(offer.xpReward());
		dounai.triggerHappyAction(25);
		if (leveledUp) {
			serverWorld.playSound(
				null,
				dounai.getX(),
				dounai.getY(),
				dounai.getZ(),
				SoundEvents.ENTITY_PLAYER_LEVELUP,
				SoundCategory.NEUTRAL,
				0.9f,
				1.15f
			);
			serverWorld.spawnParticles(ParticleTypes.HAPPY_VILLAGER, dounai.getX(), dounai.getBodyY(0.7), dounai.getZ(), 16, 0.45, 0.5, 0.45, 0.05);
		} else {
			serverWorld.playSound(
				null,
				dounai.getX(),
				dounai.getY(),
				dounai.getZ(),
				SoundEvents.ENTITY_VILLAGER_YES,
				SoundCategory.NEUTRAL,
				0.9f,
				1.05f
			);
		}

		int feedback = leveledUp
			? FEEDBACK_LEVEL_UP
			: (isFree ? FEEDBACK_TRADE_FREE_CLAIMED : FEEDBACK_TRADE_SUCCESS);
		syncToPlayer(player, handler, dounai, feedback, tradeIndex);
	}

	private static void handleGamble(ServerPlayerEntity player, int syncId, int tradeIndex) {
		DounaiTradeScreenHandler handler = validateActiveHandler(player, syncId);
		if (handler == null) {
			return;
		}
		DounaiEntity dounai = handler.getDounai();
		DounaiTradeOffer offer = DounaiTradeOffers.getOffer(tradeIndex);
		if (dounai == null || offer == null || !(dounai.getWorld() instanceof ServerWorld serverWorld)) {
			return;
		}

		handler.setSelectedOfferIndex(tradeIndex);

		if (offer.unlockLevel() > dounai.getDounaiLevel()) {
			syncToPlayer(player, handler, dounai, FEEDBACK_LOCKED, tradeIndex);
			return;
		}
		if (offer.isComingSoon()) {
			syncToPlayer(player, handler, dounai, FEEDBACK_COMING_SOON, tradeIndex);
			return;
		}
		if (!offer.isGambleable()) {
			syncToPlayer(player, handler, dounai, FEEDBACK_NOT_GAMBLEABLE, tradeIndex);
			return;
		}
		if (dounai.isTradeFree(tradeIndex)) {
			syncToPlayer(player, handler, dounai, FEEDBACK_ALREADY_FREE, tradeIndex);
			return;
		}

		PlayerInventory inv = player.getInventory();
		if (countItem(inv, ModItems.LETS_GAMBLE) < 1) {
			syncToPlayer(player, handler, dounai, FEEDBACK_NO_GAMBLE_ITEM, tradeIndex);
			return;
		}

		consumeItem(inv, ModItems.LETS_GAMBLE, 1);
		inv.markDirty();
		handler.sendContentUpdates();

		StopSoundS2CPacket stopWin = new StopSoundS2CPacket(ModSounds.DOUNAI_GAMBLE_WIN.getId(), SoundCategory.NEUTRAL);
		StopSoundS2CPacket stopLose = new StopSoundS2CPacket(ModSounds.DOUNAI_GAMBLE_LOSE.getId(), SoundCategory.NEUTRAL);
		for (ServerPlayerEntity listener : serverWorld.getPlayers(p -> p.squaredDistanceTo(dounai) <= 48.0 * 48.0)) {
			listener.networkHandler.sendPacket(stopWin);
			listener.networkHandler.sendPacket(stopLose);
		}

		boolean won = dounai.getRandom().nextInt(100) < offer.gambleChancePercent();
		if (won) {
			dounai.setTradeFree(tradeIndex);
			dounai.triggerHappyAction(30);
			serverWorld.playSound(
				null,
				dounai.getX(),
				dounai.getY(),
				dounai.getZ(),
				ModSounds.DOUNAI_GAMBLE_WIN,
				SoundCategory.NEUTRAL,
				1.0f,
				1.0f
			);
			serverWorld.spawnParticles(ParticleTypes.HAPPY_VILLAGER, dounai.getX(), dounai.getBodyY(0.75), dounai.getZ(), 18, 0.5, 0.45, 0.5, 0.06);
			serverWorld.spawnParticles(ParticleTypes.END_ROD, dounai.getX(), dounai.getBodyY(0.75), dounai.getZ(), 10, 0.4, 0.4, 0.4, 0.04);
			syncToPlayer(player, handler, dounai, FEEDBACK_GAMBLE_WIN, tradeIndex);
		} else {
			dounai.triggerCheekyAction(25);
			serverWorld.playSound(
				null,
				dounai.getX(),
				dounai.getY(),
				dounai.getZ(),
				ModSounds.DOUNAI_GAMBLE_LOSE,
				SoundCategory.NEUTRAL,
				1.0f,
				1.0f
			);
			syncToPlayer(player, handler, dounai, FEEDBACK_GAMBLE_LOSE, tradeIndex);
		}
	}

	private static DounaiTradeScreenHandler validateActiveHandler(ServerPlayerEntity player, int syncId) {
		if (!(player.currentScreenHandler instanceof DounaiTradeScreenHandler handler)) {
			return null;
		}
		if (handler.syncId != syncId || !handler.canUse(player)) {
			return null;
		}
		DounaiEntity dounai = handler.getDounai();
		if (dounai == null || dounai.getCustomer() != player) {
			return null;
		}
		return handler;
	}

	private static boolean hasMaterials(PlayerInventory inv, ItemStack costA, ItemStack costB) {
		if (!costA.isEmpty() && countItem(inv, costA.getItem()) < costA.getCount()) {
			return false;
		}
		if (!costB.isEmpty() && countItem(inv, costB.getItem()) < costB.getCount()) {
			return false;
		}
		return true;
	}

	private static int countItem(PlayerInventory inv, Item item) {
		int total = 0;
		for (int i = 0; i < inv.size(); i++) {
			ItemStack stack = inv.getStack(i);
			if (!stack.isEmpty() && stack.isOf(item)) {
				total += stack.getCount();
			}
		}
		return total;
	}

	private static void consumeItem(PlayerInventory inv, Item item, int amount) {
		int remaining = amount;
		for (int i = 0; i < inv.size() && remaining > 0; i++) {
			ItemStack stack = inv.getStack(i);
			if (stack.isEmpty() || !stack.isOf(item)) {
				continue;
			}
			int take = Math.min(remaining, stack.getCount());
			stack.decrement(take);
			remaining -= take;
			if (stack.isEmpty()) {
				inv.setStack(i, ItemStack.EMPTY);
			}
		}
	}

	private static void syncToPlayer(
		ServerPlayerEntity player,
		DounaiTradeScreenHandler handler,
		DounaiEntity dounai,
		int feedbackCode,
		int tradeIndex
	) {
		handler.applySyncedState(
			dounai.getDounaiLevel(),
			dounai.getDounaiXp(),
			dounai.getFreeTradeMask(),
			feedbackCode,
			tradeIndex
		);
		ServerPlayNetworking.send(
			player,
			new DounaiSyncStateS2CPayload(
				handler.syncId,
				dounai.getDounaiLevel(),
				dounai.getDounaiXp(),
				dounai.getFreeTradeMask(),
				feedbackCode,
				tradeIndex
			)
		);
	}

	public record RaidBgmPayload(boolean active) implements CustomPayload {
		public static final Id<RaidBgmPayload> ID = new Id<>(Nailoong.id("raid_bgm"));
		public static final PacketCodec<RegistryByteBuf, RaidBgmPayload> CODEC = PacketCodec.tuple(
			PacketCodecs.BOOL, RaidBgmPayload::active,
			RaidBgmPayload::new
		);

		@Override
		public Id<? extends CustomPayload> getId() {
			return ID;
		}
	}

	public record SelectTradeC2SPayload(int syncId, int tradeIndex) implements CustomPayload {
		public static final Id<SelectTradeC2SPayload> ID = new Id<>(Nailoong.id("dounai_select_trade"));
		public static final PacketCodec<RegistryByteBuf, SelectTradeC2SPayload> CODEC = PacketCodec.tuple(
			PacketCodecs.VAR_INT, SelectTradeC2SPayload::syncId,
			PacketCodecs.VAR_INT, SelectTradeC2SPayload::tradeIndex,
			SelectTradeC2SPayload::new
		);

		@Override
		public Id<? extends CustomPayload> getId() {
			return ID;
		}
	}

	public record ExecuteTradeC2SPayload(int syncId, int tradeIndex) implements CustomPayload {
		public static final Id<ExecuteTradeC2SPayload> ID = new Id<>(Nailoong.id("dounai_execute_trade"));
		public static final PacketCodec<RegistryByteBuf, ExecuteTradeC2SPayload> CODEC = PacketCodec.tuple(
			PacketCodecs.VAR_INT, ExecuteTradeC2SPayload::syncId,
			PacketCodecs.VAR_INT, ExecuteTradeC2SPayload::tradeIndex,
			ExecuteTradeC2SPayload::new
		);

		@Override
		public Id<? extends CustomPayload> getId() {
			return ID;
		}
	}

	public record GambleTradeC2SPayload(int syncId, int tradeIndex) implements CustomPayload {
		public static final Id<GambleTradeC2SPayload> ID = new Id<>(Nailoong.id("dounai_gamble_trade"));
		public static final PacketCodec<RegistryByteBuf, GambleTradeC2SPayload> CODEC = PacketCodec.tuple(
			PacketCodecs.VAR_INT, GambleTradeC2SPayload::syncId,
			PacketCodecs.VAR_INT, GambleTradeC2SPayload::tradeIndex,
			GambleTradeC2SPayload::new
		);

		@Override
		public Id<? extends CustomPayload> getId() {
			return ID;
		}
	}

	public record DounaiSyncStateS2CPayload(
		int syncId,
		int level,
		int xp,
		int freeMask,
		int feedbackCode,
		int tradeIndex
	) implements CustomPayload {
		public static final Id<DounaiSyncStateS2CPayload> ID = new Id<>(Nailoong.id("dounai_sync_state"));
		public static final PacketCodec<RegistryByteBuf, DounaiSyncStateS2CPayload> CODEC = PacketCodec.tuple(
			PacketCodecs.VAR_INT, DounaiSyncStateS2CPayload::syncId,
			PacketCodecs.VAR_INT, DounaiSyncStateS2CPayload::level,
			PacketCodecs.VAR_INT, DounaiSyncStateS2CPayload::xp,
			PacketCodecs.VAR_INT, DounaiSyncStateS2CPayload::freeMask,
			PacketCodecs.VAR_INT, DounaiSyncStateS2CPayload::feedbackCode,
			PacketCodecs.VAR_INT, DounaiSyncStateS2CPayload::tradeIndex,
			DounaiSyncStateS2CPayload::new
		);

		@Override
		public Id<? extends CustomPayload> getId() {
			return ID;
		}
	}
}
