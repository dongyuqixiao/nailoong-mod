package com.yuqixiaodong.nailong.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

/**
 * 猛奶-Sigma 战斗 BGM 音乐唱片（基于 MC 1.21.1 Data Component JukeboxPlayable）。
 */
public class SigmaMusicDiscItem extends Item {
	public SigmaMusicDiscItem(Settings settings) {
		super(settings);
	}

	@Override
	public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
		tooltip.add(Text.translatable("tooltip.nailoong.music_disc_sigma.flavor").formatted(Formatting.GOLD, Formatting.ITALIC));
	}
}
