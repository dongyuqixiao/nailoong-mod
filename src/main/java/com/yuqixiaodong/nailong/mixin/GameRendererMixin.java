package com.yuqixiaodong.nailong.mixin;

import com.yuqixiaodong.nailong.client.cutscene.SigmaCutsceneClientController;
import com.yuqixiaodong.nailong.client.effect.SigmaStunClientHandler;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
	@Inject(method = "renderHand", at = @At("HEAD"), cancellable = true)
	private void nailoong$hideHandDuringSigmaCutscene(Camera camera, float tickDelta, Matrix4f matrix4f, CallbackInfo ci) {
		if (SigmaCutsceneClientController.isActive()) {
			ci.cancel();
		}
	}

	@Inject(method = "bobView", at = @At("HEAD"), cancellable = true)
	private void nailoong$disableBobDuringSigmaCutscene(MatrixStack matrices, float tickDelta, CallbackInfo ci) {
		if (SigmaCutsceneClientController.isActive()) {
			ci.cancel();
		}
	}

	@Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
	private void nailoong$applySigmaStunFov(Camera camera, float tickDelta, boolean changingFov, CallbackInfoReturnable<Double> cir) {
		if (SigmaCutsceneClientController.isActive() && changingFov) {
			double cutsceneFov = SigmaCutsceneClientController.computeCutsceneFov(cir.getReturnValue(), tickDelta);
			cir.setReturnValue(cutsceneFov);
			return;
		}
		float intensity = SigmaStunClientHandler.getStunIntensity(tickDelta);
		if (intensity > 0.001f) {
			cir.setReturnValue(cir.getReturnValue() * (1.0 - 0.27 * intensity));
		}
	}

	@Inject(method = "tiltViewWhenHurt", at = @At("TAIL"))
	private void nailoong$applySigmaStunShake(MatrixStack matrices, float tickDelta, CallbackInfo ci) {
		MinecraftClient client = MinecraftClient.getInstance();
		float t = client != null && client.world != null ? (client.world.getTime() % 24000L) + tickDelta : tickDelta;

		float cutsceneShake = SigmaCutsceneClientController.getShakeStrength(tickDelta);
		if (cutsceneShake > 0.001f) {
			float roll = MathHelper.sin(t * 2.9f) * 2.1f * cutsceneShake;
			float pitch = MathHelper.cos(t * 3.5f) * 1.5f * cutsceneShake;
			matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(roll));
			matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(pitch));
		}

		float intensity = SigmaStunClientHandler.getStunIntensity(tickDelta);
		if (intensity <= 0.001f) {
			return;
		}
		float roll = MathHelper.sin(t * 1.45f) * 1.35f * intensity;
		float pitch = MathHelper.cos(t * 1.95f) * 0.85f * intensity;
		matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(roll));
		matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(pitch));
	}
}
