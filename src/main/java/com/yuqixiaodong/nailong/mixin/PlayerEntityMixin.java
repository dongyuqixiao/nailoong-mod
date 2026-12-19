package com.yuqixiaodong.nailong.mixin;

import com.yuqixiaodong.nailong.accessory.AccessoryManager;
import com.yuqixiaodong.nailong.assimilation.NailoongAssimilationManager;
import com.yuqixiaodong.nailong.boss.SigmaArenaManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin {
	@Unique
	private ItemStack[] nailoong$savedSoulboundArmor;

	@Unique
	private float nailoong$lastAttackCooldown = 1.0f;

	@Inject(method = "damage", at = @At("HEAD"), cancellable = true)
	private void nailoong$invulnerableDuringSigmaCutscene(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
		if ((Object) this instanceof ServerPlayerEntity player
			&& SigmaArenaManager.isPlayerInCutscene(player)
			&& !source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "dropInventory", at = @At("HEAD"))
	private void nailoong$saveSoulboundGemArmor(CallbackInfo ci) {
		this.nailoong$savedSoulboundArmor = null;
		if (!((Object) this instanceof ServerPlayerEntity player)) {
			return;
		}
		if (player.getServerWorld().getGameRules().getBoolean(GameRules.KEEP_INVENTORY)) {
			return;
		}
		if (!NailoongAssimilationManager.shouldKeepGemArmorOnDeath(player)) {
			return;
		}

		ItemStack[] saved = new ItemStack[player.getInventory().armor.size()];
		for (int i = 0; i < saved.length; i++) {
			saved[i] = player.getInventory().armor.get(i);
			player.getInventory().armor.set(i, ItemStack.EMPTY);
		}
		this.nailoong$savedSoulboundArmor = saved;
	}

	@Inject(method = "dropInventory", at = @At("TAIL"))
	private void nailoong$restoreSoulboundGemArmor(CallbackInfo ci) {
		if (this.nailoong$savedSoulboundArmor != null && (Object) this instanceof ServerPlayerEntity player) {
			int len = Math.min(this.nailoong$savedSoulboundArmor.length, player.getInventory().armor.size());
			for (int i = 0; i < len; i++) {
				player.getInventory().armor.set(i, this.nailoong$savedSoulboundArmor[i]);
			}
		}
		this.nailoong$savedSoulboundArmor = null;

		if ((Object) this instanceof ServerPlayerEntity serverPlayer
			&& !serverPlayer.getServerWorld().getGameRules().getBoolean(GameRules.KEEP_INVENTORY)) {
			AccessoryManager.dropAccessoriesOnDeath(serverPlayer);
		}
	}

	@Inject(method = "attack", at = @At("HEAD"))
	private void nailoong$captureAttackCooldown(Entity target, CallbackInfo ci) {
		this.nailoong$lastAttackCooldown = ((PlayerEntity) (Object) this).getAttackCooldownProgress(0.5f);
	}

	@Redirect(
		method = "attack",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/entity/Entity;damage(Lnet/minecraft/entity/damage/DamageSource;F)Z"
		)
	)
	private boolean nailoong$applyProteinCrystalMeleeDamage(Entity target, DamageSource source, float amount) {
		PlayerEntity self = (PlayerEntity) (Object) this;
		float scaled = AccessoryManager.modifyMeleeDamage(self, amount);
		boolean hit = target.damage(source, scaled);
		if (hit) {
			AccessoryManager.onMeleeHitSuccess(self, target, this.nailoong$lastAttackCooldown);
		}
		return hit;
	}

	@ModifyArg(
		method = "attack",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/entity/LivingEntity;damage(Lnet/minecraft/entity/damage/DamageSource;F)Z"
		),
		index = 1
	)
	private float nailoong$scaleSweepingMeleeDamage(float amount) {
		PlayerEntity self = (PlayerEntity) (Object) this;
		return AccessoryManager.modifyMeleeDamage(self, amount);
	}
}
