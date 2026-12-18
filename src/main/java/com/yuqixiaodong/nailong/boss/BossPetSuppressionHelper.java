package com.yuqixiaodong.nailong.boss;

import com.yuqixiaodong.nailong.entity.NaiDogEntity;

/**
 * 全 Boss 通用跨阶破宠公式：依据 gap = bossTier - dogAwakeningTier 统一计算嘲讽、转阶段怒吼真伤、
 * 二阶段对宠伤害与治疗压制及黄桃吸收金心封锁规则。
 */
public final class BossPetSuppressionHelper {
	private BossPetSuppressionHelper() {
	}

	public static int getTierGap(int bossTier, int dogAwakeningTier) {
		return bossTier - dogAwakeningTier;
	}

	public static int getTierGap(NailoongTierBoss boss, NaiDogEntity dog) {
		return getTierGap(boss.getBossTier(), dog.getAwakeningTier());
	}

	/**
	 * 奶狗护主嘲讽对 Boss 的有效持续时间（ticks）。
	 */
	public static int getTauntDurationTicks(int bossTier, int dogAwakeningTier) {
		int gap = getTierGap(bossTier, dogAwakeningTier);
		if (gap >= 1) {
			return 60;
		}
		if (gap == 0) {
			return 80;
		}
		return 100;
	}

	public static int getTauntDurationTicks(NailoongTierBoss boss, NaiDogEntity dog) {
		return getTauntDurationTicks(boss.getBossTier(), dog.getAwakeningTier());
	}

	/**
	 * Boss 转阶段怒吼对战宠造成的无视护甲真伤比例（相对宠物最大生命值）。
	 */
	public static float getPhaseTransitionRoarTrueDamageRatio(int bossTier, int dogAwakeningTier) {
		int gap = getTierGap(bossTier, dogAwakeningTier);
		if (gap >= 1) {
			return 0.35f;
		}
		if (gap == 0) {
			return 0.16f;
		}
		return 0.0f;
	}

	public static float getPhaseTransitionRoarTrueDamageRatio(NailoongTierBoss boss, NaiDogEntity dog) {
		return getPhaseTransitionRoarTrueDamageRatio(boss.getBossTier(), dog.getAwakeningTier());
	}

	/**
	 * Boss 二阶段对宠伤害倍率。
	 */
	public static float getPhaseTwoPetDamageMultiplier(int bossTier, int dogAwakeningTier) {
		return getTierGap(bossTier, dogAwakeningTier) >= 1 ? 1.4f : 1.0f;
	}

	public static float getPhaseTwoPetDamageMultiplier(NailoongTierBoss boss, NaiDogEntity dog) {
		if (!boss.isSecondPhase()) {
			return 1.0f;
		}
		return getPhaseTwoPetDamageMultiplier(boss.getBossTier(), dog.getAwakeningTier());
	}

	/**
	 * Boss 二阶段对宠伤害是否无视护甲。
	 */
	public static boolean doesPhaseTwoIgnorePetArmor(int bossTier, int dogAwakeningTier) {
		return getTierGap(bossTier, dogAwakeningTier) >= 1;
	}

	public static boolean doesPhaseTwoIgnorePetArmor(NailoongTierBoss boss, NaiDogEntity dog) {
		return boss.isSecondPhase() && doesPhaseTwoIgnorePetArmor(boss.getBossTier(), dog.getAwakeningTier());
	}

	/**
	 * Boss 二阶段期间战宠所受治疗倍率（gap >= 1 为 -75%，gap == 0 为 -30%，gap < 0 为正常 1.0）。
	 */
	public static float getPhaseTwoPetHealMultiplier(int bossTier, int dogAwakeningTier) {
		int gap = getTierGap(bossTier, dogAwakeningTier);
		if (gap >= 1) {
			return 0.25f;
		}
		if (gap == 0) {
			return 0.70f;
		}
		return 1.0f;
	}

	public static float getPhaseTwoPetHealMultiplier(NailoongTierBoss boss, NaiDogEntity dog) {
		if (!boss.isSecondPhase()) {
			return 1.0f;
		}
		return getPhaseTwoPetHealMultiplier(boss.getBossTier(), dog.getAwakeningTier());
	}

	/**
	 * 是否禁止战宠通过黄桃获得伤害吸收（金心）护盾。
	 */
	public static boolean isYellowPeachAbsorptionBlocked(int bossTier, int dogAwakeningTier) {
		return getTierGap(bossTier, dogAwakeningTier) >= 0;
	}

	public static boolean isYellowPeachAbsorptionBlocked(NailoongTierBoss boss, NaiDogEntity dog) {
		return boss.isBossFightActive() && isYellowPeachAbsorptionBlocked(boss.getBossTier(), dog.getAwakeningTier());
	}
}
