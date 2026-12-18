package com.yuqixiaodong.nailong.trade;

import com.yuqixiaodong.nailong.block.ModBlocks;
import com.yuqixiaodong.nailong.item.ModItems;
import com.yuqixiaodong.nailong.trade.DounaiTradeOffer.OfferKind;
import net.minecraft.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Supplier;

/**
 * Fixed 5-level trade catalog and XP progression table for Dounai.
 */
public final class DounaiTradeOffers {
	public static final int MAX_LEVEL = 5;
	public static final int[] LEVEL_XP_THRESHOLDS = { 0, 60, 180, 380, 680 };

	private static final Supplier<ItemStack> EMPTY = () -> ItemStack.EMPTY;

	public static final List<DounaiTradeOffer> OFFERS = List.of(
		// Lv.1 Novice
		new DounaiTradeOffer(
			0, 1, OfferKind.NORMAL,
			() -> new ItemStack(ModItems.RAW_NAILOONG_EGG, 8),
			EMPTY,
			() -> new ItemStack(ModItems.NAILOONG_EGG, 6),
			EMPTY,
			0, 10, null, null
		),
		new DounaiTradeOffer(
			1, 1, OfferKind.NORMAL,
			() -> new ItemStack(ModItems.NAILOONG_EGG, 8),
			EMPTY,
			() -> new ItemStack(ModItems.ANTI_ASSIMILATION_POTION_1, 1),
			EMPTY,
			50, 12, null, null
		),
		// Index 2: Disguised normal-looking offer that steals 1 Nai Block and plays DOUNAI_JOKE
		new DounaiTradeOffer(
			2, 1, OfferKind.FAKE_GAG,
			() -> new ItemStack(ModBlocks.NAILOONG_BLOCK, 1),
			EMPTY,
			() -> new ItemStack(ModBlocks.NAILOONG_CHUNKS, 1),
			EMPTY,
			0, 0, null, null
		),

		// Lv.2 Apprentice
		new DounaiTradeOffer(
			3, 2, OfferKind.NORMAL,
			() -> new ItemStack(ModItems.YELLOW_PEACH, 4),
			EMPTY,
			() -> new ItemStack(ModItems.NAILOONG_EGG, 12),
			EMPTY,
			0, 18, null, null
		),
		new DounaiTradeOffer(
			4, 2, OfferKind.NORMAL,
			() -> new ItemStack(ModItems.NAILOONG_EGG, 9),
			EMPTY,
			() -> new ItemStack(ModItems.YELLOW_PEACH, 1),
			EMPTY,
			45, 20, null, null
		),
		new DounaiTradeOffer(
			5, 2, OfferKind.NORMAL,
			() -> new ItemStack(ModBlocks.NAILOONG_BLOCK, 2),
			EMPTY,
			() -> new ItemStack(ModItems.DOUNAI_RAID_BREW, 1),
			EMPTY,
			45, 20, null, null
		),

		// Lv.3 Journeyman
		new DounaiTradeOffer(
			6, 3, OfferKind.NORMAL,
			() -> new ItemStack(ModBlocks.NAILOONG_BLOCK, 3),
			EMPTY,
			() -> new ItemStack(ModItems.ANTI_ASSIMILATION_POTION_2, 1),
			EMPTY,
			35, 32, null, null
		),
		new DounaiTradeOffer(
			7, 3, OfferKind.NORMAL,
			() -> new ItemStack(ModBlocks.NAILOONG_BLOCK, 4),
			EMPTY,
			() -> new ItemStack(ModItems.NAILOONG_GEM_SHARD, 1),
			EMPTY,
			30, 36, null, null
		),

		// Lv.4 Expert
		new DounaiTradeOffer(
			8, 4, OfferKind.NORMAL,
			() -> new ItemStack(ModItems.ANTI_ASSIMILATION_POTION_1, 4),
			EMPTY,
			() -> new ItemStack(ModBlocks.NAILOONG_BLOCK, 2),
			EMPTY,
			0, 48, null, null
		),
		new DounaiTradeOffer(
			9, 4, OfferKind.NORMAL,
			() -> new ItemStack(ModBlocks.NAILOONG_BLOCK, 16),
			() -> new ItemStack(ModItems.NAILOONG_GEM, 4),
			() -> new ItemStack(ModBlocks.NAI_DOG_EGG, 1),
			EMPTY,
			15, 60, null, null
		),

		// Lv.5 Master
		new DounaiTradeOffer(
			10, 5, OfferKind.NORMAL,
			() -> new ItemStack(ModBlocks.NAILOONG_BLOCK, 2),
			() -> new ItemStack(ModItems.NAILOONG_GEM, 1),
			() -> new ItemStack(ModItems.ANTI_ASSIMILATION_POTION_3, 1),
			EMPTY,
			20, 65, null, null
		),
		new DounaiTradeOffer(
			11, 5, OfferKind.NORMAL,
			() -> new ItemStack(ModBlocks.NAILOONG_BLOCK, 12),
			() -> new ItemStack(ModItems.NAILOONG_GEM, 4),
			() -> new ItemStack(ModItems.SIGMA_RUIN_MAP, 1),
			EMPTY,
			15, 80, null, null
		),
		new DounaiTradeOffer(
			12, 5, OfferKind.NORMAL,
			() -> new ItemStack(ModItems.CLUMPED_PROTEIN_POWDER, 3),
			() -> new ItemStack(ModBlocks.NAILOONG_CHUNKS, 1),
			() -> new ItemStack(ModItems.PROTEIN_POWDER, 1),
			EMPTY,
			15, 45, null, null
		)
	);

	private DounaiTradeOffers() {
	}

	@Nullable
	public static DounaiTradeOffer getOffer(int index) {
		if (index < 0 || index >= OFFERS.size()) {
			return null;
		}
		return OFFERS.get(index);
	}

	public static int getLevelForXp(int xp) {
		int clampedXp = Math.max(0, xp);
		int level = 1;
		for (int i = 0; i < LEVEL_XP_THRESHOLDS.length; i++) {
			if (clampedXp >= LEVEL_XP_THRESHOLDS[i]) {
				level = i + 1;
			}
		}
		return Math.min(MAX_LEVEL, level);
	}

	public static int getXpForLevel(int level) {
		int idx = Math.max(1, Math.min(MAX_LEVEL, level)) - 1;
		return LEVEL_XP_THRESHOLDS[idx];
	}

	public static int getNextLevelXp(int level) {
		if (level >= MAX_LEVEL) {
			return LEVEL_XP_THRESHOLDS[MAX_LEVEL - 1];
		}
		int idx = Math.max(1, level);
		return LEVEL_XP_THRESHOLDS[idx];
	}
}
