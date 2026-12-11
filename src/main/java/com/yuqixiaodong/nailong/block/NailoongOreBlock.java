package com.yuqixiaodong.nailong.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

public class NailoongOreBlock extends Block {
	public static Consumer<BlockPos> onClientPlacedCallback;

	private static final VoxelShape SHAPE = VoxelShapes.union(
		Block.createCuboidShape(0.0, 0.0, 0.0, 16.0, 4.0, 16.0),
		Block.createCuboidShape(3.0, 4.0, 3.0, 13.0, 6.5, 13.0),
		Block.createCuboidShape(2.0, 6.5, 2.0, 14.0, 9.5, 14.0),
		Block.createCuboidShape(3.0, 9.5, 3.0, 13.0, 13.0, 13.0),
		Block.createCuboidShape(5.5, 13.0, 5.5, 10.5, 15.5, 10.5)
	);

	public NailoongOreBlock(Settings settings) {
		super(settings);
	}

	@Override
	protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
		return SHAPE;
	}

	@Override
	public void onPlaced(World world, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack itemStack) {
		super.onPlaced(world, pos, state, placer, itemStack);
		if (world.isClient && onClientPlacedCallback != null) {
			onClientPlacedCallback.accept(pos.toImmutable());
		}
	}
}
