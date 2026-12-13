package com.yuqixiaodong.nailong.client.model;

import com.yuqixiaodong.nailong.Nailoong;
import com.yuqixiaodong.nailong.entity.NaiDogEntity;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.util.math.MathHelper;

public class NaiDogEntityModel extends SinglePartEntityModel<NaiDogEntity> {
	public static final EntityModelLayer LAYER = new EntityModelLayer(Nailoong.id("nai_dog"), "main");

	private final ModelPart root;
	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart rightEar;
	private final ModelPart leftEar;
	private final ModelPart tail;
	private final ModelPart tailTip;
	private final ModelPart frontRightLeg;
	private final ModelPart frontLeftLeg;
	private final ModelPart backRightLeg;
	private final ModelPart backLeftLeg;

	public NaiDogEntityModel(ModelPart root) {
		this.root = root;
		this.body = root.getChild("body");
		this.head = this.body.getChild("head");
		this.rightEar = this.head.getChild("right_ear");
		this.leftEar = this.head.getChild("left_ear");
		this.tail = this.body.getChild("tail");
		this.tailTip = this.tail.getChild("tail_tip");
		this.frontRightLeg = root.getChild("front_right_leg");
		this.frontLeftLeg = root.getChild("front_left_leg");
		this.backRightLeg = root.getChild("back_right_leg");
		this.backLeftLeg = root.getChild("back_left_leg");
	}

	public static TexturedModelData getTexturedModelData() {
		ModelData modelData = new ModelData();
		ModelPartData root = modelData.getRoot();

		// chubby barrel torso, floor is y = 24
		ModelPartData body = root.addChild(
			"body",
			ModelPartBuilder.create().uv(0, 13).cuboid(-4.0F, -3.5F, -5.0F, 8.0F, 7.0F, 10.0F),
			ModelTransform.pivot(0.0F, 17.5F, 0.0F)
		);
		// big round head sitting directly on the body (no neck)
		ModelPartData head = body.addChild(
			"head",
			ModelPartBuilder.create().uv(0, 0).cuboid(-4.0F, -5.0F, -5.0F, 8.0F, 7.0F, 6.0F),
			ModelTransform.pivot(0.0F, -4.0F, -3.0F)
		);
		head.addChild(
			"right_ear",
			ModelPartBuilder.create().uv(36, 13).cuboid(-1.0F, 0.0F, -1.5F, 2.0F, 4.0F, 3.0F),
			ModelTransform.of(-4.5F, -4.6F, -2.0F, 0.0F, 0.0F, 0.38F)
		);
		head.addChild(
			"left_ear",
			ModelPartBuilder.create().uv(36, 13).cuboid(-1.0F, 0.0F, -1.5F, 2.0F, 4.0F, 3.0F),
			ModelTransform.of(4.5F, -4.6F, -2.0F, 0.0F, 0.0F, -0.38F)
		);
		// upward hooked tail
		ModelPartData tail = body.addChild(
			"tail",
			ModelPartBuilder.create().uv(16, 30).cuboid(-1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F),
			ModelTransform.of(0.0F, -1.5F, 5.0F, -0.5F, 0.0F, 0.0F)
		);
		tail.addChild(
			"tail_tip",
			ModelPartBuilder.create().uv(24, 30).cuboid(-1.0F, -2.0F, -1.0F, 2.0F, 2.0F, 2.0F),
			ModelTransform.of(0.0F, -3.0F, 0.0F, 1.3F, 0.0F, 0.0F)
		);

		ModelPartBuilder leg = ModelPartBuilder.create()
			.uv(46, 13).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 3.0F, 3.0F)
			.uv(0, 30).cuboid(-2.0F, 3.0F, -2.0F, 4.0F, 1.0F, 4.0F);
		root.addChild("front_right_leg", leg, ModelTransform.pivot(-2.5F, 20.0F, -3.0F));
		root.addChild("front_left_leg", leg, ModelTransform.pivot(2.5F, 20.0F, -3.0F));
		root.addChild("back_right_leg", leg, ModelTransform.pivot(-2.5F, 20.0F, 3.5F));
		root.addChild("back_left_leg", leg, ModelTransform.pivot(2.5F, 20.0F, 3.5F));

		return TexturedModelData.of(modelData, 64, 64);
	}

	@Override
	public ModelPart getPart() {
		return this.root;
	}

	@Override
	public void setAngles(
		NaiDogEntity entity,
		float limbAngle,
		float limbDistance,
		float animationProgress,
		float headYaw,
		float headPitch
	) {
		this.getPart().traverse().forEach(ModelPart::resetTransform);

		float lookYaw = MathHelper.clamp(headYaw, -40.0F, 40.0F) * 0.017453292F;
		float lookPitch = MathHelper.clamp(headPitch, -40.0F, 40.0F) * 0.017453292F;
		this.head.yaw = lookYaw;
		this.head.pitch = lookPitch;

		float wagSpeed = entity.isTamed() ? 0.55F : 0.3F;
		float wag = MathHelper.sin(animationProgress * wagSpeed) * 0.45F;

		if (entity.isInSittingPose()) {
			this.body.pitch = -0.5F;
			this.body.pivotY = 18.75F;
			this.head.pitch = lookPitch + 0.5F;
			this.frontRightLeg.pivotY = 19.2F;
			this.frontLeftLeg.pivotY = 19.2F;
			this.frontRightLeg.yScale = 1.3F;
			this.frontLeftLeg.yScale = 1.3F;
			this.backRightLeg.pitch = -1.5F;
			this.backLeftLeg.pitch = -1.5F;
			this.backRightLeg.pivotY = 22.5F;
			this.backLeftLeg.pivotY = 22.5F;
			this.backRightLeg.pivotZ = 3.0F;
			this.backLeftLeg.pivotZ = 3.0F;
		} else {
			float swing = MathHelper.cos(limbAngle * 0.6662F) * 1.4F * limbDistance;
			this.frontRightLeg.pitch = swing;
			this.backLeftLeg.pitch = swing;
			this.frontLeftLeg.pitch = -swing;
			this.backRightLeg.pitch = -swing;
			this.body.roll = MathHelper.sin(limbAngle * 0.6662F) * 0.06F * limbDistance;
			wag *= 1.0F + limbDistance;
		}

		if (entity.isBarking()) {
			// head thrown back for a howl-like bark
			this.head.pitch = lookPitch - 0.55F + MathHelper.sin(animationProgress * 1.6F) * 0.1F;
			this.rightEar.roll = 0.6F;
			this.leftEar.roll = -0.6F;
		}

		this.tail.yaw = wag;
		this.tailTip.yaw = wag * 0.6F;
	}
}
