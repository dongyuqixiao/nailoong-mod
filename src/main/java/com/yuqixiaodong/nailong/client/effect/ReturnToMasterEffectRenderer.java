package com.yuqixiaodong.nailong.client.effect;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

/**
 * 纯客户端辅助渲染器：为「回归主的怀抱」绘制彩色流光渐变 + 从左到右依次浮现再消散的循环动画。
 */
public final class ReturnToMasterEffectRenderer {
	private static final float APPEAR_DURATION = 0.95f;
	private static final float HOLD_DURATION = 1.45f;
	private static final float DISAPPEAR_DURATION = 0.95f;
	private static final float PAUSE_DURATION = 0.25f;
	private static final float CYCLE_SECONDS = APPEAR_DURATION + HOLD_DURATION + DISAPPEAR_DURATION + PAUSE_DURATION;

	private static final float HUE_CHAR_STEP = 0.075f;
	private static final float HUE_TIME_SPEED = 0.42f;
	private static final float RAINBOW_SATURATION = 0.68f;
	private static final float RAINBOW_VALUE = 0.96f;
	private static final float GLYPH_FADE_RATIO = 0.36f;

	private ReturnToMasterEffectRenderer() {
	}

	public static int drawAnimatedText(
		DrawContext context,
		TextRenderer textRenderer,
		Text text,
		int x,
		int y
	) {
		return renderGlyphs(textRenderer, text, x, (glyph, cursorX, argb) ->
			context.drawTextWithShadow(textRenderer, glyph, cursorX, y, argb)
		);
	}

	public static void drawAnimatedText(
		TextRenderer textRenderer,
		Text text,
		int x,
		int y,
		Matrix4f matrix,
		VertexConsumerProvider vertexConsumers
	) {
		renderGlyphs(textRenderer, text, x, (glyph, cursorX, argb) ->
			textRenderer.draw(
				glyph,
				(float) cursorX,
				(float) y,
				argb,
				true,
				matrix,
				vertexConsumers,
				TextRenderer.TextLayerType.NORMAL,
				0,
				LightmapTextureManager.MAX_LIGHT_COORDINATE
			)
		);
	}

	private static int renderGlyphs(TextRenderer textRenderer, Text text, int startX, GlyphDrawCallback callback) {
		List<String> glyphs = splitCodePoints(text.getString());
		if (glyphs.isEmpty()) {
			return startX;
		}

		float timeSec = (Util.getMeasuringTimeMs() % 3_600_000L) / 1000.0f;
		float cycleTime = timeSec % CYCLE_SECONDS;
		int count = glyphs.size();
		int cursorX = startX;

		for (int i = 0; i < count; i++) {
			String glyph = glyphs.get(i);
			int glyphWidth = textRenderer.getWidth(glyph);
			float alpha = computeGlyphAlpha(cycleTime, i, count);
			int alphaInt = MathHelper.clamp(Math.round(alpha * 255.0f), 0, 255);

			// 规避 TextRenderer.tweakTransparency 将 alpha < 4 强制转为 0xFF 造成闪烁
			if (alphaInt >= 4) {
				float hue = positiveMod(i * HUE_CHAR_STEP - timeSec * HUE_TIME_SPEED, 1.0f);
				int rgb = MathHelper.hsvToRgb(hue, RAINBOW_SATURATION, RAINBOW_VALUE) & 0x00FFFFFF;
				int argb = (alphaInt << 24) | rgb;
				callback.draw(glyph, cursorX, argb);
			}

			cursorX += glyphWidth;
		}
		return cursorX;
	}

	private static List<String> splitCodePoints(String raw) {
		List<String> glyphs = new ArrayList<>(raw.length());
		int offset = 0;
		while (offset < raw.length()) {
			int cp = raw.codePointAt(offset);
			int charCount = Character.charCount(cp);
			glyphs.add(raw.substring(offset, offset + charCount));
			offset += charCount;
		}
		return glyphs;
	}

	private static float computeGlyphAlpha(float cycleTime, int index, int count) {
		if (cycleTime < APPEAR_DURATION) {
			return smoothWave(cycleTime, APPEAR_DURATION, index, count);
		}
		float afterAppear = cycleTime - APPEAR_DURATION;
		if (afterAppear < HOLD_DURATION) {
			return 1.0f;
		}
		float afterHold = afterAppear - HOLD_DURATION;
		if (afterHold < DISAPPEAR_DURATION) {
			return 1.0f - smoothWave(afterHold, DISAPPEAR_DURATION, index, count);
		}
		return 0.0f;
	}

	private static float smoothWave(float localTime, float windowDuration, int index, int count) {
		if (count <= 1) {
			float u = MathHelper.clamp(localTime / windowDuration, 0.0f, 1.0f);
			return u * u * (3.0f - 2.0f * u);
		}
		float glyphFade = windowDuration * GLYPH_FADE_RATIO;
		float staggerSpan = windowDuration - glyphFade;
		float start = staggerSpan * ((float) index / (count - 1));
		float u = MathHelper.clamp((localTime - start) / glyphFade, 0.0f, 1.0f);
		return u * u * (3.0f - 2.0f * u);
	}

	private static float positiveMod(float value, float modulus) {
		float rem = value % modulus;
		return rem < 0.0f ? rem + modulus : rem;
	}

	@FunctionalInterface
	private interface GlyphDrawCallback {
		void draw(String glyph, int cursorX, int argb);
	}
}
