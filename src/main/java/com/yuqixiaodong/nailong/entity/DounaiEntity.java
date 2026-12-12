package com.yuqixiaodong.nailong.entity;

import com.yuqixiaodong.nailong.item.ModItems;
import com.yuqixiaodong.nailong.screen.DounaiScreenData;
import com.yuqixiaodong.nailong.screen.DounaiTradeScreenHandler;
import com.yuqixiaodong.nailong.trade.DounaiTradeOffers;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.TemptGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

/**
 * Dounai (豆奶), persistent village merchant entity with fixed 5-level trade progression
 * and Batch 4 raid defender hooks.
 */
public class DounaiEntity extends PathAwareEntity {
	public static final byte ACTION_IDLE = 0;
	public static final byte ACTION_HAPPY = 1;
	public static final byte ACTION_CHEEKY = 2;
	public static final byte ACTION_SPLASH = 3;

	private static final TrackedData<Byte> ACTION_STATE =
		DataTracker.registerData(DounaiEntity.class, TrackedDataHandlerRegistry.BYTE);
	private static final TrackedData<Boolean> IN_ACTIVE_RAID =
		DataTracker.registerData(DounaiEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
	private static final TrackedData<Integer> TRADE_LEVEL =
		DataTracker.registerData(DounaiEntity.class, TrackedDataHandlerRegistry.INTEGER);

	private static final int HOT_SPLASH_COOLDOWN_TICKS = 12 * 20;
	private static final double HOT_SPLASH_RADIUS = 4.5;
	private static final float HOT_SPLASH_DAMAGE = 3.0f;

	private int dounaiLevel = 1;
	private int dounaiXp = 0;
	private int freeTradeMask = 0;

	@Nullable
	private UUID activeRaidId;
	@Nullable
	private BlockPos homePos;
	@Nullable
	private PlayerEntity customer;

	private int actionTicks = 0;
	private int hotSplashCooldownTicks = 0;
	private int lastWarnAge = -1000;

	public DounaiEntity(EntityType<? extends PathAwareEntity> entityType, World world) {
		super(entityType, world);
	}

	public static DefaultAttributeContainer.Builder createDounaiAttributes() {
		return PathAwareEntity.createMobAttributes()
			.add(EntityAttributes.GENERIC_MAX_HEALTH, 60.0)
			.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.25)
			.add(EntityAttributes.GENERIC_ARMOR, 6.0)
			.add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.35)
			.add(EntityAttributes.GENERIC_FOLLOW_RANGE, 20.0);
	}

	@Override
	protected void initDataTracker(DataTracker.Builder builder) {
		super.initDataTracker(builder);
		builder.add(ACTION_STATE, ACTION_IDLE);
		builder.add(IN_ACTIVE_RAID, false);
		builder.add(TRADE_LEVEL, 1);
	}

	@Override
	protected void initGoals() {
		this.goalSelector.add(0, new SwimGoal(this));
		this.goalSelector.add(1, new StopWhileTradingGoal(this));
		this.goalSelector.add(2, new TemptGoal(
			this,
			1.05,
			stack -> stack.isOf(ModItems.NAILOONG_EGG) || stack.isOf(ModItems.YELLOW_PEACH),
			false
		));
		this.goalSelector.add(3, new WanderAroundFarGoal(this, 0.72));
		this.goalSelector.add(4, new LookAtEntityGoal(this, PlayerEntity.class, 8.0f));
		this.goalSelector.add(5, new LookAroundGoal(this));
	}

	@Override
	public boolean canBeLeashed() {
		return true;
	}

	@Override
	public boolean canImmediatelyDespawn(double distanceSquared) {
		return false;
	}

	@Override
	protected ActionResult interactMob(PlayerEntity player, Hand hand) {
		if (player.getStackInHand(hand).isOf(Items.LEAD) || player.shouldCancelInteraction()) {
			return super.interactMob(player, hand);
		}
		if (this.getWorld().isClient) {
			return ActionResult.SUCCESS;
		}
		if (!(player instanceof ServerPlayerEntity serverPlayer)) {
			return ActionResult.PASS;
		}

		// Clean stale customer before rejecting a new customer.
		validateCustomer();
		if (this.customer != null && this.customer != serverPlayer) {
			serverPlayer.sendMessage(Text.translatable("message.nailoong.dounai.busy").formatted(Formatting.YELLOW), true);
			return ActionResult.CONSUME;
		}

		this.customer = serverPlayer;
		DounaiScreenData data = new DounaiScreenData(this.getId(), this.dounaiLevel, this.dounaiXp, this.freeTradeMask);
		serverPlayer.openHandledScreen(new ExtendedScreenHandlerFactory<DounaiScreenData>() {
			@Override
			public DounaiScreenData getScreenOpeningData(ServerPlayerEntity player1) {
				return data;
			}

			@Override
			public Text getDisplayName() {
				return DounaiEntity.this.getDisplayName();
			}

			@Override
			public ScreenHandler createMenu(int syncId, PlayerInventory inv, PlayerEntity player1) {
				return new DounaiTradeScreenHandler(
					syncId,
					inv,
					DounaiEntity.this,
					DounaiEntity.this.dounaiLevel,
					DounaiEntity.this.dounaiXp,
					DounaiEntity.this.freeTradeMask
				);
			}
		});
		return ActionResult.CONSUME;
	}

	@Override
	protected void mobTick() {
		validateCustomer();

		if (this.actionTicks > 0) {
			this.actionTicks--;
			if (this.actionTicks == 0) {
				setActionState(ACTION_IDLE);
			}
		}

		if (this.hotSplashCooldownTicks > 0) {
			this.hotSplashCooldownTicks--;
		}

		if (!this.isInActiveRaid()
			&& this.isAlive()
			&& this.hurtTime == 0
			&& this.age % 80 == 0
			&& this.getHealth() < this.getMaxHealth()) {
			this.heal(1.0f);
		}

		super.mobTick();
	}

	private void validateCustomer() {
		if (this.customer == null) {
			return;
		}
		boolean invalid = !this.isAlive()
			|| this.isRemoved()
			|| !this.customer.isAlive()
			|| this.customer.isRemoved()
			|| (this.customer instanceof ServerPlayerEntity sp && sp.isDisconnected())
			|| this.customer.getWorld() != this.getWorld()
			|| this.customer.squaredDistanceTo(this) > 64.0
			|| !(this.customer.currentScreenHandler instanceof DounaiTradeScreenHandler handler && handler.getDounai() == this);
		if (invalid) {
			this.customer = null;
		}
	}

	@Override
	public boolean damage(DamageSource source, float amount) {
		boolean damaged = super.damage(source, amount);
		if (damaged && !this.getWorld().isClient && this.isInActiveRaid() && source.getAttacker() instanceof HostileEntity) {
			if (this.hotSplashCooldownTicks <= 0) {
				triggerHotSoymilkSplash();
			}
			if (this.age - this.lastWarnAge >= 60) {
				this.lastWarnAge = this.age;
				Text warn = Text.translatable("message.nailoong.raid.dounai_attacked").formatted(Formatting.RED);
				for (PlayerEntity p : this.getWorld().getEntitiesByClass(PlayerEntity.class, this.getBoundingBox().expand(48.0), p -> p.isAlive() && !p.isSpectator())) {
					p.sendMessage(warn, true);
				}
			}
		}
		return damaged;
	}

	/**
	 * Batch 4 defensive raid ability: splashes nearby hostile mobs with hot soymilk.
	 */
	public void triggerHotSoymilkSplash() {
		if (!(this.getWorld() instanceof ServerWorld serverWorld)) {
			return;
		}
		this.hotSplashCooldownTicks = HOT_SPLASH_COOLDOWN_TICKS;
		setActionState(ACTION_SPLASH);
		this.actionTicks = 18;

		Box area = this.getBoundingBox().expand(HOT_SPLASH_RADIUS, 2.0, HOT_SPLASH_RADIUS);
		List<HostileEntity> hostiles = serverWorld.getEntitiesByClass(
			HostileEntity.class,
			area,
			entity -> entity.isAlive() && entity.squaredDistanceTo(this) <= HOT_SPLASH_RADIUS * HOT_SPLASH_RADIUS
		);
		for (HostileEntity hostile : hostiles) {
			hostile.damage(serverWorld.getDamageSources().magic(), HOT_SPLASH_DAMAGE);
			hostile.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 80, 1));
			Vec3d push = hostile.getPos().subtract(this.getPos());
			double horizontalLen = Math.hypot(push.x, push.z);
			if (horizontalLen > 1.0e-4) {
				hostile.takeKnockback(0.65, -push.x / horizontalLen, -push.z / horizontalLen);
			}
		}

		serverWorld.spawnParticles(ParticleTypes.CLOUD, this.getX(), this.getBodyY(0.5), this.getZ(), 18, 1.2, 0.4, 1.2, 0.06);
		serverWorld.spawnParticles(ParticleTypes.SPLASH, this.getX(), this.getBodyY(0.6), this.getZ(), 24, 1.4, 0.5, 1.4, 0.12);
		serverWorld.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENTITY_SPLASH_POTION_BREAK, getSoundCategory(), 1.0f, 1.05f);
	}

	@Override
	public void onDeath(DamageSource damageSource) {
		this.customer = null;
		super.onDeath(damageSource);
	}

	@Override
	public void remove(RemovalReason reason) {
		this.customer = null;
		super.remove(reason);
	}

	@Override
	public void writeCustomDataToNbt(NbtCompound nbt) {
		super.writeCustomDataToNbt(nbt);
		nbt.putInt("DounaiLevel", this.dounaiLevel);
		nbt.putInt("DounaiXp", this.dounaiXp);
		nbt.putInt("DounaiFreeTradeMask", this.freeTradeMask);
		nbt.putBoolean("NailoongInActiveRaid", this.isInActiveRaid());
		if (this.activeRaidId != null) {
			nbt.putUuid("NailoongActiveRaidId", this.activeRaidId);
		}
		if (this.homePos != null) {
			nbt.putInt("DounaiHomeX", this.homePos.getX());
			nbt.putInt("DounaiHomeY", this.homePos.getY());
			nbt.putInt("DounaiHomeZ", this.homePos.getZ());
		}
	}

	@Override
	public void readCustomDataFromNbt(NbtCompound nbt) {
		super.readCustomDataFromNbt(nbt);
		int xp = Math.max(0, nbt.getInt("DounaiXp"));
		this.dounaiXp = xp;
		int computedLevel = DounaiTradeOffers.getLevelForXp(xp);
		int savedLevel = nbt.contains("DounaiLevel", NbtElement.NUMBER_TYPE) ? nbt.getInt("DounaiLevel") : 1;
		this.dounaiLevel = Math.max(1, Math.min(DounaiTradeOffers.MAX_LEVEL, Math.max(savedLevel, computedLevel)));
		this.dataTracker.set(TRADE_LEVEL, this.dounaiLevel);
		this.freeTradeMask = nbt.getInt("DounaiFreeTradeMask");

		boolean raidActive = nbt.getBoolean("NailoongInActiveRaid");
		UUID raidUuid = nbt.containsUuid("NailoongActiveRaidId") ? nbt.getUuid("NailoongActiveRaidId") : null;
		setInActiveRaid(raidActive, raidUuid);

		if (nbt.contains("DounaiHomeX", NbtElement.NUMBER_TYPE)
			&& nbt.contains("DounaiHomeY", NbtElement.NUMBER_TYPE)
			&& nbt.contains("DounaiHomeZ", NbtElement.NUMBER_TYPE)) {
			BlockPos loadedHome = new BlockPos(
				nbt.getInt("DounaiHomeX"),
				nbt.getInt("DounaiHomeY"),
				nbt.getInt("DounaiHomeZ")
			);
			setHomePos(loadedHome);
		}
	}

	@Nullable
	public PlayerEntity getCustomer() {
		return this.customer;
	}

	public void setCustomer(@Nullable PlayerEntity customer) {
		this.customer = customer;
	}

	public boolean hasCustomer() {
		return this.customer != null;
	}

	public byte getActionState() {
		return this.dataTracker.get(ACTION_STATE);
	}

	private void setActionState(byte state) {
		this.dataTracker.set(ACTION_STATE, state);
	}

	public void triggerHappyAction(int ticks) {
		setActionState(ACTION_HAPPY);
		this.actionTicks = Math.max(this.actionTicks, ticks);
	}

	public void triggerCheekyAction(int ticks) {
		setActionState(ACTION_CHEEKY);
		this.actionTicks = Math.max(this.actionTicks, ticks);
	}

	public boolean isInActiveRaid() {
		return this.dataTracker.get(IN_ACTIVE_RAID);
	}

	public void setInActiveRaid(boolean active, @Nullable UUID raidId) {
		this.dataTracker.set(IN_ACTIVE_RAID, active);
		this.activeRaidId = active ? raidId : null;
	}

	@Nullable
	public UUID getActiveRaidId() {
		return this.activeRaidId;
	}

	public int getDounaiLevel() {
		return this.getWorld().isClient ? this.dataTracker.get(TRADE_LEVEL) : this.dounaiLevel;
	}

	public int getDounaiXp() {
		return this.dounaiXp;
	}

	public int getFreeTradeMask() {
		return this.freeTradeMask;
	}

	public boolean isTradeFree(int index) {
		if (index < 0 || index >= 31) {
			return false;
		}
		return (this.freeTradeMask & (1 << index)) != 0;
	}

	public void setTradeFree(int index) {
		if (index >= 0 && index < 31) {
			this.freeTradeMask |= (1 << index);
		}
	}

	public void clearTradeFree(int index) {
		if (index >= 0 && index < 31) {
			this.freeTradeMask &= ~(1 << index);
		}
	}

	public boolean addTradeXp(int amount) {
		if (amount <= 0) {
			return false;
		}
		int oldLevel = this.dounaiLevel;
		this.dounaiXp = Math.max(0, this.dounaiXp + amount);
		int newLevel = Math.max(oldLevel, DounaiTradeOffers.getLevelForXp(this.dounaiXp));
		this.dounaiLevel = newLevel;
		this.dataTracker.set(TRADE_LEVEL, newLevel);
		return newLevel > oldLevel;
	}

	public void setHomePos(@Nullable BlockPos homePos) {
		this.homePos = homePos;
		if (homePos != null) {
			this.setPositionTarget(homePos, 16);
		}
	}

	@Nullable
	public BlockPos getHomePos() {
		return this.homePos;
	}

	private static final class StopWhileTradingGoal extends Goal {
		private final DounaiEntity dounai;

		private StopWhileTradingGoal(DounaiEntity dounai) {
			this.dounai = dounai;
			this.setControls(EnumSet.of(Control.JUMP, Control.MOVE));
		}

		@Override
		public boolean canStart() {
			return this.dounai.isAlive()
				&& !this.dounai.isTouchingWater()
				&& this.dounai.hasCustomer();
		}

		@Override
		public boolean shouldContinue() {
			return this.dounai.hasCustomer() && this.dounai.isAlive();
		}

		@Override
		public void start() {
			this.dounai.getNavigation().stop();
		}

		@Override
		public void tick() {
			PlayerEntity activeCustomer = this.dounai.getCustomer();
			if (activeCustomer != null) {
				this.dounai.getNavigation().stop();
				this.dounai.getLookControl().lookAt(activeCustomer, 30.0f, 30.0f);
			}
		}
	}
}
