package com.yuqixiaodong.nailong.item;

import com.yuqixiaodong.nailong.Nailoong;
import com.yuqixiaodong.nailong.entity.ModEntities;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.jukebox.JukeboxSong;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.AxeItem;
import net.minecraft.item.HoeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.ShovelItem;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.SwordItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Rarity;

public class ModItems {
	private static final FoodComponent YELLOW_PEACH_FOOD = new FoodComponent.Builder()
		.nutrition(4)
		.saturationModifier(0.6f)
		.snack()
		.alwaysEdible()
		.statusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 300, 2), 1.0f)
		.statusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 1200, 1), 1.0f)
		.statusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 2400, 3), 1.0f)
		.build();

	private static final FoodComponent SPORT_DOG_PROTEIN_FOOD = new FoodComponent.Builder()
		.nutrition(2)
		.saturationModifier(0.2f)
		.alwaysEdible()
		.build();

	public static final RegistryKey<JukeboxSong> SIGMA_BGM_SONG = RegistryKey.of(
		RegistryKeys.JUKEBOX_SONG,
		Nailoong.id("sigma_bgm")
	);

	private static final int NAILOONG_EGG_ARMOR_DURABILITY_MULTIPLIER = 22;
	private static final int NAILOONG_GEM_ARMOR_DURABILITY_MULTIPLIER = 35;

	public static final Item NAILOONG_GEM = registerItem("nailoong_gem", new Item(new Item.Settings()));
	public static final Item NAILOONG_GEM_SHARD = registerItem("nailoong_gem_shard", new Item(new Item.Settings()));
	public static final Item RAW_NAILOONG_EGG = registerItem("raw_nailoong_egg", new Item(new Item.Settings()));
	public static final Item NAILOONG_EGG = registerItem("nailoong_egg", new Item(new Item.Settings()));
	public static final Item YELLOW_PEACH = registerItem("yellow_peach", new Item(new Item.Settings().food(YELLOW_PEACH_FOOD)));
	public static final Item ANTI_ASSIMILATION_POTION_1 = registerItem(
		"anti_assimilation_potion_1",
		new AntiAssimilationPotionItem(
			new Item.Settings().maxCount(16),
			1200,
			0,
			160,
			2.0f,
			"tooltip.nailoong.anti_assimilation_potion_1"
		)
	);
	public static final Item ANTI_ASSIMILATION_POTION_2 = registerItem(
		"anti_assimilation_potion_2",
		new AntiAssimilationPotionItem(
			new Item.Settings().maxCount(8),
			4800,
			0,
			240,
			4.0f,
			"tooltip.nailoong.anti_assimilation_potion_2"
		)
	);
	public static final Item ANTI_ASSIMILATION_POTION_3 = registerItem(
		"anti_assimilation_potion_3",
		new AntiAssimilationPotionItem(
			new Item.Settings().maxCount(4),
			9600,
			3000,
			500,
			6.0f,
			"tooltip.nailoong.anti_assimilation_potion_3"
		)
	);
	public static final Item DOUNAI_RAID_BREW = registerItem(
		"dounai_raid_brew",
		new RaidTriggerDrinkItem(new Item.Settings().maxCount(16))
	);
	public static final Item LETS_GAMBLE = registerItem(
		"lets_gamble",
		new LetsGambleItem(new Item.Settings())
	);
	public static final Item PROTEIN_POWDER = registerItem(
		"protein_powder",
		new ProteinPowderItem(new Item.Settings())
	);
	public static final Item CLUMPED_PROTEIN_POWDER = registerItem(
		"clumped_protein_powder",
		new ClumpedProteinPowderItem(new Item.Settings())
	);
	public static final Item SPORT_DOG_PROTEIN_POWDER = registerItem(
		"sport_dog_protein_powder",
		new SportDogProteinPowderItem(new Item.Settings().food(SPORT_DOG_PROTEIN_FOOD).fireproof())
	);
	public static final Item PROTEIN_CRYSTAL = registerItem(
		"protein_crystal",
		new ProteinCrystalItem(new Item.Settings().maxCount(1))
	);
	public static final Item SIGMA_RUIN_MAP = registerItem(
		"sigma_ruin_map",
		new SigmaRuinMapItem(new Item.Settings().maxCount(1))
	);
	public static final Item MUSIC_DISC_SIGMA = registerItem(
		"music_disc_sigma",
		new SigmaMusicDiscItem(new Item.Settings().maxCount(1).rarity(Rarity.RARE).jukeboxPlayable(SIGMA_BGM_SONG))
	);
	public static final Item NAI_KID_SPAWN_EGG = registerItem(
		"nai_kid_spawn_egg",
		new SpawnEggItem(ModEntities.NAI_KID, 0xF7DF7C, 0x3D4A2E, new Item.Settings())
	);
	public static final Item NAI_WA_SPAWN_EGG = registerItem(
		"nai_wa_spawn_egg",
		new SpawnEggItem(ModEntities.NAI_WA, 0xF5B91C, 0x4E8E43, new Item.Settings())
	);
	public static final Item DOUNAI_SPAWN_EGG = registerItem(
		"dounai_spawn_egg",
		new SpawnEggItem(ModEntities.DOUNAI, 0xF8CB46, 0x5A3F32, new Item.Settings())
	);
	public static final Item SIGMA_BOSS_SPAWN_EGG = registerItem(
		"sigma_boss_spawn_egg",
		new SpawnEggItem(ModEntities.SIGMA_BOSS, 0xF6C431, 0x6B3E17, new Item.Settings())
	);

	public static final Item NAILOONG_EGG_SWORD = registerItem(
		"nailoong_egg_sword",
		new SwordItem(
			ModToolMaterials.NAILOONG_EGG,
			new Item.Settings().attributeModifiers(
				SwordItem.createAttributeModifiers(ModToolMaterials.NAILOONG_EGG, 3, -2.4f)
			)
		)
	);
	public static final Item NAILOONG_EGG_PICKAXE = registerItem(
		"nailoong_egg_pickaxe",
		new PickaxeItem(
			ModToolMaterials.NAILOONG_EGG,
			new Item.Settings().attributeModifiers(
				PickaxeItem.createAttributeModifiers(ModToolMaterials.NAILOONG_EGG, 1.0f, -2.8f)
			)
		)
	);
	public static final Item NAILOONG_EGG_AXE = registerItem(
		"nailoong_egg_axe",
		new AxeItem(
			ModToolMaterials.NAILOONG_EGG,
			new Item.Settings().attributeModifiers(
				AxeItem.createAttributeModifiers(ModToolMaterials.NAILOONG_EGG, 5.5f, -3.05f)
			)
		)
	);
	public static final Item NAILOONG_EGG_SHOVEL = registerItem(
		"nailoong_egg_shovel",
		new ShovelItem(
			ModToolMaterials.NAILOONG_EGG,
			new Item.Settings().attributeModifiers(
				ShovelItem.createAttributeModifiers(ModToolMaterials.NAILOONG_EGG, 1.5f, -3.0f)
			)
		)
	);
	public static final Item NAILOONG_EGG_HOE = registerItem(
		"nailoong_egg_hoe",
		new HoeItem(
			ModToolMaterials.NAILOONG_EGG,
			new Item.Settings().attributeModifiers(
				HoeItem.createAttributeModifiers(ModToolMaterials.NAILOONG_EGG, -2.5f, -0.5f)
			)
		)
	);

	public static final Item NAILOONG_EGG_HELMET = registerArmor("nailoong_egg_helmet", ModArmorMaterials.NAILOONG_EGG, ArmorItem.Type.HELMET, NAILOONG_EGG_ARMOR_DURABILITY_MULTIPLIER);
	public static final Item NAILOONG_EGG_CHESTPLATE = registerArmor("nailoong_egg_chestplate", ModArmorMaterials.NAILOONG_EGG, ArmorItem.Type.CHESTPLATE, NAILOONG_EGG_ARMOR_DURABILITY_MULTIPLIER);
	public static final Item NAILOONG_EGG_LEGGINGS = registerArmor("nailoong_egg_leggings", ModArmorMaterials.NAILOONG_EGG, ArmorItem.Type.LEGGINGS, NAILOONG_EGG_ARMOR_DURABILITY_MULTIPLIER);
	public static final Item NAILOONG_EGG_BOOTS = registerArmor("nailoong_egg_boots", ModArmorMaterials.NAILOONG_EGG, ArmorItem.Type.BOOTS, NAILOONG_EGG_ARMOR_DURABILITY_MULTIPLIER);

	public static final Item NAILOONG_GEM_SWORD = registerItem(
		"nailoong_gem_sword",
		new SwordItem(
			ModToolMaterials.NAILOONG_GEM,
			new Item.Settings().attributeModifiers(
				SwordItem.createAttributeModifiers(ModToolMaterials.NAILOONG_GEM, 3, -2.4f)
			)
		)
	);
	public static final Item NAILOONG_GEM_PICKAXE = registerItem(
		"nailoong_gem_pickaxe",
		new PickaxeItem(
			ModToolMaterials.NAILOONG_GEM,
			new Item.Settings().attributeModifiers(
				PickaxeItem.createAttributeModifiers(ModToolMaterials.NAILOONG_GEM, 1.0f, -2.8f)
			)
		)
	);
	public static final Item NAILOONG_GEM_AXE = registerItem(
		"nailoong_gem_axe",
		new AxeItem(
			ModToolMaterials.NAILOONG_GEM,
			new Item.Settings().attributeModifiers(
				AxeItem.createAttributeModifiers(ModToolMaterials.NAILOONG_GEM, 5.0f, -3.0f)
			)
		)
	);
	public static final Item NAILOONG_GEM_SHOVEL = registerItem(
		"nailoong_gem_shovel",
		new ShovelItem(
			ModToolMaterials.NAILOONG_GEM,
			new Item.Settings().attributeModifiers(
				ShovelItem.createAttributeModifiers(ModToolMaterials.NAILOONG_GEM, 1.5f, -3.0f)
			)
		)
	);
	public static final Item NAILOONG_GEM_HOE = registerItem(
		"nailoong_gem_hoe",
		new HoeItem(
			ModToolMaterials.NAILOONG_GEM,
			new Item.Settings().attributeModifiers(
				HoeItem.createAttributeModifiers(ModToolMaterials.NAILOONG_GEM, -3.5f, 0.0f)
			)
		)
	);

	public static final Item NAILOONG_GEM_HELMET = registerArmor("nailoong_gem_helmet", ModArmorMaterials.NAILOONG_GEM, ArmorItem.Type.HELMET, NAILOONG_GEM_ARMOR_DURABILITY_MULTIPLIER);
	public static final Item NAILOONG_GEM_CHESTPLATE = registerArmor("nailoong_gem_chestplate", ModArmorMaterials.NAILOONG_GEM, ArmorItem.Type.CHESTPLATE, NAILOONG_GEM_ARMOR_DURABILITY_MULTIPLIER);
	public static final Item NAILOONG_GEM_LEGGINGS = registerArmor("nailoong_gem_leggings", ModArmorMaterials.NAILOONG_GEM, ArmorItem.Type.LEGGINGS, NAILOONG_GEM_ARMOR_DURABILITY_MULTIPLIER);
	public static final Item NAILOONG_GEM_BOOTS = registerArmor("nailoong_gem_boots", ModArmorMaterials.NAILOONG_GEM, ArmorItem.Type.BOOTS, NAILOONG_GEM_ARMOR_DURABILITY_MULTIPLIER);

	private static Item registerArmor(
		String name,
		RegistryEntry<net.minecraft.item.ArmorMaterial> material,
		ArmorItem.Type type,
		int durabilityMultiplier
	) {
		return registerItem(
			name,
			new ArmorItem(
				material,
				type,
				new Item.Settings().maxDamage(type.getMaxDamage(durabilityMultiplier))
			)
		);
	}

	private static Item registerItem(String name, Item item) {
		return Registry.register(Registries.ITEM, Nailoong.id(name), item);
	}

	public static void registerModItems() {
		Nailoong.LOGGER.info("Registering Mod Items for " + Nailoong.MOD_ID);

		ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS).register(entries -> {
			entries.add(NAILOONG_GEM);
			entries.add(NAILOONG_GEM_SHARD);
			entries.add(RAW_NAILOONG_EGG);
			entries.add(NAILOONG_EGG);
			entries.add(LETS_GAMBLE);
			entries.add(PROTEIN_POWDER);
			entries.add(CLUMPED_PROTEIN_POWDER);
			entries.add(SPORT_DOG_PROTEIN_POWDER);
		});

		ItemGroupEvents.modifyEntriesEvent(ItemGroups.FOOD_AND_DRINK).register(entries -> {
			entries.add(YELLOW_PEACH);
			entries.add(ANTI_ASSIMILATION_POTION_1);
			entries.add(ANTI_ASSIMILATION_POTION_2);
			entries.add(ANTI_ASSIMILATION_POTION_3);
			entries.add(DOUNAI_RAID_BREW);
			entries.add(SPORT_DOG_PROTEIN_POWDER);
		});

		ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> {
			entries.add(NAILOONG_EGG_PICKAXE);
			entries.add(NAILOONG_EGG_AXE);
			entries.add(NAILOONG_EGG_SHOVEL);
			entries.add(NAILOONG_EGG_HOE);
			entries.add(NAILOONG_GEM_PICKAXE);
			entries.add(NAILOONG_GEM_AXE);
			entries.add(NAILOONG_GEM_SHOVEL);
			entries.add(NAILOONG_GEM_HOE);
			entries.add(SIGMA_RUIN_MAP);
			entries.add(MUSIC_DISC_SIGMA);
		});

		ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(entries -> {
			entries.add(NAILOONG_EGG_SWORD);
			entries.add(NAILOONG_EGG_AXE);
			entries.add(NAILOONG_EGG_HELMET);
			entries.add(NAILOONG_EGG_CHESTPLATE);
			entries.add(NAILOONG_EGG_LEGGINGS);
			entries.add(NAILOONG_EGG_BOOTS);
			entries.add(NAILOONG_GEM_SWORD);
			entries.add(NAILOONG_GEM_AXE);
			entries.add(NAILOONG_GEM_HELMET);
			entries.add(NAILOONG_GEM_CHESTPLATE);
			entries.add(NAILOONG_GEM_LEGGINGS);
			entries.add(NAILOONG_GEM_BOOTS);
			entries.add(PROTEIN_CRYSTAL);
		});

		ItemGroupEvents.modifyEntriesEvent(ItemGroups.SPAWN_EGGS).register(entries -> {
			entries.add(NAI_KID_SPAWN_EGG);
			entries.add(NAI_WA_SPAWN_EGG);
			entries.add(DOUNAI_SPAWN_EGG);
			entries.add(SIGMA_BOSS_SPAWN_EGG);
		});
	}
}
