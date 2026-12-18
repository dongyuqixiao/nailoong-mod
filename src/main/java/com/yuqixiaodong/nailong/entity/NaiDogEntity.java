package com.yuqixiaodong.nailong.entity;

import com.yuqixiaodong.nailong.block.ModBlocks;
import com.yuqixiaodong.nailong.item.ModItems;
import com.yuqixiaodong.nailong.item.NaiDogEggItem;
import com.yuqixiaodong.nailong.sound.ModSounds;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Ownable;
import net.minecraft.registry.tag.DamageTypeTags;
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

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class NaiDogEntity extends TameableEntity {
	public static final int INVENTORY_SIZE = 27;
	public static final int TAUNT_COOLDOWN_TICKS = 280;
	public static final int TAUNT_DURATION_TICKS = 100;
	public static final double TAUNT_RADIUS = 10.0;
	public static final double GUARD_RADIUS = 12.0;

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

	private final SimpleInventory inventory = new SimpleInventory(INVENTORY_SIZE) {
		@Override
		public boolean canPlayerUse(PlayerEntity player) {
			return NaiDogEntity.this.isAlive() && player.squaredDistanceTo(NaiDogEntity.this) < 64.0;
		}
	};

	/** Reserved for later boss-awakening tiers. */
	private int awakeningTier = 0;
	@Nullable
	private BlockPos guardPos;
	private String ownerName = "";
	private int tauntCooldown = 0;
	private int barkTicks = 0;
	private long tauntUntil = 0L;
	private final List<UUID> tauntedMobs = new ArrayList<>();
	private boolean dormantHandled = false;

	public NaiDogEntity(EntityType<? extends TameableEntity> entityType, World world) {
		super(entityType, world);
		this.setPersistent();
		this.setInSittingPose(true);
	}

	public static DefaultAttributeContainer.Builder createNaiDogAttributes() {
		return MobEntity.createMobAttributes()
			.add(EntityAttributes.GENERIC_MAX_HEALTH, 60.0)
			.add(EntityAttributes.GENERIC_ARMOR, 8.0)
			.add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.5)
			.add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 4.0)
			.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.32)
			.add(EntityAttributes.GENERIC_FOLLOW_RANGE, 24.0);
	}

	@Override
	protected void initDataTracker(DataTracker.Builder builder) {
		super.initDataTracker(builder);
		builder.add(MODE, (byte) Mode.FOLLOW.ordinal());
		builder.add(BARKING, false);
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

	public boolean isBarking() {
		return this.dataTracker.get(BARKING);
	}

	public int getAwakeningTier() {
		return this.awakeningTier;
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
				player.sendMessage(Text.translatable("message.nailoong.nai_dog.mode." + next.name().toLowerCase(), this.getDisplayName()), true);
				((ServerWorld) world).spawnParticles(ParticleTypes.NOTE, this.getX(), this.getBodyY(1.0), this.getZ(), 3, 0.3, 0.2, 0.3, 0.0);
			}
			return ActionResult.success(world.isClient);
		}

		if (stack.isOf(ModItems.SPORT_DOG_PROTEIN_POWDER) && this.awakeningTier == 0) {
			if (!world.isClient) {
				player.sendMessage(Text.translatable("message.nailoong.sport_dog_protein.awakening_pending"), true);
			}
			return ActionResult.success(world.isClient);
		}

		float heal = healAmount(stack);
		if (heal > 0.0f && this.getHealth() < this.getMaxHealth()) {
			if (!world.isClient) {
				stack.decrementUnlessCreative(1, player);
				this.heal(heal);
				if (stack.isOf(ModItems.YELLOW_PEACH)) {
					this.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 160, 0));
					this.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 160, 0));
				}
				((ServerWorld) world).spawnParticles(ParticleTypes.HEART, this.getX(), this.getBodyY(1.0), this.getZ(), 6, 0.3, 0.3, 0.3, 0.0);
				this.playSound(SoundEvents.ENTITY_WOLF_AMBIENT, 0.8f, this.getSoundPitch());
			}
			return ActionResult.success(world.isClient);
		}

		if (!world.isClient) {
			player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
				(syncId, playerInventory, p) -> GenericContainerScreenHandler.createGeneric9x3(syncId, playerInventory, this.inventory),
				this.getDisplayName()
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
		if (this.barkTicks > 0 && --this.barkTicks == 0) {
			this.dataTracker.set(BARKING, false);
		}
		if (!this.tauntedMobs.isEmpty()) {
			if (world.getTime() >= this.tauntUntil) {
				this.tauntedMobs.clear();
			} else if (this.age % 5 == 0) {
				for (UUID id : this.tauntedMobs) {
					if (world.getEntity(id) instanceof MobEntity mob && mob.isAlive() && mob.getTarget() != this) {
						mob.setTarget(this);
					}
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
		this.tauntCooldown = TAUNT_COOLDOWN_TICKS;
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

		this.tauntedMobs.clear();
		this.tauntUntil = world.getTime() + TAUNT_DURATION_TICKS;
		for (HostileEntity mob : mobs) {
			mob.setTarget(this);
			NaiDogTaunt.mark(mob, this, this.tauntUntil);
			this.tauntedMobs.add(mob.getUuid());
		}
	}

	@Override
	public boolean damage(DamageSource source, float amount) {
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
		return super.damage(source, amount);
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
		data.putInt("Tier", this.awakeningTier);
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
		dog.awakeningTier = data.getInt("Tier");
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
		nbt.putInt("AwakeningTier", this.awakeningTier);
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
		super.readCustomDataFromNbt(nbt);
		this.awakeningTier = nbt.getInt("AwakeningTier");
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
			return NaiDogEntity.this.isInSittingPose();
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
