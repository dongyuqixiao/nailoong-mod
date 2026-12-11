package com.yuqixiaodong.nailong.mixin;

import com.yuqixiaodong.nailong.client.render.NaiGemArmorRenderer;
import com.yuqixiaodong.nailong.item.ModItems;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityRenderer.class)
public abstract class PlayerEntityRendererMixin {
	@Shadow
	private void setModelPose(AbstractClientPlayerEntity player) {
	}

	@Inject(method = "setModelPose", at = @At("TAIL"))
	private void nailoong$hideReplacedPlayerLimbs(AbstractClientPlayerEntity player, CallbackInfo ci) {
		if (player.isSpectator()) {
			return;
		}
		PlayerEntityModel<AbstractClientPlayerEntity> model = ((PlayerEntityRenderer) (Object) this).getModel();

		if (player.getEquippedStack(EquipmentSlot.HEAD).isOf(ModItems.NAILOONG_GEM_HELMET)) {
			model.head.visible = false;
			model.hat.visible = false;
		}

		if (player.getEquippedStack(EquipmentSlot.CHEST).isOf(ModItems.NAILOONG_GEM_CHESTPLATE)) {
			model.body.visible = false;
			model.jacket.visible = false;
			model.rightArm.visible = false;
			model.rightSleeve.visible = false;
			model.leftArm.visible = false;
			model.leftSleeve.visible = false;
		}

		boolean hasLegs = player.getEquippedStack(EquipmentSlot.LEGS).isOf(ModItems.NAILOONG_GEM_LEGGINGS);
		boolean hasBoots = player.getEquippedStack(EquipmentSlot.FEET).isOf(ModItems.NAILOONG_GEM_BOOTS);
		if (hasLegs || hasBoots) {
			model.rightPants.visible = false;
			model.leftPants.visible = false;
		}
		if (hasLegs && hasBoots) {
			model.rightLeg.visible = false;
			model.leftLeg.visible = false;
		}
	}

	@Inject(method = "renderArm", at = @At("HEAD"), cancellable = true)
	private void nailoong$renderFirstPersonCrystalArm(
		MatrixStack matrices,
		VertexConsumerProvider vertexConsumers,
		int light,
		AbstractClientPlayerEntity player,
		ModelPart arm,
		ModelPart sleeve,
		CallbackInfo ci
	) {
		ItemStack chestStack = player.getEquippedStack(EquipmentSlot.CHEST);
		if (!chestStack.isOf(ModItems.NAILOONG_GEM_CHESTPLATE)) {
			return;
		}

		PlayerEntityRenderer self = (PlayerEntityRenderer) (Object) this;
		PlayerEntityModel<AbstractClientPlayerEntity> model = self.getModel();
		this.setModelPose(player);
		model.handSwingProgress = 0.0F;
		model.sneaking = false;
		model.leaningPitch = 0.0F;
		model.setAngles(player, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
		arm.pitch = 0.0F;

		boolean isRightArm = (arm == model.rightArm);
		NaiGemArmorRenderer.renderFirstPersonArm(matrices, vertexConsumers, light, chestStack, arm, isRightArm);
		ci.cancel();
	}
}
