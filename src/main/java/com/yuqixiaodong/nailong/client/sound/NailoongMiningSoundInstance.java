package com.yuqixiaodong.nailong.client.sound;

import com.yuqixiaodong.nailong.sound.ModSounds;
import net.minecraft.client.sound.AbstractSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;

public class NailoongMiningSoundInstance extends AbstractSoundInstance {
	private final BlockPos blockPos;

	public NailoongMiningSoundInstance(BlockPos pos) {
		super(ModSounds.NAI_BLOCK_MINING, SoundCategory.BLOCKS, SoundInstance.createRandom());
		this.blockPos = pos.toImmutable();
		this.volume = 1.0f;
		this.pitch = 1.0f;
		this.x = pos.getX() + 0.5;
		this.y = pos.getY() + 0.5;
		this.z = pos.getZ() + 0.5;
		this.repeat = true;
		this.repeatDelay = 0;
		this.attenuationType = AttenuationType.LINEAR;
	}

	public BlockPos getBlockPos() {
		return this.blockPos;
	}
}
