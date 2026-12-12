package com.yuqixiaodong.nailong.world;

import com.yuqixiaodong.nailong.Nailoong;
import com.yuqixiaodong.nailong.entity.DounaiEntity;
import com.yuqixiaodong.nailong.entity.ModEntities;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.BlockState;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.StructureTags;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.StructureStart;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.Structure;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * Ensures each Overworld village (#minecraft:village) spawns one persistent Dounai merchant.
 */
public final class DounaiVillageSpawner {
	private static final int MAX_WAIT_TICKS = 200;
	private static final int SEARCH_RADIUS = 12;
	private static final double EXISTING_DOUNAI_CHECK_RADIUS = 48.0;

	private static final Map<Long, PendingVillageSpawn> PENDING = new HashMap<>();

	private DounaiVillageSpawner() {
	}

	public static void register() {
		ServerChunkEvents.CHUNK_LOAD.register((world, chunk) -> {
			if (world.getRegistryKey() != World.OVERWORLD) {
				return;
			}
			Registry<Structure> structureRegistry = world.getRegistryManager().get(RegistryKeys.STRUCTURE);
			DounaiVillageSpawnState state = null;
			for (Map.Entry<Structure, StructureStart> entry : chunk.getStructureStarts().entrySet()) {
				StructureStart start = entry.getValue();
				if (start == null || !start.hasChildren()) {
					continue;
				}
				boolean isVillage = structureRegistry.getKey(entry.getKey())
					.flatMap(structureRegistry::getEntry)
					.map(regEntry -> regEntry.isIn(StructureTags.VILLAGE))
					.orElse(false);
				if (!isVillage) {
					continue;
				}
				long villageKey = start.getPos().toLong();
				if (state == null) {
					state = DounaiVillageSpawnState.get(world);
				}
				if (state.hasSpawned(villageKey) || PENDING.containsKey(villageKey)) {
					continue;
				}
				BlockBox box = start.getBoundingBox();
				int centerX = (box.getMinX() + box.getMaxX()) / 2;
				int centerZ = (box.getMinZ() + box.getMaxZ()) / 2;
				PENDING.put(
					villageKey,
					new PendingVillageSpawn(world.getRegistryKey(), villageKey, centerX, centerZ, world.getServer().getTicks())
				);
			}
		});

		ServerTickEvents.END_SERVER_TICK.register(DounaiVillageSpawner::tickPendingSpawns);
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> PENDING.clear());
	}

	private static void tickPendingSpawns(MinecraftServer server) {
		if (PENDING.isEmpty()) {
			return;
		}
		int currentTick = server.getTicks();
		Iterator<Map.Entry<Long, PendingVillageSpawn>> iterator = PENDING.entrySet().iterator();
		while (iterator.hasNext()) {
			PendingVillageSpawn task = iterator.next().getValue();
			ServerWorld world = server.getWorld(task.worldKey());
			if (world == null) {
				iterator.remove();
				continue;
			}
			if (currentTick - task.queuedTick() > MAX_WAIT_TICKS) {
				iterator.remove();
				continue;
			}
			DounaiVillageSpawnState state = DounaiVillageSpawnState.get(world);
			if (state.hasSpawned(task.villageKey())) {
				iterator.remove();
				continue;
			}
			int chunkX = task.centerX() >> 4;
			int chunkZ = task.centerZ() >> 4;
			if (!world.isChunkLoaded(chunkX, chunkZ)) {
				continue;
			}

			int approxY = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, task.centerX(), task.centerZ());
			Box dedupBox = new Box(
				task.centerX() - EXISTING_DOUNAI_CHECK_RADIUS,
				approxY - 32.0,
				task.centerZ() - EXISTING_DOUNAI_CHECK_RADIUS,
				task.centerX() + EXISTING_DOUNAI_CHECK_RADIUS,
				approxY + 32.0,
				task.centerZ() + EXISTING_DOUNAI_CHECK_RADIUS
			);
			List<DounaiEntity> existing = world.getEntitiesByClass(DounaiEntity.class, dedupBox, DounaiEntity::isAlive);
			if (!existing.isEmpty()) {
				state.markSpawned(task.villageKey());
				iterator.remove();
				continue;
			}

			BlockPos spawnPos = findSafeSurfacePos(world, task.centerX(), task.centerZ());
			if (spawnPos != null) {
				DounaiEntity dounai = ModEntities.DOUNAI.create(world);
				if (dounai != null) {
					dounai.refreshPositionAndAngles(
						spawnPos.getX() + 0.5,
						spawnPos.getY(),
						spawnPos.getZ() + 0.5,
						world.random.nextFloat() * 360.0f,
						0.0f
					);
					dounai.setPersistent();
					dounai.setHomePos(spawnPos);
					if (world.spawnEntity(dounai)) {
						state.markSpawned(task.villageKey());
						Nailoong.LOGGER.debug("Spawned village Dounai at {} for village {}", spawnPos, task.villageKey());
					}
				}
			}
			iterator.remove();
		}
	}

	@Nullable
	private static BlockPos findSafeSurfacePos(ServerWorld world, int centerX, int centerZ) {
		for (int radius = 0; radius <= SEARCH_RADIUS; radius++) {
			for (int dx = -radius; dx <= radius; dx++) {
				for (int dz = -radius; dz <= radius; dz++) {
					if (Math.max(Math.abs(dx), Math.abs(dz)) != radius) {
						continue;
					}
					int x = centerX + dx;
					int z = centerZ + dz;
					if (!world.isChunkLoaded(x >> 4, z >> 4)) {
						continue;
					}
					int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
					if (y <= world.getBottomY() + 1 || y >= world.getTopY() - 2) {
						continue;
					}
					BlockPos feetPos = new BlockPos(x, y, z);
					BlockPos headPos = feetPos.up();
					BlockPos floorPos = feetPos.down();

					BlockState floorState = world.getBlockState(floorPos);
					if (!floorState.isSideSolidFullSquare(world, floorPos, Direction.UP)
						|| !floorState.getFluidState().isEmpty()) {
						continue;
					}
					BlockState feetState = world.getBlockState(feetPos);
					BlockState headState = world.getBlockState(headPos);
					if (!feetState.getCollisionShape(world, feetPos).isEmpty()
						|| !feetState.getFluidState().isEmpty()
						|| !headState.getCollisionShape(world, headPos).isEmpty()
						|| !headState.getFluidState().isEmpty()) {
						continue;
					}
					if (!world.isSpaceEmpty(ModEntities.DOUNAI.getSpawnBox(x + 0.5, y, z + 0.5))) {
						continue;
					}
					return feetPos;
				}
			}
		}
		return null;
	}

	private record PendingVillageSpawn(
		RegistryKey<World> worldKey,
		long villageKey,
		int centerX,
		int centerZ,
		int queuedTick
	) {
	}
}
