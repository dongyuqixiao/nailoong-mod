package com.yuqixiaodong.nailong.client.render;

import com.yuqixiaodong.nailong.entity.SigmaShockwaveBlockEntity;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/**
 * 纯视觉弹起方块渲染器：模拟炎魔震波地面波浪翻涌，绝不修改世界方块。
 */
public class SigmaShockwaveBlockRenderer extends EntityRenderer<SigmaShockwaveBlockEntity> {
	private final BlockRenderManager blockRenderManager;

	public SigmaShockwaveBlockRenderer(EntityRendererFactory.Context context) {
		super(context);
		this.blockRenderManager = context.getBlockRenderManager();
	}

	@Override
	public void render(
		SigmaShockwaveBlockEntity entity,
		float yaw,
		float tickDelta,
		MatrixStack matrices,
		VertexConsumerProvider vertexConsumers,
		int light
	) {
		BlockState state = entity.getBlockState();
		if (state.isAir() || state.getRenderType() != BlockRenderType.MODEL) {
			return;
		}
		float maxLife = Math.max(1.0f, entity.getMaxLife());
		float progress = MathHelper.clamp((entity.age + tickDelta) / maxLife, 0.0f, 1.0f);
		// 平滑抛物线：迅速弹出，短暂悬停，快速落回
		float lift = MathHelper.sin(progress * MathHelper.PI) * entity.getPeakHeight();
		float tiltWeight = MathHelper.sin(progress * MathHelper.PI);

		matrices.push();
		matrices.translate(0.0, lift + 0.5, 0.0);
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(entity.getSpinY() * progress));
		matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(entity.getTiltX() * tiltWeight));
		matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(entity.getTiltZ() * tiltWeight));
		matrices.translate(-0.5, -0.5, -0.5);

		this.blockRenderManager.renderBlockAsEntity(
			state,
			matrices,
			vertexConsumers,
			light,
			OverlayTexture.DEFAULT_UV
		);

		matrices.pop();
		super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
	}

	@Override
	public Identifier getTexture(SigmaShockwaveBlockEntity entity) {
		return SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE;
	}
}
