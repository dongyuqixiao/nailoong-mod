package com.yuqixiaodong.nailong.client.model;

import com.yuqixiaodong.nailong.Nailoong;
import com.yuqixiaodong.nailong.entity.NaiKidEntity;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.util.math.MathHelper;

public class NaiKidModel extends SinglePartEntityModel<NaiKidEntity> {
	public static final EntityModelLayer LAYER = new EntityModelLayer(Nailoong.id("nai_kid"), "main");

	private final ModelPart root;
	private final ModelPart body;
	private final ModelPart rightArm;
	private final ModelPart leftArm;
	private final ModelPart rightLeg;
	private final ModelPart leftLeg;

	public NaiKidModel(ModelPart root) {
		this.root = root;
		this.body = root.getChild("body");
		this.rightArm = this.body.getChild("right_arm");
		this.leftArm = this.body.getChild("left_arm");
		this.rightLeg = root.getChild("right_leg");
		this.leftLeg = root.getChild("left_leg");
	}

	public static TexturedModelData getTexturedModelData() {
		ModelData modelData = new ModelData();
		ModelPartData root = modelData.getRoot();

		ModelPartData body = root.addChild(
			"body",
			ModelPartBuilder.create()
				.uv(0, 0).cuboid("crown", -3.0F, -13.1F, -3.0F, 6, 2, 6, new Dilation(0.2F, -0.1F, -0.1F), 0, 0)
				.uv(0, 10).cuboid("head_mid", -4.0F, -11.5F, -4.0F, 8, 5, 8, new Dilation(0.2F, -0.2F, -0.2F), 0, 10)
				.uv(0, 25).cuboid("torso_mid", -5.0F, -7.2F, -3.8F, 10, 4, 8, new Dilation(-0.1F, 0.2F, 0.3F), 0, 25)
				.uv(0, 39).cuboid("belly_rump", -5.5F, -3.5F, -4.5F, 11, 4, 10, new Dilation(0.0F, 0.0F, -0.1F), 0, 39)
				.uv(46, 0).cuboid("face_plate", -16.0F, -20.0F, -4.70F, 32, 22, 2, new Dilation(-12.3F, -8.7F, -0.75F), 46, 0),
			ModelTransform.pivot(0.0F, 20.8F, 0.0F)
		);

		body.addChild(
			"right_arm",
			ModelPartBuilder.create()
				.uv(46, 28).cuboid("arm_r", -2.2F, -0.5F, -1.5F, 3, 5, 3, new Dilation(-0.2F, 0.1F, -0.2F), 46, 28),
			ModelTransform.pivot(-4.8F, -6.5F, 0.0F)
		);

		body.addChild(
			"left_arm",
			ModelPartBuilder.create()
				.uv(62, 28).cuboid("arm_l", -0.8F, -0.5F, -1.5F, 3, 5, 3, new Dilation(-0.2F, 0.1F, -0.2F), 62, 28),
			ModelTransform.pivot(4.8F, -6.5F, 0.0F)
		);

		root.addChild(
			"right_leg",
			ModelPartBuilder.create()
				.uv(46, 40).cuboid("leg_r", -1.5F, 0.0F, -1.5F, 3, 3, 3, new Dilation(0.15F, 0.1F, 0.25F), 46, 40),
			ModelTransform.pivot(-2.5F, 20.8F, 0.0F)
		);

		root.addChild(
			"left_leg",
			ModelPartBuilder.create()
				.uv(62, 40).cuboid("leg_l", -1.5F, 0.0F, -1.5F, 3, 3, 3, new Dilation(0.15F, 0.1F, 0.25F), 62, 40),
			ModelTransform.pivot(2.5F, 20.8F, 0.0F)
		);

		return TexturedModelData.of(modelData, 128, 128);
	}

	@Override
	public ModelPart getPart() {
		return this.root;
	}

	@Override
	public void setAngles(
		NaiKidEntity entity,
		float limbAngle,
		float limbDistance,
		float animationProgress,
		float headYaw,
		float headPitch
	) {
		this.getPart().traverse().forEach(ModelPart::resetTransform);

		float legSwing = MathHelper.cos(limbAngle * 0.85F) * 0.95F * limbDistance;
		this.rightLeg.pitch = legSwing;
		this.leftLeg.pitch = -legSwing;

		float armSwing = MathHelper.cos(limbAngle * 0.85F) * 0.70F * limbDistance;
		this.rightArm.pitch = -armSwing;
		this.leftArm.pitch = armSwing;

		this.body.roll = MathHelper.sin(limbAngle * 0.85F) * 0.11F * limbDistance;
		this.body.yaw = MathHelper.clamp(headYaw, -35.0F, 35.0F) * 0.017453292F * 0.35F;

		byte state = entity.getActionState();
		switch (state) {
			case NaiKidEntity.ACTION_PEACH_CHARGE -> {
				this.body.pitch = 0.28F;
				this.rightArm.pitch = -0.95F + MathHelper.sin(animationProgress * 0.6F) * 0.2F;
				this.leftArm.pitch = -0.95F - MathHelper.sin(animationProgress * 0.6F) * 0.2F;
			}
			case NaiKidEntity.ACTION_CHEER -> {
				float wave = MathHelper.sin(animationProgress * 0.65F) * 0.22F;
				this.body.pivotY = 20.8F - Math.abs(MathHelper.sin(animationProgress * 0.45F)) * 1.4F;
				this.rightArm.pitch = -2.45F;
				this.rightArm.roll = -0.30F + wave;
				this.leftArm.pitch = -2.45F;
				this.leftArm.roll = 0.30F - wave;
			}
			case NaiKidEntity.ACTION_SPIT -> {
				this.body.pitch = -0.16F;
				this.body.xScale = 1.07F;
				this.body.zScale = 1.07F;
				this.rightArm.roll = 0.28F;
				this.leftArm.roll = -0.28F;
			}
			case NaiKidEntity.ACTION_ADMIRE -> {
				this.body.roll = 0.16F;
				this.body.pitch = 0.08F;
			}
			default -> {
				float idleBreath = MathHelper.sin(animationProgress * 0.12F) * 0.04F;
				this.rightArm.roll = 0.08F + idleBreath;
				this.leftArm.roll = -0.08F - idleBreath;
			}
		}
	}
}
