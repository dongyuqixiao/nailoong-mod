package com.yuqixiaodong.nailong.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.thrown.ThrownEntity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.World;
import org.joml.Vector3f;

public class MilkBubbleEntity extends ThrownEntity {
	private static final DustParticleEffect MILK_PARTICLE = new DustParticleEffect(
		new Vector3f(1.0f, 0.96f, 0.84f),
		0.85f
	);
	private static final int MAX_LIFETIME_TICKS = 80;
	private static final float IMPACT_DAMAGE = 2.0f;
	private static final int SLOWNESS_TICKS = 40;

	private int lifetimeTicks = 0;

	public MilkBubbleEntity(EntityType<? extends MilkBubbleEntity> entityType, World world) {
		super(entityType, world);
	}

	public MilkBubbleEntity(World world, LivingEntity owner) {
		super(ModEntities.MILK_BUBBLE, owner, world);
	}

	@Override
	protected void initDataTracker(DataTracker.Builder builder) {
	}

	@Override
	protected double getGravity() {
		return 0.012;
	}

	@Override
	protected boolean canHit(Entity entity) {
		if (!super.canHit(entity)) {
			return false;
		}
		if (entity instanceof PlayerEntity player && this.getOwner() instanceof NaiKidEntity kid && kid.isFriendlyTo(player)) {
			return false;
		}
		return !(entity instanceof NaiKidEntity) && !(entity instanceof NaiWaEntity);
	}

	@Override
	public void tick() {
		super.tick();
		this.lifetimeTicks++;
		if (this.getWorld().isClient) {
			this.getWorld().addParticle(
				MILK_PARTICLE,
				this.getX(),
				this.getY() + this.getHeight() * 0.5,
				this.getZ(),
				0.0,
				0.01,
				0.0
			);
			if (this.lifetimeTicks % 3 == 0) {
				this.getWorld().addParticle(
					ParticleTypes.BUBBLE_POP,
					this.getX(),
					this.getY() + this.getHeight() * 0.5,
					this.getZ(),
					0.0,
					0.02,
					0.0
				);
			}
			return;
		}
		if (this.lifetimeTicks >= MAX_LIFETIME_TICKS) {
			spawnPopParticles();
			this.discard();
		}
	}

	@Override
	protected void onEntityHit(EntityHitResult entityHitResult) {
		super.onEntityHit(entityHitResult);
		Entity hitEntity = entityHitResult.getEntity();
		if (hitEntity == this.getOwner()
			|| hitEntity instanceof NaiKidEntity
			|| hitEntity instanceof NaiWaEntity
			|| (hitEntity instanceof PlayerEntity player && this.getOwner() instanceof NaiKidEntity kid && kid.isFriendlyTo(player))) {
			return;
		}
		if (!this.getWorld().isClient) {
			hitEntity.damage(this.getDamageSources().thrown(this, this.getOwner()), IMPACT_DAMAGE);
			if (hitEntity instanceof LivingEntity living && living.isAlive()) {
				living.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, SLOWNESS_TICKS, 0));
			}
			this.playSound(SoundEvents.BLOCK_BUBBLE_COLUMN_BUBBLE_POP, 0.9f, 1.2f);
		}
	}

	@Override
	protected void onCollision(HitResult hitResult) {
		super.onCollision(hitResult);
		if (!this.getWorld().isClient && !this.isRemoved()) {
			spawnPopParticles();
			this.playSound(SoundEvents.BLOCK_BUBBLE_COLUMN_BUBBLE_POP, 0.7f, 1.35f);
			this.discard();
		}
	}

	private void spawnPopParticles() {
		if (this.getWorld() instanceof ServerWorld serverWorld) {
			serverWorld.spawnParticles(
				MILK_PARTICLE,
				this.getX(),
				this.getY() + 0.15,
				this.getZ(),
				8,
				0.18,
				0.18,
				0.18,
				0.03
			);
			serverWorld.spawnParticles(
				ParticleTypes.BUBBLE_POP,
				this.getX(),
				this.getY() + 0.15,
				this.getZ(),
				4,
				0.12,
				0.12,
				0.12,
				0.02
			);
		}
	}
}
