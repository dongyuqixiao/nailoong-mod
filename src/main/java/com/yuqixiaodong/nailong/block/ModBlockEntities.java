package com.yuqixiaodong.nailong.block;

import com.yuqixiaodong.nailong.Nailoong;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public class ModBlockEntities {
	public static final BlockEntityType<NaiDogEggBlockEntity> NAI_DOG_EGG = Registry.register(
		Registries.BLOCK_ENTITY_TYPE,
		Nailoong.id("nai_dog_egg"),
		FabricBlockEntityTypeBuilder.create(NaiDogEggBlockEntity::new, ModBlocks.NAI_DOG_EGG).build()
	);

	public static final BlockEntityType<SigmaTrialAltarBlockEntity> SIGMA_TRIAL_ALTAR = Registry.register(
		Registries.BLOCK_ENTITY_TYPE,
		Nailoong.id("sigma_trial_altar"),
		FabricBlockEntityTypeBuilder.create(SigmaTrialAltarBlockEntity::new, ModBlocks.SIGMA_TRIAL_ALTAR).build()
	);

	public static void registerModBlockEntities() {
		Nailoong.LOGGER.info("Registering Mod Block Entities for " + Nailoong.MOD_ID);
	}
}
