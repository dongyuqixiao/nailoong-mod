package com.yuqixiaodong.nailong.mixin;

import com.yuqixiaodong.nailong.client.cutscene.SigmaCutsceneClientController;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public abstract class InGameHudMixin {
	@Inject(method = "render", at = @At("HEAD"), cancellable = true)
	private void nailoong$renderSigmaCutsceneHud(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
		if (!SigmaCutsceneClientController.isActive()) {
			return;
		}
		SigmaCutsceneClientController.renderOverlay(context, tickCounter.getTickDelta(false));
		ci.cancel();
	}
}
