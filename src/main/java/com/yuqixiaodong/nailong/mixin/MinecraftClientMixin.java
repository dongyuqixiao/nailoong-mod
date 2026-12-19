package com.yuqixiaodong.nailong.mixin;

import com.yuqixiaodong.nailong.client.cutscene.SigmaCutsceneClientController;
import com.yuqixiaodong.nailong.client.effect.SigmaStunClientHandler;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {
	@Inject(method = "doAttack", at = @At("HEAD"), cancellable = true)
	private void nailoong$blockAttackOnSigmaStun(CallbackInfoReturnable<Boolean> cir) {
		if (SigmaStunClientHandler.isLocalPlayerStunned() || SigmaCutsceneClientController.isActive()) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "doItemUse", at = @At("HEAD"), cancellable = true)
	private void nailoong$blockItemUseOnSigmaStun(CallbackInfo ci) {
		if (SigmaStunClientHandler.isLocalPlayerStunned() || SigmaCutsceneClientController.isActive()) {
			ci.cancel();
		}
	}

	@Inject(method = "handleBlockBreaking", at = @At("HEAD"), cancellable = true)
	private void nailoong$blockMiningOnSigmaStun(boolean breaking, CallbackInfo ci) {
		if (SigmaStunClientHandler.isLocalPlayerStunned() || SigmaCutsceneClientController.isActive()) {
			ci.cancel();
		}
	}
}
