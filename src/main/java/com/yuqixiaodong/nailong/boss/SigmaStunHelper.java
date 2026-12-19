package com.yuqixiaodong.nailong.boss;

import com.yuqixiaodong.nailong.accessory.AccessoryManager;
import com.yuqixiaodong.nailong.effect.ModStatusEffects;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 「威压硬直（sigma_stun）」统一施加、8 秒免疫冷却、举盾反制与过载霸体判定工具。
 */
public final class SigmaStunHelper {
	public static final int IMMUNITY_COOLDOWN_TICKS = 160;
	public static final int SHIELD_DISABLE_TICKS = 70;

	public enum StunResult {
		APPLIED,
		BLOCKED_BY_OVERLOAD,
		BLOCKED_BY_IMMUNITY,
		BLOCKED_BY_SHIELD,
		IGNORED
	}

	private static final Map<UUID, Long> STUN_IMMUNITY_UNTIL_TICK = new ConcurrentHashMap<>();

	private SigmaStunHelper() {
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
				tickStunnedPlayer(player);
			}
		});

		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
			STUN_IMMUNITY_UNTIL_TICK.remove(handler.getPlayer().getUuid())
		);

		ServerLifecycleEvents.SERVER_STOPPING.register(server -> STUN_IMMUNITY_UNTIL_TICK.clear());

		UseBlockCallback.EVENT.register((player, world, hand, hitResult) ->
			isPlayerActionLocked(player) ? ActionResult.FAIL : ActionResult.PASS
		);
		UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) ->
			isPlayerActionLocked(player) ? ActionResult.FAIL : ActionResult.PASS
		);
		AttackBlockCallback.EVENT.register((player, world, hand, pos, direction) ->
			isPlayerActionLocked(player) ? ActionResult.FAIL : ActionResult.PASS
		);
		AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) ->
			isPlayerActionLocked(player) ? ActionResult.FAIL : ActionResult.PASS
		);
		UseItemCallback.EVENT.register((player, world, hand) -> {
			ItemStack stack = player.getStackInHand(hand);
			return isPlayerActionLocked(player) ? TypedActionResult.fail(stack) : TypedActionResult.pass(stack);
		});
	}

	public static boolean isPlayerActionLocked(@Nullable PlayerEntity player) {
		return player != null
			&& !player.isCreative()
			&& !player.isSpectator()
			&& player.hasStatusEffect(ModStatusEffects.SIGMA_STUN);
	}

	public static StunResult tryApplyStun(LivingEntity target, int durationTicks, @Nullable Vec3d sourcePos) {
		if (target == null || !target.isAlive() || target.isDead() || durationTicks <= 0) {
			return StunResult.IGNORED;
		}
		if (!(target.getWorld() instanceof ServerWorld serverWorld)) {
			return StunResult.IGNORED;
		}
		if (target instanceof PlayerEntity player && (player.isCreative() || player.isSpectator())) {
			return StunResult.IGNORED;
		}

		if (target instanceof ServerPlayerEntity serverPlayer && AccessoryManager.isOverloadActive(serverPlayer)) {
			serverWorld.playSound(
				null,
				serverPlayer.getX(),
				serverPlayer.getY(),
				serverPlayer.getZ(),
				SoundEvents.BLOCK_ANVIL_PLACE,
				SoundCategory.PLAYERS,
				0.5f,
				1.6f
			);
			serverPlayer.sendMessage(Text.translatable("message.nailoong.sigma_stun.overload_immune"), true);
			return StunResult.BLOCKED_BY_OVERLOAD;
		}

		long nowTick = serverWorld.getServer().getTicks();
		long immuneUntil = STUN_IMMUNITY_UNTIL_TICK.getOrDefault(target.getUuid(), 0L);
		if (nowTick < immuneUntil || target.hasStatusEffect(ModStatusEffects.SIGMA_STUN)) {
			return StunResult.BLOCKED_BY_IMMUNITY;
		}

		if (target instanceof ServerPlayerEntity serverPlayer && serverPlayer.isBlocking() && isFacingSource(serverPlayer, sourcePos)) {
			serverPlayer.getItemCooldownManager().set(Items.SHIELD, SHIELD_DISABLE_TICKS);
			serverPlayer.clearActiveItem();
			STUN_IMMUNITY_UNTIL_TICK.put(serverPlayer.getUuid(), nowTick + IMMUNITY_COOLDOWN_TICKS);
			serverWorld.playSound(
				null,
				serverPlayer.getX(),
				serverPlayer.getY(),
				serverPlayer.getZ(),
				SoundEvents.ITEM_SHIELD_BLOCK,
				SoundCategory.PLAYERS,
				1.0f,
				0.85f
			);
			serverWorld.playSound(
				null,
				serverPlayer.getX(),
				serverPlayer.getY(),
				serverPlayer.getZ(),
				SoundEvents.ITEM_SHIELD_BREAK,
				SoundCategory.PLAYERS,
				0.9f,
				1.05f
			);
			serverPlayer.sendMessage(Text.translatable("message.nailoong.sigma_stun.shield_blocked"), true);
			return StunResult.BLOCKED_BY_SHIELD;
		}

		target.clearActiveItem();
		target.addStatusEffect(new StatusEffectInstance(
			ModStatusEffects.SIGMA_STUN,
			durationTicks,
			0,
			false,
			true,
			true
		));
		STUN_IMMUNITY_UNTIL_TICK.put(target.getUuid(), nowTick + durationTicks + IMMUNITY_COOLDOWN_TICKS);

		serverWorld.playSound(
			null,
			target.getX(),
			target.getY(),
			target.getZ(),
			SoundEvents.ENTITY_ELDER_GUARDIAN_CURSE,
			target instanceof PlayerEntity ? SoundCategory.PLAYERS : SoundCategory.HOSTILE,
			0.75f,
			0.7f
		);
		return StunResult.APPLIED;
	}

	public static int getRemainingImmunityTicks(LivingEntity target) {
		if (target == null || target.getServer() == null) {
			return 0;
		}
		long until = STUN_IMMUNITY_UNTIL_TICK.getOrDefault(target.getUuid(), 0L);
		long remaining = until - target.getServer().getTicks();
		return remaining > 0L ? (int) remaining : 0;
	}

	private static boolean isFacingSource(ServerPlayerEntity player, @Nullable Vec3d sourcePos) {
		if (sourcePos == null) {
			return true;
		}
		Vec3d look = player.getRotationVec(1.0f);
		Vec3d toSource = sourcePos.subtract(player.getPos());
		double lookHoriz = Math.hypot(look.x, look.z);
		double srcHoriz = Math.hypot(toSource.x, toSource.z);
		if (lookHoriz < 1.0e-5 || srcHoriz < 1.0e-5) {
			return true;
		}
		double dot = (look.x * toSource.x + look.z * toSource.z) / (lookHoriz * srcHoriz);
		return dot > 0.0;
	}

	private static void tickStunnedPlayer(ServerPlayerEntity player) {
		if (!player.hasStatusEffect(ModStatusEffects.SIGMA_STUN)) {
			return;
		}
		if (AccessoryManager.isOverloadActive(player)) {
			player.removeStatusEffect(ModStatusEffects.SIGMA_STUN);
			return;
		}
		if (player.isCreative() || player.isSpectator()) {
			return;
		}
		player.clearActiveItem();
		Vec3d vel = player.getVelocity();
		player.setVelocity(0.0, Math.min(vel.y, 0.0), 0.0);
		player.velocityModified = true;
	}
}
