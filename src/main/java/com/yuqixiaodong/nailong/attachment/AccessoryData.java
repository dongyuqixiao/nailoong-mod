package com.yuqixiaodong.nailong.attachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 零前置内置专属饰品槽位及主动技能状态（当前启用 1 格，结构预留扩展至 2~3 格）。
 *
 * @param slots                 定长饰品物品列表
 * @param overloadTicks         「借命过载」剩余激活刻数
 * @param overloadCooldownTicks 「借命过载」剩余冷却刻数
 */
public record AccessoryData(
	List<ItemStack> slots,
	int overloadTicks,
	int overloadCooldownTicks
) {
	public static final int ACTIVE_SLOT_COUNT = 1;
	public static final int MAX_RESERVED_SLOTS = 3;

	public static final AccessoryData EMPTY = new AccessoryData(
		Collections.nCopies(ACTIVE_SLOT_COUNT, ItemStack.EMPTY),
		0,
		0
	);

	public static final Codec<AccessoryData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
		ItemStack.OPTIONAL_CODEC.listOf().optionalFieldOf("slots", List.of()).forGetter(AccessoryData::slots),
		Codec.INT.optionalFieldOf("overload_ticks", 0).forGetter(AccessoryData::overloadTicks),
		Codec.INT.optionalFieldOf("overload_cooldown_ticks", 0).forGetter(AccessoryData::overloadCooldownTicks)
	).apply(instance, AccessoryData::new));

	public AccessoryData {
		List<ItemStack> normalized = new ArrayList<>(ACTIVE_SLOT_COUNT);
		for (int i = 0; i < ACTIVE_SLOT_COUNT; i++) {
			ItemStack raw = (slots != null && i < slots.size() && slots.get(i) != null) ? slots.get(i) : ItemStack.EMPTY;
			normalized.add(raw.isEmpty() ? ItemStack.EMPTY : raw.copy());
		}
		slots = List.copyOf(normalized);
		overloadTicks = Math.max(0, overloadTicks);
		overloadCooldownTicks = Math.max(0, overloadCooldownTicks);
	}

	public ItemStack getSlot(int index) {
		if (index < 0 || index >= this.slots.size()) {
			return ItemStack.EMPTY;
		}
		return this.slots.get(index);
	}

	public AccessoryData withSlot(int index, ItemStack stack) {
		if (index < 0 || index >= ACTIVE_SLOT_COUNT) {
			return this;
		}
		List<ItemStack> updated = new ArrayList<>(this.slots);
		updated.set(index, stack == null || stack.isEmpty() ? ItemStack.EMPTY : stack.copy());
		return new AccessoryData(updated, this.overloadTicks, this.overloadCooldownTicks);
	}

	public AccessoryData withOverload(int newOverloadTicks, int newCooldownTicks) {
		return new AccessoryData(this.slots, newOverloadTicks, newCooldownTicks);
	}

	public AccessoryData withClearedSlots() {
		return new AccessoryData(Collections.nCopies(ACTIVE_SLOT_COUNT, ItemStack.EMPTY), this.overloadTicks, this.overloadCooldownTicks);
	}
}
