package com.yuqixiaodong.nailong.mixin;

import com.yuqixiaodong.nailong.client.cutscene.SigmaCutsceneClientController;
import com.yuqixiaodong.nailong.client.effect.SigmaStunClientHandler;
import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin extends Input {
	@Inject(method = "tick", at = @At("TAIL"))
	private void nailoong$lockInputOnSigmaStun(boolean slowDown, float slowDownFactor, CallbackInfo ci) {
		if (!SigmaStunClientHandler.isLocalPlayerStunned() && !SigmaCutsceneClientController.isActive()) {
			return;
		}
		this.movementForward = 0.0f;
		this.movementSideways = 0.0f;
		this.pressingForward = false;
		this.pressingBack = false;
		this.pressingLeft = false;
		this.pressingRight = false;
		this.jumping = false;
		this.sneaking = false;
	}
}
