package com.yuqixiaodong.nailong.client.hud;

import com.yuqixiaodong.nailong.accessory.AccessoryManager;
import com.yuqixiaodong.nailong.client.accessory.AccessoryClientState;
import com.yuqixiaodong.nailong.client.effect.SigmaStunClientHandler;
import com.yuqixiaodong.nailong.item.ModItems;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

/**
 * 客户端 HUD 叠加层：
 * 1) 威压硬直（sigma_stun）期间的金色压迫暗角；
 * 2) 仅在「借命过载」6 秒爆发期间于经验条上方渲染轻量醒目的金色过载剩余秒数提示，平时 100% 隐藏。
 */
public final class AccessoryHudOverlay {
	private AccessoryHudOverlay() {
	}

	public static void render(DrawContext context, RenderTickCounter tickCounter) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client == null || client.player == null || client.options.hudHidden) {
			return;
		}

		float tickDelta = tickCounter.getTickDelta(true);
		float stunIntensity = SigmaStunClientHandler.getStunIntensity(tickDelta);
		if (stunIntensity > 0.01f) {
			renderSigmaStunVignette(context, stunIntensity);
		}

		int overloadTicks = AccessoryClientState.getOverloadTicks();
		if (overloadTicks > 0 && AccessoryClientState.getSlot0().isOf(ModItems.PROTEIN_CRYSTAL)) {
			renderActiveOverloadIndicator(context, client.textRenderer, overloadTicks);
		}
	}

	private static void renderActiveOverloadIndicator(DrawContext context, TextRenderer textRenderer, int overloadTicks) {
		int sw = context.getScaledWindowWidth();
		int sh = context.getScaledWindowHeight();

		int barW = 92;
		int barH = 5;
		int barX = sw / 2 - barW / 2;
		int barY = sh - 54;

		float ratio = MathHelper.clamp((float) overloadTicks / AccessoryManager.OVERLOAD_DURATION_TICKS, 0.0f, 1.0f);
		int fillW = Math.round((barW - 2) * ratio);

		context.fill(barX, barY, barX + barW, barY + barH, 0xCC241504);
		context.drawBorder(barX, barY, barW, barH, 0xFFE6AD28);
		if (fillW > 0) {
			context.fill(barX + 1, barY + 1, barX + 1 + fillW, barY + barH - 1, 0xFFFFD84A);
		}

		Text label = Text.translatable("hud.nailoong.overload.active", String.format("%.1f", overloadTicks / 20.0f));
		int textX = sw / 2 - textRenderer.getWidth(label) / 2;
		context.drawTextWithShadow(textRenderer, label, textX, barY - 10, 0xFFFFE57F);
	}

	private static void renderSigmaStunVignette(DrawContext context, float intensity) {
		int w = context.getScaledWindowWidth();
		int h = context.getScaledWindowHeight();
		int maxAlpha = MathHelper.clamp(Math.round(135.0f * intensity), 0, 160);
		int edgeSteps = 12;
		int bandW = Math.max(2, w / 28);
		int bandH = Math.max(2, h / 24);

		for (int i = 0; i < edgeSteps; i++) {
			float t = 1.0f - (float) i / edgeSteps;
			int alpha = MathHelper.clamp(Math.round(maxAlpha * t * t), 0, 255);
			if (alpha <= 1) {
				continue;
			}
			int color = (alpha << 24) | 0xD48A08;
			int xOff = i * (bandW / edgeSteps + 1);
			int yOff = i * (bandH / edgeSteps + 1);
			int sliceX = Math.max(2, bandW / edgeSteps + 2);
			int sliceY = Math.max(2, bandH / edgeSteps + 2);

			context.fill(xOff, yOff, w - xOff, yOff + sliceY, color);
			context.fill(xOff, h - yOff - sliceY, w - xOff, h - yOff, color);
			context.fill(xOff, yOff + sliceY, xOff + sliceX, h - yOff - sliceY, color);
			context.fill(w - xOff - sliceX, yOff + sliceY, w - xOff, h - yOff - sliceY, color);
		}
	}
}
