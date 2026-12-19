package com.yuqixiaodong.nailong.effect;

import com.yuqixiaodong.nailong.Nailoong;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;

public class ModStatusEffects {
	public static final RegistryEntry<StatusEffect> RETURN_TO_MASTER = register(
		"return_to_master",
		new SimpleStatusEffect(StatusEffectCategory.NEUTRAL, 0xFFD24D)
	);

	public static final RegistryEntry<StatusEffect> DOUNAI_RAID_OMEN = register(
		"dounai_raid_omen",
		new SimpleStatusEffect(StatusEffectCategory.NEUTRAL, 0xE8B931)
	);

	public static final RegistryEntry<StatusEffect> NAI_TAINT = register(
		"nai_taint",
		new SimpleStatusEffect(StatusEffectCategory.HARMFUL, 0xFFAA2B)
	);

	public static final RegistryEntry<StatusEffect> SIGMA_STUN = register(
		"sigma_stun",
		new SigmaStunStatusEffect(StatusEffectCategory.HARMFUL, 0xE6A817)
	);

	private static RegistryEntry<StatusEffect> register(String path, StatusEffect effect) {
		return Registry.registerReference(Registries.STATUS_EFFECT, Nailoong.id(path), effect);
	}

	public static void registerModStatusEffects() {
		Nailoong.LOGGER.info("Registering Mod Status Effects for " + Nailoong.MOD_ID);
	}

	private static class SimpleStatusEffect extends StatusEffect {
		protected SimpleStatusEffect(StatusEffectCategory category, int color) {
			super(category, color);
		}
	}
}
