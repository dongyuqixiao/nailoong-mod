package com.yuqixiaodong.nailong.world.structure;

import com.mojang.serialization.MapCodec;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Heightmap;
import net.minecraft.world.gen.structure.Structure;
import net.minecraft.world.gen.structure.StructureType;

import java.util.Optional;

/**
 * 地下封闭双层「Sigma 试炼遗迹」结构定义（代码化生成，彻底避免静态 NBT 浮空与洞穴切穿）。
 */
public class SigmaRuinStructure extends Structure {
	public static final MapCodec<SigmaRuinStructure> CODEC = createCodec(SigmaRuinStructure::new);

	public SigmaRuinStructure(Config config) {
		super(config);
	}

	@Override
	protected Optional<StructurePosition> getStructurePosition(Context context) {
		int cx = context.chunkPos().getCenterX();
		int cz = context.chunkPos().getCenterZ();
		int rawSurface = context.chunkGenerator().getHeightInGround(
			cx,
			cz,
			Heightmap.Type.WORLD_SURFACE_WG,
			context.world(),
			context.noiseConfig()
		);
		int surfaceY = MathHelper.clamp(rawSurface, 58, 120);
		int arenaFloorY = Math.max(12, surfaceY - 22);
		BlockPos anchor = new BlockPos(cx, arenaFloorY, cz);

		return Optional.of(new StructurePosition(anchor, collector ->
			collector.addPiece(new SigmaRuinPiece(cx, cz, surfaceY, arenaFloorY))
		));
	}

	@Override
	public StructureType<?> getType() {
		return ModStructures.SIGMA_RUIN;
	}
}
