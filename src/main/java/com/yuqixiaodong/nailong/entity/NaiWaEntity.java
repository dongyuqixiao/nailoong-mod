package com.yuqixiaodong.nailong.entity;

import com.yuqixiaodong.nailong.assimilation.NailoongAssimilationManager;
import com.yuqixiaodong.nailong.block.ModBlocks;
import com.yuqixiaodong.nailong.item.ModItems;
import com.yuqixiaodong.nailong.sound.ModSounds;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtElement;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

public class NaiWaEntity extends HostileEntity implements RaidParticipant {
	public static final byte SKILL_IDLE = 0;
	public static final byte SKILL_CROAK_CHARGE = 1;
	public static final byte SKILL_LAUGHING = 2;
	public static final byte SKILL_TONGUE = 3;
	public static final byte SKILL_LEAP_CHARGE = 4;
	public static final byte SKILL_LEAPING = 5;
	public static final byte SKILL_BELLY_FLOP_STUN = 6;
	public static final byte SKILL_STAGGER = 7;
	public static final byte SKILL_ADMIRE_BLOCK = 8;

	public static Consumer<NaiWaEntity> onClientStartLaughingCallback;

	private static final TrackedData<Boolean> RAID_MEMBER = DataTracker.registerData(
		NaiWaEntity.class,
		TrackedDataHandlerRegistry.BOOLEAN
	);
	private static final TrackedData<Byte> SKILL_STATE = DataTracker.registerData(
		NaiWaEntity.class,
		TrackedDataHandlerRegistry.BYTE
	);
	private static final TrackedData<Integer> SKILL_ELAPSED = DataTracker.registerData(
		NaiWaEntity.class,
		TrackedDataHandlerRegistry.INTEGER
	);
	private static final TrackedData<Boolean> ENRAGED = DataTracker.registerData(
		NaiWaEntity.class,
		TrackedDataHandlerRegistry.BOOLEAN
	);
	private static final TrackedData<Byte> VARIANT = DataTracker.registerData(
		NaiWaEntity.class,
		TrackedDataHandlerRegistry.BYTE
	);

	private static final DustParticleEffect SONIC_GOLD_PARTICLE = new DustParticleEffect(
		new Vector3f(1.0f, 0.82f, 0.2f),
		1.35f
	);
	private static final DustParticleEffect TONGUE_PINK_PARTICLE = new DustParticleEffect(
		new Vector3f(0.95f, 0.45f, 0.55f),
		1.15f
	);

	private static final int CROAK_COOLDOWN_TICKS = 280;
	private static final int CROAK_CHARGE_TICKS = 24;
	private static final int LAUGH_COOLDOWN_TICKS = 280;
	private static final int LAUGH_DURATION_TICKS = 100;
	private static final int TONGUE_COOLDOWN_TICKS = 200;
	private static final int TONGUE_DURATION_TICKS = 16;
	private static final int LEAP_COOLDOWN_TICKS = 320;
	private static final int LEAP_CHARGE_TICKS = 12;
	private static final int BELLY_FLOP_STUN_TICKS = 46;
	private static final int STAGGER_TICKS = 15;
	private static final int ADMIRE_BLOCK_COOLDOWN_TICKS = 900;
	private static final int ADMIRE_BLOCK_TICKS = 30;

	@Nullable
	private UUID raidId;
	@Nullable
	private UUID laughTargetUuid;
	@Nullable
	private Vec3d leapTargetPos;
	@Nullable
	private BlockPos admireBlockPos;
	@Nullable
	private Box forbiddenArenaBounds;
	@Nullable
	private BlockPos forbiddenPushbackPos;

	private int croakCooldown = 80;
	private int laughCooldown = 100;
	private int tongueCooldown = 60;
	private int leapCooldown = 120;
	private int admireCooldown = 100;
	private int blockScanTicks = 0;
	private int leapFallImmuneTicks = 0;
	private boolean tongueFired = false;
	private boolean wasClientLaughing = false;

	public NaiWaEntity(EntityType<? extends HostileEntity> entityType, World world) {
		super(entityType, world);
		this.experiencePoints = 25;
	}

	public static DefaultAttributeContainer.Builder createNaiWaAttributes() {
		return HostileEntity.createHostileAttributes()
			.add(EntityAttributes.GENERIC_MAX_HEALTH, 110.0)
			.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.24)
			.add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 8.0)
			.add(EntityAttributes.GENERIC_ARMOR, 6.0)
			.add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.65)
			.add(EntityAttributes.GENERIC_FOLLOW_RANGE, 32.0);
	}

	@Override
	protected void initDataTracker(DataTracker.Builder builder) {
		super.initDataTracker(builder);
		builder.add(RAID_MEMBER, false);
		builder.add(SKILL_STATE, SKILL_IDLE);
		builder.add(SKILL_ELAPSED, 0);
		builder.add(ENRAGED, false);
		builder.add(VARIANT, NaiWaVariant.NORMAL.getId());
	}

	@Override
	protected void initGoals() {
		this.goalSelector.add(0, new SwimGoal(this));
		this.goalSelector.add(2, new NaiWaMeleeGoal(this, 1.0, false));
		this.goalSelector.add(5, new WanderAroundFarGoal(this, 0.75) {
			@Override
			public boolean canStart() {
				return NaiWaEntity.this.getSkillState() == SKILL_IDLE && super.canStart();
			}

			@Override
			public boolean shouldContinue() {
				return NaiWaEntity.this.getSkillState() == SKILL_IDLE && super.shouldContinue();
			}
		});
		this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 10.0f));
		this.goalSelector.add(7, new LookAroundGoal(this));

		this.targetSelector.add(1, new com.yuqixiaodong.nailong.raid.RaidTargetDounaiGoal<>(this));
		this.targetSelector.add(2, new RevengeGoal(this) {
			@Override
			public boolean canStart() {
				return !NaiWaEntity.this.hasLivingRaidDounai() && super.canStart();
			}

			@Override
			public boolean shouldContinue() {
				return !NaiWaEntity.this.hasLivingRaidDounai() && super.shouldContinue();
			}
		});
		this.targetSelector.add(3, new ActiveTargetGoal<PlayerEntity>(this, PlayerEntity.class, true) {
			@Override
			public boolean canStart() {
				return !NaiWaEntity.this.hasLivingRaidDounai() && super.canStart();
			}

			@Override
			public boolean shouldContinue() {
				return !NaiWaEntity.this.hasLivingRaidDounai() && super.shouldContinue();
			}
		});
	}

	public boolean hasLivingRaidDounai() {
		return com.yuqixiaodong.nailong.raid.DounaiRaidManager.hasLivingRaidDounai(this);
	}

	@Override
	public boolean canImmediatelyDespawn(double distanceSquared) {
		return !this.isRaidMember() && !this.getVariant().isRuinGuard() && super.canImmediatelyDespawn(distanceSquared);
	}

	public NaiWaVariant getVariant() {
		return NaiWaVariant.byId(this.dataTracker.get(VARIANT));
	}

	@Override
	protected Text getDefaultName() {
		return switch (this.getVariant()) {
			case FIT_NAI_WA -> Text.translatable("entity.nailoong.fit_nai_wa");
			case MUSCLE_WA_AXE, MUSCLE_WA_SWORD -> Text.translatable("entity.nailoong.muscle_wa");
			default -> super.getDefaultName();
		};
	}

	public void setVariant(NaiWaVariant variant, boolean resetHealth) {
		NaiWaVariant safe = variant == null ? NaiWaVariant.NORMAL : variant;
		this.dataTracker.set(VARIANT, safe.getId());
		if (safe.isRuinGuard()) {
			this.setPersistent();
		}
		switch (safe) {
			case NORMAL -> {
				setBaseAttr(EntityAttributes.GENERIC_MAX_HEALTH, 110.0);
				setBaseAttr(EntityAttributes.GENERIC_ARMOR, 6.0);
				setBaseAttr(EntityAttributes.GENERIC_ATTACK_DAMAGE, 8.0);
				setBaseAttr(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.65);
				this.equipStack(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
			}
			case FIT_NAI_WA -> {
				setBaseAttr(EntityAttributes.GENERIC_MAX_HEALTH, 150.0);
				setBaseAttr(EntityAttributes.GENERIC_ARMOR, 12.0);
				setBaseAttr(EntityAttributes.GENERIC_ATTACK_DAMAGE, 10.0);
				setBaseAttr(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.80);
				this.equipStack(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
			}
			case MUSCLE_WA_AXE -> {
				// 奶龙宝石斧附加 +8.5 伤害，基础设 3.0 -> 最终普攻精准 11.5
				setBaseAttr(EntityAttributes.GENERIC_MAX_HEALTH, 150.0);
				setBaseAttr(EntityAttributes.GENERIC_ARMOR, 12.0);
				setBaseAttr(EntityAttributes.GENERIC_ATTACK_DAMAGE, 3.0);
				setBaseAttr(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.80);
				this.equipStack(EquipmentSlot.MAINHAND, new ItemStack(ModItems.NAILOONG_GEM_AXE));
				this.setEquipmentDropChance(EquipmentSlot.MAINHAND, 0.0f);
			}
			case MUSCLE_WA_SWORD -> {
				// 奶龙宝石剑附加 +6.5 伤害，基础设 3.0 -> 最终普攻精准 9.5
				setBaseAttr(EntityAttributes.GENERIC_MAX_HEALTH, 150.0);
				setBaseAttr(EntityAttributes.GENERIC_ARMOR, 12.0);
				setBaseAttr(EntityAttributes.GENERIC_ATTACK_DAMAGE, 3.0);
				setBaseAttr(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.80);
				this.equipStack(EquipmentSlot.MAINHAND, new ItemStack(ModItems.NAILOONG_GEM_SWORD));
				this.setEquipmentDropChance(EquipmentSlot.MAINHAND, 0.0f);
			}
		}
		if (resetHealth) {
			this.setHealth(this.getMaxHealth());
		} else if (this.getHealth() > this.getMaxHealth()) {
			this.setHealth(this.getMaxHealth());
		}
	}

	private void setBaseAttr(RegistryEntry<EntityAttribute> attr, double value) {
		EntityAttributeInstance instance = this.getAttributeInstance(attr);
		if (instance != null) {
			instance.setBaseValue(value);
		}
	}

	public void setForbiddenArenaBounds(@Nullable Box box, @Nullable BlockPos pushbackPos) {
		this.forbiddenArenaBounds = box;
		this.forbiddenPushbackPos = pushbackPos == null ? null : pushbackPos.toImmutable();
	}

	@Override
	public boolean disablesShield() {
		return this.getVariant() == NaiWaVariant.MUSCLE_WA_AXE || super.disablesShield();
	}

	@Override
	protected void dropEquipment(ServerWorld world, DamageSource source, boolean causedByPlayer) {
		// 肌肉蛙手持奶龙宝石武器严禁掉落
		if (this.getVariant().isMuscleWa()) {
			return;
		}
		super.dropEquipment(world, source, causedByPlayer);
	}

	public byte getSkillState() {
		return this.dataTracker.get(SKILL_STATE);
	}

	public int getSkillElapsed() {
		return this.dataTracker.get(SKILL_ELAPSED);
	}

	public boolean isLaughing() {
		return this.getSkillState() == SKILL_LAUGHING;
	}

	public boolean isEnraged() {
		return this.dataTracker.get(ENRAGED);
	}

	private void enterSkill(byte state) {
		this.dataTracker.set(SKILL_STATE, state);
		this.dataTracker.set(SKILL_ELAPSED, 0);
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
		nbt.putByte("NaiWaVariant", this.getVariant().getId());
		if (this.raidId != null) {
			nbt.putUuid("NailoongRaidId", this.raidId);
		}
		if (this.forbiddenArenaBounds != null) {
			nbt.putBoolean("HasForbiddenBounds", true);
			nbt.putDouble("ForbiddenMinX", this.forbiddenArenaBounds.minX);
			nbt.putDouble("ForbiddenMinY", this.forbiddenArenaBounds.minY);
			nbt.putDouble("ForbiddenMinZ", this.forbiddenArenaBounds.minZ);
			nbt.putDouble("ForbiddenMaxX", this.forbiddenArenaBounds.maxX);
			nbt.putDouble("ForbiddenMaxY", this.forbiddenArenaBounds.maxY);
			nbt.putDouble("ForbiddenMaxZ", this.forbiddenArenaBounds.maxZ);
		}
		if (this.forbiddenPushbackPos != null) {
			nbt.putInt("PushbackX", this.forbiddenPushbackPos.getX());
			nbt.putInt("PushbackY", this.forbiddenPushbackPos.getY());
			nbt.putInt("PushbackZ", this.forbiddenPushbackPos.getZ());
		}
	}

	@Override
	public void readCustomDataFromNbt(NbtCompound nbt) {
		float savedHealth = nbt.contains("Health", NbtElement.NUMBER_TYPE) ? nbt.getFloat("Health") : -1.0f;
		super.readCustomDataFromNbt(nbt);
		this.setRaidMember(nbt.getBoolean("NailoongRaidMember"));
		if (nbt.contains("NaiWaVariant", NbtElement.NUMBER_TYPE)) {
			this.setVariant(NaiWaVariant.byId(nbt.getByte("NaiWaVariant")), false);
		}
		if (this.getVariant().isMuscleWa()) {
			this.setEquipmentDropChance(EquipmentSlot.MAINHAND, 0.0f);
		}
		if (savedHealth > 0.0f) {
			this.setHealth(Math.min(savedHealth, this.getMaxHealth()));
		}
		if (nbt.containsUuid("NailoongRaidId")) {
			this.raidId = nbt.getUuid("NailoongRaidId");
		} else {
			this.raidId = null;
		}
		if (nbt.getBoolean("HasForbiddenBounds")) {
			this.forbiddenArenaBounds = new Box(
				nbt.getDouble("ForbiddenMinX"),
				nbt.getDouble("ForbiddenMinY"),
				nbt.getDouble("ForbiddenMinZ"),
				nbt.getDouble("ForbiddenMaxX"),
				nbt.getDouble("ForbiddenMaxY"),
				nbt.getDouble("ForbiddenMaxZ")
			);
		} else {
			this.forbiddenArenaBounds = null;
		}
		if (nbt.contains("PushbackX", NbtElement.NUMBER_TYPE)
			&& nbt.contains("PushbackY", NbtElement.NUMBER_TYPE)
			&& nbt.contains("PushbackZ", NbtElement.NUMBER_TYPE)) {
			this.forbiddenPushbackPos = new BlockPos(
				nbt.getInt("PushbackX"),
				nbt.getInt("PushbackY"),
				nbt.getInt("PushbackZ")
			);
		} else {
			this.forbiddenPushbackPos = null;
		}
		this.dataTracker.set(ENRAGED, this.getHealth() <= this.getMaxHealth() * 0.5f);
	}

	@Override
	public void tick() {
		super.tick();
		if (this.getWorld().isClient) {
			boolean laughingNow = this.isLaughing();
			if (!this.wasClientLaughing && laughingNow && onClientStartLaughingCallback != null) {
				onClientStartLaughingCallback.accept(this);
			}
			this.wasClientLaughing = laughingNow;

			if (this.getVariant().isRuinGuard() && this.age % 4 == 0) {
				double ox = (this.random.nextDouble() - 0.5) * 1.1;
				double oy = 0.25 + this.random.nextDouble() * 1.55;
				double oz = (this.random.nextDouble() - 0.5) * 1.1;
				this.getWorld().addParticle(SONIC_GOLD_PARTICLE, this.getX() + ox, this.getY() + oy, this.getZ() + oz, 0.0, 0.02, 0.0);
			}
		}
	}

	@Override
	public boolean tryAttack(Entity target) {
		if (this.getSkillState() != SKILL_IDLE) {
			return false;
		}
		boolean hit = super.tryAttack(target);
		if (hit && !this.getWorld().isClient) {
			if (this.getVariant().isMuscleWa() && target instanceof LivingEntity living) {
				living.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 0));
			}
			if (target instanceof ServerPlayerEntity player && this.getRandom().nextFloat() < 0.45f) {
				NailoongAssimilationManager.addAssimilationTicks(player, 240, true, this);
			}
		}
		return hit;
	}

	@Override
	public boolean damage(DamageSource source, float amount) {
		float effectiveBefore = this.getHealth() + this.getAbsorptionAmount();
		boolean damaged = super.damage(source, amount);
		float effectiveAfter = this.getHealth() + this.getAbsorptionAmount();
		if (damaged && effectiveBefore - effectiveAfter > 0.0f && !this.getWorld().isClient && this.isAlive()) {
			this.dataTracker.set(ENRAGED, this.getHealth() <= this.getMaxHealth() * 0.5f);

			byte state = this.getSkillState();
			if (state == SKILL_ADMIRE_BLOCK) {
				this.enterSkill(SKILL_IDLE);
				this.admireBlockPos = null;
			} else if (state == SKILL_LAUGHING && isMeleeInterrupt(source)) {
				this.enterSkill(SKILL_STAGGER);
				this.laughCooldown = LAUGH_COOLDOWN_TICKS;
				this.laughTargetUuid = null;
				this.getNavigation().stop();
				this.playSound(SoundEvents.ENTITY_FROG_HURT, 1.1f, 0.7f);
				if (this.getWorld() instanceof ServerWorld serverWorld) {
					serverWorld.spawnParticles(ParticleTypes.CRIT, this.getX(), this.getEyeY(), this.getZ(), 12, 0.35, 0.35, 0.35, 0.12);
				}
			}
		}
		return damaged;
	}

	private static boolean isMeleeInterrupt(DamageSource source) {
		return source.isDirect()
			&& !(source.getSource() instanceof ProjectileEntity)
			&& source.getSource() instanceof LivingEntity
			&& !source.isOf(DamageTypes.THORNS);
	}

	@Override
	public boolean handleFallDamage(float fallDistance, float damageMultiplier, DamageSource damageSource) {
		if (this.getSkillState() == SKILL_LEAPING || this.leapFallImmuneTicks > 0) {
			return false;
		}
		return super.handleFallDamage(fallDistance, damageMultiplier, damageSource);
	}

	@Override
	protected void mobTick() {
		super.mobTick();

		if (this.croakCooldown > 0) {
			this.croakCooldown--;
		}
		if (this.laughCooldown > 0) {
			this.laughCooldown--;
		}
		if (this.tongueCooldown > 0) {
			this.tongueCooldown--;
		}
		if (this.leapCooldown > 0) {
			this.leapCooldown--;
		}
		if (this.admireCooldown > 0) {
			this.admireCooldown--;
		}
		if (this.leapFallImmuneTicks > 0) {
			this.leapFallImmuneTicks--;
		}

		this.dataTracker.set(ENRAGED, this.getHealth() <= this.getMaxHealth() * 0.5f);

		// 常驻护卫 Buff（隐藏原版灰色药水泡防遮挡金色琥珀粒子）
		NaiWaVariant variant = this.getVariant();
		if (variant == NaiWaVariant.MUSCLE_WA_AXE) {
			StatusEffectInstance existing = this.getStatusEffect(StatusEffects.RESISTANCE);
			if (existing == null || existing.getDuration() <= 40) {
				this.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 80, 0, true, false, true));
			}
		} else if (variant == NaiWaVariant.MUSCLE_WA_SWORD) {
			StatusEffectInstance existing = this.getStatusEffect(StatusEffects.REGENERATION);
			if (existing == null || existing.getDuration() <= 40) {
				this.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 80, 1, true, false, true));
			}
		}

		// Boss 房禁区边界弹回保护（批次 4 遗迹接入）
		if (this.forbiddenArenaBounds != null && this.getBoundingBox().intersects(this.forbiddenArenaBounds)) {
			this.getNavigation().stop();
			if (this.getSkillState() == SKILL_LEAPING || this.getSkillState() == SKILL_LEAP_CHARGE) {
				this.enterSkill(SKILL_IDLE);
			}
			if (this.forbiddenPushbackPos != null) {
				Vec3d pushTarget = Vec3d.ofBottomCenter(this.forbiddenPushbackPos);
				Vec3d dir = pushTarget.subtract(this.getPos());
				double distSq = dir.horizontalLengthSquared();
				if (distSq > 0.04) {
					Vec3d norm = dir.normalize();
					this.setVelocity(norm.x * 0.65, 0.25, norm.z * 0.65);
					this.velocityModified = true;
				} else {
					this.refreshPositionAndAngles(pushTarget.x, pushTarget.y, pushTarget.z, this.getYaw(), this.getPitch());
				}
			}
			return;
		}

		byte state = this.getSkillState();
		if (state != SKILL_IDLE) {
			int elapsed = this.getSkillElapsed() + 1;
			this.dataTracker.set(SKILL_ELAPSED, elapsed);
			this.tickActiveSkill(state, elapsed);
			return;
		}

		if (this.tryStartBlockAdmire()) {
			return;
		}

		LivingEntity target = this.getTarget();
		if (target == null || !target.isAlive()) {
			return;
		}

		double dist = this.distanceTo(target);
		if (this.isEnraged() && this.leapCooldown <= 0 && this.isOnGround() && dist >= 3.5 && dist <= 11.0) {
			this.leapTargetPos = target.getPos();
			this.enterSkill(SKILL_LEAP_CHARGE);
			this.getNavigation().stop();
			this.getLookControl().lookAt(target, 45.0f, 45.0f);
			this.playSound(SoundEvents.ENTITY_FROG_AMBIENT, 1.0f, 0.7f);
			return;
		}

		if (this.croakCooldown <= 0 && dist <= 8.5) {
			this.enterSkill(SKILL_CROAK_CHARGE);
			this.getNavigation().stop();
			this.getLookControl().lookAt(target, 40.0f, 40.0f);
			this.playSound(ModSounds.EN, 1.1f, 0.75f);
			return;
		}

		boolean elevated = target.getY() - this.getY() >= 1.8 && dist <= 14.0;
		if (this.laughCooldown <= 0 && ((dist >= 5.5 && dist <= 14.0) || elevated)) {
			// 大笑错峰保护：10 格内已有其他奶蛙正在大笑时推迟 3 秒
			List<NaiWaEntity> laughingPeers = this.getWorld().getEntitiesByClass(
				NaiWaEntity.class,
				this.getBoundingBox().expand(10.0),
				other -> other != this && other.isAlive() && other.isLaughing() && other.squaredDistanceTo(this) <= 100.0
			);
			if (!laughingPeers.isEmpty()) {
				this.laughCooldown = 60;
			} else {
				this.laughTargetUuid = target.getUuid();
				this.enterSkill(SKILL_LAUGHING);
				this.getNavigation().stop();
				this.getLookControl().lookAt(target, 40.0f, 40.0f);
				return;
			}
		}

		if (this.tongueCooldown <= 0 && dist >= 6.5 && dist <= 15.0 && this.canSee(target)) {
			this.tongueFired = false;
			this.enterSkill(SKILL_TONGUE);
			this.getNavigation().stop();
			this.getLookControl().lookAt(target, 45.0f, 45.0f);
		}
	}

	private void tickActiveSkill(byte state, int elapsed) {
		LivingEntity target = this.getTarget();

		switch (state) {
			case SKILL_CROAK_CHARGE -> {
				this.getNavigation().stop();
				if (target != null) {
					this.getLookControl().lookAt(target, 40.0f, 40.0f);
				}
				if (this.getWorld() instanceof ServerWorld serverWorld && elapsed % 2 == 0) {
					serverWorld.spawnParticles(SONIC_GOLD_PARTICLE, this.getX(), this.getBodyY(0.45), this.getZ(), 4, 0.5, 0.35, 0.5, 0.04);
				}
				if (elapsed >= CROAK_CHARGE_TICKS) {
					this.releaseSonicCroak();
					this.croakCooldown = CROAK_COOLDOWN_TICKS;
					this.enterSkill(SKILL_IDLE);
				}
			}
			case SKILL_LAUGHING -> {
				this.getNavigation().stop();
				if (target != null) {
					this.getLookControl().lookAt(target, 35.0f, 35.0f);
				}
				if (elapsed % 20 == 0) {
					this.applyLaughPulse();
				}
				if (elapsed >= LAUGH_DURATION_TICKS) {
					this.laughCooldown = LAUGH_COOLDOWN_TICKS;
					this.laughTargetUuid = null;
					this.enterSkill(SKILL_IDLE);
				}
			}
			case SKILL_TONGUE -> {
				this.getNavigation().stop();
				if (target != null) {
					this.getLookControl().lookAt(target, 45.0f, 45.0f);
				}
				if (!this.tongueFired && elapsed >= 6) {
					this.tongueFired = true;
					this.executeTonguePull(target);
				}
				if (elapsed >= TONGUE_DURATION_TICKS) {
					this.tongueCooldown = TONGUE_COOLDOWN_TICKS;
					this.enterSkill(SKILL_IDLE);
				}
			}
			case SKILL_LEAP_CHARGE -> {
				this.getNavigation().stop();
				if (target != null && target.isAlive()) {
					this.leapTargetPos = target.getPos();
					this.getLookControl().lookAt(target, 45.0f, 45.0f);
				}
				if (this.getWorld() instanceof ServerWorld serverWorld && elapsed % 2 == 0) {
					serverWorld.spawnParticles(SONIC_GOLD_PARTICLE, this.getX(), this.getY() + 0.25, this.getZ(), 5, 0.45, 0.1, 0.45, 0.03);
				}
				if (elapsed >= LEAP_CHARGE_TICKS) {
					this.launchBodySlam();
					this.enterSkill(SKILL_LEAPING);
				}
			}
			case SKILL_LEAPING -> {
				this.leapFallImmuneTicks = 6;
				this.fallDistance = 0.0f;
				if ((elapsed >= 5 && (this.isOnGround() || this.isTouchingWater())) || elapsed >= 55) {
					boolean hitAnyPlayer = this.detonateBodySlam();
					this.leapCooldown = LEAP_COOLDOWN_TICKS;
					if (!hitAnyPlayer) {
						this.enterSkill(SKILL_BELLY_FLOP_STUN);
						this.getNavigation().stop();
						this.setVelocity(0.0, Math.min(0.0, this.getVelocity().y), 0.0);
						this.playSound(SoundEvents.ENTITY_FROG_HURT, 1.1f, 0.6f);
					} else {
						this.enterSkill(SKILL_IDLE);
					}
				}
			}
			case SKILL_BELLY_FLOP_STUN -> {
				this.getNavigation().stop();
				Vec3d vel = this.getVelocity();
				this.setVelocity(0.0, vel.y, 0.0);
				if (this.getWorld() instanceof ServerWorld serverWorld && elapsed % 5 == 0) {
					serverWorld.spawnParticles(ParticleTypes.CRIT, this.getX(), this.getY() + 0.9, this.getZ(), 4, 0.35, 0.2, 0.35, 0.05);
				}
				if (elapsed >= BELLY_FLOP_STUN_TICKS) {
					this.enterSkill(SKILL_IDLE);
				}
			}
			case SKILL_STAGGER -> {
				this.getNavigation().stop();
				if (elapsed >= STAGGER_TICKS) {
					this.enterSkill(SKILL_IDLE);
				}
			}
			case SKILL_ADMIRE_BLOCK -> {
				this.getNavigation().stop();
				if (this.admireBlockPos == null || !this.getWorld().getBlockState(this.admireBlockPos).isOf(ModBlocks.NAILOONG_BLOCK)) {
					this.admireBlockPos = null;
					this.enterSkill(SKILL_IDLE);
					return;
				}
				this.getLookControl().lookAt(
					this.admireBlockPos.getX() + 0.5,
					this.admireBlockPos.getY() + 0.5,
					this.admireBlockPos.getZ() + 0.5,
					30.0f,
					30.0f
				);
				if (this.getWorld() instanceof ServerWorld serverWorld && elapsed % 8 == 0) {
					serverWorld.spawnParticles(ParticleTypes.HEART, this.getX(), this.getEyeY() + 0.3, this.getZ(), 1, 0.2, 0.2, 0.2, 0.02);
				}
				if (elapsed >= ADMIRE_BLOCK_TICKS) {
					this.admireBlockPos = null;
					this.enterSkill(SKILL_IDLE);
				}
			}
			default -> this.enterSkill(SKILL_IDLE);
		}
	}

	private void releaseSonicCroak() {
		this.playSound(ModSounds.WOW, 1.8f, 0.55f);
		if (!(this.getWorld() instanceof ServerWorld serverWorld)) {
			return;
		}
		for (int i = 0; i < 36; i++) {
			double angle = (Math.PI * 2.0 * i) / 36.0;
			for (double r = 2.0; r <= 7.5; r += 2.75) {
				double px = this.getX() + Math.cos(angle) * r;
				double pz = this.getZ() + Math.sin(angle) * r;
				serverWorld.spawnParticles(SONIC_GOLD_PARTICLE, px, this.getY() + 0.6, pz, 1, 0.05, 0.05, 0.05, 0.02);
			}
		}
		serverWorld.spawnParticles(ParticleTypes.END_ROD, this.getX(), this.getBodyY(0.5), this.getZ(), 18, 1.4, 0.5, 1.4, 0.14);

		for (ServerPlayerEntity player : serverWorld.getPlayers()) {
			if (!player.isAlive() || player.isCreative() || player.isSpectator() || this.distanceTo(player) > 7.5f) {
				continue;
			}
			if (player.isBlocking()) {
				NailoongAssimilationManager.addAssimilationTicks(player, 80, false, this);
				serverWorld.playSound(
					null,
					player.getX(),
					player.getY(),
					player.getZ(),
					SoundEvents.ITEM_SHIELD_BLOCK,
					player.getSoundCategory(),
					1.0f,
					0.9f + this.getRandom().nextFloat() * 0.2f
				);
			} else {
				NailoongAssimilationManager.addAssimilationTicks(player, 160, false, this);
				player.damage(this.getDamageSources().indirectMagic(this, this), 4.0f);
			}
		}
	}

	private void applyLaughPulse() {
		if (!(this.getWorld() instanceof ServerWorld serverWorld)) {
			return;
		}
		Set<ServerPlayerEntity> affected = new LinkedHashSet<>();
		if (this.laughTargetUuid != null
			&& serverWorld.getPlayerByUuid(this.laughTargetUuid) instanceof ServerPlayerEntity locked
			&& locked.isAlive()
			&& !locked.isCreative()
			&& !locked.isSpectator()
			&& this.distanceTo(locked) <= 16.0f) {
			affected.add(locked);
		}
		for (ServerPlayerEntity player : serverWorld.getPlayers()) {
			if (player.isAlive() && !player.isCreative() && !player.isSpectator() && this.distanceTo(player) <= 10.0f) {
				affected.add(player);
			}
		}
		for (ServerPlayerEntity player : affected) {
			player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 30, 1));
			NailoongAssimilationManager.addAssimilationTicks(player, 80, false, this);
			player.damage(this.getDamageSources().indirectMagic(this, this), 1.5f);
			serverWorld.spawnParticles(SONIC_GOLD_PARTICLE, player.getX(), player.getBodyY(0.6), player.getZ(), 6, 0.35, 0.35, 0.35, 0.03);
		}
		this.heal(2.0f);
		serverWorld.spawnParticles(ParticleTypes.HEART, this.getX(), this.getEyeY() + 0.3, this.getZ(), 3, 0.3, 0.25, 0.3, 0.04);
	}

	private void executeTonguePull(@Nullable LivingEntity target) {
		if (target == null || !target.isAlive() || this.distanceTo(target) > 16.5f || !this.canSee(target)) {
			return;
		}
		this.playSound(SoundEvents.ENTITY_FROG_TONGUE, 1.3f, 0.75f);

		Vec3d mouth = new Vec3d(this.getX(), this.getEyeY() - 0.15, this.getZ());
		Vec3d dst = new Vec3d(target.getX(), target.getBodyY(0.55), target.getZ());
		if (this.getWorld() instanceof ServerWorld serverWorld) {
			int steps = Math.max(8, (int) (mouth.distanceTo(dst) * 3.0));
			for (int i = 0; i <= steps; i++) {
				double t = (double) i / (double) steps;
				Vec3d p = mouth.lerp(dst, t);
				serverWorld.spawnParticles(TONGUE_PINK_PARTICLE, p.x, p.y, p.z, 1, 0.02, 0.02, 0.02, 0.0);
			}
		}

		Vec3d pullVec = this.getPos().subtract(target.getPos());
		double horizDist = Math.sqrt(pullVec.x * pullVec.x + pullVec.z * pullVec.z);
		if (horizDist > 0.05) {
			double speed = MathHelper.clamp(horizDist * 0.14, 0.65, 1.45);
			target.setVelocity(
				(pullVec.x / horizDist) * speed,
				0.34,
				(pullVec.z / horizDist) * speed
			);
			target.velocityModified = true;
		}
		target.damage(this.getDamageSources().mobAttack(this), 2.0f);
	}

	private void launchBodySlam() {
		Vec3d dest = this.leapTargetPos != null ? this.leapTargetPos : this.getPos();
		if (this.forbiddenArenaBounds != null && this.forbiddenArenaBounds.contains(dest)) {
			this.enterSkill(SKILL_IDLE);
			return;
		}
		Vec3d diff = dest.subtract(this.getPos());
		double horiz = Math.sqrt(diff.x * diff.x + diff.z * diff.z);
		double speed = MathHelper.clamp(horiz * 0.11, 0.5, 1.2);
		double vx = horiz > 0.05 ? (diff.x / horiz) * speed : 0.0;
		double vz = horiz > 0.05 ? (diff.z / horiz) * speed : 0.0;
		this.setVelocity(vx, 0.82, vz);
		this.velocityModified = true;
		this.leapFallImmuneTicks = 10;
		this.playSound(SoundEvents.ENTITY_FROG_LONG_JUMP, 1.3f, 0.65f);
	}

	private boolean detonateBodySlam() {
		this.playSound(SoundEvents.ENTITY_IRON_GOLEM_ATTACK, 1.5f, 0.65f);
		if (this.getWorld() instanceof ServerWorld serverWorld) {
			serverWorld.spawnParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY() + 0.3, this.getZ(), 2, 0.4, 0.1, 0.4, 0.02);
			for (int i = 0; i < 24; i++) {
				double angle = (Math.PI * 2.0 * i) / 24.0;
				serverWorld.spawnParticles(
					SONIC_GOLD_PARTICLE,
					this.getX() + Math.cos(angle) * 2.8,
					this.getY() + 0.35,
					this.getZ() + Math.sin(angle) * 2.8,
					1,
					0.1,
					0.1,
					0.1,
					0.04
				);
			}
		}

		boolean hitAnyPlayer = false;
		List<LivingEntity> victims = this.getWorld().getEntitiesByClass(
			LivingEntity.class,
			this.getBoundingBox().expand(3.5),
			entity -> entity != this && entity.isAlive() && this.distanceTo(entity) <= 3.5f
		);
		for (LivingEntity victim : victims) {
			if (victim instanceof NaiWaEntity) {
				continue;
			}
			if (victim instanceof PlayerEntity player && !player.isCreative() && !player.isSpectator()) {
				hitAnyPlayer = true;
			}
			Vec3d away = victim.getPos().subtract(this.getPos());
			double dist = Math.sqrt(away.x * away.x + away.z * away.z);
			double nx = dist > 0.05 ? away.x / dist : (this.getRandom().nextDouble() - 0.5);
			double nz = dist > 0.05 ? away.z / dist : (this.getRandom().nextDouble() - 0.5);
			victim.addVelocity(nx * 0.85, 0.48, nz * 0.85);
			victim.velocityModified = true;

			if (!(victim instanceof NaiKidEntity)) {
				victim.damage(this.getDamageSources().mobAttack(this), 11.0f);
			}
		}
		return hitAnyPlayer;
	}

	private boolean tryStartBlockAdmire() {
		if (this.admireCooldown > 0) {
			return false;
		}
		this.blockScanTicks++;
		if (this.blockScanTicks < 10) {
			return false;
		}
		this.blockScanTicks = 0;

		BlockPos center = this.getBlockPos();
		BlockPos bestPos = null;
		double bestDistSq = 36.0 + 0.01;
		for (BlockPos pos : BlockPos.iterate(center.add(-6, -3, -6), center.add(6, 3, 6))) {
			if (this.getWorld().getBlockState(pos).isOf(ModBlocks.NAILOONG_BLOCK)) {
				double distSq = pos.getSquaredDistance(this.getPos());
				if (distSq <= bestDistSq) {
					bestDistSq = distSq;
					bestPos = pos.toImmutable();
				}
			}
		}
		if (bestPos == null) {
			return false;
		}
		this.admireBlockPos = bestPos;
		this.admireCooldown = ADMIRE_BLOCK_COOLDOWN_TICKS;
		this.enterSkill(SKILL_ADMIRE_BLOCK);
		this.getNavigation().stop();
		this.playSound(ModSounds.WOW, 1.2f, 0.85f);
		return true;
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

	private static class NaiWaMeleeGoal extends MeleeAttackGoal {
		private final NaiWaEntity naiWa;

		public NaiWaMeleeGoal(NaiWaEntity naiWa, double speed, boolean pauseWhenMobIdle) {
			super(naiWa, speed, pauseWhenMobIdle);
			this.naiWa = naiWa;
		}

		@Override
		public boolean canStart() {
			return this.naiWa.getSkillState() == SKILL_IDLE && super.canStart();
		}

		@Override
		public boolean shouldContinue() {
			return this.naiWa.getSkillState() == SKILL_IDLE && super.shouldContinue();
		}
	}
}
