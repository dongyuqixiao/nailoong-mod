package com.yuqixiaodong.nailong.world.structure;

import com.yuqixiaodong.nailong.Nailoong;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.structure.StructurePieceType;
import net.minecraft.world.gen.structure.StructureType;

public final class ModStructures {
	public static final StructureType<SigmaRuinStructure> SIGMA_RUIN = Registry.register(
		Registries.STRUCTURE_TYPE,
		Nailoong.id("sigma_ruin"),
		() -> SigmaRuinStructure.CODEC
	);

	public static final StructurePieceType SIGMA_RUIN_PIECE = Registry.register(
		Registries.STRUCTURE_PIECE,
		Nailoong.id("sigma_ruin_piece"),
		(StructurePieceType.Simple) SigmaRuinPiece::new
	);

	private ModStructures() {
	}

	public static void registerModStructures() {
		Nailoong.LOGGER.info("Registering Mod Structures for " + Nailoong.MOD_ID);
	}
}
