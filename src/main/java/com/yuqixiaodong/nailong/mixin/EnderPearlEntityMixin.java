package com.yuqixiaodong.nailong.mixin;

import com.yuqixiaodong.nailong.boss.SigmaArenaManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EnderPearlEntity.class)
public abstract class EnderPearlEntityMixin {
	@Inject(method = "onCollision", at = @At("HEAD"), cancellable = true)
	private void nailoong$blockPearlEscapeFromSigmaArena(HitResult hitResult, CallbackInfo ci) {
		EnderPearlEntity self = (EnderPearlEntity) (Object) this;
		if (self.getWorld().isClient) {
			return;
		}
		Entity owner = self.getOwner();
		if (!(owner instanceof ServerPlayerEntity player) || player.isCreative() || player.isSpectator()) {
			return;
		}
		Box arena = SigmaArenaManager.getActiveArenaBounds(player.getUuid());
		if (arena != null && !arena.contains(hitResult.getPos())) {
			player.sendMessage(Text.translatable("message.nailoong.sigma_arena.teleport_blocked").formatted(Formatting.GOLD), true);
			self.discard();
			ci.cancel();
		}
	}
}
