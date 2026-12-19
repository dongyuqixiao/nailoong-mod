package com.yuqixiaodong.nailong.client.sound;

import com.yuqixiaodong.nailong.sound.ModSounds;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.MovingSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.MathHelper;

/**
 * 猛奶-Sigma 2D 流式循环 Boss BGM，支持压制原版音乐、精确启停与平滑淡出。
 */
public class SigmaBossBgmSoundInstance extends MovingSoundInstance {
	private static final int FADE_OUT_TICKS = 30;
	private static SigmaBossBgmSoundInstance current;
	private static boolean targetActive = false;

	private boolean fadingOut = false;
	private int fadeTicksRemaining = 0;

	public SigmaBossBgmSoundInstance() {
		super(ModSounds.SIGMA_BOSS_BGM, SoundCategory.RECORDS, SoundInstance.createRandom());
		this.volume = 0.8f;
		this.pitch = 1.0f;
		this.repeat = true;
		this.repeatDelay = 0;
		this.relative = true;
		this.attenuationType = AttenuationType.NONE;
		this.x = 0.0;
		this.y = 0.0;
		this.z = 0.0;
	}

	public void beginFadeOut() {
		if (!this.fadingOut) {
			this.fadingOut = true;
			this.fadeTicksRemaining = FADE_OUT_TICKS;
		}
	}

	public void stopNow() {
		this.setDone();
	}

	@Override
	public void tick() {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.world == null || client.player == null) {
			this.setDone();
			return;
		}
		if (this.fadingOut) {
			this.fadeTicksRemaining--;
			if (this.fadeTicksRemaining <= 0) {
				this.volume = 0.0f;
				this.setDone();
				return;
			}
			this.volume = 0.8f * MathHelper.clamp((float) this.fadeTicksRemaining / FADE_OUT_TICKS, 0.0f, 1.0f);
			return;
		}
		if (!targetActive) {
			this.setDone();
			return;
		}
		client.getMusicTracker().stop();
	}

	public static void setBgmState(MinecraftClient client, boolean active, boolean fadeOut) {
		setBgmState(client, active, fadeOut, false);
	}

	public static void setBgmState(MinecraftClient client, boolean active, boolean fadeOut, boolean restart) {
		targetActive = active;
		if (active) {
			client.getMusicTracker().stop();
			boolean alreadyPlaying = current != null && !current.isDone() && !current.fadingOut && client.getSoundManager().isPlaying(current);
			if (alreadyPlaying && !restart) {
				// 已在播且不要求重启：严禁重启曲目，保证运镜 t=0.0s 与 t=11.5s 高潮严丝合缝
				return;
			}
			if (current != null) {
				current.stopNow();
				client.getSoundManager().stop(current);
			}
			current = new SigmaBossBgmSoundInstance();
			client.getSoundManager().play(current);
		} else if (current != null) {
			if (fadeOut && !current.isDone() && client.getSoundManager().isPlaying(current)) {
				current.beginFadeOut();
			} else {
				current.stopNow();
				client.getSoundManager().stop(current);
				current = null;
			}
		}
	}

	public static void stopImmediately(MinecraftClient client) {
		targetActive = false;
		if (current != null) {
			current.stopNow();
			client.getSoundManager().stop(current);
			current = null;
		}
	}
}
