package com.yuqixiaodong.nailong.item;

import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

/**
 * 蛋白结晶：0~4 层同化梯度近战强化 + Z 键主动技能「借命过载」专属饰品。
 */
public class ProteinCrystalItem extends NailoongAccessoryItem {
	public ProteinCrystalItem(Settings settings) {
		super(settings);
	}

	@Override
	public boolean hasGlint(ItemStack stack) {
		return true;
	}

	@Override
	public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
		tooltip.add(Text.translatable("tooltip.nailoong.protein_crystal.slot_hint").formatted(Formatting.GOLD));
		tooltip.add(Text.translatable("tooltip.nailoong.protein_crystal.passive_header").formatted(Formatting.YELLOW));
		tooltip.add(Text.translatable("tooltip.nailoong.protein_crystal.stage_1").formatted(Formatting.GRAY));
		tooltip.add(Text.translatable("tooltip.nailoong.protein_crystal.stage_2").formatted(Formatting.GRAY));
		tooltip.add(Text.translatable("tooltip.nailoong.protein_crystal.stage_3").formatted(Formatting.GOLD));
		tooltip.add(Text.translatable("tooltip.nailoong.protein_crystal.stage_4").formatted(Formatting.GOLD));
		tooltip.add(Text.translatable("tooltip.nailoong.protein_crystal.active_header").formatted(Formatting.LIGHT_PURPLE));
		tooltip.add(Text.translatable("tooltip.nailoong.protein_crystal.active_desc").formatted(Formatting.GRAY));
		tooltip.add(Text.translatable("tooltip.nailoong.protein_crystal.active_backlash").formatted(Formatting.RED));
	}
}
