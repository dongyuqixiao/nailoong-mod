package com.yuqixiaodong.nailong.entity;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;

/**
 * 炎魔式「裂地震波」纯视觉弹起方块实体：不修改或破坏世界地形，无碰撞，约 10 ticks 后自动消失。
 */
public class SigmaShockwaveBlockEntity extends Entity {
	private static final TrackedData<BlockState> BLOCK_STATE = DataTracker.registerData(
		SigmaShockwaveBlockEntity.class, TrackedDataHandlerRegistry.BLOCK_STATE
	);
	private static final TrackedData<Float> PEAK_HEIGHT = DataTracker.registerData(
		SigmaShockwaveBlockEntity.class, TrackedDataHandlerRegistry.FLOAT
	);
	private static final TrackedData<Float> TILT_X = DataTracker.registerData(
		SigmaShockwaveBlockEntity.class, TrackedDataHandlerRegistry.FLOAT
	);
	private static final TrackedData<Float> TILT_Z = DataTracker.registerData(
		SigmaShockwaveBlockEntity.class, TrackedDataHandlerRegistry.FLOAT
	);
	private static final TrackedData<Float> SPIN_Y = DataTracker.registerData(
		SigmaShockwaveBlockEntity.class, TrackedDataHandlerRegistry.FLOAT
	);
	private static final TrackedData<Integer> MAX_LIFE = DataTracker.registerData(
		SigmaShockwaveBlockEntity.class, TrackedDataHandlerRegistry.INTEGER
	);

	public SigmaShockwaveBlockEntity(EntityType<? extends SigmaShockwaveBlockEntity> type, World world) {
		super(type, world);
		this.noClip = true;
		this.setNoGravity(true);
	}

	@Override
	protected void initDataTracker(DataTracker.Builder builder) {
		builder.add(BLOCK_STATE, Blocks.STONE.getDefaultState());
		builder.add(PEAK_HEIGHT, 0.55f);
		builder.add(TILT_X, 0.0f);
		builder.add(TILT_Z, 0.0f);
		builder.add(SPIN_Y, 0.0f);
		builder.add(MAX_LIFE, 10);
	}

	public void configure(BlockState state, float peakHeight, float tiltX, float tiltZ, float spinY, int maxLife) {
		this.dataTracker.set(BLOCK_STATE, state);
		this.dataTracker.set(PEAK_HEIGHT, peakHeight);
		this.dataTracker.set(TILT_X, tiltX);
		this.dataTracker.set(TILT_Z, tiltZ);
		this.dataTracker.set(SPIN_Y, spinY);
		this.dataTracker.set(MAX_LIFE, Math.max(4, maxLife));
	}

	public BlockState getBlockState() {
		return this.dataTracker.get(BLOCK_STATE);
	}

	public float getPeakHeight() {
		return this.dataTracker.get(PEAK_HEIGHT);
	}

	public float getTiltX() {
		return this.dataTracker.get(TILT_X);
	}

	public float getTiltZ() {
		return this.dataTracker.get(TILT_Z);
	}

	public float getSpinY() {
		return this.dataTracker.get(SPIN_Y);
	}

	public int getMaxLife() {
		return this.dataTracker.get(MAX_LIFE);
	}

	@Override
	public void tick() {
		super.tick();
		if (!this.getWorld().isClient && this.age >= this.getMaxLife()) {
			this.discard();
		}
	}

	@Override
	public boolean shouldSave() {
		return false;
	}

	@Override
	public boolean isCollidable() {
		return false;
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	public boolean canHit() {
		return false;
	}

	@Override
	protected void readCustomDataFromNbt(NbtCompound nbt) {
	}

	@Override
	protected void writeCustomDataToNbt(NbtCompound nbt) {
	}
}
