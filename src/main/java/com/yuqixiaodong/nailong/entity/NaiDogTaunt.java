package com.yuqixiaodong.nailong.entity;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.world.ServerWorld;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tracks which hostile mobs are currently forced onto a Nai Dog by its taunt skill,
 * so other aggro hubs (e.g. the raid goal) can respect it.
 */
public final class NaiDogTaunt {
	private record Entry(UUID dog, long untilWorldTime, long createdMillis) {
	}

	private static final Map<UUID, Entry> TAUNTS = new ConcurrentHashMap<>();

	private NaiDogTaunt() {
	}

	public static void register() {
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> TAUNTS.clear());
	}

	public static void mark(MobEntity mob, NaiDogEntity dog, long untilWorldTime) {
		long now = System.currentTimeMillis();
		if (TAUNTS.size() > 256) {
			TAUNTS.values().removeIf(e -> now - e.createdMillis() > 60_000L);
		}
		TAUNTS.put(mob.getUuid(), new Entry(dog.getUuid(), untilWorldTime, now));
	}

	@Nullable
	public static NaiDogEntity getTauntingDog(MobEntity mob) {
		Entry entry = TAUNTS.get(mob.getUuid());
		if (entry == null) {
			return null;
		}
		if (!(mob.getWorld() instanceof ServerWorld world) || world.getTime() >= entry.untilWorldTime()) {
			TAUNTS.remove(mob.getUuid());
			return null;
		}
		Entity dog = world.getEntity(entry.dog());
		if (dog instanceof NaiDogEntity nai && nai.isAlive()) {
			return nai;
		}
		TAUNTS.remove(mob.getUuid());
		return null;
	}
}
