package com.yuqixiaodong.nailong.item;

import com.yuqixiaodong.nailong.Nailoong;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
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

	public static final Item NAILOONG_GEM = registerItem("nailoong_gem", new Item(new Item.Settings()));
	public static final Item RAW_NAILOONG_EGG = registerItem("raw_nailoong_egg", new Item(new Item.Settings()));
	public static final Item NAILOONG_EGG = registerItem("nailoong_egg", new Item(new Item.Settings()));
	public static final Item YELLOW_PEACH = registerItem("yellow_peach", new Item(new Item.Settings().food(YELLOW_PEACH_FOOD)));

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
	}
}
