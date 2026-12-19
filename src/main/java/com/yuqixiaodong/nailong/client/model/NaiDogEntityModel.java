package com.yuqixiaodong.nailong.client.model;

import com.yuqixiaodong.nailong.Nailoong;
import com.yuqixiaodong.nailong.entity.NaiDogEntity;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;

/**
 * Sculpted 3D entity model for NaiDog (奶狗), matching models/奶狗三视图.jpg proportions
 * with smooth head-to-torso flow, floppy olive-brown ears, 3-segment J-hook tail,
 * 3-toed brown paws, and a 256x256 HD texture atlas.
 */
public class NaiDogEntityModel extends SinglePartEntityModel<NaiDogEntity> {
	public static final EntityModelLayer LAYER = new EntityModelLayer(Nailoong.id("nai_dog"), "main");

	private final ModelPart root;
	private final ModelPart dogRoot;
	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart rightEar;
	private final ModelPart leftEar;
	private final ModelPart tailBase;
	private final ModelPart tailMid;
	private final ModelPart tailTip;
	private final ModelPart frontRightLeg;
	private final ModelPart frontLeftLeg;
	private final ModelPart backRightLeg;
	private final ModelPart backLeftLeg;
	private final ModelPart awakenedSpineCrystals;
	private final ModelPart awakenedNeckCrystals;
	private final ModelPart awakenedTailCrystals;

	public NaiDogEntityModel(ModelPart root) {
		this.root = root;
		this.dogRoot = root.getChild("dog_root");
		this.body = this.dogRoot.getChild("body");
		this.head = this.body.getChild("head");
		this.rightEar = this.head.getChild("right_ear");
		this.leftEar = this.head.getChild("left_ear");
		this.tailBase = this.body.getChild("tail_base");
		this.tailMid = this.tailBase.getChild("tail_mid");
		this.tailTip = this.tailMid.getChild("tail_tip");
		this.frontRightLeg = this.dogRoot.getChild("front_right_leg");
		this.frontLeftLeg = this.dogRoot.getChild("front_left_leg");
		this.backRightLeg = this.dogRoot.getChild("back_right_leg");
		this.backLeftLeg = this.dogRoot.getChild("back_left_leg");
		this.awakenedSpineCrystals = this.body.getChild("awakened_spine_crystals");
		this.awakenedNeckCrystals = this.body.getChild("awakened_neck_crystals");
		this.awakenedTailCrystals = this.tailTip.getChild("awakened_tail_crystals");
		this.awakenedSpineCrystals.visible = false;
		this.awakenedNeckCrystals.visible = false;
		this.awakenedTailCrystals.visible = false;
	}

	public static TexturedModelData getTexturedModelData() {
		ModelData modelData = new ModelData();
		ModelPartData root = modelData.getRoot();

		ModelPartData dogRoot = root.addChild(
			"dog_root",
			ModelPartBuilder.create(),
			ModelTransform.pivot(0.0000F, 24.0000F, 0.0000F)
		);

		ModelPartData body = dogRoot.addChild(
			"body",
			ModelPartBuilder.create()
				.uv(81, 46).cuboid("torso_core", -4.0000F, -1.4500F, -3.7500F, 8, 3, 8, new Dilation(0.0000F, -0.1000F, 0.1000F), 81, 46)
				.uv(114, 46).cuboid("torso_upper", -3.5000F, -2.2500F, -3.6500F, 7, 2, 8, new Dilation(0.0000F, -0.1000F, -0.2000F), 114, 46)
				.uv(26, 59).cuboid("torso_spine", -2.5000F, -2.5000F, -2.4500F, 5, 1, 6, new Dilation(0.2000F, 0.0500F, 0.2000F), 26, 59)
				.uv(114, 1).cuboid("torso_belly", -7.0000F, -0.1000F, -6.9500F, 14, 3, 14, new Dilation(-3.5000F, -0.6500F, -3.2000F), 114, 1)
				.uv(171, 1).cuboid("torso_belly_btm", -5.0000F, 1.1500F, -5.9500F, 10, 2, 12, new Dilation(-2.4000F, -0.5000F, -2.9000F), 171, 1)
				.uv(42, 46).cuboid("chest_core", -7.0000F, -2.9500F, -6.2500F, 14, 6, 5, new Dilation(-3.2000F, -1.3500F, -1.2500F), 42, 46)
				.uv(1, 46).cuboid("chest_front", -8.0000F, -3.7000F, -6.6500F, 16, 8, 4, new Dilation(-4.7000F, -2.5500F, -0.9500F), 1, 46)
				.uv(180, 46).cuboid("chest_belly_low", -6.0000F, -0.4000F, -5.7500F, 12, 4, 4, new Dilation(-3.1000F, -1.2500F, -0.8000F), 180, 46)
				.uv(145, 46).cuboid("chest_belly_tip", -7.0000F, -2.4500F, -6.7500F, 14, 6, 3, new Dilation(-4.4000F, -1.9000F, -0.8000F), 145, 46)
				.uv(168, 59).cuboid("neck_collar_low", -3.5000F, -2.5000F, -5.4000F, 7, 2, 3, new Dilation(-0.1000F, 0.2000F, -0.1000F), 168, 59)
				.uv(210, 59).cuboid("neck_collar_mid", -3.0000F, -3.4000F, -4.7000F, 6, 2, 3, new Dilation(0.1000F, 0.0500F, 0.0000F), 210, 59)
				.uv(229, 59).cuboid("neck_slope_a", -3.0000F, -3.4500F, -3.6000F, 6, 2, 3, new Dilation(-0.1000F, -0.1500F, -0.2000F), 229, 59)
				.uv(1, 67).cuboid("neck_slope_b", -3.0000F, -2.9500F, -2.5000F, 6, 2, 3, new Dilation(0.0000F, -0.2000F, -0.2000F), 1, 67)
				.uv(189, 59).cuboid("rump_main", -4.0000F, -1.5000F, 3.3000F, 8, 3, 2, new Dilation(-0.2500F, 0.0500F, 0.1500F), 189, 59)
				.uv(155, 67).cuboid("rump_upper", -3.0000F, -2.2500F, 3.1000F, 6, 2, 2, new Dilation(0.0500F, -0.1000F, 0.0500F), 155, 67)
				.uv(172, 67).cuboid("rump_lower", -3.0000F, 0.3500F, 3.1000F, 6, 2, 2, new Dilation(0.0000F, -0.1500F, 0.0000F), 172, 67)
				.uv(189, 67).cuboid("rump_cap", -3.0000F, -0.9500F, 4.2500F, 6, 2, 2, new Dilation(-0.1000F, 0.2000F, -0.2500F), 189, 67)
				.uv(118, 73).cuboid("rump_tip", -2.0000F, -0.9000F, 5.3000F, 4, 2, 1, new Dilation(0.1000F, -0.1500F, -0.0500F), 118, 73),
			ModelTransform.pivot(0.0000F, -7.0000F, 0.5000F)
		);

		ModelPartData head = body.addChild(
			"head",
			ModelPartBuilder.create()
				.uv(18, 73).cuboid("head_crown", -2.0000F, -3.7500F, -1.1500F, 4, 1, 3, new Dilation(-0.1000F, -0.1250F, 0.0000F), 18, 73)
				.uv(20, 67).cuboid("head_dome", -2.5000F, -3.0500F, -1.8500F, 5, 1, 4, new Dilation(0.1000F, 0.0750F, 0.0000F), 20, 67)
				.uv(49, 59).cuboid("head_brow", -3.0000F, -2.5500F, -2.5000F, 6, 2, 5, new Dilation(0.1000F, -0.2750F, -0.2000F), 49, 59)
				.uv(213, 46).cuboid("head_upper", -3.5000F, -1.3500F, -2.6500F, 7, 2, 5, new Dilation(-0.1000F, 0.0000F, 0.0500F), 213, 46)
				.uv(1, 59).cuboid("head_cheeks", -3.5000F, 0.0000F, -2.7000F, 7, 2, 5, new Dilation(0.1500F, 0.0500F, 0.1500F), 1, 59)
				.uv(72, 59).cuboid("head_chin", -3.0000F, 1.1000F, -2.6500F, 6, 2, 5, new Dilation(0.2000F, -0.2500F, -0.0500F), 72, 59)
				.uv(95, 59).cuboid("head_throat_ball", -3.0000F, 1.3500F, -1.6500F, 6, 2, 4, new Dilation(0.0500F, -0.0500F, 0.2000F), 95, 59)
				.uv(33, 73).cuboid("head_nape_top", -2.5000F, -2.8000F, 0.7500F, 5, 2, 2, new Dilation(0.0000F, -0.2500F, -0.2500F), 33, 73)
				.uv(206, 67).cuboid("head_nape_hi", -3.0000F, -1.8000F, 1.1500F, 6, 2, 2, new Dilation(-0.2000F, -0.1500F, -0.1000F), 206, 67)
				.uv(223, 67).cuboid("head_nape_mid", -3.0000F, -0.6500F, 1.4500F, 6, 2, 2, new Dilation(0.0000F, -0.0500F, 0.0000F), 223, 67)
				.uv(1, 73).cuboid("head_nape_lo", -3.0000F, 0.4500F, 1.4500F, 6, 2, 2, new Dilation(0.0000F, -0.1000F, 0.0500F), 1, 73)
				.uv(216, 73).cuboid("head_forehead", -2.5000F, -2.3500F, -2.6500F, 5, 1, 1, new Dilation(0.1000F, 0.1250F, 0.1000F), 216, 73)
				.uv(1, 1).cuboid("face_front", -26.0000F, -19.6500F, -4.6000F, 52, 40, 4, new Dilation(-23.0000F, -17.9000F, -1.5000F), 1, 1),
			ModelTransform.pivot(0.0000F, -3.4000F, -4.6000F)
		);

		head.addChild(
			"right_ear",
			ModelPartBuilder.create()
				.uv(129, 73).cuboid("r_ear_fold", -1.4000F, -1.0000F, -1.0500F, 2, 1, 2, new Dilation(-0.2000F, 0.0250F, 0.0250F), 129, 73)
				.uv(65, 67).cuboid("r_ear_upper", -1.9000F, -0.5500F, -1.4500F, 2, 2, 3, new Dilation(-0.3000F, -0.0750F, -0.2250F), 65, 67)
				.uv(87, 67).cuboid("r_ear_mid", -1.6200F, 0.8500F, -1.4000F, 1, 2, 3, new Dilation(0.1500F, -0.0500F, -0.1250F), 87, 67)
				.uv(183, 73).cuboid("r_ear_lower", -1.6400F, 2.4500F, -0.8800F, 1, 1, 2, new Dilation(0.0500F, 0.0500F, 0.1250F), 183, 73)
				.uv(190, 73).cuboid("r_ear_tip", -1.6200F, 3.1500F, -0.8600F, 1, 1, 2, new Dilation(-0.0750F, -0.1400F, -0.2000F), 190, 73)
				.uv(141, 67).cuboid("r_ear_inner", -1.0200F, 0.1000F, -0.9200F, 1, 3, 2, new Dilation(-0.1750F, -0.2750F, 0.0000F), 141, 67),
			ModelTransform.of(-2.8500F, -2.4000F, 0.2500F, 0.14000F, 0.08000F, 0.16000F)
		);

		head.addChild(
			"left_ear",
			ModelPartBuilder.create()
				.uv(138, 73).cuboid("l_ear_fold", -0.6000F, -1.0000F, -1.0500F, 2, 1, 2, new Dilation(-0.2000F, 0.0250F, 0.0250F), 138, 73)
				.uv(76, 67).cuboid("l_ear_upper", -0.1000F, -0.5500F, -1.4500F, 2, 2, 3, new Dilation(-0.3000F, -0.0750F, -0.2250F), 76, 67)
				.uv(96, 67).cuboid("l_ear_mid", 0.6200F, 0.8500F, -1.4000F, 1, 2, 3, new Dilation(0.1500F, -0.0500F, -0.1250F), 96, 67)
				.uv(197, 73).cuboid("l_ear_lower", 0.6400F, 2.4500F, -0.8800F, 1, 1, 2, new Dilation(0.0500F, 0.0500F, 0.1250F), 197, 73)
				.uv(204, 73).cuboid("l_ear_tip", 0.6200F, 3.1500F, -0.8600F, 1, 1, 2, new Dilation(-0.0750F, -0.1400F, -0.2000F), 204, 73)
				.uv(148, 67).cuboid("l_ear_inner", 0.0200F, 0.1000F, -0.9200F, 1, 3, 2, new Dilation(-0.1750F, -0.2750F, 0.0000F), 148, 67),
			ModelTransform.of(2.8500F, -2.4000F, 0.2500F, 0.14000F, -0.08000F, -0.16000F)
		);

		ModelPartData tailBase = body.addChild(
			"tail_base",
			ModelPartBuilder.create()
				.uv(100, 73).cuboid("tail_seg0", -1.0000F, -1.9000F, -1.0000F, 2, 2, 2, new Dilation(-0.0750F, 0.1500F, -0.0750F), 100, 73),
			ModelTransform.of(0.0000F, -0.8500F, 5.2000F, -1.12000F, 0.00000F, 0.00000F)
		);

		ModelPartData tailMid = tailBase.addChild(
			"tail_mid",
			ModelPartBuilder.create()
				.uv(109, 73).cuboid("tail_seg1", -1.0000F, -1.9000F, -1.0000F, 2, 2, 2, new Dilation(-0.2250F, 0.1000F, -0.2250F), 109, 73),
			ModelTransform.of(0.0000F, -1.5500F, 0.0000F, 0.68000F, 0.00000F, 0.00000F)
		);

		ModelPartData tailTip = tailMid.addChild(
			"tail_tip",
			ModelPartBuilder.create()
				.uv(211, 73).cuboid("tail_seg2", -0.5000F, -1.7500F, -0.5000F, 1, 2, 1, new Dilation(0.1000F, -0.1250F, 0.1000F), 211, 73)
				.uv(229, 73).cuboid("tail_cap", -0.5000F, -2.0500F, -0.5000F, 1, 1, 1, new Dilation(-0.0750F, -0.1250F, -0.0750F), 229, 73),
			ModelTransform.of(0.0000F, -1.6000F, 0.0000F, 0.62000F, 0.00000F, 0.00000F)
		);

		// Tier-1 awakened amber crystal clusters (hidden in Pass 1; drawn in Pass 2 via NaiDogCrystalFeatureRenderer)
		ModelPartData spineCrystals = body.addChild("awakened_spine_crystals", ModelPartBuilder.create(), ModelTransform.NONE);
		spineCrystals.addChild("cryst_spine_1", ModelPartBuilder.create().uv(0, 96).cuboid(-0.65F, -2.45F, -0.65F, 1.3F, 2.7F, 1.3F), ModelTransform.of(0.0F, -2.15F, -1.65F, -0.42F, 0.0F, 0.0F));
		spineCrystals.addChild("cryst_spine_2", ModelPartBuilder.create().uv(20, 96).cuboid(-0.80F, -3.30F, -0.75F, 1.6F, 3.6F, 1.5F), ModelTransform.of(0.0F, -2.25F, -0.15F, -0.48F, 0.0F, 0.0F));
		spineCrystals.addChild("cryst_spine_3", ModelPartBuilder.create().uv(40, 96).cuboid(-0.70F, -2.75F, -0.70F, 1.4F, 3.0F, 1.4F), ModelTransform.of(0.0F, -2.15F, 1.55F, -0.56F, 0.0F, 0.0F));
		spineCrystals.addChild("cryst_spine_4", ModelPartBuilder.create().uv(60, 96).cuboid(-0.55F, -2.05F, -0.55F, 1.1F, 2.3F, 1.1F), ModelTransform.of(0.0F, -1.95F, 3.05F, -0.68F, 0.0F, 0.0F));

		ModelPartData neckCrystals = body.addChild("awakened_neck_crystals", ModelPartBuilder.create(), ModelTransform.NONE);
		neckCrystals.addChild("cryst_neck_r", ModelPartBuilder.create().uv(80, 96).cuboid(-0.55F, -2.35F, -0.55F, 1.1F, 2.6F, 1.1F), ModelTransform.of(-2.65F, -2.15F, -2.35F, -0.38F, -0.25F, -0.68F));
		neckCrystals.addChild("cryst_neck_l", ModelPartBuilder.create().uv(100, 96).cuboid(-0.55F, -2.35F, -0.55F, 1.1F, 2.6F, 1.1F), ModelTransform.of(2.65F, -2.15F, -2.35F, -0.38F, 0.25F, 0.68F));
		neckCrystals.addChild("cryst_neck_mid", ModelPartBuilder.create().uv(0, 120).cuboid(-0.50F, -1.65F, -0.50F, 1.0F, 1.9F, 1.0F), ModelTransform.of(0.0F, -2.75F, -2.85F, -0.52F, 0.0F, 0.0F));

		ModelPartData tailCrystals = tailTip.addChild("awakened_tail_crystals", ModelPartBuilder.create(), ModelTransform.NONE);
		tailCrystals.addChild("cryst_tail_main", ModelPartBuilder.create().uv(20, 120).cuboid(-0.45F, -1.55F, -0.45F, 0.9F, 1.7F, 0.9F), ModelTransform.of(0.0F, -1.65F, 0.0F, -0.20F, 0.0F, 0.0F));
		tailCrystals.addChild("cryst_tail_side", ModelPartBuilder.create().uv(40, 120).cuboid(-0.35F, -1.15F, -0.35F, 0.7F, 1.3F, 0.7F), ModelTransform.of(0.35F, -1.25F, 0.15F, -0.32F, 0.35F, 0.52F));

		dogRoot.addChild(
			"front_right_leg",
			ModelPartBuilder.create()
				.uv(116, 59).cuboid("frf_upper", -1.5000F, -0.8000F, -1.5000F, 3, 3, 3, new Dilation(-0.3250F, -0.2500F, -0.2750F), 116, 59)
				.uv(105, 67).cuboid("frf_lower", -1.0000F, 1.4500F, -1.0500F, 2, 3, 2, new Dilation(0.1000F, -0.2000F, 0.1250F), 105, 67)
				.uv(48, 73).cuboid("frf_paw_sole", -1.5000F, 4.4500F, -1.9500F, 3, 1, 3, new Dilation(-0.2250F, -0.0500F, -0.1250F), 48, 73)
				.uv(147, 73).cuboid("frf_paw_dome", -1.0000F, 4.0800F, -1.4500F, 2, 1, 2, new Dilation(0.1000F, -0.1750F, 0.1250F), 147, 73)
				.uv(234, 73).cuboid("frf_toe_c", -0.5000F, 4.5500F, -2.2500F, 1, 1, 1, new Dilation(-0.1100F, -0.1500F, -0.1250F), 234, 73)
				.uv(239, 73).cuboid("frf_toe_r", -1.2800F, 4.5500F, -2.0800F, 1, 1, 1, new Dilation(-0.1300F, -0.1500F, -0.1250F), 239, 73)
				.uv(244, 73).cuboid("frf_toe_l", 0.2800F, 4.5500F, -2.0800F, 1, 1, 1, new Dilation(-0.1300F, -0.1500F, -0.1250F), 244, 73),
			ModelTransform.pivot(-2.3500F, -5.4000F, -2.9000F)
		);

		dogRoot.addChild(
			"front_left_leg",
			ModelPartBuilder.create()
				.uv(129, 59).cuboid("flf_upper", -1.5000F, -0.8000F, -1.5000F, 3, 3, 3, new Dilation(-0.3250F, -0.2500F, -0.2750F), 129, 59)
				.uv(114, 67).cuboid("flf_lower", -1.0000F, 1.4500F, -1.0500F, 2, 3, 2, new Dilation(0.1000F, -0.2000F, 0.1250F), 114, 67)
				.uv(61, 73).cuboid("flf_paw_sole", -1.5000F, 4.4500F, -1.9500F, 3, 1, 3, new Dilation(-0.2250F, -0.0500F, -0.1250F), 61, 73)
				.uv(156, 73).cuboid("flf_paw_dome", -1.0000F, 4.0800F, -1.4500F, 2, 1, 2, new Dilation(0.1000F, -0.1750F, 0.1250F), 156, 73)
				.uv(249, 73).cuboid("flf_toe_c", -0.5000F, 4.5500F, -2.2500F, 1, 1, 1, new Dilation(-0.1100F, -0.1500F, -0.1250F), 249, 73)
				.uv(1, 78).cuboid("flf_toe_r", -1.2800F, 4.5500F, -2.0800F, 1, 1, 1, new Dilation(-0.1300F, -0.1500F, -0.1250F), 1, 78)
				.uv(6, 78).cuboid("flf_toe_l", 0.2800F, 4.5500F, -2.0800F, 1, 1, 1, new Dilation(-0.1300F, -0.1500F, -0.1250F), 6, 78),
			ModelTransform.pivot(2.3500F, -5.4000F, -2.9000F)
		);

		dogRoot.addChild(
			"back_right_leg",
			ModelPartBuilder.create()
				.uv(142, 59).cuboid("brb_upper", -1.5000F, -0.8000F, -1.5000F, 3, 3, 3, new Dilation(-0.2750F, -0.2500F, -0.1250F), 142, 59)
				.uv(123, 67).cuboid("brb_lower", -1.0000F, 1.4500F, -1.0500F, 2, 3, 2, new Dilation(0.1000F, -0.2000F, 0.1250F), 123, 67)
				.uv(74, 73).cuboid("brb_paw_sole", -1.5000F, 4.4500F, -1.9500F, 3, 1, 3, new Dilation(-0.2250F, -0.0500F, -0.1250F), 74, 73)
				.uv(165, 73).cuboid("brb_paw_dome", -1.0000F, 4.0800F, -1.4500F, 2, 1, 2, new Dilation(0.1000F, -0.1750F, 0.1250F), 165, 73)
				.uv(11, 78).cuboid("brb_toe_c", -0.5000F, 4.5500F, -2.2500F, 1, 1, 1, new Dilation(-0.1100F, -0.1500F, -0.1250F), 11, 78)
				.uv(16, 78).cuboid("brb_toe_r", -1.2800F, 4.5500F, -2.0800F, 1, 1, 1, new Dilation(-0.1300F, -0.1500F, -0.1250F), 16, 78)
				.uv(21, 78).cuboid("brb_toe_l", 0.2800F, 4.5500F, -2.0800F, 1, 1, 1, new Dilation(-0.1300F, -0.1500F, -0.1250F), 21, 78)
				.uv(39, 67).cuboid("brb_haunch", -1.5000F, -0.7500F, -1.1500F, 3, 2, 3, new Dilation(-0.2250F, 0.1000F, -0.1000F), 39, 67),
			ModelTransform.pivot(-2.4000F, -5.4000F, 3.8000F)
		);

		dogRoot.addChild(
			"back_left_leg",
			ModelPartBuilder.create()
				.uv(155, 59).cuboid("blb_upper", -1.5000F, -0.8000F, -1.5000F, 3, 3, 3, new Dilation(-0.2750F, -0.2500F, -0.1250F), 155, 59)
				.uv(132, 67).cuboid("blb_lower", -1.0000F, 1.4500F, -1.0500F, 2, 3, 2, new Dilation(0.1000F, -0.2000F, 0.1250F), 132, 67)
				.uv(87, 73).cuboid("blb_paw_sole", -1.5000F, 4.4500F, -1.9500F, 3, 1, 3, new Dilation(-0.2250F, -0.0500F, -0.1250F), 87, 73)
				.uv(174, 73).cuboid("blb_paw_dome", -1.0000F, 4.0800F, -1.4500F, 2, 1, 2, new Dilation(0.1000F, -0.1750F, 0.1250F), 174, 73)
				.uv(26, 78).cuboid("blb_toe_c", -0.5000F, 4.5500F, -2.2500F, 1, 1, 1, new Dilation(-0.1100F, -0.1500F, -0.1250F), 26, 78)
				.uv(31, 78).cuboid("blb_toe_r", -1.2800F, 4.5500F, -2.0800F, 1, 1, 1, new Dilation(-0.1300F, -0.1500F, -0.1250F), 31, 78)
				.uv(36, 78).cuboid("blb_toe_l", 0.2800F, 4.5500F, -2.0800F, 1, 1, 1, new Dilation(-0.1300F, -0.1500F, -0.1250F), 36, 78)
				.uv(52, 67).cuboid("blb_haunch", -1.5000F, -0.7500F, -1.1500F, 3, 2, 3, new Dilation(-0.2250F, 0.1000F, -0.1000F), 52, 67),
			ModelTransform.pivot(2.4000F, -5.4000F, 3.8000F)
		);

		return TexturedModelData.of(modelData, 256, 256);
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

		float lookYaw = MathHelper.clamp(headYaw, -38.0F, 38.0F) * 0.017453292F;
		float lookPitch = MathHelper.clamp(headPitch, -30.0F, 30.0F) * 0.017453292F;
		this.head.yaw = lookYaw;
		this.head.pitch = lookPitch;

		// Subtle idle breathing & ear micro-bob
		float breath = MathHelper.sin(animationProgress * 0.12F);
		this.body.yScale = 1.0F + breath * 0.018F;
		this.body.xScale = 1.0F + breath * 0.012F;
		this.rightEar.roll += breath * 0.03F;
		this.leftEar.roll -= breath * 0.03F;

		// Cheerful multi-joint phase-cascaded tail wag
		float wagSpeed = entity.isTamed() ? 0.52F : 0.28F;
		float wagAmp = entity.isTamed() ? 0.36F : 0.22F;
		float wagScale = 1.0F + limbDistance * 0.55F;
		float wagBase = MathHelper.sin(animationProgress * wagSpeed) * wagAmp * wagScale;
		float wagMid = MathHelper.sin(animationProgress * wagSpeed - 0.55F) * wagAmp * 0.65F * wagScale;
		float wagTip = MathHelper.sin(animationProgress * wagSpeed - 1.10F) * wagAmp * 0.55F * wagScale;

		if (entity.isInSittingPose()) {
			this.body.pivotY = -5.35F;
			this.body.pitch = -0.32F;
			this.head.pivotY = -3.20F;
			this.head.pivotZ = -4.40F;
			this.head.pitch = lookPitch * 0.80F + 0.28F;

			this.frontRightLeg.pivotY = -5.4327F;
			this.frontLeftLeg.pivotY = -5.4327F;
			this.frontRightLeg.pivotZ = -2.75F;
			this.frontLeftLeg.pivotZ = -2.75F;
			this.frontRightLeg.pitch = -0.04F;
			this.frontLeftLeg.pitch = -0.04F;

			this.backRightLeg.pivotX = -2.85F;
			this.backLeftLeg.pivotX = 2.85F;
			this.backRightLeg.pivotY = -1.8885F;
			this.backLeftLeg.pivotY = -1.8885F;
			this.backRightLeg.pivotZ = 3.55F;
			this.backLeftLeg.pivotZ = 3.55F;
			this.backRightLeg.pitch = -1.46F;
			this.backLeftLeg.pitch = -1.46F;
			this.backRightLeg.yaw = -0.32F;
			this.backLeftLeg.yaw = 0.32F;

			this.tailBase.pitch = -0.82F;
		} else {
			// Quadruped trot: diagonal gait, gentle bounce, subtle body roll, and ear bounce
			float swing = MathHelper.cos(limbAngle * 0.72F) * 1.15F * limbDistance;
			this.frontRightLeg.pitch = swing;
			this.backLeftLeg.pitch = swing;
			this.frontLeftLeg.pitch = -swing;
			this.backRightLeg.pitch = -swing;

			float trotBounce = Math.abs(MathHelper.sin(limbAngle * 0.72F)) * 0.45F * limbDistance;
			this.dogRoot.pivotY -= trotBounce;
			this.body.roll = MathHelper.sin(limbAngle * 0.72F) * 0.06F * limbDistance;

			float earBounce = MathHelper.cos(limbAngle * 1.44F) * 0.08F * limbDistance;
			this.rightEar.pitch += earBounce;
			this.leftEar.pitch += earBounce;
		}

		if (entity.isBarking()) {
			// Taunt bark: energetic upward head tilt, flared ears, and brisk wag
			float barkPulse = MathHelper.sin(animationProgress * 1.50F);
			this.body.pitch += -0.10F + barkPulse * 0.03F;
			this.head.pitch = lookPitch * 0.50F - 0.34F + barkPulse * 0.09F;
			this.rightEar.roll += 0.26F + Math.abs(barkPulse) * 0.08F;
			this.leftEar.roll -= 0.26F + Math.abs(barkPulse) * 0.08F;
			this.tailBase.pitch += 0.10F;
			wagBase = MathHelper.sin(animationProgress * 1.20F) * 0.45F;
			wagMid = MathHelper.sin(animationProgress * 1.20F - 0.50F) * 0.35F;
			wagTip = MathHelper.sin(animationProgress * 1.20F - 1.00F) * 0.30F;
		}

		this.tailBase.yaw = wagBase;
		this.tailMid.yaw = wagMid;
		this.tailTip.yaw = wagTip;

		// Keep crystal clusters hidden during Pass 1 base texture render
		this.awakenedSpineCrystals.visible = false;
		this.awakenedNeckCrystals.visible = false;
		this.awakenedTailCrystals.visible = false;
	}

	/**
	 * Pass 2 专用：仅在奶狗 1 阶觉醒时渲染背脊、脖颈与尾尖的半透明微发光琥珀晶刺。
	 */
	public void renderAwakenedCrystals(MatrixStack matrices, VertexConsumer consumer, int light, int overlay) {
		this.awakenedSpineCrystals.visible = true;
		this.awakenedNeckCrystals.visible = true;
		this.awakenedTailCrystals.visible = true;

		matrices.push();
		this.dogRoot.rotate(matrices);
		this.body.rotate(matrices);
		this.awakenedSpineCrystals.render(matrices, consumer, light, overlay);
		this.awakenedNeckCrystals.render(matrices, consumer, light, overlay);

		this.tailBase.rotate(matrices);
		this.tailMid.rotate(matrices);
		this.tailTip.rotate(matrices);
		this.awakenedTailCrystals.render(matrices, consumer, light, overlay);
		matrices.pop();

		this.awakenedSpineCrystals.visible = false;
		this.awakenedNeckCrystals.visible = false;
		this.awakenedTailCrystals.visible = false;
	}
}
