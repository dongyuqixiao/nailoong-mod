package com.yuqixiaodong.nailong.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.yuqixiaodong.nailong.accessory.AccessoryManager;
import com.yuqixiaodong.nailong.assimilation.NailoongAssimilationManager;
import com.yuqixiaodong.nailong.attachment.AssimilationData;
import com.yuqixiaodong.nailong.attachment.BossProgressData;
import com.yuqixiaodong.nailong.attachment.ModAttachments;
import com.yuqixiaodong.nailong.block.SigmaTrialAltarBlockEntity;
import com.yuqixiaodong.nailong.boss.SigmaStunHelper;
import com.yuqixiaodong.nailong.entity.ModEntities;
import com.yuqixiaodong.nailong.entity.NaiDogEntity;
import com.yuqixiaodong.nailong.entity.NaiWaEntity;
import com.yuqixiaodong.nailong.entity.NaiWaVariant;
import com.yuqixiaodong.nailong.entity.SigmaBossEntity;
import com.yuqixiaodong.nailong.network.SigmaNetworking;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.WorldChunk;

import java.util.stream.Collectors;

@SuppressWarnings("UnstableApiUsage")
public class NailoongAssimilationCommand {
	public static void register() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
			dispatcher.register(
				CommandManager.literal("nailoong_assimilation")
					.requires(source -> source.hasPermissionLevel(2))
					.then(CommandManager.literal("status").executes(NailoongAssimilationCommand::status))
					.then(
						CommandManager.literal("add")
							.then(
								CommandManager.argument("seconds", IntegerArgumentType.integer(1, 36000))
									.executes(ctx -> add(ctx, IntegerArgumentType.getInteger(ctx, "seconds")))
							)
					)
					.then(
						CommandManager.literal("reduce")
							.then(
								CommandManager.argument("seconds", IntegerArgumentType.integer(1, 36000))
									.executes(ctx -> reduce(ctx, IntegerArgumentType.getInteger(ctx, "seconds")))
							)
					)
					.then(
						CommandManager.literal("freeze")
							.then(
								CommandManager.argument("seconds", IntegerArgumentType.integer(0, 36000))
									.executes(ctx -> freeze(ctx, IntegerArgumentType.getInteger(ctx, "seconds")))
							)
					)
					.then(
						CommandManager.literal("erode")
							.then(
								CommandManager.argument("seconds", IntegerArgumentType.integer(1, 36000))
									.then(CommandManager.literal("melee").executes(ctx -> erode(ctx, IntegerArgumentType.getInteger(ctx, "seconds"), true)))
									.then(CommandManager.literal("skill").executes(ctx -> erode(ctx, IntegerArgumentType.getInteger(ctx, "seconds"), false)))
							)
					)
					.then(CommandManager.literal("reset").executes(NailoongAssimilationCommand::reset))
					.then(
						CommandManager.literal("stun")
							.then(
								CommandManager.argument("seconds", IntegerArgumentType.integer(1, 60))
									.executes(ctx -> stun(ctx, IntegerArgumentType.getInteger(ctx, "seconds")))
							)
					)
					.then(
						CommandManager.literal("bgm")
							.then(CommandManager.literal("start").executes(ctx -> bgm(ctx, true)))
							.then(CommandManager.literal("stop").executes(ctx -> bgm(ctx, false)))
					)
					.then(CommandManager.literal("overload_reset").executes(NailoongAssimilationCommand::overloadReset))
					.then(
						CommandManager.literal("spawn_guard")
							.then(CommandManager.literal("fit").executes(ctx -> spawnGuard(ctx, NaiWaVariant.FIT_NAI_WA)))
							.then(CommandManager.literal("axe").executes(ctx -> spawnGuard(ctx, NaiWaVariant.MUSCLE_WA_AXE)))
							.then(CommandManager.literal("sword").executes(ctx -> spawnGuard(ctx, NaiWaVariant.MUSCLE_WA_SWORD)))
					)
					.then(CommandManager.literal("spawn_sigma").executes(NailoongAssimilationCommand::spawnSigma))
					.then(CommandManager.literal("reset_sigma_first_kill").executes(NailoongAssimilationCommand::resetSigmaFirstKill))
					.then(CommandManager.literal("reset_nearest_altar").executes(NailoongAssimilationCommand::resetNearestAltar))
			)
		);
	}

	private static int status(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
		ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
		AssimilationData data = player.getAttachedOrCreate(ModAttachments.ASSIMILATION_DATA);
		sendStatus(ctx.getSource(), "command.nailoong.assimilation.status", data);
		boolean damping = NaiDogEntity.hasAwakenedDampingDogNearby(player);
		ctx.getSource().sendFeedback(
			() -> Text.translatable(damping ? "command.nailoong.assimilation.damping_on" : "command.nailoong.assimilation.damping_off"),
			false
		);
		return 1;
	}

	private static int add(CommandContext<ServerCommandSource> ctx, int seconds) throws CommandSyntaxException {
		ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
		if (!NailoongAssimilationManager.canAdvanceAssimilation(player)) {
			AssimilationData current = player.getAttachedOrCreate(ModAttachments.ASSIMILATION_DATA);
			sendStatus(ctx.getSource(), "command.nailoong.assimilation.paused", current);
			return 0;
		}
		AssimilationData updated = NailoongAssimilationManager.advanceAssimilationTicks(player, seconds * 20);
		sendStatus(ctx.getSource(), "command.nailoong.assimilation.updated", updated);
		return 1;
	}

	private static int reduce(CommandContext<ServerCommandSource> ctx, int seconds) throws CommandSyntaxException {
		ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
		AssimilationData updated = NailoongAssimilationManager.reduceAssimilationTicks(player, seconds * 20);
		sendStatus(ctx.getSource(), "command.nailoong.assimilation.updated", updated);
		return 1;
	}

	private static int freeze(CommandContext<ServerCommandSource> ctx, int seconds) throws CommandSyntaxException {
		ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
		AssimilationData updated = NailoongAssimilationManager.setFreezeTicks(player, seconds * 20);
		sendStatus(ctx.getSource(), "command.nailoong.assimilation.freeze", updated);
		return 1;
	}

	private static int erode(CommandContext<ServerCommandSource> ctx, int seconds, boolean melee) throws CommandSyntaxException {
		ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
		NailoongAssimilationManager.ErosionOutcome outcome =
			NailoongAssimilationManager.addAssimilationTicks(player, seconds * 20, melee);
		AssimilationData data = player.getAttachedOrCreate(ModAttachments.ASSIMILATION_DATA);
		String mode = melee ? "melee" : "skill";
		int progressSeconds = data.assimilationTicks() / 20;
		int stage = Math.min(data.assimilationTicks() / NailoongAssimilationManager.TICKS_PER_STAGE, 5);
		int freezeSeconds = data.freezeTicks() / 20;
		String stackText = formatStack(data);
		ctx.getSource().sendFeedback(
			() -> Text.translatable(
				"command.nailoong.assimilation.erode",
				mode,
				seconds,
				outcome.name(),
				progressSeconds,
				stage,
				freezeSeconds,
				stackText
			),
			false
		);
		return outcome == NailoongAssimilationManager.ErosionOutcome.IGNORED ? 0 : 1;
	}

	private static int reset(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
		ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
		AssimilationData updated = NailoongAssimilationManager.resetAssimilation(player);
		sendStatus(ctx.getSource(), "command.nailoong.assimilation.reset", updated);
		return 1;
	}

	private static int stun(CommandContext<ServerCommandSource> ctx, int seconds) throws CommandSyntaxException {
		ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
		SigmaStunHelper.StunResult result = SigmaStunHelper.tryApplyStun(
			player,
			seconds * 20,
			player.getEyePos().add(player.getRotationVec(1.0f).multiply(3.0))
		);
		ctx.getSource().sendFeedback(
			() -> Text.translatable("command.nailoong.assimilation.stun", seconds, result.name()),
			false
		);
		return result == SigmaStunHelper.StunResult.APPLIED ? 1 : 0;
	}

	private static int bgm(CommandContext<ServerCommandSource> ctx, boolean start) throws CommandSyntaxException {
		ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
		SigmaNetworking.sendSigmaBgm(player, start, !start);
		ctx.getSource().sendFeedback(
			() -> Text.translatable(start ? "command.nailoong.assimilation.bgm_start" : "command.nailoong.assimilation.bgm_stop"),
			false
		);
		return 1;
	}

	private static int overloadReset(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
		ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
		AccessoryManager.resetOverloadCooldown(player);
		ctx.getSource().sendFeedback(
			() -> Text.translatable("command.nailoong.assimilation.overload_reset"),
			false
		);
		return 1;
	}

	private static int spawnGuard(CommandContext<ServerCommandSource> ctx, NaiWaVariant variant) throws CommandSyntaxException {
		ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
		ServerWorld world = player.getServerWorld();
		NaiWaEntity guard = ModEntities.NAI_WA.create(world);
		if (guard == null) {
			return 0;
		}
		Vec3d spawnPos = player.getPos().add(player.getRotationVec(1.0f).multiply(3.0, 0.0, 3.0));
		guard.refreshPositionAndAngles(spawnPos.x, player.getY(), spawnPos.z, player.getYaw() + 180.0f, 0.0f);
		guard.setVariant(variant, true);
		world.spawnEntity(guard);
		double maxHp = guard.getMaxHealth();
		double totalAtk = guard.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE);
		ctx.getSource().sendFeedback(
			() -> Text.translatable(
				"command.nailoong.assimilation.spawn_guard",
				guard.getDisplayName(),
				variant.name(),
				String.format("%.1f", maxHp),
				String.format("%.1f", totalAtk)
			),
			false
		);
		return 1;
	}

	private static int spawnSigma(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
		ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
		ServerWorld world = player.getServerWorld();
		SigmaBossEntity boss = ModEntities.SIGMA_BOSS.create(world);
		if (boss == null) {
			return 0;
		}
		Vec3d spawnPos = player.getPos().add(player.getRotationVec(1.0f).multiply(4.0, 0.0, 4.0));
		boss.refreshPositionAndAngles(spawnPos.x, player.getY(), spawnPos.z, player.getYaw() + 180.0f, 0.0f);
		world.spawnEntity(boss);
		ctx.getSource().sendFeedback(
			() -> Text.translatable("command.nailoong.assimilation.spawn_sigma", boss.getDisplayName(), String.format("%.1f", boss.getMaxHealth())),
			false
		);
		return 1;
	}

	private static int resetSigmaFirstKill(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
		ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
		BossProgressData data = player.getAttachedOrCreate(ModAttachments.BOSS_PROGRESS_DATA);
		player.setAttached(ModAttachments.BOSS_PROGRESS_DATA, data.withKilledSigmaBoss(false));
		ctx.getSource().sendFeedback(
			() -> Text.translatable("command.nailoong.assimilation.reset_sigma_first_kill"),
			false
		);
		return 1;
	}

	private static int resetNearestAltar(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
		ServerCommandSource source = ctx.getSource();
		ServerWorld world = source.getWorld();
		BlockPos origin = BlockPos.ofFloored(source.getPosition());
		ChunkPos centerChunk = new ChunkPos(origin);
		double maxDistSq = 48.0 * 48.0;

		SigmaTrialAltarBlockEntity nearest = null;
		double nearestDistSq = Double.MAX_VALUE;

		for (int cx = centerChunk.x - 3; cx <= centerChunk.x + 3; cx++) {
			for (int cz = centerChunk.z - 3; cz <= centerChunk.z + 3; cz++) {
				if (!world.isChunkLoaded(cx, cz)) {
					continue;
				}
				WorldChunk chunk = world.getChunk(cx, cz);
				for (BlockEntity be : chunk.getBlockEntities().values()) {
					if (be instanceof SigmaTrialAltarBlockEntity altar) {
						double distSq = altar.getPos().getSquaredDistance(origin);
						if (distSq <= maxDistSq && distSq < nearestDistSq) {
							nearestDistSq = distSq;
							nearest = altar;
						}
					}
				}
			}
		}

		if (nearest == null || !nearest.resetToInitialState(world)) {
			source.sendFeedback(() -> Text.translatable("command.nailoong.assimilation.reset_nearest_altar.not_found"), false);
			return 0;
		}
		BlockPos altarPos = nearest.getPos();
		source.sendFeedback(
			() -> Text.translatable(
				"command.nailoong.assimilation.reset_nearest_altar.ok",
				altarPos.getX(),
				altarPos.getY(),
				altarPos.getZ()
			),
			false
		);
		return 1;
	}

	private static void sendStatus(ServerCommandSource source, String translationKey, AssimilationData data) {
		int seconds = data.assimilationTicks() / 20;
		int stage = Math.min(data.assimilationTicks() / NailoongAssimilationManager.TICKS_PER_STAGE, 5);
		int freezeSeconds = data.freezeTicks() / 20;
		String stackText = formatStack(data);
		source.sendFeedback(() -> Text.translatable(translationKey, seconds, stage, freezeSeconds, stackText), false);
	}

	private static String formatStack(AssimilationData data) {
		return data.curseStack().isEmpty()
			? "[]"
			: "[" + data.curseStack().stream().map(Identifier::toString).collect(Collectors.joining(", ")) + "]";
	}
}
