package com.yuqixiaodong.nailong.client.model;

import com.yuqixiaodong.nailong.Nailoong;
import com.yuqixiaodong.nailong.entity.DounaiEntity;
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

/**
 * Villager-height (31.2 model units = 1.95 blocks) sculpted 3D entity model for Dounai (豆奶),
 * matching models/豆奶三视图.jpg proportions with multi-layer torso curves, inward-tucked bob hair,
 * visible ears, and two-segment naturally curved arms.
 */
public class DounaiModel extends SinglePartEntityModel<DounaiEntity> {
	public static final EntityModelLayer LAYER = new EntityModelLayer(Nailoong.id("dounai"), "main");

	private final ModelPart wrapperRoot;
	private final ModelPart dounaiRoot;
	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart rightArm;
	private final ModelPart leftArm;
	private final ModelPart rightForearm;
	private final ModelPart leftForearm;
	private final ModelPart rightLeg;
	private final ModelPart leftLeg;

	public DounaiModel(ModelPart root) {
		this.wrapperRoot = root;
		this.dounaiRoot = root.getChild("dounai_root");
		this.body = this.dounaiRoot.getChild("body");
		this.head = this.body.getChild("head");
		this.rightArm = this.body.getChild("right_arm");
		this.leftArm = this.body.getChild("left_arm");
		this.rightForearm = this.rightArm.getChild("r_forearm");
		this.leftForearm = this.leftArm.getChild("l_forearm");
		this.rightLeg = this.dounaiRoot.getChild("right_leg");
		this.leftLeg = this.dounaiRoot.getChild("left_leg");
	}

	public static TexturedModelData getTexturedModelData() {
		ModelData modelData = new ModelData();
		ModelPartData wrapper = modelData.getRoot();

		ModelPartData root = wrapper.addChild(
			"dounai_root",
			ModelPartBuilder.create(),
			ModelTransform.pivot(0.0F, 24.0F, 0.0F)
		);

		ModelPartData body = root.addChild(
			"body",
			ModelPartBuilder.create()
				.uv(0, 0).cuboid("neck_core", -2.0000F, -12.8000F, -2.0000F, 4, 3, 4, new Dilation(-0.1500F, -0.2000F, -0.2500F), 0, 0)
				.uv(17, 0).cuboid("neck_ring", -2.5000F, -11.6000F, -2.0000F, 5, 2, 4, new Dilation(-0.1500F, -0.3000F, 0.0500F), 17, 0)
				.uv(36, 0).cuboid("t1_core", -4.0000F, -10.5000F, -2.5000F, 8, 2, 5, new Dilation(0.1000F, -0.1000F, 0.1000F), 36, 0)
				.uv(63, 0).cuboid("t1_fb", -3.0000F, -10.5000F, -3.0500F, 6, 2, 6, new Dilation(0.1000F, -0.1000F, 0.0500F), 63, 0)
				.uv(88, 0).cuboid("t2_core", -5.0000F, -8.7500F, -3.0000F, 10, 2, 6, new Dilation(-0.2000F, 0.0500F, 0.1000F), 88, 0)
				.uv(121, 0).cuboid("t2_front", -6.0000F, -9.7500F, -4.1750F, 12, 4, 2, new Dilation(-2.2000F, -0.9500F, -0.3250F), 121, 0)
				.uv(150, 0).cuboid("t2_back", -4.0000F, -8.7500F, 2.0500F, 8, 2, 2, new Dilation(-0.1000F, 0.0500F, -0.4500F), 150, 0)
				.uv(171, 0).cuboid("t3_core", -5.5000F, -6.8000F, -3.5000F, 11, 2, 7, new Dilation(-0.1000F, 0.1000F, 0.1000F), 171, 0)
				.uv(208, 0).cuboid("t3_front", -7.0000F, -7.8000F, -4.7750F, 14, 4, 2, new Dilation(-2.7000F, -0.9000F, -0.2250F), 208, 0)
				.uv(0, 10).cuboid("t3_back", -4.5000F, -6.8000F, 2.6250F, 9, 2, 2, new Dilation(0.0000F, 0.1000F, -0.3750F), 0, 10)
				.uv(23, 10).cuboid("t4_core", -6.0000F, -5.1500F, -3.9500F, 12, 3, 8, new Dilation(-0.2000F, -0.2500F, -0.1500F), 23, 10)
				.uv(64, 10).cuboid("t4_front", -8.0000F, -6.1500F, -5.0000F, 16, 5, 2, new Dilation(-3.4000F, -1.2500F, -0.1000F), 64, 10)
				.uv(101, 10).cuboid("t4_back", -5.0000F, -5.1500F, 3.0000F, 10, 3, 2, new Dilation(-0.2000F, -0.2500F, -0.2000F), 101, 10)
				.uv(126, 10).cuboid("t5_core", -5.5000F, -2.6500F, -3.4000F, 11, 2, 7, new Dilation(-0.2000F, -0.0500F, 0.0000F), 126, 10)
				.uv(163, 10).cuboid("t5_front", -7.0000F, -3.6500F, -4.5500F, 14, 4, 2, new Dilation(-2.9000F, -1.0500F, -0.1500F), 163, 10)
				.uv(196, 10).cuboid("t5_back", -4.5000F, -2.6500F, 2.6000F, 9, 2, 2, new Dilation(-0.2000F, -0.0500F, -0.2000F), 196, 10)
				.uv(219, 10).cuboid("t6_pelvis", -4.5000F, -1.2750F, -2.9000F, 9, 2, 6, new Dilation(-0.1000F, -0.3750F, -0.2000F), 219, 10)
				.uv(0, 22).cuboid("t6_fb", -5.0000F, -1.2750F, -3.4500F, 10, 2, 7, new Dilation(-1.9000F, -0.3750F, -0.1500F), 0, 22),
			ModelTransform.pivot(0.0F, -6.4F, 0.0F)
		);

		ModelPartData head = body.addChild(
			"head",
			ModelPartBuilder.create()
				.uv(35, 22).cuboid("head_chin", -4.0000F, -1.8000F, -4.1000F, 8, 2, 8, new Dilation(0.1000F, -0.2000F, -0.2000F), 35, 22)
				.uv(68, 22).cuboid("head_cheeks", -5.0000F, -5.0500F, -4.6500F, 10, 4, 9, new Dilation(0.1000F, -0.2500F, -0.2500F), 68, 22)
				.uv(107, 22).cuboid("head_cheeks_f", -4.0000F, -4.4000F, -5.2750F, 8, 3, 2, new Dilation(0.1000F, 0.1000F, -0.4250F), 107, 22)
				.uv(128, 22).cuboid("head_mid", -5.0000F, -8.4000F, -4.6500F, 10, 4, 9, new Dilation(0.2000F, -0.1000F, -0.1500F), 128, 22)
				.uv(167, 22).cuboid("head_brow", -4.5000F, -10.1000F, -4.2000F, 9, 2, 8, new Dilation(-0.1000F, 0.1000F, 0.0000F), 167, 22)
				.uv(0, 36).cuboid("face_plate", -24.0000F, -25.9000F, -5.2650F, 48, 42, 1, new Dilation(-19.4000F, -16.6000F, -0.2850F), 0, 36)
				.uv(99, 36).cuboid("ear_r_base", -6.5000F, -5.4000F, -0.9500F, 2, 3, 2, new Dilation(-0.3000F, 0.0500F, -0.0500F), 99, 36)
				.uv(108, 36).cuboid("ear_r_tip", -6.9250F, -4.9250F, -0.4500F, 1, 2, 1, new Dilation(0.0250F, 0.0750F, 0.0500F), 108, 36)
				.uv(113, 36).cuboid("ear_l_base", 4.5000F, -5.4000F, -0.9500F, 2, 3, 2, new Dilation(-0.3000F, 0.0500F, -0.0500F), 113, 36)
				.uv(122, 36).cuboid("ear_l_tip", 5.9250F, -4.9250F, -0.4500F, 1, 2, 1, new Dilation(0.0250F, 0.0750F, 0.0500F), 122, 36)
				.uv(127, 36).cuboid("hair_dome_top", -4.0000F, -13.2500F, -3.3000F, 8, 2, 7, new Dilation(-0.2000F, -0.4500F, 0.1000F), 127, 36)
				.uv(158, 36).cuboid("hair_dome_mid", -5.0000F, -12.2000F, -4.3500F, 10, 2, 9, new Dilation(0.1000F, -0.3000F, 0.0500F), 158, 36)
				.uv(197, 36).cuboid("hair_dome_base", -6.0000F, -10.8000F, -4.8000F, 12, 2, 10, new Dilation(0.0000F, -0.1000F, 0.1000F), 197, 36)
				.uv(242, 36).cuboid("hair_fringe_r", -5.6000F, -10.0750F, -5.1000F, 5, 2, 1, new Dilation(-0.2000F, -0.2750F, 0.0000F), 242, 36)
				.uv(0, 80).cuboid("hair_fringe_l", 1.5000F, -10.0750F, -5.1000F, 4, 2, 1, new Dilation(-0.1000F, -0.2750F, 0.0000F), 0, 80)
				.uv(11, 80).cuboid("hair_temple_r", -6.4500F, -9.4500F, -2.4000F, 2, 4, 4, new Dilation(-0.2500F, -0.1500F, -0.2000F), 11, 80)
				.uv(24, 80).cuboid("hair_temple_l", 4.4500F, -9.4500F, -2.4000F, 2, 4, 4, new Dilation(-0.2500F, -0.1500F, -0.2000F), 24, 80)
				.uv(63, 80).cuboid("hair_back_up", -6.0000F, -9.2000F, 0.9000F, 12, 5, 5, new Dilation(0.0000F, 0.0000F, -0.2000F), 63, 80)
				.uv(98, 80).cuboid("hair_back_mid", -6.0000F, -4.2500F, 1.4000F, 12, 3, 4, new Dilation(-0.2000F, 0.1500F, 0.1000F), 98, 80)
				.uv(131, 80).cuboid("hair_back_hem", -5.5000F, -1.7000F, 1.2500F, 11, 2, 4, new Dilation(-0.1000F, -0.4000F, -0.2500F), 131, 80)
				.uv(162, 80).cuboid("hair_back_pad", -5.0000F, -8.6000F, 4.4500F, 10, 7, 2, new Dilation(-0.5000F, 0.0000F, -0.4500F), 162, 80),
			ModelTransform.pivot(0.0F, -12.0F, 0.0F)
		);

		head.addChild(
			"hair_curtain_r",
			ModelPartBuilder.create()
				.uv(37, 80).cuboid("curtain_r", -1.0500F, -2.8000F, -2.3750F, 2, 9, 4, new Dilation(-0.0500F, 0.1000F, -0.1750F), 37, 80),
			ModelTransform.of(-5.1F, -6.5F, -2.9F, 0.0F, 0.0F, -0.11F)
		);

		head.addChild(
			"hair_curtain_l",
			ModelPartBuilder.create()
				.uv(50, 80).cuboid("curtain_l", -0.9500F, -2.8000F, -2.3750F, 2, 9, 4, new Dilation(-0.0500F, 0.1000F, -0.1750F), 50, 80),
			ModelTransform.of(5.1F, -6.5F, -2.9F, 0.0F, 0.0F, 0.11F)
		);

		ModelPartData rightArm = body.addChild(
			"right_arm",
			ModelPartBuilder.create()
				.uv(187, 80).cuboid("r_upper_arm", -1.5000F, -0.2000F, -1.5000F, 3, 5, 3, new Dilation(-0.3000F, -0.3000F, -0.3000F), 187, 80),
			ModelTransform.of(-3.95F, -8.8F, -0.1F, 0.06F, 0.0F, 0.40F)
		);
		rightArm.addChild(
			"r_forearm",
			ModelPartBuilder.create()
				.uv(200, 80).cuboid("r_forearm", -1.0000F, -0.1750F, -1.0000F, 2, 3, 2, new Dilation(0.1500F, 0.1750F, 0.1500F), 200, 80)
				.uv(209, 80).cuboid("r_hand", -2.0000F, 1.7500F, -2.0000F, 4, 4, 4, new Dilation(-0.8000F, -0.9500F, -0.8000F), 209, 80),
			ModelTransform.of(0.0F, 4.1F, 0.0F, -0.22F, 0.0F, -0.66F)
		);

		ModelPartData leftArm = body.addChild(
			"left_arm",
			ModelPartBuilder.create()
				.uv(226, 80).cuboid("l_upper_arm", -1.5000F, -0.2000F, -1.5000F, 3, 5, 3, new Dilation(-0.3000F, -0.3000F, -0.3000F), 226, 80),
			ModelTransform.of(3.95F, -8.8F, -0.1F, 0.06F, 0.0F, -0.40F)
		);
		leftArm.addChild(
			"l_forearm",
			ModelPartBuilder.create()
				.uv(239, 80).cuboid("l_forearm", -1.0000F, -0.1750F, -1.0000F, 2, 3, 2, new Dilation(0.1500F, 0.1750F, 0.1500F), 239, 80)
				.uv(0, 94).cuboid("l_hand", -2.0000F, 1.7500F, -2.0000F, 4, 4, 4, new Dilation(-0.8000F, -0.9500F, -0.8000F), 0, 94),
			ModelTransform.of(0.0F, 4.1F, 0.0F, -0.22F, 0.0F, 0.66F)
		);

		ModelPartData rightLeg = root.addChild(
			"right_leg",
			ModelPartBuilder.create()
				.uv(17, 94).cuboid("r_thigh", -1.5000F, -0.0500F, -1.5000F, 3, 3, 3, new Dilation(0.0500F, 0.2500F, 0.0500F), 17, 94)
				.uv(30, 94).cuboid("r_shin", -1.5000F, 3.1000F, -1.5000F, 3, 2, 3, new Dilation(-0.1500F, 0.1000F, -0.1500F), 30, 94),
			ModelTransform.pivot(-2.85F, -6.4F, 0.2F)
		);
		rightLeg.addChild(
			"right_foot",
			ModelPartBuilder.create()
				.uv(43, 94).cuboid("r_foot_sole", -1.5000F, -1.7500F, -3.4000F, 3, 2, 5, new Dilation(0.1500F, -0.2500F, 0.1000F), 43, 94)
				.uv(60, 94).cuboid("r_foot_toe", -1.5000F, -1.1500F, -4.7000F, 3, 1, 2, new Dilation(-0.1000F, 0.1000F, -0.4000F), 60, 94)
				.uv(71, 94).cuboid("r_foot_instep", -1.5000F, -2.1500F, -2.6000F, 3, 1, 4, new Dilation(-0.2500F, 0.0000F, -0.1000F), 71, 94),
			ModelTransform.of(0.0F, 6.4F, 0.0F, 0.0F, 0.10F, 0.0F)
		);

		ModelPartData leftLeg = root.addChild(
			"left_leg",
			ModelPartBuilder.create()
				.uv(86, 94).cuboid("l_thigh", -1.5000F, -0.0500F, -1.5000F, 3, 3, 3, new Dilation(0.0500F, 0.2500F, 0.0500F), 86, 94)
				.uv(99, 94).cuboid("l_shin", -1.5000F, 3.1000F, -1.5000F, 3, 2, 3, new Dilation(-0.1500F, 0.1000F, -0.1500F), 99, 94),
			ModelTransform.pivot(2.85F, -6.4F, 0.2F)
		);
		leftLeg.addChild(
			"left_foot",
			ModelPartBuilder.create()
				.uv(112, 94).cuboid("l_foot_sole", -1.5000F, -1.7500F, -3.4000F, 3, 2, 5, new Dilation(0.1500F, -0.2500F, 0.1000F), 112, 94)
				.uv(129, 94).cuboid("l_foot_toe", -1.5000F, -1.1500F, -4.7000F, 3, 1, 2, new Dilation(-0.1000F, 0.1000F, -0.4000F), 129, 94)
				.uv(140, 94).cuboid("l_foot_instep", -1.5000F, -2.1500F, -2.6000F, 3, 1, 4, new Dilation(-0.2500F, 0.0000F, -0.1000F), 140, 94),
			ModelTransform.of(0.0F, 6.4F, 0.0F, 0.0F, -0.10F, 0.0F)
		);

		return TexturedModelData.of(modelData, 256, 256);
	}

	@Override
	public ModelPart getPart() {
		return this.wrapperRoot;
	}

	@Override
	public void setAngles(
		DounaiEntity entity,
		float limbAngle,
		float limbDistance,
		float animationProgress,
		float headYaw,
		float headPitch
	) {
		this.getPart().traverse().forEach(ModelPart::resetTransform);

		this.head.yaw = MathHelper.clamp(headYaw, -38.0F, 38.0F) * 0.017453292F;
		this.head.pitch = MathHelper.clamp(headPitch, -24.0F, 24.0F) * 0.017453292F;

		float legSwing = MathHelper.cos(limbAngle * 0.72F) * 0.75F * limbDistance;
		this.rightLeg.pitch = legSwing;
		this.leftLeg.pitch = -legSwing;

		float armSwing = MathHelper.cos(limbAngle * 0.72F) * 0.55F * limbDistance;
		float idleBreath = MathHelper.sin(animationProgress * 0.10F) * 0.035F;
		this.rightArm.pitch += -armSwing;
		this.leftArm.pitch += armSwing;
		this.rightArm.roll += idleBreath;
		this.leftArm.roll += -idleBreath;

		this.body.roll = MathHelper.sin(limbAngle * 0.72F) * 0.045F * limbDistance;
		this.body.pivotY = -6.4F - Math.abs(MathHelper.sin(limbAngle * 0.72F)) * 0.45F * limbDistance;

		switch (entity.getActionState()) {
			case DounaiEntity.ACTION_HAPPY -> {
				float bounce = Math.abs(MathHelper.sin(animationProgress * 0.42F)) * 1.25F;
				this.dounaiRoot.pivotY = 24.0F - bounce;
				this.rightArm.pitch = -1.65F + MathHelper.sin(animationProgress * 0.55F) * 0.25F;
				this.leftArm.pitch = -1.65F - MathHelper.sin(animationProgress * 0.55F) * 0.25F;
				this.rightArm.roll = 0.55F;
				this.leftArm.roll = -0.55F;
				this.rightForearm.roll = -0.25F;
				this.leftForearm.roll = 0.25F;
			}
			case DounaiEntity.ACTION_CHEEKY -> {
				float shrug = MathHelper.sin(animationProgress * 0.58F) * 0.16F;
				this.head.roll = 0.20F;
				this.body.yaw = MathHelper.sin(animationProgress * 0.35F) * 0.11F;
				this.rightArm.pitch = -0.72F + shrug;
				this.leftArm.pitch = -0.72F - shrug;
				this.rightArm.roll = 0.62F;
				this.leftArm.roll = -0.62F;
				this.rightForearm.roll = -0.45F;
				this.leftForearm.roll = 0.45F;
			}
			case DounaiEntity.ACTION_SPLASH -> {
				this.body.pitch = 0.16F;
				this.rightArm.pitch = -1.35F;
				this.leftArm.pitch = -1.35F;
				this.rightForearm.pitch = -0.15F;
				this.leftForearm.pitch = -0.15F;
			}
			default -> {
			}
		}
	}
}
