package com.yuqixiaodong.nailong.raid;

import com.yuqixiaodong.nailong.effect.ModStatusEffects;
import com.yuqixiaodong.nailong.entity.DounaiEntity;
import com.yuqixiaodong.nailong.entity.RaidParticipant;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.mob.MobEntity;
import org.jetbrains.annotations.Nullable;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * World-level Dounai raid manager. Raids live in memory; any raid flag found on a loaded entity
 * without a matching live raid (restart, crash, /stop) is cleared so nothing stays locked.
 */
public final class DounaiRaidManager {
	private static final Map<UUID, DounaiRaid> RAIDS = new HashMap<>();
	private static final double TRIGGER_RANGE = 12.0;

	private DounaiRaidManager() {
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(DounaiRaidManager::tick);
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> abortAll(server));
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> RAIDS.clear());

		ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
			if (entity instanceof RaidParticipant rp && rp.getRaidId() != null) {
				DounaiRaid raid = RAIDS.get(rp.getRaidId());
				if (raid != null) {
					raid.onMobDeath(entity.getUuid());
				}
			}
		});

		// Stale-state guard: flags that survived a restart without a live raid are cleared.
		ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
			if (entity instanceof DounaiEntity d) {
				if (d.isInActiveRaid() && (d.getActiveRaidId() == null || !isLive(d.getActiveRaidId()))) {
					d.setInActiveRaid(false, null);
				}
			} else if (entity instanceof RaidParticipant rp && entity instanceof MobEntity mob) {
				if (rp.isRaidMember() && (rp.getRaidId() == null || !isLive(rp.getRaidId()))) {
					DounaiRaid.releaseMob(mob);
				}
			}
		});
	}

	private static boolean isLive(UUID id) {
		DounaiRaid r = RAIDS.get(id);
		return r != null && r.isRunning();
	}

	/** Living Dounai of a running raid whose Dounai has not died, otherwise null. */
	@Nullable
	public static DounaiEntity getRaidDounai(ServerWorld world, @Nullable UUID raidId) {
		if (raidId == null) {
			return null;
		}
		DounaiRaid raid = RAIDS.get(raidId);
		if (raid == null || !raid.isRunning() || !raid.isDounaiSurvived()) {
			return null;
		}
		return world.getEntity(raid.dounaiUuid) instanceof DounaiEntity d && d.isAlive() ? d : null;
	}

	public static boolean hasLivingRaidDounai(MobEntity mob) {
		return mob instanceof RaidParticipant rp
			&& rp.isRaidMember()
			&& mob.getWorld() instanceof ServerWorld sw
			&& getRaidDounai(sw, rp.getRaidId()) != null;
	}

	public static boolean isRaidLive(UUID id) {
		return isLive(id);
	}

	private static void tick(MinecraftServer server) {
		if (!RAIDS.isEmpty()) {
			for (DounaiRaid raid : new ArrayList<>(RAIDS.values())) {
				ServerWorld world = server.getWorld(raid.dimension);
				if (world == null) {
					RAIDS.remove(raid.id);
					raid.closeBossBar();
					continue;
				}
				raid.tick(world);
				if (!raid.isRunning()) {
					RAIDS.remove(raid.id);
				}
			}
		}
		if (server.getTicks() % 10 == 0) {
			scanTriggers(server);
		}
	}

	private static void scanTriggers(MinecraftServer server) {
		for (ServerWorld world : server.getWorlds()) {
			for (ServerPlayerEntity player : world.getPlayers()) {
				if (player.isSpectator() || !player.isAlive() || !player.hasStatusEffect(ModStatusEffects.DOUNAI_RAID_OMEN)) {
					continue;
				}
				List<DounaiEntity> list = world.getEntitiesByClass(
					DounaiEntity.class,
					player.getBoundingBox().expand(TRIGGER_RANGE),
					d -> d.isAlive() && !d.isInActiveRaid() && d.squaredDistanceTo(player) <= TRIGGER_RANGE * TRIGGER_RANGE
				);
				if (list.isEmpty()) {
					continue;
				}
				DounaiEntity dounai = list.stream()
					.min((a, b) -> Double.compare(a.squaredDistanceTo(player), b.squaredDistanceTo(player)))
					.get();
				if (hasRaidNear(world, dounai)) {
					continue;
				}
				player.removeStatusEffect(ModStatusEffects.DOUNAI_RAID_OMEN);
				startRaid(world, dounai, player);
			}
		}
	}

	private static boolean hasRaidNear(ServerWorld world, DounaiEntity dounai) {
		for (DounaiRaid r : RAIDS.values()) {
			if (r.isRunning() && r.dimension.equals(world.getRegistryKey())
				&& r.getCenter().getSquaredDistance(dounai.getBlockPos()) <= DounaiRaid.RANGE * DounaiRaid.RANGE) {
				return true;
			}
		}
		return false;
	}

	public static DounaiRaid startRaid(ServerWorld world, DounaiEntity dounai, ServerPlayerEntity trigger) {
		DounaiRaid raid = new DounaiRaid(UUID.randomUUID(), dounai, trigger);
		RAIDS.put(raid.id, raid);
		raid.start(world, dounai);
		return raid;
	}

	public static Collection<DounaiRaid> getRaids() {
		return RAIDS.values();
	}

	/** Aborts every raid (command / server stopping). Returns the number stopped. */
	public static int abortAll(MinecraftServer server) {
		int n = 0;
		for (DounaiRaid raid : new ArrayList<>(RAIDS.values())) {
			ServerWorld world = server.getWorld(raid.dimension);
			if (world != null) {
				raid.finish(world, DounaiRaid.Result.ABORTED, "message.nailoong.raid.aborted");
			} else {
				raid.closeBossBar();
			}
			n++;
		}
		RAIDS.clear();
		return n;
	}

	/** Unused helper kept for dimension-scoped sweeps. */
	static Box box(DounaiRaid r) {
		return new Box(r.getCenter()).expand(DounaiRaid.RANGE);
	}
}
