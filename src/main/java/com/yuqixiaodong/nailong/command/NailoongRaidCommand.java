package com.yuqixiaodong.nailong.command;

import com.mojang.brigadier.context.CommandContext;
import com.yuqixiaodong.nailong.raid.DounaiRaid;
import com.yuqixiaodong.nailong.raid.DounaiRaidManager;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

public class NailoongRaidCommand {
	public static void register() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
			dispatcher.register(
				CommandManager.literal("nailoong_raid")
					.requires(source -> source.hasPermissionLevel(2))
					.then(CommandManager.literal("status").executes(NailoongRaidCommand::status))
					.then(CommandManager.literal("stop").executes(NailoongRaidCommand::stop))
			)
		);
	}

	private static int status(CommandContext<ServerCommandSource> ctx) {
		ServerCommandSource src = ctx.getSource();
		if (DounaiRaidManager.getRaids().isEmpty()) {
			src.sendFeedback(() -> Text.translatable("command.nailoong.raid.status.none"), false);
			return 0;
		}
		int count = 0;
		for (DounaiRaid r : DounaiRaidManager.getRaids()) {
			count++;
			src.sendFeedback(() -> Text.translatable(
				"command.nailoong.raid.status.entry",
				r.id.toString().substring(0, 8),
				r.getWave(),
				DounaiRaid.TOTAL_WAVES,
				r.getAliveCount(),
				r.getElapsed() / 20,
				r.isResting() ? Text.translatable("command.nailoong.raid.state.rest") : Text.translatable("command.nailoong.raid.state.fighting"),
				r.getCenter().toShortString()
			), false);
		}
		return count;
	}

	private static int stop(CommandContext<ServerCommandSource> ctx) {
		int n = DounaiRaidManager.abortAll(ctx.getSource().getServer());
		ctx.getSource().sendFeedback(() -> Text.translatable("command.nailoong.raid.stop", n), true);
		return n;
	}
}
