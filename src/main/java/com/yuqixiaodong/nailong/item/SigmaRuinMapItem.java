package com.yuqixiaodong.nailong.item;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

import java.util.List;

/**
 * Sigma 遗迹探险地图：批次 1 安全占位探险道具（避免主线程搜索尚未注册的遗迹结构导致卡死），
 * 将于批次 4 接入真实地下双层遗迹结构定位。
 */
public class SigmaRuinMapItem extends Item {
	public SigmaRuinMapItem(Settings settings) {
		super(settings);
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		ItemStack stack = user.getStackInHand(hand);
		if (!world.isClient) {
			user.sendMessage(Text.translatable("message.nailoong.sigma_ruin_map.pending").formatted(Formatting.GOLD), true);
		}
		return TypedActionResult.success(stack, world.isClient);
	}

	@Override
	public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
		tooltip.add(Text.translatable("tooltip.nailoong.sigma_ruin_map.desc").formatted(Formatting.GOLD));
		tooltip.add(Text.translatable("tooltip.nailoong.sigma_ruin_map.hint").formatted(Formatting.GRAY));
	}
}
