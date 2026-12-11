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
			createDefenseMap(),
			12,
			SoundEvents.ITEM_ARMOR_EQUIP_IRON,
			Suppliers.memoize(() -> Ingredient.ofItems(ModBlocks.NAILOONG_BLOCK)),
			List.of(new ArmorMaterial.Layer(Nailoong.id("nailoong_egg"))),
			1.0f,
			0.0f
		)
	);

	private static Map<ArmorItem.Type, Integer> createDefenseMap() {
		EnumMap<ArmorItem.Type, Integer> map = new EnumMap<>(ArmorItem.Type.class);
		map.put(ArmorItem.Type.BOOTS, 2);
		map.put(ArmorItem.Type.LEGGINGS, 6);
		map.put(ArmorItem.Type.CHESTPLATE, 7);
		map.put(ArmorItem.Type.HELMET, 2);
		map.put(ArmorItem.Type.BODY, 7);
		return map;
	}

	public static void registerModArmorMaterials() {
		Nailoong.LOGGER.info("Registering Armor Materials for " + Nailoong.MOD_ID);
	}
}
