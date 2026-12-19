package com.yuqixiaodong.nailong.mixin;

import com.yuqixiaodong.nailong.client.cutscene.SigmaCutsceneClientController;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public abstract class MouseMixin {
	@Shadow
	private double cursorDeltaX;

	@Shadow
	private double cursorDeltaY;

	@Inject(method = "updateMouse", at = @At("HEAD"), cancellable = true)
	private void nailoong$lockMouseDuringSigmaCutscene(double timeDelta, CallbackInfo ci) {
		if (!SigmaCutsceneClientController.isActive()) {
			return;
		}
		this.cursorDeltaX = 0.0;
		this.cursorDeltaY = 0.0;
		ci.cancel();
	}
}
