package com.yuqixiaodong.nailong.client.render;

import com.yuqixiaodong.nailong.Nailoong;
import com.yuqixiaodong.nailong.client.model.NaiGemArmorModel;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

public class NaiGemArmorRenderer implements ArmorRenderer {
	public static final NaiGemArmorRenderer INSTANCE = new NaiGemArmorRenderer();

	private static final Identifier INNER_TEXTURE = Nailoong.id("textures/models/armor/nailoong_gem_armor_inner.png");
	private static final Identifier SHELL_TEXTURE = Nailoong.id("textures/models/armor/nailoong_gem_armor_shell.png");

	private NaiGemArmorModel model;

	private NaiGemArmorRenderer() {
	}

	private NaiGemArmorModel getModel() {
		if (this.model == null) {
			ModelPart bakedRoot = MinecraftClient.getInstance()
				.getEntityModelLoader()
				.getModelPart(NaiGemArmorModel.LAYER);
			this.model = new NaiGemArmorModel(bakedRoot);
		}
		return this.model;
	}

	@Override
	public void render(
		MatrixStack matrices,
		VertexConsumerProvider vertexConsumers,
		ItemStack stack,
		LivingEntity entity,
		EquipmentSlot slot,
		int light,
		BipedEntityModel<LivingEntity> contextModel
	) {
		if (matrices == null || vertexConsumers == null || stack == null || contextModel == null || slot == null) {
			return;
		}
		NaiGemArmorModel armorModel = getModel();
		boolean hasGlint = stack.hasGlint();

		switch (slot) {
			case HEAD -> renderHead(matrices, vertexConsumers, light, hasGlint, contextModel, armorModel);
			case CHEST -> renderChest(matrices, vertexConsumers, light, hasGlint, contextModel, armorModel);
			case LEGS -> renderLegs(matrices, vertexConsumers, light, hasGlint, contextModel, armorModel);
			case FEET -> renderFeet(matrices, vertexConsumers, light, hasGlint, contextModel, armorModel);
			default -> {
			}
		}
	}

	public static void renderFirstPersonArm(
		MatrixStack matrices,
		VertexConsumerProvider vertexConsumers,
		int light,
		ItemStack chestStack,
		ModelPart sourceArm,
		boolean isRightArm
	) {
		if (matrices == null || vertexConsumers == null || chestStack == null || sourceArm == null) {
			return;
		}
		NaiGemArmorModel armorModel = INSTANCE.getModel();

		ModelPart coreArm = isRightArm ? armorModel.fpRightArmCore : armorModel.fpLeftArmCore;
		ModelPart detailArm = isRightArm ? armorModel.fpRightArmDetail : armorModel.fpLeftArmDetail;
		ModelPart shellArm = isRightArm ? armorModel.fpRightArmShell : armorModel.fpLeftArmShell;

		VertexConsumer innerConsumer = getInnerConsumer(vertexConsumers);
		syncAndRender(matrices, innerConsumer, LightmapTextureManager.MAX_LIGHT_COORDINATE, sourceArm, coreArm);
		syncAndRender(matrices, innerConsumer, light, sourceArm, detailArm);

		VertexConsumer shellConsumer = getShellConsumer(vertexConsumers, chestStack.hasGlint());
		syncAndRender(matrices, shellConsumer, light, sourceArm, shellArm);
	}

	private static VertexConsumer getInnerConsumer(VertexConsumerProvider vertexConsumers) {
		return vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(INNER_TEXTURE));
	}

	private static VertexConsumer getShellConsumer(VertexConsumerProvider vertexConsumers, boolean hasGlint) {
		return ItemRenderer.getArmorGlintConsumer(
			vertexConsumers,
			RenderLayer.getEntityTranslucentCull(SHELL_TEXTURE),
			hasGlint
		);
	}

	private static void renderHead(
		MatrixStack matrices,
		VertexConsumerProvider vertexConsumers,
		int light,
		boolean hasGlint,
		BipedEntityModel<LivingEntity> contextModel,
		NaiGemArmorModel armorModel
	) {
		matrices.push();
		if (contextModel.child) {
			matrices.scale(0.75F, 0.75F, 0.75F);
			matrices.translate(0.0F, 1.0F, 0.0F);
		}
		VertexConsumer innerConsumer = getInnerConsumer(vertexConsumers);
		syncAndRender(matrices, innerConsumer, LightmapTextureManager.MAX_LIGHT_COORDINATE, contextModel.head, armorModel.headCore);
		syncAndRender(matrices, innerConsumer, light, contextModel.head, armorModel.headDetail);

		VertexConsumer shellConsumer = getShellConsumer(vertexConsumers, hasGlint);
		syncAndRender(matrices, shellConsumer, light, contextModel.head, armorModel.headShell);
		matrices.pop();
	}

	private static void renderChest(
		MatrixStack matrices,
		VertexConsumerProvider vertexConsumers,
		int light,
		boolean hasGlint,
		BipedEntityModel<LivingEntity> contextModel,
		NaiGemArmorModel armorModel
	) {
		pushBodyTransform(matrices, contextModel);
		VertexConsumer innerConsumer = getInnerConsumer(vertexConsumers);
		syncAndRender(
			matrices, innerConsumer, LightmapTextureManager.MAX_LIGHT_COORDINATE,
			contextModel.body, armorModel.chestCore
		);
		syncAndRender(
			matrices, innerConsumer, LightmapTextureManager.MAX_LIGHT_COORDINATE,
			contextModel.rightArm, armorModel.rightArmCore
		);
		syncAndRender(
			matrices, innerConsumer, LightmapTextureManager.MAX_LIGHT_COORDINATE,
			contextModel.leftArm, armorModel.leftArmCore
		);

		syncAndRender(matrices, innerConsumer, boostOpalLight(light), contextModel.body, armorModel.chestDetail);
		syncAndRender(matrices, innerConsumer, light, contextModel.rightArm, armorModel.rightArmDetail);
		syncAndRender(matrices, innerConsumer, light, contextModel.leftArm, armorModel.leftArmDetail);

		VertexConsumer shellConsumer = getShellConsumer(vertexConsumers, hasGlint);
		syncAndRender(matrices, shellConsumer, light, contextModel.body, armorModel.chestShell);
		syncAndRender(matrices, shellConsumer, light, contextModel.rightArm, armorModel.rightArmShell);
		syncAndRender(matrices, shellConsumer, light, contextModel.leftArm, armorModel.leftArmShell);
		matrices.pop();
	}

	private static void renderLegs(
		MatrixStack matrices,
		VertexConsumerProvider vertexConsumers,
		int light,
		boolean hasGlint,
		BipedEntityModel<LivingEntity> contextModel,
		NaiGemArmorModel armorModel
	) {
		pushBodyTransform(matrices, contextModel);
		VertexConsumer innerConsumer = getInnerConsumer(vertexConsumers);
		syncAndRender(
			matrices, innerConsumer, LightmapTextureManager.MAX_LIGHT_COORDINATE,
			contextModel.body, armorModel.legsBodyCore
		);
		syncAndRender(
			matrices, innerConsumer, LightmapTextureManager.MAX_LIGHT_COORDINATE,
			contextModel.rightLeg, armorModel.rightThighCore
		);
		syncAndRender(
			matrices, innerConsumer, LightmapTextureManager.MAX_LIGHT_COORDINATE,
			contextModel.leftLeg, armorModel.leftThighCore
		);

		syncAndRender(matrices, innerConsumer, light, contextModel.body, armorModel.legsBodyDetail);

		VertexConsumer shellConsumer = getShellConsumer(vertexConsumers, hasGlint);
		syncAndRender(matrices, shellConsumer, light, contextModel.body, armorModel.legsBodyShell);
		syncAndRender(matrices, shellConsumer, light, contextModel.rightLeg, armorModel.rightThighShell);
		syncAndRender(matrices, shellConsumer, light, contextModel.leftLeg, armorModel.leftThighShell);
		matrices.pop();
	}

	private static void renderFeet(
		MatrixStack matrices,
		VertexConsumerProvider vertexConsumers,
		int light,
		boolean hasGlint,
		BipedEntityModel<LivingEntity> contextModel,
		NaiGemArmorModel armorModel
	) {
		pushBodyTransform(matrices, contextModel);
		VertexConsumer innerConsumer = getInnerConsumer(vertexConsumers);
		syncAndRender(
			matrices, innerConsumer, LightmapTextureManager.MAX_LIGHT_COORDINATE,
			contextModel.rightLeg, armorModel.rightBootCore
		);
		syncAndRender(
			matrices, innerConsumer, LightmapTextureManager.MAX_LIGHT_COORDINATE,
			contextModel.leftLeg, armorModel.leftBootCore
		);

		syncAndRender(matrices, innerConsumer, light, contextModel.rightLeg, armorModel.rightBootDetail);
		syncAndRender(matrices, innerConsumer, light, contextModel.leftLeg, armorModel.leftBootDetail);

		VertexConsumer shellConsumer = getShellConsumer(vertexConsumers, hasGlint);
		syncAndRender(matrices, shellConsumer, light, contextModel.rightLeg, armorModel.rightBootShell);
		syncAndRender(matrices, shellConsumer, light, contextModel.leftLeg, armorModel.leftBootShell);
		matrices.pop();
	}

	private static int boostOpalLight(int light) {
		int block = Math.max(11, LightmapTextureManager.getBlockLightCoordinates(light));
		int sky = Math.max(11, LightmapTextureManager.getSkyLightCoordinates(light));
		return LightmapTextureManager.pack(block, sky);
	}

	private static void pushBodyTransform(MatrixStack matrices, BipedEntityModel<LivingEntity> contextModel) {
		matrices.push();
		if (contextModel.child) {
			matrices.scale(0.5F, 0.5F, 0.5F);
			matrices.translate(0.0F, 1.5F, 0.0F);
		}
	}

	private static void syncAndRender(
		MatrixStack matrices,
		VertexConsumer consumer,
		int light,
		ModelPart sourceBone,
		ModelPart targetPart
	) {
		targetPart.copyTransform(sourceBone);
		targetPart.visible = true;
		targetPart.render(matrices, consumer, light, OverlayTexture.DEFAULT_UV);
	}
}
