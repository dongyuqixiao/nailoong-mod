package com.yuqixiaodong.nailong.item;

import com.yuqixiaodong.nailong.Nailoong;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public class ModItems {
	public static final Item NAILOONG_GEM = registerItem("nailoong_gem", new Item(new Item.Settings()));
	public static final Item NAILOONG_EGG = registerItem("nailoong_egg", new Item(new Item.Settings()));

	private static Item registerItem(String name, Item item) {
		return Registry.register(Registries.ITEM, Nailoong.id(name), item);
	}

	public static void registerModItems() {
		Nailoong.LOGGER.info("Registering Mod Items for " + Nailoong.MOD_ID);

		ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS).register(entries -> {
			entries.add(NAILOONG_GEM);
			entries.add(NAILOONG_EGG);
		});
	}
}
