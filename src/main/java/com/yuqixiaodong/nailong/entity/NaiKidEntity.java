package com.yuqixiaodong.nailong.entity;

import com.yuqixiaodong.nailong.Nailoong;
import com.yuqixiaodong.nailong.assimilation.NailoongAssimilationManager;
import com.yuqixiaodong.nailong.item.ModItems;
import com.yuqixiaodong.nailong.sound.ModSounds;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

public class NaiKidEntity extends HostileEntity implements RaidParticipant {
	public static final byte ACTION_IDLE = 0;
	public static final byte ACTION_PEACH_CHARGE = 1;
	public static final byte ACTION_CHEER = 2;
	public static final byte ACTION_SPIT = 3;
	public static final byte ACTION_ADMIRE = 4;

	private static final TrackedData<Boolean> RAID_MEMBER = DataTracker.registerData(
		NaiKidEntity.class,
		TrackedDataHandlerRegistry.BOOLEAN
	);
	private static final TrackedData<Byte> ACTION_STATE = DataTracker.registerData(
		NaiKidEntity.class,
		TrackedDataHandlerRegistry.BYTE
	);
	private static final TrackedData<Boolean> IS_ANGRY = DataTracker.registerData(
		NaiKidEntity.class,
		TrackedDataHandlerRegistry.BOOLEAN
	);

	private static final Identifier PEACH_CHARGE_MODIFIER_ID = Nailoong.id("peach_charge_speed");
	private static final EntityAttributeModifier PEACH_CHARGE_SPEED_MODIFIER = new EntityAttributeModifier(
		PEACH_CHARGE_MODIFIER_ID,
		0.35,
		EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
	);
	private static final DustParticleEffect GOLD_SPARK_PARTICLE = new DustParticleEffect(
		new Vector3f(1.0f, 0.85f, 0.25f),
		1.0f
	);

	private static final int ANGER_INITIAL_TICKS = 500;
	private static final double GROUP_ANGER_RADIUS = 24.0;
	private static final double COMBAT_KEEP_RANGE = 16.0;

	private static final int PEACH_CHARGE_COOLDOWN_TICKS = 240;
	private static final int PEACH_CHARGE_DURATION_TICKS = 60;
	private static final int CHEER_COOLDOWN_TICKS = 240;
	private static final int CHEER_DURATION_TICKS = 24;
	private static final int SPIT_COOLDOWN_TICKS = 100;
	private static final int SPIT_WINDUP_TICKS = 10;
	private static final int ADMIRE_DURATION_TICKS = 40;

	@Nullable
	private UUID raidId;
	@Nullable
	private UUID angryAt;
	private int angerTime = 0;

	@Nullable
	private UUID admireTargetUuid;

	private int actionTicks = 0;
	private int peachChargeCooldown = 60;
	private int cheerCooldown = 80;
	private int spitCooldown = 40;
	private int admireCooldown = 80;
	private boolean spitFired = false;

	public NaiKidEntity(EntityType<? extends HostileEntity> entityType, World world) {
		super(entityType, world);
		this.experiencePoints = 5;
	}

	public static DefaultAttributeContainer.Builder createNaiKidAttributes() {
		return HostileEntity.createHostileAttributes()
			.add(EntityAttributes.GENERIC_MAX_HEALTH, 24.0)
			.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.26)
			.add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 4.0)
			.add(EntityAttributes.GENERIC_ARMOR, 2.0)
			.add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.1)
			.add(EntityAttributes.GENERIC_FOLLOW_RANGE, 24.0);
	}

	@Override
	protected void initDataTracker(DataTracker.Builder builder) {
		super.initDataTracker(builder);
		builder.add(RAID_MEMBER, false);
		builder.add(ACTION_STATE, ACTION_IDLE);
		builder.add(IS_ANGRY, false);
	}

	@Override
	protected void initGoals() {
		this.goalSelector.add(0, new SwimGoal(this));
		this.goalSelector.add(2, new NaiKidMeleeGoal(this, 1.0, false));
		this.goalSelector.add(4, new WowAdmireGoal(this));
		this.goalSelector.add(5, new WanderAroundFarGoal(this, 0.8) {
			@Override
			public boolean canStart() {
				return NaiKidEntity.this.canWalkFreely() && super.canStart();
			}

			@Override
			public boolean shouldContinue() {
				return NaiKidEntity.this.canWalkFreely() && super.shouldContinue();
			}
		});
		this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 8.0f));
		this.goalSelector.add(7, new LookAroundGoal(this));

		this.targetSelector.add(1, new com.yuqixiaodong.nailong.raid.RaidTargetDounaiGoal<>(this));
		this.targetSelector.add(2, new RevengeGoal(this) {
			@Override
			public boolean canStart() {
				return !NaiKidEntity.this.hasLivingRaidDounai()
					&& !(this.mob.getAttacker() instanceof PlayerEntity) && super.canStart();
			}

			@Override
			public boolean shouldContinue() {
				return !NaiKidEntity.this.hasLivingRaidDounai()
					&& !(this.mob.getAttacker() instanceof PlayerEntity) && super.shouldContinue();
			}
		});
		this.targetSelector.add(3, new NaiKidTargetPlayerGoal(this));
	}

	public boolean hasLivingRaidDounai() {
		return com.yuqixiaodong.nailong.raid.DounaiRaidManager.hasLivingRaidDounai(this);
	}

	@Override
	public boolean canImmediatelyDespawn(double distanceSquared) {
		return !this.isRaidMember() && super.canImmediatelyDespawn(distanceSquared);
	}

	public byte getActionState() {
		return this.dataTracker.get(ACTION_STATE);
	}

	private void setActionState(byte state) {
		this.dataTracker.set(ACTION_STATE, state);
	}

	public boolean isChargingPeach() {
		return this.getActionState() == ACTION_PEACH_CHARGE;
	}

	public boolean isCheering() {
		return this.getActionState() == ACTION_CHEER;
	}

	public boolean isSpitting() {
		return this.getActionState() == ACTION_SPIT;
	}

	public boolean isAdmiring() {
		return this.getActionState() == ACTION_ADMIRE;
	}

	public boolean hasAngerTime() {
		return this.angerTime > 0 && this.angryAt != null;
	}

	public boolean isAngry() {
		return this.dataTracker.get(IS_ANGRY);
	}

	public boolean isAngeredBy(@Nullable PlayerEntity player) {
		return player != null && this.hasAngerTime() && player.getUuid().equals(this.angryAt);
	}

	@Override
	public boolean isAngryAt(PlayerEntity player) {
		return !this.isFriendlyTo(player);
	}

	@Override
	public boolean canTarget(LivingEntity target) {
		if (target instanceof PlayerEntity player && this.isFriendlyTo(player)) {
			return false;
		}
		return super.canTarget(target);
	}

	public boolean isFriendlyTo(@Nullable PlayerEntity player) {
		return player != null
			&& !this.isRaidMember()
			&& NailoongAssimilationManager.isWearingFullGemArmor(player)
			&& !this.isAngeredBy(player);
	}

	private boolean canWalkFreely() {
		byte state = this.getActionState();
		return state == ACTION_IDLE || state == ACTION_PEACH_CHARGE;
	}

	@Override
	public boolean isRaidMember() {
		return this.dataTracker.get(RAID_MEMBER);
	}

	@Override
	public void setRaidMember(boolean raidMember) {
		this.dataTracker.set(RAID_MEMBER, raidMember);
	}

	@Override
	@Nullable
	public UUID getRaidId() {
		return this.raidId;
	}

	@Override
	public void setRaidId(@Nullable UUID raidId) {
		this.raidId = raidId;
	}

	@Override
	public void writeCustomDataToNbt(NbtCompound nbt) {
		super.writeCustomDataToNbt(nbt);
		nbt.putBoolean("NailoongRaidMember", this.isRaidMember());
		if (this.raidId != null) {
			nbt.putUuid("NailoongRaidId", this.raidId);
		}
		nbt.putInt("NailoongAngerTime", this.angerTime);
		if (this.angryAt != null) {
			nbt.putUuid("NailoongAngryAt", this.angryAt);
		}
	}

	@Override
	public void readCustomDataFromNbt(NbtCompound nbt) {
		super.readCustomDataFromNbt(nbt);
		this.setRaidMember(nbt.getBoolean("NailoongRaidMember"));
		if (nbt.containsUuid("NailoongRaidId")) {
			this.raidId = nbt.getUuid("NailoongRaidId");
		} else {
			this.raidId = null;
		}
		this.angerTime = Math.max(0, nbt.getInt("NailoongAngerTime"));
		if (nbt.containsUuid("NailoongAngryAt")) {
			this.angryAt = nbt.getUuid("NailoongAngryAt");
		} else {
			this.angryAt = null;
			this.angerTime = 0;
		}
		this.dataTracker.set(IS_ANGRY, this.hasAngerTime());
	}

	@Override
	public void setTarget(@Nullable LivingEntity target) {
		if (target instanceof PlayerEntity player && this.isFriendlyTo(player)) {
			super.setTarget(null);
			return;
		}
		super.setTarget(target);
	}

	public void angerAt(PlayerEntity player) {
		if (!this.isAlive() || player == null || !player.isAlive() || player.isCreative() || player.isSpectator()) {
			return;
		}
		this.angryAt = player.getUuid();
		this.angerTime = ANGER_INITIAL_TICKS;
		this.dataTracker.set(IS_ANGRY, true);
		if (this.getActionState() == ACTION_ADMIRE) {
			this.finishAction();
		}
		this.setTarget(player);
	}

	private void broadcastGroupAnger(PlayerEntity attacker) {
		List<NaiKidEntity> nearbyKids = this.getWorld().getEntitiesByClass(
			NaiKidEntity.class,
			this.getBoundingBox().expand(GROUP_ANGER_RADIUS),
			kid -> kid != this && kid.isAlive() && this.distanceTo(kid) <= GROUP_ANGER_RADIUS
		);
		for (NaiKidEntity kid : nearbyKids) {
			kid.angerAt(attacker);
		}
	}

	private void clearAnger() {
		this.angerTime = 0;
		this.angryAt = null;
		this.dataTracker.set(IS_ANGRY, false);
		if (this.getTarget() instanceof PlayerEntity player && this.isFriendlyTo(player)) {
			this.setTarget(null);
			this.getNavigation().stop();
		}
		if (this.getAttacker() instanceof PlayerEntity attacker && this.isFriendlyTo(attacker)) {
			this.setAttacker(null);
		}
	}

	private void sanitizeFriendlyCombatState() {
		LivingEntity currentTarget = this.getTarget();
		if (currentTarget instanceof PlayerEntity playerTarget && this.isFriendlyTo(playerTarget)) {
			this.setTarget(null);
			this.getNavigation().stop();
			byte state = this.getActionState();
			if (state == ACTION_PEACH_CHARGE || state == ACTION_SPIT || state == ACTION_CHEER) {
				this.finishAction();
			}
		}
		LivingEntity currentAttacker = this.getAttacker();
		if (currentAttacker instanceof PlayerEntity playerAttacker && this.isFriendlyTo(playerAttacker)) {
			this.setAttacker(null);
		}
	}

	private void tickAnger() {
		if (this.hasLivingRaidDounai()) {
			return; // raid aggro hub owns targeting
		}
		if (!this.hasAngerTime()) {
			if (this.isAngry()) {
				this.dataTracker.set(IS_ANGRY, false);
			}
			return;
		}

		PlayerEntity targetPlayer = this.getWorld().getPlayerByUuid(this.angryAt);
		if (targetPlayer == null || !targetPlayer.isAlive() || targetPlayer.isCreative() || targetPlayer.isSpectator()) {
			this.clearAnger();
			return;
		}

		double dist = this.distanceTo(targetPlayer);
		if (dist <= GROUP_ANGER_RADIUS && (this.canSee(targetPlayer) || dist <= COMBAT_KEEP_RANGE)) {
			this.angerTime = ANGER_INITIAL_TICKS;
			this.dataTracker.set(IS_ANGRY, true);
			if (this.getActionState() == ACTION_ADMIRE) {
				this.finishAction();
			}
			if (this.getTarget() != targetPlayer) {
				this.setTarget(targetPlayer);
			}
			return;
		}

		this.angerTime--;
		if (this.angerTime <= 0) {
			this.clearAnger();
		}
	}

	@Override
	public boolean damage(DamageSource source, float amount) {
		boolean damaged = super.damage(source, amount);
		if (damaged && amount > 0.0f && !this.getWorld().isClient) {
			if (source.getAttacker() instanceof PlayerEntity player && !player.isCreative() && !player.isSpectator()) {
				this.angerAt(player);
				if (!this.isRaidMember()) {
					this.broadcastGroupAnger(player);
				}
			} else if (this.getActionState() == ACTION_ADMIRE) {
				this.finishAction();
			}
		}
		return damaged;
	}

	@Override
	public boolean tryAttack(Entity target) {
		if (target instanceof PlayerEntity player && this.isFriendlyTo(player)) {
			this.setTarget(null);
			return false;
		}

		boolean hit = super.tryAttack(target);
		if (!hit || this.getWorld().isClient) {
			return hit;
		}

		if (target instanceof ServerPlayerEntity player && !this.isFriendlyTo(player) && this.getRandom().nextFloat() < 0.20f) {
			NailoongAssimilationManager.addAssimilationTicks(player, 80, true, this);
		}

		if (this.getActionState() == ACTION_PEACH_CHARGE && target instanceof LivingEntity living) {
			float currentAbsorption = living.getAbsorptionAmount();
			if (currentAbsorption > 0.0f) {
				living.setAbsorptionAmount(Math.max(0.0f, currentAbsorption - 4.0f));
			}
			this.heal(4.0f);
			this.playSound(ModSounds.EN, 0.9f, 1.3f);
			if (this.getWorld() instanceof ServerWorld serverWorld) {
				serverWorld.spawnParticles(ParticleTypes.HEART, this.getX(), this.getEyeY(), this.getZ(), 5, 0.25, 0.25, 0.25, 0.05);
				serverWorld.spawnParticles(GOLD_SPARK_PARTICLE, living.getX(), living.getBodyY(0.6), living.getZ(), 10, 0.3, 0.3, 0.3, 0.05);
			}
			this.finishAction();
		}
		return hit;
	}

	@Override
	public void tick() {
		if (!this.getWorld().isClient) {
			this.tickAnger();
			this.sanitizeFriendlyCombatState();
		}
		super.tick();
	}

	@Override
	protected void mobTick() {
		this.sanitizeFriendlyCombatState();

		super.mobTick();

		if (this.peachChargeCooldown > 0) {
			this.peachChargeCooldown--;
		}
		if (this.cheerCooldown > 0) {
			this.cheerCooldown--;
		}
		if (this.spitCooldown > 0) {
			this.spitCooldown--;
		}
		if (this.admireCooldown > 0) {
			this.admireCooldown--;
		}

		LivingEntity target = this.getTarget();
		if (target instanceof PlayerEntity playerTarget && this.isFriendlyTo(playerTarget)) {
			this.setTarget(null);
			target = null;
			this.getNavigation().stop();
		} else if (target != null && !target.isAlive()) {
			this.setTarget(null);
			target = null;
		}

		byte state = this.getActionState();
		if (state != ACTION_IDLE) {
			this.tickActiveAction(state, target);
			return;
		}

		if (target == null) {
			return;
		}

		if (this.tryStartCheer(target)) {
			return;
		}
		if (this.tryStartPeachCharge(target)) {
			return;
		}
		this.tryStartSpit(target);
	}

	private void tickActiveAction(byte state, @Nullable LivingEntity target) {
		switch (state) {
			case ACTION_PEACH_CHARGE -> {
				this.actionTicks--;
				if (target == null || !target.isAlive() || (target instanceof PlayerEntity p && this.isFriendlyTo(p)) || this.actionTicks <= 0) {
					this.finishAction();
					return;
				}
				if (this.getWorld() instanceof ServerWorld serverWorld && this.actionTicks % 2 == 0) {
					serverWorld.spawnParticles(GOLD_SPARK_PARTICLE, this.getX(), this.getY() + 0.4, this.getZ(), 2, 0.2, 0.2, 0.2, 0.02);
				}
			}
			case ACTION_CHEER -> {
				this.actionTicks--;
				this.getNavigation().stop();
				if (target != null) {
					this.getLookControl().lookAt(target, 30.0f, 30.0f);
				}
				if (this.isOnGround() && this.actionTicks % 8 == 0) {
					Vec3d velocity = this.getVelocity();
					this.setVelocity(velocity.x, 0.28, velocity.z);
				}
				if (this.actionTicks <= 0) {
					this.finishAction();
				}
			}
			case ACTION_SPIT -> {
				this.actionTicks--;
				this.getNavigation().stop();
				if (target == null || !target.isAlive() || (target instanceof PlayerEntity p && this.isFriendlyTo(p))) {
					this.finishAction();
					return;
				}
				this.getLookControl().lookAt(target, 35.0f, 35.0f);
				if (!this.spitFired && this.actionTicks <= SPIT_WINDUP_TICKS - 6) {
					this.fireMilkBubble(target);
					this.spitFired = true;
				}
				if (this.actionTicks <= 0) {
					this.finishAction();
				}
			}
			case ACTION_ADMIRE -> {
				// 持续周期由 WowAdmireGoal 控制；此处仅作异常防兜底
				if (this.isRaidMember() || this.hasAngerTime() || this.getTarget() != null) {
					this.finishAction();
				}
			}
			default -> this.finishAction();
		}
	}

	private void finishAction() {
		this.removePeachSpeedModifier();
		this.setActionState(ACTION_IDLE);
		this.actionTicks = 0;
		this.spitFired = false;
		this.admireTargetUuid = null;
	}

	private void applyPeachSpeedModifier() {
		EntityAttributeInstance speedAttr = this.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
		if (speedAttr != null && !speedAttr.hasModifier(PEACH_CHARGE_MODIFIER_ID)) {
			speedAttr.addTemporaryModifier(PEACH_CHARGE_SPEED_MODIFIER);
		}
	}

	private void removePeachSpeedModifier() {
		EntityAttributeInstance speedAttr = this.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
		if (speedAttr != null && speedAttr.hasModifier(PEACH_CHARGE_MODIFIER_ID)) {
			speedAttr.removeModifier(PEACH_CHARGE_MODIFIER_ID);
		}
	}

	private boolean tryStartPeachCharge(LivingEntity target) {
		if ((target instanceof PlayerEntity p && this.isFriendlyTo(p)) || this.peachChargeCooldown > 0 || this.distanceTo(target) > 14.0f) {
			return false;
		}
		boolean holdsPeach = target.getMainHandStack().isOf(ModItems.YELLOW_PEACH)
			|| target.getOffHandStack().isOf(ModItems.YELLOW_PEACH);
		boolean hasAbsorption = target.getAbsorptionAmount() > 0.0f;
		if (!holdsPeach && !hasAbsorption) {
			return false;
		}
		this.setActionState(ACTION_PEACH_CHARGE);
		this.actionTicks = PEACH_CHARGE_DURATION_TICKS;
		this.peachChargeCooldown = PEACH_CHARGE_COOLDOWN_TICKS;
		this.applyPeachSpeedModifier();
		this.playSound(ModSounds.EN, 0.9f, 1.4f);
		return true;
	}

	private boolean tryStartCheer(LivingEntity target) {
		if ((target instanceof PlayerEntity p && this.isFriendlyTo(p)) || this.cheerCooldown > 0 || this.distanceTo(target) > 16.0f) {
			return false;
		}
		List<NaiKidEntity> nearbyKids = this.getWorld().getEntitiesByClass(
			NaiKidEntity.class,
			this.getBoundingBox().expand(8.0),
			kid -> kid.isAlive() && this.distanceTo(kid) <= 8.0f
		);
		if (nearbyKids.size() < 3) {
			return false;
		}

		for (NaiKidEntity kid : nearbyKids) {
			kid.cheerCooldown = CHEER_COOLDOWN_TICKS;
			kid.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 100, 0));
		}
		List<NaiWaEntity> nearbyWas = this.getWorld().getEntitiesByClass(
			NaiWaEntity.class,
			this.getBoundingBox().expand(8.0),
			wa -> wa.isAlive() && this.distanceTo(wa) <= 8.0f
		);
		for (NaiWaEntity wa : nearbyWas) {
			wa.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 100, 0));
		}

		if (this.getWorld() instanceof ServerWorld serverWorld) {
			for (ServerPlayerEntity player : serverWorld.getPlayers()) {
				if (player.isAlive()
					&& !player.isCreative()
					&& !player.isSpectator()
					&& !this.isFriendlyTo(player)
					&& this.distanceTo(player) <= 10.0f) {
					NailoongAssimilationManager.applyDoubleAssimilationRate(player, 100);
					serverWorld.spawnParticles(GOLD_SPARK_PARTICLE, player.getX(), player.getBodyY(0.8), player.getZ(), 10, 0.4, 0.5, 0.4, 0.03);
				}
			}
			serverWorld.spawnParticles(ParticleTypes.NOTE, this.getX(), this.getEyeY() + 0.3, this.getZ(), 6, 0.4, 0.3, 0.4, 0.1);
		}

		this.setActionState(ACTION_CHEER);
		this.actionTicks = CHEER_DURATION_TICKS;
		this.getNavigation().stop();
		SoundEvent cheerSound = this.getRandom().nextBoolean() ? ModSounds.EN : ModSounds.WOW;
		this.playSound(cheerSound, 1.0f, 1.35f + this.getRandom().nextFloat() * 0.25f);
		return true;
	}

	private boolean tryStartSpit(LivingEntity target) {
		if ((target instanceof PlayerEntity p && this.isFriendlyTo(p)) || this.spitCooldown > 0 || !this.canSee(target)) {
			return false;
		}
		double dist = this.distanceTo(target);
		boolean elevated = target.getY() - this.getY() >= 1.8 && dist <= 13.0;
		boolean midRange = dist >= 5.5 && dist <= 13.0;
		if (!midRange && !elevated) {
			return false;
		}
		this.setActionState(ACTION_SPIT);
		this.actionTicks = SPIT_WINDUP_TICKS;
		this.spitFired = false;
		this.spitCooldown = SPIT_COOLDOWN_TICKS;
		this.getNavigation().stop();
		this.getLookControl().lookAt(target, 35.0f, 35.0f);
		return true;
	}

	private void fireMilkBubble(LivingEntity target) {
		MilkBubbleEntity bubble = new MilkBubbleEntity(this.getWorld(), this);
		double startX = this.getX();
		double startY = this.getEyeY() - 0.1;
		double startZ = this.getZ();
		bubble.setPosition(startX, startY, startZ);

		double dx = target.getX() - startX;
		double dz = target.getZ() - startZ;
		double horiz = Math.sqrt(dx * dx + dz * dz);
		double dy = target.getBodyY(0.55) - startY + horiz * 0.04;
		bubble.setVelocity(dx, dy, dz, 0.72f, 2.0f);
		this.getWorld().spawnEntity(bubble);
		this.playSound(SoundEvents.ENTITY_LLAMA_SPIT, 0.85f, 1.35f);
	}

	@Override
	protected @Nullable SoundEvent getAmbientSound() {
		return null;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.ENTITY_FROG_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_FROG_DEATH;
	}

	private static class NaiKidTargetPlayerGoal extends ActiveTargetGoal<PlayerEntity> {
		private final NaiKidEntity naiKid;

		public NaiKidTargetPlayerGoal(NaiKidEntity naiKid) {
			super(
				naiKid,
				PlayerEntity.class,
				10,
				true,
				false,
				target -> !(target instanceof PlayerEntity player) || !naiKid.isFriendlyTo(player)
			);
			this.naiKid = naiKid;
		}

		@Override
		public boolean canStart() {
			if (this.naiKid.hasLivingRaidDounai() || !super.canStart()) {
				return false;
			}
			if (this.targetEntity instanceof PlayerEntity player && this.naiKid.isFriendlyTo(player)) {
				this.targetEntity = null;
				return false;
			}
			return true;
		}

		@Override
		public boolean shouldContinue() {
			LivingEntity currentTarget = this.mob.getTarget();
			if (currentTarget == null) {
				currentTarget = this.target;
			}
			if (currentTarget instanceof PlayerEntity player && this.naiKid.isFriendlyTo(player)) {
				this.target = null;
				this.mob.setTarget(null);
				return false;
			}
			return super.shouldContinue();
		}
	}

	private static class NaiKidMeleeGoal extends MeleeAttackGoal {
		private final NaiKidEntity naiKid;

		public NaiKidMeleeGoal(NaiKidEntity naiKid, double speed, boolean pauseWhenMobIdle) {
			super(naiKid, speed, pauseWhenMobIdle);
			this.naiKid = naiKid;
		}

		@Override
		public boolean canStart() {
			return this.naiKid.canWalkFreely()
				&& !(this.naiKid.getTarget() instanceof PlayerEntity p && this.naiKid.isFriendlyTo(p))
				&& super.canStart();
		}

		@Override
		public boolean shouldContinue() {
			return this.naiKid.canWalkFreely()
				&& !(this.naiKid.getTarget() instanceof PlayerEntity p && this.naiKid.isFriendlyTo(p))
				&& super.shouldContinue();
		}
	}

	private static class WowAdmireGoal extends Goal {
		private final NaiKidEntity naiKid;
		@Nullable
		private PlayerEntity admireTarget;
		private int remainingTicks = 0;

		public WowAdmireGoal(NaiKidEntity naiKid) {
			this.naiKid = naiKid;
			this.setControls(EnumSet.of(Control.MOVE, Control.LOOK));
		}

		@Override
		public boolean canStart() {
			if (this.naiKid.isRaidMember()
				|| this.naiKid.hasAngerTime()
				|| this.naiKid.getTarget() != null
				|| this.naiKid.getActionState() != ACTION_IDLE
				|| this.naiKid.admireCooldown > 0) {
				return false;
			}
			if (this.naiKid.getRandom().nextInt(8) != 0) {
				return false;
			}
			PlayerEntity closest = this.naiKid.getWorld().getClosestPlayer(this.naiKid, 5.0);
			if (closest == null || closest.isSpectator() || !this.naiKid.isFriendlyTo(closest)) {
				return false;
			}
			this.admireTarget = closest;
			return true;
		}

		@Override
		public boolean shouldContinue() {
			return !this.naiKid.isRaidMember()
				&& !this.naiKid.hasAngerTime()
				&& this.naiKid.getTarget() == null
				&& this.remainingTicks > 0
				&& this.admireTarget != null
				&& this.admireTarget.isAlive()
				&& !this.admireTarget.isSpectator()
				&& this.naiKid.isFriendlyTo(this.admireTarget)
				&& this.naiKid.distanceTo(this.admireTarget) <= 6.5f;
		}

		@Override
		public void start() {
			this.remainingTicks = ADMIRE_DURATION_TICKS;
			this.naiKid.admireTargetUuid = this.admireTarget != null ? this.admireTarget.getUuid() : null;
			this.naiKid.setActionState(ACTION_ADMIRE);
			this.naiKid.admireCooldown = 220 + this.naiKid.getRandom().nextInt(140);
			this.naiKid.getNavigation().stop();
			if (this.admireTarget != null) {
				this.naiKid.getLookControl().lookAt(this.admireTarget, 30.0f, 30.0f);
			}
			this.naiKid.playSound(ModSounds.WOW, 0.7f, 1.45f + this.naiKid.getRandom().nextFloat() * 0.2f);
		}

		@Override
		public void tick() {
			this.naiKid.getNavigation().stop();
			if (this.admireTarget != null) {
				this.naiKid.getLookControl().lookAt(this.admireTarget, 30.0f, 30.0f);
			}
			this.remainingTicks--;
		}

		@Override
		public void stop() {
			this.admireTarget = null;
			this.remainingTicks = 0;
			this.naiKid.admireTargetUuid = null;
			if (this.naiKid.getActionState() == ACTION_ADMIRE) {
				this.naiKid.finishAction();
			}
		}
	}
}
