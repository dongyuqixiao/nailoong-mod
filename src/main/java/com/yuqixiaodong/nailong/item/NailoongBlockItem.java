package com.yuqixiaodong.nailong.item;

import com.yuqixiaodong.nailong.sound.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.world.World;

import java.util.Map;
import java.util.WeakHashMap;

public class NailoongBlockItem extends BlockItem {
	private static final Map<PlayerEntity, Long> LAST_CRAFT_SOUND_TICK = new WeakHashMap<>();

	public NailoongBlockItem(Block block, Settings settings) {
		super(block, settings);
	}

	@Override
	public void onCraftByPlayer(ItemStack stack, World world, PlayerEntity player) {
		super.onCraftByPlayer(stack, world, player);
		if (!world.isClient && player != null) {
			long currentTick = world.getTime();
			Long lastTick = LAST_CRAFT_SOUND_TICK.get(player);
			if (lastTick == null || lastTick != currentTick) {
				LAST_CRAFT_SOUND_TICK.put(player, currentTick);
				world.playSound(
					null,
					player.getX(),
					player.getY(),
					player.getZ(),
					ModSounds.WOW,
					SoundCategory.PLAYERS,
					1.0f,
					1.0f
				);
			}
		}
	}
}
