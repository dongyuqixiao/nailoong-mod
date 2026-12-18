package com.yuqixiaodong.nailong.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.yuqixiaodong.nailong.accessory.AccessoryManager;
import com.yuqixiaodong.nailong.assimilation.NailoongAssimilationManager;
import com.yuqixiaodong.nailong.attachment.AssimilationData;
import com.yuqixiaodong.nailong.attachment.ModAttachments;
import com.yuqixiaodong.nailong.boss.SigmaStunHelper;
import com.yuqixiaodong.nailong.network.SigmaNetworking;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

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
			)
		);
	}

	private static int status(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
		ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
		AssimilationData data = player.getAttachedOrCreate(ModAttachments.ASSIMILATION_DATA);
		sendStatus(ctx.getSource(), "command.nailoong.assimilation.status", data);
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
