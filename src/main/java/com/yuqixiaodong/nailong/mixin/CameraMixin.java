package com.yuqixiaodong.nailong.mixin;

import com.yuqixiaodong.nailong.client.cutscene.SigmaCutsceneClientController;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
	@Shadow
	private boolean thirdPerson;

	@Shadow
	protected abstract void setRotation(float yaw, float pitch);

	@Shadow
	protected abstract void setPos(Vec3d pos);

	@Inject(method = "update", at = @At("TAIL"))
	private void nailoong$applySigmaCutsceneCamera(
		BlockView area, Entity focusedEntity, boolean thirdPerson, boolean inverseView, float tickDelta, CallbackInfo ci
	) {
		if (!SigmaCutsceneClientController.isActive()) {
			return;
		}
		SigmaCutsceneClientController.CameraPose pose = SigmaCutsceneClientController.computeCameraPose(
			MinecraftClient.getInstance(),
			tickDelta
		);
		this.thirdPerson = pose.thirdPerson();
		this.setPos(pose.pos());
		this.setRotation(pose.yaw(), pose.pitch());
	}
}
