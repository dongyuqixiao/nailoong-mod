package com.yuqixiaodong.nailong.client.model;

import com.yuqixiaodong.nailong.Nailoong;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.EntityModelLayer;

public class NaiGemArmorModel {
	public static final EntityModelLayer LAYER = new EntityModelLayer(Nailoong.id("nailoong_gem_armor"), "main");

	public final ModelPart headCore;
	public final ModelPart headDetail;
	public final ModelPart headShell;
	public final ModelPart chestCore;
	public final ModelPart chestDetail;
	public final ModelPart chestShell;
	public final ModelPart rightArmCore;
	public final ModelPart rightArmDetail;
	public final ModelPart rightArmShell;
	public final ModelPart leftArmCore;
	public final ModelPart leftArmDetail;
	public final ModelPart leftArmShell;
	public final ModelPart fpRightArmCore;
	public final ModelPart fpRightArmDetail;
	public final ModelPart fpRightArmShell;
	public final ModelPart fpLeftArmCore;
	public final ModelPart fpLeftArmDetail;
	public final ModelPart fpLeftArmShell;
	public final ModelPart legsBodyCore;
	public final ModelPart legsBodyDetail;
	public final ModelPart legsBodyShell;
	public final ModelPart rightThighCore;
	public final ModelPart rightThighShell;
	public final ModelPart leftThighCore;
	public final ModelPart leftThighShell;
	public final ModelPart rightBootCore;
	public final ModelPart rightBootDetail;
	public final ModelPart rightBootShell;
	public final ModelPart leftBootCore;
	public final ModelPart leftBootDetail;
	public final ModelPart leftBootShell;

	public NaiGemArmorModel(ModelPart root) {
		this.headCore = root.getChild("head_core");
		this.headDetail = root.getChild("head_detail");
		this.headShell = root.getChild("head_shell");
		this.chestCore = root.getChild("chest_core");
		this.chestDetail = root.getChild("chest_detail");
		this.chestShell = root.getChild("chest_shell");
		this.rightArmCore = root.getChild("right_arm_core");
		this.rightArmDetail = root.getChild("right_arm_detail");
		this.rightArmShell = root.getChild("right_arm_shell");
		this.leftArmCore = root.getChild("left_arm_core");
		this.leftArmDetail = root.getChild("left_arm_detail");
		this.leftArmShell = root.getChild("left_arm_shell");
		this.fpRightArmCore = root.getChild("fp_right_arm_core");
		this.fpRightArmDetail = root.getChild("fp_right_arm_detail");
		this.fpRightArmShell = root.getChild("fp_right_arm_shell");
		this.fpLeftArmCore = root.getChild("fp_left_arm_core");
		this.fpLeftArmDetail = root.getChild("fp_left_arm_detail");
		this.fpLeftArmShell = root.getChild("fp_left_arm_shell");
		this.legsBodyCore = root.getChild("legs_body_core");
		this.legsBodyDetail = root.getChild("legs_body_detail");
		this.legsBodyShell = root.getChild("legs_body_shell");
		this.rightThighCore = root.getChild("right_thigh_core");
		this.rightThighShell = root.getChild("right_thigh_shell");
		this.leftThighCore = root.getChild("left_thigh_core");
		this.leftThighShell = root.getChild("left_thigh_shell");
		this.rightBootCore = root.getChild("right_boot_core");
		this.rightBootDetail = root.getChild("right_boot_detail");
		this.rightBootShell = root.getChild("right_boot_shell");
		this.leftBootCore = root.getChild("left_boot_core");
		this.leftBootDetail = root.getChild("left_boot_detail");
		this.leftBootShell = root.getChild("left_boot_shell");
	}

	public static TexturedModelData getTexturedModelData() {
		ModelData modelData = new ModelData();
		ModelPartData root = modelData.getRoot();

		root.addChild(
			"head_core",
			ModelPartBuilder.create()
				.uv(4, 4).cuboid("head_core_top", -4.0F, -8.45F, -3.85F, 8, 6, 8, new Dilation(-2.2F, -1.95F, -2.35F), 4, 4)
				.uv(4, 20).cuboid("head_core_mid", -7.0F, -7.1F, -6.8F, 14, 8, 14, new Dilation(-4.1F, -2.5F, -4.3F), 4, 20)
				.uv(4, 42).cuboid("head_core_low", -8.0F, -3.75F, -6.75F, 16, 6, 14, new Dilation(-4.4F, -1.95F, -3.85F), 4, 42),
			ModelTransform.pivot(0.0F, 0.0F, 0.0F)
		);
		ModelPartData p_head_detail = root.addChild("head_detail", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
		p_head_detail.addChild(
			"eye_r_part",
			ModelPartBuilder.create()
				.uv(20, 72).cuboid("eye_r_core", -3.0F, -4.0F, -0.95F, 6, 8, 2, new Dilation(-2.58F, -3.4F, -0.83F), 20, 72)
				.uv(0, 86).cuboid("eye_r_gem", -12.0F, -15.0F, -1.175F, 24, 30, 2, new Dilation(-11.25F, -14.1F, -0.915F), 0, 86),
			ModelTransform.of(-2.22F, -4.35F, -3.72F, -0.08F, 0.22F, -0.1F)
		);
		p_head_detail.addChild(
			"eye_l_part",
			ModelPartBuilder.create()
				.uv(38, 72).cuboid("eye_l_core", -3.0F, -4.0F, -0.95F, 6, 8, 2, new Dilation(-2.58F, -3.4F, -0.83F), 38, 72)
				.uv(56, 86).cuboid("eye_l_gem", -12.0F, -15.0F, -1.175F, 24, 30, 2, new Dilation(-11.25F, -14.1F, -0.915F), 56, 86),
			ModelTransform.of(2.22F, -4.35F, -3.72F, -0.08F, -0.22F, 0.1F)
		);
		p_head_detail.addChild(
			"smile_part",
			ModelPartBuilder.create()
				.uv(112, 86).cuboid("smile_mouth", -20.0F, -7.0F, -0.5F, 40, 14, 1, new Dilation(-18.25F, -6.42F, -0.44F), 112, 86),
			ModelTransform.of(0.0F, -2.68F, -4.34F, 0.05F, 0.0F, 0.0F)
		);
		root.addChild(
			"head_shell",
			ModelPartBuilder.create()
				.uv(0, 0).cuboid("head_apex", -5.0F, -8.45F, -4.775F, 10, 3, 10, new Dilation(-2.65F, -1.05F, -2.825F), 0, 0)
				.uv(42, 0).cuboid("head_crown", -8.0F, -7.785F, -7.8F, 16, 4, 16, new Dilation(-4.75F, -1.265F, -4.75F), 42, 0)
				.uv(108, 0).cuboid("head_mid_fb", -8.0F, -6.515F, -9.885F, 16, 5, 20, new Dilation(-4.55F, -1.435F, -5.935F), 108, 0)
				.uv(182, 0).cuboid("head_mid_side", -10.0F, -6.515F, -7.835F, 20, 5, 16, new Dilation(-5.8F, -1.455F, -4.685F), 182, 0)
				.uv(0, 22).cuboid("head_low_fb", -10.0F, -4.04F, -10.835F, 20, 4, 22, new Dilation(-5.9F, -1.06F, -6.585F), 0, 22)
				.uv(86, 22).cuboid("head_low_side", -12.0F, -4.04F, -8.785F, 24, 4, 18, new Dilation(-7.18F, -1.08F, -5.335F), 86, 22)
				.uv(172, 22).cuboid("head_collar", -12.0F, -2.335F, -10.625F, 24, 4, 22, new Dilation(-6.88F, -1.215F, -6.475F), 172, 22),
			ModelTransform.pivot(0.0F, 0.0F, 0.0F)
		);
		root.addChild(
			"chest_core",
			ModelPartBuilder.create()
				.uv(48, 0).cuboid("chest_core_up", -8.0F, -1.3F, -6.75F, 16, 8, 14, new Dilation(-4.2F, -2.1F, -3.65F), 48, 0)
				.uv(110, 0).cuboid("chest_core_mid", -11.0F, 1.6F, -8.65F, 22, 12, 18, new Dilation(-5.7F, -2.8F, -4.55F), 110, 0)
				.uv(190, 0).cuboid("chest_core_low", -10.0F, 8.75F, -7.7F, 20, 7, 16, new Dilation(-5.5F, -1.85F, -4.0F), 190, 0),
			ModelTransform.pivot(0.0F, 0.0F, 0.0F)
		);
		root.addChild(
			"chest_detail",
			ModelPartBuilder.create()
				.uv(0, 120).cuboid("belly_mound_1", -9.0F, 0.2F, -8.09F, 18, 18, 4, new Dilation(-5.15F, -4.75F, -1.51F), 0, 120)
				.uv(46, 120).cuboid("belly_mound_2", -8.0F, 1.2F, -8.86F, 16, 16, 4, new Dilation(-4.95F, -4.55F, -1.62F), 46, 120)
				.uv(88, 120).cuboid("belly_mound_3", -6.0F, 3.2F, -9.48F, 12, 12, 4, new Dilation(-3.95F, -3.45F, -1.66F), 88, 120)
				.uv(0, 146).cuboid("belly_oval_1", -22.0F, -10.8F, -7.22F, 44, 40, 2, new Dilation(-16.45F, -14.65F, -0.8F), 0, 146)
				.uv(96, 146).cuboid("belly_oval_2", -18.0F, -7.8F, -7.9F, 36, 34, 2, new Dilation(-13.45F, -12.65F, -0.8F), 96, 146)
				.uv(176, 146).cuboid("belly_oval_3", -13.0F, -3.85F, -8.52F, 26, 26, 2, new Dilation(-9.75F, -9.7F, -0.8F), 176, 146),
			ModelTransform.pivot(0.0F, 0.0F, 0.0F)
		);
		ModelPartData p_chest_shell = root.addChild(
			"chest_shell",
			ModelPartBuilder.create()
				.uv(0, 48).cuboid("torso_up_fb", -10.0F, -0.925F, -10.75F, 20, 5, 22, new Dilation(-5.35F, -1.325F, -6.1F), 0, 48)
				.uv(88, 48).cuboid("torso_up_sd", -12.0F, -0.925F, -8.7F, 24, 5, 18, new Dilation(-6.25F, -1.345F, -4.95F), 88, 48)
				.uv(0, 76).cuboid("torso_ch_fb", -12.0F, 1.085F, -11.725F, 24, 6, 24, new Dilation(-6.4F, -1.635F, -6.425F), 0, 76)
				.uv(100, 76).cuboid("torso_ch_sd", -14.0F, 1.085F, -9.65F, 28, 6, 20, new Dilation(-7.15F, -1.655F, -5.4F), 100, 76)
				.uv(0, 108).cuboid("torso_bl1_fb", -13.0F, 3.585F, -12.7F, 26, 7, 26, new Dilation(-6.85F, -1.835F, -6.85F), 0, 108)
				.uv(108, 108).cuboid("torso_bl1_sd", -16.0F, 3.585F, -10.65F, 32, 7, 22, new Dilation(-8.35F, -1.855F, -6.0F), 108, 108)
				.uv(0, 144).cuboid("torso_bl2_fb", -13.0F, 6.935F, -12.7F, 26, 7, 26, new Dilation(-6.75F, -1.785F, -6.8F), 0, 144)
				.uv(108, 144).cuboid("torso_bl2_sd", -16.0F, 6.935F, -10.65F, 32, 7, 22, new Dilation(-8.25F, -1.805F, -6.0F), 108, 144)
				.uv(160, 48).cuboid("torso_lw_fb", -11.0F, 10.46F, -11.725F, 22, 6, 24, new Dilation(-5.8F, -1.66F, -6.575F), 160, 48)
				.uv(160, 82).cuboid("torso_lw_sd", -14.0F, 10.46F, -9.625F, 28, 6, 20, new Dilation(-7.5F, -1.68F, -5.675F), 160, 82),
			ModelTransform.pivot(0.0F, 0.0F, 0.0F)
		);
		p_chest_shell.addChild(
			"chest_slope_r",
			ModelPartBuilder.create()
				.uv(200, 114).cuboid("slope_cap_r", -3.0F, -1.6F, -5.0F, 6, 5, 10, new Dilation(-2.05F, -1.4F, -2.75F), 200, 114),
			ModelTransform.of(-5.1F, 1.85F, 0.35F, 0.0F, 0.0F, -0.42F)
		);
		p_chest_shell.addChild(
			"chest_slope_l",
			ModelPartBuilder.create()
				.uv(200, 114).cuboid("slope_cap_l", -3.0F, -1.6F, -5.0F, 6, 5, 10, new Dilation(-2.05F, -1.4F, -2.75F), 200, 114),
			ModelTransform.of(5.1F, 1.85F, 0.35F, 0.0F, 0.0F, 0.42F)
		);
		ModelPartData p_right_arm_core = root.addChild("right_arm_core", ModelPartBuilder.create(), ModelTransform.pivot(-5.0F, 2.0F, 0.0F));
		ModelPartData p_r_arm_core_up = p_right_arm_core.addChild(
			"r_arm_core_up",
			ModelPartBuilder.create()
				.uv(192, 0).cuboid("r_arm_c1", -2.0F, -3.4F, -2.0F, 4, 12, 4, new Dilation(-1.2F, -3.4F, -1.2F), 192, 0),
			ModelTransform.of(-0.9F, 1.25F, 0.35F, 0.05F, 0.0F, 0.3F)
		);
		p_r_arm_core_up.addChild(
			"r_arm_core_low",
			ModelPartBuilder.create()
				.uv(210, 0).cuboid("r_arm_c2", -2.0F, -2.55F, -2.0F, 4, 10, 4, new Dilation(-1.28F, -2.55F, -1.28F), 210, 0),
			ModelTransform.of(0.0F, 5.0F, 0.0F, -0.14F, 0.0F, -0.38F)
		);
		ModelPartData p_right_arm_detail = root.addChild("right_arm_detail", ModelPartBuilder.create(), ModelTransform.pivot(-5.0F, 2.0F, 0.0F));
		ModelPartData p_r_arm_det_up = p_right_arm_detail.addChild("r_arm_det_up", ModelPartBuilder.create(), ModelTransform.of(-0.9F, 1.25F, 0.35F, 0.05F, 0.0F, 0.3F));
		p_r_arm_det_up.addChild(
			"r_paw_part",
			ModelPartBuilder.create()
				.uv(0, 198).cuboid("r_paw_palm", -4.0F, 3.5F, -4.05F, 8, 5, 8, new Dilation(-2.9F, -1.7F, -2.85F), 0, 198)
				.uv(34, 198).cuboid("r_paw_c1", -2.135F, 5.175F, -2.06F, 3, 4, 3, new Dilation(-1.185F, -1.475F, -1.16F), 34, 198)
				.uv(48, 198).cuboid("r_paw_c2", -1.435F, 5.275F, -2.185F, 3, 4, 3, new Dilation(-1.215F, -1.425F, -1.135F), 48, 198)
				.uv(62, 198).cuboid("r_paw_c3", -0.79F, 5.15F, -2.015F, 3, 4, 3, new Dilation(-1.21F, -1.5F, -1.165F), 62, 198)
				.uv(76, 198).cuboid("r_paw_thumb", -0.635F, 4.2F, -2.575F, 3, 4, 3, new Dilation(-1.215F, -1.4F, -1.125F), 76, 198),
			ModelTransform.of(0.0F, 5.0F, 0.0F, -0.14F, 0.0F, -0.38F)
		);
		ModelPartData p_right_arm_shell = root.addChild("right_arm_shell", ModelPartBuilder.create(), ModelTransform.pivot(-5.0F, 2.0F, 0.0F));
		ModelPartData p_r_arm_sh_up = p_right_arm_shell.addChild(
			"r_arm_sh_up",
			ModelPartBuilder.create()
				.uv(0, 178).cuboid("r_shoulder_top", -2.7F, -1.05F, -3.0F, 6, 4, 6, new Dilation(-2.05F, -1.1F, -1.75F), 0, 178)
				.uv(24, 178).cuboid("r_upper_arm_sh", -3.95F, -0.965F, -4.0F, 8, 9, 8, new Dilation(-2.67F, -2.785F, -2.38F), 24, 178),
			ModelTransform.of(-0.9F, 1.25F, 0.35F, 0.05F, 0.0F, 0.3F)
		);
		p_r_arm_sh_up.addChild(
			"r_arm_sh_low",
			ModelPartBuilder.create()
				.uv(58, 178).cuboid("r_forearm_sh", -4.0F, -3.375F, -4.0F, 8, 12, 8, new Dilation(-2.75F, -3.325F, -2.65F), 58, 178),
			ModelTransform.of(0.0F, 5.0F, 0.0F, -0.14F, 0.0F, -0.38F)
		);
		ModelPartData p_left_arm_core = root.addChild("left_arm_core", ModelPartBuilder.create(), ModelTransform.pivot(5.0F, 2.0F, 0.0F));
		ModelPartData p_l_arm_core_up = p_left_arm_core.addChild(
			"l_arm_core_up",
			ModelPartBuilder.create()
				.uv(192, 0).cuboid("l_arm_c1", -2.0F, -3.4F, -2.0F, 4, 12, 4, new Dilation(-1.2F, -3.4F, -1.2F), 192, 0),
			ModelTransform.of(0.9F, 1.25F, 0.35F, 0.05F, 0.0F, -0.3F)
		);
		p_l_arm_core_up.addChild(
			"l_arm_core_low",
			ModelPartBuilder.create()
				.uv(210, 0).cuboid("l_arm_c2", -2.0F, -2.55F, -2.0F, 4, 10, 4, new Dilation(-1.28F, -2.55F, -1.28F), 210, 0),
			ModelTransform.of(0.0F, 5.0F, 0.0F, -0.14F, 0.0F, 0.38F)
		);
		ModelPartData p_left_arm_detail = root.addChild("left_arm_detail", ModelPartBuilder.create(), ModelTransform.pivot(5.0F, 2.0F, 0.0F));
		ModelPartData p_l_arm_det_up = p_left_arm_detail.addChild("l_arm_det_up", ModelPartBuilder.create(), ModelTransform.of(0.9F, 1.25F, 0.35F, 0.05F, 0.0F, -0.3F));
		p_l_arm_det_up.addChild(
			"l_paw_part",
			ModelPartBuilder.create()
				.uv(0, 198).cuboid("l_paw_palm", -4.0F, 3.5F, -4.05F, 8, 5, 8, new Dilation(-2.9F, -1.7F, -2.85F), 0, 198)
				.uv(34, 198).cuboid("l_paw_c1", -0.865F, 5.175F, -2.06F, 3, 4, 3, new Dilation(-1.185F, -1.475F, -1.16F), 34, 198)
				.uv(48, 198).cuboid("l_paw_c2", -1.565F, 5.275F, -2.185F, 3, 4, 3, new Dilation(-1.215F, -1.425F, -1.135F), 48, 198)
				.uv(62, 198).cuboid("l_paw_c3", -2.21F, 5.15F, -2.015F, 3, 4, 3, new Dilation(-1.21F, -1.5F, -1.165F), 62, 198)
				.uv(76, 198).cuboid("l_paw_thumb", -2.365F, 4.2F, -2.575F, 3, 4, 3, new Dilation(-1.215F, -1.4F, -1.125F), 76, 198),
			ModelTransform.of(0.0F, 5.0F, 0.0F, -0.14F, 0.0F, 0.38F)
		);
		ModelPartData p_left_arm_shell = root.addChild("left_arm_shell", ModelPartBuilder.create(), ModelTransform.pivot(5.0F, 2.0F, 0.0F));
		ModelPartData p_l_arm_sh_up = p_left_arm_shell.addChild(
			"l_arm_sh_up",
			ModelPartBuilder.create()
				.uv(0, 178).cuboid("l_shoulder_top", -3.3F, -1.05F, -3.0F, 6, 4, 6, new Dilation(-2.05F, -1.1F, -1.75F), 0, 178)
				.uv(24, 178).cuboid("l_upper_arm_sh", -4.05F, -0.965F, -4.0F, 8, 9, 8, new Dilation(-2.67F, -2.785F, -2.38F), 24, 178),
			ModelTransform.of(0.9F, 1.25F, 0.35F, 0.05F, 0.0F, -0.3F)
		);
		p_l_arm_sh_up.addChild(
			"l_arm_sh_low",
			ModelPartBuilder.create()
				.uv(58, 178).cuboid("l_forearm_sh", -4.0F, -3.375F, -4.0F, 8, 12, 8, new Dilation(-2.75F, -3.325F, -2.65F), 58, 178),
			ModelTransform.of(0.0F, 5.0F, 0.0F, -0.14F, 0.0F, 0.38F)
		);
		root.addChild(
			"fp_right_arm_core",
			ModelPartBuilder.create()
				.uv(228, 0).cuboid("fp_arm_core_r", -4.1F, -4.8F, -3.0F, 6, 16, 6, new Dilation(-1.5F, -4.0F, -1.5F), 228, 0),
			ModelTransform.pivot(-5.0F, 2.0F, 0.0F)
		);
		root.addChild(
			"fp_right_arm_detail",
			ModelPartBuilder.create()
				.uv(0, 198).cuboid("fp_paw_r", -5.1F, 6.7F, -4.0F, 8, 5, 8, new Dilation(-2.0F, -1.5F, -2.0F), 0, 198)
				.uv(34, 198).cuboid("fp_claw_r1", -3.9F, 8.65F, -2.75F, 3, 4, 3, new Dilation(-1.0F, -1.45F, -1.0F), 34, 198)
				.uv(48, 198).cuboid("fp_claw_r2", -2.55F, 8.7F, -2.925F, 3, 4, 3, new Dilation(-0.95F, -1.4F, -0.925F), 48, 198)
				.uv(62, 198).cuboid("fp_claw_r3", -1.25F, 8.65F, -2.75F, 3, 4, 3, new Dilation(-1.0F, -1.45F, -1.0F), 62, 198),
			ModelTransform.pivot(-5.0F, 2.0F, 0.0F)
		);
		root.addChild(
			"fp_right_arm_shell",
			ModelPartBuilder.create()
				.uv(92, 178).cuboid("fp_pauldron_r", -6.1F, -5.0F, -5.0F, 10, 10, 10, new Dilation(-2.5F, -2.6F, -2.6F), 92, 178)
				.uv(134, 178).cuboid("fp_forearm_r", -6.0F, -0.7F, -5.0F, 10, 12, 10, new Dilation(-2.7F, -3.05F, -2.7F), 134, 178),
			ModelTransform.pivot(-5.0F, 2.0F, 0.0F)
		);
		root.addChild(
			"fp_left_arm_core",
			ModelPartBuilder.create()
				.uv(228, 0).cuboid("fp_arm_core_l", -1.9F, -4.8F, -3.0F, 6, 16, 6, new Dilation(-1.5F, -4.0F, -1.5F), 228, 0),
			ModelTransform.pivot(5.0F, 2.0F, 0.0F)
		);
		root.addChild(
			"fp_left_arm_detail",
			ModelPartBuilder.create()
				.uv(0, 198).cuboid("fp_paw_l", -2.9F, 6.7F, -4.0F, 8, 5, 8, new Dilation(-2.0F, -1.5F, -2.0F), 0, 198)
				.uv(34, 198).cuboid("fp_claw_l1", 0.9F, 8.65F, -2.75F, 3, 4, 3, new Dilation(-1.0F, -1.45F, -1.0F), 34, 198)
				.uv(48, 198).cuboid("fp_claw_l2", -0.45F, 8.7F, -2.925F, 3, 4, 3, new Dilation(-0.95F, -1.4F, -0.925F), 48, 198)
				.uv(62, 198).cuboid("fp_claw_l3", -1.75F, 8.65F, -2.75F, 3, 4, 3, new Dilation(-1.0F, -1.45F, -1.0F), 62, 198),
			ModelTransform.pivot(5.0F, 2.0F, 0.0F)
		);
		root.addChild(
			"fp_left_arm_shell",
			ModelPartBuilder.create()
				.uv(92, 178).cuboid("fp_pauldron_l", -3.9F, -5.0F, -5.0F, 10, 10, 10, new Dilation(-2.5F, -2.6F, -2.6F), 92, 178)
				.uv(134, 178).cuboid("fp_forearm_l", -4.0F, -0.7F, -5.0F, 10, 12, 10, new Dilation(-2.7F, -3.05F, -2.7F), 134, 178),
			ModelTransform.pivot(5.0F, 2.0F, 0.0F)
		);
		ModelPartData p_legs_body_core = root.addChild(
			"legs_body_core",
			ModelPartBuilder.create()
				.uv(176, 36).cuboid("pelvis_core", -7.0F, 13.0F, -5.85F, 14, 3, 12, new Dilation(-3.9F, -0.8F, -3.35F), 176, 36),
			ModelTransform.pivot(0.0F, 0.0F, 0.0F)
		);
		p_legs_body_core.addChild(
			"tail_core",
			ModelPartBuilder.create()
				.uv(176, 62).cuboid("tail_core_box", -2.0F, -1.5F, -1.125F, 4, 3, 3, new Dilation(-1.35F, -1.0F, -0.925F), 176, 62),
			ModelTransform.of(0.0F, 14.3F, 4.3F, -0.22F, 0.0F, 0.0F)
		);
		root.addChild("legs_body_detail", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
		ModelPartData p_legs_body_shell = root.addChild(
			"legs_body_shell",
			ModelPartBuilder.create()
				.uv(182, 140).cuboid("pelvis_arch_fb", -9.0F, 13.855F, -8.7F, 18, 3, 18, new Dilation(-4.9F, -0.905F, -4.65F), 182, 140)
				.uv(182, 166).cuboid("pelvis_arch_sd", -11.0F, 13.85F, -6.7F, 22, 3, 14, new Dilation(-5.9F, -0.93F, -3.6F), 182, 166),
			ModelTransform.pivot(0.0F, 0.0F, 0.0F)
		);
		p_legs_body_shell.addChild(
			"tail_shell",
			ModelPartBuilder.create()
				.uv(182, 192).cuboid("tail_base", -4.0F, -2.6F, -1.525F, 8, 5, 4, new Dilation(-2.25F, -1.35F, -1.125F), 182, 192)
				.uv(208, 192).cuboid("tail_mid", -3.0F, -1.3F, 0.36F, 6, 3, 3, new Dilation(-1.9F, -0.75F, -0.96F), 208, 192)
				.uv(228, 192).cuboid("tail_tip", -2.0F, -0.525F, 1.715F, 4, 2, 2, new Dilation(-1.45F, -0.575F, -0.665F), 228, 192),
			ModelTransform.of(0.0F, 14.4F, 4.5F, -0.22F, 0.0F, 0.0F)
		);
		root.addChild(
			"right_thigh_core",
			ModelPartBuilder.create()
				.uv(228, 30).cuboid("thigh_core_r", -4.65F, 0.65F, -2.5F, 5, 11, 5, new Dilation(-1.5F, -2.85F, -1.5F), 228, 30),
			ModelTransform.pivot(-1.9F, 12.0F, 0.0F)
		);
		root.addChild(
			"right_thigh_shell",
			ModelPartBuilder.create()
				.uv(0, 206).cuboid("thigh_hip_r", -7.175F, 0.825F, -5.0F, 10, 6, 10, new Dilation(-2.775F, -1.625F, -2.75F), 0, 206)
				.uv(42, 206).cuboid("thigh_mid_r", -6.175F, 3.865F, -4.0F, 8, 5, 8, new Dilation(-2.325F, -1.315F, -2.25F), 42, 206)
				.uv(76, 206).cuboid("calf_lower_r", -5.165F, 6.535F, -3.0F, 6, 4, 6, new Dilation(-1.815F, -0.985F, -1.65F), 76, 206),
			ModelTransform.pivot(-1.9F, 12.0F, 0.0F)
		);
		root.addChild(
			"left_thigh_core",
			ModelPartBuilder.create()
				.uv(228, 30).cuboid("thigh_core_l", -0.35F, 0.65F, -2.5F, 5, 11, 5, new Dilation(-1.5F, -2.85F, -1.5F), 228, 30),
			ModelTransform.pivot(1.9F, 12.0F, 0.0F)
		);
		root.addChild(
			"left_thigh_shell",
			ModelPartBuilder.create()
				.uv(0, 206).cuboid("thigh_hip_l", -2.825F, 0.825F, -5.0F, 10, 6, 10, new Dilation(-2.775F, -1.625F, -2.75F), 0, 206)
				.uv(42, 206).cuboid("thigh_mid_l", -1.825F, 3.865F, -4.0F, 8, 5, 8, new Dilation(-2.325F, -1.315F, -2.25F), 42, 206)
				.uv(76, 206).cuboid("calf_lower_l", -0.835F, 6.535F, -3.0F, 6, 4, 6, new Dilation(-1.815F, -0.985F, -1.65F), 76, 206),
			ModelTransform.pivot(1.9F, 12.0F, 0.0F)
		);
		ModelPartData p_right_boot_core = root.addChild("right_boot_core", ModelPartBuilder.create(), ModelTransform.pivot(-1.9F, 12.0F, 0.0F));
		p_right_boot_core.addChild(
			"right_boot_core_splay",
			ModelPartBuilder.create()
				.uv(228, 56).cuboid("boot_core_r", -2.0F, -2.625F, -2.0F, 4, 4, 4, new Dilation(-1.25F, -1.225F, -1.25F), 228, 56),
			ModelTransform.of(-2.15F, 10.5F, 0.0F, 0.0F, 0.18F, 0.0F)
		);
		ModelPartData p_right_boot_detail = root.addChild("right_boot_detail", ModelPartBuilder.create(), ModelTransform.pivot(-1.9F, 12.0F, 0.0F));
		ModelPartData p_right_boot_detail_splay = p_right_boot_detail.addChild(
			"right_boot_detail_splay",
			ModelPartBuilder.create()
				.uv(0, 224).cuboid("sole_r", -5.0F, -1.075F, -6.1F, 10, 4, 12, new Dilation(-3.15F, -1.425F, -3.85F), 0, 224)
				.uv(48, 224).cuboid("web_r", -6.0F, -0.39F, -5.05F, 12, 3, 5, new Dilation(-3.8F, -1.11F, -1.7F), 48, 224),
			ModelTransform.of(-2.15F, 10.5F, 0.0F, 0.0F, 0.18F, 0.0F)
		);
		p_right_boot_detail_splay.addChild(
			"r_instep",
			ModelPartBuilder.create()
				.uv(150, 224).cuboid("instep_r", -4.0F, -1.35F, -4.15F, 8, 3, 8, new Dilation(-2.55F, -1.0F, -2.3F), 150, 224),
			ModelTransform.of(0.0F, 0.25F, -0.65F, 0.24F, 0.0F, 0.0F)
		);
		p_right_boot_detail_splay.addChild(
			"r_toe_out",
			ModelPartBuilder.create()
				.uv(88, 224).cuboid("toe_r_out", -1.5F, -1.475F, -3.9F, 3, 3, 6, new Dilation(-0.95F, -1.025F, -1.85F), 88, 224),
			ModelTransform.of(-1.5F, 1.0F, -2.85F, 0.04F, 0.34F, 0.0F)
		);
		p_right_boot_detail_splay.addChild(
			"r_toe_mid",
			ModelPartBuilder.create()
				.uv(108, 224).cuboid("toe_r_mid", -1.5F, -1.49F, -4.575F, 3, 3, 7, new Dilation(-0.9F, -1.01F, -2.175F), 108, 224),
			ModelTransform.of(0.0F, 1.0F, -3.0F, 0.04F, 0.0F, 0.0F)
		);
		p_right_boot_detail_splay.addChild(
			"r_toe_in",
			ModelPartBuilder.create()
				.uv(130, 224).cuboid("toe_r_in", -1.5F, -1.475F, -3.875F, 3, 3, 6, new Dilation(-0.95F, -1.025F, -1.875F), 130, 224),
			ModelTransform.of(1.5F, 1.0F, -2.85F, 0.04F, -0.3F, 0.0F)
		);
		ModelPartData p_right_boot_shell = root.addChild("right_boot_shell", ModelPartBuilder.create(), ModelTransform.pivot(-1.9F, 12.0F, 0.0F));
		p_right_boot_shell.addChild(
			"right_boot_shell_splay",
			ModelPartBuilder.create()
				.uv(104, 206).cuboid("boot_cuff_r", -4.0F, -3.2F, -4.0F, 8, 5, 8, new Dilation(-2.65F, -1.55F, -2.55F), 104, 206),
			ModelTransform.of(-2.15F, 10.5F, 0.0F, 0.0F, 0.18F, 0.0F)
		);
		ModelPartData p_left_boot_core = root.addChild("left_boot_core", ModelPartBuilder.create(), ModelTransform.pivot(1.9F, 12.0F, 0.0F));
		p_left_boot_core.addChild(
			"left_boot_core_splay",
			ModelPartBuilder.create()
				.uv(228, 56).cuboid("boot_core_l", -2.0F, -2.625F, -2.0F, 4, 4, 4, new Dilation(-1.25F, -1.225F, -1.25F), 228, 56),
			ModelTransform.of(2.15F, 10.5F, 0.0F, 0.0F, -0.18F, 0.0F)
		);
		ModelPartData p_left_boot_detail = root.addChild("left_boot_detail", ModelPartBuilder.create(), ModelTransform.pivot(1.9F, 12.0F, 0.0F));
		ModelPartData p_left_boot_detail_splay = p_left_boot_detail.addChild(
			"left_boot_detail_splay",
			ModelPartBuilder.create()
				.uv(0, 224).cuboid("sole_l", -5.0F, -1.075F, -6.1F, 10, 4, 12, new Dilation(-3.15F, -1.425F, -3.85F), 0, 224)
				.uv(48, 224).cuboid("web_l", -6.0F, -0.39F, -5.05F, 12, 3, 5, new Dilation(-3.8F, -1.11F, -1.7F), 48, 224),
			ModelTransform.of(2.15F, 10.5F, 0.0F, 0.0F, -0.18F, 0.0F)
		);
		p_left_boot_detail_splay.addChild(
			"l_instep",
			ModelPartBuilder.create()
				.uv(150, 224).cuboid("instep_l", -4.0F, -1.35F, -4.15F, 8, 3, 8, new Dilation(-2.55F, -1.0F, -2.3F), 150, 224),
			ModelTransform.of(0.0F, 0.25F, -0.65F, 0.24F, 0.0F, 0.0F)
		);
		p_left_boot_detail_splay.addChild(
			"l_toe_out",
			ModelPartBuilder.create()
				.uv(88, 224).cuboid("toe_l_out", -1.5F, -1.475F, -3.9F, 3, 3, 6, new Dilation(-0.95F, -1.025F, -1.85F), 88, 224),
			ModelTransform.of(1.5F, 1.0F, -2.85F, 0.04F, -0.34F, 0.0F)
		);
		p_left_boot_detail_splay.addChild(
			"l_toe_mid",
			ModelPartBuilder.create()
				.uv(108, 224).cuboid("toe_l_mid", -1.5F, -1.49F, -4.575F, 3, 3, 7, new Dilation(-0.9F, -1.01F, -2.175F), 108, 224),
			ModelTransform.of(0.0F, 1.0F, -3.0F, 0.04F, 0.0F, 0.0F)
		);
		p_left_boot_detail_splay.addChild(
			"l_toe_in",
			ModelPartBuilder.create()
				.uv(130, 224).cuboid("toe_l_in", -1.5F, -1.475F, -3.875F, 3, 3, 6, new Dilation(-0.95F, -1.025F, -1.875F), 130, 224),
			ModelTransform.of(-1.5F, 1.0F, -2.85F, 0.04F, 0.3F, 0.0F)
		);
		ModelPartData p_left_boot_shell = root.addChild("left_boot_shell", ModelPartBuilder.create(), ModelTransform.pivot(1.9F, 12.0F, 0.0F));
		p_left_boot_shell.addChild(
			"left_boot_shell_splay",
			ModelPartBuilder.create()
				.uv(104, 206).cuboid("boot_cuff_l", -4.0F, -3.2F, -4.0F, 8, 5, 8, new Dilation(-2.65F, -1.55F, -2.55F), 104, 206),
			ModelTransform.of(2.15F, 10.5F, 0.0F, 0.0F, -0.18F, 0.0F)
		);

		return TexturedModelData.of(modelData, 256, 256);
	}
}
