package com.yuqixiaodong.nailong.accessory;

import com.yuqixiaodong.nailong.Nailoong;
import com.yuqixiaodong.nailong.assimilation.NailoongAssimilationManager;
import com.yuqixiaodong.nailong.attachment.AccessoryData;
import com.yuqixiaodong.nailong.attachment.ModAttachments;
import com.yuqixiaodong.nailong.effect.ModStatusEffects;
import com.yuqixiaodong.nailong.item.ModItems;
import com.yuqixiaodong.nailong.item.NailoongAccessoryItem;
import com.yuqixiaodong.nailong.network.SigmaNetworking;
import com.yuqixiaodong.nailong.screen.AccessoryScreenHandler;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.GameRules;
import org.joml.Vector3f;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 零前置内置专属饰品位管理器：处理「蛋白结晶」0~4 层近战被动、Z 键「借命过载」6 秒爆发、
 * 无视冻结 +45 秒同化反噬、防提前脱卸逃课、死亡掉落与 S2C HUD 状态同步。
 */
@SuppressWarnings("UnstableApiUsage")
public final class AccessoryManager {
	public static final int OVERLOAD_DURATION_TICKS = 120;
	public static final int OVERLOAD_COOLDOWN_TICKS = 500;
	public static final int OVERLOAD_BACKLASH_TICKS = 900;
	public static final int OVERLOAD_MIN_ASSIMILATION_TICKS = 3 * NailoongAssimilationManager.TICKS_PER_STAGE;
	public static final float OVERLOAD_DAMAGE_MULTIPLIER = 1.25f;
	public static final float OVERLOAD_LIFESTEAL_BASE = 1.5f;

	private static final Identifier ATTACK_SPEED_MODIFIER_ID = Nailoong.id("protein_crystal_attack_speed");
	private static final Identifier OVERLOAD_KNOCKBACK_MODIFIER_ID = Nailoong.id("protein_crystal_overload_kb");

	private static final Map<UUID, SyncSnapshot> LAST_SYNCED = new ConcurrentHashMap<>();

	private record SyncSnapshot(ItemStack slot0, int overloadTicks, int cooldownTicks, int assimilationTicks) {
		boolean matches(ItemStack s, int ov, int cd, int assim) {
			return this.overloadTicks == ov
				&& this.cooldownTicks == cd
				&& this.assimilationTicks == assim
				&& ItemStack.areEqual(this.slot0, s);
		}
	}

	private AccessoryManager() {
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
				tickPlayer(player);
			}
		});

		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
			syncNow(handler.getPlayer())
		);

		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
			ServerPlayerEntity player = handler.getPlayer();
			removeAttributeModifiers(player);
			LAST_SYNCED.remove(player.getUuid());
		});

		ServerLifecycleEvents.SERVER_STOPPING.register(server -> LAST_SYNCED.clear());

		ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, origin, destination) ->
			syncNow(player)
		);

		ServerPlayerEvents.COPY_FROM.register((oldPlayer, newPlayer, alive) -> {
			AccessoryData oldData = oldPlayer.getAttachedOrCreate(ModAttachments.ACCESSORY_DATA);
			if (alive) {
				newPlayer.setAttached(ModAttachments.ACCESSORY_DATA, oldData);
			} else {
				boolean keepInventory = oldPlayer.getServerWorld().getGameRules().getBoolean(GameRules.KEEP_INVENTORY);
				AccessoryData next = keepInventory
					? oldData.withOverload(0, 0)
					: AccessoryData.EMPTY;
				newPlayer.setAttached(ModAttachments.ACCESSORY_DATA, next);
			}
		});

		ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) ->
			syncNow(newPlayer)
		);
	}

	public static ItemStack getEquippedAccessory(PlayerEntity player) {
		if (player == null) {
			return ItemStack.EMPTY;
		}
		return player.getAttachedOrCreate(ModAttachments.ACCESSORY_DATA).getSlot(0);
	}

	public static boolean isWearingProteinCrystal(PlayerEntity player) {
		return getEquippedAccessory(player).isOf(ModItems.PROTEIN_CRYSTAL);
	}

	public static boolean isOverloadActive(PlayerEntity player) {
		if (player == null) {
			return false;
		}
		AccessoryData data = player.getAttachedOrCreate(ModAttachments.ACCESSORY_DATA);
		return data.overloadTicks() > 0 && data.getSlot(0).isOf(ModItems.PROTEIN_CRYSTAL);
	}

	public static float getPassiveDamageBonus(int stage) {
		return switch (MathHelper.clamp(stage, 0, 4)) {
			case 1 -> 0.08f;
			case 2 -> 0.16f;
			case 3 -> 0.28f;
			case 4 -> 0.45f;
			default -> 0.0f;
		};
	}

	public static double getPassiveAttackSpeedBonus(int stage) {
		return switch (MathHelper.clamp(stage, 0, 4)) {
			case 2 -> 0.08;
			case 3 -> 0.15;
			case 4 -> 0.20;
			default -> 0.0;
		};
	}

	public static float modifyMeleeDamage(PlayerEntity player, float baseDamage) {
		if (!(player instanceof ServerPlayerEntity serverPlayer) || baseDamage <= 0.0f) {
			return baseDamage;
		}
		if (!isWearingProteinCrystal(serverPlayer)) {
			return baseDamage;
		}
		int stage = NailoongAssimilationManager.getAssimilationStage(serverPlayer);
		float result = baseDamage * (1.0f + getPassiveDamageBonus(stage));
		if (isOverloadActive(serverPlayer)) {
			result *= OVERLOAD_DAMAGE_MULTIPLIER;
		}
		return result;
	}

	public static void onMeleeHitSuccess(PlayerEntity player, Entity target, float attackCooldownProgress) {
		if (!(player instanceof ServerPlayerEntity serverPlayer) || !(target instanceof LivingEntity)) {
			return;
		}
		if (!isWearingProteinCrystal(serverPlayer)) {
			return;
		}
		int stage = NailoongAssimilationManager.getAssimilationStage(serverPlayer);
		boolean overload = isOverloadActive(serverPlayer);
		ServerWorld world = serverPlayer.getServerWorld();

		if (stage >= 4 || overload) {
			world.spawnParticles(
				ParticleTypes.ELECTRIC_SPARK,
				target.getX(),
				target.getBodyY(0.55),
				target.getZ(),
				10,
				0.32,
				0.35,
				0.32,
				0.18
			);
			world.spawnParticles(
				new DustParticleEffect(new Vector3f(1.0f, 0.86f, 0.20f), 1.35f),
				target.getX(),
				target.getBodyY(0.55),
				target.getZ(),
				10,
				0.3,
				0.35,
				0.3,
				0.04
			);
			world.spawnParticles(
				ParticleTypes.WAX_ON,
				target.getX(),
				target.getBodyY(0.6),
				target.getZ(),
				5,
				0.28,
				0.3,
				0.28,
				0.05
			);
		} else if (stage == 3) {
			world.spawnParticles(
				new DustParticleEffect(new Vector3f(0.98f, 0.78f, 0.24f), 1.0f),
				target.getX(),
				target.getBodyY(0.55),
				target.getZ(),
				7,
				0.25,
				0.3,
				0.25,
				0.03
			);
			world.spawnParticles(
				ParticleTypes.WAX_ON,
				target.getX(),
				target.getBodyY(0.55),
				target.getZ(),
				4,
				0.22,
				0.25,
				0.22,
				0.03
			);
		}

		if (overload && attackCooldownProgress > 0.05f && serverPlayer.isAlive()) {
			float heal = OVERLOAD_LIFESTEAL_BASE * MathHelper.clamp(attackCooldownProgress, 0.0f, 1.0f);
			serverPlayer.heal(heal);
		}
	}

	public static boolean equipOrSwapFromHand(ServerPlayerEntity player, Hand hand) {
		ItemStack handStack = player.getStackInHand(hand);
		if (handStack.isEmpty() || !(handStack.getItem() instanceof NailoongAccessoryItem)) {
			return false;
		}
		AccessoryData data = player.getAttachedOrCreate(ModAttachments.ACCESSORY_DATA);
		ItemStack current = data.getSlot(0);
		boolean wasOverloadingCrystal = data.overloadTicks() > 0 && current.isOf(ModItems.PROTEIN_CRYSTAL);

		ItemStack toEquip = handStack.copyWithCount(1);
		if (!player.isCreative()) {
			handStack.decrement(1);
		}

		if (!current.isEmpty()) {
			if (handStack.isEmpty()) {
				player.setStackInHand(hand, current.copy());
			} else if (!player.getInventory().insertStack(current.copy())) {
				player.dropItem(current.copy(), false);
			}
		}

		player.setAttached(ModAttachments.ACCESSORY_DATA, data.withSlot(0, toEquip));
		if (wasOverloadingCrystal && !toEquip.isOf(ModItems.PROTEIN_CRYSTAL)) {
			endOverloadWithBacklash(player, true);
		} else {
			syncAttributeModifiers(player);
			syncNow(player);
		}

		player.getServerWorld().playSound(
			null,
			player.getX(),
			player.getY(),
			player.getZ(),
			SoundEvents.ITEM_ARMOR_EQUIP_GOLD.value(),
			SoundCategory.PLAYERS,
			0.9f,
			1.25f
		);
		player.sendMessage(Text.translatable("message.nailoong.accessory.equipped", toEquip.getName()), true);
		return true;
	}

	public static void setAccessorySlot(ServerPlayerEntity player, int slot, ItemStack newStack) {
		if (player == null || slot < 0 || slot >= AccessoryData.ACTIVE_SLOT_COUNT) {
			return;
		}
		AccessoryData data = player.getAttachedOrCreate(ModAttachments.ACCESSORY_DATA);
		ItemStack previous = data.getSlot(slot);
		boolean wasOverloadingCrystal = data.overloadTicks() > 0 && previous.isOf(ModItems.PROTEIN_CRYSTAL);
		ItemStack sanitized = newStack == null || newStack.isEmpty() ? ItemStack.EMPTY : newStack.copyWithCount(1);

		player.setAttached(ModAttachments.ACCESSORY_DATA, data.withSlot(slot, sanitized));
		if (wasOverloadingCrystal && !sanitized.isOf(ModItems.PROTEIN_CRYSTAL)) {
			endOverloadWithBacklash(player, true);
		} else {
			syncAttributeModifiers(player);
			syncNow(player);
		}
	}

	public static void tryActivateOverload(ServerPlayerEntity player) {
		if (player == null || !player.isAlive() || player.isDead() || player.isSpectator()) {
			return;
		}
		if (!isWearingProteinCrystal(player)) {
			player.sendMessage(Text.translatable("message.nailoong.protein_crystal.need_equip"), true);
			return;
		}
		AccessoryData data = player.getAttachedOrCreate(ModAttachments.ACCESSORY_DATA);
		if (data.overloadTicks() > 0) {
			player.sendMessage(Text.translatable("message.nailoong.protein_crystal.already_active"), true);
			return;
		}
		if (data.overloadCooldownTicks() > 0) {
			int sec = Math.max(1, (data.overloadCooldownTicks() + 19) / 20);
			player.sendMessage(Text.translatable("message.nailoong.protein_crystal.cooldown", sec), true);
			return;
		}

		int assimilationTicks = player.getAttachedOrCreate(ModAttachments.ASSIMILATION_DATA).assimilationTicks();
		if (assimilationTicks < OVERLOAD_MIN_ASSIMILATION_TICKS) {
			player.sendMessage(Text.translatable("message.nailoong.protein_crystal.need_stage_3"), true);
			return;
		}

		player.setAttached(ModAttachments.ACCESSORY_DATA, data.withOverload(OVERLOAD_DURATION_TICKS, 0));
		player.removeStatusEffect(ModStatusEffects.SIGMA_STUN);
		syncAttributeModifiers(player);
		syncNow(player);

		ServerWorld world = player.getServerWorld();
		world.playSound(
			null,
			player.getX(),
			player.getY(),
			player.getZ(),
			SoundEvents.ENTITY_WITHER_SPAWN,
			SoundCategory.PLAYERS,
			0.45f,
			1.6f
		);
		world.playSound(
			null,
			player.getX(),
			player.getY(),
			player.getZ(),
			SoundEvents.BLOCK_AMETHYST_CLUSTER_BREAK,
			SoundCategory.PLAYERS,
			1.0f,
			1.1f
		);
		world.spawnParticles(
			new DustParticleEffect(new Vector3f(1.0f, 0.84f, 0.16f), 1.4f),
			player.getX(),
			player.getBodyY(0.5),
			player.getZ(),
			28,
			0.55,
			0.75,
			0.55,
			0.08
		);
		world.spawnParticles(ParticleTypes.WAX_ON, player.getX(), player.getBodyY(0.5), player.getZ(), 18, 0.5, 0.7, 0.5, 0.12);
		player.sendMessage(Text.translatable("message.nailoong.protein_crystal.overload_start"), true);
	}

	public static void resetOverloadCooldown(ServerPlayerEntity player) {
		if (player == null) {
			return;
		}
		AccessoryData data = player.getAttachedOrCreate(ModAttachments.ACCESSORY_DATA);
		player.setAttached(ModAttachments.ACCESSORY_DATA, data.withOverload(data.overloadTicks(), 0));
		syncNow(player);
	}

	public static void dropAccessoriesOnDeath(ServerPlayerEntity player) {
		if (player == null) {
			return;
		}
		AccessoryData data = player.getAttachedOrCreate(ModAttachments.ACCESSORY_DATA);
		for (int i = 0; i < AccessoryData.ACTIVE_SLOT_COUNT; i++) {
			ItemStack stack = data.getSlot(i);
			if (!stack.isEmpty()) {
				player.dropItem(stack.copy(), true, false);
			}
		}
		player.setAttached(ModAttachments.ACCESSORY_DATA, AccessoryData.EMPTY);
		removeAttributeModifiers(player);
		LAST_SYNCED.remove(player.getUuid());
	}

	public static void openAccessoryScreen(ServerPlayerEntity player) {
		if (player == null || !player.isAlive() || player.isSpectator()) {
			return;
		}
		player.openHandledScreen(new NamedScreenHandlerFactory() {
			@Override
			public Text getDisplayName() {
				return Text.translatable("gui.nailoong.accessory.title");
			}

			@Override
			public ScreenHandler createMenu(int syncId, PlayerInventory inv, PlayerEntity p) {
				return new AccessoryScreenHandler(syncId, inv);
			}
		});
	}

	private static void tickPlayer(ServerPlayerEntity player) {
		if (!player.isAlive() || player.isDead()) {
			return;
		}

		AccessoryData data = player.getAttachedOrCreate(ModAttachments.ACCESSORY_DATA);
		boolean hasCrystal = data.getSlot(0).isOf(ModItems.PROTEIN_CRYSTAL);

		if (data.overloadTicks() > 0 && !hasCrystal) {
			endOverloadWithBacklash(player, true);
			return;
		}

		if (data.overloadTicks() > 0) {
			int nextOverload = data.overloadTicks() - 1;
			if (nextOverload == 0) {
				endOverloadWithBacklash(player, false);
				return;
			}
			player.setAttached(ModAttachments.ACCESSORY_DATA, data.withOverload(nextOverload, data.overloadCooldownTicks()));
			if (nextOverload % 4 == 0) {
				player.getServerWorld().spawnParticles(
					ParticleTypes.WAX_ON,
					player.getX(),
					player.getBodyY(0.55),
					player.getZ(),
					2,
					0.35,
					0.45,
					0.35,
					0.02
				);
			}
		} else if (data.overloadCooldownTicks() > 0) {
			player.setAttached(
				ModAttachments.ACCESSORY_DATA,
				data.withOverload(0, data.overloadCooldownTicks() - 1)
			);
		}

		syncAttributeModifiers(player);
		syncIfChanged(player);
	}

	private static void endOverloadWithBacklash(ServerPlayerEntity player, boolean earlyUnequip) {
		AccessoryData current = player.getAttachedOrCreate(ModAttachments.ACCESSORY_DATA);
		player.setAttached(ModAttachments.ACCESSORY_DATA, current.withOverload(0, OVERLOAD_COOLDOWN_TICKS));
		syncAttributeModifiers(player);

		ServerWorld world = player.getServerWorld();
		world.playSound(
			null,
			player.getX(),
			player.getY(),
			player.getZ(),
			SoundEvents.ENTITY_ELDER_GUARDIAN_CURSE,
			SoundCategory.PLAYERS,
			0.65f,
			1.25f
		);
		world.spawnParticles(
			new DustParticleEffect(new Vector3f(0.85f, 0.35f, 0.12f), 1.3f),
			player.getX(),
			player.getBodyY(0.5),
			player.getZ(),
			20,
			0.45,
			0.65,
			0.45,
			0.06
		);
		player.sendMessage(
			Text.translatable(
				earlyUnequip
					? "message.nailoong.protein_crystal.overload_backlash_early"
					: "message.nailoong.protein_crystal.overload_backlash"
			),
			true
		);

		NailoongAssimilationManager.addAssimilationTicksBypassFreeze(player, OVERLOAD_BACKLASH_TICKS);
		if (player.isAlive() && !player.isDead()) {
			syncNow(player);
		}
	}

	private static void syncAttributeModifiers(ServerPlayerEntity player) {
		EntityAttributeInstance attackSpeed = player.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_SPEED);
		if (attackSpeed != null) {
			double bonus = 0.0;
			if (isWearingProteinCrystal(player)) {
				bonus = getPassiveAttackSpeedBonus(NailoongAssimilationManager.getAssimilationStage(player));
			}
			EntityAttributeModifier existing = attackSpeed.getModifier(ATTACK_SPEED_MODIFIER_ID);
			if (bonus > 0.0) {
				if (existing == null || Math.abs(existing.value() - bonus) > 1.0e-5) {
					attackSpeed.removeModifier(ATTACK_SPEED_MODIFIER_ID);
					attackSpeed.addTemporaryModifier(new EntityAttributeModifier(
						ATTACK_SPEED_MODIFIER_ID,
						bonus,
						EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
					));
				}
			} else if (existing != null) {
				attackSpeed.removeModifier(ATTACK_SPEED_MODIFIER_ID);
			}
		}

		EntityAttributeInstance kbResist = player.getAttributeInstance(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE);
		if (kbResist != null) {
			boolean overload = isOverloadActive(player);
			EntityAttributeModifier existing = kbResist.getModifier(OVERLOAD_KNOCKBACK_MODIFIER_ID);
			if (overload) {
				if (existing == null) {
					kbResist.addTemporaryModifier(new EntityAttributeModifier(
						OVERLOAD_KNOCKBACK_MODIFIER_ID,
						1.0,
						EntityAttributeModifier.Operation.ADD_VALUE
					));
				}
			} else if (existing != null) {
				kbResist.removeModifier(OVERLOAD_KNOCKBACK_MODIFIER_ID);
			}
		}
	}

	private static void removeAttributeModifiers(ServerPlayerEntity player) {
		EntityAttributeInstance attackSpeed = player.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_SPEED);
		if (attackSpeed != null) {
			attackSpeed.removeModifier(ATTACK_SPEED_MODIFIER_ID);
		}
		EntityAttributeInstance kbResist = player.getAttributeInstance(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE);
		if (kbResist != null) {
			kbResist.removeModifier(OVERLOAD_KNOCKBACK_MODIFIER_ID);
		}
	}

	private static void syncIfChanged(ServerPlayerEntity player) {
		AccessoryData data = player.getAttachedOrCreate(ModAttachments.ACCESSORY_DATA);
		int assim = player.getAttachedOrCreate(ModAttachments.ASSIMILATION_DATA).assimilationTicks();
		ItemStack slot0 = data.getSlot(0);
		SyncSnapshot prev = LAST_SYNCED.get(player.getUuid());
		if (prev != null && prev.matches(slot0, data.overloadTicks(), data.overloadCooldownTicks(), assim)) {
			return;
		}
		LAST_SYNCED.put(
			player.getUuid(),
			new SyncSnapshot(slot0.copy(), data.overloadTicks(), data.overloadCooldownTicks(), assim)
		);
		SigmaNetworking.syncAccessory(player);
	}

	public static void syncNow(ServerPlayerEntity player) {
		if (player == null) {
			return;
		}
		AccessoryData data = player.getAttachedOrCreate(ModAttachments.ACCESSORY_DATA);
		int assim = player.getAttachedOrCreate(ModAttachments.ASSIMILATION_DATA).assimilationTicks();
		LAST_SYNCED.put(
			player.getUuid(),
			new SyncSnapshot(data.getSlot(0).copy(), data.overloadTicks(), data.overloadCooldownTicks(), assim)
		);
		SigmaNetworking.syncAccessory(player);
	}
}
