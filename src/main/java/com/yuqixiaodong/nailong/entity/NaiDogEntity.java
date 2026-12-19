package com.yuqixiaodong.nailong.entity;

import com.yuqixiaodong.nailong.block.ModBlocks;
import com.yuqixiaodong.nailong.boss.BossPetSuppressionHelper;
import com.yuqixiaodong.nailong.boss.NailoongTierBoss;
import com.yuqixiaodong.nailong.item.ModItems;
import com.yuqixiaodong.nailong.item.NaiDogEggItem;
import com.yuqixiaodong.nailong.sound.ModSounds;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Ownable;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.boss.dragon.EnderDragonPart;
import net.minecraft.entity.mob.WardenEntity;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.sound.SoundCategory;
import net.minecraft.particle.DustParticleEffect;
import org.joml.Vector3f;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.AttackWithOwnerGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.TrackOwnerAttackerGoal;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.GhastEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class NaiDogEntity extends TameableEntity {
	public static final int INVENTORY_SIZE = 27;
	public static final int TAUNT_COOLDOWN_TICKS = 280;
	public static final int AWAKENED_TAUNT_COOLDOWN_TICKS = 240;
	public static final int TAUNT_DURATION_TICKS = 100;
	public static final double TAUNT_RADIUS = 10.0;
	public static final double GUARD_RADIUS = 12.0;
	public static final double DAMPING_RADIUS = 12.0;
	public static final double BOSS_SUPPRESSION_RADIUS = 40.0;
	private static final DustParticleEffect AWAKEN_AMBER_PARTICLE = new DustParticleEffect(new Vector3f(1.0f, 0.80f, 0.16f), 1.45f);

	public enum Mode {
		FOLLOW,
		GUARD,
		SIT;

		public Mode next() {
			return values()[(this.ordinal() + 1) % values().length];
		}
	}

	private static final TrackedData<Byte> MODE = DataTracker.registerData(NaiDogEntity.class, TrackedDataHandlerRegistry.BYTE);
	private static final TrackedData<Boolean> BARKING = DataTracker.registerData(NaiDogEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
	private static final TrackedData<Integer> AWAKENING_TIER = DataTracker.registerData(NaiDogEntity.class, TrackedDataHandlerRegistry.INTEGER);

	private final SimpleInventory inventory = new SimpleInventory(INVENTORY_SIZE) {
		@Override
		public boolean canPlayerUse(PlayerEntity player) {
			return NaiDogEntity.this.isAlive() && player.squaredDistanceTo(NaiDogEntity.this) < 64.0;
		}
	};

	private int awakeningTier = 0;
	@Nullable
	private BlockPos guardPos;
	private String ownerName = "";
	private int tauntCooldown = 0;
	private int tauntBraceTicks = 0;
	private int lastDamagedAge = -1000;
	private boolean bypassTauntBrace = false;
	private int barkTicks = 0;
	private int cutsceneLockTicks = 0;
	private final Map<UUID, Long> tauntedMobExpiries = new HashMap<>();
	private boolean dormantHandled = false;

	public NaiDogEntity(EntityType<? extends TameableEntity> entityType, World world) {
		super(entityType, world);
		this.setPersistent();
		this.setInSittingPose(true);
	}

	public static DefaultAttributeContainer.Builder createNaiDogAttributes() {
		return MobEntity.createMobAttributes()
			.add(EntityAttributes.GENERIC_MAX_HEALTH, 90.0)
			.add(EntityAttributes.GENERIC_ARMOR, 12.0)
			.add(EntityAttributes.GENERIC_ARMOR_TOUGHNESS, 2.0)
			.add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.55)
			.add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 5.0)
			.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.32)
			.add(EntityAttributes.GENERIC_FOLLOW_RANGE, 24.0);
	}

	@Override
	protected void initDataTracker(DataTracker.Builder builder) {
		super.initDataTracker(builder);
		builder.add(MODE, (byte) Mode.FOLLOW.ordinal());
		builder.add(BARKING, false);
		builder.add(AWAKENING_TIER, 0);
	}

	@Override
	protected void initGoals() {
		this.goalSelector.add(1, new SwimGoal(this));
		this.goalSelector.add(2, new StayWhileSittingGoal());
		this.goalSelector.add(3, new MeleeAttackGoal(this, 1.25, true));
		this.goalSelector.add(4, new FollowModeGoal());
		this.goalSelector.add(5, new GuardReturnGoal());
		this.goalSelector.add(8, new LookAtEntityGoal(this, PlayerEntity.class, 8.0f));
		this.goalSelector.add(9, new LookAroundGoal(this));
		this.targetSelector.add(1, new TrackOwnerAttackerGoal(this));
		this.targetSelector.add(2, new AttackWithOwnerGoal(this));
		this.targetSelector.add(3, new RevengeGoal(this).setGroupRevenge());
		this.targetSelector.add(4, new ActiveTargetGoal<>(this, HostileEntity.class, 10, true, false, this::isGuardTarget));
	}

	// ---------------------------------------------------------------- state

	public Mode getMode() {
		int ordinal = this.dataTracker.get(MODE);
		Mode[] modes = Mode.values();
		return modes[Math.max(0, Math.min(modes.length - 1, ordinal))];
	}

	public void setMode(Mode mode) {
		this.dataTracker.set(MODE, (byte) mode.ordinal());
		if (mode == Mode.GUARD) {
			this.guardPos = this.getBlockPos();
		}
		this.setInSittingPose(mode == Mode.SIT);
		this.getNavigation().stop();
		if (mode == Mode.SIT) {
			this.setTarget(null);
		}
	}

	public void setGuardPos(@Nullable BlockPos pos) {
		this.guardPos = pos == null ? null : pos.toImmutable();
	}

	public boolean isCutsceneLocked() {
		return this.cutsceneLockTicks > 0;
	}

	/**
	 * 仅用于 Sigma 试炼运镜期短暂锁控与无敌保护（非持久化、自动倒计时归零兜底，防止崩服永久卡死）。
	 */
	public void setCutsceneLocked(int maxTicks) {
		this.cutsceneLockTicks = Math.max(0, maxTicks);
		if (this.cutsceneLockTicks > 0) {
			this.getNavigation().stop();
			this.setTarget(null);
			this.setVelocity(0.0, this.getVelocity().y, 0.0);
			this.velocityModified = true;
		}
	}

	public boolean isBarking() {
		return this.dataTracker.get(BARKING);
	}

	public int getAwakeningTier() {
		return this.dataTracker.get(AWAKENING_TIER);
	}

	public void setAwakeningTier(int tier) {
		int clamped = Math.max(0, tier);
		this.awakeningTier = clamped;
		this.dataTracker.set(AWAKENING_TIER, clamped);
		if (!this.getWorld().isClient) {
			this.applyAwakeningAttributes(false);
		}
	}

	public void applyAwakeningAttributes(boolean healToFull) {
		boolean awakened = this.awakeningTier >= 1;
		setBaseAttribute(EntityAttributes.GENERIC_MAX_HEALTH, awakened ? 130.0 : 90.0);
		setBaseAttribute(EntityAttributes.GENERIC_ARMOR, awakened ? 15.0 : 12.0);
		setBaseAttribute(EntityAttributes.GENERIC_ARMOR_TOUGHNESS, awakened ? 6.0 : 2.0);
		setBaseAttribute(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, awakened ? 0.70 : 0.55);
		setBaseAttribute(EntityAttributes.GENERIC_ATTACK_DAMAGE, awakened ? 8.0 : 5.0);
		if (healToFull) {
			this.setHealth(this.getMaxHealth());
		} else if (this.getHealth() > this.getMaxHealth()) {
			this.setHealth(this.getMaxHealth());
		}
	}

	private void setBaseAttribute(net.minecraft.registry.entry.RegistryEntry<net.minecraft.entity.attribute.EntityAttribute> attr, double value) {
		EntityAttributeInstance instance = this.getAttributeInstance(attr);
		if (instance != null) {
			instance.setBaseValue(value);
		}
	}

	public int getTauntCooldownTicks() {
		return this.getAwakeningTier() >= 1 ? AWAKENED_TAUNT_COOLDOWN_TICKS : TAUNT_COOLDOWN_TICKS;
	}

	/**
	 * 主人手持运动犬蛋白粉右键已驯服奶狗：未觉醒时消耗 1 罐完成 1 阶觉醒，已觉醒时提示并拦截防误吃。
	 */
	public ActionResult tryAwakenWithProteinPowder(PlayerEntity player, ItemStack stack) {
		World world = this.getWorld();
		if (!this.isOwner(player)) {
			if (!world.isClient) {
				player.sendMessage(Text.translatable("message.nailoong.nai_dog.not_owner"), true);
			}
			return ActionResult.success(world.isClient);
		}
		if (this.getAwakeningTier() >= 1) {
			if (!world.isClient) {
				player.sendMessage(Text.translatable("message.nailoong.nai_dog.already_awakened"), true);
			}
			return ActionResult.success(world.isClient);
		}
		if (!world.isClient && world instanceof ServerWorld serverWorld) {
			stack.decrementUnlessCreative(1, player);
			this.setAwakeningTier(1);
			this.applyAwakeningAttributes(true);
			this.playSound(ModSounds.NAI_DOG_TAME, 1.15f, 1.2f);
			serverWorld.playSound(
				null,
				this.getX(),
				this.getY(),
				this.getZ(),
				SoundEvents.BLOCK_AMETHYST_CLUSTER_BREAK,
				SoundCategory.NEUTRAL,
				1.1f,
				1.15f
			);
			serverWorld.playSound(
				null,
				this.getX(),
				this.getY(),
				this.getZ(),
				SoundEvents.ENTITY_PLAYER_LEVELUP,
				SoundCategory.NEUTRAL,
				0.9f,
				1.25f
			);
			serverWorld.spawnParticles(AWAKEN_AMBER_PARTICLE, this.getX(), this.getBodyY(0.55), this.getZ(), 32, 0.55, 0.55, 0.55, 0.08);
			serverWorld.spawnParticles(ParticleTypes.END_ROD, this.getX(), this.getBodyY(0.6), this.getZ(), 20, 0.45, 0.45, 0.45, 0.08);
			serverWorld.spawnParticles(ParticleTypes.WAX_ON, this.getX(), this.getBodyY(0.6), this.getZ(), 18, 0.45, 0.4, 0.45, 0.06);
			player.sendMessage(
				Text.translatable(
					"message.nailoong.nai_dog.awakened_tier_1",
					this.getDisplayName(),
					Math.round(this.getNonBossDamageReduction(1) * 100.0f)
				).formatted(Formatting.GOLD),
				true
			);
		}
		return ActionResult.success(world.isClient);
	}

	/**
	 * 检查玩家 12 格内（同维度）是否存在处于 FOLLOW/GUARD 的自身 1 阶觉醒奶狗，用于 -15% 同化缓释被动。
	 */
	public static boolean hasAwakenedDampingDogNearby(ServerPlayerEntity player) {
		if (player == null || !player.isAlive()) {
			return false;
		}
		ServerWorld world = player.getServerWorld();
		Box box = player.getBoundingBox().expand(DAMPING_RADIUS);
		double maxDistSq = DAMPING_RADIUS * DAMPING_RADIUS;
		List<NaiDogEntity> dogs = world.getEntitiesByClass(
			NaiDogEntity.class,
			box,
			dog -> dog.isAlive()
				&& dog.isTamed()
				&& dog.getAwakeningTier() >= 1
				&& player.getUuid().equals(dog.getOwnerUuid())
				&& (dog.getMode() == Mode.FOLLOW || dog.getMode() == Mode.GUARD)
				&& !dog.isInSittingPose()
				&& dog.squaredDistanceTo(player) <= maxDistSq
		);
		return !dogs.isEmpty();
	}

	@Nullable
	public NailoongTierBoss findActiveSuppressingBoss() {
		if (this.getWorld().isClient) {
			return null;
		}
		Box area = this.getBoundingBox().expand(BOSS_SUPPRESSION_RADIUS);
		double maxDistSq = BOSS_SUPPRESSION_RADIUS * BOSS_SUPPRESSION_RADIUS;
		NailoongTierBoss highest = null;
		List<LivingEntity> candidates = this.getWorld().getEntitiesByClass(
			LivingEntity.class,
			area,
			e -> e.isAlive() && e instanceof NailoongTierBoss boss && boss.isBossFightActive() && e.squaredDistanceTo(this) <= maxDistSq
		);
		for (LivingEntity e : candidates) {
			NailoongTierBoss boss = (NailoongTierBoss) e;
			if (highest == null || boss.getBossTier() > highest.getBossTier()) {
				highest = boss;
			}
		}
		return highest;
	}

	@Override
	public void heal(float amount) {
		float effective = amount;
		if (!this.getWorld().isClient && effective > 0.0f) {
			NailoongTierBoss activeBoss = this.findActiveSuppressingBoss();
			if (activeBoss != null && activeBoss.isSecondPhase()) {
				effective *= BossPetSuppressionHelper.getPhaseTwoPetHealMultiplier(activeBoss, this);
			}
		}
		if (effective > 0.0f) {
			super.heal(effective);
		}
	}

	/**
	 * 供批次 3 猛奶-Sigma 等阶位 Boss 调用：按跨阶破宠公式计算二阶段伤害倍率与无视护甲判定。
	 */
	public boolean damageFromTierBoss(NailoongTierBoss boss, DamageSource normalSource, float baseAmount) {
		float multiplier = BossPetSuppressionHelper.getPhaseTwoPetDamageMultiplier(boss, this);
		float finalDamage = baseAmount * multiplier;
		if (BossPetSuppressionHelper.doesPhaseTwoIgnorePetArmor(boss, this)) {
			this.bypassTauntBrace = true;
			try {
				return this.damage(this.getDamageSources().magic(), finalDamage);
			} finally {
				this.bypassTauntBrace = false;
			}
		}
		return this.damage(normalSource, finalDamage);
	}

	/**
	 * 供批次 3 猛奶-Sigma 等阶位 Boss 调用：转阶段怒吼对宠物造成按最大生命比例计算的真伤。
	 */
	public boolean applyBossPhaseTransitionRoar(NailoongTierBoss boss) {
		float ratio = BossPetSuppressionHelper.getPhaseTransitionRoarTrueDamageRatio(boss, this);
		if (ratio <= 0.0f) {
			return false;
		}
		float trueDamage = this.getMaxHealth() * ratio;
		this.bypassTauntBrace = true;
		try {
			return this.damage(this.getDamageSources().magic(), trueDamage);
		} finally {
			this.bypassTauntBrace = false;
		}
	}

	public SimpleInventory getDogInventory() {
		return this.inventory;
	}

	private boolean combatReady() {
		return this.isTamed() && this.getMode() != Mode.SIT;
	}

	private boolean isGuardTarget(LivingEntity target) {
		if (!this.isTamed() || this.getMode() != Mode.GUARD || this.guardPos == null) {
			return false;
		}
		return target.squaredDistanceTo(Vec3d.ofCenter(this.guardPos)) <= GUARD_RADIUS * GUARD_RADIUS;
	}

	// ---------------------------------------------------------------- interaction

	@Override
	public ActionResult interactMob(PlayerEntity player, Hand hand) {
		ItemStack stack = player.getStackInHand(hand);
		World world = this.getWorld();

		if (!this.isTamed()) {
			if (stack.isOf(ModItems.YELLOW_PEACH)) {
				if (!world.isClient) {
					this.tameBy(player, stack);
				}
				return ActionResult.success(world.isClient);
			}
			if (hand == Hand.MAIN_HAND && !player.getOffHandStack().isOf(ModItems.YELLOW_PEACH)) {
				if (!world.isClient) {
					player.sendMessage(Text.translatable("message.nailoong.nai_dog.need_peach"), true);
				}
				return ActionResult.success(world.isClient);
			}
			return ActionResult.PASS;
		}

		if (!this.isOwner(player)) {
			if (hand == Hand.MAIN_HAND && !world.isClient) {
				player.sendMessage(Text.translatable("message.nailoong.nai_dog.not_owner"), true);
			}
			return ActionResult.success(world.isClient);
		}
		if (hand != Hand.MAIN_HAND) {
			return ActionResult.PASS;
		}

		if (player.isSneaking()) {
			if (!world.isClient) {
				Mode next = this.getMode().next();
				this.setMode(next);
				player.sendMessage(
					Text.translatable("message.nailoong.nai_dog.mode." + next.name().toLowerCase(), this.getStorageDisplayName()),
					true
				);
				((ServerWorld) world).spawnParticles(ParticleTypes.NOTE, this.getX(), this.getBodyY(1.0), this.getZ(), 3, 0.3, 0.2, 0.3, 0.0);
			}
			return ActionResult.success(world.isClient);
		}

		if (stack.isOf(ModItems.SPORT_DOG_PROTEIN_POWDER)) {
			return this.tryAwakenWithProteinPowder(player, stack);
		}

		float heal = healAmount(stack);
		if (heal > 0.0f && this.getHealth() < this.getMaxHealth()) {
			if (!world.isClient) {
				stack.decrementUnlessCreative(1, player);
				this.heal(heal);
				if (stack.isOf(ModItems.YELLOW_PEACH)) {
					this.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 160, 0));
					NailoongTierBoss activeBoss = this.findActiveSuppressingBoss();
					if (activeBoss != null && BossPetSuppressionHelper.isYellowPeachAbsorptionBlocked(activeBoss, this)) {
						player.sendMessage(Text.translatable("message.nailoong.nai_dog.peach_absorption_blocked"), true);
					} else {
						this.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 160, 0));
					}
				}
				((ServerWorld) world).spawnParticles(ParticleTypes.HEART, this.getX(), this.getBodyY(1.0), this.getZ(), 6, 0.3, 0.3, 0.3, 0.0);
				this.playSound(SoundEvents.ENTITY_WOLF_AMBIENT, 0.8f, this.getSoundPitch());
			}
			return ActionResult.success(world.isClient);
		}

		if (!world.isClient) {
			player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
				(syncId, playerInventory, p) -> GenericContainerScreenHandler.createGeneric9x3(syncId, playerInventory, this.inventory),
				this.getStorageDisplayName()
			));
		}
		return ActionResult.success(world.isClient);
	}

	private static float healAmount(ItemStack stack) {
		if (stack.isEmpty()) {
			return 0.0f;
		}
		if (stack.isOf(ModBlocks.NAILOONG_BLOCK.asItem())) {
			return 50.0f;
		}
		if (stack.isOf(ModItems.YELLOW_PEACH)) {
			return 30.0f;
		}
		if (stack.isOf(ModItems.NAILOONG_EGG)) {
			return 6.0f;
		}
		if (stack.isOf(Items.COOKED_BEEF) || stack.isOf(Items.COOKED_PORKCHOP) || stack.isOf(Items.COOKED_CHICKEN)
			|| stack.isOf(Items.COOKED_MUTTON) || stack.isOf(Items.COOKED_RABBIT)
			|| stack.isOf(Items.COOKED_COD) || stack.isOf(Items.COOKED_SALMON)) {
			return 4.0f;
		}
		return 0.0f;
	}

	private void tameBy(PlayerEntity player, ItemStack stack) {
		stack.decrementUnlessCreative(1, player);
		this.setOwner(player);
		this.ownerName = player.getName().getString();
		this.setHealth(this.getMaxHealth());
		this.setMode(Mode.FOLLOW);
		this.setTarget(null);
		this.playSound(ModSounds.NAI_DOG_TAME, 1.0f, 1.0f);
		((ServerWorld) this.getWorld()).spawnParticles(ParticleTypes.HEART, this.getX(), this.getBodyY(1.0), this.getZ(), 10, 0.4, 0.4, 0.4, 0.0);
		player.sendMessage(Text.translatable("message.nailoong.nai_dog.tamed"), true);
	}

	// ---------------------------------------------------------------- tick / skills

	@Override
	public void tick() {
		super.tick();
		if (!this.getWorld().isClient && this.getWorld() instanceof ServerWorld world) {
			this.serverTick(world);
		}
	}

	private void serverTick(ServerWorld world) {
		if (this.cutsceneLockTicks > 0) {
			this.cutsceneLockTicks--;
			this.getNavigation().stop();
			this.setTarget(null);
			this.setVelocity(0.0, this.getVelocity().y, 0.0);
			this.velocityModified = true;
			return;
		}
		if (!this.isTamed()) {
			if (!this.isInSittingPose()) {
				this.setInSittingPose(true);
			}
			if (this.getTarget() != null) {
				this.setTarget(null);
			}
			return;
		}
		boolean shouldSit = this.getMode() == Mode.SIT;
		if (this.isInSittingPose() != shouldSit) {
			this.setInSittingPose(shouldSit);
		}
		if (shouldSit && this.getTarget() != null) {
			this.setTarget(null);
		}
		if (this.age % 100 == 0 && this.getOwner() instanceof PlayerEntity owner) {
			this.ownerName = owner.getName().getString();
		}
		if (this.tauntCooldown > 0) {
			this.tauntCooldown--;
		}
		if (this.tauntBraceTicks > 0) {
			this.tauntBraceTicks--;
		}
		if (this.barkTicks > 0 && --this.barkTicks == 0) {
			this.dataTracker.set(BARKING, false);
		}
		if (!this.tauntedMobExpiries.isEmpty()) {
			long now = world.getTime();
			Iterator<Map.Entry<UUID, Long>> it = this.tauntedMobExpiries.entrySet().iterator();
			while (it.hasNext()) {
				Map.Entry<UUID, Long> entry = it.next();
				if (now >= entry.getValue()) {
					it.remove();
					continue;
				}
				if (this.age % 5 == 0 && world.getEntity(entry.getKey()) instanceof MobEntity mob && mob.isAlive() && mob.getTarget() != this) {
					mob.setTarget(this);
				}
			}
		}
		if (this.combatReady() && this.tauntCooldown <= 0 && this.age % 10 == 0) {
			this.tryTaunt(world);
		}
		if (this.getMode() == Mode.GUARD && this.guardPos != null) {
			LivingEntity target = this.getTarget();
			if (target != null && target.squaredDistanceTo(Vec3d.ofCenter(this.guardPos)) > (GUARD_RADIUS + 6.0) * (GUARD_RADIUS + 6.0)) {
				this.setTarget(null);
			}
		}
		// 全阶脱战缓回（距上次受击 > 6s 且 40 格内无激活态阶位 Boss 时每 2s 回 1 HP）+ 觉醒战斗轻自愈（每 3s 回 1 HP，受二阶段治疗压制约束）
		if (this.isTamed() && this.isAlive() && this.getHealth() < this.getMaxHealth()) {
			if (this.age - this.lastDamagedAge > 120 && this.age % 40 == 0 && this.findActiveSuppressingBoss() == null) {
				this.heal(1.0f);
			}
			if (this.getAwakeningTier() >= 1 && this.age % 60 == 0) {
				this.heal(1.0f);
			}
		}
	}

	private void tryTaunt(ServerWorld world) {
		LivingEntity owner = this.getOwner();
		Box box = this.getBoundingBox().expand(TAUNT_RADIUS);
		List<HostileEntity> mobs = world.getEntitiesByClass(
			HostileEntity.class, box,
			mob -> mob.isAlive() && mob.squaredDistanceTo(this) <= TAUNT_RADIUS * TAUNT_RADIUS
		);
		boolean trigger = false;
		for (HostileEntity mob : mobs) {
			LivingEntity t = mob.getTarget();
			if (t == this || (owner != null && t == owner) || (t instanceof DounaiEntity dounai && dounai.isInActiveRaid())) {
				trigger = true;
				break;
			}
		}
		if (!trigger) {
			return;
		}
		this.tauntCooldown = this.getTauntCooldownTicks();
		this.barkTicks = 14;
		this.dataTracker.set(BARKING, true);
		this.playSound(SoundEvents.ENTITY_WOLF_AMBIENT, 1.3f, 1.45f);
		this.playSound(SoundEvents.ENTITY_WOLF_GROWL, 0.8f, 1.5f);
		this.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, TAUNT_DURATION_TICKS, 1));

		// expanding milk-white shockwave rings
		for (int ring = 0; ring < 3; ring++) {
			double speed = 0.25 + ring * 0.15;
			for (int i = 0; i < 28; i++) {
				double a = i / 28.0 * Math.PI * 2.0;
				world.spawnParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.5 + ring * 0.15, this.getZ(), 0, Math.cos(a), 0.0, Math.sin(a), speed);
			}
		}
		world.spawnParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 0.8, this.getZ(), 12, 0.5, 0.4, 0.5, 0.05);

		this.tauntedMobExpiries.clear();
		long now = world.getTime();
		int minBossDuration = Integer.MAX_VALUE;
		for (HostileEntity mob : mobs) {
			int duration;
			if (mob instanceof NailoongTierBoss tierBoss) {
				duration = BossPetSuppressionHelper.getTauntDurationTicks(tierBoss, this);
				if (duration < minBossDuration) {
					minBossDuration = duration;
				}
			} else {
				duration = TAUNT_DURATION_TICKS;
			}
			long until = now + duration;
			mob.setTarget(this);
			NaiDogTaunt.mark(mob, this, until);
			this.tauntedMobExpiries.put(mob.getUuid(), until);
		}
		int braceDuration = minBossDuration < Integer.MAX_VALUE ? minBossDuration : TAUNT_DURATION_TICKS;
		this.tauntBraceTicks = Math.max(this.tauntBraceTicks, braceDuration);
	}

	public Text getStorageDisplayName() {
		int tier = this.getAwakeningTier();
		if (tier >= 1) {
			return Text.translatable("container.nailoong.nai_dog.awakened_title", this.getDisplayName(), tier);
		}
		return this.getDisplayName();
	}

	public float getNonBossDamageReduction(int tier) {
		if (tier <= 0) {
			return 0.0f;
		}
		return Math.min(0.60f, 0.10f + 0.10f * tier);
	}

	private static boolean isBossEntity(@Nullable Entity entity) {
		Entity current = entity;
		for (int depth = 0; depth < 4 && current != null; depth++) {
			if (current instanceof NailoongTierBoss
				|| current instanceof EnderDragonEntity
				|| current instanceof EnderDragonPart
				|| current instanceof WitherEntity
				|| current instanceof WardenEntity) {
				return true;
			}
			if (current instanceof Ownable ownable) {
				Entity owner = ownable.getOwner();
				if (owner == current) {
					break;
				}
				current = owner;
			} else {
				break;
			}
		}
		return false;
	}

	@Override
	public boolean damage(DamageSource source, float amount) {
		if (this.cutsceneLockTicks > 0 && !source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			return false;
		}
		// Friendly-fire immunity (never blocks /kill, void and other invulnerability-bypassing damage).
		if (this.isTamed() && this.getOwnerUuid() != null && !source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			UUID ownerId = this.getOwnerUuid();
			Entity attacker = source.getAttacker();
			if (attacker != null && ownerId.equals(attacker.getUuid())) {
				return false;
			}
			if (isOwnedBy(attacker, ownerId) || isOwnedBy(source.getSource(), ownerId)) {
				return false;
			}
		}
		// 晶甲护体：已觉醒奶狗对所有非 Boss 实体来源伤害按阶位减伤（Boss 严格走 BossPetSuppressionHelper）
		int tier = this.getAwakeningTier();
		if (tier >= 1 && !source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			Entity attacker = source.getAttacker();
			Entity direct = source.getSource();
			if ((attacker != null || direct != null) && !isBossEntity(attacker) && !isBossEntity(direct)) {
				float reduction = this.getNonBossDamageReduction(tier);
				amount *= (1.0f - reduction);
			}
		}
		// 护主嘲讽抗压减伤（Taunt Bracing）：嘲讽期间额外减伤 20%（排除无视无敌、转阶段真伤与越阶二阶段破甲特攻）
		if (this.tauntBraceTicks > 0 && !this.bypassTauntBrace && !source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			Entity attacker = source.getAttacker();
			boolean underTieredPhaseTwoBoss = attacker instanceof NailoongTierBoss b
				&& b.isSecondPhase()
				&& BossPetSuppressionHelper.getTierGap(b, this) >= 1;
			if (!underTieredPhaseTwoBoss) {
				amount *= 0.80f;
			}
		}
		boolean hurt = super.damage(source, amount);
		if (hurt && amount > 0.0f) {
			this.lastDamagedAge = this.age;
		}
		return hurt;
	}

	private static boolean isOwnedBy(@Nullable Entity entity, UUID ownerId) {
		if (entity instanceof Ownable ownable) {
			Entity owner = ownable.getOwner();
			return owner != null && ownerId.equals(owner.getUuid());
		}
		return false;
	}

	@Override
	public boolean canAttackWithOwner(LivingEntity target, LivingEntity owner) {
		if (target instanceof CreeperEntity || target instanceof GhastEntity || target instanceof DounaiEntity) {
			return false;
		}
		if (target instanceof NaiDogEntity other) {
			return other.getOwnerUuid() == null || !other.getOwnerUuid().equals(this.getOwnerUuid());
		}
		if (target instanceof TameableEntity pet && pet.isTamed() && owner != null && owner.getUuid().equals(pet.getOwnerUuid())) {
			return false;
		}
		if (target instanceof PlayerEntity targetPlayer && owner instanceof PlayerEntity ownerPlayer && !ownerPlayer.shouldDamagePlayer(targetPlayer)) {
			return false;
		}
		return true;
	}

	// ---------------------------------------------------------------- dormant (death replacement)

	@Override
	public void onDeath(DamageSource damageSource) {
		if (!this.getWorld().isClient && this.getWorld() instanceof ServerWorld world && this.isTamed() && !this.dormantHandled) {
			this.dormantHandled = true;
			this.packAndDeliver(world);
			this.discard();
			return;
		}
		super.onDeath(damageSource);
	}

	private NbtCompound buildDormantData(ServerWorld world) {
		NbtCompound data = new NbtCompound();
		data.putBoolean(NaiDogEggItem.KEY_DORMANT, true);
		UUID ownerId = this.getOwnerUuid();
		if (ownerId != null) {
			data.putUuid("Owner", ownerId);
		}
		LivingEntity owner = this.getOwner();
		String name = owner != null ? owner.getName().getString() : this.ownerName;
		data.putString("OwnerName", name == null ? "" : name);
		if (this.hasCustomName() && this.getCustomName() != null) {
			data.putString("DogName", Text.Serialization.toJsonString(this.getCustomName(), world.getRegistryManager()));
		}
		data.putInt("Tier", this.getAwakeningTier());
		DefaultedList<ItemStack> items = DefaultedList.ofSize(INVENTORY_SIZE, ItemStack.EMPTY);
		for (int i = 0; i < INVENTORY_SIZE; i++) {
			items.set(i, this.inventory.getStack(i).copy());
		}
		Inventories.writeNbt(data, items, world.getRegistryManager());
		data.putLong(NaiDogEggItem.KEY_READY_TICK, world.getTime() + NaiDogEggItem.WAKE_COOLDOWN_TICKS);
		return data;
	}

	private void packAndDeliver(ServerWorld world) {
		NbtCompound data = this.buildDormantData(world);
		this.inventory.clear();
		ItemStack egg = NaiDogEggItem.createDormantStack(data);

		world.spawnParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.5, this.getZ(), 40, 0.4, 0.4, 0.4, 0.05);
		world.spawnParticles(ParticleTypes.POOF, this.getX(), this.getY() + 0.4, this.getZ(), 15, 0.4, 0.3, 0.4, 0.03);

		ServerPlayerEntity owner = null;
		UUID ownerId = this.getOwnerUuid();
		if (ownerId != null && world.getServer() != null) {
			owner = world.getServer().getPlayerManager().getPlayer(ownerId);
		}
		Text dogName = this.getDisplayName();
		if (owner != null && !owner.isRemoved() && owner.getInventory().getEmptySlot() >= 0) {
			owner.getInventory().insertStack(egg);
			owner.sendMessage(Text.translatable("message.nailoong.nai_dog.packed_inventory", dogName).formatted(Formatting.YELLOW), false);
			return;
		}

		double x = this.getX();
		double y = this.getY();
		double z = this.getZ();
		if (y < world.getBottomY() + 1.0) {
			if (owner != null && owner.getWorld() == world) {
				x = owner.getX();
				y = owner.getY();
				z = owner.getZ();
			} else {
				BlockPos spawn = world.getTopPosition(Heightmap.Type.MOTION_BLOCKING, world.getSpawnPos());
				x = spawn.getX() + 0.5;
				y = spawn.getY() + 1.0;
				z = spawn.getZ() + 0.5;
			}
		}
		ItemEntity drop = new ItemEntity(world, x, y, z, egg);
		NaiDogEggItem.protectDormantDrop(drop);
		drop.setVelocity(0.0, 0.1, 0.0);
		world.spawnEntity(drop);
		if (owner != null) {
			owner.sendMessage(Text.translatable(
				"message.nailoong.nai_dog.packed_dropped", dogName,
				(int) Math.floor(x), (int) Math.floor(y), (int) Math.floor(z),
				world.getRegistryKey().getValue().toString()
			).formatted(Formatting.YELLOW), false);
		}
	}

	/** Wakes a packed dog: full health, original owner/name/tier/27 slots. */
	@Nullable
	public static NaiDogEntity restoreFromDormantData(ServerWorld world, double x, double y, double z, NbtCompound data) {
		NaiDogEntity dog = ModEntities.NAI_DOG.create(world);
		if (dog == null) {
			return null;
		}
		dog.refreshPositionAndAngles(x, y, z, world.random.nextFloat() * 360.0f, 0.0f);
		UUID owner = data.containsUuid("Owner") ? data.getUuid("Owner") : null;
		dog.setTamed(true, true);
		dog.setOwnerUuid(owner);
		dog.ownerName = data.getString("OwnerName");
		if (data.contains("DogName", NbtElement.STRING_TYPE)) {
			Text name = Text.Serialization.fromJson(data.getString("DogName"), world.getRegistryManager());
			if (name != null) {
				dog.setCustomName(name);
			}
		}
		dog.setAwakeningTier(data.getInt("Tier"));
		DefaultedList<ItemStack> items = DefaultedList.ofSize(INVENTORY_SIZE, ItemStack.EMPTY);
		Inventories.readNbt(data, items, world.getRegistryManager());
		for (int i = 0; i < INVENTORY_SIZE; i++) {
			dog.inventory.setStack(i, items.get(i));
		}
		dog.setHealth(dog.getMaxHealth());
		dog.setMode(Mode.FOLLOW);
		world.spawnEntity(dog);
		dog.playSound(ModSounds.NAI_DOG_TAME, 1.0f, 1.0f);
		return dog;
	}

	// ---------------------------------------------------------------- persistence

	@Override
	public void writeCustomDataToNbt(NbtCompound nbt) {
		super.writeCustomDataToNbt(nbt);
		nbt.putByte("NaiDogMode", (byte) this.getMode().ordinal());
		nbt.putInt("AwakeningTier", this.getAwakeningTier());
		nbt.putString("OwnerName", this.ownerName);
		if (this.guardPos != null) {
			nbt.putInt("GuardX", this.guardPos.getX());
			nbt.putInt("GuardY", this.guardPos.getY());
			nbt.putInt("GuardZ", this.guardPos.getZ());
		}
		DefaultedList<ItemStack> items = DefaultedList.ofSize(INVENTORY_SIZE, ItemStack.EMPTY);
		for (int i = 0; i < INVENTORY_SIZE; i++) {
			items.set(i, this.inventory.getStack(i));
		}
		NbtCompound invTag = new NbtCompound();
		Inventories.writeNbt(invTag, items, this.getRegistryManager());
		nbt.put("NaiDogInventory", invTag);
	}

	@Override
	public void readCustomDataFromNbt(NbtCompound nbt) {
		float savedHealth = nbt.contains("Health", NbtElement.NUMBER_TYPE) ? nbt.getFloat("Health") : -1.0f;
		super.readCustomDataFromNbt(nbt);
		double oldMaxHealth = this.getMaxHealth();
		this.setAwakeningTier(nbt.getInt("AwakeningTier"));
		double newMaxHealth = this.getMaxHealth();
		if (savedHealth > 0.0f) {
			if (newMaxHealth > oldMaxHealth + 0.5 && savedHealth >= oldMaxHealth - 0.5) {
				this.setHealth((float) newMaxHealth);
			} else {
				this.setHealth(Math.min(savedHealth, (float) newMaxHealth));
			}
		}
		this.ownerName = nbt.getString("OwnerName");
		if (nbt.contains("GuardX")) {
			this.guardPos = new BlockPos(nbt.getInt("GuardX"), nbt.getInt("GuardY"), nbt.getInt("GuardZ"));
		}
		if (nbt.contains("NaiDogMode")) {
			int ordinal = Math.max(0, Math.min(Mode.values().length - 1, nbt.getByte("NaiDogMode")));
			this.dataTracker.set(MODE, (byte) ordinal);
		}
		if (nbt.contains("NaiDogInventory", NbtElement.COMPOUND_TYPE)) {
			DefaultedList<ItemStack> items = DefaultedList.ofSize(INVENTORY_SIZE, ItemStack.EMPTY);
			Inventories.readNbt(nbt.getCompound("NaiDogInventory"), items, this.getRegistryManager());
			for (int i = 0; i < INVENTORY_SIZE; i++) {
				this.inventory.setStack(i, items.get(i));
			}
		}
	}

	// ---------------------------------------------------------------- misc

	@Override
	public boolean isBreedingItem(ItemStack stack) {
		return false;
	}

	@Nullable
	@Override
	public PassiveEntity createChild(ServerWorld world, PassiveEntity entity) {
		return null;
	}

	@Override
	public boolean canBeLeashed() {
		return false;
	}

	@Override
	public boolean canImmediatelyDespawn(double distanceSquared) {
		return false;
	}

	@Override
	public float getSoundPitch() {
		return 1.15f + this.random.nextFloat() * 0.15f;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return this.isTamed() ? SoundEvents.ENTITY_WOLF_AMBIENT : null;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.ENTITY_WOLF_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_WOLF_DEATH;
	}

	@Override
	protected void playStepSound(BlockPos pos, net.minecraft.block.BlockState state) {
		this.playSound(SoundEvents.ENTITY_WOLF_STEP, 0.15f, this.getSoundPitch());
	}

	// ---------------------------------------------------------------- goals

	private final class StayWhileSittingGoal extends Goal {
		StayWhileSittingGoal() {
			this.setControls(java.util.EnumSet.of(Control.MOVE, Control.JUMP));
		}

		@Override
		public boolean canStart() {
			return NaiDogEntity.this.isInSittingPose() || NaiDogEntity.this.isCutsceneLocked();
		}

		@Override
		public void start() {
			NaiDogEntity.this.getNavigation().stop();
		}
	}

	private final class FollowModeGoal extends Goal {
		private LivingEntity owner;
		private int recalc;

		FollowModeGoal() {
			this.setControls(java.util.EnumSet.of(Control.MOVE, Control.LOOK));
		}

		@Override
		public boolean canStart() {
			NaiDogEntity dog = NaiDogEntity.this;
			if (!dog.isTamed() || dog.getMode() != Mode.FOLLOW || dog.isInSittingPose()) {
				return false;
			}
			LivingEntity o = dog.getOwner();
			if (o == null || o.isSpectator() || dog.squaredDistanceTo(o) < 36.0) {
				return false;
			}
			this.owner = o;
			return true;
		}

		@Override
		public boolean shouldContinue() {
			NaiDogEntity dog = NaiDogEntity.this;
			return this.owner != null && this.owner.isAlive() && dog.getMode() == Mode.FOLLOW && !dog.isInSittingPose()
				&& dog.squaredDistanceTo(this.owner) > 6.25;
		}

		@Override
		public void start() {
			this.recalc = 0;
		}

		@Override
		public void tick() {
			NaiDogEntity dog = NaiDogEntity.this;
			dog.getLookControl().lookAt(this.owner, 10.0f, dog.getMaxLookPitchChange());
			if (--this.recalc <= 0) {
				this.recalc = 10;
				if (dog.squaredDistanceTo(this.owner) >= 400.0) {
					this.tryTeleport();
				} else {
					dog.getNavigation().startMovingTo(this.owner, 1.25);
				}
			}
		}

		private void tryTeleport() {
			NaiDogEntity dog = NaiDogEntity.this;
			BlockPos base = this.owner.getBlockPos();
			for (int i = 0; i < 10; i++) {
				int dx = dog.random.nextInt(7) - 3;
				int dz = dog.random.nextInt(7) - 3;
				if (Math.abs(dx) < 2 && Math.abs(dz) < 2) {
					continue;
				}
				BlockPos p = base.add(dx, 0, dz);
				if (dog.getWorld().getBlockState(p.down()).isSolidBlock(dog.getWorld(), p.down())
					&& dog.getWorld().isSpaceEmpty(dog, dog.getBoundingBox().offset(p.getX() + 0.5 - dog.getX(), p.getY() - dog.getY(), p.getZ() + 0.5 - dog.getZ()))) {
					dog.refreshPositionAndAngles(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, dog.getYaw(), dog.getPitch());
					dog.getNavigation().stop();
					return;
				}
			}
		}

		@Override
		public void stop() {
			this.owner = null;
			NaiDogEntity.this.getNavigation().stop();
		}
	}

	private final class GuardReturnGoal extends Goal {
		GuardReturnGoal() {
			this.setControls(java.util.EnumSet.of(Control.MOVE));
		}

		@Override
		public boolean canStart() {
			NaiDogEntity dog = NaiDogEntity.this;
			return dog.isTamed() && dog.getMode() == Mode.GUARD && !dog.isInSittingPose() && dog.getTarget() == null
				&& dog.guardPos != null && dog.squaredDistanceTo(Vec3d.ofCenter(dog.guardPos)) > 9.0;
		}

		@Override
		public boolean shouldContinue() {
			NaiDogEntity dog = NaiDogEntity.this;
			return dog.getMode() == Mode.GUARD && dog.getTarget() == null && dog.guardPos != null
				&& !dog.getNavigation().isIdle() && dog.squaredDistanceTo(Vec3d.ofCenter(dog.guardPos)) > 2.25;
		}

		@Override
		public void start() {
			BlockPos g = NaiDogEntity.this.guardPos;
			NaiDogEntity.this.getNavigation().startMovingTo(g.getX() + 0.5, g.getY(), g.getZ() + 0.5, 1.2);
		}

		@Override
		public void stop() {
			NaiDogEntity.this.getNavigation().stop();
		}
	}
}
