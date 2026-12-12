package com.yuqixiaodong.nailong.world;

import com.yuqixiaodong.nailong.Nailoong;
import com.yuqixiaodong.nailong.entity.ModEntities;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.feature.PlacedFeature;

public class ModWorldGeneration {
	public static final RegistryKey<PlacedFeature> NAILOONG_ORE_UPPER_KEY = registerKey("nailoong_ore_upper");
	public static final RegistryKey<PlacedFeature> NAILOONG_ORE_MIDDLE_KEY = registerKey("nailoong_ore_middle");
	public static final RegistryKey<PlacedFeature> NAILOONG_ORE_SMALL_KEY = registerKey("nailoong_ore_small");
	public static final RegistryKey<PlacedFeature> NAILOONG_GEM_ORE_SMALL_KEY = registerKey("nailoong_gem_ore_small");
	public static final RegistryKey<PlacedFeature> NAILOONG_GEM_ORE_BURIED_KEY = registerKey("nailoong_gem_ore_buried");
	public static final RegistryKey<PlacedFeature> NAILOONG_GEM_ORE_LARGE_KEY = registerKey("nailoong_gem_ore_large");

	private static RegistryKey<PlacedFeature> registerKey(String name) {
		return RegistryKey.of(RegistryKeys.PLACED_FEATURE, Nailoong.id(name));
	}

	public static void generateModWorldGen() {
		Nailoong.LOGGER.info("Registering World Generation for " + Nailoong.MOD_ID);

		BiomeModifications.addFeature(
			BiomeSelectors.foundInOverworld(),
			GenerationStep.Feature.UNDERGROUND_ORES,
			NAILOONG_ORE_UPPER_KEY
		);
		BiomeModifications.addFeature(
			BiomeSelectors.foundInOverworld(),
			GenerationStep.Feature.UNDERGROUND_ORES,
			NAILOONG_ORE_MIDDLE_KEY
		);
		BiomeModifications.addFeature(
			BiomeSelectors.foundInOverworld(),
			GenerationStep.Feature.UNDERGROUND_ORES,
			NAILOONG_ORE_SMALL_KEY
		);
		BiomeModifications.addFeature(
			BiomeSelectors.foundInOverworld(),
			GenerationStep.Feature.UNDERGROUND_ORES,
			NAILOONG_GEM_ORE_SMALL_KEY
		);
		BiomeModifications.addFeature(
			BiomeSelectors.foundInOverworld(),
			GenerationStep.Feature.UNDERGROUND_ORES,
			NAILOONG_GEM_ORE_BURIED_KEY
		);
		BiomeModifications.addFeature(
			BiomeSelectors.foundInOverworld(),
			GenerationStep.Feature.UNDERGROUND_ORES,
			NAILOONG_GEM_ORE_LARGE_KEY
		);

		// 仅奶娃在主世界刷僵尸生物群系的夜晚与洞穴自然刷新（严禁给奶蛙加任何野外刷新）
		BiomeModifications.addSpawn(
			BiomeSelectors.foundInOverworld().and(BiomeSelectors.spawnsOneOf(EntityType.ZOMBIE)),
			SpawnGroup.MONSTER,
			ModEntities.NAI_KID,
			55,
			1,
			3
		);
	}
}
