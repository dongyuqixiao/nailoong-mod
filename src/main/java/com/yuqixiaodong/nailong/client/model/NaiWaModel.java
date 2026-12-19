package com.yuqixiaodong.nailong.client.model;

import com.yuqixiaodong.nailong.Nailoong;
import com.yuqixiaodong.nailong.entity.NaiWaEntity;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;

public class NaiWaModel extends SinglePartEntityModel<NaiWaEntity> {
	public static final EntityModelLayer LAYER = new EntityModelLayer(Nailoong.id("nai_wa"), "main");

	private final ModelPart wrapperRoot;
	private final ModelPart bodyRoot;
	private final ModelPart body;
	private final ModelPart bellyDome;
	private final ModelPart rightArm;
	private final ModelPart rightHand;
	private final ModelPart leftArm;
	private final ModelPart rightLeg;
	private final ModelPart leftLeg;
	private final ModelPart armorHelmet;
	private final ModelPart armorBackPouch;
	private final ModelPart rightPauldron;
	private final ModelPart leftPauldron;

	public NaiWaModel(ModelPart root) {
		this.wrapperRoot = root;
		this.bodyRoot = root.getChild("nai_wa_root");
		this.body = this.bodyRoot.getChild("body");
		this.bellyDome = this.body.getChild("belly_dome");
		this.rightArm = this.body.getChild("right_arm");
		this.rightHand = this.rightArm.getChild("r_hand");
		this.leftArm = this.body.getChild("left_arm");
		this.rightLeg = this.bodyRoot.getChild("right_leg");
		this.leftLeg = this.bodyRoot.getChild("left_leg");
		this.armorHelmet = this.body.getChild("armor_helmet");
		this.armorBackPouch = this.body.getChild("armor_back_pouch");
		this.rightPauldron = this.rightArm.getChild("right_pauldron");
		this.leftPauldron = this.leftArm.getChild("left_pauldron");
	}

	public static TexturedModelData getTexturedModelData() {
		ModelData modelData = new ModelData();
		ModelPartData wrapper = modelData.getRoot();

		ModelPartData root = wrapper.addChild(
			"nai_wa_root",
			ModelPartBuilder.create(),
			ModelTransform.pivot(0.0F, 24.0F, 0.0F)
		);

		ModelPartData body = root.addChild(
			"body",
			ModelPartBuilder.create()
				.uv(92, 47).cuboid("head_crown", -2.0000F, -22.7125F, -2.0731F, 4, 1, 4, new Dilation(-0.0500F, -0.0125F, -0.1719F), 92, 47)
				.uv(2, 47).cuboid("head_dome", -3.0000F, -21.4937F, -2.9512F, 6, 1, 6, new Dilation(-0.0750F, 0.2312F, -0.0750F), 2, 47)
				.uv(88, 32).cuboid("head_upper", -3.5000F, -20.4219F, -3.8294F, 7, 3, 8, new Dilation(-0.0875F, -0.1594F, -0.2219F), 88, 32)
				.uv(52, 32).cuboid("head_lower", -4.0000F, -17.7406F, -3.8419F, 8, 3, 9, new Dilation(0.1437F, -0.1594F, -0.2344F), 52, 32)
				.uv(120, 32).cuboid("torso_t1_core", -5.0000F, -14.6812F, -3.9637F, 10, 2, 9, new Dilation(0.1187F, 0.2188F, -0.1125F), 120, 32)
				.uv(92, 56).cuboid("torso_t1_front", -4.0000F, -14.6812F, -4.8387F, 8, 2, 1, new Dilation(0.1437F, 0.2188F, -0.0125F), 92, 56)
				.uv(112, 56).cuboid("torso_t1_back", -4.0000F, -14.6812F, 4.9113F, 8, 2, 1, new Dilation(0.1437F, 0.2188F, -0.0125F), 112, 56)
				.uv(2, 32).cuboid("torso_t2_core", -6.5000F, -12.2437F, -5.3294F, 13, 2, 11, new Dilation(0.0812F, 0.2188F, -0.0156F), 2, 32)
				.uv(132, 56).cuboid("torso_t2_back", -5.0000F, -12.2437F, 5.6425F, 10, 2, 1, new Dilation(0.1187F, 0.2188F, -0.0125F), 132, 56)
				.uv(142, 2).cuboid("torso_t3_core", -7.5000F, -9.8062F, -6.0731F, 15, 2, 12, new Dilation(0.0562F, 0.2188F, 0.2156F), 142, 2)
				.uv(156, 56).cuboid("torso_t3_back", -6.5000F, -9.8062F, 6.2519F, 13, 2, 1, new Dilation(-0.1625F, 0.2188F, 0.1094F), 156, 56)
				.uv(80, 2).cuboid("torso_t4_core", -8.5000F, -7.3812F, -6.8169F, 17, 3, 13, new Dilation(0.0312F, 0.2062F, 0.2031F), 80, 2)
				.uv(192, 47).cuboid("torso_t4_back", -7.0000F, -7.3812F, 6.4956F, 14, 3, 1, new Dilation(-0.1750F, 0.2062F, 0.1094F), 192, 47)
				.uv(198, 2).cuboid("torso_t5_core", -7.5000F, -4.0781F, -6.1950F, 15, 2, 12, new Dilation(-0.1875F, 0.0969F, -0.1500F), 198, 2)
				.uv(186, 56).cuboid("torso_t5_back", -6.0000F, -4.0781F, 5.7644F, 12, 2, 1, new Dilation(-0.1500F, 0.0969F, 0.1094F), 186, 56)
				.uv(160, 32).cuboid("torso_t6_core", -6.0000F, -2.1281F, -4.3294F, 12, 2, 9, new Dilation(0.0938F, -0.1469F, -0.2344F), 160, 32)
				.uv(214, 56).cuboid("torso_t6_back", -5.0000F, -2.1281F, 4.4238F, 10, 2, 1, new Dilation(-0.1250F, -0.1469F, -0.0125F), 214, 56)
				.uv(224, 32).cuboid("torso_pelvis", -2.0000F, -0.2875F, -3.2075F, 4, 1, 7, new Dilation(0.1938F, -0.0125F, -0.0875F), 224, 32)
				.uv(2, 2).cuboid("face_plate", -18.0000F, -30.6300F, -4.4675F, 36, 26, 2, new Dilation(-14.6850F, -10.5625F, -0.7400F), 2, 2),
			ModelTransform.pivot(0.0F, -8.5F, 0.0F)
		);

		body.addChild(
			"belly_dome",
			ModelPartBuilder.create()
				.uv(2, 62).cuboid("torso_t2_front", -5.0000F, -5.7437F, -0.1831F, 10, 2, 1, new Dilation(0.1187F, 0.2188F, 0.1094F), 2, 62)
				.uv(224, 47).cuboid("torso_t3_front", -6.5000F, -3.3062F, -1.9019F, 13, 2, 2, new Dilation(-0.1625F, 0.2188F, -0.1469F), 224, 47)
				.uv(110, 47).cuboid("torso_t4_front", -7.0000F, -0.8812F, -2.7550F, 14, 3, 2, new Dilation(-0.1750F, 0.2062F, -0.0250F), 110, 47)
				.uv(2, 56).cuboid("torso_t5_front", -6.0000F, 2.4219F, -1.6581F, 12, 2, 2, new Dilation(-0.1500F, 0.0969F, -0.1469F), 2, 56)
				.uv(26, 62).cuboid("torso_t6_front", -5.0000F, 4.3719F, 0.9138F, 10, 2, 1, new Dilation(-0.1250F, -0.1469F, 0.2313F), 26, 62),
			ModelTransform.pivot(0.0F, -6.5F, -6.24F)
		);

		ModelPartData rightArm = body.addChild(
			"right_arm",
			ModelPartBuilder.create()
				.uv(144, 47).cuboid("r_forearm", -1.8531F, 6.2637F, -1.5000F, 2, 2, 3, new Dilation(-0.1469F, -0.0250F, -0.1594F), 144, 47),
			ModelTransform.pivot(-7.55625F, -12.17F, -0.073125F)
		);
		rightArm.addChild(
			"r_upper_arm",
			ModelPartBuilder.create()
				.uv(204, 32).cuboid("r_upper_arm", -0.1469F, -7.0344F, -1.0000F, 2, 7, 2, new Dilation(-0.1469F, 0.0344F, 0.2188F), 204, 32),
			ModelTransform.of(-1.70625F, 6.28875F, 0.0F, 0.0F, 0.0F, 0.3926991F)
		);
		rightArm.addChild(
			"r_hand",
			ModelPartBuilder.create()
				.uv(32, 56).cuboid("r_hand", 0.1094F, -0.1469F, -1.0000F, 1, 2, 2, new Dilation(0.1094F, -0.1469F, 0.2188F), 32, 56),
			ModelTransform.of(-1.70625F, 8.23875F, 0.0F, 0.0F, 0.0F, -0.3926991F)
		);

		ModelPartData leftArm = body.addChild(
			"left_arm",
			ModelPartBuilder.create()
				.uv(156, 47).cuboid("l_forearm", -0.1469F, 6.2637F, -1.5000F, 2, 2, 3, new Dilation(-0.1469F, -0.0250F, -0.1594F), 156, 47),
			ModelTransform.pivot(7.55625F, -12.17F, -0.073125F)
		);
		leftArm.addChild(
			"l_upper_arm",
			ModelPartBuilder.create()
				.uv(214, 32).cuboid("l_upper_arm", -1.8531F, -7.0344F, -1.0000F, 2, 7, 2, new Dilation(-0.1469F, 0.0344F, 0.2188F), 214, 32),
			ModelTransform.of(1.70625F, 6.28875F, 0.0F, 0.0F, 0.0F, -0.3926991F)
		);
		leftArm.addChild(
			"l_hand",
			ModelPartBuilder.create()
				.uv(40, 56).cuboid("l_hand", -1.1094F, -0.1469F, -1.0000F, 1, 2, 2, new Dilation(0.1094F, -0.1469F, 0.2188F), 40, 56),
			ModelTransform.of(1.70625F, 8.23875F, 0.0F, 0.0F, 0.0F, 0.3926991F)
		);

		// ---- 肌肉蛙 3D 护甲外挂件（仅 MUSCLE_WA_* 显隐，严格对齐 256x256 护甲贴图与 face_plate 开口） ----
		ModelPartData armorHelmet = body.addChild(
			"armor_helmet",
			ModelPartBuilder.create()
				.uv(2, 74).cuboid("helm_cap", -3.85F, -22.55F, -3.55F, 7.7F, 2.5F, 7.7F)
				.uv(2, 74).cuboid("helm_top", -2.95F, -23.35F, -2.75F, 5.9F, 1.0F, 6.1F)
				.uv(66, 74).cuboid("helm_crest", -0.55F, -24.15F, -2.25F, 1.1F, 1.5F, 6.6F)
				.uv(66, 74).cuboid("helm_crest_back", -0.55F, -22.95F, 3.65F, 1.1F, 3.4F, 1.2F)
				.uv(4, 76).cuboid("helm_cheek_r", -4.55F, -20.25F, -2.95F, 1.05F, 5.1F, 6.9F)
				.uv(4, 76).cuboid("helm_cheek_l", 3.50F, -20.25F, -2.95F, 1.05F, 5.1F, 6.9F)
				.uv(66, 74).cuboid("helm_hinge_r", -4.75F, -19.15F, -0.85F, 0.4F, 1.4F, 1.4F)
				.uv(66, 74).cuboid("helm_hinge_l", 4.35F, -19.15F, -0.85F, 0.4F, 1.4F, 1.4F)
				.uv(4, 76).cuboid("helm_back", -4.25F, -20.35F, 3.65F, 8.5F, 5.4F, 1.25F),
			ModelTransform.NONE
		);
		armorHelmet.addChild(
			"helm_visor",
			ModelPartBuilder.create().uv(2, 72).cuboid(-3.95F, -0.75F, -1.55F, 7.9F, 1.35F, 2.1F),
			ModelTransform.of(0.0F, -20.75F, -3.55F, -0.28F, 0.0F, 0.0F)
		);
		armorHelmet.addChild(
			"helm_visor_badge",
			ModelPartBuilder.create().uv(50, 74).cuboid(-0.85F, -0.65F, -0.22F, 1.7F, 1.3F, 0.44F),
			ModelTransform.of(0.0F, -21.05F, -5.05F, -0.28F, 0.0F, 0.0F)
		);

		body.addChild(
			"armor_back_pouch",
			ModelPartBuilder.create()
				.uv(102, 74).cuboid("pouch_main", -2.35F, -8.55F, 6.25F, 4.7F, 3.4F, 2.1F)
				.uv(102, 74).cuboid("pouch_flap", -2.45F, -8.75F, 7.65F, 4.9F, 1.85F, 0.85F)
				.uv(120, 84).cuboid("pouch_buckle", -0.55F, -7.25F, 8.35F, 1.1F, 1.0F, 0.35F),
			ModelTransform.NONE
		);

		ModelPartData rightPauldron = rightArm.addChild("right_pauldron", ModelPartBuilder.create(), ModelTransform.NONE);
		rightPauldron.addChild("r_paul_top", ModelPartBuilder.create().uv(2, 100).cuboid(-2.1F, -1.65F, -2.35F, 3.8F, 2.2F, 4.7F), ModelTransform.of(0.0F, 0.6F, 0.0F, 0.0F, 0.0F, 0.25F));
		rightPauldron.addChild("r_paul_mid", ModelPartBuilder.create().uv(2, 112).cuboid(-2.15F, -0.65F, -2.15F, 3.1F, 1.6F, 4.3F), ModelTransform.of(-0.5F, 2.2F, 0.0F, 0.0F, 0.0F, 0.36F));
		rightPauldron.addChild("r_paul_trim", ModelPartBuilder.create().uv(66, 74).cuboid(-2.25F, -0.20F, -2.05F, 2.9F, 0.75F, 4.1F), ModelTransform.of(-0.7F, 3.2F, 0.0F, 0.0F, 0.0F, 0.40F));

		ModelPartData leftPauldron = leftArm.addChild("left_pauldron", ModelPartBuilder.create(), ModelTransform.NONE);
		leftPauldron.addChild("l_paul_top", ModelPartBuilder.create().uv(2, 100).cuboid(-1.7F, -1.65F, -2.35F, 3.8F, 2.2F, 4.7F), ModelTransform.of(0.0F, 0.6F, 0.0F, 0.0F, 0.0F, -0.25F));
		leftPauldron.addChild("l_paul_mid", ModelPartBuilder.create().uv(2, 112).cuboid(-0.95F, -0.65F, -2.15F, 3.1F, 1.6F, 4.3F), ModelTransform.of(0.5F, 2.2F, 0.0F, 0.0F, 0.0F, -0.36F));
		leftPauldron.addChild("l_paul_trim", ModelPartBuilder.create().uv(66, 74).cuboid(-0.65F, -0.20F, -2.05F, 2.9F, 0.75F, 4.1F), ModelTransform.of(0.7F, 3.2F, 0.0F, 0.0F, 0.0F, -0.40F));

		ModelPartData rightLeg = root.addChild(
			"right_leg",
			ModelPartBuilder.create()
				.uv(28, 47).cuboid("r_thigh", -1.5000F, 0.0844F, -1.5000F, 3, 3, 3, new Dilation(0.0844F, 0.0844F, 0.2063F), 28, 47)
				.uv(168, 47).cuboid("r_mid_leg", -0.8781F, 3.2656F, -1.3781F, 2, 2, 3, new Dilation(0.2188F, 0.0969F, -0.1594F), 168, 47)
				.uv(48, 56).cuboid("r_shin", -0.8781F, 5.3375F, -0.7563F, 2, 2, 2, new Dilation(-0.0250F, -0.0250F, -0.0250F), 48, 56),
			ModelTransform.pivot(-3.778125F, -8.775F, 1.51125F)
		);
		rightLeg.addChild(
			"right_foot",
			ModelPartBuilder.create()
				.uv(42, 47).cuboid("r_foot_sole", -1.8656F, -0.9875F, -3.6578F, 3, 1, 5, new Dilation(0.0844F, -0.0125F, -0.2453F), 42, 47)
				.uv(50, 62).cuboid("r_foot_front", -1.3656F, -0.8656F, -5.2656F, 2, 1, 2, new Dilation(0.0969F, -0.1344F, -0.1469F), 50, 62)
				.uv(58, 56).cuboid("r_foot_instep", -1.1219F, -1.7188F, -1.9875F, 2, 1, 3, new Dilation(0.0969F, -0.2563F, -0.0375F), 58, 56),
			ModelTransform.of(0.121875F, 8.775F, 0.24375F, 0.0F, 0.3926991F, 0.0F)
		);

		ModelPartData leftLeg = root.addChild(
			"left_leg",
			ModelPartBuilder.create()
				.uv(60, 47).cuboid("l_thigh", -1.5000F, 0.0844F, -1.5000F, 3, 3, 3, new Dilation(0.0844F, 0.0844F, 0.2063F), 60, 47)
				.uv(180, 47).cuboid("l_mid_leg", -1.1219F, 3.2656F, -1.3781F, 2, 2, 3, new Dilation(0.2188F, 0.0969F, -0.1594F), 180, 47)
				.uv(70, 56).cuboid("l_shin", -1.1219F, 5.3375F, -0.7563F, 2, 2, 2, new Dilation(-0.0250F, -0.0250F, -0.0250F), 70, 56),
			ModelTransform.pivot(3.778125F, -8.775F, 1.51125F)
		);
		leftLeg.addChild(
			"left_foot",
			ModelPartBuilder.create()
				.uv(74, 47).cuboid("l_foot_sole", -1.1344F, -0.9875F, -3.6578F, 3, 1, 5, new Dilation(0.0844F, -0.0125F, -0.2453F), 74, 47)
				.uv(60, 62).cuboid("l_foot_front", -0.6344F, -0.8656F, -5.2656F, 2, 1, 2, new Dilation(0.0969F, -0.1344F, -0.1469F), 60, 62)
				.uv(80, 56).cuboid("l_foot_instep", -0.8781F, -1.7188F, -1.9875F, 2, 1, 3, new Dilation(0.0969F, -0.2563F, -0.0375F), 80, 56),
			ModelTransform.of(-0.121875F, 8.775F, 0.24375F, 0.0F, -0.3926991F, 0.0F)
		);

		return TexturedModelData.of(modelData, 256, 256);
	}

	@Override
	public ModelPart getPart() {
		return this.wrapperRoot;
	}

	@Override
	public void setAngles(
		NaiWaEntity entity,
		float limbAngle,
		float limbDistance,
		float animationProgress,
		float headYaw,
		float headPitch
	) {
		this.getPart().traverse().forEach(ModelPart::resetTransform);

		boolean armored = entity.getVariant().isMuscleWa();
		this.armorHelmet.visible = armored;
		this.armorBackPouch.visible = armored;
		this.rightPauldron.visible = armored;
		this.leftPauldron.visible = armored;

		float tickFraction = Math.max(0.0F, animationProgress - entity.age);
		float skillAge = entity.getSkillElapsed() + tickFraction;
		byte skillState = entity.getSkillState();

		// 常规蛙步迈步与手臂摆动
		float legSwing = MathHelper.cos(limbAngle * 0.72F) * 0.78F * limbDistance;
		this.rightLeg.pitch = legSwing;
		this.leftLeg.pitch = -legSwing;

		float armSwing = MathHelper.cos(limbAngle * 0.72F) * 0.58F * limbDistance;
		this.rightArm.pitch = -armSwing;
		this.leftArm.pitch = armSwing;

		this.body.roll = MathHelper.sin(limbAngle * 0.72F) * 0.06F * limbDistance;
		this.body.yaw = MathHelper.clamp(headYaw, -35.0F, 35.0F) * 0.017453292F * 0.28F;

		// 近战重掌拍击挥臂演出
		if (this.handSwingProgress > 0.0F) {
			float swing = MathHelper.sin(this.handSwingProgress * MathHelper.PI);
			this.rightArm.pitch -= swing * 1.45F;
			this.leftArm.pitch -= swing * 0.95F;
			this.body.pitch += swing * 0.16F;
		}

		switch (skillState) {
			case NaiWaEntity.SKILL_CROAK_CHARGE -> {
				float p = MathHelper.clamp(skillAge / 24.0F, 0.0F, 1.0F);
				this.body.pitch = -0.14F * p;
				this.bellyDome.xScale = 1.0F + 0.34F * p;
				this.bellyDome.yScale = 1.0F + 0.22F * p;
				this.bellyDome.zScale = 1.0F + 0.55F * p;
				this.rightArm.roll = 0.38F * p;
				this.leftArm.roll = -0.38F * p;
			}
			case NaiWaEntity.SKILL_LAUGHING -> {
				float shake = MathHelper.sin(animationProgress * 0.65F);
				this.body.pitch = 0.18F + shake * 0.11F;
				this.body.roll = MathHelper.cos(animationProgress * 0.32F) * 0.07F;
				this.rightArm.pitch = -0.95F + shake * 0.10F;
				this.rightArm.yaw = 0.52F;
				this.rightArm.roll = -0.36F;
				this.leftArm.pitch = -0.95F + shake * 0.10F;
				this.leftArm.yaw = -0.52F;
				this.leftArm.roll = 0.36F;
				this.bellyDome.zScale = 1.08F + shake * 0.06F;
			}
			case NaiWaEntity.SKILL_TONGUE -> {
				this.body.pitch = 0.22F;
				this.rightArm.roll = 0.28F;
				this.leftArm.roll = -0.28F;
			}
			case NaiWaEntity.SKILL_LEAP_CHARGE -> {
				float p = MathHelper.clamp(skillAge / 12.0F, 0.0F, 1.0F);
				this.bodyRoot.pivotY = 24.0F + 2.4F * p;
				this.body.pitch = 0.32F * p;
				this.rightLeg.pitch = -0.55F * p;
				this.leftLeg.pitch = -0.55F * p;
				this.rightArm.pitch = 0.42F * p;
				this.leftArm.pitch = 0.42F * p;
			}
			case NaiWaEntity.SKILL_LEAPING -> {
				this.body.pitch = 0.28F;
				this.rightArm.pitch = -1.75F;
				this.leftArm.pitch = -1.75F;
				this.rightLeg.pitch = 0.72F;
				this.leftLeg.pitch = 0.72F;
			}
			case NaiWaEntity.SKILL_BELLY_FLOP_STUN -> {
				this.bodyRoot.pivotY = 15.1F;
				this.bodyRoot.pitch = 1.48F;
				float flail = MathHelper.sin(animationProgress * 0.52F);
				this.rightArm.roll = 0.75F + flail * 0.24F;
				this.leftArm.roll = -0.75F - flail * 0.24F;
				this.rightLeg.pitch = 0.35F + flail * 0.20F;
				this.leftLeg.pitch = 0.35F - flail * 0.20F;
			}
			case NaiWaEntity.SKILL_STAGGER -> {
				this.body.pitch = -0.26F;
				this.body.roll = MathHelper.sin(animationProgress * 0.85F) * 0.14F;
				this.rightArm.pitch = -0.60F;
				this.leftArm.pitch = -0.60F;
			}
			case NaiWaEntity.SKILL_ADMIRE_BLOCK -> {
				this.body.roll = 0.16F;
				this.body.pitch = 0.10F;
			}
			default -> {
				float breath = MathHelper.sin(animationProgress * 0.10F) * 0.04F;
				this.bellyDome.zScale = 1.0F + breath;
				this.rightArm.roll = 0.08F + breath * 0.5F;
				this.leftArm.roll = -0.08F - breath * 0.5F;
			}
		}
	}

	/**
	 * 将矩阵栈精确变换至右手握持点，供 NaiWaHeldItemFeatureRenderer 渲染武器使用。
	 */
	public void transformToRightHand(MatrixStack matrices) {
		this.bodyRoot.rotate(matrices);
		this.body.rotate(matrices);
		this.rightArm.rotate(matrices);
		this.rightHand.rotate(matrices);
	}
}
