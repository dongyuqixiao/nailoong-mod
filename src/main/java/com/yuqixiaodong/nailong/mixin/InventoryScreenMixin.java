package com.yuqixiaodong.nailong.mixin;

import com.yuqixiaodong.nailong.client.screen.AccessoryTabButton;
import com.yuqixiaodong.nailong.network.SigmaNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.AbstractInventoryScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(InventoryScreen.class)
public abstract class InventoryScreenMixin extends AbstractInventoryScreen<PlayerScreenHandler> {
	@Unique
	private AccessoryTabButton nailoong$accessoryTabButton;

	protected InventoryScreenMixin(PlayerScreenHandler screenHandler, PlayerInventory playerInventory, Text text) {
		super(screenHandler, playerInventory, text);
	}

	@Inject(method = "init", at = @At("TAIL"))
	private void nailoong$addAccessoryTabButton(CallbackInfo ci) {
		this.nailoong$accessoryTabButton = new AccessoryTabButton(
			this.x + AccessoryTabButton.OFFSET_X,
			this.y + AccessoryTabButton.OFFSET_Y,
			AccessoryTabButton.Mode.TO_ACCESSORY,
			button -> ClientPlayNetworking.send(new SigmaNetworking.OpenAccessoryScreenC2SPayload())
		);
		this.addDrawableChild(this.nailoong$accessoryTabButton);
	}

	@Inject(method = "handledScreenTick", at = @At("HEAD"))
	private void nailoong$syncAccessoryButtonOnTick(CallbackInfo ci) {
		nailoong$syncAccessoryButtonPosition();
	}

	@Inject(method = "render", at = @At("HEAD"))
	private void nailoong$syncAccessoryButtonBeforeRender(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
		nailoong$syncAccessoryButtonPosition();
	}

	@Inject(method = "mouseClicked", at = @At("HEAD"))
	private void nailoong$syncAccessoryButtonBeforeClick(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
		nailoong$syncAccessoryButtonPosition();
	}

	@Inject(method = "render", at = @At("TAIL"))
	private void nailoong$renderAccessoryTabTooltip(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
		if (this.nailoong$accessoryTabButton != null && this.nailoong$accessoryTabButton.isHovered()) {
			context.drawTooltip(this.textRenderer, this.nailoong$accessoryTabButton.getHoverTooltipLines(), mouseX, mouseY);
		}
	}

	@Unique
	private void nailoong$syncAccessoryButtonPosition() {
		if (this.nailoong$accessoryTabButton != null) {
			this.nailoong$accessoryTabButton.setPosition(
				this.x + AccessoryTabButton.OFFSET_X,
				this.y + AccessoryTabButton.OFFSET_Y
			);
		}
	}
}
