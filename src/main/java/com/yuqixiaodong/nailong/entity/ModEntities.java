package com.yuqixiaodong.nailong.entity;

import com.yuqixiaodong.nailong.Nailoong;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.SpawnLocationTypes;
import net.minecraft.entity.SpawnRestriction;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.world.Heightmap;

public class ModEntities {
	public static final EntityType<NaiKidEntity> NAI_KID = registerEntity(
		"nai_kid",
		EntityType.Builder.create(NaiKidEntity::new, SpawnGroup.MONSTER)
			.dimensions(0.72f, 1.02f)
			.eyeHeight(0.78f)
			.maxTrackingRange(8)
	);

	public static final EntityType<NaiWaEntity> NAI_WA = registerEntity(
		"nai_wa",
		EntityType.Builder.create(NaiWaEntity::new, SpawnGroup.MONSTER)
			.dimensions(0.96f, 1.95f)
			.eyeHeight(1.58f)
			.maxTrackingRange(8)
	);

	public static final EntityType<MilkBubbleEntity> MILK_BUBBLE = registerEntity(
		"milk_bubble",
		EntityType.Builder.<MilkBubbleEntity>create(MilkBubbleEntity::new, SpawnGroup.MISC)
			.dimensions(0.35f, 0.35f)
			.maxTrackingRange(4)
			.trackingTickInterval(10)
	);

	public static final EntityType<DounaiEntity> DOUNAI = registerEntity(
		"dounai",
		EntityType.Builder.create(DounaiEntity::new, SpawnGroup.CREATURE)
			.dimensions(0.72f, 1.95f)
			.eyeHeight(1.48f)
			.maxTrackingRange(10)
	);

	public static final EntityType<NaiDogEntity> NAI_DOG = registerEntity(
		"nai_dog",
		EntityType.Builder.create(NaiDogEntity::new, SpawnGroup.CREATURE)
			.dimensions(0.75f, 0.85f)
			.eyeHeight(0.7f)
			.maxTrackingRange(10)
	);

	public static final EntityType<SigmaBossEntity> SIGMA_BOSS = registerEntity(
		"sigma_boss",
		EntityType.Builder.create(SigmaBossEntity::new, SpawnGroup.MONSTER)
			.dimensions(1.4f, 3.2f)
			.eyeHeight(2.85f)
			.maxTrackingRange(10)
	);

	public static final EntityType<SigmaShockwaveBlockEntity> SIGMA_SHOCKWAVE_BLOCK = registerEntity(
		"sigma_shockwave_block",
		EntityType.Builder.<SigmaShockwaveBlockEntity>create(SigmaShockwaveBlockEntity::new, SpawnGroup.MISC)
			.dimensions(0.98f, 0.98f)
			.maxTrackingRange(8)
			.trackingTickInterval(2)
	);

	private static <T extends Entity> EntityType<T> registerEntity(String name, EntityType.Builder<T> builder) {
		return Registry.register(Registries.ENTITY_TYPE, Nailoong.id(name), builder.build());
	}

	public static void registerModEntities() {
		Nailoong.LOGGER.info("Registering Mod Entities for " + Nailoong.MOD_ID);

		FabricDefaultAttributeRegistry.register(NAI_KID, NaiKidEntity.createNaiKidAttributes());
		FabricDefaultAttributeRegistry.register(NAI_WA, NaiWaEntity.createNaiWaAttributes());
		FabricDefaultAttributeRegistry.register(DOUNAI, DounaiEntity.createDounaiAttributes());
		FabricDefaultAttributeRegistry.register(NAI_DOG, NaiDogEntity.createNaiDogAttributes());
		FabricDefaultAttributeRegistry.register(SIGMA_BOSS, SigmaBossEntity.createSigmaBossAttributes());

		SpawnRestriction.register(
			NAI_KID,
			SpawnLocationTypes.ON_GROUND,
			Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
			HostileEntity::canSpawnInDark
		);
	}
}
