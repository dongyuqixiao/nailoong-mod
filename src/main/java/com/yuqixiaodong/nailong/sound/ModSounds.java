package com.yuqixiaodong.nailong.sound;

import com.yuqixiaodong.nailong.Nailoong;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public class ModSounds {
	public static final SoundEvent WOW = registerSoundEvent("wow");
	public static final SoundEvent NAI_BLOCK_MINING = registerSoundEvent("nai_block_mining");
	public static final SoundEvent EN = registerSoundEvent("en");
	public static final SoundEvent WOW_GEM = registerSoundEvent("wow_gem");
	public static final SoundEvent NAI_WA_LAUGH = registerSoundEvent("nai_wa_laugh");

	private static SoundEvent registerSoundEvent(String name) {
		Identifier id = Nailoong.id(name);
		return Registry.register(Registries.SOUND_EVENT, id, SoundEvent.of(id));
	}

	public static void registerModSounds() {
		Nailoong.LOGGER.info("Registering Mod Sounds for " + Nailoong.MOD_ID);
	}
}
