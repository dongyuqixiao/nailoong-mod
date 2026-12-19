package com.yuqixiaodong.nailong.block;

import com.mojang.serialization.MapCodec;
import com.yuqixiaodong.nailong.item.ModItems;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemActionResult;
import net.minecraft.util.StringIdentifiable;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

/**
 * Sigma 试炼祭坛：地下双层遗迹 Boss 房权威战场控制器方块（基岩级不可破坏）。
 */
public class SigmaTrialAltarBlock extends BlockWithEntity {
	public static final MapCodec<SigmaTrialAltarBlock> CODEC = createCodec(SigmaTrialAltarBlock::new);
	public static final EnumProperty<AltarState> STATE = EnumProperty.of("state", AltarState.class);

	private static final VoxelShape SHAPE = VoxelShapes.union(
		Block.createCuboidShape(0, 0, 0, 16, 4, 16),
		Block.createCuboidShape(1, 4, 1, 15, 10, 15),
		Block.createCuboidShape(3, 10, 3, 13, 13, 13),
		Block.createCuboidShape(5, 13, 5, 11, 16, 11)
	);

	public enum AltarState implements StringIdentifiable {
		IDLE_INITIAL("idle_initial"),
		ACTIVE("active"),
		REIGNITABLE("reignitable");

		private final String id;

		AltarState(String id) {
			this.id = id;
		}

		@Override
		public String asString() {
			return this.id;
		}
	}

	public SigmaTrialAltarBlock(Settings settings) {
		super(settings);
		this.setDefaultState(this.stateManager.getDefaultState().with(STATE, AltarState.IDLE_INITIAL));
	}

	@Override
	protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
		builder.add(STATE);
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

	@Nullable
	@Override
	public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
		return new SigmaTrialAltarBlockEntity(pos, state);
	}

	@Nullable
	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
		return world.isClient ? null : validateTicker(type, ModBlockEntities.SIGMA_TRIAL_ALTAR, SigmaTrialAltarBlockEntity::tick);
	}

	@Override
	protected ItemActionResult onUseWithItem(
		ItemStack stack, BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit
	) {
		if (world.isClient) {
			return ItemActionResult.SUCCESS;
		}
		if (!(world.getBlockEntity(pos) instanceof SigmaTrialAltarBlockEntity altar) || !(world instanceof ServerWorld serverWorld)) {
			return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
		}

		AltarState current = state.get(STATE);
		if (current == AltarState.ACTIVE) {
			player.sendMessage(Text.translatable("message.nailoong.sigma_altar.active").formatted(Formatting.GOLD), true);
			return ItemActionResult.SUCCESS;
		}
		if (current == AltarState.IDLE_INITIAL) {
			player.sendMessage(Text.translatable("message.nailoong.sigma_altar.idle_initial").formatted(Formatting.YELLOW), true);
			return ItemActionResult.SUCCESS;
		}

		if (stack.isOf(ModItems.PROTEIN_POWDER)) {
			altar.tryReignite(serverWorld, player, stack);
			return ItemActionResult.SUCCESS;
		}

		player.sendMessage(Text.translatable("message.nailoong.sigma_altar.need_protein_powder").formatted(Formatting.GOLD), true);
		return ItemActionResult.SUCCESS;
	}
}
