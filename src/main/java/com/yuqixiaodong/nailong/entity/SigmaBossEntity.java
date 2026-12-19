package com.yuqixiaodong.nailong.entity;

import com.yuqixiaodong.nailong.assimilation.NailoongAssimilationManager;
import com.yuqixiaodong.nailong.attachment.BossProgressData;
import com.yuqixiaodong.nailong.attachment.ModAttachments;
import com.yuqixiaodong.nailong.boss.NailoongTierBoss;
import com.yuqixiaodong.nailong.boss.SigmaStunHelper;
import com.yuqixiaodong.nailong.effect.ModStatusEffects;
import com.yuqixiaodong.nailong.item.ModItems;
import com.yuqixiaodong.nailong.item.SportDogProteinPowderItem;
import com.yuqixiaodong.nailong.network.SigmaNetworking;
import com.yuqixiaodong.nailong.sound.ModSounds;
import com.yuqixiaodong.nailong.util.ModTags;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * 猛奶-Sigma（520 HP · 双形态 · 阶位 1 小 Boss）：
 * 包含完整 13 招互斥技能机、定向破障、炎魔式裂地震波方块波浪、高风险近战抢断、
 * 穿墙声波保底、跨阶破宠、2x 自然同化流速场、BossBar 与 2D 流式 sigma_bgm.ogg 同步。
 */
@SuppressWarnings("UnstableApiUsage")
public class SigmaBossEntity extends HostileEntity implements NailoongTierBoss {
	// ==================== 客户端同步动作状态常量 ====================
	public static final byte ACTION_IDLE = 0;
	public static final byte ACTION_MELEE_HOOK_L = 1;
	public static final byte ACTION_MELEE_HOOK_R = 2;
	public static final byte ACTION_MELEE_UPPERCUT = 3;
	public static final byte ACTION_BULL_CHARGE_WINDUP = 4;
	public static final byte ACTION_BULL_CHARGE_DASH = 5;
	public static final byte ACTION_SLAM_WINDUP = 6;
	public static final byte ACTION_SLAM_IMPACT = 7;
	public static final byte ACTION_FLEX_POSE = 8;
	public static final byte ACTION_PHASE_TRANSITION = 9;
	public static final byte ACTION_HEAL_CHARGE = 10;
	public static final byte ACTION_OVERLOAD_CHARGE = 11;
	public static final byte ACTION_CRYSTAL_SPIKES = 12;
	public static final byte ACTION_SONIC_ROAR = 13;
	public static final byte ACTION_STAGGER = 14;
	public static final byte ACTION_OPENING_SLAM = 15;
	public static final byte ACTION_CUTSCENE_INTRO = 16;

	// ==================== 数值常量 ====================
	public static final float MAX_HP = 520.0f;
	public static final float PHASE_TWO_HP_THRESHOLD = 260.0f;
	public static final float FLEX_75_THRESHOLD = 390.0f;

	private static final double PHASE_ONE_SPEED = 0.27;
	private static final double PHASE_TWO_SPEED = 0.33;
	private static final double BGM_RANGE = 44.0;
	private static final double DOUBLE_RATE_RANGE = 32.0;
	// 普攻距离与朝向精修：生存玩家极限中心距约 3.70 格（3.0 手长 + Boss 半宽 0.7），Boss 仅略长 0.25 格
	private static final double MELEE_REACH_HORIZONTAL = 3.95;
	private static final double MELEE_MAX_VERTICAL_DIFF = 2.6;
	private static final double MELEE_FRONT_DOT_THRESHOLD = 0.25;
	private static final double MELEE_CHASE_STOP_DISTANCE = 2.7;

	private static final int CHARGE_CD_P1 = 280;
	private static final int CHARGE_CD_P2 = 180;
	private static final int SLAM_CD_P1 = 260;
	private static final int SLAM_CD_P2 = 170;
	private static final int FLEX_CD = 600;
	private static final int HEAL_CD = 440;
	private static final int OVERLOAD_CD = 320;
	private static final int SPIKES_CD = 200;

	private static final int HEAL_INTERRUPT_THRESHOLD = 26;
	private static final int OVERLOAD_INTERRUPT_THRESHOLD = 28;

	private static final DustParticleEffect AMBER_PARTICLE = new DustParticleEffect(new Vector3f(1.0f, 0.78f, 0.16f), 1.45f);
	private static final DustParticleEffect BRIGHT_GOLD_PARTICLE = new DustParticleEffect(new Vector3f(1.0f, 0.94f, 0.56f), 1.75f);

	// ==================== TrackedData ====================
	private static final TrackedData<Boolean> SECOND_PHASE = DataTracker.registerData(
		SigmaBossEntity.class, TrackedDataHandlerRegistry.BOOLEAN
	);
	private static final TrackedData<Byte> ACTION_STATE = DataTracker.registerData(
		SigmaBossEntity.class, TrackedDataHandlerRegistry.BYTE
	);
	private static final TrackedData<Integer> ACTION_TICKS = DataTracker.registerData(
		SigmaBossEntity.class, TrackedDataHandlerRegistry.INTEGER
	);
	private static final TrackedData<Boolean> CUTSCENE_FROZEN = DataTracker.registerData(
		SigmaBossEntity.class, TrackedDataHandlerRegistry.BOOLEAN
	);

	// ==================== 服务端状态 ====================
	private final ServerBossBar bossBar = new ServerBossBar(
		Text.translatable("entity.nailoong.sigma_boss"),
		BossBar.Color.YELLOW,
		BossBar.Style.NOTCHED_10
	);
	private final Set<UUID> bgmListeners = new HashSet<>();
	private final Set<UUID> participantUuids = new HashSet<>();
	private final Deque<ShockwaveRing> shockwaveQueue = new ArrayDeque<>();
	private final Deque<SpikeBurst> spikeQueue = new ArrayDeque<>();

	private boolean didFlex75 = false;
	private int actionDuration = 0;
	private int meleeCooldown = 0;
	private int meleeComboIndex = 0;
	@Nullable
	private UUID meleePendingTargetUuid = null;
	private boolean meleeHitResolved = false;
	private int meleeImpactTick = 5;
	private int skillGcdTicks = 50;
	private int chargeCooldown = 80;
	private int slamCooldown = 110;
	private int flexCooldown = 260;
	private int healCooldown = 220;
	private int overloadCooldown = 160;
	private int spikesCooldown = 90;
	private int blockedTicks = 0;
	private int bgmCheckCounter = 0;
	private float interruptDamageAccum = 0.0f;
	private boolean pendingOpeningImpact = false;
	private int openingWindupOverride = 60;

	private Vec3d chargeDirection = Vec3d.ZERO;
	private final Set<UUID> chargeHitIds = new HashSet<>();
	private Vec3d spikeOrigin = Vec3d.ZERO;
	private Vec3d spikeDir = new Vec3d(0.0, 0.0, 1.0);
	private final Set<UUID> spikeHitIds = new HashSet<>();

	@Nullable
	private BlockPos arenaAltarPos;
	@Nullable
	private Box arenaBounds;
	// 原生遗迹休眠态：未开战前不索敌、不亮 BossBar、不抢先播放 BGM（刷怪蛋/指令召唤默认 true）
	private boolean arenaFightEngaged = true;

	public SigmaBossEntity(EntityType<? extends HostileEntity> entityType, World world) {
		super(entityType, world);
		this.experiencePoints = 120;
		this.bossBar.setVisible(true);
		this.setPersistent();
	}

	public static DefaultAttributeContainer.Builder createSigmaBossAttributes() {
		return HostileEntity.createHostileAttributes()
			.add(EntityAttributes.GENERIC_MAX_HEALTH, MAX_HP)
			.add(EntityAttributes.GENERIC_ARMOR, 12.0)
			.add(EntityAttributes.GENERIC_ARMOR_TOUGHNESS, 6.0)
			.add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.90)
			.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, PHASE_ONE_SPEED)
			.add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 16.0)
			.add(EntityAttributes.GENERIC_FOLLOW_RANGE, 40.0)
			.add(EntityAttributes.GENERIC_STEP_HEIGHT, 1.1);
	}

	@Override
	protected void initDataTracker(DataTracker.Builder builder) {
		super.initDataTracker(builder);
		builder.add(SECOND_PHASE, false);
		builder.add(ACTION_STATE, ACTION_IDLE);
		builder.add(ACTION_TICKS, 0);
		builder.add(CUTSCENE_FROZEN, false);
	}

	@Override
	protected void initGoals() {
		this.goalSelector.add(0, new SwimGoal(this));
		this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 18.0f));
		this.goalSelector.add(7, new LookAroundGoal(this));
		this.targetSelector.add(1, new RevengeGoal(this));
		this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
		this.targetSelector.add(3, new ActiveTargetGoal<>(this, NaiDogEntity.class, true));
	}

	// ==================== NailoongTierBoss 接口 ====================
	@Override
	public int getBossTier() {
		return 1;
	}

	@Override
	public boolean isSecondPhase() {
		return this.dataTracker.get(SECOND_PHASE);
	}

	@Override
	public boolean isBossFightActive() {
		return this.isAlive() && this.arenaFightEngaged && (this.getTarget() != null || !this.bossBar.getPlayers().isEmpty() || this.isCutsceneFrozen());
	}

	public boolean isArenaFightEngaged() {
		return this.arenaFightEngaged;
	}

	public void setArenaFightEngaged(boolean engaged) {
		this.arenaFightEngaged = engaged;
		if (!engaged) {
			this.setTarget(null);
			this.bossBar.clearPlayers();
			if (!this.getWorld().isClient && this.getWorld() instanceof ServerWorld sw) {
				this.stopBgmForAll(sw);
			}
		}
	}

	/**
	 * 团灭/脱战复位回满血一阶段待机态（不破坏或重刷祭坛已存在的 Boss）。
	 */
	public void resetForArenaWipe(Vec3d duelPos, float duelYaw) {
		this.setCutsceneFrozen(false);
		this.setArenaFightEngaged(false);
		this.setSecondPhase(false);
		this.setHealth(this.getMaxHealth());
		this.didFlex75 = false;
		this.shockwaveQueue.clear();
		this.spikeQueue.clear();
		this.chargeHitIds.clear();
		this.spikeHitIds.clear();
		this.participantUuids.clear();
		this.meleePendingTargetUuid = null;
		this.meleeHitResolved = false;
		this.pendingOpeningImpact = false;
		this.interruptDamageAccum = 0.0f;
		this.blockedTicks = 0;
		this.meleeCooldown = 0;
		this.skillGcdTicks = 50;
		this.enterAction(ACTION_IDLE, 0);
		this.getNavigation().stop();
		this.setVelocity(Vec3d.ZERO);
		this.refreshPositionAndAngles(duelPos.x, duelPos.y, duelPos.z, duelYaw, 0.0f);
		this.setHeadYaw(duelYaw);
		this.setBodyYaw(duelYaw);
		this.bossBar.setPercent(1.0f);
	}

	// ==================== 状态 Getter / 批次 4 预留接口 ====================
	public byte getActionState() {
		return this.dataTracker.get(ACTION_STATE);
	}

	public int getActionTicks() {
		return this.dataTracker.get(ACTION_TICKS);
	}

	public boolean isCutsceneFrozen() {
		return this.dataTracker.get(CUTSCENE_FROZEN);
	}

	public void setCutsceneFrozen(boolean frozen) {
		this.dataTracker.set(CUTSCENE_FROZEN, frozen);
		if (frozen) {
			this.getNavigation().stop();
			this.setVelocity(0.0, this.getVelocity().y, 0.0);
			this.enterAction(ACTION_IDLE, 0);
		}
	}

	public void setCutscenePose(byte actionState) {
		this.enterAction(actionState, 9999);
	}

	/**
	 * 启动运镜期间活体演出动作（不冻结动作计时器与呼吸）。
	 */
	public void startCutsceneIntro(boolean fullIntro) {
		this.setCutsceneFrozen(true);
		if (fullIntro) {
			this.enterAction(ACTION_CUTSCENE_INTRO, 175);
		} else {
			this.enterAction(ACTION_FLEX_POSE, 35);
		}
	}

	/**
	 * 供批次 4 运镜结束瞬间调用：触发强制不可打断的开场高潮版「炎魔式·裂地重锤」。
	 */
	public void triggerOpeningSlam(int windupTicks) {
		this.setCutsceneFrozen(false);
		this.openingWindupOverride = Math.max(20, windupTicks);
		this.pendingOpeningImpact = true;
		this.getNavigation().stop();
		this.enterAction(ACTION_OPENING_SLAM, this.openingWindupOverride);
		this.playSound(SoundEvents.ENTITY_WARDEN_ROAR, 1.4f, 0.72f);
	}

	public void setArenaHome(@Nullable BlockPos altarPos, @Nullable Box arenaBounds) {
		this.arenaAltarPos = altarPos == null ? null : altarPos.toImmutable();
		this.arenaBounds = arenaBounds;
	}

	@Nullable
	public BlockPos getArenaAltarPos() {
		return this.arenaAltarPos;
	}

	@Nullable
	public Box getArenaBounds() {
		return this.arenaBounds;
	}

	public void setSecondPhase(boolean phase2) {
		this.dataTracker.set(SECOND_PHASE, phase2);
		EntityAttributeInstance speed = this.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
		if (speed != null) {
			speed.setBaseValue(phase2 ? PHASE_TWO_SPEED : PHASE_ONE_SPEED);
		}
		if (phase2) {
			this.bossBar.setColor(BossBar.Color.RED);
			this.bossBar.setName(Text.translatable("bossbar.nailoong.sigma_boss.phase_2").formatted(Formatting.GOLD, Formatting.BOLD));
		} else {
			this.bossBar.setColor(BossBar.Color.YELLOW);
			this.bossBar.setName(Text.translatable("entity.nailoong.sigma_boss"));
		}
	}

	// ==================== NBT 与防消失保护 ====================
	@Override
	public void writeCustomDataToNbt(NbtCompound nbt) {
		super.writeCustomDataToNbt(nbt);
		nbt.putBoolean("SecondPhase", this.isSecondPhase());
		nbt.putBoolean("DidFlex75", this.didFlex75);
		nbt.putBoolean("CutsceneFrozen", this.isCutsceneFrozen());
		nbt.putBoolean("ArenaFightEngaged", this.arenaFightEngaged);
		if (this.arenaAltarPos != null) {
			nbt.putInt("AltarX", this.arenaAltarPos.getX());
			nbt.putInt("AltarY", this.arenaAltarPos.getY());
			nbt.putInt("AltarZ", this.arenaAltarPos.getZ());
		}
		if (this.arenaBounds != null) {
			nbt.putDouble("ArenaMinX", this.arenaBounds.minX);
			nbt.putDouble("ArenaMinY", this.arenaBounds.minY);
			nbt.putDouble("ArenaMinZ", this.arenaBounds.minZ);
			nbt.putDouble("ArenaMaxX", this.arenaBounds.maxX);
			nbt.putDouble("ArenaMaxY", this.arenaBounds.maxY);
			nbt.putDouble("ArenaMaxZ", this.arenaBounds.maxZ);
		}
	}

	@Override
	public void readCustomDataFromNbt(NbtCompound nbt) {
		float savedHealth = nbt.contains("Health", NbtElement.NUMBER_TYPE) ? nbt.getFloat("Health") : this.getMaxHealth();
		super.readCustomDataFromNbt(nbt);
		this.setSecondPhase(nbt.getBoolean("SecondPhase"));
		this.didFlex75 = nbt.getBoolean("DidFlex75");
		this.dataTracker.set(CUTSCENE_FROZEN, nbt.getBoolean("CutsceneFrozen"));
		this.arenaFightEngaged = !nbt.contains("ArenaFightEngaged") || nbt.getBoolean("ArenaFightEngaged");
		if (nbt.contains("AltarX") && nbt.contains("AltarY") && nbt.contains("AltarZ")) {
			this.arenaAltarPos = new BlockPos(nbt.getInt("AltarX"), nbt.getInt("AltarY"), nbt.getInt("AltarZ"));
		} else {
			this.arenaAltarPos = null;
		}
		if (nbt.contains("ArenaMinX")) {
			this.arenaBounds = new Box(
				nbt.getDouble("ArenaMinX"), nbt.getDouble("ArenaMinY"), nbt.getDouble("ArenaMinZ"),
				nbt.getDouble("ArenaMaxX"), nbt.getDouble("ArenaMaxY"), nbt.getDouble("ArenaMaxZ")
			);
		} else {
			this.arenaBounds = null;
		}
		this.setHealth(Math.min(Math.max(1.0f, savedHealth), this.getMaxHealth()));
		this.bossBar.setPercent(MathHelper.clamp(this.getHealth() / this.getMaxHealth(), 0.0f, 1.0f));
	}

	@Override
	public boolean canImmediatelyDespawn(double distanceSquared) {
		return false;
	}

	@Override
	public boolean cannotDespawn() {
		return true;
	}

	@Override
	public boolean handleFallDamage(float fallDistance, float damageMultiplier, DamageSource damageSource) {
		return false;
	}

	@Override
	public boolean canHaveStatusEffect(StatusEffectInstance effect) {
		if (effect.getEffectType().equals(ModStatusEffects.SIGMA_STUN)) {
			return false;
		}
		return super.canHaveStatusEffect(effect);
	}

	// ==================== BossBar & BGM 同步 ====================
	@Override
	public void onStoppedTrackingBy(ServerPlayerEntity player) {
		super.onStoppedTrackingBy(player);
		this.bossBar.removePlayer(player);
		if (this.bgmListeners.remove(player.getUuid())) {
			SigmaNetworking.sendSigmaBgm(player, false, true);
		}
	}

	@Override
	public void onRemoved() {
		if (!this.getWorld().isClient && this.getWorld() instanceof ServerWorld serverWorld) {
			stopBgmForAll(serverWorld);
			this.bossBar.clearPlayers();
		}
		super.onRemoved();
	}

	private void stopBgmForAll(ServerWorld serverWorld) {
		if (this.bgmListeners.isEmpty()) {
			return;
		}
		for (UUID uuid : this.bgmListeners) {
			ServerPlayerEntity p = serverWorld.getServer().getPlayerManager().getPlayer(uuid);
			if (p != null) {
				SigmaNetworking.sendSigmaBgm(p, false, true);
			}
		}
		this.bgmListeners.clear();
	}

	private void syncBossBarAndBgm(ServerWorld serverWorld) {
		if (!this.arenaFightEngaged) {
			this.bossBar.clearPlayers();
			this.stopBgmForAll(serverWorld);
			return;
		}
		this.bossBar.setPercent(MathHelper.clamp(this.getHealth() / this.getMaxHealth(), 0.0f, 1.0f));

		Set<UUID> inRangeNow = new HashSet<>();
		double rangeSq = BGM_RANGE * BGM_RANGE;
		for (ServerPlayerEntity player : serverWorld.getPlayers()) {
			boolean inRange = player.isAlive()
				&& !player.isSpectator()
				&& (this.squaredDistanceTo(player) <= rangeSq
					|| (this.arenaBounds != null && this.arenaBounds.expand(6.0).contains(player.getPos())));
			if (inRange) {
				inRangeNow.add(player.getUuid());
				this.bossBar.addPlayer(player);
				if (this.bgmListeners.add(player.getUuid())) {
					SigmaNetworking.sendSigmaBgm(player, true, false);
				}
			} else {
				this.bossBar.removePlayer(player);
			}
		}

		// 平滑淡出离开范围或已死亡的玩家 BGM
		this.bgmListeners.removeIf(uuid -> {
			if (!inRangeNow.contains(uuid)) {
				ServerPlayerEntity p = serverWorld.getServer().getPlayerManager().getPlayer(uuid);
				if (p != null) {
					SigmaNetworking.sendSigmaBgm(p, false, true);
				}
				return true;
			}
			return false;
		});
	}

	// ==================== 主 Tick 与客户端粒子 ====================
	@Override
	public void tick() {
		super.tick();
		if (this.getWorld().isClient) {
			if (this.isSecondPhase() && this.age % 3 == 0) {
				double ox = (this.random.nextDouble() - 0.5) * 1.5;
				double oy = 0.6 + this.random.nextDouble() * 2.4;
				double oz = (this.random.nextDouble() - 0.5) * 1.5;
				this.getWorld().addParticle(AMBER_PARTICLE, this.getX() + ox, this.getY() + oy, this.getZ() + oz, 0.0, 0.05, 0.0);
			}
			return;
		}
		if (this.getWorld() instanceof ServerWorld serverWorld) {
			this.tickShockwaves(serverWorld);
			this.tickSpikes(serverWorld);
		}
	}

	@Override
	protected void mobTick() {
		super.mobTick();
		if (!(this.getWorld() instanceof ServerWorld serverWorld)) {
			return;
		}

		if (++this.bgmCheckCounter >= 10) {
			this.bgmCheckCounter = 0;
			this.syncBossBarAndBgm(serverWorld);
			// 二阶段全场 2x 自然同化流速持续续期
			if (this.isSecondPhase() && !this.isCutsceneFrozen() && this.isAlive()) {
				double drSq = DOUBLE_RATE_RANGE * DOUBLE_RATE_RANGE;
				for (ServerPlayerEntity player : serverWorld.getPlayers()) {
					if (player.isAlive() && !player.isCreative() && !player.isSpectator()
						&& this.squaredDistanceTo(player) <= drSq) {
						NailoongAssimilationManager.applyDoubleAssimilationRate(player, 40);
					}
				}
			}
		}

		// 运镜冻结期或遗迹未激活休眠期禁止任何 AI
		if (this.isCutsceneFrozen() || !this.arenaFightEngaged) {
			this.setTarget(null);
			this.getNavigation().stop();
			this.setVelocity(0.0, this.getVelocity().y, 0.0);
			if (this.isCutsceneFrozen()) {
				byte cutsceneAction = this.getActionState();
				if (cutsceneAction == ACTION_CUTSCENE_INTRO || cutsceneAction == ACTION_FLEX_POSE) {
					int elapsed = this.getActionTicks() + 1;
					this.dataTracker.set(ACTION_TICKS, elapsed);
					// 初见 t = 3.60s (72t) 双拳重击对撞瞬间爆发金尘光环
					if (cutsceneAction == ACTION_CUTSCENE_INTRO && elapsed == 72) {
						Vec3d forward = Vec3d.fromPolar(0.0f, this.getYaw()).normalize();
						Vec3d clashPos = this.getPos().add(forward.multiply(0.95)).add(0.0, 2.05, 0.0);
						serverWorld.spawnParticles(AMBER_PARTICLE, clashPos.x, clashPos.y, clashPos.z, 26, 0.45, 0.35, 0.45, 0.08);
						serverWorld.spawnParticles(BRIGHT_GOLD_PARTICLE, clashPos.x, clashPos.y, clashPos.z, 18, 0.35, 0.25, 0.35, 0.12);
						serverWorld.spawnParticles(ParticleTypes.END_ROD, clashPos.x, clashPos.y, clashPos.z, 14, 0.30, 0.25, 0.30, 0.18);
					}
				}
			}
			return;
		}

		if (this.meleeCooldown > 0) this.meleeCooldown--;
		if (this.skillGcdTicks > 0) this.skillGcdTicks--;
		if (this.chargeCooldown > 0) this.chargeCooldown--;
		if (this.slamCooldown > 0) this.slamCooldown--;
		if (this.flexCooldown > 0) this.flexCooldown--;
		if (this.healCooldown > 0) this.healCooldown--;
		if (this.overloadCooldown > 0) this.overloadCooldown--;
		if (this.spikesCooldown > 0) this.spikesCooldown--;

		byte state = this.getActionState();
		if (state != ACTION_IDLE) {
			int elapsed = this.getActionTicks() + 1;
			this.dataTracker.set(ACTION_TICKS, elapsed);
			this.tickActiveAction(serverWorld, state, elapsed);
			return;
		}

		LivingEntity target = this.getTarget();
		if (target == null || !target.isAlive()) {
			this.blockedTicks = 0;
			return;
		}

		if (target instanceof ServerPlayerEntity player && !player.isCreative() && !player.isSpectator()) {
			this.participantUuids.add(player.getUuid());
		}

		this.getLookControl().lookAt(target, 35.0f, 35.0f);
		double dist = this.distanceTo(target);
		boolean canReach = this.isWithinMeleeHitZone(target, false);

		// 追击主动靠拢
		if (dist > MELEE_CHASE_STOP_DISTANCE) {
			this.getNavigation().startMovingTo(target, 1.0);
		} else {
			this.getNavigation().stop();
		}

		// 保底：连续受阻检测（玩家黑曜石封门、挖坑或 mobGriefing=false）
		boolean stuck = (dist > 4.5 && (!this.canSee(target) || this.getNavigation().isIdle() || this.horizontalCollision))
			|| (Math.abs(target.getY() - this.getY()) >= 3.0 && dist > 3.5);
		if (stuck) {
			this.blockedTicks++;
		} else {
			this.blockedTicks = Math.max(0, this.blockedTicks - 2);
		}

		int stuckThreshold = this.isSecondPhase() ? 50 : 70;
		if (this.blockedTicks >= stuckThreshold) {
			this.blockedTicks = 0;
			this.enterAction(ACTION_SONIC_ROAR, 16);
			this.getNavigation().stop();
			this.playSound(SoundEvents.ENTITY_WARDEN_SONIC_CHARGE, 1.35f, 0.78f);
			return;
		}

		// 75% HP 必放一次一阶段健美秀肌肉
		if (!this.isSecondPhase() && !this.didFlex75 && this.getHealth() <= FLEX_75_THRESHOLD) {
			this.didFlex75 = true;
			this.flexCooldown = FLEX_CD;
			this.skillGcdTicks = 90;
			this.enterAction(ACTION_FLEX_POSE, 36);
			this.getNavigation().stop();
			this.playSound(ModSounds.WOW, 1.25f, 0.78f);
			return;
		}

		// 互斥技能选择（GCD 就绪）
		if (this.skillGcdTicks <= 0) {
			if (this.tryChooseSkill(target, dist)) {
				return;
			}
		}

		// 近战普攻（重拳 / 晶拳三连轰）
		if (canReach && this.meleeCooldown <= 0) {
			this.startMeleeAttack(serverWorld, target);
		}
	}

	private boolean tryChooseSkill(LivingEntity target, double dist) {
		if (!this.isSecondPhase()) {
			if (this.chargeCooldown <= 0 && dist >= 5.5 && dist <= 18.0) {
				this.beginCharge(target, false);
				return true;
			}
			if (this.slamCooldown <= 0 && dist <= 8.5) {
				this.slamCooldown = SLAM_CD_P1;
				this.skillGcdTicks = this.nextGcd();
				this.enterAction(ACTION_SLAM_WINDUP, 22);
				this.getNavigation().stop();
				this.playSound(SoundEvents.ENTITY_IRON_GOLEM_REPAIR, 1.2f, 0.6f);
				return true;
			}
			if (this.flexCooldown <= 0 && this.random.nextFloat() < 0.25f) {
				this.flexCooldown = FLEX_CD;
				this.skillGcdTicks = this.nextGcd();
				this.enterAction(ACTION_FLEX_POSE, 36);
				this.getNavigation().stop();
				this.playSound(ModSounds.WOW, 1.2f, 0.78f);
				return true;
			}
			return false;
		}

		// 二阶段技能池（更狂暴、节奏更快）
		if (this.overloadCooldown <= 0 && dist <= 16.0) {
			this.overloadCooldown = OVERLOAD_CD;
			this.skillGcdTicks = this.nextGcd();
			this.interruptDamageAccum = 0.0f;
			this.doSmallKnockbackPulse(3.5);
			this.enterAction(ACTION_OVERLOAD_CHARGE, 38);
			this.getNavigation().stop();
			this.playSound(SoundEvents.BLOCK_BEACON_POWER_SELECT, 1.4f, 0.6f);
			return true;
		}
		if (this.healCooldown <= 0 && this.getHealth() <= MAX_HP * 0.42f) {
			this.healCooldown = HEAL_CD;
			this.skillGcdTicks = this.nextGcd();
			this.interruptDamageAccum = 0.0f;
			this.doSmallKnockbackPulse(3.5);
			this.enterAction(ACTION_HEAL_CHARGE, 36);
			this.getNavigation().stop();
			this.playSound(SoundEvents.ENTITY_ELDER_GUARDIAN_CURSE, 1.1f, 0.85f);
			return true;
		}
		if (this.spikesCooldown <= 0 && dist >= 4.0 && dist <= 14.0) {
			this.spikesCooldown = SPIKES_CD;
			this.skillGcdTicks = this.nextGcd();
			this.spikeOrigin = this.getPos();
			Vec3d d = target.getPos().subtract(this.getPos());
			Vec3d flat = new Vec3d(d.x, 0.0, d.z);
			this.spikeDir = flat.lengthSquared() > 1e-4 ? flat.normalize() : Vec3d.fromPolar(0.0f, this.getYaw());
			this.spikeHitIds.clear();
			this.enterAction(ACTION_CRYSTAL_SPIKES, 18);
			this.getNavigation().stop();
			this.playSound(SoundEvents.BLOCK_AMETHYST_CLUSTER_BREAK, 1.3f, 0.68f);
			return true;
		}
		if (this.chargeCooldown <= 0 && dist >= 5.0 && dist <= 20.0) {
			this.beginCharge(target, true);
			return true;
		}
		if (this.slamCooldown <= 0 && dist <= 9.5) {
			this.slamCooldown = SLAM_CD_P2;
			this.skillGcdTicks = this.nextGcd();
			this.enterAction(ACTION_SLAM_WINDUP, 17);
			this.getNavigation().stop();
			this.playSound(SoundEvents.ENTITY_WARDEN_ATTACK_IMPACT, 1.1f, 0.72f);
			return true;
		}
		return false;
	}

	private void beginCharge(LivingEntity target, boolean phase2) {
		this.chargeCooldown = phase2 ? CHARGE_CD_P2 : CHARGE_CD_P1;
		this.skillGcdTicks = this.nextGcd();
		Vec3d d = target.getPos().subtract(this.getPos());
		Vec3d flat = new Vec3d(d.x, 0.0, d.z);
		this.chargeDirection = flat.lengthSquared() > 1e-4 ? flat.normalize() : Vec3d.fromPolar(0.0f, this.getYaw());
		this.setYaw((float) (MathHelper.atan2(-this.chargeDirection.x, this.chargeDirection.z) * 180.0 / Math.PI));
		this.chargeHitIds.clear();
		this.enterAction(ACTION_BULL_CHARGE_WINDUP, phase2 ? 17 : 20);
		this.getNavigation().stop();
		this.playSound(SoundEvents.ENTITY_RAVAGER_ROAR, 1.15f, phase2 ? 0.92f : 0.75f);
	}

	private boolean isWithinMeleeHitZone(@Nullable LivingEntity target, boolean requireFacing) {
		if (target == null || !target.isAlive() || !this.canSee(target)) {
			return false;
		}
		double dx = target.getX() - this.getX();
		double dz = target.getZ() - this.getZ();
		double horizDist = Math.hypot(dx, dz);
		if (horizDist > MELEE_REACH_HORIZONTAL) {
			return false;
		}
		if (Math.abs(target.getY() - this.getY()) > MELEE_MAX_VERTICAL_DIFF) {
			return false;
		}
		if (requireFacing && horizDist > 1.2) {
			Vec3d look = Vec3d.fromPolar(0.0f, this.getYaw());
			Vec3d dir = new Vec3d(dx / horizDist, 0.0, dz / horizDist);
			if (look.dotProduct(dir) < MELEE_FRONT_DOT_THRESHOLD) {
				return false;
			}
		}
		return true;
	}

	private void startMeleeAttack(ServerWorld serverWorld, LivingEntity target) {
		boolean phase2 = this.isSecondPhase();
		this.meleeCooldown = phase2 ? 14 : 22;
		this.meleeComboIndex = (this.meleeComboIndex + 1) % (phase2 ? 3 : 2);
		this.meleePendingTargetUuid = target.getUuid();
		this.meleeHitResolved = false;

		if (phase2 && this.meleeComboIndex == 2) {
			// 二阶段第 3 拳：先抬手前摇 5t，命中帧判定普攻并在落拳点/目标处引爆 3.5 格金色晶爆
			this.meleeImpactTick = 5;
			this.enterAction(ACTION_MELEE_UPPERCUT, 13);
			this.playSound(SoundEvents.ENTITY_IRON_GOLEM_REPAIR, 0.9f, 0.85f);
		} else {
			byte pose = (this.meleeComboIndex == 0) ? ACTION_MELEE_HOOK_L : ACTION_MELEE_HOOK_R;
			this.meleeImpactTick = phase2 ? 4 : 5;
			this.enterAction(pose, phase2 ? 10 : 12);
			this.playSound(SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, 0.85f, phase2 ? 0.78f : 0.65f);
		}
		Vec3d d = target.getPos().subtract(this.getPos());
		if (d.horizontalLengthSquared() > 1e-4) {
			this.setYaw((float) (MathHelper.atan2(-d.x, d.z) * 180.0 / Math.PI));
		}
		this.getNavigation().stop();
	}

	private void resolveMeleeImpact(ServerWorld serverWorld, byte state) {
		boolean phase2 = this.isSecondPhase();
		LivingEntity victim = null;
		if (this.meleePendingTargetUuid != null && serverWorld.getEntity(this.meleePendingTargetUuid) instanceof LivingEntity lv) {
			victim = lv;
		}
		if (victim == null || !victim.isAlive()) {
			victim = this.getTarget();
		}
		boolean hit = this.isWithinMeleeHitZone(victim, true);

		if (state == ACTION_MELEE_UPPERCUT) {
			Vec3d burstCenter;
			if (hit && victim != null) {
				this.dealBossDamage(victim, this.getDamageSources().mobAttack(this), 18.0f);
				this.applyAssimilation(victim, 1000, true);
				burstCenter = victim.getPos();
			} else {
				Vec3d forward = Vec3d.fromPolar(0.0f, this.getYaw());
				burstCenter = this.getPos().add(forward.multiply(2.0));
			}
			this.triggerCrystalComboBurst(serverWorld, burstCenter);
		} else if (hit && victim != null) {
			float dmg = phase2 ? 18.0f : 16.0f;
			int assim = phase2 ? 1000 : 700;
			this.dealBossDamage(victim, this.getDamageSources().mobAttack(this), dmg);
			Vec3d away = victim.getPos().subtract(this.getPos());
			Vec3d kb = away.horizontalLengthSquared() > 1e-4
				? new Vec3d(away.x, 0.0, away.z).normalize()
				: Vec3d.fromPolar(0.0f, this.getYaw());
			victim.addVelocity(kb.x * 0.72, 0.24, kb.z * 0.72);
			victim.velocityModified = true;
			this.applyAssimilation(victim, assim, true);
			this.playSound(SoundEvents.ENTITY_PLAYER_ATTACK_STRONG, 1.1f, phase2 ? 0.85f : 0.72f);
		}
	}

	private void triggerCrystalComboBurst(ServerWorld world, Vec3d center) {
		world.spawnParticles(BRIGHT_GOLD_PARTICLE, center.x, center.y + 1.0, center.z, 26, 1.4, 0.8, 1.4, 0.1);
		world.spawnParticles(ParticleTypes.EXPLOSION, center.x, center.y + 0.9, center.z, 2, 0.4, 0.4, 0.4, 0.0);
		world.playSound(null, center.x, center.y, center.z, SoundEvents.BLOCK_AMETHYST_CLUSTER_BREAK, SoundCategory.HOSTILE, 1.35f, 0.75f);
		Box box = new Box(center.x - 3.5, center.y - 2.0, center.z - 3.5, center.x + 3.5, center.y + 3.0, center.z + 3.5);
		for (LivingEntity hit : world.getEntitiesByClass(LivingEntity.class, box, e -> e != this && e.isAlive())) {
			if (hit.squaredDistanceTo(center) <= 3.5 * 3.5) {
				this.applyAssimilation(hit, 700, false); // skill 口径 +35s
				Vec3d push = hit.getPos().subtract(center).normalize();
				hit.addVelocity(push.x * 0.55, 0.28, push.z * 0.55);
				hit.velocityModified = true;
			}
		}
	}

	private void tickActiveAction(ServerWorld world, byte state, int elapsed) {
		LivingEntity target = this.getTarget();
		switch (state) {
			case ACTION_MELEE_HOOK_L, ACTION_MELEE_HOOK_R, ACTION_MELEE_UPPERCUT -> {
				this.getNavigation().stop();
				// 前摇前半段温和转向目标，保留玩家侧闪绕背空间
				if (elapsed < this.meleeImpactTick - 1 && target != null && target.isAlive()) {
					this.getLookControl().lookAt(target, 28.0f, 28.0f);
				}
				if (!this.meleeHitResolved && elapsed >= this.meleeImpactTick) {
					this.meleeHitResolved = true;
					this.resolveMeleeImpact(world, state);
				}
				if (elapsed >= this.actionDuration) {
					this.meleePendingTargetUuid = null;
					this.enterAction(ACTION_IDLE, 0);
				}
			}
			case ACTION_BULL_CHARGE_WINDUP -> {
				this.getNavigation().stop();
				if (target != null && elapsed < this.actionDuration - 5) {
					Vec3d d = target.getPos().subtract(this.getPos());
					Vec3d flat = new Vec3d(d.x, 0.0, d.z);
					if (flat.lengthSquared() > 1e-4) {
						this.chargeDirection = flat.normalize();
					}
				}
				this.setYaw((float) (MathHelper.atan2(-this.chargeDirection.x, this.chargeDirection.z) * 180.0 / Math.PI));
				if (elapsed % 2 == 0) {
					world.spawnParticles(AMBER_PARTICLE, this.getX(), this.getY() + 1.0, this.getZ(), 6, 0.8, 0.5, 0.8, 0.05);
				}
				if (elapsed >= this.actionDuration) {
					this.enterAction(ACTION_BULL_CHARGE_DASH, 22);
					this.playSound(SoundEvents.ENTITY_RAVAGER_STEP, 1.3f, 0.65f);
				}
			}
			case ACTION_BULL_CHARGE_DASH -> {
				boolean p2 = this.isSecondPhase();
				double spd = p2 ? 1.15 : 0.96;
				this.setVelocity(this.chargeDirection.x * spd, this.getVelocity().y, this.chargeDirection.z * spd);
				this.velocityModified = true;
				this.setYaw((float) (MathHelper.atan2(-this.chargeDirection.x, this.chargeDirection.z) * 180.0 / Math.PI));

				// 定向破坏前方玩家自建掩体
				Box breakBox = this.getBoundingBox().offset(this.chargeDirection.multiply(0.95)).expand(0.35, 0.1, 0.35);
				int broken = this.breakPlayerObstacles(world, breakBox);

				// 二阶段冲锋尾迹残留晶爆粒子与小伤
				if (p2 && elapsed % 2 == 0) {
					world.spawnParticles(BRIGHT_GOLD_PARTICLE, this.getX(), this.getY() + 0.8, this.getZ(), 10, 0.8, 0.5, 0.8, 0.06);
					for (LivingEntity trailHit : world.getEntitiesByClass(LivingEntity.class, this.getBoundingBox().expand(1.2), e -> e != this && e.isAlive())) {
						if (!this.chargeHitIds.contains(trailHit.getUuid()) && elapsed > 3) {
							this.dealBossDamage(trailHit, this.getDamageSources().magic(), 5.0f);
						}
					}
				}

				// 撞击敌人
				for (LivingEntity victim : world.getEntitiesByClass(LivingEntity.class, this.getBoundingBox().expand(0.7), e -> e != this && e.isAlive())) {
					if (this.chargeHitIds.add(victim.getUuid())) {
						float dmg = p2 ? 23.0f : 20.0f;
						int assim = p2 ? 1500 : 1200;
						this.dealBossDamage(victim, this.getDamageSources().mobAttack(this), dmg);
						victim.addVelocity(this.chargeDirection.x * 1.15, 0.52, this.chargeDirection.z * 1.15);
						victim.velocityModified = true;
						this.applyAssimilation(victim, assim, false);
						SigmaStunHelper.tryApplyStun(victim, 30, this.getPos());
						this.playSound(SoundEvents.ENTITY_IRON_GOLEM_ATTACK, 1.3f, 0.6f);
					}
				}

				// 撞上不可破坏实心墙 -> 触发 2.0s 撞墙晕眩硬直！
				if (this.horizontalCollision && broken == 0 && elapsed >= 3) {
					this.setVelocity(this.chargeDirection.multiply(-0.35).add(0.0, 0.15, 0.0));
					this.velocityModified = true;
					this.enterAction(ACTION_STAGGER, 40);
					this.playSound(SoundEvents.ENTITY_ZOMBIE_ATTACK_IRON_DOOR, 1.5f, 0.55f);
					world.spawnParticles(ParticleTypes.CRIT, this.getX(), this.getEyeY(), this.getZ(), 18, 0.6, 0.4, 0.6, 0.18);
					world.spawnParticles(AMBER_PARTICLE, this.getX(), this.getEyeY(), this.getZ(), 16, 0.7, 0.5, 0.7, 0.08);
					return;
				}
				if (elapsed >= this.actionDuration) {
					this.enterAction(ACTION_IDLE, 0);
				}
			}
			case ACTION_SLAM_WINDUP, ACTION_OPENING_SLAM -> {
				this.getNavigation().stop();
				if (elapsed % 3 == 0) {
					world.spawnParticles(BRIGHT_GOLD_PARTICLE, this.getX(), this.getY() + 2.6, this.getZ(), 8, 1.1, 0.5, 1.1, 0.05);
				}
				if (elapsed >= this.actionDuration) {
					boolean opening = (state == ACTION_OPENING_SLAM) || this.pendingOpeningImpact;
					this.pendingOpeningImpact = false;
					this.executeSlamImpact(world, opening ? false : this.isSecondPhase());
					this.enterAction(ACTION_SLAM_IMPACT, 12);
				}
			}
			case ACTION_SLAM_IMPACT -> {
				if (elapsed >= this.actionDuration) {
					this.enterAction(ACTION_IDLE, 0);
				}
			}
			case ACTION_FLEX_POSE -> {
				this.getNavigation().stop();
				if (elapsed % 4 == 0) {
					world.spawnParticles(BRIGHT_GOLD_PARTICLE, this.getX(), this.getBodyY(0.65), this.getZ(), 10, 1.0, 0.9, 1.0, 0.08);
				}
				if (elapsed == 18) {
					world.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.BLOCK_AMETHYST_BLOCK_RESONATE, SoundCategory.HOSTILE, 1.3f, 0.8f);
					for (ServerPlayerEntity p : this.getArenaPlayers(world, 24.0)) {
						this.applyAssimilation(p, 900, false); // +45s 同化威压
					}
				}
				if (elapsed >= this.actionDuration) {
					this.enterAction(ACTION_IDLE, 0);
				}
			}
			case ACTION_PHASE_TRANSITION -> {
				this.getNavigation().stop();
				if (elapsed % 2 == 0) {
					world.spawnParticles(BRIGHT_GOLD_PARTICLE, this.getX(), this.getBodyY(0.55), this.getZ(), 20, 1.5, 1.2, 1.5, 0.14);
					world.spawnParticles(ParticleTypes.END_ROD, this.getX(), this.getBodyY(0.6), this.getZ(), 10, 1.2, 1.0, 1.2, 0.16);
				}
				if (elapsed == 25) {
					this.completePhaseTransitionBurst(world);
				}
				if (elapsed >= this.actionDuration) {
					this.enterAction(ACTION_IDLE, 0);
				}
			}
			case ACTION_HEAL_CHARGE -> {
				this.getNavigation().stop();
				if (elapsed % 2 == 0) {
					world.spawnParticles(ParticleTypes.HAPPY_VILLAGER, this.getX(), this.getBodyY(0.6), this.getZ(), 5, 0.9, 0.8, 0.9, 0.08);
					world.spawnParticles(BRIGHT_GOLD_PARTICLE, this.getX(), this.getBodyY(0.6), this.getZ(), 8, 1.1, 0.9, 1.1, 0.06);
				}
				if (elapsed >= this.actionDuration) {
					this.heal(50.0f);
					world.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.HOSTILE, 1.4f, 0.72f);
					for (ServerPlayerEntity p : this.getArenaPlayers(world, 32.0)) {
						this.applyAssimilation(p, 1800, false); // +90s
					}
					this.enterAction(ACTION_IDLE, 0);
				}
			}
			case ACTION_OVERLOAD_CHARGE -> {
				this.getNavigation().stop();
				if (elapsed % 2 == 0) {
					world.spawnParticles(BRIGHT_GOLD_PARTICLE, this.getX(), this.getBodyY(0.55), this.getZ(), 14, 1.4, 0.8, 1.4, 0.12);
				}
				// 每 0.5s (10t) 脉冲 +20s 同化（12 格内，举盾减半）
				if (elapsed == 10 || elapsed == 20 || elapsed == 30) {
					world.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.HOSTILE, 1.4f, 0.6f + elapsed * 0.02f);
					for (ServerPlayerEntity p : this.getArenaPlayers(world, 12.0)) {
						int pulseTicks = this.isShieldFacingBoss(p) ? 200 : 400;
						this.applyAssimilation(p, pulseTicks, false);
					}
				}
				if (elapsed >= this.actionDuration) {
					world.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, this.getX(), this.getBodyY(0.5), this.getZ(), 2, 1.0, 0.6, 1.0, 0.0);
					world.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.HOSTILE, 1.6f, 0.65f);
					for (ServerPlayerEntity p : this.getArenaPlayers(world, 18.0)) {
						this.dealBossDamage(p, this.getDamageSources().magic(), 6.0f);
						int finalTicks = this.isShieldFacingBoss(p) ? 1200 : 2400;
						this.applyAssimilation(p, finalTicks, false);
					}
					this.enterAction(ACTION_IDLE, 0);
				}
			}
			case ACTION_CRYSTAL_SPIKES -> {
				this.getNavigation().stop();
				if (elapsed == 12) {
					this.queueCrystalSpikeLine();
					world.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENTITY_EVOKER_FANGS_ATTACK, SoundCategory.HOSTILE, 1.35f, 0.72f);
				}
				if (elapsed >= this.actionDuration) {
					this.enterAction(ACTION_IDLE, 0);
				}
			}
			case ACTION_SONIC_ROAR -> {
				this.getNavigation().stop();
				if (elapsed % 3 == 0) {
					world.spawnParticles(BRIGHT_GOLD_PARTICLE, this.getX(), this.getEyeY(), this.getZ(), 8, 0.6, 0.5, 0.6, 0.08);
				}
				if (elapsed >= this.actionDuration) {
					this.fireWallPiercingSonicRoar(world, target);
					this.enterAction(ACTION_IDLE, 0);
				}
			}
			case ACTION_STAGGER -> {
				this.getNavigation().stop();
				if (elapsed % 4 == 0) {
					world.spawnParticles(ParticleTypes.CRIT, this.getX(), this.getEyeY() + 0.3, this.getZ(), 4, 0.45, 0.25, 0.45, 0.05);
				}
				if (elapsed >= this.actionDuration) {
					this.enterAction(ACTION_IDLE, 0);
				}
			}
			default -> this.enterAction(ACTION_IDLE, 0);
		}
	}

	private void executeSlamImpact(ServerWorld world, boolean phase2) {
		int maxRadius = phase2 ? 8 : 6;
		// 定向破障（严禁向下砸穿地板）
		Box breakBox = new Box(
			this.getX() - 4.0, this.getBlockY(), this.getZ() - 4.0,
			this.getX() + 4.0, this.getBlockY() + 3.5, this.getZ() + 4.0
		);
		this.breakPlayerObstacles(world, breakBox);
		this.queueShockwave(this.getPos(), maxRadius);

		world.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.HOSTILE, 1.5f, 0.62f);
		world.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENTITY_IRON_GOLEM_DAMAGE, SoundCategory.HOSTILE, 1.2f, 0.55f);
		world.spawnParticles(BRIGHT_GOLD_PARTICLE, this.getX(), this.getY() + 0.4, this.getZ(), 32, 2.2, 0.35, 2.2, 0.16);

		float phys = phase2 ? 24.0f : 20.0f;
		float mag = phase2 ? 4.0f : 3.0f;
		int assim = phase2 ? 1300 : 1000;
		Box hitBox = new Box(
			this.getX() - maxRadius, this.getY() - 2.0, this.getZ() - maxRadius,
			this.getX() + maxRadius, this.getY() + 4.0, this.getZ() + maxRadius
		);
		for (LivingEntity victim : world.getEntitiesByClass(LivingEntity.class, hitBox, e -> e != this && e.isAlive())) {
			double dist = victim.distanceTo(this);
			if (dist > maxRadius) {
				continue;
			}
			this.dealBossDamage(victim, this.getDamageSources().mobAttack(this), phys);
			if (victim.isAlive()) {
				victim.timeUntilRegen = 0;
				this.dealBossDamage(victim, this.getDamageSources().magic(), mag);
			}
			Vec3d away = victim.getPos().subtract(this.getPos());
			Vec3d flat = new Vec3d(away.x, 0.0, away.z);
			Vec3d dir = flat.lengthSquared() > 1e-4 ? flat.normalize() : Vec3d.ZERO;
			victim.addVelocity(dir.x * 0.85, 0.58, dir.z * 0.85);
			victim.velocityModified = true;
			this.applyAssimilation(victim, assim, false);
			if (dist <= 4.5) {
				SigmaStunHelper.tryApplyStun(victim, 36, this.getPos());
			}
		}
	}

	private void completePhaseTransitionBurst(ServerWorld world) {
		this.setSecondPhase(true);
		// 清空 8 格内玩家自建方块（y >= bossBlockY）
		Box clearBox = new Box(
			this.getX() - 8.0, this.getBlockY(), this.getZ() - 8.0,
			this.getX() + 8.0, this.getBlockY() + 5.0, this.getZ() + 8.0
		);
		this.breakPlayerObstacles(world, clearBox);
		this.queueShockwave(this.getPos(), 8);

		world.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENTITY_WITHER_SPAWN, SoundCategory.HOSTILE, 1.5f, 0.82f);
		world.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENTITY_WARDEN_ROAR, SoundCategory.HOSTILE, 1.6f, 0.72f);

		// 震退全场 & +75s 同化
		for (ServerPlayerEntity p : this.getArenaPlayers(world, 32.0)) {
			Vec3d away = p.getPos().subtract(this.getPos());
			Vec3d dir = away.horizontalLengthSquared() > 1e-4 ? new Vec3d(away.x, 0.0, away.z).normalize() : Vec3d.ZERO;
			p.addVelocity(dir.x * 1.35, 0.65, dir.z * 1.35);
			p.velocityModified = true;
			this.applyAssimilation(p, 1500, false);
			NailoongAssimilationManager.applyDoubleAssimilationRate(p, 40);
		}

		// 跨阶转阶段怒吼百分比真伤
		Box dogBox = this.getBoundingBox().expand(32.0);
		for (NaiDogEntity dog : world.getEntitiesByClass(NaiDogEntity.class, dogBox, LivingEntity::isAlive)) {
			dog.applyBossPhaseTransitionRoar(this);
		}
	}

	private void doSmallKnockbackPulse(double radius) {
		if (!(this.getWorld() instanceof ServerWorld world)) {
			return;
		}
		world.spawnParticles(AMBER_PARTICLE, this.getX(), this.getBodyY(0.45), this.getZ(), 20, radius * 0.45, 0.4, radius * 0.45, 0.12);
		world.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENTITY_BREEZE_SHOOT, SoundCategory.HOSTILE, 1.15f, 0.68f);
		Box box = this.getBoundingBox().expand(radius, 2.5, radius);
		for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, box, en -> en != this && en.isAlive())) {
			if (e.squaredDistanceTo(this) <= radius * radius) {
				Vec3d away = e.getPos().subtract(this.getPos());
				Vec3d dir = away.horizontalLengthSquared() > 1e-4 ? new Vec3d(away.x, 0.0, away.z).normalize() : Vec3d.ZERO;
				e.addVelocity(dir.x * 0.62, 0.24, dir.z * 0.62);
				e.velocityModified = true;
			}
		}
	}

	private void queueCrystalSpikeLine() {
		for (int i = 1; i <= 12; i++) {
			Vec3d pos = this.spikeOrigin.add(this.spikeDir.multiply(i));
			this.spikeQueue.addLast(new SpikeBurst(pos, i * 2));
		}
	}

	private void tickSpikes(ServerWorld world) {
		if (this.spikeQueue.isEmpty()) {
			return;
		}
		int size = this.spikeQueue.size();
		for (int i = 0; i < size; i++) {
			SpikeBurst burst = this.spikeQueue.pollFirst();
			if (burst == null) {
				break;
			}
			burst.delay--;
			if (burst.delay > 0) {
				this.spikeQueue.addLast(burst);
				continue;
			}
			// 破除路径低硬度掩体
			BlockPos bp = BlockPos.ofFloored(burst.pos);
			Box cell = new Box(bp.getX(), this.getBlockY(), bp.getZ(), bp.getX() + 1, this.getBlockY() + 2.5, bp.getZ() + 1);
			this.breakPlayerObstacles(world, cell);

			// 粒子与视觉弹起
			world.spawnParticles(BRIGHT_GOLD_PARTICLE, burst.pos.x, this.getY() + 0.4, burst.pos.z, 14, 0.45, 0.9, 0.45, 0.08);
			world.spawnParticles(ParticleTypes.END_ROD, burst.pos.x, this.getY() + 0.8, burst.pos.z, 5, 0.3, 0.7, 0.3, 0.08);
			world.playSound(null, burst.pos.x, this.getY(), burst.pos.z, SoundEvents.BLOCK_AMETHYST_CLUSTER_PLACE, SoundCategory.HOSTILE, 0.8f, 0.85f + this.random.nextFloat() * 0.25f);

			Box hitBox = new Box(burst.pos.x - 1.1, this.getY() - 1.0, burst.pos.z - 1.1, burst.pos.x + 1.1, this.getY() + 3.2, burst.pos.z + 1.1);
			for (LivingEntity victim : world.getEntitiesByClass(LivingEntity.class, hitBox, e -> e != this && e.isAlive())) {
				if (this.spikeHitIds.add(victim.getUuid())) {
					this.dealBossDamage(victim, this.getDamageSources().mobAttack(this), 22.0f);
					victim.addVelocity(this.spikeDir.x * 0.4, 0.52, this.spikeDir.z * 0.4);
					victim.velocityModified = true;
					this.applyAssimilation(victim, 1200, false); // +60s
				}
			}
		}
	}

	private void fireWallPiercingSonicRoar(ServerWorld world, @Nullable LivingEntity target) {
		if (target == null || !target.isAlive()) {
			return;
		}
		Vec3d start = this.getEyePos();
		Vec3d end = target.getEyePos();
		Vec3d delta = end.subtract(start);
		int steps = Math.max(4, MathHelper.ceil(delta.length()));
		for (int i = 1; i <= steps; i++) {
			Vec3d p = start.add(delta.multiply((double) i / steps));
			world.spawnParticles(ParticleTypes.SONIC_BOOM, p.x, p.y, p.z, 1, 0.0, 0.0, 0.0, 0.0);
			world.spawnParticles(BRIGHT_GOLD_PARTICLE, p.x, p.y, p.z, 3, 0.18, 0.18, 0.18, 0.02);
		}
		world.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENTITY_WARDEN_SONIC_BOOM, SoundCategory.HOSTILE, 1.8f, 0.85f);

		this.dealBossDamage(target, this.getDamageSources().sonicBoom(this), 12.0f);
		Vec3d push = delta.lengthSquared() > 1e-4 ? delta.normalize() : Vec3d.ZERO;
		target.addVelocity(push.x * 1.4, 0.55, push.z * 1.4);
		target.velocityModified = true;
		this.applyAssimilation(target, 1800, false); // +90s
	}

	// ==================== 炎魔式裂地震波队列 ====================
	private void queueShockwave(Vec3d center, int maxRadius) {
		int delay = 0;
		for (int r = 2; r <= maxRadius; r += 2) {
			this.shockwaveQueue.addLast(new ShockwaveRing(center, r, delay));
			delay += 2;
		}
	}

	private void tickShockwaves(ServerWorld world) {
		if (this.shockwaveQueue.isEmpty()) {
			return;
		}
		int size = this.shockwaveQueue.size();
		for (int i = 0; i < size; i++) {
			ShockwaveRing ring = this.shockwaveQueue.pollFirst();
			if (ring == null) {
				break;
			}
			if (ring.delay > 0) {
				ring.delay--;
				this.shockwaveQueue.addLast(ring);
				continue;
			}
			int count = Math.max(8, Math.round((float) (2.0 * Math.PI * ring.radius)));
			int baseY = MathHelper.floor(ring.center.y) - 1;
			for (int k = 0; k < count; k++) {
				double ang = (Math.PI * 2.0 * k) / count;
				int bx = MathHelper.floor(ring.center.x + Math.cos(ang) * ring.radius);
				int bz = MathHelper.floor(ring.center.z + Math.sin(ang) * ring.radius);
				BlockPos groundPos = findSurfaceBlock(world, bx, baseY, bz);
				if (groundPos == null) {
					continue;
				}
				BlockState groundState = world.getBlockState(groundPos);
				SigmaShockwaveBlockEntity shock = ModEntities.SIGMA_SHOCKWAVE_BLOCK.create(world);
				if (shock != null) {
					shock.refreshPositionAndAngles(groundPos.getX() + 0.5, groundPos.getY(), groundPos.getZ() + 0.5, 0.0f, 0.0f);
					float peak = 0.42f + this.random.nextFloat() * 0.48f;
					float tiltX = (this.random.nextFloat() - 0.5f) * 28.0f;
					float tiltZ = (this.random.nextFloat() - 0.5f) * 28.0f;
					float spinY = (this.random.nextFloat() - 0.5f) * 20.0f;
					shock.configure(groundState, peak, tiltX, tiltZ, spinY, 10);
					world.spawnEntity(shock);
				}
				world.spawnParticles(
					new BlockStateParticleEffect(ParticleTypes.BLOCK, groundState),
					groundPos.getX() + 0.5, groundPos.getY() + 1.1, groundPos.getZ() + 0.5,
					3, 0.25, 0.15, 0.25, 0.06
				);
				world.spawnParticles(
					AMBER_PARTICLE,
					groundPos.getX() + 0.5, groundPos.getY() + 1.15, groundPos.getZ() + 0.5,
					1, 0.2, 0.1, 0.2, 0.02
				);
			}
		}
	}

	@Nullable
	private static BlockPos findSurfaceBlock(ServerWorld world, int x, int startY, int z) {
		for (int dy = 1; dy >= -2; dy--) {
			BlockPos pos = new BlockPos(x, startY + dy, z);
			BlockState state = world.getBlockState(pos);
			if (!state.isAir() && state.isFullCube(world, pos) && world.getBlockState(pos.up()).isAir()) {
				return pos;
			}
		}
		return null;
	}

	// ==================== 定向破障 ====================
	private int breakPlayerObstacles(ServerWorld world, Box area) {
		if (!world.getGameRules().getBoolean(GameRules.DO_MOB_GRIEFING)) {
			return 0;
		}
		int bossY = this.getBlockY();
		int minX = MathHelper.floor(area.minX);
		int minY = Math.max(bossY, MathHelper.floor(area.minY));
		int minZ = MathHelper.floor(area.minZ);
		int maxX = MathHelper.floor(area.maxX);
		int maxY = MathHelper.floor(area.maxY);
		int maxZ = MathHelper.floor(area.maxZ);
		int count = 0;
		for (BlockPos pos : BlockPos.iterate(minX, minY, minZ, maxX, maxY, maxZ)) {
			BlockState state = world.getBlockState(pos);
			if (state.isAir() || state.isIn(ModTags.Blocks.SIGMA_UNBREAKABLE)) {
				continue;
			}
			float hardness = state.getHardness(world, pos);
			if (hardness >= 0.0f && hardness <= 6.0f) {
				if (world.breakBlock(pos, true, this)) {
					count++;
				}
			}
		}
		return count;
	}

	// ==================== 受伤判定、抢断与半血转阶段 ====================
	@Override
	public boolean damage(DamageSource source, float amount) {
		if (this.isCutsceneFrozen() || !this.arenaFightEngaged || this.getActionState() == ACTION_PHASE_TRANSITION) {
			return false;
		}
		if (source.getAttacker() instanceof ServerPlayerEntity player && !player.isCreative() && !player.isSpectator()) {
			this.participantUuids.add(player.getUuid());
		}

		float effectiveBefore = this.getHealth() + this.getAbsorptionAmount();
		boolean damaged = super.damage(source, amount);
		float effectiveAfter = this.getHealth() + this.getAbsorptionAmount();
		float actualDealt = Math.max(0.0f, effectiveBefore - effectiveAfter);

		if (damaged && actualDealt > 0.0f && !this.getWorld().isClient && this.isAlive()) {
			ServerWorld world = (ServerWorld) this.getWorld();

			// 高风险近战抢断判定（远程不可打断）
			byte action = this.getActionState();
			if ((action == ACTION_HEAL_CHARGE || action == ACTION_OVERLOAD_CHARGE) && isCloseMelee(source)) {
				this.interruptDamageAccum += actualDealt;
				float need = (action == ACTION_HEAL_CHARGE) ? HEAL_INTERRUPT_THRESHOLD : OVERLOAD_INTERRUPT_THRESHOLD;
				if (this.interruptDamageAccum >= need) {
					this.interruptDamageAccum = 0.0f;
					this.enterAction(ACTION_STAGGER, 20);
					world.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENTITY_PLAYER_ATTACK_CRIT, SoundCategory.HOSTILE, 1.5f, 0.72f);
					world.spawnParticles(ParticleTypes.CRIT, this.getX(), this.getEyeY(), this.getZ(), 20, 0.7, 0.5, 0.7, 0.16);
					if (source.getAttacker() instanceof ServerPlayerEntity attacker) {
						attacker.sendMessage(Text.translatable("message.nailoong.sigma_boss.interrupted").formatted(Formatting.GREEN), true);
					}
				}
			}

			// 半血强制锁血转阶段（防单发高伤跳过二阶段）
			if (!this.isSecondPhase() && this.getHealth() <= PHASE_TWO_HP_THRESHOLD) {
				if (this.getHealth() < 1.0f) {
					this.setHealth(1.0f);
				}
				this.beginPhaseTransition(world);
			}
		}
		return damaged;
	}

	private boolean isCloseMelee(DamageSource source) {
		Entity attacker = source.getAttacker();
		return attacker instanceof LivingEntity living
			&& source.getSource() == attacker
			&& this.distanceTo(living) <= 5.5f;
	}

	private void beginPhaseTransition(ServerWorld world) {
		this.enterAction(ACTION_PHASE_TRANSITION, 50);
		this.getNavigation().stop();
		this.shockwaveQueue.clear();
		this.playSound(SoundEvents.BLOCK_AMETHYST_CLUSTER_BREAK, 1.5f, 0.55f);
		world.spawnParticles(BRIGHT_GOLD_PARTICLE, this.getX(), this.getBodyY(0.6), this.getZ(), 30, 1.4, 1.2, 1.4, 0.18);
	}

	// ==================== 死亡结算（参战玩家独立首杀 + 唱片掉率） ====================
	@Override
	public void onDeath(DamageSource damageSource) {
		if (!this.getWorld().isClient && this.getWorld() instanceof ServerWorld serverWorld) {
			this.stopBgmForAll(serverWorld);
			this.bossBar.clearPlayers();
			this.settleParticipantRewards(serverWorld);
		}
		super.onDeath(damageSource);
	}

	private void settleParticipantRewards(ServerWorld world) {
		Set<UUID> finalParticipants = new HashSet<>(this.participantUuids);
		for (ServerPlayerEntity p : world.getPlayers()) {
			if (p.isAlive() && !p.isSpectator() && this.squaredDistanceTo(p) <= 32.0 * 32.0) {
				finalParticipants.add(p.getUuid());
			}
		}

		boolean anyFirstKill = false;
		for (UUID uuid : finalParticipants) {
			ServerPlayerEntity player = world.getServer().getPlayerManager().getPlayer(uuid);
			if (player == null) {
				continue;
			}
			BossProgressData data = player.getAttachedOrCreate(ModAttachments.BOSS_PROGRESS_DATA);
			if (!data.hasKilledSigmaBoss()) {
				anyFirstKill = true;
				player.setAttached(ModAttachments.BOSS_PROGRESS_DATA, data.withKilledSigmaBoss(true));
				giveOrDropProtected(player, world, new ItemStack(ModItems.SPORT_DOG_PROTEIN_POWDER, 1), true);
				giveOrDropProtected(player, world, new ItemStack(ModItems.MUSIC_DISC_SIGMA, 1), false);
				player.sendMessage(Text.translatable("message.nailoong.sigma_boss.first_kill").formatted(Formatting.GOLD, Formatting.BOLD), false);
			}
		}

		// 纯复刷：25% 概率额外掉落 1 张 Sigma 唱片，绝不掉落运动犬蛋白粉
		if (!anyFirstKill && this.random.nextFloat() < 0.25f) {
			ItemEntity discDrop = this.dropStack(new ItemStack(ModItems.MUSIC_DISC_SIGMA, 1));
			if (discDrop != null) {
				discDrop.setPickupDelay(10);
			}
		}
	}

	private static void giveOrDropProtected(ServerPlayerEntity player, ServerWorld world, ItemStack stack, boolean fireproofProtect) {
		if (!player.getInventory().insertStack(stack)) {
			ItemEntity drop = new ItemEntity(world, player.getX(), player.getY() + 0.5, player.getZ(), stack);
			drop.setPickupDelay(10);
			if (fireproofProtect) {
				SportDogProteinPowderItem.protectDrop(drop);
			}
			world.spawnEntity(drop);
		}
	}

	// ==================== 辅助工具 ====================
	private void dealBossDamage(LivingEntity target, DamageSource source, float amount) {
		if (target instanceof NaiDogEntity dog) {
			dog.damageFromTierBoss(this, source, amount);
		} else {
			target.damage(source, amount);
		}
	}

	private void applyAssimilation(LivingEntity target, int ticks, boolean meleeIcd) {
		if (target instanceof ServerPlayerEntity player) {
			NailoongAssimilationManager.addAssimilationTicks(player, ticks, meleeIcd, this);
		}
	}

	private boolean isShieldFacingBoss(ServerPlayerEntity player) {
		if (!player.isBlocking()) {
			return false;
		}
		Vec3d look = player.getRotationVec(1.0f);
		Vec3d toBoss = this.getEyePos().subtract(player.getEyePos());
		Vec3d flatLook = new Vec3d(look.x, 0.0, look.z);
		Vec3d flatTo = new Vec3d(toBoss.x, 0.0, toBoss.z);
		if (flatLook.lengthSquared() < 1e-4 || flatTo.lengthSquared() < 1e-4) {
			return false;
		}
		return flatLook.normalize().dotProduct(flatTo.normalize()) >= 0.35;
	}

	private List<ServerPlayerEntity> getArenaPlayers(ServerWorld world, double radius) {
		List<ServerPlayerEntity> result = new ArrayList<>();
		double rSq = radius * radius;
		for (ServerPlayerEntity p : world.getPlayers()) {
			if (p.isAlive() && !p.isCreative() && !p.isSpectator() && this.squaredDistanceTo(p) <= rSq) {
				result.add(p);
			}
		}
		return result;
	}

	private int nextGcd() {
		return this.isSecondPhase()
			? (64 + this.random.nextInt(21))
			: (110 + this.random.nextInt(31));
	}

	private void enterAction(byte state, int duration) {
		this.dataTracker.set(ACTION_STATE, state);
		this.dataTracker.set(ACTION_TICKS, 0);
		this.actionDuration = duration;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return this.isSecondPhase() ? SoundEvents.ENTITY_WARDEN_AMBIENT : ModSounds.EN;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.ENTITY_IRON_GOLEM_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_WITHER_DEATH;
	}

	private static final class ShockwaveRing {
		final Vec3d center;
		final int radius;
		int delay;

		ShockwaveRing(Vec3d center, int radius, int delay) {
			this.center = center;
			this.radius = radius;
			this.delay = delay;
		}
	}

	private static final class SpikeBurst {
		final Vec3d pos;
		int delay;

		SpikeBurst(Vec3d pos, int delay) {
			this.pos = pos;
			this.delay = delay;
		}
	}
}
