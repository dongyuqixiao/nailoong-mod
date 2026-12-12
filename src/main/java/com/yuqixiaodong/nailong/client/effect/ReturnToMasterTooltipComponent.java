package com.yuqixiaodong.nailong.client.effect;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.tooltip.TooltipComponent;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.text.Text;
import org.joml.Matrix4f;

/**
 * 紧凑状态栏悬停 Tooltip 专用组件，复用「回归主的怀抱」彩色逐字动画。
 */
public class ReturnToMasterTooltipComponent implements TooltipComponent {
	private final Text text;

	public ReturnToMasterTooltipComponent(Text text) {
		this.text = text;
	}

	@Override
	public int getHeight() {
		return 10;
	}

	@Override
	public int getWidth(TextRenderer textRenderer) {
		return textRenderer.getWidth(this.text);
	}

	@Override
	public void drawText(
		TextRenderer textRenderer,
		int x,
		int y,
		Matrix4f matrix,
		VertexConsumerProvider.Immediate vertexConsumers
	) {
		ReturnToMasterEffectRenderer.drawAnimatedText(textRenderer, this.text, x, y, matrix, vertexConsumers);
	}
}
