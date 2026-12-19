package com.yuqixiaodong.nailong.assimilation;

import com.yuqixiaodong.nailong.Nailoong;
import com.yuqixiaodong.nailong.accessory.AccessoryManager;
import com.yuqixiaodong.nailong.attachment.AssimilationData;
import com.yuqixiaodong.nailong.attachment.ModAttachments;
import com.yuqixiaodong.nailong.boss.SigmaArenaManager;
import com.yuqixiaodong.nailong.effect.ModStatusEffects;
import com.yuqixiaodong.nailong.entity.ModEntities;
import com.yuqixiaodong.nailong.entity.NaiDogEntity;
import com.yuqixiaodong.nailong.entity.NaiWaEntity;
import com.yuqixiaodong.nailong.item.ModItems;
import com.yuqixiaodong.nailong.sound.ModSounds;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.UnbreakableComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameRules;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.jetbrains.annotations.Nullable;

@SuppressWarnings("UnstableApiUsage")
public class NailoongAssimilationManager {
	public static final int TICKS_PER_STAGE = 4800;
	public static final int MAX_CURSE_STACK = 4;
	public static final int EXECUTION_TICKS = 24000;
	public static final int MELEE_ICD_TICKS = 50;
	public static final int NAI_TAINT_DURATION_TICKS = 300;
	public static final float NAI_TAINT_DETONATION_DAMAGE = 6.0f;
	public static final int NAI_TAINT_SLOWNESS_TICKS = 40;

	public enum ErosionOutcome {
		APPLIED,
		APPLIED_HALVED_BY_FREEZE,
		BLOCKED_BY_ICD,
		TAINT_STACKED,
		TAINT_DETONATED,
		IGNORED
	}

	private static final Map<UUID, Long> MELEE_ASSIMILATION_ICD_UNTIL_TICK = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> DOUBLE_RATE_UNTIL_TICK = new ConcurrentHashMap<>();
	private static final Map<UUID, Double> NATURAL_TICK_FRACTION = new ConcurrentHashMap<>();
	private static final Identifier GEM_SET_MAX_HEALTH_MODIFIER_ID = Nailoong.id("nailoong_gem_set_max_health");
	private static final double GEM_SET_MAX_HEALTH_BONUS = 10.0;

	public static final RegistryKey<DamageType> ASSIMILATION_DAMAGE_TYPE = RegistryKey.of(
		RegistryKeys.DAMAGE_TYPE,
		Nailoong.id("nailoong_assimilation")
	);

	private static final EquipmentSlot[] ARMOR_SLOTS = {
		EquipmentSlot.HEAD,
		EquipmentSlot.CHEST,
		EquipmentSlot.LEGS,
		EquipmentSlot.FEET
	};

	private static final Identifier POISON_ID = idOf(StatusEffects.POISON);
	private static final Identifier NAUSEA_ID = idOf(StatusEffects.NAUSEA);
	private static final Identifier DARKNESS_ID = idOf(StatusEffects.DARKNESS);
	private static final Identifier WEAKNESS_ID = idOf(StatusEffects.WEAKNESS);
	private static final Identifier HUNGER_ID = idOf(StatusEffects.HUNGER);

	// 7 选 1 不重复负面池（已移除发光 GLOWING；按目标层数三档门控）
	private static final List<Identifier> CURSE_POOL = List.of(
		idOf(StatusEffects.SLOWNESS),
		idOf(StatusEffects.MINING_FATIGUE),
		WEAKNESS_ID,
		HUNGER_ID,
		NAUSEA_ID,
		DARKNESS_ID,
		POISON_ID
	);

	private static boolean isCurseAllowedAtStage(Identifier curseId, int stage) {
		if (stage <= 1) {
			return !curseId.equals(DARKNESS_ID) && !curseId.equals(NAUSEA_ID) && !curseId.equals(WEAKNESS_ID);
		}
		if (stage == 2) {
			return !curseId.equals(WEAKNESS_ID);
		}
		return true;
	}

	private static List<Identifier> getCurseCandidatesForStage(List<Identifier> existingStack, int targetStage) {
		List<Identifier> available = new ArrayList<>();
		for (Identifier candidate : CURSE_POOL) {
			if (!existingStack.contains(candidate) && isCurseAllowedAtStage(candidate, targetStage)) {
				available.add(candidate);
			}
		}
		if (available.isEmpty()) {
			for (Identifier candidate : CURSE_POOL) {
				if (!existingStack.contains(candidate)) {
					available.add(candidate);
				}
			}
		}
		return available;
	}

	private static Identifier idOf(RegistryEntry<StatusEffect> entry) {
		return entry.getKey().orElseThrow().getValue();
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
				tickPlayer(player);
			}
		});

		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
			ServerPlayerEntity player = handler.getPlayer();
			UUID uuid = player.getUuid();
			removeGemArmorMaxHealth(player);
			MELEE_ASSIMILATION_ICD_UNTIL_TICK.remove(uuid);
			DOUBLE_RATE_UNTIL_TICK.remove(uuid);
			NATURAL_TICK_FRACTION.remove(uuid);
		});

		ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, origin, destination) ->
			syncGemArmorMaxHealth(player)
		);

		ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
			MELEE_ASSIMILATION_ICD_UNTIL_TICK.clear();
			DOUBLE_RATE_UNTIL_TICK.clear();
			NATURAL_TICK_FRACTION.clear();
		});

		ServerPlayerEvents.COPY_FROM.register((oldPlayer, newPlayer, alive) -> {
			AssimilationData oldData = oldPlayer.getAttachedOrCreate(ModAttachments.ASSIMILATION_DATA);
			if (!alive && oldData.assimilatedDeath()) {
				newPlayer.setAttached(ModAttachments.ASSIMILATION_DATA, AssimilationData.EMPTY);
				MELEE_ASSIMILATION_ICD_UNTIL_TICK.remove(oldPlayer.getUuid());
				DOUBLE_RATE_UNTIL_TICK.remove(oldPlayer.getUuid());
				NATURAL_TICK_FRACTION.remove(oldPlayer.getUuid());
			} else {
				newPlayer.setAttached(ModAttachments.ASSIMILATION_DATA, oldData.withAssimilatedDeath(false));
			}

			boolean keepInventory = oldPlayer.getServerWorld().getGameRules().getBoolean(GameRules.KEEP_INVENTORY);
			if (!alive && !keepInventory && !oldData.assimilatedDeath() && isWearingFullGemArmor(oldPlayer)) {
				for (EquipmentSlot slot : ARMOR_SLOTS) {
					ItemStack stack = oldPlayer.getEquippedStack(slot);
					if (!stack.isEmpty()) {
						newPlayer.equipStack(slot, stack.copy());
						oldPlayer.equipStack(slot, ItemStack.EMPTY);
					}
				}
			}
		});

		ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
			syncGemArmorMaxHealth(newPlayer);
			if (!alive && isWearingFullGemArmor(newPlayer)) {
				newPlayer.setHealth(newPlayer.getMaxHealth());
			}
		});
	}

	public static boolean canAdvanceAssimilation(ServerPlayerEntity player) {
		return player != null
			&& player.isAlive()
			&& !player.isDead()
			&& !player.isCreative()
			&& !player.isSpectator()
			&& isWearingFullGemArmor(player);
	}

	public static boolean shouldKeepGemArmorOnDeath(ServerPlayerEntity player) {
		if (player == null || !isWearingFullGemArmor(player)) {
			return false;
		}
		AssimilationData data = player.getAttachedOrCreate(ModAttachments.ASSIMILATION_DATA);
		return !data.assimilatedDeath();
	}

	public static boolean isWearingFullGemArmor(PlayerEntity player) {
		if (player == null) {
			return false;
		}
		return player.getEquippedStack(EquipmentSlot.HEAD).isOf(ModItems.NAILOONG_GEM_HELMET)
			&& player.getEquippedStack(EquipmentSlot.CHEST).isOf(ModItems.NAILOONG_GEM_CHESTPLATE)
			&& player.getEquippedStack(EquipmentSlot.LEGS).isOf(ModItems.NAILOONG_GEM_LEGGINGS)
			&& player.getEquippedStack(EquipmentSlot.FEET).isOf(ModItems.NAILOONG_GEM_BOOTS);
	}

	public static boolean isGemArmorItem(ItemStack stack) {
		Item item = stack.getItem();
		return item == ModItems.NAILOONG_GEM_HELMET
			|| item == ModItems.NAILOONG_GEM_CHESTPLATE
			|| item == ModItems.NAILOONG_GEM_LEGGINGS
			|| item == ModItems.NAILOONG_GEM_BOOTS;
	}

	public static boolean isGemToolItem(ItemStack stack) {
		Item item = stack.getItem();
		return item == ModItems.NAILOONG_GEM_SWORD
			|| item == ModItems.NAILOONG_GEM_PICKAXE
			|| item == ModItems.NAILOONG_GEM_AXE
			|| item == ModItems.NAILOONG_GEM_SHOVEL
			|| item == ModItems.NAILOONG_GEM_HOE;
	}

	private static void tickPlayer(ServerPlayerEntity player) {
		if (!player.isAlive() || player.isDead()) {
			return;
		}

		// 无论创造/旁观/生存，均精确同步二阶宝石甲 +10.0 最大生命值修饰符，防止脱甲残留
		syncGemArmorMaxHealth(player);

		// 创造/旁观状态下暂停倒计时、冻结消耗与诅咒补回，仅同步状态栏显示
		if (player.isCreative() || player.isSpectator()) {
			syncReturnToMasterEffect(player, false);
			return;
		}

		AssimilationData data = player.getAttachedOrCreate(ModAttachments.ASSIMILATION_DATA);
		boolean frozen = data.freezeTicks() > 0;
		boolean overloadLocked = AccessoryManager.isOverloadActive(player) || SigmaArenaManager.isPlayerInCutscene(player);
		if (frozen) {
			player.setAttached(ModAttachments.ASSIMILATION_DATA, data.withFreezeTicks(data.freezeTicks() - 1));
		}

		if (isWearingFullGemArmor(player)) {
			activateGemArmorSet(player);
			applySetBuffsAndResonance(player);
			if (!frozen && !overloadLocked) {
				double rate = isDoubleAssimilationRateActive(player) ? 2.0 : 1.0;
				if (NaiDogEntity.hasAwakenedDampingDogNearby(player)) {
					rate *= 0.85;
				}
				double acc = NATURAL_TICK_FRACTION.getOrDefault(player.getUuid(), 0.0) + rate;
				int step = (int) Math.floor(acc);
				NATURAL_TICK_FRACTION.put(player.getUuid(), acc - step);
				if (step > 0) {
					advanceAssimilationTicks(player, step);
				}
			}
		}

		// 诅咒栈维持、抗牛奶与状态栏同步独立于是否穿戴套装（生存/冒险模式存活即维持）
		if (player.isAlive() && !player.isDead()) {
			maintainCurseStack(player);
			syncReturnToMasterEffect(player, false);
		}
	}

	private static void activateGemArmorSet(ServerPlayerEntity player) {
		Optional<RegistryEntry.Reference<Enchantment>> bindingCurseOpt = player.getServerWorld()
			.getRegistryManager()
			.getOptional(RegistryKeys.ENCHANTMENT)
			.flatMap(registry -> registry.getEntry(Enchantments.BINDING_CURSE));

		for (EquipmentSlot slot : ARMOR_SLOTS) {
			ItemStack armorStack = player.getEquippedStack(slot);
			if (armorStack.isEmpty()) {
				continue;
			}
			if (!armorStack.contains(DataComponentTypes.UNBREAKABLE)) {
				armorStack.set(DataComponentTypes.UNBREAKABLE, new UnbreakableComponent(true));
			}
			bindingCurseOpt.ifPresent(bindingCurse -> {
				if (EnchantmentHelper.getLevel(bindingCurse, armorStack) <= 0) {
					EnchantmentHelper.apply(armorStack, builder -> builder.set(bindingCurse, 1));
				}
			});
		}
	}

	private static void applySetBuffsAndResonance(ServerPlayerEntity player) {
		// 夜视刷新时长 >= 320 ticks 防 10 秒闪烁
		ensureEffect(player, StatusEffects.NIGHT_VISION, 360, 0, 320, true, false);
		ensureEffect(player, StatusEffects.RESISTANCE, 60, 0, 40, true, false);
		ensureEffect(player, StatusEffects.FIRE_RESISTANCE, 60, 0, 40, true, false);
		ensureEffect(player, StatusEffects.SPEED, 60, 0, 40, true, false);

		// 生命恢复 I：原版每 50 ticks (duration % 50 == 0) 跳血，严禁每 tick 硬刷新；不覆盖黄桃等高阶恢复
		StatusEffectInstance regen = player.getStatusEffect(StatusEffects.REGENERATION);
		if (regen == null || (regen.getAmplifier() == 0 && regen.getDuration() <= 49)) {
			player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 249, 0, true, false, true));
		}

		Item held = player.getMainHandStack().getItem();
		if (held == ModItems.NAILOONG_GEM_SWORD) {
			ensureEffect(player, StatusEffects.STRENGTH, 40, 0, 25, true, false);
		} else if (held == ModItems.NAILOONG_GEM_PICKAXE
			|| held == ModItems.NAILOONG_GEM_AXE
			|| held == ModItems.NAILOONG_GEM_SHOVEL) {
			ensureEffect(player, StatusEffects.HASTE, 40, 0, 25, true, false);
		} else if (held == ModItems.NAILOONG_GEM_HOE) {
			ensureEffect(player, StatusEffects.SATURATION, 25, 0, 5, true, false);
		}
	}

	private static void maintainCurseStack(ServerPlayerEntity player) {
		AssimilationData data = player.getAttachedOrCreate(ModAttachments.ASSIMILATION_DATA);
		List<Identifier> stack = data.curseStack();
		if (stack.isEmpty()) {
			return;
		}
		for (Identifier id : stack) {
			RegistryEntry<StatusEffect> effectEntry = Registries.STATUS_EFFECT.getEntry(id).orElse(null);
			if (effectEntry == null) {
				continue;
			}
			int amplifier = id.equals(HUNGER_ID) ? 1 : 0;
			int duration;
			int renewThreshold;
			if (id.equals(POISON_ID)) {
				duration = 200;
				renewThreshold = 24;
			} else if (id.equals(NAUSEA_ID) || id.equals(DARKNESS_ID)) {
				duration = 260;
				renewThreshold = 100;
			} else {
				duration = 120;
				renewThreshold = 40;
			}
			ensureEffect(player, effectEntry, duration, amplifier, renewThreshold, false, true);
		}
	}

	private static void syncGemArmorMaxHealth(ServerPlayerEntity player) {
		EntityAttributeInstance maxHealth = player.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH);
		if (maxHealth == null) {
			return;
		}
		if (isWearingFullGemArmor(player)) {
			if (maxHealth.getModifier(GEM_SET_MAX_HEALTH_MODIFIER_ID) == null) {
				maxHealth.addTemporaryModifier(new EntityAttributeModifier(
					GEM_SET_MAX_HEALTH_MODIFIER_ID,
					GEM_SET_MAX_HEALTH_BONUS,
					EntityAttributeModifier.Operation.ADD_VALUE
				));
			}
		} else {
			removeGemArmorMaxHealth(player);
		}
	}

	private static void removeGemArmorMaxHealth(ServerPlayerEntity player) {
		EntityAttributeInstance maxHealth = player.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH);
		if (maxHealth == null) {
			return;
		}
		if (maxHealth.getModifier(GEM_SET_MAX_HEALTH_MODIFIER_ID) != null) {
			maxHealth.removeModifier(GEM_SET_MAX_HEALTH_MODIFIER_ID);
		}
		if (player.getHealth() > player.getMaxHealth()) {
			player.setHealth(player.getMaxHealth());
		}
	}

	private static void ensureEffect(
		ServerPlayerEntity player,
		RegistryEntry<StatusEffect> effect,
		int duration,
		int amplifier,
		int renewThreshold,
		boolean ambient,
		boolean showParticles
	) {
		StatusEffectInstance existing = player.getStatusEffect(effect);
		if (existing == null || existing.getAmplifier() < amplifier || existing.getDuration() <= renewThreshold) {
			player.addStatusEffect(new StatusEffectInstance(effect, duration, amplifier, ambient, showParticles, true));
		}
	}

	public static AssimilationData advanceAssimilationTicks(ServerPlayerEntity player, int ticksToAdd) {
		AssimilationData data = player.getAttachedOrCreate(ModAttachments.ASSIMILATION_DATA);
		if (ticksToAdd <= 0 || !canAdvanceAssimilation(player)) {
			return data;
		}

		int newTicks = data.assimilationTicks() + ticksToAdd;
		int targetCurses = Math.min(newTicks / TICKS_PER_STAGE, MAX_CURSE_STACK);
		List<Identifier> nextStack = new ArrayList<>(data.curseStack());

		int pushedStage = 0;
		while (nextStack.size() < targetCurses) {
			int nextStage = nextStack.size() + 1;
			List<Identifier> available = getCurseCandidatesForStage(nextStack, nextStage);
			if (available.isEmpty()) {
				break;
			}
			Identifier picked = available.get(player.getRandom().nextInt(available.size()));
			nextStack.add(picked);
			pushedStage = nextStack.size();
		}

		AssimilationData updated = new AssimilationData(newTicks, nextStack, data.assimilatedDeath(), data.freezeTicks());
		player.setAttached(ModAttachments.ASSIMILATION_DATA, updated);

		boolean shouldExecute = newTicks >= EXECUTION_TICKS
			&& canAdvanceAssimilation(player)
			&& !AccessoryManager.isOverloadActive(player);
		if (pushedStage > 0 && !shouldExecute) {
			player.sendMessage(Text.translatable("message.nailoong.assimilation.stage_" + pushedStage), true);
		}

		if (shouldExecute) {
			executeAssimilationDeath(player);
			return player.getAttachedOrCreate(ModAttachments.ASSIMILATION_DATA);
		}
		if (ticksToAdd > 2 || pushedStage > 0) {
			syncReturnToMasterEffect(player, true);
		}
		return updated;
	}

	/**
	 * 强制增加同化进度（无视三阶药剂冻结减半、无视普攻 ICD 与脱甲限制），供「借命过载」反噬结算使用。
	 */
	public static AssimilationData addAssimilationTicksBypassFreeze(ServerPlayerEntity player, int ticksToAdd) {
		if (player == null) {
			return AssimilationData.EMPTY;
		}
		AssimilationData data = player.getAttachedOrCreate(ModAttachments.ASSIMILATION_DATA);
		if (ticksToAdd <= 0 || !player.isAlive() || player.isDead() || player.isCreative() || player.isSpectator()) {
			return data;
		}

		int newTicks = data.assimilationTicks() + ticksToAdd;
		int targetCurses = Math.min(newTicks / TICKS_PER_STAGE, MAX_CURSE_STACK);
		List<Identifier> nextStack = new ArrayList<>(data.curseStack());

		int pushedStage = 0;
		while (nextStack.size() < targetCurses) {
			int nextStage = nextStack.size() + 1;
			List<Identifier> available = getCurseCandidatesForStage(nextStack, nextStage);
			if (available.isEmpty()) {
				break;
			}
			Identifier picked = available.get(player.getRandom().nextInt(available.size()));
			nextStack.add(picked);
			pushedStage = nextStack.size();
		}

		AssimilationData updated = new AssimilationData(newTicks, nextStack, data.assimilatedDeath(), data.freezeTicks());
		player.setAttached(ModAttachments.ASSIMILATION_DATA, updated);

		boolean shouldExecute = newTicks >= EXECUTION_TICKS;
		if (pushedStage > 0 && !shouldExecute) {
			player.sendMessage(Text.translatable("message.nailoong.assimilation.stage_" + pushedStage), true);
		}

		if (shouldExecute) {
			executeAssimilationDeath(player);
			return player.getAttachedOrCreate(ModAttachments.ASSIMILATION_DATA);
		}
		syncReturnToMasterEffect(player, true);
		return updated;
	}

	public static int getAssimilationStage(ServerPlayerEntity player) {
		if (player == null) {
			return 0;
		}
		int ticks = player.getAttachedOrCreate(ModAttachments.ASSIMILATION_DATA).assimilationTicks();
		return Math.min(MAX_CURSE_STACK, ticks / TICKS_PER_STAGE);
	}

	/**
	 * 供减时道具及测试指令调用的 LIFO 诅咒栈回滚接口。
	 */
	public static AssimilationData reduceAssimilationTicks(ServerPlayerEntity player, int ticksToReduce) {
		AssimilationData data = player.getAttachedOrCreate(ModAttachments.ASSIMILATION_DATA);
		if (ticksToReduce <= 0) {
			return data;
		}

		int newTicks = Math.max(0, data.assimilationTicks() - ticksToReduce);
		int targetStackSize = Math.min(newTicks / TICKS_PER_STAGE, MAX_CURSE_STACK);
		List<Identifier> trimmed = new ArrayList<>(data.curseStack());

		while (trimmed.size() > targetStackSize) {
			Identifier popped = trimmed.remove(trimmed.size() - 1);
			Registries.STATUS_EFFECT.getEntry(popped).ifPresent(player::removeStatusEffect);
		}

		AssimilationData updated = data.withReduced(newTicks, trimmed);
		player.setAttached(ModAttachments.ASSIMILATION_DATA, updated);
		syncReturnToMasterEffect(player, true);
		return updated;
	}

	public static AssimilationData applyFreezeTicks(ServerPlayerEntity player, int ticks) {
		AssimilationData data = player.getAttachedOrCreate(ModAttachments.ASSIMILATION_DATA);
		if (player == null || ticks <= 0) {
			return data;
		}
		int newFreeze = Math.max(data.freezeTicks(), ticks);
		AssimilationData updated = data.withFreezeTicks(newFreeze);
		player.setAttached(ModAttachments.ASSIMILATION_DATA, updated);
		syncReturnToMasterEffect(player, true);
		return updated;
	}

	public static AssimilationData setFreezeTicks(ServerPlayerEntity player, int ticks) {
		AssimilationData data = player.getAttachedOrCreate(ModAttachments.ASSIMILATION_DATA);
		if (player == null) {
			return data;
		}
		AssimilationData updated = data.withFreezeTicks(Math.max(0, ticks));
		player.setAttached(ModAttachments.ASSIMILATION_DATA, updated);
		syncReturnToMasterEffect(player, true);
		return updated;
	}

	public static void applyDoubleAssimilationRate(ServerPlayerEntity player, int durationTicks) {
		if (player == null || player.getServer() == null || durationTicks <= 0) {
			return;
		}
		long targetTick = (long) player.getServer().getTicks() + durationTicks;
		DOUBLE_RATE_UNTIL_TICK.merge(player.getUuid(), targetTick, Math::max);
	}

	public static boolean isDoubleAssimilationRateActive(ServerPlayerEntity player) {
		if (player == null || player.getServer() == null) {
			return false;
		}
		Long untilTick = DOUBLE_RATE_UNTIL_TICK.get(player.getUuid());
		if (untilTick == null) {
			return false;
		}
		if (player.getServer().getTicks() < untilTick) {
			return true;
		}
		DOUBLE_RATE_UNTIL_TICK.remove(player.getUuid(), untilTick);
		return false;
	}

	public static int getRemainingMeleeIcdTicks(ServerPlayerEntity player) {
		if (player == null || player.getServer() == null) {
			return 0;
		}
		long untilTick = MELEE_ASSIMILATION_ICD_UNTIL_TICK.getOrDefault(player.getUuid(), 0L);
		long remaining = untilTick - player.getServer().getTicks();
		return remaining > 0L ? (int) remaining : 0;
	}

	public static ErosionOutcome addAssimilationTicks(ServerPlayerEntity player, int ticks, boolean applyMeleeIcd) {
		return addAssimilationTicks(player, ticks, applyMeleeIcd, null);
	}

	public static ErosionOutcome addAssimilationTicks(
		ServerPlayerEntity player,
		int ticks,
		boolean applyMeleeIcd,
		@Nullable Entity attacker
	) {
		if (player == null || !player.isAlive() || player.isDead() || player.isCreative() || player.isSpectator() || ticks <= 0) {
			return ErosionOutcome.IGNORED;
		}

		if (applyMeleeIcd && player.getServer() != null) {
			long nowTick = player.getServer().getTicks();
			long untilTick = MELEE_ASSIMILATION_ICD_UNTIL_TICK.getOrDefault(player.getUuid(), 0L);
			if (nowTick < untilTick) {
				return ErosionOutcome.BLOCKED_BY_ICD;
			}
			MELEE_ASSIMILATION_ICD_UNTIL_TICK.put(player.getUuid(), nowTick + MELEE_ICD_TICKS);
		}

		if (isWearingFullGemArmor(player)) {
			AssimilationData data = player.getAttachedOrCreate(ModAttachments.ASSIMILATION_DATA);
			boolean frozen = data.freezeTicks() > 0;
			int effectiveTicks = frozen ? Math.max(1, ticks / 2) : ticks;
			if (NaiDogEntity.hasAwakenedDampingDogNearby(player)) {
				effectiveTicks = Math.max(1, Math.round(effectiveTicks * 0.85f));
			}
			advanceAssimilationTicks(player, effectiveTicks);
			if (player.isAlive() && !player.isDead()) {
				syncReturnToMasterEffect(player, true);
			}
			return frozen ? ErosionOutcome.APPLIED_HALVED_BY_FREEZE : ErosionOutcome.APPLIED;
		}

		// 未穿齐二阶宝石甲防逃课机制：「奶气侵染」15秒叠层，满3层引爆
		StatusEffectInstance existingTaint = player.getStatusEffect(ModStatusEffects.NAI_TAINT);
		if (existingTaint == null) {
			player.addStatusEffect(new StatusEffectInstance(
				ModStatusEffects.NAI_TAINT,
				NAI_TAINT_DURATION_TICKS,
				0,
				false,
				true,
				true
			));
			return ErosionOutcome.TAINT_STACKED;
		}
		if (existingTaint.getAmplifier() == 0) {
			player.addStatusEffect(new StatusEffectInstance(
				ModStatusEffects.NAI_TAINT,
				NAI_TAINT_DURATION_TICKS,
				1,
				false,
				true,
				true
			));
			return ErosionOutcome.TAINT_STACKED;
		}

		player.removeStatusEffect(ModStatusEffects.NAI_TAINT);
		player.damage(player.getDamageSources().magic(), NAI_TAINT_DETONATION_DAMAGE);
		if (player.isAlive() && !player.isDead()) {
			player.addStatusEffect(new StatusEffectInstance(
				StatusEffects.SLOWNESS,
				NAI_TAINT_SLOWNESS_TICKS,
				1,
				false,
				true,
				true
			));
		}
		player.getServerWorld().playSound(
			null,
			player.getX(),
			player.getY(),
			player.getZ(),
			ModSounds.WOW,
			SoundCategory.PLAYERS,
			1.0f,
			0.75f
		);
		player.sendMessage(Text.translatable("message.nailoong.nai_taint.detonate"), true);
		return ErosionOutcome.TAINT_DETONATED;
	}

	public static void syncReturnToMasterEffect(ServerPlayerEntity player, boolean forceSync) {
		if (player == null || !player.isAlive() || player.isDead()) {
			return;
		}
		AssimilationData data = player.getAttachedOrCreate(ModAttachments.ASSIMILATION_DATA);
		boolean shouldDisplay = isWearingFullGemArmor(player) || data.assimilationTicks() > 0;
		StatusEffectInstance existing = player.getStatusEffect(ModStatusEffects.RETURN_TO_MASTER);

		if (!shouldDisplay) {
			if (existing != null) {
				player.removeStatusEffect(ModStatusEffects.RETURN_TO_MASTER);
			}
			return;
		}

		int targetAmplifier = Math.min(data.assimilationTicks() / TICKS_PER_STAGE, MAX_CURSE_STACK);
		int targetDuration = Math.max(1, EXECUTION_TICKS - data.assimilationTicks());
		boolean needsRefresh = existing == null
			|| existing.getAmplifier() != targetAmplifier
			|| (forceSync ? existing.getDuration() != targetDuration : Math.abs(existing.getDuration() - targetDuration) > 25);

		if (needsRefresh) {
			if (existing != null) {
				player.removeStatusEffect(ModStatusEffects.RETURN_TO_MASTER);
			}
			player.addStatusEffect(new StatusEffectInstance(
				ModStatusEffects.RETURN_TO_MASTER,
				targetDuration,
				targetAmplifier,
				false,
				false,
				true
			));
		}
	}

	public static AssimilationData resetAssimilation(ServerPlayerEntity player) {
		AssimilationData data = player.getAttachedOrCreate(ModAttachments.ASSIMILATION_DATA);
		for (Identifier curseId : data.curseStack()) {
			Registries.STATUS_EFFECT.getEntry(curseId).ifPresent(player::removeStatusEffect);
		}
		player.removeStatusEffect(ModStatusEffects.NAI_TAINT);
		MELEE_ASSIMILATION_ICD_UNTIL_TICK.remove(player.getUuid());
		DOUBLE_RATE_UNTIL_TICK.remove(player.getUuid());
		NATURAL_TICK_FRACTION.remove(player.getUuid());
		player.setAttached(ModAttachments.ASSIMILATION_DATA, AssimilationData.EMPTY);
		syncReturnToMasterEffect(player, true);
		return AssimilationData.EMPTY;
	}

	private static void executeAssimilationDeath(ServerPlayerEntity player) {
		ServerWorld world = player.getServerWorld();
		world.playSound(
			null,
			player.getX(),
			player.getY(),
			player.getZ(),
			ModSounds.NAI_BLOCK_MINING,
			SoundCategory.PLAYERS,
			1.0f,
			1.0f
		);
		player.sendMessage(Text.translatable("message.nailoong.assimilation.stage_5"), true);

		AssimilationData current = player.getAttachedOrCreate(ModAttachments.ASSIMILATION_DATA);
		player.setAttached(ModAttachments.ASSIMILATION_DATA, current.withAssimilatedDeath(true));
		MELEE_ASSIMILATION_ICD_UNTIL_TICK.remove(player.getUuid());
		DOUBLE_RATE_UNTIL_TICK.remove(player.getUuid());
		NATURAL_TICK_FRACTION.remove(player.getUuid());
		player.removeStatusEffect(ModStatusEffects.RETURN_TO_MASTER);
		player.removeStatusEffect(ModStatusEffects.NAI_TAINT);

		boolean keepInventory = world.getGameRules().getBoolean(GameRules.KEEP_INVENTORY);
		for (EquipmentSlot slot : ARMOR_SLOTS) {
			ItemStack stack = player.getEquippedStack(slot);
			if (stack.isEmpty() || !isGemArmorItem(stack)) {
				continue;
			}
			EnchantmentHelper.apply(
				stack,
				builder -> builder.remove(entry -> entry.matchesKey(Enchantments.BINDING_CURSE))
			);
			// 若开启死亡不掉落，把已剥离诅咒的盔甲退回背包/掉落脚下，防复活第 1 tick 重绑死循环
			if (keepInventory) {
				ItemStack unequipped = stack.copy();
				player.equipStack(slot, ItemStack.EMPTY);
				if (!player.getInventory().insertStack(unequipped)) {
					player.dropItem(unequipped, false);
				}
			}
		}

		Vec3d deathPos = player.getPos();
		float deathYaw = player.getYaw();
		player.damage(player.getDamageSources().create(ASSIMILATION_DAMAGE_TYPE), Float.MAX_VALUE);

		NaiWaEntity spawnedNaiWa = ModEntities.NAI_WA.create(world);
		if (spawnedNaiWa != null) {
			spawnedNaiWa.refreshPositionAndAngles(deathPos.x, deathPos.y, deathPos.z, deathYaw, 0.0f);
			spawnedNaiWa.initialize(
				world,
				world.getLocalDifficulty(BlockPos.ofFloored(deathPos)),
				SpawnReason.EVENT,
				null
			);
			world.spawnEntity(spawnedNaiWa);
			world.spawnParticles(
				new DustParticleEffect(new Vector3f(1.0f, 0.82f, 0.18f), 1.6f),
				deathPos.x,
				deathPos.y + 1.0,
				deathPos.z,
				36,
				0.6,
				0.8,
				0.6,
				0.08
			);
			world.spawnParticles(ParticleTypes.WAX_ON, deathPos.x, deathPos.y + 1.0, deathPos.z, 20, 0.5, 0.7, 0.5, 0.1);
		}
	}
}
