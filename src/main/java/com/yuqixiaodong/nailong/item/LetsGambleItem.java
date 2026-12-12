package com.yuqixiaodong.nailong.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

public class LetsGambleItem extends Item {
	public LetsGambleItem(Settings settings) {
		super(settings);
	}

	@Override
	public boolean hasGlint(ItemStack stack) {
		return true;
	}

	@Override
	public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
		tooltip.add(Text.translatable("tooltip.nailoong.lets_gamble").formatted(Formatting.LIGHT_PURPLE));
		tooltip.add(Text.translatable("tooltip.nailoong.lets_gamble.flavor").formatted(Formatting.GOLD, Formatting.ITALIC));
	}
}
