package com.yuqixiaodong.nailong.screen;

import com.yuqixiaodong.nailong.accessory.AccessoryManager;
import com.yuqixiaodong.nailong.item.NailoongAccessoryItem;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.server.network.ServerPlayerEntity;

/**
 * 轻量 1 格专属饰品面板 ScreenHandler（按 V 键打开，用于自由穿脱/查看饰品）。
 */
public class AccessoryScreenHandler extends ScreenHandler {
	public static final int ACCESSORY_SLOT_X = 80;
	public static final int ACCESSORY_SLOT_Y = 18;
	public static final int INV_X = 8;
	public static final int INV_Y = 84;
	public static final int HOTBAR_Y = 142;

	private final Inventory accessoryInventory;

	public AccessoryScreenHandler(int syncId, PlayerInventory playerInventory) {
		super(ModScreenHandlers.ACCESSORY, syncId);
		this.accessoryInventory = createBackingInventory(playerInventory.player);

		// Slot 0: Built-in accessory slot
		this.addSlot(new Slot(this.accessoryInventory, 0, ACCESSORY_SLOT_X, ACCESSORY_SLOT_Y) {
			@Override
			public boolean canInsert(ItemStack stack) {
				return stack.getItem() instanceof NailoongAccessoryItem;
			}

			@Override
			public int getMaxItemCount() {
				return 1;
			}
		});

		// Slots 1..27: Player main inventory
		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 9; col++) {
				this.addSlot(new Slot(playerInventory, col + row * 9 + 9, INV_X + col * 18, INV_Y + row * 18));
			}
		}

		// Slots 28..36: Player hotbar
		for (int col = 0; col < 9; col++) {
			this.addSlot(new Slot(playerInventory, col, INV_X + col * 18, HOTBAR_Y));
		}
	}

	private static Inventory createBackingInventory(PlayerEntity player) {
		if (!(player instanceof ServerPlayerEntity serverPlayer)) {
			return new SimpleInventory(1);
		}
		return new Inventory() {
			@Override
			public int size() {
				return 1;
			}

			@Override
			public boolean isEmpty() {
				return AccessoryManager.getEquippedAccessory(serverPlayer).isEmpty();
			}

			@Override
			public ItemStack getStack(int slot) {
				return slot == 0 ? AccessoryManager.getEquippedAccessory(serverPlayer) : ItemStack.EMPTY;
			}

			@Override
			public ItemStack removeStack(int slot, int amount) {
				if (slot != 0 || amount <= 0) {
					return ItemStack.EMPTY;
				}
				ItemStack current = AccessoryManager.getEquippedAccessory(serverPlayer);
				if (current.isEmpty()) {
					return ItemStack.EMPTY;
				}
				ItemStack removed = current.copy();
				AccessoryManager.setAccessorySlot(serverPlayer, 0, ItemStack.EMPTY);
				return removed;
			}

			@Override
			public ItemStack removeStack(int slot) {
				return removeStack(slot, 1);
			}

			@Override
			public void setStack(int slot, ItemStack stack) {
				if (slot == 0) {
					AccessoryManager.setAccessorySlot(serverPlayer, 0, stack);
				}
			}

			@Override
			public void markDirty() {
			}

			@Override
			public boolean canPlayerUse(PlayerEntity p) {
				return p == serverPlayer && serverPlayer.isAlive();
			}

			@Override
			public void clear() {
				AccessoryManager.setAccessorySlot(serverPlayer, 0, ItemStack.EMPTY);
			}

			@Override
			public int getMaxCountPerStack() {
				return 1;
			}
		};
	}

	@Override
	public ItemStack quickMove(PlayerEntity player, int slotIndex) {
		ItemStack result = ItemStack.EMPTY;
		Slot slot = this.slots.get(slotIndex);
		if (slot != null && slot.hasStack()) {
			ItemStack stack = slot.getStack();
			result = stack.copy();
			if (slotIndex == 0) {
				if (!this.insertItem(stack, 1, 37, true)) {
					return ItemStack.EMPTY;
				}
			} else if (stack.getItem() instanceof NailoongAccessoryItem) {
				if (!this.insertItem(stack, 0, 1, false)) {
					return ItemStack.EMPTY;
				}
			} else if (slotIndex < 28) {
				if (!this.insertItem(stack, 28, 37, false)) {
					return ItemStack.EMPTY;
				}
			} else if (!this.insertItem(stack, 1, 28, false)) {
				return ItemStack.EMPTY;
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
		return player.isAlive() && !player.isSpectator();
	}
}
