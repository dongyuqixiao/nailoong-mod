package com.yuqixiaodong.nailong.screen;

import com.yuqixiaodong.nailong.entity.DounaiEntity;
import com.yuqixiaodong.nailong.item.ModItems;
import com.yuqixiaodong.nailong.trade.DounaiTradeOffer;
import com.yuqixiaodong.nailong.trade.DounaiTradeOffers;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import org.jetbrains.annotations.Nullable;

/**
 * Screen handler for Dounai's fixed 5-level trade stall.
 * Syncs level, XP, and free-claim bitmask via DounaiScreenData + CustomPayload (no 16-bit PropertyDelegate).
 */
public class DounaiTradeScreenHandler extends ScreenHandler {
	public static final int INV_X = 108;
	public static final int INV_Y = 114;
	public static final int HOTBAR_Y = 172;
	private static final double MAX_INTERACT_DIST_SQ = 64.0;

	private final PlayerInventory playerInventory;
	@Nullable
	private final DounaiEntity dounai;

	private int dounaiLevel;
	private int dounaiXp;
	private int freeTradeMask;
	private int selectedOfferIndex = 0;
	private int lastFeedbackCode = 0;
	private int lastFeedbackTradeIndex = -1;
	private long feedbackNonce = 0L;

	public DounaiTradeScreenHandler(int syncId, PlayerInventory playerInventory, DounaiScreenData data) {
		this(syncId, playerInventory, resolveEntity(playerInventory, data.entityId()), data.level(), data.xp(), data.freeMask());
	}

	public DounaiTradeScreenHandler(
		int syncId,
		PlayerInventory playerInventory,
		@Nullable DounaiEntity dounai,
		int level,
		int xp,
		int freeMask
	) {
		super(ModScreenHandlers.DOUNAI_TRADE, syncId);
		this.playerInventory = playerInventory;
		this.dounai = dounai;
		this.dounaiLevel = Math.max(1, Math.min(DounaiTradeOffers.MAX_LEVEL, level));
		this.dounaiXp = Math.max(0, xp);
		this.freeTradeMask = freeMask;

		// 27 main inventory slots (indices 9..35 in PlayerInventory)
		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 9; col++) {
				this.addSlot(new Slot(playerInventory, col + row * 9 + 9, INV_X + col * 18, INV_Y + row * 18));
			}
		}

		// 9 hotbar slots (indices 0..8 in PlayerInventory)
		for (int col = 0; col < 9; col++) {
			this.addSlot(new Slot(playerInventory, col, INV_X + col * 18, HOTBAR_Y));
		}
	}

	@Nullable
	private static DounaiEntity resolveEntity(PlayerInventory inv, int entityId) {
		if (inv.player == null || inv.player.getWorld() == null) {
			return null;
		}
		Entity entity = inv.player.getWorld().getEntityById(entityId);
		return entity instanceof DounaiEntity dounaiEntity ? dounaiEntity : null;
	}

	@Override
	public ItemStack quickMove(PlayerEntity player, int slotIndex) {
		ItemStack result = ItemStack.EMPTY;
		Slot slot = this.slots.get(slotIndex);
		if (slot != null && slot.hasStack()) {
			ItemStack stack = slot.getStack();
			result = stack.copy();
			if (slotIndex < 27) {
				if (!this.insertItem(stack, 27, 36, false)) {
					return ItemStack.EMPTY;
				}
			} else if (slotIndex < 36) {
				if (!this.insertItem(stack, 0, 27, false)) {
					return ItemStack.EMPTY;
				}
			}
			if (stack.isEmpty()) {
				slot.setStack(ItemStack.EMPTY);
			} else {
				slot.markDirty();
			}
			if (stack.getCount() == result.getCount()) {
				return ItemStack.EMPTY;
			}
			slot.onTakeItem(player, stack);
		}
		return result;
	}

	@Override
	public boolean canUse(PlayerEntity player) {
		if (this.dounai == null || !this.dounai.isAlive() || this.dounai.isRemoved()) {
			return false;
		}
		if (!player.getWorld().isClient && this.dounai.getCustomer() != player) {
			return false;
		}
		return player.squaredDistanceTo(this.dounai) <= MAX_INTERACT_DIST_SQ;
	}

	@Override
	public void onClosed(PlayerEntity player) {
		super.onClosed(player);
		if (!player.getWorld().isClient && this.dounai != null && this.dounai.getCustomer() == player) {
			this.dounai.setCustomer(null);
		}
	}

	@Nullable
	public DounaiEntity getDounai() {
		return this.dounai;
	}

	public PlayerInventory getPlayerInventory() {
		return this.playerInventory;
	}

	public int getDounaiLevel() {
		return this.dounaiLevel;
	}

	public int getDounaiXp() {
		return this.dounaiXp;
	}

	public int getFreeTradeMask() {
		return this.freeTradeMask;
	}

	public int getSelectedOfferIndex() {
		return this.selectedOfferIndex;
	}

	public void setSelectedOfferIndex(int selectedOfferIndex) {
		if (selectedOfferIndex >= 0 && selectedOfferIndex < DounaiTradeOffers.OFFERS.size()) {
			this.selectedOfferIndex = selectedOfferIndex;
		}
	}

	public int getLastFeedbackCode() {
		return this.lastFeedbackCode;
	}

	public int getLastFeedbackTradeIndex() {
		return this.lastFeedbackTradeIndex;
	}

	public long getFeedbackNonce() {
		return this.feedbackNonce;
	}

	public void applySyncedState(int level, int xp, int freeMask, int feedbackCode, int tradeIndex) {
		this.dounaiLevel = Math.max(1, Math.min(DounaiTradeOffers.MAX_LEVEL, level));
		this.dounaiXp = Math.max(0, xp);
		this.freeTradeMask = freeMask;
		if (tradeIndex >= 0 && tradeIndex < DounaiTradeOffers.OFFERS.size()) {
			this.selectedOfferIndex = tradeIndex;
		}
		if (feedbackCode != 0) {
			this.lastFeedbackCode = feedbackCode;
			this.lastFeedbackTradeIndex = tradeIndex;
			this.feedbackNonce++;
		}
	}

	public boolean isOfferUnlocked(DounaiTradeOffer offer) {
		return this.dounaiLevel >= offer.unlockLevel();
	}

	public boolean isOfferFree(int index) {
		if (index < 0 || index >= 31) {
			return false;
		}
		return (this.freeTradeMask & (1 << index)) != 0;
	}

	public int countPlayerItem(Item item) {
		int total = 0;
		for (int i = 0; i < this.playerInventory.size(); i++) {
			ItemStack stack = this.playerInventory.getStack(i);
			if (!stack.isEmpty() && stack.isOf(item)) {
				total += stack.getCount();
			}
		}
		return total;
	}

	public boolean hasRequiredItems(DounaiTradeOffer offer) {
		ItemStack costA = offer.createCostA();
		if (!costA.isEmpty() && countPlayerItem(costA.getItem()) < costA.getCount()) {
			return false;
		}
		ItemStack costB = offer.createCostB();
		if (!costB.isEmpty() && countPlayerItem(costB.getItem()) < costB.getCount()) {
			return false;
		}
		return true;
	}

	public boolean canExecuteSelected(DounaiTradeOffer offer) {
		if (!isOfferUnlocked(offer) || offer.isComingSoon()) {
			return false;
		}
		if (offer.isFakeGag()) {
			ItemStack costA = offer.createCostA();
			return !costA.isEmpty() && countPlayerItem(costA.getItem()) >= 1;
		}
		return isOfferFree(offer.index()) || hasRequiredItems(offer);
	}

	public boolean canGambleSelected(DounaiTradeOffer offer) {
		if (!isOfferUnlocked(offer) || !offer.isGambleable() || isOfferFree(offer.index())) {
			return false;
		}
		return countPlayerItem(ModItems.LETS_GAMBLE) >= 1;
	}
}
