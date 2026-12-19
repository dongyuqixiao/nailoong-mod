package com.yuqixiaodong.nailong.client.render;

import com.yuqixiaodong.nailong.Nailoong;
import com.yuqixiaodong.nailong.client.model.SigmaBossModel;
import com.yuqixiaodong.nailong.entity.SigmaBossEntity;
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
 * 猛奶-Sigma 二阶段严格顺序双 Pass 渲染层（绝不同时持有两个 VertexConsumer）：
 * Pass 2A：全亮发光晶能核心与白金眼芒；
 * Pass 2B：半透明高饱和琥珀金晶簇。
 */
public class SigmaBossCrystalFeatureRenderer extends FeatureRenderer<SigmaBossEntity, SigmaBossModel> {
	private static final Identifier CRYSTAL_TEXTURE = Nailoong.id("textures/entity/sigma_boss_crystals.png");

	public SigmaBossCrystalFeatureRenderer(FeatureRendererContext<SigmaBossEntity, SigmaBossModel> context) {
		super(context);
	}

	@Override
	public void render(
		MatrixStack matrices,
		VertexConsumerProvider vertexConsumers,
		int light,
		SigmaBossEntity entity,
		float limbAngle,
		float limbDistance,
		float tickDelta,
		float animationProgress,
		float headYaw,
		float headPitch
	) {
		if (!entity.isSecondPhase() || entity.isInvisible()) {
			return;
		}
		// Pass 2A：全亮发光核心与怒吼发光眼
		VertexConsumer emissiveConsumer = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(CRYSTAL_TEXTURE));
		this.getContextModel().renderEmissiveCore(
			matrices,
			emissiveConsumer,
			LightmapTextureManager.MAX_LIGHT_COORDINATE,
			OverlayTexture.DEFAULT_UV
		);

		// Pass 2B：完成 Pass 2A 后再获取半透明琥珀晶簇 VertexConsumer
		int blockLight = Math.max(13, LightmapTextureManager.getBlockLightCoordinates(light));
		int skyLight = Math.max(13, LightmapTextureManager.getSkyLightCoordinates(light));
		int boostedLight = LightmapTextureManager.pack(blockLight, skyLight);
		VertexConsumer crystalConsumer = vertexConsumers.getBuffer(RenderLayer.getEntityTranslucent(CRYSTAL_TEXTURE));
		this.getContextModel().renderTranslucentCrystals(
			matrices,
			crystalConsumer,
			boostedLight,
			OverlayTexture.DEFAULT_UV
		);
	}
}
