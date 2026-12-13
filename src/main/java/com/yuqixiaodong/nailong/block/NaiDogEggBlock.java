package com.yuqixiaodong.nailong.block;

import com.mojang.serialization.MapCodec;
import com.yuqixiaodong.nailong.item.NaiDogEggItem;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class NaiDogEggBlock extends BlockWithEntity {
	public static final MapCodec<NaiDogEggBlock> CODEC = createCodec(NaiDogEggBlock::new);

	private static final VoxelShape SHAPE = VoxelShapes.union(
		Block.createCuboidShape(0, 0, 0, 16, 3, 16),
		Block.createCuboidShape(1, 3, 1, 15, 4, 15),
		Block.createCuboidShape(1, 4, 1, 3, 5.5, 4),
		Block.createCuboidShape(13, 4, 1, 15, 5.2, 4),
		Block.createCuboidShape(1, 4, 12, 4, 5, 15),
		Block.createCuboidShape(13, 4, 12, 15, 5.5, 15),
		Block.createCuboidShape(4.5, 4, 1, 11.5, 4.8, 3),
		Block.createCuboidShape(4.5, 4, 13, 11.5, 5, 15),
		Block.createCuboidShape(4, 4, 4, 12, 5, 12),
		Block.createCuboidShape(3, 5, 3, 13, 6.5, 13),
		Block.createCuboidShape(2, 6.5, 2, 14, 9.5, 14),
		Block.createCuboidShape(3, 9.5, 3, 13, 11.5, 13),
		Block.createCuboidShape(4, 11.5, 4, 12, 13, 12),
		Block.createCuboidShape(5.5, 13, 5.5, 10.5, 14.5, 10.5),
		Block.createCuboidShape(6.5, 14.5, 6.5, 9.5, 15.5, 9.5)
	);

	public NaiDogEggBlock(Settings settings) {
		super(settings);
	}

	@Override
	protected MapCodec<? extends BlockWithEntity> getCodec() {
		return CODEC;
	}

	@Override
	protected BlockRenderType getRenderType(BlockState state) {
		return BlockRenderType.MODEL;
	}

	@Override
	protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
		return SHAPE;
	}

	@Override
	protected boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
		return Block.sideCoversSmallSquare(world, pos.down(), Direction.UP);
	}

	@Nullable
	@Override
	public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
		return new NaiDogEggBlockEntity(pos, state);
	}

	@Nullable
	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
		return world.isClient ? null : validateTicker(type, ModBlockEntities.NAI_DOG_EGG, NaiDogEggBlockEntity::tick);
	}

	@Override
	protected ItemActionResult onUseWithItem(
		ItemStack stack, BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit
	) {
		if (!(world.getBlockEntity(pos) instanceof NaiDogEggBlockEntity egg)) {
			return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
		}
		if (!egg.isDormant() && stack.getItem() instanceof BlockItem) {
			// Let players keep building (e.g. the 3x3 base) against the egg.
			return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
		}
		if (world.isClient) {
			return ItemActionResult.SUCCESS;
		}
		if (egg.isDormant()) {
			egg.handleDormantUse((ServerWorld) world, pos, player, stack);
		} else if (!NaiDogEggBlockEntity.hasBase(world, pos)) {
			player.sendMessage(Text.translatable("message.nailoong.nai_dog_egg.need_base"), true);
		} else {
			player.sendMessage(Text.translatable("message.nailoong.nai_dog_egg.progress", egg.getProgressPercent()), true);
		}
		return ItemActionResult.SUCCESS;
	}

	@Override
	protected List<ItemStack> getDroppedStacks(BlockState state, LootContextParameterSet.Builder builder) {
		BlockEntity be = builder.getOptional(LootContextParameters.BLOCK_ENTITY);
		if (be instanceof NaiDogEggBlockEntity egg) {
			return List.of(egg.createStack());
		}
		return List.of(new ItemStack(this));
	}

	@Override
	public BlockState onBreak(World world, BlockPos pos, BlockState state, PlayerEntity player) {
		if (!world.isClient && player.isCreative() && world.getBlockEntity(pos) instanceof NaiDogEggBlockEntity egg && egg.isDormant()) {
			// Creative breaking normally drops nothing; never lose a packed dog.
			Block.dropStack(world, pos, egg.createStack());
		}
		return super.onBreak(world, pos, state, player);
	}
}
