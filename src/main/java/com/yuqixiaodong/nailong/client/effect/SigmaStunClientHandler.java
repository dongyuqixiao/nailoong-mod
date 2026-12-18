package com.yuqixiaodong.nailong.client.effect;

import com.yuqixiaodong.nailong.effect.ModStatusEffects;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;

/**
 * 客户端威压硬直（sigma_stun）状态与镜头过渡插值管理器。
 */
public final class SigmaStunClientHandler {
	private static float prevIntensity = 0.0f;
	private static float currentIntensity = 0.0f;

	private SigmaStunClientHandler() {
	}

	public static void tick(MinecraftClient client) {
		prevIntensity = currentIntensity;
		boolean stunned = isLocalPlayerStunned(client);
		float target = stunned ? 1.0f : 0.0f;
		float rate = stunned ? 0.35f : 0.20f;
		currentIntensity = MathHelper.lerp(rate, currentIntensity, target);
		if (Math.abs(currentIntensity - target) < 0.002f) {
			currentIntensity = target;
		}
	}

	public static void reset() {
		prevIntensity = 0.0f;
		currentIntensity = 0.0f;
	}

	public static boolean isLocalPlayerStunned() {
		return isLocalPlayerStunned(MinecraftClient.getInstance());
	}

	private static boolean isLocalPlayerStunned(MinecraftClient client) {
		return client != null
			&& client.player != null
			&& client.world != null
			&& !client.player.isCreative()
			&& !client.player.isSpectator()
			&& client.player.hasStatusEffect(ModStatusEffects.SIGMA_STUN);
	}

	public static float getStunIntensity(float tickDelta) {
		return MathHelper.clamp(MathHelper.lerp(tickDelta, prevIntensity, currentIntensity), 0.0f, 1.0f);
	}
}
