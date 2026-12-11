package com.yuqixiaodong.nailong.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.state.StateManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

import java.util.function.Consumer;

public class NailoongGemOreBlock extends HorizontalFacingBlock {
	public static final MapCodec<NailoongGemOreBlock> CODEC = createCodec(NailoongGemOreBlock::new);

	/**
	 * 客户端放置回调：玩家手动放置宝石矿时即时记录坐标，避免立刻触发视野音效。
	 */
	public static Consumer<BlockPos> onClientPlacedCallback = null;

	// 5 段贴合岩石基座与晶体奶龙轮廓的组合碰撞箱（包覆中心 (8,8,8)）
	private static final VoxelShape SHAPE_NORTH = VoxelShapes.union(
		Block.createCuboidShape(1.0, 0.0, 1.0, 15.0, 2.0, 15.0),
		Block.createCuboidShape(2.5, 2.0, 2.5, 13.5, 3.0, 13.5),
		Block.createCuboidShape(3.0, 3.0, 3.5, 13.0, 10.0, 12.0),
		Block.createCuboidShape(4.0, 10.0, 3.5, 12.0, 15.8, 12.0),
		Block.createCuboidShape(6.5, 3.0, 11.5, 9.5, 6.0, 14.5)
	);
	private static final VoxelShape SHAPE_EAST = rotateClockwise(SHAPE_NORTH);
	private static final VoxelShape SHAPE_SOUTH = rotateClockwise(SHAPE_EAST);
	private static final VoxelShape SHAPE_WEST = rotateClockwise(SHAPE_SOUTH);

	public NailoongGemOreBlock(Settings settings) {
		super(settings);
		setDefaultState(getDefaultState().with(FACING, Direction.NORTH));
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
	public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
		return switch (state.get(FACING)) {
			case EAST -> SHAPE_EAST;
			case SOUTH -> SHAPE_SOUTH;
			case WEST -> SHAPE_WEST;
			default -> SHAPE_NORTH;
		};
	}

	@Override
	public void onPlaced(World world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack itemStack) {
		super.onPlaced(world, pos, state, placer, itemStack);
		if (world.isClient && onClientPlacedCallback != null) {
			onClientPlacedCallback.accept(pos);
		}
	}

	private static VoxelShape rotateClockwise(VoxelShape shape) {
		VoxelShape[] rotated = { VoxelShapes.empty() };
		shape.forEachBox((minX, minY, minZ, maxX, maxY, maxZ) ->
			rotated[0] = VoxelShapes.union(
				rotated[0],
				VoxelShapes.cuboid(1.0 - maxZ, minY, minX, 1.0 - minZ, maxY, maxX)
			)
		);
		return rotated[0];
	}
}
