package com.yuqixiaodong.nailong.trade;

import net.minecraft.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/**
 * Immutable definition of a single fixed trade slot offered by Dounai.
 */
public record DounaiTradeOffer(
	int index,
	int unlockLevel,
	OfferKind kind,
	Supplier<ItemStack> costASupplier,
	Supplier<ItemStack> costBSupplier,
	Supplier<ItemStack> outputSupplier,
	Supplier<ItemStack> displayIconSupplier,
	int gambleChancePercent,
	int xpReward,
	@Nullable String comingSoonLabelKey,
	@Nullable String comingSoonTooltipKey
) {
	public enum OfferKind {
		NORMAL,
		FAKE_GAG,
		COMING_SOON
	}

	public ItemStack createCostA() {
		ItemStack stack = this.costASupplier.get();
		return stack == null ? ItemStack.EMPTY : stack.copy();
	}

	public ItemStack createCostB() {
		ItemStack stack = this.costBSupplier.get();
		return stack == null ? ItemStack.EMPTY : stack.copy();
	}

	public ItemStack createOutput() {
		ItemStack stack = this.outputSupplier.get();
		return stack == null ? ItemStack.EMPTY : stack.copy();
	}

	public ItemStack createDisplayOutput() {
		if (this.kind == OfferKind.COMING_SOON) {
			ItemStack stack = this.displayIconSupplier.get();
			return stack == null ? ItemStack.EMPTY : stack.copy();
		}
		return createOutput();
	}

	public boolean hasCostA() {
		return !createCostA().isEmpty();
	}

	public boolean hasCostB() {
		return !createCostB().isEmpty();
	}

	public boolean isGambleable() {
		return this.kind == OfferKind.NORMAL && this.gambleChancePercent > 0;
	}

	public boolean isComingSoon() {
		return this.kind == OfferKind.COMING_SOON;
	}

	public boolean isFakeGag() {
		return this.kind == OfferKind.FAKE_GAG;
	}
}
