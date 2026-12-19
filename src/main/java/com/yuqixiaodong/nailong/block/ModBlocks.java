package com.yuqixiaodong.nailong.block;

import com.yuqixiaodong.nailong.Nailoong;
import com.yuqixiaodong.nailong.item.NaiDogEggItem;
import com.yuqixiaodong.nailong.item.NailoongBlockItem;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.MapColor;
import net.minecraft.block.PillarBlock;
import net.minecraft.block.enums.NoteBlockInstrument;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;

import java.util.function.Function;

public class ModBlocks {
	public static final Block NAILOONG_BLOCK = registerBlock(
		"nailoong_block",
		new NailoongBlock(
			AbstractBlock.Settings.create()
				.mapColor(MapColor.YELLOW)
				.strength(5.0f, 6.0f)
				.requiresTool()
				.sounds(BlockSoundGroup.AMETHYST_BLOCK)
				.nonOpaque()
		),
		block -> new NailoongBlockItem(block, new Item.Settings())
	);

	public static final Block NAILOONG_ORE = registerBlock(
		"nailoong_ore",
		new NailoongOreBlock(
			AbstractBlock.Settings.create()
				.mapColor(MapColor.STONE_GRAY)
				.instrument(NoteBlockInstrument.BASEDRUM)
				.strength(4.0f, 3.0f)
				.requiresTool()
				.sounds(BlockSoundGroup.STONE)
		)
	);

	public static final Block DEEPSLATE_NAILOONG_ORE = registerBlock(
		"deepslate_nailoong_ore",
		new NailoongOreBlock(
			AbstractBlock.Settings.create()
				.mapColor(MapColor.DEEPSLATE_GRAY)
				.instrument(NoteBlockInstrument.BASEDRUM)
				.strength(5.5f, 3.0f)
				.requiresTool()
				.sounds(BlockSoundGroup.DEEPSLATE)
		)
	);

	public static final Block NAILOONG_GEM_ORE = registerBlock(
		"nailoong_gem_ore",
		new NailoongGemOreBlock(
			AbstractBlock.Settings.create()
				.mapColor(MapColor.STONE_GRAY)
				.instrument(NoteBlockInstrument.BASEDRUM)
				.strength(5.0f, 6.0f)
				.requiresTool()
				.sounds(BlockSoundGroup.STONE)
				.nonOpaque()
		)
	);

	public static final Block DEEPSLATE_NAILOONG_GEM_ORE = registerBlock(
		"deepslate_nailoong_gem_ore",
		new NailoongGemOreBlock(
			AbstractBlock.Settings.create()
				.mapColor(MapColor.DEEPSLATE_GRAY)
				.instrument(NoteBlockInstrument.BASEDRUM)
				.strength(6.5f, 6.0f)
				.requiresTool()
				.sounds(BlockSoundGroup.DEEPSLATE)
				.nonOpaque()
		)
	);

	public static final Block NAILOONG_CHUNKS = registerBlock(
		"nailoong_chunks",
		new NailoongChunksBlock(
			AbstractBlock.Settings.create()
				.mapColor(MapColor.YELLOW)
				.strength(0.6f)
				.sounds(BlockSoundGroup.GLASS)
				.nonOpaque()
		)
	);

	public static final Block NAI_DOG_EGG = registerBlock(
		"nai_dog_egg",
		new NaiDogEggBlock(
			AbstractBlock.Settings.create()
				.mapColor(MapColor.OFF_WHITE)
				.strength(1.0f, 1200.0f)
				.sounds(BlockSoundGroup.CALCITE)
				.nonOpaque()
		),
		block -> new NaiDogEggItem(block, new Item.Settings().maxCount(1).fireproof())
	);

	// === v2.2.0 批次 4：Sigma 试炼遗迹不可破坏建材与祭坛 ===
	public static final Block SIGMA_RUIN_BRICK = registerBlock(
		"sigma_ruin_brick",
		new Block(
			AbstractBlock.Settings.create()
				.mapColor(MapColor.DEEPSLATE_GRAY)
				.instrument(NoteBlockInstrument.BASEDRUM)
				.strength(-1.0f, 3600000.0f)
				.dropsNothing()
				.allowsSpawning(Blocks::never)
				.sounds(BlockSoundGroup.DEEPSLATE_BRICKS)
		)
	);

	public static final Block SIGMA_RUIN_PILLAR = registerBlock(
		"sigma_ruin_pillar",
		new PillarBlock(
			AbstractBlock.Settings.create()
				.mapColor(MapColor.DEEPSLATE_GRAY)
				.instrument(NoteBlockInstrument.BASEDRUM)
				.strength(-1.0f, 3600000.0f)
				.dropsNothing()
				.allowsSpawning(Blocks::never)
				.sounds(BlockSoundGroup.DEEPSLATE_BRICKS)
		)
	);

	public static final Block SIGMA_RUIN_GLOW_BRICK = registerBlock(
		"sigma_ruin_glow_brick",
		new Block(
			AbstractBlock.Settings.create()
				.mapColor(MapColor.YELLOW)
				.instrument(NoteBlockInstrument.BASEDRUM)
				.strength(-1.0f, 3600000.0f)
				.dropsNothing()
				.allowsSpawning(Blocks::never)
				.luminance(state -> 12)
				.sounds(BlockSoundGroup.AMETHYST_BLOCK)
		)
	);

	public static final Block AMBER_CRYSTAL_BARRIER = registerBlock(
		"amber_crystal_barrier",
		new AmberCrystalBarrierBlock(
			AbstractBlock.Settings.create()
				.mapColor(MapColor.ORANGE)
				.strength(-1.0f, 3600000.0f)
				.dropsNothing()
				.allowsSpawning(Blocks::never)
				.nonOpaque()
				.luminance(state -> 11)
				.sounds(BlockSoundGroup.AMETHYST_CLUSTER)
		)
	);

	public static final Block SIGMA_TRIAL_ALTAR = registerBlock(
		"sigma_trial_altar",
		new SigmaTrialAltarBlock(
			AbstractBlock.Settings.create()
				.mapColor(MapColor.GOLD)
				.strength(-1.0f, 3600000.0f)
				.dropsNothing()
				.allowsSpawning(Blocks::never)
				.nonOpaque()
				.luminance(state -> switch (state.get(SigmaTrialAltarBlock.STATE)) {
					case ACTIVE -> 15;
					case REIGNITABLE -> 12;
					default -> 8;
				})
				.sounds(BlockSoundGroup.DEEPSLATE_BRICKS)
		)
	);

	private static Block registerBlock(String name, Block block) {
		return registerBlock(name, block, b -> new BlockItem(b, new Item.Settings()));
	}

	private static Block registerBlock(String name, Block block, Function<Block, BlockItem> itemFactory) {
		registerBlockItem(name, itemFactory.apply(block));
		return Registry.register(Registries.BLOCK, Nailoong.id(name), block);
	}

	private static void registerBlockItem(String name, BlockItem blockItem) {
		Registry.register(Registries.ITEM, Nailoong.id(name), blockItem);
	}

	public static void registerModBlocks() {
		Nailoong.LOGGER.info("Registering Mod Blocks for " + Nailoong.MOD_ID);

		ItemGroupEvents.modifyEntriesEvent(ItemGroups.BUILDING_BLOCKS).register(entries -> {
			entries.add(NAILOONG_BLOCK);
		});

		ItemGroupEvents.modifyEntriesEvent(ItemGroups.NATURAL).register(entries -> {
			entries.add(NAILOONG_ORE);
			entries.add(DEEPSLATE_NAILOONG_ORE);
			entries.add(NAILOONG_GEM_ORE);
			entries.add(DEEPSLATE_NAILOONG_GEM_ORE);
		});

		ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL).register(entries -> {
			entries.add(NAILOONG_CHUNKS);
			entries.add(NAI_DOG_EGG);
		});
	}
}
