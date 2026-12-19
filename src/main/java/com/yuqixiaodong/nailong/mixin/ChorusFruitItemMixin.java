package com.yuqixiaodong.nailong.mixin;

import com.yuqixiaodong.nailong.boss.SigmaArenaManager;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ChorusFruitItem;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChorusFruitItem.class)
public abstract class ChorusFruitItemMixin {
	@Inject(method = "finishUsing", at = @At("HEAD"), cancellable = true)
	private void nailoong$blockChorusEscapeFromSigmaArena(
		ItemStack stack, World world, LivingEntity user, CallbackInfoReturnable<ItemStack> cir
	) {
		if (world.isClient || !(user instanceof ServerPlayerEntity player) || player.isCreative() || player.isSpectator()) {
			return;
		}
		if (SigmaArenaManager.getActiveArenaBounds(player.getUuid()) != null) {
			player.sendMessage(Text.translatable("message.nailoong.sigma_arena.teleport_blocked").formatted(Formatting.GOLD), true);
			cir.setReturnValue(stack);
		}
	}
}
