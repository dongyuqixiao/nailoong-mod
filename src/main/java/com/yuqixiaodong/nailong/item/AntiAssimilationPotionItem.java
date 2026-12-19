package com.yuqixiaodong.nailong.item;

import com.yuqixiaodong.nailong.assimilation.NailoongAssimilationManager;
import net.minecraft.advancement.criterion.Criteria;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsage;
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

public class AntiAssimilationPotionItem extends Item {
	private static final int DRINK_DURATION_TICKS = 32;

	private final int reduceTicks;
	private final int freezeTicks;
	private final int cooldownTicks;
	private final float healAmount;
	private final String tooltipKey;

	public AntiAssimilationPotionItem(
		Settings settings,
		int reduceTicks,
		int freezeTicks,
		int cooldownTicks,
		float healAmount,
		String tooltipKey
	) {
		super(settings);
		this.reduceTicks = reduceTicks;
		this.freezeTicks = freezeTicks;
		this.cooldownTicks = cooldownTicks;
		this.healAmount = healAmount;
		this.tooltipKey = tooltipKey;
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
		ItemStack stack = user.getStackInHand(hand);
		if (user.getItemCooldownManager().isCoolingDown(this)) {
			return TypedActionResult.fail(stack);
		}
		return ItemUsage.consumeHeldItem(world, user, hand);
	}

	@Override
	public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
		super.finishUsing(stack, world, user);
		if (user instanceof ServerPlayerEntity serverPlayer) {
			Criteria.CONSUME_ITEM.trigger(serverPlayer, stack);
			serverPlayer.incrementStat(Stats.USED.getOrCreateStat(this));
			NailoongAssimilationManager.reduceAssimilationTicks(serverPlayer, this.reduceTicks);
			if (this.healAmount > 0.0f && serverPlayer.isAlive()) {
				serverPlayer.heal(this.healAmount);
			}
			if (this.freezeTicks > 0) {
				NailoongAssimilationManager.applyFreezeTicks(serverPlayer, this.freezeTicks);
				serverPlayer.sendMessage(Text.translatable("message.nailoong.anti_assimilation.drank_freeze"), true);
			} else {
				serverPlayer.sendMessage(Text.translatable("message.nailoong.anti_assimilation.drank"), true);
			}
		}
		if (user instanceof PlayerEntity player) {
			player.getItemCooldownManager().set(this, this.cooldownTicks);
			stack.decrementUnlessCreative(1, player);
		}
		return stack;
	}

	@Override
	public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
		tooltip.add(Text.translatable(this.tooltipKey).formatted(Formatting.AQUA));
	}
}
