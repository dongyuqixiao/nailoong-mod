package com.yuqixiaodong.nailong.item;

import com.yuqixiaodong.nailong.Nailoong;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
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
import net.minecraft.item.SwordItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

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

	private static final int NAILOONG_EGG_ARMOR_DURABILITY_MULTIPLIER = 22;

	public static final Item NAILOONG_GEM = registerItem("nailoong_gem", new Item(new Item.Settings()));
	public static final Item RAW_NAILOONG_EGG = registerItem("raw_nailoong_egg", new Item(new Item.Settings()));
	public static final Item NAILOONG_EGG = registerItem("nailoong_egg", new Item(new Item.Settings()));
	public static final Item YELLOW_PEACH = registerItem("yellow_peach", new Item(new Item.Settings().food(YELLOW_PEACH_FOOD)));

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

	public static final Item NAILOONG_EGG_HELMET = registerArmor("nailoong_egg_helmet", ArmorItem.Type.HELMET);
	public static final Item NAILOONG_EGG_CHESTPLATE = registerArmor("nailoong_egg_chestplate", ArmorItem.Type.CHESTPLATE);
	public static final Item NAILOONG_EGG_LEGGINGS = registerArmor("nailoong_egg_leggings", ArmorItem.Type.LEGGINGS);
	public static final Item NAILOONG_EGG_BOOTS = registerArmor("nailoong_egg_boots", ArmorItem.Type.BOOTS);

	private static Item registerArmor(String name, ArmorItem.Type type) {
		return registerItem(
			name,
			new ArmorItem(
				ModArmorMaterials.NAILOONG_EGG,
				type,
				new Item.Settings().maxDamage(type.getMaxDamage(NAILOONG_EGG_ARMOR_DURABILITY_MULTIPLIER))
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
			entries.add(RAW_NAILOONG_EGG);
			entries.add(NAILOONG_EGG);
		});

		ItemGroupEvents.modifyEntriesEvent(ItemGroups.FOOD_AND_DRINK).register(entries -> {
			entries.add(YELLOW_PEACH);
		});

		ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> {
			entries.add(NAILOONG_EGG_PICKAXE);
			entries.add(NAILOONG_EGG_AXE);
			entries.add(NAILOONG_EGG_SHOVEL);
			entries.add(NAILOONG_EGG_HOE);
		});

		ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(entries -> {
			entries.add(NAILOONG_EGG_SWORD);
			entries.add(NAILOONG_EGG_AXE);
			entries.add(NAILOONG_EGG_HELMET);
			entries.add(NAILOONG_EGG_CHESTPLATE);
			entries.add(NAILOONG_EGG_LEGGINGS);
			entries.add(NAILOONG_EGG_BOOTS);
		});
	}
}
