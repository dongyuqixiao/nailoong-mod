package com.yuqixiaodong.nailong.block;

import com.mojang.serialization.MapCodec;
import com.yuqixiaodong.nailong.sound.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.state.StateManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public class NailoongBlock extends HorizontalFacingBlock {
	public static final MapCodec<NailoongBlock> CODEC = createCodec(NailoongBlock::new);
	public static Runnable onClientPlacedCallback;

	private static final VoxelShape SHAPE_NORTH = VoxelShapes.union(
		Block.createCuboidShape(5.0, 0.0, 5.75, 11.0, 4.5, 9.25),
		Block.createCuboidShape(3.25, 4.5, 3.0, 12.75, 12.0, 11.5),
		Block.createCuboidShape(5.875, 12.0, 5.75, 10.125, 16.0, 10.125)
	);
	private static final VoxelShape SHAPE_EAST = rotateClockwise(SHAPE_NORTH);
	private static final VoxelShape SHAPE_SOUTH = rotateClockwise(SHAPE_EAST);
	private static final VoxelShape SHAPE_WEST = rotateClockwise(SHAPE_SOUTH);

	public NailoongBlock(Settings settings) {
		super(settings);
		this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH));
	}

	@Override
	protected MapCodec<? extends HorizontalFacingBlock> getCodec() {
		return CODEC;
	}

	@Override
	protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
		builder.add(FACING);
	}

	@Override
	public BlockState getPlacementState(ItemPlacementContext ctx) {
		return this.getDefaultState().with(FACING, ctx.getHorizontalPlayerFacing().getOpposite());
	}

	@Override
	public void onPlaced(World world, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack itemStack) {
		super.onPlaced(world, pos, state, placer, itemStack);
		if (!world.isClient) {
			world.playSound(null, pos, ModSounds.WOW, SoundCategory.BLOCKS, 1.0f, 1.0f);
		} else if (onClientPlacedCallback != null) {
			onClientPlacedCallback.run();
		}
	}

	@Override
	protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
		return switch (state.get(FACING)) {
			case EAST -> SHAPE_EAST;
			case SOUTH -> SHAPE_SOUTH;
			case WEST -> SHAPE_WEST;
			default -> SHAPE_NORTH;
		};
	}

	private static VoxelShape rotateClockwise(VoxelShape shape) {
		VoxelShape[] buffer = new VoxelShape[]{VoxelShapes.empty()};
		shape.forEachBox((minX, minY, minZ, maxX, maxY, maxZ) ->
			buffer[0] = VoxelShapes.union(
				buffer[0],
				VoxelShapes.cuboid(1.0 - maxZ, minY, minX, 1.0 - minZ, maxY, maxX)
			)
		);
		return buffer[0];
	}
}
