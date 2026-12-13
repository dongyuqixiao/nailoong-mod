package com.yuqixiaodong.nailong.item;

import com.yuqixiaodong.nailong.block.ModBlocks;
import com.yuqixiaodong.nailong.block.NaiDogEggBlockEntity;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

/**
 * One item for two states: no custom data = fresh (unhatched) egg, custom data with Dormant=true = packed dormant dog.
 */
public class NaiDogEggItem extends BlockItem {
	public static final String KEY_DORMANT = "Dormant";
	public static final String KEY_READY_TICK = "ReadyTick";
	public static final int WAKE_COOLDOWN_TICKS = 3000;

	public NaiDogEggItem(Block block, Settings settings) {
		super(block, settings);
	}

	public static boolean isDormant(ItemStack stack) {
		NbtComponent component = stack.get(DataComponentTypes.CUSTOM_DATA);
		return component != null && component.contains(KEY_DORMANT) && component.copyNbt().getBoolean(KEY_DORMANT);
	}

	public static NbtCompound getData(ItemStack stack) {
		NbtComponent component = stack.get(DataComponentTypes.CUSTOM_DATA);
		return component == null ? new NbtCompound() : component.copyNbt();
	}

	public static ItemStack createDormantStack(NbtCompound data) {
		ItemStack stack = new ItemStack(ModBlocks.NAI_DOG_EGG);
		NbtCompound copy = data.copy();
		copy.putBoolean(KEY_DORMANT, true);
		stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(copy));
		return stack;
	}

	/** Makes a dormant egg drop entity immune to fire, lava, explosions, cacti and despawn. */
	public static void protectDormantDrop(ItemEntity entity) {
		if (isDormant(entity.getStack())) {
			entity.setInvulnerable(true);
			entity.setNeverDespawn();
		}
	}

	@Override
	public boolean hasGlint(ItemStack stack) {
		return isDormant(stack) || super.hasGlint(stack);
	}

	@Override
	public Text getName(ItemStack stack) {
		if (isDormant(stack)) {
			return Text.translatable("item.nailoong.nai_dog_egg.dormant");
		}
		return super.getName(stack);
	}

	@Override
	protected boolean postPlacement(BlockPos pos, World world, @Nullable PlayerEntity player, ItemStack stack, BlockState state) {
		boolean result = super.postPlacement(pos, world, player, stack, state);
		if (!world.isClient && world.getBlockEntity(pos) instanceof NaiDogEggBlockEntity egg) {
			egg.loadFromStack(stack, player);
		}
		return result;
	}
}
