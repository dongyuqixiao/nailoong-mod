package com.yuqixiaodong.nailong.boss;

import com.yuqixiaodong.nailong.block.SigmaTrialAltarBlockEntity;
import com.yuqixiaodong.nailong.network.SigmaNetworking;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 全局活跃 Sigma 试炼战场内存注册表：供传送拦截、运镜无敌、同化暂停与跳过运镜 O(1) 查询。
 */
public final class SigmaArenaManager {
	private static final Map<UUID, Box> ACTIVE_PLAYER_ARENAS = new ConcurrentHashMap<>();
	private static final Map<UUID, BlockPos> PLAYER_ACTIVE_ALTAR = new ConcurrentHashMap<>();
	private static final Set<UUID> CUTSCENE_LOCKED_PLAYERS = ConcurrentHashMap.newKeySet();

	private SigmaArenaManager() {
	}

	public static void registerLifecycleHooks() {
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
			UUID uuid = handler.getPlayer().getUuid();
			ACTIVE_PLAYER_ARENAS.remove(uuid);
			PLAYER_ACTIVE_ALTAR.remove(uuid);
			CUTSCENE_LOCKED_PLAYERS.remove(uuid);
		});
		ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, origin, destination) -> {
			UUID uuid = player.getUuid();
			boolean wasActive = ACTIVE_PLAYER_ARENAS.containsKey(uuid) || CUTSCENE_LOCKED_PLAYERS.contains(uuid);
			if (wasActive) {
				clearPlayerArena(uuid);
				SigmaNetworking.sendSigmaCutscene(player, false, false, -1, 0, 0, 0, 0, 0, 0, 0, 0);
				SigmaNetworking.sendSigmaBgm(player, false, true, false);
			}
		});
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
			ACTIVE_PLAYER_ARENAS.clear();
			PLAYER_ACTIVE_ALTAR.clear();
			CUTSCENE_LOCKED_PLAYERS.clear();
		});
	}

	public static void setPlayerArena(UUID playerUuid, BlockPos altarPos, Box arenaBounds) {
		ACTIVE_PLAYER_ARENAS.put(playerUuid, arenaBounds);
		PLAYER_ACTIVE_ALTAR.put(playerUuid, altarPos.toImmutable());
	}

	public static void clearPlayerArena(UUID playerUuid) {
		ACTIVE_PLAYER_ARENAS.remove(playerUuid);
		PLAYER_ACTIVE_ALTAR.remove(playerUuid);
		CUTSCENE_LOCKED_PLAYERS.remove(playerUuid);
	}

	@Nullable
	public static Box getActiveArenaBounds(@Nullable UUID playerUuid) {
		return playerUuid == null ? null : ACTIVE_PLAYER_ARENAS.get(playerUuid);
	}

	public static void setCutsceneLocked(UUID playerUuid, boolean locked) {
		if (locked) {
			CUTSCENE_LOCKED_PLAYERS.add(playerUuid);
		} else {
			CUTSCENE_LOCKED_PLAYERS.remove(playerUuid);
		}
	}

	public static boolean isPlayerInCutscene(@Nullable ServerPlayerEntity player) {
		return player != null && CUTSCENE_LOCKED_PLAYERS.contains(player.getUuid());
	}

	public static void handleSkipCutscene(ServerPlayerEntity player) {
		if (player == null) {
			return;
		}
		BlockPos altarPos = PLAYER_ACTIVE_ALTAR.get(player.getUuid());
		if (altarPos == null) {
			return;
		}
		ServerWorld world = player.getServerWorld();
		if (world.isChunkLoaded(altarPos) && world.getBlockEntity(altarPos) instanceof SigmaTrialAltarBlockEntity altar) {
			altar.trySkipFastCutscene(world, player);
		}
	}
}
