package com.yuqixiaodong.nailong.world;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.util.HashSet;
import java.util.Set;

/**
 * World persistent state tracking which villages have already spawned a Dounai.
 */
public class DounaiVillageSpawnState extends PersistentState {
	private static final String STATE_ID = "nailoong_dounai_villages";
	private static final String KEY_SPAWNED_VILLAGES = "SpawnedVillages";

	private static final Type<DounaiVillageSpawnState> TYPE = new Type<>(
		DounaiVillageSpawnState::new,
		DounaiVillageSpawnState::fromNbt,
		null
	);

	private final Set<Long> spawnedVillages = new HashSet<>();

	public DounaiVillageSpawnState() {
	}

	public static DounaiVillageSpawnState get(ServerWorld world) {
		return world.getPersistentStateManager().getOrCreate(TYPE, STATE_ID);
	}

	private static DounaiVillageSpawnState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
		DounaiVillageSpawnState state = new DounaiVillageSpawnState();
		long[] raw = nbt.getLongArray(KEY_SPAWNED_VILLAGES);
		for (long key : raw) {
			state.spawnedVillages.add(key);
		}
		return state;
	}

	@Override
	public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
		long[] out = new long[this.spawnedVillages.size()];
		int idx = 0;
		for (Long key : this.spawnedVillages) {
			out[idx++] = key;
		}
		nbt.putLongArray(KEY_SPAWNED_VILLAGES, out);
		return nbt;
	}

	public boolean hasSpawned(long villageKey) {
		return this.spawnedVillages.contains(villageKey);
	}

	public void markSpawned(long villageKey) {
		if (this.spawnedVillages.add(villageKey)) {
			this.markDirty();
		}
	}
}
