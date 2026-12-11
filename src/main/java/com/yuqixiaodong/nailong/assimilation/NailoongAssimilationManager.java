package com.yuqixiaodong.nailong.assimilation;

import com.yuqixiaodong.nailong.Nailoong;
import com.yuqixiaodong.nailong.attachment.AssimilationData;
import com.yuqixiaodong.nailong.attachment.ModAttachments;
import com.yuqixiaodong.nailong.item.ModItems;
import com.yuqixiaodong.nailong.sound.ModSounds;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.UnbreakableComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.world.GameRules;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@SuppressWarnings("UnstableApiUsage")
public class NailoongAssimilationManager {
	public static final int TICKS_PER_STAGE = 6000;
	public static final int MAX_CURSE_STACK = 4;
	public static final int EXECUTION_TICKS = 30000;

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
	private static final Identifier HUNGER_ID = idOf(StatusEffects.HUNGER);

	// 8 选 1 不重复负面池
	private static final List<Identifier> CURSE_POOL = List.of(
		idOf(StatusEffects.SLOWNESS),
		idOf(StatusEffects.MINING_FATIGUE),
		idOf(StatusEffects.WEAKNESS),
		HUNGER_ID,
		NAUSEA_ID,
		DARKNESS_ID,
		idOf(StatusEffects.GLOWING),
		POISON_ID
	);

	private static Identifier idOf(RegistryEntry<StatusEffect> entry) {
		return entry.getKey().orElseThrow().getValue();
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
				tickPlayer(player);
			}
		});

		ServerPlayerEvents.COPY_FROM.register((oldPlayer, newPlayer, alive) -> {
			AssimilationData oldData = oldPlayer.getAttachedOrCreate(ModAttachments.ASSIMILATION_DATA);
			if (!alive && oldData.assimilatedDeath()) {
				newPlayer.setAttached(ModAttachments.ASSIMILATION_DATA, AssimilationData.EMPTY);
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
		// 创造/旁观/死亡状态下暂停倒计时、诅咒补回与同化处决
		if (!player.isAlive() || player.isDead() || player.isCreative() || player.isSpectator()) {
			return;
		}

		if (isWearingFullGemArmor(player)) {
			activateGemArmorSet(player);
			applySetBuffsAndResonance(player);
			advanceAssimilationTicks(player, 1);
		}

		// 诅咒栈维持与抗牛奶独立于是否穿戴套装（生存/冒险模式存活且栈非空即维持）
		if (player.isAlive() && !player.isDead()) {
			maintainCurseStack(player);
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
		ensureEffect(player, StatusEffects.RESISTANCE, 60, 1, 40, true, false);
		ensureEffect(player, StatusEffects.FIRE_RESISTANCE, 60, 0, 40, true, false);
		ensureEffect(player, StatusEffects.SPEED, 60, 0, 40, true, false);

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
			List<Identifier> available = new ArrayList<>();
			for (Identifier candidate : CURSE_POOL) {
				if (!nextStack.contains(candidate)) {
					available.add(candidate);
				}
			}
			if (available.isEmpty()) {
				break;
			}
			Identifier picked = available.get(player.getRandom().nextInt(available.size()));
			nextStack.add(picked);
			pushedStage = nextStack.size();
		}

		AssimilationData updated = new AssimilationData(newTicks, nextStack, data.assimilatedDeath());
		player.setAttached(ModAttachments.ASSIMILATION_DATA, updated);

		boolean shouldExecute = newTicks >= EXECUTION_TICKS && canAdvanceAssimilation(player);
		if (pushedStage > 0 && !shouldExecute) {
			player.sendMessage(Text.translatable("message.nailoong.assimilation.stage_" + pushedStage), true);
		}

		if (shouldExecute) {
			executeAssimilationDeath(player);
			return player.getAttachedOrCreate(ModAttachments.ASSIMILATION_DATA);
		}
		return updated;
	}

	/**
	 * 供后续减时道具及测试指令调用的 LIFO 诅咒栈回滚接口。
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
		return updated;
	}

	public static AssimilationData resetAssimilation(ServerPlayerEntity player) {
		AssimilationData data = player.getAttachedOrCreate(ModAttachments.ASSIMILATION_DATA);
		for (Identifier curseId : data.curseStack()) {
			Registries.STATUS_EFFECT.getEntry(curseId).ifPresent(player::removeStatusEffect);
		}
		player.setAttached(ModAttachments.ASSIMILATION_DATA, AssimilationData.EMPTY);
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

		player.damage(player.getDamageSources().create(ASSIMILATION_DAMAGE_TYPE), Float.MAX_VALUE);
	}
}
