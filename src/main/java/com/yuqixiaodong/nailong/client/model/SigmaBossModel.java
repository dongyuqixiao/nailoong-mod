package com.yuqixiaodong.nailong.client.model;

import com.yuqixiaodong.nailong.Nailoong;
import com.yuqixiaodong.nailong.entity.SigmaBossEntity;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;

/**
 * 猛奶-Sigma 3.2 格双形态共用骨架模型（严格对齐 models/sigma_boss.bbmodel 与 256×256 双贴图）。
 */
public class SigmaBossModel extends EntityModel<SigmaBossEntity> {
	public static final EntityModelLayer LAYER = new EntityModelLayer(Nailoong.id("sigma_boss"), "main");
	private static final float DEG = (float) (Math.PI / 180.0);

	private final ModelPart root;
	private final ModelPart pelvis;
	private final ModelPart torso;
	private final ModelPart head;
	private final ModelPart headNormal;
	private final ModelPart headEnraged;
	private final ModelPart headGlow;
	private final ModelPart chestCore;
	private final ModelPart backCrystals;
	private final ModelPart leftArm;
	private final ModelPart leftShoulderCrystals;
	private final ModelPart leftForearm;
	private final ModelPart leftFistCrystals;
	private final ModelPart rightArm;
	private final ModelPart rightShoulderCrystals;
	private final ModelPart rightForearm;
	private final ModelPart rightFistCrystals;
	private final ModelPart leftLeg;
	private final ModelPart leftShin;
	private final ModelPart leftShinCrystals;
	private final ModelPart leftThighCrystal;
	private final ModelPart rightLeg;
	private final ModelPart rightShin;
	private final ModelPart rightShinCrystals;
	private final ModelPart rightThighCrystal;

	private boolean phase2;

	public SigmaBossModel(ModelPart root) {
		this.root = root.getChild("root");
		this.pelvis = this.root.getChild("pelvis");
		this.torso = this.pelvis.getChild("torso");
		this.head = this.torso.getChild("head");
		this.headNormal = this.head.getChild("head_normal");
		this.headEnraged = this.head.getChild("head_enraged");
		this.headGlow = this.head.getChild("head_glow");
		this.chestCore = this.torso.getChild("chest_core");
		this.backCrystals = this.torso.getChild("back_crystals");
		this.leftArm = this.torso.getChild("left_arm");
		this.leftShoulderCrystals = this.leftArm.getChild("left_shoulder_crystals");
		this.leftForearm = this.leftArm.getChild("left_forearm");
		this.leftFistCrystals = this.leftForearm.getChild("left_fist_crystals");
		this.rightArm = this.torso.getChild("right_arm");
		this.rightShoulderCrystals = this.rightArm.getChild("right_shoulder_crystals");
		this.rightForearm = this.rightArm.getChild("right_forearm");
		this.rightFistCrystals = this.rightForearm.getChild("right_fist_crystals");
		this.leftLeg = this.pelvis.getChild("left_leg");
		this.leftShin = this.leftLeg.getChild("left_shin");
		this.leftShinCrystals = this.leftShin.getChild("left_shin_crystals");
		this.leftThighCrystal = this.leftLeg.getChild("left_thigh_crystal");
		this.rightLeg = this.pelvis.getChild("right_leg");
		this.rightShin = this.rightLeg.getChild("right_shin");
		this.rightShinCrystals = this.rightShin.getChild("right_shin_crystals");
		this.rightThighCrystal = this.rightLeg.getChild("right_thigh_crystal");
	}

	public static TexturedModelData getTexturedModelData() {
		ModelData modelData = new ModelData();
		ModelPartData root = modelData.getRoot().addChild("root",
			ModelPartBuilder.create(),
			ModelTransform.pivot(0f, 24f, 0f));
		ModelPartData pelvis = root.addChild("pelvis",
			ModelPartBuilder.create()
			.uv(1, 1).cuboid(-7.4f, -3.5f, -4.5f, 14.8f, 7f, 9f)
			.uv(50, 1).cuboid(0.2f, -1.6f, 1.4f, 6.8f, 5.8f, 4.2f, new Dilation(0.1f))
			.uv(75, 1).cuboid(-7f, -1.6f, 1.4f, 6.8f, 5.8f, 4.2f, new Dilation(0.1f))
			.uv(100, 1).cuboid(-3.4f, -1f, -4.75f, 6.8f, 4.6f, 1.6f),
			ModelTransform.pivot(0f, -18f, 0f));
		ModelPartData torso = pelvis.addChild("torso",
			ModelPartBuilder.create()
			.uv(119, 1).cuboid(-7.5f, -8.5f, -4.8f, 15f, 8.6f, 9.5f)
			.uv(170, 1).cuboid(-4.8f, -8f, -5.5f, 9.6f, 8.1f, 1.6f)
			.uv(1, 21).cuboid(-10.6f, -18f, -5.8f, 21.2f, 10.6f, 11.4f)
			.uv(70, 21).cuboid(0.4f, -17f, -7.7f, 9.3f, 7.6f, 2.8f, new Dilation(0.15f))
			.uv(97, 21).cuboid(-9.7f, -17f, -7.7f, 9.3f, 7.6f, 2.8f, new Dilation(0.15f))
			.uv(124, 21).cuboid(-8.8f, -20.5f, -3f, 17.6f, 3.6f, 8f)
			.uv(177, 21).cuboid(2.8f, -21.4f, -2.5f, 6.5f, 3f, 6.8f)
			.uv(206, 21).cuboid(-9.3f, -21.4f, -2.5f, 6.5f, 3f, 6.8f)
			.uv(1, 45).cuboid(0.8f, -17.2f, 3.7f, 9.8f, 9.5f, 3.3f, new Dilation(0.1f))
			.uv(30, 45).cuboid(-10.6f, -17.2f, 3.7f, 9.8f, 9.5f, 3.3f, new Dilation(0.1f))
			.uv(59, 45).cuboid(-3f, -10.5f, 3.3f, 6f, 8f, 2.4f)
			.uv(78, 45).cuboid(6.5f, -9.2f, -4.2f, 3.2f, 8f, 8.2f)
			.uv(105, 45).cuboid(-9.7f, -9.2f, -4.2f, 3.2f, 8f, 8.2f),
			ModelTransform.pivot(0f, -3f, 0f));
		ModelPartData head = torso.addChild("head",
			ModelPartBuilder.create(),
			ModelTransform.pivot(0f, -20.6f, -0.8f));
		head.addChild("head_normal",
			ModelPartBuilder.create()
			.uv(203, 127).cuboid(-4.3f, -1.5f, -3.5f, 8.6f, 2.2f, 7.6f)
			.uv(1, 176).cuboid(-3.6f, -1.8f, -4.3f, 7.2f, 1.9f, 7.6f, new Dilation(0.05f))
			.uv(34, 176).cuboid(-4.7f, -5.6f, -4.15f, 9.4f, 4.2f, 7.9f, new Dilation(0.08f))
			.uv(71, 176).cuboid(-5.2f, -4.7f, -3.4f, 10.4f, 3f, 6.4f, new Dilation(0.05f))
			.uv(108, 176).cuboid(-4.5f, -8.3f, -4.45f, 9f, 7f, 8.6f)
			.uv(145, 176).cuboid(-4.1f, -9.6f, -4.05f, 8.2f, 2.2f, 7.9f, new Dilation(0.06f))
			.uv(180, 176).cuboid(-3.4f, -10.8f, -3.35f, 6.8f, 1.8f, 6.7f, new Dilation(0.04f))
			.uv(209, 176).cuboid(-2.2f, -11.5f, -2.2f, 4.4f, 1.1f, 4.5f)
			.uv(230, 176).cuboid(-3.9f, -8.2f, 3.35f, 7.8f, 6.8f, 1.85f, new Dilation(0.08f))
			.uv(1, 127).cuboid("head_normal_face", -24f, -27.65f, -5.5f, 48, 46, 2, new Dilation(-19.75f, -19f, -0.96f), 1, 127),
			ModelTransform.pivot(0f, 0f, 0f));
		head.addChild("head_enraged",
			ModelPartBuilder.create()
			.uv(203, 127).cuboid(-4.3f, -1.5f, -3.5f, 8.6f, 2.2f, 7.6f)
			.uv(1, 176).cuboid(-3.6f, -1.8f, -4.3f, 7.2f, 1.9f, 7.6f, new Dilation(0.05f))
			.uv(34, 176).cuboid(-4.7f, -5.6f, -4.15f, 9.4f, 4.2f, 7.9f, new Dilation(0.08f))
			.uv(71, 176).cuboid(-5.2f, -4.7f, -3.4f, 10.4f, 3f, 6.4f, new Dilation(0.05f))
			.uv(108, 176).cuboid(-4.5f, -8.3f, -4.45f, 9f, 7f, 8.6f)
			.uv(145, 176).cuboid(-4.1f, -9.6f, -4.05f, 8.2f, 2.2f, 7.9f, new Dilation(0.06f))
			.uv(180, 176).cuboid(-3.4f, -10.8f, -3.35f, 6.8f, 1.8f, 6.7f, new Dilation(0.04f))
			.uv(209, 176).cuboid(-2.2f, -11.5f, -2.2f, 4.4f, 1.1f, 4.5f)
			.uv(230, 176).cuboid(-3.9f, -8.2f, 3.35f, 7.8f, 6.8f, 1.85f, new Dilation(0.08f))
			.uv(102, 127).cuboid("head_enraged_face", -24f, -27.65f, -5.5f, 48, 46, 2, new Dilation(-19.75f, -19f, -0.96f), 102, 127),
			ModelTransform.pivot(0f, 0f, 0f));
		head.addChild("head_glow",
			ModelPartBuilder.create()
			.uv(1, 94).cuboid("hg_face", -24f, -27.65f, -5.55f, 48, 46, 2, new Dilation(-19.75f, -19f, -0.96f), 1, 94),
			ModelTransform.pivot(0f, 0f, 0f));
		ModelPartData chest_core = torso.addChild("chest_core",
			ModelPartBuilder.create()
			.uv(33, 1).cuboid(-2.2f, -2.2f, -0.7f, 4.4f, 4.4f, 1.3f),
			ModelTransform.pivot(0f, -12.9f, -7.95f));
		chest_core.addChild("cc_diamond",
			ModelPartBuilder.create()
			.uv(48, 1).cuboid(-1.9f, -1.9f, -0.55f, 3.8f, 3.8f, 1f),
			ModelTransform.of(0f, 0f, -0.5f, 0f, 0f, 45f * DEG));
		chest_core.addChild("cc_ray_u",
			ModelPartBuilder.create()
			.uv(59, 1).cuboid(-0.75f, -5.6f, -0.35f, 1.5f, 5.6f, 0.75f),
			ModelTransform.pivot(0f, 0f, -0.25f));
		chest_core.addChild("cc_ray_d",
			ModelPartBuilder.create()
			.uv(66, 1).cuboid(-0.75f, -6.8f, -0.35f, 1.5f, 6.8f, 0.75f),
			ModelTransform.of(0f, 0f, -0.25f, 0f, 0f, 180f * DEG));
		chest_core.addChild("cc_ray_l",
			ModelPartBuilder.create()
			.uv(73, 1).cuboid(-0.6f, -5.2f, -0.35f, 1.2f, 5.2f, 0.75f),
			ModelTransform.of(0f, 0f, -0.25f, 0f, 0f, -90f * DEG));
		chest_core.addChild("cc_ray_r",
			ModelPartBuilder.create()
			.uv(80, 1).cuboid(-0.6f, -5.2f, -0.35f, 1.2f, 5.2f, 0.75f),
			ModelTransform.of(0f, 0f, -0.25f, 0f, 0f, 90f * DEG));
		chest_core.addChild("cc_ray_lu",
			ModelPartBuilder.create()
			.uv(87, 1).cuboid(-0.6f, -6.2f, -0.35f, 1.2f, 6.2f, 0.75f),
			ModelTransform.of(0f, 0f, -0.25f, 0f, 0f, -42f * DEG));
		chest_core.addChild("cc_ray_ru",
			ModelPartBuilder.create()
			.uv(94, 1).cuboid(-0.6f, -6.2f, -0.35f, 1.2f, 6.2f, 0.75f),
			ModelTransform.of(0f, 0f, -0.25f, 0f, 0f, 42f * DEG));
		chest_core.addChild("cc_ray_ld",
			ModelPartBuilder.create()
			.uv(101, 1).cuboid(-0.55f, -6.2f, -0.35f, 1.1f, 6.2f, 0.75f),
			ModelTransform.of(0f, 0f, -0.25f, 0f, 0f, -138f * DEG));
		chest_core.addChild("cc_ray_rd",
			ModelPartBuilder.create()
			.uv(108, 1).cuboid(-0.55f, -6.2f, -0.35f, 1.1f, 6.2f, 0.75f),
			ModelTransform.of(0f, 0f, -0.25f, 0f, 0f, 138f * DEG));
		ModelPartData back_crystals = torso.addChild("back_crystals",
			ModelPartBuilder.create(),
			ModelTransform.pivot(0f, -14f, 6f));
		back_crystals.addChild("dc_spine_top",
			ModelPartBuilder.create()
			.uv(115, 1).cuboid(-2.1f, -6.324f, -1.7f, 4.2f, 6.936f, 3.4f)
			.uv(134, 1).cuboid(-1.512f, -8.976f, -1.224f, 3.024f, 3.264f, 2.448f)
			.uv(149, 1).cuboid(-0.798f, -11.424f, -0.646f, 1.596f, 2.856f, 1.292f),
			ModelTransform.of(0f, -3.8f, 1f, -20f * DEG, 0f, 0f));
		back_crystals.addChild("dc_spine_mid",
			ModelPartBuilder.create()
			.uv(158, 1).cuboid(-1.9f, -4.712f, -1.6f, 3.8f, 5.168f, 3.2f)
			.uv(175, 1).cuboid(-1.368f, -6.688f, -1.152f, 2.736f, 2.432f, 2.304f)
			.uv(188, 1).cuboid(-0.722f, -8.512f, -0.608f, 1.444f, 2.128f, 1.216f),
			ModelTransform.of(0f, 0.6f, 1.2f, -32f * DEG, 0f, 0f));
		back_crystals.addChild("dc_spine_low",
			ModelPartBuilder.create()
			.uv(197, 1).cuboid(-1.5f, -3.348f, -1.3f, 3f, 3.672f, 2.6f)
			.uv(210, 1).cuboid(-1.08f, -4.752f, -0.936f, 2.16f, 1.728f, 1.872f)
			.uv(221, 1).cuboid(-0.57f, -6.048f, -0.494f, 1.14f, 1.512f, 0.988f),
			ModelTransform.of(0f, 4.6f, 0.3f, -38f * DEG, 0f, 0f));
		back_crystals.addChild("dc_l_mega",
			ModelPartBuilder.create()
			.uv(228, 1).cuboid(-2.3f, -8.06f, -1.9f, 4.6f, 8.84f, 3.8f)
			.uv(1, 15).cuboid(-1.656f, -11.44f, -1.368f, 3.312f, 4.16f, 2.736f)
			.uv(16, 15).cuboid(-0.874f, -14.56f, -0.722f, 1.748f, 3.64f, 1.444f),
			ModelTransform.of(4.4f, -3f, 0.8f, -26f * DEG, 14f * DEG, 22f * DEG));
		back_crystals.addChild("dc_r_mega",
			ModelPartBuilder.create()
			.uv(25, 15).cuboid(-2.3f, -8.06f, -1.9f, 4.6f, 8.84f, 3.8f)
			.uv(44, 15).cuboid(-1.656f, -11.44f, -1.368f, 3.312f, 4.16f, 2.736f)
			.uv(59, 15).cuboid(-0.874f, -14.56f, -0.722f, 1.748f, 3.64f, 1.444f),
			ModelTransform.of(-4.4f, -3f, 0.8f, -26f * DEG, -14f * DEG, -22f * DEG));
		back_crystals.addChild("dc_l_high",
			ModelPartBuilder.create()
			.uv(68, 15).cuboid(-1.95f, -6.448f, -1.6f, 3.9f, 7.072f, 3.2f)
			.uv(85, 15).cuboid(-1.404f, -9.152f, -1.152f, 2.808f, 3.328f, 2.304f)
			.uv(98, 15).cuboid(-0.741f, -11.648f, -0.608f, 1.482f, 2.912f, 1.216f),
			ModelTransform.of(7f, -1.6f, 0.6f, -22f * DEG, 22f * DEG, 38f * DEG));
		back_crystals.addChild("dc_r_high",
			ModelPartBuilder.create()
			.uv(107, 15).cuboid(-1.95f, -6.448f, -1.6f, 3.9f, 7.072f, 3.2f)
			.uv(124, 15).cuboid(-1.404f, -9.152f, -1.152f, 2.808f, 3.328f, 2.304f)
			.uv(137, 15).cuboid(-0.741f, -11.648f, -0.608f, 1.482f, 2.912f, 1.216f),
			ModelTransform.of(-7f, -1.6f, 0.6f, -22f * DEG, -22f * DEG, -38f * DEG));
		back_crystals.addChild("dc_l_mid",
			ModelPartBuilder.create()
			.uv(146, 15).cuboid(-1.7f, -5.456f, -1.45f, 3.4f, 5.984f, 2.9f)
			.uv(161, 15).cuboid(-1.224f, -7.744f, -1.044f, 2.448f, 2.816f, 2.088f)
			.uv(174, 15).cuboid(-0.646f, -9.856f, -0.551f, 1.292f, 2.464f, 1.102f),
			ModelTransform.of(5.8f, 1.8f, 0.8f, -40f * DEG, 18f * DEG, 30f * DEG));
		back_crystals.addChild("dc_r_mid",
			ModelPartBuilder.create()
			.uv(183, 15).cuboid(-1.7f, -5.456f, -1.45f, 3.4f, 5.984f, 2.9f)
			.uv(198, 15).cuboid(-1.224f, -7.744f, -1.044f, 2.448f, 2.816f, 2.088f)
			.uv(211, 15).cuboid(-0.646f, -9.856f, -0.551f, 1.292f, 2.464f, 1.102f),
			ModelTransform.of(-5.8f, 1.8f, 0.8f, -40f * DEG, -18f * DEG, -30f * DEG));
		back_crystals.addChild("dc_l_low",
			ModelPartBuilder.create()
			.uv(220, 15).cuboid(-1.4f, -3.844f, -1.25f, 2.8f, 4.216f, 2.5f)
			.uv(233, 15).cuboid(-1.008f, -5.456f, -0.9f, 2.016f, 1.984f, 1.8f)
			.uv(244, 15).cuboid(-0.532f, -6.944f, -0.475f, 1.064f, 1.736f, 0.95f),
			ModelTransform.of(4f, 4.6f, 0.2f, -46f * DEG, 14f * DEG, 24f * DEG));
		back_crystals.addChild("dc_r_low",
			ModelPartBuilder.create()
			.uv(1, 29).cuboid(-1.4f, -3.844f, -1.25f, 2.8f, 4.216f, 2.5f)
			.uv(14, 29).cuboid(-1.008f, -5.456f, -0.9f, 2.016f, 1.984f, 1.8f)
			.uv(25, 29).cuboid(-0.532f, -6.944f, -0.475f, 1.064f, 1.736f, 0.95f),
			ModelTransform.of(-4f, 4.6f, 0.2f, -46f * DEG, -14f * DEG, -24f * DEG));
		back_crystals.addChild("dc_l_blade",
			ModelPartBuilder.create()
			.uv(32, 29).cuboid(-1.6f, -5.332f, -1.35f, 3.2f, 5.848f, 2.7f)
			.uv(47, 29).cuboid(-1.152f, -7.568f, -0.972f, 2.304f, 2.752f, 1.944f)
			.uv(58, 29).cuboid(-0.608f, -9.632f, -0.513f, 1.216f, 2.408f, 1.026f),
			ModelTransform.of(8.8f, -3.4f, -0.5f, -14f * DEG, 16f * DEG, 52f * DEG));
		back_crystals.addChild("dc_r_blade",
			ModelPartBuilder.create()
			.uv(67, 29).cuboid(-1.6f, -5.332f, -1.35f, 3.2f, 5.848f, 2.7f)
			.uv(82, 29).cuboid(-1.152f, -7.568f, -0.972f, 2.304f, 2.752f, 1.944f)
			.uv(93, 29).cuboid(-0.608f, -9.632f, -0.513f, 1.216f, 2.408f, 1.026f),
			ModelTransform.of(-8.8f, -3.4f, -0.5f, -14f * DEG, -16f * DEG, -52f * DEG));

		ModelPartData left_arm = torso.addChild("left_arm",
			ModelPartBuilder.create()
			.uv(1, 85).cuboid(-0.6f, -3.6f, -4.4f, 8.4f, 7.6f, 8.8f, new Dilation(0.15f))
			.uv(38, 85).cuboid(0.8f, 2.5f, -3.8f, 7f, 9.2f, 7.6f),
			ModelTransform.pivot(11.2f, -16.2f, 0f));
		ModelPartData left_shoulder_crystals = left_arm.addChild("left_shoulder_crystals",
			ModelPartBuilder.create(),
			ModelTransform.pivot(5f, -3.2f, 0f));
		left_shoulder_crystals.addChild("left_sc1",
			ModelPartBuilder.create()
			.uv(102, 29).cuboid(-1.8f, -5.332f, -1.6f, 3.6f, 5.848f, 3.2f)
			.uv(119, 29).cuboid(-1.296f, -7.568f, -1.152f, 2.592f, 2.752f, 2.304f)
			.uv(132, 29).cuboid(-0.684f, -9.632f, -0.608f, 1.368f, 2.408f, 1.216f),
			ModelTransform.of(1.2f, -0.5f, 0.2f, -10f * DEG, 10f * DEG, 38f * DEG));
		left_shoulder_crystals.addChild("left_sc2",
			ModelPartBuilder.create()
			.uv(141, 29).cuboid(-1.35f, -3.968f, -1.3f, 2.7f, 4.352f, 2.6f)
			.uv(154, 29).cuboid(-0.972f, -5.632f, -0.936f, 1.944f, 2.048f, 1.872f)
			.uv(163, 29).cuboid(-0.513f, -7.168f, -0.494f, 1.026f, 1.792f, 0.988f),
			ModelTransform.of(2.2f, 1.4f, -1.2f, 12f * DEG, -14f * DEG, 58f * DEG));
		left_shoulder_crystals.addChild("left_sc3",
			ModelPartBuilder.create()
			.uv(170, 29).cuboid(-1.4f, -4.216f, -1.3f, 2.8f, 4.624f, 2.6f)
			.uv(183, 29).cuboid(-1.008f, -5.984f, -0.936f, 2.016f, 2.176f, 1.872f)
			.uv(194, 29).cuboid(-0.532f, -7.616f, -0.494f, 1.064f, 1.904f, 0.988f),
			ModelTransform.of(1.8f, 1.2f, 2f, -26f * DEG, 18f * DEG, 48f * DEG));
		ModelPartData left_forearm = left_arm.addChild("left_forearm",
			ModelPartBuilder.create()
			.uv(69, 85).cuboid(-3.8f, -0.5f, -3.6f, 7.6f, 8.2f, 7.2f)
			.uv(102, 85).cuboid(-4.3f, 7.2f, -4.3f, 8.6f, 6.6f, 8.6f)
			.uv(139, 85).cuboid(-5.6f, 8.4f, -2.8f, 2.4f, 3.8f, 2.8f),
			ModelTransform.pivot(4.4f, 11.2f, 0.2f));
		ModelPartData left_fist_crystals = left_forearm.addChild("left_fist_crystals",
			ModelPartBuilder.create()
			.uv(201, 29).cuboid(-5f, -0.5f, -5f, 10f, 8.2f, 10f)
			.uv(1, 49).cuboid(-6.2f, 0.8f, -3.4f, 3.2f, 4.6f, 3.6f)
			.uv(18, 49).cuboid(-4.5f, 2.8f, -5.9f, 9f, 4.2f, 2f),
			ModelTransform.pivot(0f, 7f, 0f));
		left_fist_crystals.addChild("left_fs1",
			ModelPartBuilder.create()
			.uv(41, 49).cuboid(-1.5f, -4.464f, -1.45f, 3f, 4.896f, 2.9f)
			.uv(54, 49).cuboid(-1.08f, -6.336f, -1.044f, 2.16f, 2.304f, 2.088f)
			.uv(67, 49).cuboid(-0.57f, -8.064f, -0.551f, 1.14f, 2.016f, 1.102f),
			ModelTransform.of(4.3f, -3f, -0.2f, 0f, 0f, 42f * DEG));
		left_fist_crystals.addChild("left_fs2",
			ModelPartBuilder.create()
			.uv(76, 49).cuboid(-1.35f, -3.844f, -1.3f, 2.7f, 4.216f, 2.6f)
			.uv(89, 49).cuboid(-0.972f, -5.456f, -0.936f, 1.944f, 1.984f, 1.872f)
			.uv(98, 49).cuboid(-0.513f, -6.944f, -0.494f, 1.026f, 1.736f, 0.988f),
			ModelTransform.of(4.1f, 0.8f, 1.8f, -20f * DEG, 0f, 58f * DEG));
		left_fist_crystals.addChild("left_fs3",
			ModelPartBuilder.create()
			.uv(105, 49).cuboid(-1.2f, -3.224f, -1.2f, 2.4f, 3.536f, 2.4f)
			.uv(118, 49).cuboid(-0.864f, -4.576f, -0.864f, 1.728f, 1.664f, 1.728f)
			.uv(127, 49).cuboid(-0.456f, -5.824f, -0.456f, 0.912f, 1.456f, 0.912f),
			ModelTransform.of(3.8f, -5.6f, 1.2f, -16f * DEG, 0f, 28f * DEG));

		ModelPartData right_arm = torso.addChild("right_arm",
			ModelPartBuilder.create()
			.uv(152, 85).cuboid(-7.8f, -3.6f, -4.4f, 8.4f, 7.6f, 8.8f, new Dilation(0.15f))
			.uv(189, 85).cuboid(-7.8f, 2.5f, -3.8f, 7f, 9.2f, 7.6f),
			ModelTransform.pivot(-11.2f, -16.2f, 0f));
		ModelPartData right_shoulder_crystals = right_arm.addChild("right_shoulder_crystals",
			ModelPartBuilder.create(),
			ModelTransform.pivot(-5f, -3.2f, 0f));
		right_shoulder_crystals.addChild("right_sc1",
			ModelPartBuilder.create()
			.uv(132, 49).cuboid(-1.8f, -5.332f, -1.6f, 3.6f, 5.848f, 3.2f)
			.uv(149, 49).cuboid(-1.296f, -7.568f, -1.152f, 2.592f, 2.752f, 2.304f)
			.uv(162, 49).cuboid(-0.684f, -9.632f, -0.608f, 1.368f, 2.408f, 1.216f),
			ModelTransform.of(-1.2f, -0.5f, 0.2f, -10f * DEG, -10f * DEG, -38f * DEG));
		right_shoulder_crystals.addChild("right_sc2",
			ModelPartBuilder.create()
			.uv(171, 49).cuboid(-1.35f, -3.968f, -1.3f, 2.7f, 4.352f, 2.6f)
			.uv(184, 49).cuboid(-0.972f, -5.632f, -0.936f, 1.944f, 2.048f, 1.872f)
			.uv(193, 49).cuboid(-0.513f, -7.168f, -0.494f, 1.026f, 1.792f, 0.988f),
			ModelTransform.of(-2.2f, 1.4f, -1.2f, 12f * DEG, 14f * DEG, -58f * DEG));
		right_shoulder_crystals.addChild("right_sc3",
			ModelPartBuilder.create()
			.uv(200, 49).cuboid(-1.4f, -4.216f, -1.3f, 2.8f, 4.624f, 2.6f)
			.uv(213, 49).cuboid(-1.008f, -5.984f, -0.936f, 2.016f, 2.176f, 1.872f)
			.uv(224, 49).cuboid(-0.532f, -7.616f, -0.494f, 1.064f, 1.904f, 0.988f),
			ModelTransform.of(-1.8f, 1.2f, 2f, -26f * DEG, -18f * DEG, -48f * DEG));
		ModelPartData right_forearm = right_arm.addChild("right_forearm",
			ModelPartBuilder.create()
			.uv(220, 85).cuboid(-3.8f, -0.5f, -3.6f, 7.6f, 8.2f, 7.2f)
			.uv(1, 104).cuboid(-4.3f, 7.2f, -4.3f, 8.6f, 6.6f, 8.6f)
			.uv(38, 104).cuboid(3.2f, 8.4f, -2.8f, 2.4f, 3.8f, 2.8f),
			ModelTransform.pivot(-4.4f, 11.2f, 0.2f));
		ModelPartData right_fist_crystals = right_forearm.addChild("right_fist_crystals",
			ModelPartBuilder.create()
			.uv(1, 60).cuboid(-5f, -0.5f, -5f, 10f, 8.2f, 10f)
			.uv(42, 60).cuboid(3f, 0.8f, -3.4f, 3.2f, 4.6f, 3.6f)
			.uv(59, 60).cuboid(-4.5f, 2.8f, -5.9f, 9f, 4.2f, 2f),
			ModelTransform.pivot(0f, 7f, 0f));
		right_fist_crystals.addChild("right_fs1",
			ModelPartBuilder.create()
			.uv(82, 60).cuboid(-1.5f, -4.464f, -1.45f, 3f, 4.896f, 2.9f)
			.uv(95, 60).cuboid(-1.08f, -6.336f, -1.044f, 2.16f, 2.304f, 2.088f)
			.uv(108, 60).cuboid(-0.57f, -8.064f, -0.551f, 1.14f, 2.016f, 1.102f),
			ModelTransform.of(-4.3f, -3f, -0.2f, 0f, 0f, -42f * DEG));
		right_fist_crystals.addChild("right_fs2",
			ModelPartBuilder.create()
			.uv(117, 60).cuboid(-1.35f, -3.844f, -1.3f, 2.7f, 4.216f, 2.6f)
			.uv(130, 60).cuboid(-0.972f, -5.456f, -0.936f, 1.944f, 1.984f, 1.872f)
			.uv(139, 60).cuboid(-0.513f, -6.944f, -0.494f, 1.026f, 1.736f, 0.988f),
			ModelTransform.of(-4.1f, 0.8f, 1.8f, -20f * DEG, 0f, -58f * DEG));
		right_fist_crystals.addChild("right_fs3",
			ModelPartBuilder.create()
			.uv(146, 60).cuboid(-1.2f, -3.224f, -1.2f, 2.4f, 3.536f, 2.4f)
			.uv(159, 60).cuboid(-0.864f, -4.576f, -0.864f, 1.728f, 1.664f, 1.728f)
			.uv(168, 60).cuboid(-0.456f, -5.824f, -0.456f, 0.912f, 1.456f, 0.912f),
			ModelTransform.of(-3.8f, -5.6f, 1.2f, -16f * DEG, 0f, -28f * DEG));

		ModelPartData left_leg = pelvis.addChild("left_leg",
			ModelPartBuilder.create()
			.uv(51, 104).cuboid(-3.8f, -0.6f, -4f, 7.6f, 10.2f, 8f),
			ModelTransform.pivot(4.6f, 2.2f, 0f));
		ModelPartData left_shin = left_leg.addChild("left_shin",
			ModelPartBuilder.create()
			.uv(84, 104).cuboid(-3.3f, -0.5f, -3.4f, 6.6f, 5.1f, 6.8f)
			.uv(113, 104).cuboid(-3.6f, 4.2f, -6.2f, 7.2f, 2.4f, 9.4f),
			ModelTransform.pivot(0f, 9.2f, 0.2f));
		ModelPartData left_shin_crystals = left_shin.addChild("left_shin_crystals",
			ModelPartBuilder.create(),
			ModelTransform.pivot(3.1f, 1f, -0.2f));
		left_shin_crystals.addChild("left_ls1",
			ModelPartBuilder.create()
			.uv(173, 60).cuboid(-1.35f, -4.092f, -1.3f, 2.7f, 4.488f, 2.6f)
			.uv(186, 60).cuboid(-0.972f, -5.808f, -0.936f, 1.944f, 2.112f, 1.872f)
			.uv(195, 60).cuboid(-0.513f, -7.392f, -0.494f, 1.026f, 1.848f, 0.988f),
			ModelTransform.of(0f, -1.8f, -1.2f, 16f * DEG, 0f, 42f * DEG));
		left_shin_crystals.addChild("left_ls2",
			ModelPartBuilder.create()
			.uv(202, 60).cuboid(-1.15f, -3.1f, -1.15f, 2.3f, 3.4f, 2.3f)
			.uv(215, 60).cuboid(-0.828f, -4.4f, -0.828f, 1.656f, 1.6f, 1.656f)
			.uv(224, 60).cuboid(-0.437f, -5.6f, -0.437f, 0.874f, 1.4f, 0.874f),
			ModelTransform.of(0.4f, 1.8f, 0.8f, -16f * DEG, 0f, 52f * DEG));
		left_leg.addChild("left_thigh_crystal",
			ModelPartBuilder.create()
			.uv(229, 60).cuboid(-1.25f, -3.348f, -1.2f, 2.5f, 3.672f, 2.4f)
			.uv(242, 60).cuboid(-0.9f, -4.752f, -0.864f, 1.8f, 1.728f, 1.728f)
			.uv(251, 60).cuboid(-0.475f, -6.048f, -0.456f, 0.95f, 1.512f, 0.912f),
			ModelTransform.of(3.8f, 5f, -0.4f, 10f * DEG, 0f, 34f * DEG));

		ModelPartData right_leg = pelvis.addChild("right_leg",
			ModelPartBuilder.create()
			.uv(150, 104).cuboid(-3.8f, -0.6f, -4f, 7.6f, 10.2f, 8f),
			ModelTransform.pivot(-4.6f, 2.2f, 0f));
		ModelPartData right_shin = right_leg.addChild("right_shin",
			ModelPartBuilder.create()
			.uv(183, 104).cuboid(-3.3f, -0.5f, -3.4f, 6.6f, 5.1f, 6.8f)
			.uv(212, 104).cuboid(-3.6f, 4.2f, -6.2f, 7.2f, 2.4f, 9.4f),
			ModelTransform.pivot(0f, 9.2f, 0.2f));
		ModelPartData right_shin_crystals = right_shin.addChild("right_shin_crystals",
			ModelPartBuilder.create(),
			ModelTransform.pivot(-3.1f, 1f, -0.2f));
		right_shin_crystals.addChild("right_ls1",
			ModelPartBuilder.create()
			.uv(1, 80).cuboid(-1.35f, -4.092f, -1.3f, 2.7f, 4.488f, 2.6f)
			.uv(14, 80).cuboid(-0.972f, -5.808f, -0.936f, 1.944f, 2.112f, 1.872f)
			.uv(23, 80).cuboid(-0.513f, -7.392f, -0.494f, 1.026f, 1.848f, 0.988f),
			ModelTransform.of(0f, -1.8f, -1.2f, 16f * DEG, 0f, -42f * DEG));
		right_shin_crystals.addChild("right_ls2",
			ModelPartBuilder.create()
			.uv(30, 80).cuboid(-1.15f, -3.1f, -1.15f, 2.3f, 3.4f, 2.3f)
			.uv(43, 80).cuboid(-0.828f, -4.4f, -0.828f, 1.656f, 1.6f, 1.656f)
			.uv(52, 80).cuboid(-0.437f, -5.6f, -0.437f, 0.874f, 1.4f, 0.874f),
			ModelTransform.of(-0.4f, 1.8f, 0.8f, -16f * DEG, 0f, -52f * DEG));
		right_leg.addChild("right_thigh_crystal",
			ModelPartBuilder.create()
			.uv(57, 80).cuboid(-1.25f, -3.348f, -1.2f, 2.5f, 3.672f, 2.4f)
			.uv(70, 80).cuboid(-0.9f, -4.752f, -0.864f, 1.8f, 1.728f, 1.728f)
			.uv(79, 80).cuboid(-0.475f, -6.048f, -0.456f, 0.95f, 1.512f, 0.912f),
			ModelTransform.of(-3.8f, 5f, -0.4f, 10f * DEG, 0f, -34f * DEG));

		return TexturedModelData.of(modelData, 256, 256);
	}

	@Override
	public void setAngles(
		SigmaBossEntity entity,
		float limbSwing,
		float limbSwingAmount,
		float ageInTicks,
		float netHeadYaw,
		float headPitch
	) {
		this.root.traverse().forEach(ModelPart::resetTransform);
		this.phase2 = entity.isSecondPhase();

		// 基础 Pass 1 可见性
		setBodyHidden(false);
		this.headNormal.visible = !this.phase2;
		this.headEnraged.visible = this.phase2;
		setEmissiveVisible(false);
		setCrystalVisible(false);

		// 1. 头部跟随
		this.head.yaw = netHeadYaw * DEG * 0.72f;
		this.head.pitch = headPitch * DEG * 0.55f;

		// 2. 沉稳呼吸与重踏步幅
		float breathe = MathHelper.sin(ageInTicks * (this.phase2 ? 0.14f : 0.085f));
		this.torso.pitch = breathe * 0.025f;
		this.pelvis.pivotY = -18.0f + Math.abs(MathHelper.sin(limbSwing * 0.666f)) * limbSwingAmount * -1.4f;

		float walk = MathHelper.clamp(limbSwingAmount, 0.0f, 1.0f);
		float stride = MathHelper.cos(limbSwing * 0.666f) * 0.72f * walk;
		this.leftLeg.pitch = stride;
		this.rightLeg.pitch = -stride;
		this.leftShin.pitch = Math.max(0.0f, -MathHelper.sin(limbSwing * 0.666f)) * 0.45f * walk;
		this.rightShin.pitch = Math.max(0.0f, MathHelper.sin(limbSwing * 0.666f)) * 0.45f * walk;

		float baseArmFlare = this.phase2 ? 0.24f : 0.15f;
		this.leftArm.roll = -baseArmFlare - breathe * 0.025f;
		this.rightArm.roll = baseArmFlare + breathe * 0.025f;
		this.leftArm.pitch = -stride * 0.62f;
		this.rightArm.pitch = stride * 0.62f;
		this.leftForearm.pitch = -0.26f - Math.max(0.0f, stride * 0.25f);
		this.rightForearm.pitch = -0.26f + Math.min(0.0f, stride * 0.25f);

		// 晶核呼吸脉动
		if (this.phase2) {
			float pulse = 1.0f + 0.08f * MathHelper.sin(ageInTicks * 0.35f);
			this.chestCore.xScale = pulse;
			this.chestCore.yScale = pulse;
		}

		// 3. 完整 13 招程序化动作覆盖
		byte action = entity.getActionState();
		float ticks = entity.getActionTicks() + (ageInTicks - entity.age);
		switch (action) {
			case SigmaBossEntity.ACTION_MELEE_HOOK_L -> applyHookPose(ticks, true);
			case SigmaBossEntity.ACTION_MELEE_HOOK_R -> applyHookPose(ticks, false);
			case SigmaBossEntity.ACTION_MELEE_UPPERCUT -> applyComboFinisherPose(ticks);
			case SigmaBossEntity.ACTION_BULL_CHARGE_WINDUP -> applyChargeWindupPose(ticks);
			case SigmaBossEntity.ACTION_BULL_CHARGE_DASH -> applyChargeDashPose(ageInTicks);
			case SigmaBossEntity.ACTION_SLAM_WINDUP, SigmaBossEntity.ACTION_OPENING_SLAM -> applySlamWindupPose(ticks, action == SigmaBossEntity.ACTION_OPENING_SLAM ? 60.0f : (this.phase2 ? 17.0f : 22.0f));
			case SigmaBossEntity.ACTION_SLAM_IMPACT -> applySlamImpactPose(ticks);
			case SigmaBossEntity.ACTION_FLEX_POSE -> applyDoubleBicepsFlex(ticks, false);
			case SigmaBossEntity.ACTION_PHASE_TRANSITION -> applyPhaseRoarPose(ticks);
			case SigmaBossEntity.ACTION_HEAL_CHARGE -> applyDoubleBicepsFlex(ticks, true);
			case SigmaBossEntity.ACTION_OVERLOAD_CHARGE -> applyOverloadPose(ticks);
			case SigmaBossEntity.ACTION_CRYSTAL_SPIKES -> applyCrystalSpikesPose(ticks);
			case SigmaBossEntity.ACTION_SONIC_ROAR -> applySonicRoarPose(ticks);
			case SigmaBossEntity.ACTION_STAGGER -> applyStaggerPose(ticks);
			case SigmaBossEntity.ACTION_CUTSCENE_INTRO -> applyCutsceneIntroPose(ticks, ageInTicks);
			default -> {
			}
		}
	}

	private void applyHookPose(float t, boolean left) {
		// 三段清晰节拍：先向后拉臂抬手蓄力（0~4.5t）-> 猛力前摆挥拳命中（4.5~6.5t）-> 收拳回位
		float total = this.phase2 ? 10.0f : 12.0f;
		float p = MathHelper.clamp(t / total, 0.0f, 1.0f);
		float s = left ? 1.0f : -1.0f;
		float windup;
		float strike;
		if (p < 0.36f) {
			float k = p / 0.36f;
			windup = k * k;
			strike = 0.0f;
		} else if (p < 0.56f) {
			float k = (p - 0.36f) / 0.20f;
			windup = 1.0f - k;
			strike = MathHelper.sin(k * MathHelper.HALF_PI);
		} else {
			float k = (p - 0.56f) / 0.44f;
			windup = 0.0f;
			strike = 1.0f - k * k;
		}
		this.torso.yaw = s * (0.38f * windup - 0.58f * strike);
		if (left) {
			this.leftArm.pitch = 0.48f * windup - 1.48f * strike;
			this.leftArm.yaw = 0.32f * windup - 0.55f * strike;
			this.leftForearm.pitch = -0.55f * windup - 0.92f * strike;
		} else {
			this.rightArm.pitch = 0.48f * windup - 1.48f * strike;
			this.rightArm.yaw = -0.32f * windup + 0.55f * strike;
			this.rightForearm.pitch = -0.55f * windup - 0.92f * strike;
		}
	}

	private void applyComboFinisherPose(float t) {
		// 三连晶拳终结技：双拳后仰高抬蓄力 -> 猛力前砸引爆 -> 收势
		float p = MathHelper.clamp(t / 13.0f, 0.0f, 1.0f);
		float windup;
		float strike;
		if (p < 0.36f) {
			float k = p / 0.36f;
			windup = k;
			strike = 0.0f;
		} else if (p < 0.56f) {
			float k = (p - 0.36f) / 0.20f;
			windup = 1.0f - k;
			strike = MathHelper.sin(k * MathHelper.HALF_PI);
		} else {
			float k = (p - 0.56f) / 0.44f;
			windup = 0.0f;
			strike = 1.0f - k * k;
		}
		this.torso.pitch = -0.22f * windup + 0.32f * strike;
		this.leftArm.pitch = -2.05f * windup - 1.15f * strike;
		this.rightArm.pitch = -2.05f * windup - 1.15f * strike;
		this.leftForearm.pitch = -0.35f * windup - 0.72f * strike;
		this.rightForearm.pitch = -0.35f * windup - 0.72f * strike;
		this.leftArm.yaw = 0.2f * windup - 0.35f * strike;
		this.rightArm.yaw = -0.2f * windup + 0.35f * strike;
	}

	private void applyChargeWindupPose(float t) {
		float p = MathHelper.clamp(t / 18.0f, 0.0f, 1.0f);
		this.pelvis.pivotY = -16.8f;
		this.torso.pitch = 0.42f * p;
		this.head.pitch = -0.35f * p;
		this.leftArm.pitch = 0.55f * p;
		this.rightArm.pitch = 0.55f * p;
		this.leftArm.roll = -0.38f;
		this.rightArm.roll = 0.38f;
		this.leftLeg.pitch = -0.4f * p;
		this.rightLeg.pitch = 0.45f * p;
	}

	private void applyChargeDashPose(float age) {
		this.torso.pitch = 0.56f;
		this.head.pitch = -0.48f;
		this.leftArm.pitch = -0.95f + MathHelper.sin(age * 0.7f) * 0.25f;
		this.rightArm.pitch = -0.95f - MathHelper.sin(age * 0.7f) * 0.25f;
		this.leftArm.roll = -0.45f;
		this.rightArm.roll = 0.45f;
		this.leftForearm.pitch = -0.9f;
		this.rightForearm.pitch = -0.9f;
	}

	private void applySlamWindupPose(float t, float total) {
		float p = MathHelper.clamp(t / total, 0.0f, 1.0f);
		float ease = 1.0f - (1.0f - p) * (1.0f - p);
		float shake = p > 0.75f ? MathHelper.sin(t * 2.2f) * 0.06f : 0.0f;
		this.torso.pitch = -0.28f * ease + shake;
		this.head.pitch = -0.35f * ease;
		this.leftArm.pitch = -2.65f * ease + shake;
		this.rightArm.pitch = -2.65f * ease - shake;
		this.leftArm.roll = -0.22f;
		this.rightArm.roll = 0.22f;
		this.leftForearm.pitch = -0.35f * ease;
		this.rightForearm.pitch = -0.35f * ease;
	}

	private void applySlamImpactPose(float t) {
		float p = MathHelper.clamp(t / 10.0f, 0.0f, 1.0f);
		float hold = 1.0f - p * 0.35f;
		this.pelvis.pivotY = -14.8f;
		this.torso.pitch = 0.62f * hold;
		this.head.pitch = -0.2f * hold;
		this.leftArm.pitch = -0.78f * hold;
		this.rightArm.pitch = -0.78f * hold;
		this.leftForearm.pitch = -0.18f;
		this.rightForearm.pitch = -0.18f;
		this.leftLeg.pitch = -0.35f;
		this.rightLeg.pitch = 0.35f;
	}

	private void applyDoubleBicepsFlex(float t, boolean charged) {
		float ease = MathHelper.clamp(t / 6.0f, 0.0f, 1.0f);
		float vib = charged ? MathHelper.sin(t * 2.5f) * 0.06f : MathHelper.sin(t * 0.9f) * 0.03f;
		// 经典健美双肱二头肌亮肌肉 Pose
		this.torso.pitch = -0.18f * ease;
		this.head.yaw = MathHelper.sin(t * 0.25f) * 0.14f;
		this.head.pitch = -0.12f * ease;
		this.leftArm.pitch = -0.25f * ease;
		this.rightArm.pitch = -0.25f * ease;
		this.leftArm.roll = (-1.52f + vib) * ease;
		this.rightArm.roll = (1.52f - vib) * ease;
		this.leftForearm.pitch = 0.0f;
		this.rightForearm.pitch = 0.0f;
		this.leftForearm.roll = (1.68f + vib) * ease;
		this.rightForearm.roll = (-1.68f - vib) * ease;
		if (charged) {
			float pulse = 1.25f + 0.18f * MathHelper.sin(t * 1.4f);
			this.chestCore.xScale = pulse;
			this.chestCore.yScale = pulse;
		}
	}

	private void applyPhaseRoarPose(float t) {
		float ease = MathHelper.clamp(t / 12.0f, 0.0f, 1.0f);
		float shake = MathHelper.sin(t * 2.1f) * 0.08f;
		this.torso.pitch = -0.34f * ease + shake * 0.4f;
		this.head.pitch = -0.55f * ease;
		this.leftArm.pitch = -0.45f * ease;
		this.rightArm.pitch = -0.45f * ease;
		this.leftArm.roll = -1.25f * ease + shake;
		this.rightArm.roll = 1.25f * ease - shake;
		this.leftForearm.pitch = -0.55f * ease;
		this.rightForearm.pitch = -0.55f * ease;
		float pulse = 1.35f + 0.25f * MathHelper.sin(t * 1.6f);
		this.chestCore.xScale = pulse;
		this.chestCore.yScale = pulse;
	}

	private void applyOverloadPose(float t) {
		float ease = MathHelper.clamp(t / 8.0f, 0.0f, 1.0f);
		float tremble = MathHelper.sin(t * 3.0f) * 0.06f;
		this.torso.pitch = -0.26f * ease + tremble * 0.35f;
		this.head.pitch = -0.24f * ease;
		this.leftArm.roll = -1.08f * ease + tremble;
		this.rightArm.roll = 1.08f * ease - tremble;
		this.leftArm.pitch = -0.32f * ease;
		this.rightArm.pitch = -0.32f * ease;
		float pulse = 1.35f + 0.28f * MathHelper.sin(t * 2.0f);
		this.chestCore.xScale = pulse;
		this.chestCore.yScale = pulse;
	}

	private void applyCrystalSpikesPose(float t) {
		float p = MathHelper.clamp(t / 14.0f, 0.0f, 1.0f);
		float slam = p < 0.65f ? -2.2f * (p / 0.65f) : (-2.2f + 2.0f * ((p - 0.65f) / 0.35f));
		this.torso.pitch = p < 0.65f ? -0.18f : 0.45f;
		this.rightArm.pitch = slam;
		this.leftArm.pitch = -0.35f;
		this.rightForearm.pitch = -0.3f;
	}

	private void applySonicRoarPose(float t) {
		float s = MathHelper.sin(MathHelper.clamp(t / 16.0f, 0.0f, 1.0f) * MathHelper.PI);
		this.torso.pitch = -0.32f * s;
		this.head.pitch = -0.45f * s;
		this.leftArm.roll = -0.78f * s;
		this.rightArm.roll = 0.78f * s;
		this.leftArm.pitch = 0.35f * s;
		this.rightArm.pitch = 0.35f * s;
	}

	private void applyStaggerPose(float t) {
		float wobble = MathHelper.sin(t * 0.75f);
		this.torso.pitch = 0.36f;
		this.torso.roll = wobble * 0.09f;
		this.head.pitch = 0.45f;
		this.head.yaw = wobble * 0.26f;
		this.leftArm.pitch = -1.25f;
		this.rightArm.pitch = -1.25f;
		this.leftArm.roll = -0.12f;
		this.rightArm.roll = 0.12f;
		this.leftForearm.pitch = -1.45f;
		this.rightForearm.pitch = -1.45f;
		this.leftForearm.roll = 0.55f;
		this.rightForearm.roll = -0.55f;
	}

	/**
	 * 初见 8.5s 运镜期间活体演出：
	 * 0..60t (0.0s~3.0s) 沉稳傲立深呼吸蓄势；
	 * 60..100t (3.0s~5.0s) 双臂展开并在 72t (3.60s) 霸气双拳重击对撞震颤；
	 * 100..170t (5.0s~8.5s) 微微扬头凝视镜头摆出自信 Sigma 气场，无缝衔接开场裂地重锤。
	 */
	private void applyCutsceneIntroPose(float t, float ageInTicks) {
		float deepBreath = MathHelper.sin(ageInTicks * 0.11f);
		if (t < 60.0f) {
			float easeIn = MathHelper.clamp(t / 14.0f, 0.0f, 1.0f);
			this.torso.pitch = (-0.06f + deepBreath * 0.035f) * easeIn;
			this.head.pitch = (-0.04f + deepBreath * 0.02f) * easeIn;
			this.leftArm.roll = MathHelper.lerp(easeIn, -0.15f, -0.24f) - deepBreath * 0.03f;
			this.rightArm.roll = MathHelper.lerp(easeIn, 0.15f, 0.24f) + deepBreath * 0.03f;
			this.leftArm.pitch = MathHelper.lerp(easeIn, 0.0f, -0.18f);
			this.rightArm.pitch = MathHelper.lerp(easeIn, 0.0f, -0.18f);
			this.leftForearm.pitch = MathHelper.lerp(easeIn, -0.26f, -0.45f);
			this.rightForearm.pitch = MathHelper.lerp(easeIn, -0.26f, -0.45f);
			return;
		}
		if (t < 100.0f) {
			float open;
			float clash;
			float vib = 0.0f;
			if (t < 68.0f) {
				// 60..68t 双臂张开蓄力
				float k = (t - 60.0f) / 8.0f;
				open = k * k * (3.0f - 2.0f * k);
				clash = 0.0f;
			} else if (t < 72.0f) {
				// 68..72t 猛然合拢砸拳
				float k = (t - 68.0f) / 4.0f;
				open = 1.0f - k;
				clash = MathHelper.sin(k * MathHelper.HALF_PI);
			} else if (t < 84.0f) {
				// 72..84t 对撞定格并带高频衰减微震
				float dt = t - 72.0f;
				open = 0.0f;
				clash = 1.0f;
				vib = MathHelper.sin(dt * 2.8f) * MathHelper.clamp(1.0f - dt / 12.0f, 0.0f, 1.0f) * 0.08f;
			} else {
				// 84..100t 缓缓收回准备展示脸部气场
				float k = (t - 84.0f) / 16.0f;
				float smooth = k * k * (3.0f - 2.0f * k);
				open = 0.0f;
				clash = 1.0f - smooth;
			}
			this.torso.pitch = -0.10f * open + 0.14f * clash - 0.05f * (1.0f - open - clash) + vib * 0.35f;
			this.head.pitch = -0.12f * open + 0.06f * clash - 0.08f * (1.0f - open - clash);
			this.leftArm.roll = -0.24f - 0.52f * open + 0.16f * clash + vib;
			this.rightArm.roll = 0.24f + 0.52f * open - 0.16f * clash - vib;
			this.leftArm.pitch = -0.18f - 0.22f * open - 1.00f * clash;
			this.rightArm.pitch = -0.18f - 0.22f * open - 1.00f * clash;
			this.leftArm.yaw = 0.58f * clash;
			this.rightArm.yaw = -0.58f * clash;
			this.leftForearm.pitch = -0.45f - 0.40f * clash;
			this.rightForearm.pitch = -0.45f - 0.40f * clash;
			return;
		}
		// 100..170t 自信 Sigma 昂首凝视镜头
		float ease = MathHelper.clamp((t - 100.0f) / 14.0f, 0.0f, 1.0f);
		float glance = MathHelper.sin((t - 100.0f) * 0.08f) * 0.08f;
		this.torso.pitch = -0.09f * ease + deepBreath * 0.028f;
		this.head.pitch = -0.11f * ease + deepBreath * 0.015f;
		this.head.yaw = glance;
		this.leftArm.roll = -0.24f - deepBreath * 0.025f;
		this.rightArm.roll = 0.24f + deepBreath * 0.025f;
		this.leftArm.pitch = -0.14f;
		this.rightArm.pitch = -0.14f;
		this.leftForearm.pitch = -0.38f;
		this.rightForearm.pitch = -0.38f;
	}

	private void setBodyHidden(boolean hidden) {
		this.pelvis.hidden = hidden;
		this.torso.hidden = hidden;
		this.head.hidden = hidden;
		this.leftArm.hidden = hidden;
		this.leftForearm.hidden = hidden;
		this.rightArm.hidden = hidden;
		this.rightForearm.hidden = hidden;
		this.leftLeg.hidden = hidden;
		this.leftShin.hidden = hidden;
		this.rightLeg.hidden = hidden;
		this.rightShin.hidden = hidden;
	}

	private void setEmissiveVisible(boolean visible) {
		this.headGlow.visible = visible;
		this.chestCore.visible = visible;
	}

	private void setCrystalVisible(boolean visible) {
		this.backCrystals.visible = visible;
		this.leftShoulderCrystals.visible = visible;
		this.rightShoulderCrystals.visible = visible;
		this.leftFistCrystals.visible = visible;
		this.rightFistCrystals.visible = visible;
		this.leftShinCrystals.visible = visible;
		this.rightShinCrystals.visible = visible;
		this.leftThighCrystal.visible = visible;
		this.rightThighCrystal.visible = visible;
	}

	@Override
	public void render(
		MatrixStack matrices,
		VertexConsumer vertices,
		int light,
		int overlay,
		int color
	) {
		this.root.render(matrices, vertices, light, overlay, color);
	}

	/**
	 * Pass 2A：仅绘制全亮发光的胸口晶能核心与二阶段发光眼芒（严格跟随父骨骼动画）。
	 */
	public void renderEmissiveCore(MatrixStack matrices, VertexConsumer vertices, int light, int overlay) {
		setBodyHidden(true);
		this.headNormal.visible = false;
		this.headEnraged.visible = false;
		setCrystalVisible(false);
		setEmissiveVisible(true);
		try {
			this.root.render(matrices, vertices, light, overlay);
		} finally {
			setEmissiveVisible(false);
			setBodyHidden(false);
			this.headNormal.visible = !this.phase2;
			this.headEnraged.visible = this.phase2;
		}
	}

	/**
	 * Pass 2B：仅绘制半透明高饱和琥珀晶簇（背簇/双肩/晶拳/双腿，严格跟随父骨骼动画）。
	 */
	public void renderTranslucentCrystals(MatrixStack matrices, VertexConsumer vertices, int light, int overlay) {
		setBodyHidden(true);
		this.headNormal.visible = false;
		this.headEnraged.visible = false;
		setEmissiveVisible(false);
		setCrystalVisible(true);
		try {
			this.root.render(matrices, vertices, light, overlay);
		} finally {
			setCrystalVisible(false);
			setBodyHidden(false);
			this.headNormal.visible = !this.phase2;
			this.headEnraged.visible = this.phase2;
		}
	}
}
