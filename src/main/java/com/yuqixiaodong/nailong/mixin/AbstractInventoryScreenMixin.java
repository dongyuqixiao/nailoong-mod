package com.yuqixiaodong.nailong.mixin;

import com.yuqixiaodong.nailong.client.effect.ReturnToMasterEffectRenderer;
import com.yuqixiaodong.nailong.client.effect.ReturnToMasterTooltipComponent;
import com.yuqixiaodong.nailong.effect.ModStatusEffects;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.AbstractInventoryScreen;
import net.minecraft.client.gui.tooltip.HoveredTooltipPositioner;
import net.minecraft.client.gui.tooltip.TooltipComponent;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.tooltip.TooltipData;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Optional;

@Mixin(AbstractInventoryScreen.class)
public abstract class AbstractInventoryScreenMixin {
	@Unique
	private StatusEffectInstance nailoong$lastDescribedEffect;

	@Inject(method = "getStatusEffectDescription", at = @At("RETURN"), cancellable = true)
	private void nailoong$captureAndFormatReturnToMaster(
		StatusEffectInstance statusEffect,
		CallbackInfoReturnable<Text> cir
	) {
		this.nailoong$lastDescribedEffect = statusEffect;
		if (statusEffect != null
			&& statusEffect.equals(ModStatusEffects.RETURN_TO_MASTER)
			&& statusEffect.getAmplifier() == 0) {
			cir.setReturnValue(
				cir.getReturnValue()
					.copy()
					.append(ScreenTexts.SPACE)
					.append(Text.translatable("enchantment.level.1"))
			);
		}
	}

	@Redirect(
		method = "drawStatusEffectDescriptions",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/DrawContext;drawTextWithShadow(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/text/Text;III)I",
			ordinal = 0
		)
	)
	private int nailoong$drawAnimatedEffectTitle(
		DrawContext context,
		TextRenderer textRenderer,
		Text text,
		int x,
		int y,
		int color
	) {
		StatusEffectInstance effect = this.nailoong$lastDescribedEffect;
		this.nailoong$lastDescribedEffect = null;
		if (effect != null && effect.equals(ModStatusEffects.RETURN_TO_MASTER)) {
			return ReturnToMasterEffectRenderer.drawAnimatedText(context, textRenderer, text, x, y);
		}
		return context.drawTextWithShadow(textRenderer, text, x, y, color);
	}

	@Redirect(
		method = "drawStatusEffects",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/DrawContext;drawTooltip(Lnet/minecraft/client/font/TextRenderer;Ljava/util/List;Ljava/util/Optional;II)V"
		)
	)
	private void nailoong$drawAnimatedEffectTooltip(
		DrawContext context,
		TextRenderer textRenderer,
		List<Text> text,
		Optional<TooltipData> data,
		int x,
		int y
	) {
		StatusEffectInstance effect = this.nailoong$lastDescribedEffect;
		this.nailoong$lastDescribedEffect = null;
		if (effect != null
			&& effect.equals(ModStatusEffects.RETURN_TO_MASTER)
			&& text.size() >= 2) {
			List<TooltipComponent> components = List.of(
				new ReturnToMasterTooltipComponent(text.get(0)),
				TooltipComponent.of(text.get(1).asOrderedText())
			);
			((DrawContextInvoker) context).nailoong$drawTooltip(
				textRenderer,
				components,
				x,
				y,
				HoveredTooltipPositioner.INSTANCE
			);
			return;
		}
		context.drawTooltip(textRenderer, text, data, x, y);
	}
}
