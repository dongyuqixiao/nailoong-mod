package com.yuqixiaodong.nailong.item;

import com.yuqixiaodong.nailong.entity.NaiDogEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

import java.util.List;

/**
 * 运动犬蛋白粉：优先用于喂食未觉醒奶狗（批次 2 接通正式 1 阶觉醒），
 * 对着空气/其他目标长按右键可偷吃触发 10 秒爆体彩蛋与复活严守 1 罐返还闭环。
 */
public class SportDogProteinPowderItem extends Item {
	public SportDogProteinPowderItem(Settings settings) {
		super(settings);
	}

	/**
	 * 保护掉落的运动犬蛋白粉实体免受岩浆、火焰、爆炸摧毁。
	 */
	public static void protectDrop(ItemEntity entity) {
		if (entity.getStack().isOf(ModItems.SPORT_DOG_PROTEIN_POWDER)) {
			entity.setInvulnerable(true);
		}
	}

	@Override
	public ActionResult useOnEntity(ItemStack stack, PlayerEntity user, LivingEntity entity, Hand hand) {
		if (entity instanceof NaiDogEntity dog && dog.isTamed() && dog.getAwakeningTier() == 0) {
			if (!user.getWorld().isClient) {
				if (dog.isOwner(user)) {
					user.sendMessage(Text.translatable("message.nailoong.sport_dog_protein.awakening_pending"), true);
				} else {
					user.sendMessage(Text.translatable("message.nailoong.nai_dog.not_owner"), true);
				}
			}
			return ActionResult.success(user.getWorld().isClient);
		}
		return super.useOnEntity(stack, user, entity, hand);
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		ItemStack stack = user.getStackInHand(hand);
		if (!world.isClient && user instanceof ServerPlayerEntity serverPlayer && SportDogProteinManager.isOverdosing(serverPlayer)) {
			serverPlayer.sendMessage(Text.translatable("message.nailoong.sport_dog_protein.already_overdosing"), true);
			return TypedActionResult.fail(stack);
		}
		return super.use(world, user, hand);
	}

	@Override
	public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
		ItemStack result = super.finishUsing(stack, world, user);
		if (!world.isClient && user instanceof ServerPlayerEntity serverPlayer) {
			SportDogProteinManager.onPlayerAteSportDogProtein(serverPlayer);
		}
		return result;
	}

	@Override
	public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
		tooltip.add(Text.translatable("tooltip.nailoong.sport_dog_protein_powder.flavor").formatted(Formatting.YELLOW, Formatting.ITALIC));
		tooltip.add(Text.translatable("tooltip.nailoong.sport_dog_protein_powder.usage").formatted(Formatting.GRAY));
	}
}
