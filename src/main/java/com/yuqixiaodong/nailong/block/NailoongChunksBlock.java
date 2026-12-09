package com.yuqixiaodong.nailong.block;

import com.mojang.serialization.MapCodec;
import com.yuqixiaodong.nailong.item.ModItems;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class NailoongChunksBlock extends HorizontalFacingBlock {
	public static final MapCodec<NailoongChunksBlock> CODEC = createCodec(NailoongChunksBlock::new);
	public static final IntProperty REMAINING = IntProperty.of("remaining", 1, 5);

	private static final VoxelShape SHAPE = VoxelShapes.union(
		Block.createCuboidShape(3.4, 0.0, 3.4, 12.6, 0.8, 12.6),
		Block.createCuboidShape(2.6, 0.8, 2.6, 13.4, 2.3, 13.4),
		Block.createCuboidShape(2.1, 2.3, 2.1, 13.9, 9.1, 13.9),
		Block.createCuboidShape(2.8, 9.1, 2.8, 13.2, 10.5, 13.2),
		Block.createCuboidShape(3.9, 10.5, 3.9, 12.1, 11.6, 12.1),
		Block.createCuboidShape(3.6, 11.6, 3.6, 12.4, 13.0, 12.4)
	);

	public NailoongChunksBlock(Settings settings) {
		super(settings);
		this.setDefaultState(
			this.stateManager.getDefaultState()
				.with(FACING, Direction.NORTH)
				.with(REMAINING, 5)
		);
	}

	@Override
	protected MapCodec<? extends HorizontalFacingBlock> getCodec() {
		return CODEC;
	}

	@Override
	protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
		builder.add(FACING, REMAINING);
	}

	@Override
	public BlockState getPlacementState(ItemPlacementContext ctx) {
		return this.getDefaultState()
			.with(FACING, ctx.getHorizontalPlayerFacing().getOpposite())
			.with(REMAINING, 5);
	}

	@Override
	protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
		return SHAPE;
	}

	@Override
	protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
		if (!world.isClient) {
			ItemEntity itemEntity = new ItemEntity(
				world,
				pos.getX() + 0.5,
				pos.getY() + 0.85,
				pos.getZ() + 0.5,
				new ItemStack(ModItems.YELLOW_PEACH)
			);
			double vx = (world.random.nextDouble() - 0.5) * 0.08;
			double vz = (world.random.nextDouble() - 0.5) * 0.08;
			itemEntity.setVelocity(vx, 0.24, vz);
			itemEntity.setPickupDelay(10);
			world.spawnEntity(itemEntity);

			world.playSound(null, pos, SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.BLOCKS, 0.8f, 1.25f);

			int remaining = state.get(REMAINING);
			if (remaining > 1) {
				world.setBlockState(pos, state.with(REMAINING, remaining - 1), Block.NOTIFY_ALL);
			} else {
				world.removeBlock(pos, false);
				world.playSound(null, pos, SoundEvents.BLOCK_GLASS_BREAK, SoundCategory.BLOCKS, 0.7f, 1.3f);
			}
		}
		return ActionResult.success(world.isClient);
	}
}
