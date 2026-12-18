package com.yuqixiaodong.nailong.client.screen;

import com.yuqixiaodong.nailong.accessory.AccessoryManager;
import com.yuqixiaodong.nailong.client.accessory.AccessoryClientState;
import com.yuqixiaodong.nailong.item.ModItems;
import com.yuqixiaodong.nailong.screen.AccessoryScreenHandler;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

/**
 * 仿原版 176×166 背包风格的「奶龙饰品页」：
 * 左侧实时玩家立绘 + 紧邻 1 格可用饰品槽（下方预留 2 格拓展位）+ 右侧状态面板 + 底部 36 格背包。
 */
public class AccessoryScreen extends HandledScreen<AccessoryScreenHandler> {
	private static final int GUI_WIDTH = 176;
	private static final int GUI_HEIGHT = 166;

	private AccessoryTabButton backToInventoryButton;

	public AccessoryScreen(AccessoryScreenHandler handler, PlayerInventory inventory, Text title) {
		super(handler, inventory, title);
		this.backgroundWidth = GUI_WIDTH;
		this.backgroundHeight = GUI_HEIGHT;
		this.titleX = 104;
		this.titleY = 10;
		this.playerInventoryTitleX = 8;
		this.playerInventoryTitleY = 72;
	}

	@Override
	protected void init() {
		super.init();
		this.backToInventoryButton = new AccessoryTabButton(
			this.x + AccessoryTabButton.OFFSET_X,
			this.y + AccessoryTabButton.OFFSET_Y,
			AccessoryTabButton.Mode.BACK_TO_INVENTORY,
			button -> returnToVanillaInventory()
		);
		this.addDrawableChild(this.backToInventoryButton);
	}

	private void returnToVanillaInventory() {
		if (this.client != null && this.client.player != null) {
			this.client.player.closeHandledScreen();
			this.client.setScreen(new InventoryScreen(this.client.player));
		}
	}

	@Override
	protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
		int gx = this.x;
		int gy = this.y;

		// Vanilla-style 176x166 outer panel
		context.fill(gx, gy, gx + GUI_WIDTH, gy + GUI_HEIGHT, 0xFFC6C6C6);
		context.drawBorder(gx, gy, GUI_WIDTH, GUI_HEIGHT, 0xFF373737);
		context.fill(gx + 1, gy + 1, gx + GUI_WIDTH - 1, gy + 2, 0xFFFFFFFF);
		context.fill(gx + 1, gy + 1, gx + 2, gy + GUI_HEIGHT - 1, 0xFFFFFFFF);
		context.fill(gx + 1, gy + GUI_HEIGHT - 2, gx + GUI_WIDTH - 1, gy + GUI_HEIGHT - 1, 0xFF555555);
		context.fill(gx + GUI_WIDTH - 2, gy + 1, gx + GUI_WIDTH - 1, gy + GUI_HEIGHT - 1, 0xFF555555);

		// Player 3D portrait box (matches vanilla InventoryScreen [26..75, 8..78])
		context.fill(gx + 26, gy + 8, gx + 75, gy + 78, 0xFF000000);
		context.drawBorder(gx + 25, gy + 7, 51, 72, 0xFF555555);
		if (this.client != null && this.client.player != null) {
			InventoryScreen.drawEntity(
				context,
				gx + 26,
				gy + 8,
				gx + 75,
				gy + 78,
				30,
				0.0625f,
				(float) mouseX,
				(float) mouseY,
				this.client.player
			);
		}

		// Active accessory slot (Slot 0) with golden border
		int slotX = gx + AccessoryScreenHandler.ACCESSORY_SLOT_X - 1;
		int slotY = gy + AccessoryScreenHandler.ACCESSORY_SLOT_Y - 1;
		context.drawBorder(slotX - 1, slotY - 1, 20, 20, 0xFFC98C18);
		drawSlotBox(context, slotX, slotY);

		// Reserved future accessory slots (clean dimmed outlines below Slot 0)
		drawReservedSlot(context, slotX, slotY + 20);
		drawReservedSlot(context, slotX, slotY + 40);

		// Right-side status card
		context.fill(gx + 101, gy + 8, gx + 169, gy + 78, 0xFFDAD3C3);
		context.drawBorder(gx + 101, gy + 8, 68, 70, 0xFF6B5D46);

		// Player 27 + 9 inventory slots (matches vanilla InventoryScreen positions)
		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 9; col++) {
				drawSlotBox(context, gx + AccessoryScreenHandler.INV_X + col * 18 - 1, gy + AccessoryScreenHandler.INV_Y + row * 18 - 1);
			}
		}
		for (int col = 0; col < 9; col++) {
			drawSlotBox(context, gx + AccessoryScreenHandler.INV_X + col * 18 - 1, gy + AccessoryScreenHandler.HOTBAR_Y - 1);
		}
	}

	@Override
	protected void drawForeground(DrawContext context, int mouseX, int mouseY) {
		context.drawText(this.textRenderer, this.title, this.titleX, this.titleY, 0xFF3E2D12, false);
		context.drawText(this.textRenderer, this.playerInventoryTitle, this.playerInventoryTitleX, this.playerInventoryTitleY, 0xFF404040, false);

		ItemStack slot0 = this.handler.getSlot(0).getStack();
		if (slot0.isOf(ModItems.PROTEIN_CRYSTAL)) {
			int stage = AccessoryClientState.getAssimilationStage();
			int dmgPct = Math.round(AccessoryManager.getPassiveDamageBonus(stage) * 100.0f);
			int spdPct = (int) Math.round(AccessoryManager.getPassiveAttackSpeedBonus(stage) * 100.0);

			context.drawText(
				this.textRenderer,
				Text.translatable("gui.nailoong.accessory.stage_line", stage),
				104,
				22,
				stage >= 3 ? 0xFFB06500 : 0xFF4A381D,
				false
			);
			context.drawText(
				this.textRenderer,
				Text.translatable("gui.nailoong.accessory.bonus_dmg", dmgPct),
				104,
				34,
				0xFF2E5C1B,
				false
			);
			context.drawText(
				this.textRenderer,
				Text.translatable("gui.nailoong.accessory.bonus_spd", spdPct),
				104,
				45,
				0xFF2E5C1B,
				false
			);

			Text overloadLine;
			int overloadColor;
			int overloadTicks = AccessoryClientState.getOverloadTicks();
			int cooldownTicks = AccessoryClientState.getOverloadCooldownTicks();
			if (overloadTicks > 0) {
				overloadLine = Text.translatable("gui.nailoong.accessory.overload_active", String.format("%.1f", overloadTicks / 20.0f));
				overloadColor = 0xFFB86B00;
			} else if (cooldownTicks > 0) {
				int sec = Math.max(1, (cooldownTicks + 19) / 20);
				overloadLine = Text.translatable("gui.nailoong.accessory.overload_cd", sec);
				overloadColor = 0xFF7D3418;
			} else if (stage >= 3) {
				overloadLine = Text.translatable("gui.nailoong.accessory.overload_ready");
				overloadColor = 0xFF9E5A00;
			} else {
				overloadLine = Text.translatable("gui.nailoong.accessory.overload_locked");
				overloadColor = 0xFF6B6254;
			}
			context.drawText(this.textRenderer, overloadLine, 104, 58, overloadColor, false);
		} else {
			context.drawText(this.textRenderer, Text.translatable("gui.nailoong.accessory.empty_line_1"), 104, 26, 0xFF6B5B44, false);
			context.drawText(this.textRenderer, Text.translatable("gui.nailoong.accessory.empty_line_2"), 104, 38, 0xFF6B5B44, false);
		}
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		if (this.backToInventoryButton != null && this.backToInventoryButton.isHovered()) {
			context.drawTooltip(this.textRenderer, this.backToInventoryButton.getHoverTooltipLines(), mouseX, mouseY);
		} else if (isHoveringReservedSlot(mouseX, mouseY)) {
			context.drawTooltip(
				this.textRenderer,
				List.of(Text.translatable("gui.nailoong.accessory.reserved_slot").formatted(Formatting.GRAY)),
				mouseX,
				mouseY
			);
		}
		this.drawMouseoverTooltip(context, mouseX, mouseY);
	}

	private boolean isHoveringReservedSlot(int mouseX, int mouseY) {
		int rx = this.x + AccessoryScreenHandler.ACCESSORY_SLOT_X - 1;
		int ry1 = this.y + AccessoryScreenHandler.ACCESSORY_SLOT_Y - 1 + 20;
		int ry2 = ry1 + 20;
		boolean inX = mouseX >= rx && mouseX < rx + 18;
		return inX && ((mouseY >= ry1 && mouseY < ry1 + 18) || (mouseY >= ry2 && mouseY < ry2 + 18));
	}

	private static void drawReservedSlot(DrawContext context, int x, int y) {
		context.fill(x, y, x + 18, y + 18, 0xFFA29B8E);
		context.drawBorder(x, y, 18, 18, 0xFF766F63);
	}

	private static void drawSlotBox(DrawContext context, int x, int y) {
		context.fill(x, y, x + 18, y + 18, 0xFF8B8B8B);
		context.fill(x, y, x + 17, y + 1, 0xFF373737);
		context.fill(x, y, x + 1, y + 17, 0xFF373737);
		context.fill(x + 1, y + 17, x + 18, y + 18, 0xFFFFFFFF);
		context.fill(x + 17, y + 1, x + 18, y + 18, 0xFFFFFFFF);
	}
}
