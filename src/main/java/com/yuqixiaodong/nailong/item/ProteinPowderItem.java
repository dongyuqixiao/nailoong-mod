package com.yuqixiaodong.nailong.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

/**
 * 蛋白粉：批次 4 用于右键重燃 Sigma 试炼祭坛。
 */
public class ProteinPowderItem extends Item {
	public ProteinPowderItem(Settings settings) {
		super(settings);
	}

	@Override
	public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
		tooltip.add(Text.translatable("tooltip.nailoong.protein_powder.flavor").formatted(Formatting.YELLOW, Formatting.ITALIC));
		tooltip.add(Text.translatable("tooltip.nailoong.protein_powder.usage").formatted(Formatting.GRAY));
	}
}
