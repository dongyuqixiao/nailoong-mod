package com.yuqixiaodong.nailong.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

/**
 * 结块蛋白粉：猛奶-Sigma 固定掉落物，用于合成蛋白结晶或在豆奶 Lv.5 折价兑换新鲜蛋白粉。
 */
public class ClumpedProteinPowderItem extends Item {
	public ClumpedProteinPowderItem(Settings settings) {
		super(settings);
	}

	@Override
	public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
		tooltip.add(Text.translatable("tooltip.nailoong.clumped_protein_powder").formatted(Formatting.GOLD));
	}
}
