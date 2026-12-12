package com.yuqixiaodong.nailong.client.render;

import com.yuqixiaodong.nailong.Nailoong;
import com.yuqixiaodong.nailong.entity.MilkBubbleEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

public class MilkBubbleRenderer extends EntityRenderer<MilkBubbleEntity> {
	private static final Identifier TEXTURE = Nailoong.id("textures/entity/milk_bubble.png");

	public MilkBubbleRenderer(EntityRendererFactory.Context context) {
		super(context);
	}

	@Override
	public void render(
		MilkBubbleEntity entity,
		float yaw,
		float tickDelta,
		MatrixStack matrices,
		VertexConsumerProvider vertexConsumers,
		int light
	) {
		matrices.push();
		float age = entity.age + tickDelta;
		float scale = 0.38f + 0.03f * MathHelper.sin(age * 0.45f);
		matrices.translate(0.0, entity.getHeight() * 0.5, 0.0);
		matrices.scale(scale, scale, scale);
		matrices.multiply(this.dispatcher.getRotation());

		MatrixStack.Entry entry = matrices.peek();
		VertexConsumer vertexConsumer = vertexConsumers.getBuffer(RenderLayer.getEntityTranslucent(TEXTURE));
		vertex(vertexConsumer, entry, -0.5f, -0.5f, 0.0f, 1.0f, light);
		vertex(vertexConsumer, entry, 0.5f, -0.5f, 1.0f, 1.0f, light);
		vertex(vertexConsumer, entry, 0.5f, 0.5f, 1.0f, 0.0f, light);
		vertex(vertexConsumer, entry, -0.5f, 0.5f, 0.0f, 0.0f, light);

		matrices.pop();
		super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
	}

	private static void vertex(
		VertexConsumer consumer,
		MatrixStack.Entry entry,
		float x,
		float y,
		float u,
		float v,
		int light
	) {
		consumer.vertex(entry, x, y, 0.0f)
			.color(255, 255, 255, 235)
			.texture(u, v)
			.overlay(OverlayTexture.DEFAULT_UV)
			.light(light)
			.normal(entry, 0.0f, 1.0f, 0.0f);
	}

	@Override
	public Identifier getTexture(MilkBubbleEntity entity) {
		return TEXTURE;
	}
}
