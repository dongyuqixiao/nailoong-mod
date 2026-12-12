package com.yuqixiaodong.nailong.item;

import com.yuqixiaodong.nailong.effect.ModStatusEffects;
import net.minecraft.advancement.criterion.Criteria;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsage;
import net.minecraft.item.Items;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.stat.Stats;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.UseAction;
import net.minecraft.world.World;

import java.util.List;

public class RaidTriggerDrinkItem extends Item {
	private static final int DRINK_DURATION_TICKS = 32;
	public static final int RAID_OMEN_DURATION_TICKS = 12000;

	public RaidTriggerDrinkItem(Settings settings) {
		super(settings);
	}

	@Override
	public int getMaxUseTime(ItemStack stack, LivingEntity user) {
		return DRINK_DURATION_TICKS;
	}

	@Override
	public UseAction getUseAction(ItemStack stack) {
		return UseAction.DRINK;
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		return ItemUsage.consumeHeldItem(world, user, hand);
	}

	@Override
	public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
		super.finishUsing(stack, world, user);
		if (user instanceof ServerPlayerEntity serverPlayer) {
			Criteria.CONSUME_ITEM.trigger(serverPlayer, stack);
			serverPlayer.incrementStat(Stats.USED.getOrCreateStat(this));
			serverPlayer.addStatusEffect(new StatusEffectInstance(
				ModStatusEffects.DOUNAI_RAID_OMEN,
				RAID_OMEN_DURATION_TICKS,
				0,
				false,
				true,
				true
			));
			serverPlayer.sendMessage(Text.translatable("message.nailoong.dounai_raid_brew.drank"), true);
		}
		if (user instanceof PlayerEntity player) {
			return ItemUsage.exchangeStack(stack, player, new ItemStack(Items.GLASS_BOTTLE));
		}
		return stack;
	}

	@Override
	public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
		tooltip.add(Text.translatable("tooltip.nailoong.dounai_raid_brew").formatted(Formatting.GOLD));
	}
}
