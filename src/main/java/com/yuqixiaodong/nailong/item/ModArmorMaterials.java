package com.yuqixiaodong.nailong.item;

import com.google.common.base.Suppliers;
import com.yuqixiaodong.nailong.Nailoong;
import com.yuqixiaodong.nailong.block.ModBlocks;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvents;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class ModArmorMaterials {
	public static final RegistryEntry<ArmorMaterial> NAILOONG_EGG = Registry.registerReference(
		Registries.ARMOR_MATERIAL,
		Nailoong.id("nailoong_egg"),
		new ArmorMaterial(
			createDefenseMap(2, 6, 7, 2, 7),
			12,
			SoundEvents.ITEM_ARMOR_EQUIP_IRON,
			Suppliers.memoize(() -> Ingredient.ofItems(ModBlocks.NAILOONG_BLOCK)),
			List.of(new ArmorMaterial.Layer(Nailoong.id("nailoong_egg"))),
			1.0f,
			0.0f
		)
	);

	public static final RegistryEntry<ArmorMaterial> NAILOONG_GEM = Registry.registerReference(
		Registries.ARMOR_MATERIAL,
		Nailoong.id("nailoong_gem"),
		new ArmorMaterial(
			createDefenseMap(3, 6, 8, 3, 10),
			15,
			SoundEvents.ITEM_ARMOR_EQUIP_DIAMOND,
			Suppliers.memoize(() -> Ingredient.ofItems(ModItems.NAILOONG_GEM)),
			List.of(new ArmorMaterial.Layer(Nailoong.id("nailoong_gem"))),
			2.5f,
			0.05f
		)
	);

	private static Map<ArmorItem.Type, Integer> createDefenseMap(int boots, int leggings, int chestplate, int helmet, int body) {
		EnumMap<ArmorItem.Type, Integer> map = new EnumMap<>(ArmorItem.Type.class);
		map.put(ArmorItem.Type.BOOTS, boots);
		map.put(ArmorItem.Type.LEGGINGS, leggings);
		map.put(ArmorItem.Type.CHESTPLATE, chestplate);
		map.put(ArmorItem.Type.HELMET, helmet);
		map.put(ArmorItem.Type.BODY, body);
		return map;
	}

	public static void registerModArmorMaterials() {
		Nailoong.LOGGER.info("Registering Armor Materials for " + Nailoong.MOD_ID);
	}
}
