package com.yuqixiaodong.nailong.item;

import com.yuqixiaodong.nailong.accessory.AccessoryManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/**
 * 模组专属饰品基类：支持手持 Shift + 右键直接佩戴或与当前饰品互换。
 */
public abstract class NailoongAccessoryItem extends Item {
	protected NailoongAccessoryItem(Settings settings) {
		super(settings);
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		ItemStack stack = user.getStackInHand(hand);
		if (user.isSneaking()) {
			if (!world.isClient && user instanceof ServerPlayerEntity serverPlayer) {
				AccessoryManager.equipOrSwapFromHand(serverPlayer, hand);
			}
			return TypedActionResult.success(user.getStackInHand(hand), world.isClient);
		}
		return super.use(world, user, hand);
	}
}
