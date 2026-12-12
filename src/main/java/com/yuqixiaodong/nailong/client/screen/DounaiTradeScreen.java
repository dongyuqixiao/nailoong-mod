package com.yuqixiaodong.nailong.client.screen;

import com.yuqixiaodong.nailong.item.ModItems;
import com.yuqixiaodong.nailong.network.DounaiNetworking;
import com.yuqixiaodong.nailong.screen.DounaiTradeScreenHandler;
import com.yuqixiaodong.nailong.trade.DounaiTradeOffer;
import com.yuqixiaodong.nailong.trade.DounaiTradeOffers;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Custom trade UI for Dounai: left fixed 5-level offer list, right top trade/gamble inspector,
 * right bottom 36-slot player inventory.
 */
public class DounaiTradeScreen extends HandledScreen<DounaiTradeScreenHandler> {
	private static final int GUI_WIDTH = 276;
	private static final int GUI_HEIGHT = 198;

	private static final int LIST_X = 8;
	private static final int LIST_Y = 30;
	private static final int LIST_W = 88;
	private static final int ROW_H = 22;
	private static final int VISIBLE_ROWS = 7;

	private static final int SCROLLBAR_X = 97;
	private static final int SCROLLBAR_W = 4;
	private static final int SCROLLBAR_H = VISIBLE_ROWS * ROW_H;

	private static final long FEEDBACK_DURATION_MS = 5000L;

	private int scrollOffset = 0;
	private boolean draggingScrollbar = false;

	private ButtonWidget tradeButton;
	private ButtonWidget gambleButton;

	private long lastSeenFeedbackNonce = -1L;
	private long feedbackExpireMs = 0L;

	public DounaiTradeScreen(DounaiTradeScreenHandler handler, PlayerInventory inventory, Text title) {
		super(handler, inventory, title);
		this.backgroundWidth = GUI_WIDTH;
		this.backgroundHeight = GUI_HEIGHT;
		this.playerInventoryTitleX = 10000;
		this.titleX = 10000;
	}

	@Override
	protected void init() {
		super.init();

		int btnY = this.y + 83;
		this.tradeButton = this.addDrawableChild(
			ButtonWidget.builder(Text.translatable("gui.nailoong.dounai.trade"), button -> onTradePressed())
				.dimensions(this.x + 112, btnY, 74, 20)
				.build()
		);
		this.gambleButton = this.addDrawableChild(
			ButtonWidget.builder(Text.translatable("gui.nailoong.dounai.gamble_na"), button -> onGamblePressed())
				.dimensions(this.x + 190, btnY, 78, 20)
				.build()
		);

		refreshButtonStates();
	}

	private void onTradePressed() {
		DounaiTradeOffer offer = DounaiTradeOffers.getOffer(this.handler.getSelectedOfferIndex());
		if (offer == null) {
			return;
		}
		ClientPlayNetworking.send(new DounaiNetworking.ExecuteTradeC2SPayload(this.handler.syncId, offer.index()));
	}

	private void onGamblePressed() {
		DounaiTradeOffer offer = DounaiTradeOffers.getOffer(this.handler.getSelectedOfferIndex());
		if (offer == null) {
			return;
		}
		ClientPlayNetworking.send(new DounaiNetworking.GambleTradeC2SPayload(this.handler.syncId, offer.index()));
	}

	public void onStateSynced() {
		long nonce = this.handler.getFeedbackNonce();
		if (nonce != this.lastSeenFeedbackNonce && this.handler.getLastFeedbackCode() != 0) {
			this.lastSeenFeedbackNonce = nonce;
			this.feedbackExpireMs = Util.getMeasuringTimeMs() + FEEDBACK_DURATION_MS;
		}
		refreshButtonStates();
	}

	@Override
	protected void handledScreenTick() {
		super.handledScreenTick();
		refreshButtonStates();
	}

	private void refreshButtonStates() {
		if (this.tradeButton == null || this.gambleButton == null) {
			return;
		}
		DounaiTradeOffer offer = DounaiTradeOffers.getOffer(this.handler.getSelectedOfferIndex());
		if (offer == null) {
			this.tradeButton.active = false;
			this.gambleButton.active = false;
			return;
		}

		boolean isFree = this.handler.isOfferFree(offer.index());
		this.tradeButton.setMessage(Text.translatable(isFree ? "gui.nailoong.dounai.claim_free" : "gui.nailoong.dounai.trade"));
		this.tradeButton.active = this.handler.canExecuteSelected(offer);

		if (isFree) {
			this.gambleButton.setMessage(Text.translatable("gui.nailoong.dounai.gamble_active"));
			this.gambleButton.active = false;
		} else if (offer.isGambleable()) {
			this.gambleButton.setMessage(Text.translatable("gui.nailoong.dounai.gamble", offer.gambleChancePercent()));
			this.gambleButton.active = this.handler.canGambleSelected(offer);
		} else {
			this.gambleButton.setMessage(Text.translatable("gui.nailoong.dounai.gamble_na"));
			this.gambleButton.active = false;
		}
	}

	@Override
	protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
		int gx = this.x;
		int gy = this.y;

		// Outer MC-style warm panel
		context.fill(gx, gy, gx + GUI_WIDTH, gy + GUI_HEIGHT, 0xFFC6C6C6);
		context.drawBorder(gx, gy, GUI_WIDTH, GUI_HEIGHT, 0xFF373737);
		context.fill(gx + 1, gy + 1, gx + GUI_WIDTH - 1, gy + 2, 0xFFFFFFFF);
		context.fill(gx + 1, gy + 1, gx + 2, gy + GUI_HEIGHT - 1, 0xFFFFFFFF);
		context.fill(gx + 1, gy + GUI_HEIGHT - 2, gx + GUI_WIDTH - 1, gy + GUI_HEIGHT - 1, 0xFF555555);
		context.fill(gx + GUI_WIDTH - 2, gy + 1, gx + GUI_WIDTH - 1, gy + GUI_HEIGHT - 1, 0xFF555555);

		// Top header strip
		context.fill(gx + 6, gy + 5, gx + GUI_WIDTH - 6, gy + 26, 0xFFAE9C78);
		context.drawBorder(gx + 6, gy + 5, GUI_WIDTH - 12, 21, 0xFF5B4A2E);

		// Left trade list panel
		context.fill(gx + 6, gy + 28, gx + 103, gy + GUI_HEIGHT - 6, 0xFF8B8B8B);
		context.drawBorder(gx + 6, gy + 28, 97, GUI_HEIGHT - 34, 0xFF373737);

		// Right upper detail card
		context.fill(gx + 106, gy + 28, gx + GUI_WIDTH - 6, gy + 109, 0xFFDAD3C3);
		context.drawBorder(gx + 106, gy + 28, GUI_WIDTH - 112, 81, 0xFF6B5D46);

		// Right lower player inventory slots (27 + 9)
		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 9; col++) {
				drawSlotBox(context, gx + DounaiTradeScreenHandler.INV_X + col * 18 - 1, gy + DounaiTradeScreenHandler.INV_Y + row * 18 - 1);
			}
		}
		for (int col = 0; col < 9; col++) {
			drawSlotBox(context, gx + DounaiTradeScreenHandler.INV_X + col * 18 - 1, gy + DounaiTradeScreenHandler.HOTBAR_Y - 1);
		}

		// XP Progress Bar in top bar
		int level = this.handler.getDounaiLevel();
		int xp = this.handler.getDounaiXp();
		int barX = gx + 188;
		int barY = gy + 9;
		int barW = 78;
		int barH = 12;
		context.fill(barX, barY, barX + barW, barY + barH, 0xFF3D3426);
		context.drawBorder(barX, barY, barW, barH, 0xFF211B13);
		float ratio;
		if (level >= DounaiTradeOffers.MAX_LEVEL) {
			ratio = 1.0f;
		} else {
			int curFloor = DounaiTradeOffers.getXpForLevel(level);
			int nextTarget = DounaiTradeOffers.getNextLevelXp(level);
			ratio = nextTarget > curFloor ? MathHelper.clamp((float) (xp - curFloor) / (nextTarget - curFloor), 0.0f, 1.0f) : 1.0f;
		}
		int fillW = Math.round((barW - 2) * ratio);
		if (fillW > 0) {
			context.fill(barX + 1, barY + 1, barX + 1 + fillW, barY + barH - 1, 0xFFF4BD38);
		}

		drawTradeRows(context, mouseX, mouseY);
		drawScrollbar(context);
		drawSelectedOfferDetail(context);
	}

	private static void drawSlotBox(DrawContext context, int x, int y) {
		context.fill(x, y, x + 18, y + 18, 0xFF8B8B8B);
		context.fill(x, y, x + 17, y + 1, 0xFF373737);
		context.fill(x, y, x + 1, y + 17, 0xFF373737);
		context.fill(x + 1, y + 17, x + 18, y + 18, 0xFFFFFFFF);
		context.fill(x + 17, y + 1, x + 18, y + 18, 0xFFFFFFFF);
	}

	private void drawTradeRows(DrawContext context, int mouseX, int mouseY) {
		int total = DounaiTradeOffers.OFFERS.size();
		int selectedIdx = this.handler.getSelectedOfferIndex();

		for (int row = 0; row < VISIBLE_ROWS; row++) {
			int idx = this.scrollOffset + row;
			if (idx >= total) {
				break;
			}
			DounaiTradeOffer offer = DounaiTradeOffers.OFFERS.get(idx);
			int rx = this.x + LIST_X;
			int ry = this.y + LIST_Y + row * ROW_H;

			boolean hovered = mouseX >= rx && mouseX < rx + LIST_W && mouseY >= ry && mouseY < ry + ROW_H - 1;
			boolean selected = idx == selectedIdx;
			boolean unlocked = this.handler.isOfferUnlocked(offer);
			boolean free = this.handler.isOfferFree(idx);
			boolean comingSoon = offer.isComingSoon();

			int bgColor;
			if (comingSoon) {
				bgColor = selected ? 0xFF6B6B6B : 0xFF5A5A5A;
			} else if (!unlocked) {
				bgColor = selected ? 0xFF7B6C57 : 0xFF63594A;
			} else if (free) {
				bgColor = selected ? 0xFFE5BA4A : (hovered ? 0xFFD9AE44 : 0xFFCBA03B);
			} else {
				bgColor = selected ? 0xFFF3E2B8 : (hovered ? 0xFFDCD2BE : 0xFFC8BEAA);
			}

			context.fill(rx, ry, rx + LIST_W, ry + ROW_H - 1, bgColor);
			int borderColor = free ? 0xFFFFE169 : (selected ? 0xFF5B3F1A : 0xFF4F4F4F);
			context.drawBorder(rx, ry, LIST_W, ROW_H - 1, borderColor);

			ItemStack costA = offer.createCostA();
			ItemStack costB = offer.createCostB();
			ItemStack outDisplay = offer.createDisplayOutput();

			if (!costA.isEmpty()) {
				context.drawItem(costA, rx + 2, ry + 3);
				context.drawItemInSlot(this.textRenderer, costA, rx + 2, ry + 3);
			}
			if (!costB.isEmpty()) {
				context.drawItem(costB, rx + 21, ry + 3);
				context.drawItemInSlot(this.textRenderer, costB, rx + 21, ry + 3);
				context.drawText(this.textRenderer, "→", rx + 39, ry + 7, unlocked && !comingSoon ? 0xFF3A2D18 : 0xFFB0B0B0, false);
				if (!outDisplay.isEmpty()) {
					context.drawItem(outDisplay, rx + 49, ry + 3);
					context.drawItemInSlot(this.textRenderer, outDisplay, rx + 49, ry + 3);
				}
			} else {
				context.drawText(this.textRenderer, "→", rx + 23, ry + 7, unlocked && !comingSoon ? 0xFF3A2D18 : 0xFFB0B0B0, false);
				if (!outDisplay.isEmpty()) {
					context.drawItem(outDisplay, rx + 35, ry + 3);
					context.drawItemInSlot(this.textRenderer, outDisplay, rx + 35, ry + 3);
				}
			}

			// Compact right-side badge (NO fake/gag spoilers on index 2!)
			if (comingSoon) {
				Text badge = Text.translatable("gui.nailoong.dounai.soon_badge");
				context.drawText(this.textRenderer, badge, rx + LIST_W - this.textRenderer.getWidth(badge) - 2, ry + 7, 0xFFCCCCCC, false);
			} else if (!unlocked) {
				Text badge = Text.translatable("gui.nailoong.dounai.locked_badge", offer.unlockLevel());
				context.drawText(this.textRenderer, badge, rx + LIST_W - this.textRenderer.getWidth(badge) - 3, ry + 7, 0xFFFFB74D, false);
			} else if (free) {
				Text badge = Text.translatable("gui.nailoong.dounai.free_badge");
				context.drawText(this.textRenderer, badge, rx + LIST_W - this.textRenderer.getWidth(badge) - 3, ry + 7, 0xFF3A2300, false);
			} else if (offer.isGambleable()) {
				String pct = offer.gambleChancePercent() + "%";
				context.drawText(this.textRenderer, pct, rx + LIST_W - this.textRenderer.getWidth(pct) - 3, ry + 7, 0xFF8A5400, false);
			}
		}
	}

	private void drawScrollbar(DrawContext context) {
		int sx = this.x + SCROLLBAR_X;
		int sy = this.y + LIST_Y;
		context.fill(sx, sy, sx + SCROLLBAR_W, sy + SCROLLBAR_H, 0xFF4A4A4A);
		int maxScroll = Math.max(0, DounaiTradeOffers.OFFERS.size() - VISIBLE_ROWS);
		if (maxScroll == 0) {
			context.fill(sx, sy, sx + SCROLLBAR_W, sy + SCROLLBAR_H, 0xFFB0A899);
			return;
		}
		int thumbH = Math.max(24, (VISIBLE_ROWS * SCROLLBAR_H) / DounaiTradeOffers.OFFERS.size());
		int thumbY = sy + Math.round((float) this.scrollOffset / maxScroll * (SCROLLBAR_H - thumbH));
		context.fill(sx, thumbY, sx + SCROLLBAR_W, thumbY + thumbH, 0xFFD9C7A3);
	}

	private void drawSelectedOfferDetail(DrawContext context) {
		int dx = this.x + 112;
		int dy = this.y + 32;

		DounaiTradeOffer offer = DounaiTradeOffers.getOffer(this.handler.getSelectedOfferIndex());
		if (offer == null) {
			return;
		}

		boolean free = this.handler.isOfferFree(offer.index());
		ItemStack costA = offer.createCostA();
		ItemStack costB = offer.createCostB();
		ItemStack output = offer.createDisplayOutput();

		int curX = dx + 4;
		if (!costA.isEmpty()) {
			drawSlotBox(context, curX - 1, dy - 1);
			context.drawItem(costA, curX, dy);
			context.drawItemInSlot(this.textRenderer, costA, curX, dy);
			if (!free) {
				int haveA = this.handler.countPlayerItem(costA.getItem());
				int colorA = haveA >= costA.getCount() ? 0xFF2D6B22 : 0xFF9E1F1F;
				String labelA = haveA + "/" + costA.getCount();
				context.drawText(this.textRenderer, labelA, curX, dy + 19, colorA, false);
			}
			curX += 26;
		}

		if (!costB.isEmpty()) {
			drawSlotBox(context, curX - 1, dy - 1);
			context.drawItem(costB, curX, dy);
			context.drawItemInSlot(this.textRenderer, costB, curX, dy);
			if (!free) {
				int haveB = this.handler.countPlayerItem(costB.getItem());
				int colorB = haveB >= costB.getCount() ? 0xFF2D6B22 : 0xFF9E1F1F;
				String labelB = haveB + "/" + costB.getCount();
				context.drawText(this.textRenderer, labelB, curX, dy + 19, colorB, false);
			}
			curX += 26;
		}

		if (!costA.isEmpty() || !costB.isEmpty()) {
			context.drawText(this.textRenderer, "→", curX, dy + 4, 0xFF3E3018, false);
			curX += 14;
		}

		if (!output.isEmpty()) {
			drawSlotBox(context, curX - 1, dy - 1);
			context.drawItem(output, curX, dy);
			context.drawItemInSlot(this.textRenderer, output, curX, dy);
		}

		if (free) {
			Text freeText = Text.translatable("gui.nailoong.dounai.claim_free");
			context.drawText(this.textRenderer, freeText, dx + 4, dy + 19, 0xFFB06D00, false);
		} else if (offer.isComingSoon() && offer.comingSoonLabelKey() != null) {
			Text label = Text.translatable(offer.comingSoonLabelKey());
			context.drawText(this.textRenderer, label, curX + 22, dy + 4, 0xFF4A4A4A, false);
			if (offer.comingSoonTooltipKey() != null) {
				context.drawText(this.textRenderer, Text.translatable(offer.comingSoonTooltipKey()), dx + 4, dy + 29, 0xFF5A5A5A, false);
			}
		} else if (!this.handler.isOfferUnlocked(offer)) {
			Text lockText = Text.translatable("gui.nailoong.dounai.tooltip.locked", offer.unlockLevel());
			context.drawText(this.textRenderer, lockText, dx + 68, dy + 20, 0xFF9E1F1F, false);
		} else if (offer.isGambleable()) {
			int gambleOwned = this.handler.countPlayerItem(ModItems.LETS_GAMBLE);
			Text gambleHint = Text.translatable("gui.nailoong.dounai.gamble_cost", gambleOwned);
			context.drawText(this.textRenderer, gambleHint, dx + 4, dy + 29, gambleOwned > 0 ? 0xFF6B4D10 : 0xFF7D5330, false);
		}

		// Latest server feedback banner (fades after 5s)
		int feedbackCode = this.handler.getLastFeedbackCode();
		if (feedbackCode != 0 && Util.getMeasuringTimeMs() < this.feedbackExpireMs) {
			Text feedback = getFeedbackText(feedbackCode);
			int color = getFeedbackColor(feedbackCode);
			context.drawText(this.textRenderer, feedback, dx + 4, this.y + 72, color, false);
		}
	}

	@Override
	protected void drawForeground(DrawContext context, int mouseX, int mouseY) {
		int level = this.handler.getDounaiLevel();
		int xp = this.handler.getDounaiXp();

		Text titleText = Text.translatable("gui.nailoong.dounai.title");
		context.drawText(this.textRenderer, titleText, 10, 11, 0xFF2B2111, false);

		Text levelName = Text.translatable("gui.nailoong.dounai.level." + level);
		Text levelBadge = Text.translatable("gui.nailoong.dounai.level", level, levelName);
		context.drawText(this.textRenderer, levelBadge, 106, 11, 0xFF422C08, false);

		String xpText = level >= DounaiTradeOffers.MAX_LEVEL
			? Text.translatable("gui.nailoong.dounai.xp_max", xp).getString()
			: Text.translatable("gui.nailoong.dounai.xp", xp, DounaiTradeOffers.getNextLevelXp(level)).getString();
		int xpTextX = 188 + (78 - this.textRenderer.getWidth(xpText)) / 2;
		context.drawTextWithShadow(this.textRenderer, xpText, xpTextX, 11, 0xFFFFFFFF);
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		drawCustomTooltips(context, mouseX, mouseY);
		this.drawMouseoverTooltip(context, mouseX, mouseY);
	}

	private void drawCustomTooltips(DrawContext context, int mouseX, int mouseY) {
		DounaiTradeOffer selected = DounaiTradeOffers.getOffer(this.handler.getSelectedOfferIndex());

		// Hovering trade list rows
		int total = DounaiTradeOffers.OFFERS.size();
		for (int row = 0; row < VISIBLE_ROWS; row++) {
			int idx = this.scrollOffset + row;
			if (idx >= total) {
				break;
			}
			int rx = this.x + LIST_X;
			int ry = this.y + LIST_Y + row * ROW_H;
			if (mouseX >= rx && mouseX < rx + LIST_W && mouseY >= ry && mouseY < ry + ROW_H - 1) {
				DounaiTradeOffer offer = DounaiTradeOffers.OFFERS.get(idx);
				if (offer.isComingSoon() && offer.comingSoonLabelKey() != null && offer.comingSoonTooltipKey() != null) {
					context.drawTooltip(
						this.textRenderer,
						List.of(
							Text.translatable(offer.comingSoonLabelKey()).formatted(Formatting.GOLD),
							Text.translatable(offer.comingSoonTooltipKey()).formatted(Formatting.GRAY)
						),
						mouseX,
						mouseY
					);
					return;
				}
				ItemStack costA = offer.createCostA();
				ItemStack costB = offer.createCostB();
				ItemStack out = offer.createDisplayOutput();
				if (!costB.isEmpty()) {
					if (mouseX < rx + 20 && !costA.isEmpty()) {
						context.drawItemTooltip(this.textRenderer, costA, mouseX, mouseY);
					} else if (mouseX < rx + 39) {
						context.drawItemTooltip(this.textRenderer, costB, mouseX, mouseY);
					} else if (!out.isEmpty()) {
						context.drawItemTooltip(this.textRenderer, out, mouseX, mouseY);
					}
				} else {
					if (mouseX < rx + 24 && !costA.isEmpty()) {
						context.drawItemTooltip(this.textRenderer, costA, mouseX, mouseY);
					} else if (!out.isEmpty()) {
						context.drawItemTooltip(this.textRenderer, out, mouseX, mouseY);
					}
				}
				return;
			}
		}

		// Hovering selected preview item icons
		if (selected != null) {
			int dx = this.x + 116;
			int dy = this.y + 32;
			ItemStack costA = selected.createCostA();
			ItemStack costB = selected.createCostB();
			ItemStack out = selected.createDisplayOutput();

			int curX = dx;
			if (!costA.isEmpty()) {
				if (isInSlot(mouseX, mouseY, curX, dy)) {
					context.drawItemTooltip(this.textRenderer, costA, mouseX, mouseY);
					return;
				}
				curX += 26;
			}
			if (!costB.isEmpty()) {
				if (isInSlot(mouseX, mouseY, curX, dy)) {
					context.drawItemTooltip(this.textRenderer, costB, mouseX, mouseY);
					return;
				}
				curX += 26;
			}
			if (!costA.isEmpty() || !costB.isEmpty()) {
				curX += 14;
			}
			if (!out.isEmpty() && isInSlot(mouseX, mouseY, curX, dy)) {
				if (selected.isComingSoon() && selected.comingSoonLabelKey() != null && selected.comingSoonTooltipKey() != null) {
					context.drawTooltip(
						this.textRenderer,
						List.of(
							Text.translatable(selected.comingSoonLabelKey()).formatted(Formatting.GOLD),
							Text.translatable(selected.comingSoonTooltipKey()).formatted(Formatting.GRAY)
						),
						mouseX,
						mouseY
					);
				} else {
					context.drawItemTooltip(this.textRenderer, out, mouseX, mouseY);
				}
				return;
			}
		}

		// Hovering disabled Trade / Gamble buttons
		if (selected != null && this.tradeButton != null && !this.tradeButton.active && this.tradeButton.isMouseOver(mouseX, mouseY)) {
			List<Text> tip = new ArrayList<>();
			if (!this.handler.isOfferUnlocked(selected)) {
				tip.add(Text.translatable("gui.nailoong.dounai.tooltip.locked", selected.unlockLevel()).formatted(Formatting.RED));
			} else if (selected.isComingSoon()) {
				tip.add(Text.translatable("gui.nailoong.dounai.tooltip.coming_soon").formatted(Formatting.GRAY));
			} else {
				tip.add(Text.translatable("gui.nailoong.dounai.tooltip.insufficient").formatted(Formatting.RED));
			}
			context.drawTooltip(this.textRenderer, tip, mouseX, mouseY);
			return;
		}

		if (selected != null && this.gambleButton != null && !this.gambleButton.active && this.gambleButton.isMouseOver(mouseX, mouseY)) {
			List<Text> tip = new ArrayList<>();
			if (!this.handler.isOfferUnlocked(selected)) {
				tip.add(Text.translatable("gui.nailoong.dounai.tooltip.locked", selected.unlockLevel()).formatted(Formatting.RED));
			} else if (selected.isComingSoon()) {
				tip.add(Text.translatable("gui.nailoong.dounai.tooltip.coming_soon").formatted(Formatting.GRAY));
			} else if (this.handler.isOfferFree(selected.index())) {
				tip.add(Text.translatable("gui.nailoong.dounai.tooltip.already_free").formatted(Formatting.GOLD));
			} else if (selected.isFakeGag()) {
				tip.add(Text.translatable("gui.nailoong.dounai.tooltip.fake_no_gamble").formatted(Formatting.YELLOW));
			} else if (!selected.isGambleable()) {
				tip.add(Text.translatable("gui.nailoong.dounai.tooltip.not_gambleable").formatted(Formatting.GRAY));
			} else {
				tip.add(Text.translatable("gui.nailoong.dounai.tooltip.no_gamble_item").formatted(Formatting.RED));
			}
			context.drawTooltip(this.textRenderer, tip, mouseX, mouseY);
		}
	}

	private static boolean isInSlot(int mouseX, int mouseY, int slotX, int slotY) {
		return mouseX >= slotX - 1 && mouseX < slotX + 17 && mouseY >= slotY - 1 && mouseY < slotY + 17;
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if (button == 0) {
			// Scrollbar click
			int sx = this.x + SCROLLBAR_X;
			int sy = this.y + LIST_Y;
			if (mouseX >= sx - 1 && mouseX <= sx + SCROLLBAR_W + 1 && mouseY >= sy && mouseY <= sy + SCROLLBAR_H) {
				this.draggingScrollbar = true;
				updateScrollFromMouse(mouseY);
				return true;
			}

			// Row click
			int total = DounaiTradeOffers.OFFERS.size();
			for (int row = 0; row < VISIBLE_ROWS; row++) {
				int idx = this.scrollOffset + row;
				if (idx >= total) {
					break;
				}
				int rx = this.x + LIST_X;
				int ry = this.y + LIST_Y + row * ROW_H;
				if (mouseX >= rx && mouseX < rx + LIST_W && mouseY >= ry && mouseY < ry + ROW_H - 1) {
					this.handler.setSelectedOfferIndex(idx);
					ClientPlayNetworking.send(new DounaiNetworking.SelectTradeC2SPayload(this.handler.syncId, idx));
					refreshButtonStates();
					return true;
				}
			}
		}
		return super.mouseClicked(mouseX, mouseY, button);
	}

	@Override
	public boolean mouseReleased(double mouseX, double mouseY, int button) {
		if (button == 0) {
			this.draggingScrollbar = false;
		}
		return super.mouseReleased(mouseX, mouseY, button);
	}

	@Override
	public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
		if (this.draggingScrollbar) {
			updateScrollFromMouse(mouseY);
			return true;
		}
		return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
		int maxScroll = Math.max(0, DounaiTradeOffers.OFFERS.size() - VISIBLE_ROWS);
		if (maxScroll > 0) {
			this.scrollOffset = MathHelper.clamp(this.scrollOffset - (int) Math.signum(verticalAmount), 0, maxScroll);
			return true;
		}
		return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
	}

	private void updateScrollFromMouse(double mouseY) {
		int maxScroll = Math.max(0, DounaiTradeOffers.OFFERS.size() - VISIBLE_ROWS);
		if (maxScroll == 0) {
			this.scrollOffset = 0;
			return;
		}
		int sy = this.y + LIST_Y;
		float ratio = MathHelper.clamp((float) (mouseY - sy) / SCROLLBAR_H, 0.0f, 1.0f);
		this.scrollOffset = Math.round(ratio * maxScroll);
	}

	private Text getFeedbackText(int feedbackCode) {
		return switch (feedbackCode) {
			case DounaiNetworking.FEEDBACK_TRADE_SUCCESS -> Text.translatable("gui.nailoong.dounai.feedback.trade_success");
			case DounaiNetworking.FEEDBACK_TRADE_FREE_CLAIMED -> Text.translatable("gui.nailoong.dounai.feedback.trade_free_claimed");
			case DounaiNetworking.FEEDBACK_FAKE_GAG -> Text.translatable("gui.nailoong.dounai.feedback.fake_gag");
			case DounaiNetworking.FEEDBACK_GAMBLE_WIN -> Text.translatable("gui.nailoong.dounai.feedback.gamble_win");
			case DounaiNetworking.FEEDBACK_GAMBLE_LOSE -> Text.translatable("gui.nailoong.dounai.feedback.gamble_lose");
			case DounaiNetworking.FEEDBACK_LEVEL_UP -> Text.translatable("gui.nailoong.dounai.feedback.level_up", this.handler.getDounaiLevel());
			case DounaiNetworking.FEEDBACK_INSUFFICIENT_ITEMS -> Text.translatable("gui.nailoong.dounai.feedback.insufficient");
			case DounaiNetworking.FEEDBACK_NO_GAMBLE_ITEM -> Text.translatable("gui.nailoong.dounai.feedback.no_gamble_item");
			case DounaiNetworking.FEEDBACK_LOCKED -> Text.translatable("gui.nailoong.dounai.feedback.locked");
			case DounaiNetworking.FEEDBACK_COMING_SOON -> Text.translatable("gui.nailoong.dounai.feedback.coming_soon");
			case DounaiNetworking.FEEDBACK_ALREADY_FREE -> Text.translatable("gui.nailoong.dounai.feedback.already_free");
			case DounaiNetworking.FEEDBACK_NOT_GAMBLEABLE -> Text.translatable("gui.nailoong.dounai.feedback.not_gambleable");
			default -> Text.empty();
		};
	}

	private static int getFeedbackColor(int feedbackCode) {
		return switch (feedbackCode) {
			case DounaiNetworking.FEEDBACK_TRADE_SUCCESS -> 0xFF1F6E1A;
			case DounaiNetworking.FEEDBACK_TRADE_FREE_CLAIMED,
				DounaiNetworking.FEEDBACK_GAMBLE_WIN,
				DounaiNetworking.FEEDBACK_LEVEL_UP -> 0xFFB56E00;
			case DounaiNetworking.FEEDBACK_FAKE_GAG,
				DounaiNetworking.FEEDBACK_GAMBLE_LOSE -> 0xFFB04300;
			default -> 0xFF9E1F1F;
		};
	}
}
