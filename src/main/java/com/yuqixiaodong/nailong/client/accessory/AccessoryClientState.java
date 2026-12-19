package com.yuqixiaodong.nailong.client.accessory;

import net.minecraft.item.ItemStack;

/**
 * 客户端缓存的专属饰品槽与借命过载状态，供 HUD 实时渲染使用。
 */
public final class AccessoryClientState {
	private static ItemStack slot0 = ItemStack.EMPTY;
	private static int overloadTicks = 0;
	private static int overloadCooldownTicks = 0;
	private static int assimilationTicks = 0;

	private AccessoryClientState() {
	}

	public static void applySync(ItemStack syncedSlot0, int overload, int cooldown, int assimilation) {
		slot0 = syncedSlot0 == null || syncedSlot0.isEmpty() ? ItemStack.EMPTY : syncedSlot0.copy();
		overloadTicks = Math.max(0, overload);
		overloadCooldownTicks = Math.max(0, cooldown);
		assimilationTicks = Math.max(0, assimilation);
	}

	public static void reset() {
		slot0 = ItemStack.EMPTY;
		overloadTicks = 0;
		overloadCooldownTicks = 0;
		assimilationTicks = 0;
	}

	public static ItemStack getSlot0() {
		return slot0;
	}

	public static int getOverloadTicks() {
		return overloadTicks;
	}

	public static int getOverloadCooldownTicks() {
		return overloadCooldownTicks;
	}

	public static int getAssimilationTicks() {
		return assimilationTicks;
	}

	public static int getAssimilationStage() {
		return Math.min(4, assimilationTicks / 4800);
	}
}
