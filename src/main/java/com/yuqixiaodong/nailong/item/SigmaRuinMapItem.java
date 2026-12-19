package com.yuqixiaodong.nailong.item;

import com.yuqixiaodong.nailong.util.ModTags;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.map.MapDecorationTypes;
import net.minecraft.item.map.MapState;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.List;

/**
 * Sigma 遗迹探险地图：豆奶 Lv.5 购买时不卡顿；主世界右键定位真实地下双层遗迹并转化为原版探索地图。
 */
public class SigmaRuinMapItem extends Item {
	public SigmaRuinMapItem(Settings settings) {
		super(settings);
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		ItemStack stack = user.getStackInHand(hand);
		if (world.isClient || !(world instanceof ServerWorld serverWorld)) {
			return TypedActionResult.success(stack, world.isClient);
		}
		if (serverWorld.getRegistryKey() != World.OVERWORLD) {
			user.sendMessage(Text.translatable("message.nailoong.sigma_ruin_map.overworld_only").formatted(Formatting.YELLOW), true);
			return TypedActionResult.fail(stack);
		}

		BlockPos target = serverWorld.locateStructure(ModTags.Structures.SIGMA_RUIN, user.getBlockPos(), 100, true);
		if (target == null) {
			target = serverWorld.locateStructure(ModTags.Structures.SIGMA_RUIN, user.getBlockPos(), 100, false);
		}
		if (target == null) {
			user.sendMessage(Text.translatable("message.nailoong.sigma_ruin_map.not_found").formatted(Formatting.RED), true);
			return TypedActionResult.fail(stack);
		}

		ItemStack explorerMap = FilledMapItem.createMap(serverWorld, target.getX(), target.getZ(), (byte) 2, true, true);
		FilledMapItem.fillExplorationMap(serverWorld, explorerMap);
		MapState.addDecorationsNbt(explorerMap, target, "+", MapDecorationTypes.RED_X);
		explorerMap.set(
			DataComponentTypes.ITEM_NAME,
			Text.translatable("item.nailoong.sigma_ruin_map").formatted(Formatting.GOLD)
		);
		explorerMap.set(
			DataComponentTypes.LORE,
			new LoreComponent(List.of(
				Text.translatable("tooltip.nailoong.sigma_ruin_map.located", target.getX(), target.getZ()).formatted(Formatting.YELLOW)
			))
		);

		serverWorld.playSound(null, user.getBlockPos(), SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundCategory.PLAYERS, 1.0f, 1.0f);
		user.sendMessage(
			Text.translatable("message.nailoong.sigma_ruin_map.located", target.getX(), target.getZ()).formatted(Formatting.GOLD),
			false
		);

		if (stack.getCount() <= 1) {
			user.setStackInHand(hand, explorerMap);
			return TypedActionResult.success(explorerMap, false);
		}
		stack.decrement(1);
		if (!user.getInventory().insertStack(explorerMap)) {
			user.dropItem(explorerMap, false);
		}
		return TypedActionResult.success(stack, false);
	}

	@Override
	public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
		tooltip.add(Text.translatable("tooltip.nailoong.sigma_ruin_map.desc").formatted(Formatting.GOLD));
		tooltip.add(Text.translatable("tooltip.nailoong.sigma_ruin_map.hint").formatted(Formatting.GRAY));
	}
}
