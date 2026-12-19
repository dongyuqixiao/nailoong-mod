package com.yuqixiaodong.nailong.network;

import com.yuqixiaodong.nailong.Nailoong;
import com.yuqixiaodong.nailong.accessory.AccessoryManager;
import com.yuqixiaodong.nailong.attachment.AccessoryData;
import com.yuqixiaodong.nailong.attachment.AssimilationData;
import com.yuqixiaodong.nailong.attachment.ModAttachments;
import com.yuqixiaodong.nailong.boss.SigmaArenaManager;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;

/**
 * Sigma 试炼相关通用网络包：专属饰品同步、Z 键借命过载、饰品栏切页、2D 流式 BGM（支持卡点 restart）、以及实机运镜同步。
 */
@SuppressWarnings("UnstableApiUsage")
public final class SigmaNetworking {
	private SigmaNetworking() {
	}

	public static void registerCommon() {
		PayloadTypeRegistry.playS2C().register(SigmaBgmPayload.ID, SigmaBgmPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(SigmaCutscenePayload.ID, SigmaCutscenePayload.CODEC);
		PayloadTypeRegistry.playS2C().register(AccessorySyncS2CPayload.ID, AccessorySyncS2CPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(TriggerOverloadC2SPayload.ID, TriggerOverloadC2SPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(OpenAccessoryScreenC2SPayload.ID, OpenAccessoryScreenC2SPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(SkipCutsceneC2SPayload.ID, SkipCutsceneC2SPayload.CODEC);

		ServerPlayNetworking.registerGlobalReceiver(TriggerOverloadC2SPayload.ID, (payload, context) ->
			context.server().execute(() -> AccessoryManager.tryActivateOverload(context.player()))
		);
		ServerPlayNetworking.registerGlobalReceiver(OpenAccessoryScreenC2SPayload.ID, (payload, context) ->
			context.server().execute(() -> AccessoryManager.openAccessoryScreen(context.player()))
		);
		ServerPlayNetworking.registerGlobalReceiver(SkipCutsceneC2SPayload.ID, (payload, context) ->
			context.server().execute(() -> SigmaArenaManager.handleSkipCutscene(context.player()))
		);
	}

	public static void sendSigmaBgm(ServerPlayerEntity player, boolean active, boolean fadeOut) {
		sendSigmaBgm(player, active, fadeOut, false);
	}

	public static void sendSigmaBgm(ServerPlayerEntity player, boolean active, boolean fadeOut, boolean restart) {
		if (player != null) {
			ServerPlayNetworking.send(player, new SigmaBgmPayload(active, fadeOut, restart));
		}
	}

	public static void sendSigmaCutscene(
		ServerPlayerEntity player,
		boolean active,
		boolean firstEncounter,
		int bossEntityId,
		double bossX,
		double bossY,
		double bossZ,
		double playerX,
		double playerY,
		double playerZ,
		float bossYaw,
		float playerYaw
	) {
		if (player != null) {
			ServerPlayNetworking.send(
				player,
				new SigmaCutscenePayload(active, firstEncounter, bossEntityId, bossX, bossY, bossZ, playerX, playerY, playerZ, bossYaw, playerYaw)
			);
		}
	}

	public static void syncAccessory(ServerPlayerEntity player) {
		if (player == null) {
			return;
		}
		AccessoryData accessory = player.getAttachedOrCreate(ModAttachments.ACCESSORY_DATA);
		AssimilationData assimilation = player.getAttachedOrCreate(ModAttachments.ASSIMILATION_DATA);
		ServerPlayNetworking.send(
			player,
			new AccessorySyncS2CPayload(
				accessory.getSlot(0),
				accessory.overloadTicks(),
				accessory.overloadCooldownTicks(),
				assimilation.assimilationTicks()
			)
		);
	}

	public record SigmaBgmPayload(boolean active, boolean fadeOut, boolean restart) implements CustomPayload {
		public static final Id<SigmaBgmPayload> ID = new Id<>(Nailoong.id("sigma_bgm"));
		public static final PacketCodec<RegistryByteBuf, SigmaBgmPayload> CODEC = PacketCodec.tuple(
			PacketCodecs.BOOL, SigmaBgmPayload::active,
			PacketCodecs.BOOL, SigmaBgmPayload::fadeOut,
			PacketCodecs.BOOL, SigmaBgmPayload::restart,
			SigmaBgmPayload::new
		);

		@Override
		public Id<? extends CustomPayload> getId() {
			return ID;
		}
	}

	public record SigmaCutscenePayload(
		boolean active,
		boolean firstEncounter,
		int bossEntityId,
		double bossX,
		double bossY,
		double bossZ,
		double playerX,
		double playerY,
		double playerZ,
		float bossYaw,
		float playerYaw
	) implements CustomPayload {
		public static final Id<SigmaCutscenePayload> ID = new Id<>(Nailoong.id("sigma_cutscene"));
		public static final PacketCodec<RegistryByteBuf, SigmaCutscenePayload> CODEC = new PacketCodec<>() {
			@Override
			public SigmaCutscenePayload decode(RegistryByteBuf buf) {
				return new SigmaCutscenePayload(
					buf.readBoolean(),
					buf.readBoolean(),
					buf.readVarInt(),
					buf.readDouble(),
					buf.readDouble(),
					buf.readDouble(),
					buf.readDouble(),
					buf.readDouble(),
					buf.readDouble(),
					buf.readFloat(),
					buf.readFloat()
				);
			}

			@Override
			public void encode(RegistryByteBuf buf, SigmaCutscenePayload v) {
				buf.writeBoolean(v.active());
				buf.writeBoolean(v.firstEncounter());
				buf.writeVarInt(v.bossEntityId());
				buf.writeDouble(v.bossX());
				buf.writeDouble(v.bossY());
				buf.writeDouble(v.bossZ());
				buf.writeDouble(v.playerX());
				buf.writeDouble(v.playerY());
				buf.writeDouble(v.playerZ());
				buf.writeFloat(v.bossYaw());
				buf.writeFloat(v.playerYaw());
			}
		};

		@Override
		public Id<? extends CustomPayload> getId() {
			return ID;
		}
	}

	public record AccessorySyncS2CPayload(
		ItemStack slot0,
		int overloadTicks,
		int overloadCooldownTicks,
		int assimilationTicks
	) implements CustomPayload {
		public static final Id<AccessorySyncS2CPayload> ID = new Id<>(Nailoong.id("accessory_sync"));
		public static final PacketCodec<RegistryByteBuf, AccessorySyncS2CPayload> CODEC = PacketCodec.tuple(
			ItemStack.OPTIONAL_PACKET_CODEC, AccessorySyncS2CPayload::slot0,
			PacketCodecs.VAR_INT, AccessorySyncS2CPayload::overloadTicks,
			PacketCodecs.VAR_INT, AccessorySyncS2CPayload::overloadCooldownTicks,
			PacketCodecs.VAR_INT, AccessorySyncS2CPayload::assimilationTicks,
			AccessorySyncS2CPayload::new
		);

		@Override
		public Id<? extends CustomPayload> getId() {
			return ID;
		}
	}

	public record TriggerOverloadC2SPayload() implements CustomPayload {
		public static final Id<TriggerOverloadC2SPayload> ID = new Id<>(Nailoong.id("trigger_overload"));
		public static final PacketCodec<RegistryByteBuf, TriggerOverloadC2SPayload> CODEC =
			PacketCodec.unit(new TriggerOverloadC2SPayload());

		@Override
		public Id<? extends CustomPayload> getId() {
			return ID;
		}
	}

	public record OpenAccessoryScreenC2SPayload() implements CustomPayload {
		public static final Id<OpenAccessoryScreenC2SPayload> ID = new Id<>(Nailoong.id("open_accessory_screen"));
		public static final PacketCodec<RegistryByteBuf, OpenAccessoryScreenC2SPayload> CODEC =
			PacketCodec.unit(new OpenAccessoryScreenC2SPayload());

		@Override
		public Id<? extends CustomPayload> getId() {
			return ID;
		}
	}

	public record SkipCutsceneC2SPayload() implements CustomPayload {
		public static final Id<SkipCutsceneC2SPayload> ID = new Id<>(Nailoong.id("skip_cutscene"));
		public static final PacketCodec<RegistryByteBuf, SkipCutsceneC2SPayload> CODEC =
			PacketCodec.unit(new SkipCutsceneC2SPayload());

		@Override
		public Id<? extends CustomPayload> getId() {
			return ID;
		}
	}
}
