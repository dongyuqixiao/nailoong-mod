package com.yuqixiaodong.nailong.client.sound;

import com.yuqixiaodong.nailong.entity.NaiWaEntity;
import com.yuqixiaodong.nailong.sound.ModSounds;
import net.minecraft.client.sound.MovingSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.sound.SoundCategory;

public class NaiWaLaughSoundInstance extends MovingSoundInstance {
	private final NaiWaEntity entity;

	public NaiWaLaughSoundInstance(NaiWaEntity entity) {
		super(ModSounds.NAI_WA_LAUGH, SoundCategory.HOSTILE, SoundInstance.createRandom());
		this.entity = entity;
		this.volume = 1.35f;
		this.pitch = 1.0f;
		this.repeat = true;
		this.repeatDelay = 0;
		this.attenuationType = AttenuationType.LINEAR;
		this.x = entity.getX();
		this.y = entity.getEyeY();
		this.z = entity.getZ();
	}

	public boolean isEntityStillLaughing() {
		return !this.entity.isRemoved() && this.entity.isAlive() && this.entity.isLaughing();
	}

	@Override
	public void tick() {
		if (!this.isEntityStillLaughing()) {
			this.setDone();
			return;
		}
		this.x = this.entity.getX();
		this.y = this.entity.getEyeY();
		this.z = this.entity.getZ();
	}
}
