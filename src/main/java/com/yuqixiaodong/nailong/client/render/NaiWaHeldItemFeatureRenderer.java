package com.yuqixiaodong.nailong.client.render;

import com.yuqixiaodong.nailong.client.model.NaiWaModel;
import com.yuqixiaodong.nailong.entity.NaiWaEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.RotationAxis;

/**
 * 肌肉蛙右手武器渲染挂点：通过 NaiWaModel#transformToRightHand 严格联动右臂骨骼动画。
 */
public class NaiWaHeldItemFeatureRenderer extends FeatureRenderer<NaiWaEntity, NaiWaModel> {
	private final HeldItemRenderer heldItemRenderer;

	public NaiWaHeldItemFeatureRenderer(FeatureRendererContext<NaiWaEntity, NaiWaModel> context, HeldItemRenderer heldItemRenderer) {
		super(context);
		this.heldItemRenderer = heldItemRenderer;
	}

	@Override
	public void render(
		MatrixStack matrices,
		VertexConsumerProvider vertexConsumers,
		int light,
		NaiWaEntity entity,
		float limbAngle,
		float limbDistance,
		float tickDelta,
		float animationProgress,
		float headYaw,
		float headPitch
	) {
		ItemStack mainHand = entity.getMainHandStack();
		if (mainHand.isEmpty()) {
			return;
		}
		matrices.push();
		this.getContextModel().transformToRightHand(matrices);
		// 对齐棕手套掌心，确保斧/剑刃面朝前不反握、不穿肚
		matrices.translate(-0.02f, 0.08f, -0.02f);
		matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-90.0f));
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0f));
		this.heldItemRenderer.renderItem(
			entity,
			mainHand,
			ModelTransformationMode.THIRD_PERSON_RIGHT_HAND,
			false,
			matrices,
			vertexConsumers,
			light
		);
		matrices.pop();
	}
}
