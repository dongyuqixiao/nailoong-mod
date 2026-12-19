package com.yuqixiaodong.nailong.client.render;

import com.yuqixiaodong.nailong.Nailoong;
import com.yuqixiaodong.nailong.client.model.NaiDogEntityModel;
import com.yuqixiaodong.nailong.entity.NaiDogEntity;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

/**
 * 奶狗 1 阶觉醒 Pass 2 渲染层：在本体（Pass 1）全部提交后再获取独立的半透明琥珀晶刺 VertexConsumer，
 * 避免 1.21.1 fallback BufferBuilder 冲突。
 */
public class NaiDogCrystalFeatureRenderer extends FeatureRenderer<NaiDogEntity, NaiDogEntityModel> {
	private static final Identifier CRYSTAL_TEXTURE = Nailoong.id("textures/entity/nai_dog_crystals.png");

	public NaiDogCrystalFeatureRenderer(FeatureRendererContext<NaiDogEntity, NaiDogEntityModel> context) {
		super(context);
	}

	@Override
	public void render(
		MatrixStack matrices,
		VertexConsumerProvider vertexConsumers,
		int light,
		NaiDogEntity entity,
		float limbAngle,
		float limbDistance,
		float tickDelta,
		float animationProgress,
		float headYaw,
		float headPitch
	) {
		if (entity.getAwakeningTier() < 1 || entity.isInvisible()) {
			return;
		}
		int blockLight = Math.max(12, LightmapTextureManager.getBlockLightCoordinates(light));
		int skyLight = Math.max(12, LightmapTextureManager.getSkyLightCoordinates(light));
		int boostedLight = LightmapTextureManager.pack(blockLight, skyLight);
		VertexConsumer crystalConsumer = vertexConsumers.getBuffer(RenderLayer.getEntityTranslucent(CRYSTAL_TEXTURE));
		this.getContextModel().renderAwakenedCrystals(matrices, crystalConsumer, boostedLight, OverlayTexture.DEFAULT_UV);
	}
}
