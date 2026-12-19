package com.yuqixiaodong.nailong;

import com.yuqixiaodong.nailong.Nailoong;
import com.yuqixiaodong.nailong.accessory.AccessoryManager;
import com.yuqixiaodong.nailong.assimilation.NailoongAssimilationManager;
import com.yuqixiaodong.nailong.attachment.BossProgressData;
import com.yuqixiaodong.nailong.attachment.ModAttachments;
import com.yuqixiaodong.nailong.block.ModBlockEntities;
import com.yuqixiaodong.nailong.block.ModBlocks;
import com.yuqixiaodong.nailong.boss.SigmaArenaManager;
import com.yuqixiaodong.nailong.boss.SigmaStunHelper;
import com.yuqixiaodong.nailong.world.structure.ModStructures;
import com.yuqixiaodong.nailong.entity.NaiDogTaunt;
import com.yuqixiaodong.nailong.item.NaiDogEggItem;
import com.yuqixiaodong.nailong.item.SportDogProteinManager;
import com.yuqixiaodong.nailong.item.SportDogProteinPowderItem;
import com.yuqixiaodong.nailong.network.SigmaNetworking;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.entity.ItemEntity;
import com.yuqixiaodong.nailong.command.NailoongAssimilationCommand;
import com.yuqixiaodong.nailong.command.NailoongRaidCommand;
import com.yuqixiaodong.nailong.raid.DounaiRaidManager;
import com.yuqixiaodong.nailong.effect.ModStatusEffects;
import com.yuqixiaodong.nailong.entity.ModEntities;
import com.yuqixiaodong.nailong.item.ModArmorMaterials;
import com.yuqixiaodong.nailong.item.ModItemGroups;
import com.yuqixiaodong.nailong.item.ModItems;
import com.yuqixiaodong.nailong.network.DounaiNetworking;
import com.yuqixiaodong.nailong.screen.ModScreenHandlers;
import com.yuqixiaodong.nailong.sound.ModSounds;
import com.yuqixiaodong.nailong.world.DounaiVillageSpawner;
import com.yuqixiaodong.nailong.world.ModWorldGeneration;
import net.fabricmc.api.ModInitializer;

import net.minecraft.util.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Nailoong implements ModInitializer {
	public static final String MOD_ID = "nailoong";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		// This code runs as soon as Minecraft is in a mod-load-ready state.
		// However, some things (like resources) may still be uninitialized.
		// Proceed with mild caution.

		ModSounds.registerModSounds();
		ModAttachments.registerModAttachments();
		ModStatusEffects.registerModStatusEffects();
		ModEntities.registerModEntities();
		ModArmorMaterials.registerModArmorMaterials();
		ModItems.registerModItems();
		ModBlocks.registerModBlocks();
		ModBlockEntities.registerModBlockEntities();
		NaiDogTaunt.register();
		ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
			if (entity instanceof ItemEntity itemEntity) {
				NaiDogEggItem.protectDormantDrop(itemEntity);
				SportDogProteinPowderItem.protectDrop(itemEntity);
			}
		});
		ModItemGroups.registerItemGroups();
		ModScreenHandlers.registerScreenHandlers();
		DounaiNetworking.registerCommon();
		SigmaNetworking.registerCommon();
		ModWorldGeneration.generateModWorldGen();
		ModStructures.registerModStructures();
		DounaiVillageSpawner.register();
		NailoongAssimilationManager.register();
		AccessoryManager.register();
		SportDogProteinManager.register();
		BossProgressData.register();
		SigmaArenaManager.registerLifecycleHooks();
		SigmaStunHelper.register();
		NailoongAssimilationCommand.register();
		DounaiRaidManager.register();
		NailoongRaidCommand.register();
		LOGGER.info("Hello Fabric world!");
	}

	public static Identifier id(String path) {
		return Identifier.of(MOD_ID, path);
	}
}
