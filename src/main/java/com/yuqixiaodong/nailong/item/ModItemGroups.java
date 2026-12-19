package com.yuqixiaodong.nailong.item;

import com.yuqixiaodong.nailong.Nailoong;
import com.yuqixiaodong.nailong.block.ModBlocks;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.text.Text;

public class ModItemGroups {
	public static final RegistryKey<ItemGroup> NAILOONG_GROUP_KEY = RegistryKey.of(
		RegistryKeys.ITEM_GROUP,
		Nailoong.id("nailoong_group")
	);

	public static final ItemGroup NAILOONG_GROUP = Registry.register(
		Registries.ITEM_GROUP,
		NAILOONG_GROUP_KEY,
		FabricItemGroup.builder()
			.icon(() -> new ItemStack(ModItems.NAILOONG_GEM))
			.displayName(Text.translatable("itemgroup.nailoong.nailoong_group"))
			.entries((displayContext, entries) -> {
				entries.add(ModItems.NAILOONG_GEM);
				entries.add(ModItems.NAILOONG_GEM_SHARD);
				entries.add(ModItems.RAW_NAILOONG_EGG);
				entries.add(ModItems.NAILOONG_EGG);
				entries.add(ModItems.YELLOW_PEACH);
				entries.add(ModItems.ANTI_ASSIMILATION_POTION_1);
				entries.add(ModItems.ANTI_ASSIMILATION_POTION_2);
				entries.add(ModItems.ANTI_ASSIMILATION_POTION_3);
				entries.add(ModItems.DOUNAI_RAID_BREW);
				entries.add(ModItems.LETS_GAMBLE);
				entries.add(ModItems.PROTEIN_POWDER);
				entries.add(ModItems.CLUMPED_PROTEIN_POWDER);
				entries.add(ModItems.SPORT_DOG_PROTEIN_POWDER);
				entries.add(ModItems.PROTEIN_CRYSTAL);
				entries.add(ModItems.SIGMA_RUIN_MAP);
				entries.add(ModItems.MUSIC_DISC_SIGMA);
				entries.add(ModItems.NAILOONG_EGG_SWORD);
				entries.add(ModItems.NAILOONG_EGG_PICKAXE);
				entries.add(ModItems.NAILOONG_EGG_AXE);
				entries.add(ModItems.NAILOONG_EGG_SHOVEL);
				entries.add(ModItems.NAILOONG_EGG_HOE);
				entries.add(ModItems.NAILOONG_EGG_HELMET);
				entries.add(ModItems.NAILOONG_EGG_CHESTPLATE);
				entries.add(ModItems.NAILOONG_EGG_LEGGINGS);
				entries.add(ModItems.NAILOONG_EGG_BOOTS);
				entries.add(ModItems.NAILOONG_GEM_SWORD);
				entries.add(ModItems.NAILOONG_GEM_PICKAXE);
				entries.add(ModItems.NAILOONG_GEM_AXE);
				entries.add(ModItems.NAILOONG_GEM_SHOVEL);
				entries.add(ModItems.NAILOONG_GEM_HOE);
				entries.add(ModItems.NAILOONG_GEM_HELMET);
				entries.add(ModItems.NAILOONG_GEM_CHESTPLATE);
				entries.add(ModItems.NAILOONG_GEM_LEGGINGS);
				entries.add(ModItems.NAILOONG_GEM_BOOTS);
				entries.add(ModBlocks.NAILOONG_BLOCK);
				entries.add(ModBlocks.NAILOONG_ORE);
				entries.add(ModBlocks.DEEPSLATE_NAILOONG_ORE);
				entries.add(ModBlocks.NAILOONG_GEM_ORE);
				entries.add(ModBlocks.DEEPSLATE_NAILOONG_GEM_ORE);
				entries.add(ModBlocks.NAILOONG_CHUNKS);
				entries.add(ModBlocks.NAI_DOG_EGG);
				entries.add(ModBlocks.SIGMA_RUIN_BRICK);
				entries.add(ModBlocks.SIGMA_RUIN_PILLAR);
				entries.add(ModBlocks.SIGMA_RUIN_GLOW_BRICK);
				entries.add(ModBlocks.AMBER_CRYSTAL_BARRIER);
				entries.add(ModBlocks.SIGMA_TRIAL_ALTAR);
				entries.add(ModItems.NAI_KID_SPAWN_EGG);
				entries.add(ModItems.NAI_WA_SPAWN_EGG);
				entries.add(ModItems.DOUNAI_SPAWN_EGG);
				entries.add(ModItems.SIGMA_BOSS_SPAWN_EGG);
			})
			.build()
	);

	public static void registerItemGroups() {
		Nailoong.LOGGER.info("Registering Item Groups for " + Nailoong.MOD_ID);
	}
}
