package com.yuqixiaodong.nailong.client.sound;

import com.yuqixiaodong.nailong.sound.ModSounds;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.MovingSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.sound.SoundCategory;

/** Global 2D looping raid BGM, controlled by the RaidBgmPayload. */
public class DounaiRaidBgmSoundInstance extends MovingSoundInstance {
	private static DounaiRaidBgmSoundInstance current;
	private static boolean raidActive = false;

	public DounaiRaidBgmSoundInstance() {
		super(ModSounds.DOUNAI_RAID_BGM, SoundCategory.RECORDS, SoundInstance.createRandom());
		this.volume = 0.75f;
		this.pitch = 1.0f;
		this.repeat = true;
		this.repeatDelay = 0;
		this.relative = true;
		this.attenuationType = AttenuationType.NONE;
		this.x = 0.0;
		this.y = 0.0;
		this.z = 0.0;
	}

	public void stopNow() {
		this.setDone();
	}

	@Override
	public void tick() {
		MinecraftClient client = MinecraftClient.getInstance();
		if (!raidActive || client.world == null || client.player == null) {
			this.setDone();
			return;
		}
		client.getMusicTracker().stop();
	}

	public static void setRaidActive(MinecraftClient client, boolean active) {
		raidActive = active;
		if (active) {
			client.getMusicTracker().stop();
			if (current == null || current.isDone() || !client.getSoundManager().isPlaying(current)) {
				if (current != null) {
					client.getSoundManager().stop(current);
				}
				current = new DounaiRaidBgmSoundInstance();
				client.getSoundManager().play(current);
			}
		} else if (current != null) {
			current.stopNow();
			client.getSoundManager().stop(current);
			current = null;
		}
	}
}
