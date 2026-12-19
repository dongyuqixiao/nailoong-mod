package com.yuqixiaodong.nailong.world.structure;

import com.yuqixiaodong.nailong.block.ModBlocks;
import com.yuqixiaodong.nailong.block.SigmaTrialAltarBlock;
import com.yuqixiaodong.nailong.block.SigmaTrialAltarBlockEntity;
import com.yuqixiaodong.nailong.entity.ModEntities;
import com.yuqixiaodong.nailong.entity.NaiKidEntity;
import com.yuqixiaodong.nailong.entity.NaiWaEntity;
import com.yuqixiaodong.nailong.entity.NaiWaVariant;
import com.yuqixiaodong.nailong.entity.SigmaBossEntity;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.structure.StructureContext;
import net.minecraft.structure.StructurePiece;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.ChunkGenerator;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 地下封闭双层「Sigma 试炼遗迹」代码化生成部件：
 * 地上入口广场（自动地基柱防悬空 + 4 奶娃 + 2 健过身的奶蛙）
 * → 宽敞下行石阶通道（5 格宽 + 琥珀辉砖照明）
 * → 地下前厅（15×15×7，1 健过身的奶蛙 + 2 门神肌肉蛙）
 * → 5×5 拱形动态晶墙大门
 * → 全封闭 25×25×10 不可破坏 Boss 房（试炼祭坛 + 休眠态猛奶-Sigma）。
 */
public class SigmaRuinPiece extends StructurePiece {
	private final int cx;
	private final int cz;
	private final int surfaceY;
	private final int arenaFloorY;
	private final int drop;
	private final int stairTopZ;

	public SigmaRuinPiece(int cx, int cz, int surfaceY, int arenaFloorY) {
		super(
			ModStructures.SIGMA_RUIN_PIECE,
			0,
			computeBoundingBox(cx, cz, surfaceY, arenaFloorY)
		);
		this.cx = cx;
		this.cz = cz;
		this.surfaceY = surfaceY;
		this.arenaFloorY = arenaFloorY;
		this.drop = Math.max(8, surfaceY - arenaFloorY);
		this.stairTopZ = cz + 30 + this.drop;
	}

	public SigmaRuinPiece(NbtCompound nbt) {
		super(ModStructures.SIGMA_RUIN_PIECE, nbt);
		this.cx = nbt.getInt("CX");
		this.cz = nbt.getInt("CZ");
		this.surfaceY = nbt.getInt("SurfaceY");
		this.arenaFloorY = nbt.getInt("ArenaFloorY");
		this.drop = Math.max(8, this.surfaceY - this.arenaFloorY);
		this.stairTopZ = this.cz + 30 + this.drop;
	}

	private static BlockBox computeBoundingBox(int cx, int cz, int surfaceY, int arenaFloorY) {
		int drop = Math.max(8, surfaceY - arenaFloorY);
		int stairTopZ = cz + 30 + drop;
		return new BlockBox(
			cx - 14, arenaFloorY - 2, cz - 14,
			cx + 14, surfaceY + 12, stairTopZ + 17
		);
	}

	@Override
	protected void writeNbt(StructureContext context, NbtCompound nbt) {
		nbt.putInt("CX", this.cx);
		nbt.putInt("CZ", this.cz);
		nbt.putInt("SurfaceY", this.surfaceY);
		nbt.putInt("ArenaFloorY", this.arenaFloorY);
	}

	@Override
	public void generate(
		StructureWorldAccess world,
		StructureAccessor structureAccessor,
		ChunkGenerator chunkGenerator,
		Random random,
		BlockBox chunkBox,
		ChunkPos chunkPos,
		BlockPos pivot
	) {
		BlockState brick = ModBlocks.SIGMA_RUIN_BRICK.getDefaultState();
		BlockState pillar = ModBlocks.SIGMA_RUIN_PILLAR.getDefaultState();
		BlockState glow = ModBlocks.SIGMA_RUIN_GLOW_BRICK.getDefaultState();
		BlockState air = Blocks.AIR.getDefaultState();

		Box arenaBounds = new Box(
			this.cx - 12.0, this.arenaFloorY + 0.5, this.cz - 12.0,
			this.cx + 13.0, this.arenaFloorY + 11.0, this.cz + 13.0
		);
		BlockPos pushbackPos = new BlockPos(this.cx, this.arenaFloorY + 1, this.cz + 22);

		// 1. 地下全封闭 Boss 房（净空间 25×25×10，外包 2 格厚不可破坏壳体）
		this.fillBox(world, chunkBox, this.cx - 14, this.arenaFloorY - 1, this.cz - 14, this.cx + 14, this.arenaFloorY + 12, this.cz + 14, brick);
		this.fillBox(world, chunkBox, this.cx - 12, this.arenaFloorY + 1, this.cz - 12, this.cx + 12, this.arenaFloorY + 10, this.cz + 12, air);

		// Boss 房四角与四周壁嵌石柱与琥珀辉砖（场地中央保持宽阔平整）
		for (int sx : new int[]{-12, 12}) {
			for (int sz : new int[]{-12, 12}) {
				this.fillBox(world, chunkBox, this.cx + sx, this.arenaFloorY + 1, this.cz + sz, this.cx + sx, this.arenaFloorY + 10, this.cz + sz, pillar);
				this.setSafe(world, chunkBox, this.cx + sx, this.arenaFloorY + 6, this.cz + sz, glow);
			}
		}
		for (int offset : new int[]{-8, 0, 8}) {
			this.setSafe(world, chunkBox, this.cx + offset, this.arenaFloorY + 5, this.cz - 13, glow);
			this.setSafe(world, chunkBox, this.cx - 13, this.arenaFloorY + 5, this.cz + offset, glow);
			this.setSafe(world, chunkBox, this.cx + 13, this.arenaFloorY + 5, this.cz + offset, glow);
			// 天花板暖金辉砖照明
			this.setSafe(world, chunkBox, this.cx + offset, this.arenaFloorY + 11, this.cz - 6, glow);
			this.setSafe(world, chunkBox, this.cx + offset, this.arenaFloorY + 11, this.cz + 6, glow);
		}
		// 地面装饰对称金纹导引线
		this.fillBox(world, chunkBox, this.cx - 1, this.arenaFloorY, this.cz - 8, this.cx + 1, this.arenaFloorY, this.cz + 12, pillar);
		this.setSafe(world, chunkBox, this.cx, this.arenaFloorY, this.cz - 2, glow);
		this.setSafe(world, chunkBox, this.cx, this.arenaFloorY, this.cz + 4, glow);

		// 2. Boss 房与地下前厅之间的 5×5 拱形大门（z = cz+13..cz+14，开战铺满琥珀晶体屏障）
		List<BlockPos> doorwayBlocks = new ArrayList<>();
		for (int x = this.cx - 2; x <= this.cx + 2; x++) {
			for (int y = this.arenaFloorY + 1; y <= this.arenaFloorY + 5; y++) {
				for (int z = this.cz + 13; z <= this.cz + 14; z++) {
					BlockPos dp = new BlockPos(x, y, z);
					doorwayBlocks.add(dp);
					this.setSafe(world, chunkBox, x, y, z, air);
				}
			}
		}
		// 大门门框石柱装饰
		for (int y = this.arenaFloorY + 1; y <= this.arenaFloorY + 6; y++) {
			this.setSafe(world, chunkBox, this.cx - 3, y, this.cz + 14, pillar);
			this.setSafe(world, chunkBox, this.cx + 3, y, this.cz + 14, pillar);
		}
		this.setSafe(world, chunkBox, this.cx - 3, this.arenaFloorY + 6, this.cz + 14, glow);
		this.setSafe(world, chunkBox, this.cx + 3, this.arenaFloorY + 6, this.cz + 14, glow);
		this.setSafe(world, chunkBox, this.cx, this.arenaFloorY + 6, this.cz + 14, glow);

		// 3. 地下前厅（内部 15×15×7，z ∈ [cz+15, cz+29]）
		this.fillBox(world, chunkBox, this.cx - 9, this.arenaFloorY - 1, this.cz + 15, this.cx + 9, this.arenaFloorY + 9, this.cz + 31, brick);
		this.fillBox(world, chunkBox, this.cx - 7, this.arenaFloorY + 1, this.cz + 15, this.cx + 7, this.arenaFloorY + 7, this.cz + 29, air);
		for (int sx : new int[]{-6, 6}) {
			for (int sz : new int[]{18, 26}) {
				this.fillBox(world, chunkBox, this.cx + sx, this.arenaFloorY + 1, this.cz + sz, this.cx + sx, this.arenaFloorY + 7, this.cz + sz, pillar);
				this.setSafe(world, chunkBox, this.cx + sx, this.arenaFloorY + 4, this.cz + sz, glow);
			}
		}
		this.setSafe(world, chunkBox, this.cx, this.arenaFloorY + 8, this.cz + 22, glow);

		// 4. 宽敞下行石阶通道（宽 5 格，从前厅 z=cz+30 逐级升至地表 stairTopZ）
		for (int step = 0; step <= this.drop; step++) {
			int z = this.cz + 30 + step;
			int floorY = this.arenaFloorY + step;
			// 不可破坏石壳
			this.fillBox(world, chunkBox, this.cx - 3, floorY - 1, z, this.cx + 3, floorY + 6, z, brick);
			// 净空通行通道
			this.fillBox(world, chunkBox, this.cx - 2, floorY + 1, z, this.cx + 2, floorY + 5, z, air);
			// 阶梯踏面（北→南逐级升高）
			if (step > 0) {
				this.fillBox(world, chunkBox, this.cx - 2, floorY, z, this.cx + 2, floorY, z, brick);
			}
			// 每 4 级嵌入琥珀辉砖照明
			if (step % 4 == 0) {
				this.setSafe(world, chunkBox, this.cx - 3, floorY + 3, z, glow);
				this.setSafe(world, chunkBox, this.cx + 3, floorY + 3, z, glow);
			}
		}

		// 5. 地上层显眼入口广场（17×17，与石阶顶 seamless 连接 + 自动向下地基延伸防悬空）
		int plazaMinZ = this.stairTopZ;
		int plazaMaxZ = this.stairTopZ + 16;
		this.fillBox(world, chunkBox, this.cx - 8, this.surfaceY, plazaMinZ, this.cx + 8, this.surfaceY, plazaMaxZ, brick);
		// 清空广场上方 8 格空间防树木/山体堵死入口
		this.fillBox(world, chunkBox, this.cx - 8, this.surfaceY + 1, plazaMinZ, this.cx + 8, this.surfaceY + 9, plazaMaxZ, air);
		// 广场向下延伸实体地基柱直至原有坚实地面
		for (int x = this.cx - 8; x <= this.cx + 8; x += 2) {
			for (int z = plazaMinZ; z <= plazaMaxZ; z += 2) {
				this.fillDownToSolid(world, chunkBox, x, this.surfaceY - 1, z, brick);
			}
		}
		// 入口拱门碑柱（远看极为醒目）
		this.fillBox(world, chunkBox, this.cx - 3, this.surfaceY + 1, plazaMinZ, this.cx - 3, this.surfaceY + 6, plazaMinZ, pillar);
		this.fillBox(world, chunkBox, this.cx + 3, this.surfaceY + 1, plazaMinZ, this.cx + 3, this.surfaceY + 6, plazaMinZ, pillar);
		this.fillBox(world, chunkBox, this.cx - 3, this.surfaceY + 6, plazaMinZ, this.cx + 3, this.surfaceY + 6, plazaMinZ, pillar);
		this.setSafe(world, chunkBox, this.cx, this.surfaceY + 6, plazaMinZ, glow);
		// 四角高耸辉砖石柱
		for (int sx : new int[]{-7, 7}) {
			for (int sz : new int[]{plazaMinZ + 1, plazaMaxZ - 1}) {
				int h = 6 + ((sx > 0) ? 1 : 0);
				this.fillBox(world, chunkBox, this.cx + sx, this.surfaceY + 1, sz, this.cx + sx, this.surfaceY + h, sz, pillar);
				this.setSafe(world, chunkBox, this.cx + sx, this.surfaceY + h, sz, glow);
			}
		}
		// 打开石阶顶口
		this.fillBox(world, chunkBox, this.cx - 2, this.surfaceY, plazaMinZ, this.cx + 2, this.surfaceY + 5, plazaMinZ + 1, air);
		// 下坡引导石砖阶梯连入广场
		this.fillBox(world, chunkBox, this.cx - 2, this.surfaceY, plazaMinZ + 1, this.cx + 2, this.surfaceY, plazaMinZ + 2, brick);

		// 6. 放置「Sigma 试炼祭坛」与原生休眠态「猛奶-Sigma」
		BlockPos altarPos = new BlockPos(this.cx, this.arenaFloorY + 1, this.cz - 8);
		double bossX = this.cx + 0.5;
		double bossY = this.arenaFloorY + 1.0;
		double bossZ = this.cz - 4.5;
		double playerX = this.cx + 0.5;
		double playerY = this.arenaFloorY + 1.0;
		double playerZ = this.cz + 8.5;

		UUID bossUuid = null;
		BlockPos bossBlockPos = new BlockPos(this.cx, this.arenaFloorY + 1, this.cz - 5);
		if (chunkBox.contains(bossBlockPos)) {
			SigmaBossEntity boss = ModEntities.SIGMA_BOSS.create(world.toServerWorld());
			if (boss != null) {
				boss.refreshPositionAndAngles(bossX, bossY, bossZ, 0.0f, 0.0f);
				boss.setArenaHome(altarPos, arenaBounds);
				boss.setArenaFightEngaged(false);
				world.spawnEntityAndPassengers(boss);
				bossUuid = boss.getUuid();
			}
		}

		if (chunkBox.contains(altarPos)) {
			world.setBlockState(
				altarPos,
				ModBlocks.SIGMA_TRIAL_ALTAR.getDefaultState().with(SigmaTrialAltarBlock.STATE, SigmaTrialAltarBlock.AltarState.IDLE_INITIAL),
				Block.NOTIFY_LISTENERS
			);
			if (world.getBlockEntity(altarPos) instanceof SigmaTrialAltarBlockEntity altar) {
				altar.configureArena(
					arenaBounds,
					doorwayBlocks,
					pushbackPos,
					new net.minecraft.util.math.Vec3d(playerX, playerY, playerZ),
					180.0f,
					new net.minecraft.util.math.Vec3d(bossX, bossY, bossZ),
					0.0f,
					bossUuid
				);
			}
		}

		// 7. 地下前厅精英守卫：1 只巡逻健过身的奶蛙 + 2 只对称门神肌肉蛙（全部绑定禁入边界）
		this.spawnGuardIfInside(world, chunkBox, this.cx - 3, this.arenaFloorY + 1, this.cz + 17, NaiWaVariant.MUSCLE_WA_AXE, arenaBounds, pushbackPos);
		this.spawnGuardIfInside(world, chunkBox, this.cx + 3, this.arenaFloorY + 1, this.cz + 17, NaiWaVariant.MUSCLE_WA_SWORD, arenaBounds, pushbackPos);
		this.spawnGuardIfInside(world, chunkBox, this.cx, this.arenaFloorY + 1, this.cz + 24, NaiWaVariant.FIT_NAI_WA, arenaBounds, pushbackPos);

		// 8. 地上层外围守卫：4 只持久化奶娃 + 2 只持久化健过身的奶蛙
		this.spawnGuardIfInside(world, chunkBox, this.cx - 5, this.surfaceY + 1, plazaMinZ + 5, NaiWaVariant.FIT_NAI_WA, arenaBounds, pushbackPos);
		this.spawnGuardIfInside(world, chunkBox, this.cx + 5, this.surfaceY + 1, plazaMinZ + 11, NaiWaVariant.FIT_NAI_WA, arenaBounds, pushbackPos);
		this.spawnKidIfInside(world, chunkBox, this.cx - 4, this.surfaceY + 1, plazaMinZ + 10);
		this.spawnKidIfInside(world, chunkBox, this.cx + 4, this.surfaceY + 1, plazaMinZ + 5);
		this.spawnKidIfInside(world, chunkBox, this.cx - 2, this.surfaceY + 1, plazaMinZ + 13);
		this.spawnKidIfInside(world, chunkBox, this.cx + 2, this.surfaceY + 1, plazaMinZ + 13);
	}

	private void spawnGuardIfInside(
		StructureWorldAccess world, BlockBox chunkBox, int x, int y, int z,
		NaiWaVariant variant, Box forbidden, BlockPos pushback
	) {
		BlockPos bp = new BlockPos(x, y, z);
		if (!chunkBox.contains(bp)) {
			return;
		}
		NaiWaEntity guard = ModEntities.NAI_WA.create(world.toServerWorld());
		if (guard != null) {
			guard.refreshPositionAndAngles(x + 0.5, y, z + 0.5, 0.0f, 0.0f);
			guard.setVariant(variant, true);
			guard.setPersistent();
			guard.setForbiddenArenaBounds(forbidden, pushback);
			world.spawnEntityAndPassengers(guard);
		}
	}

	private void spawnKidIfInside(StructureWorldAccess world, BlockBox chunkBox, int x, int y, int z) {
		BlockPos bp = new BlockPos(x, y, z);
		if (!chunkBox.contains(bp)) {
			return;
		}
		NaiKidEntity kid = ModEntities.NAI_KID.create(world.toServerWorld());
		if (kid != null) {
			kid.refreshPositionAndAngles(x + 0.5, y, z + 0.5, 0.0f, 0.0f);
			kid.setPersistent();
			world.spawnEntityAndPassengers(kid);
		}
	}

	private void fillBox(
		StructureWorldAccess world, BlockBox chunkBox,
		int minX, int minY, int minZ, int maxX, int maxY, int maxZ, BlockState state
	) {
		BlockPos.Mutable m = new BlockPos.Mutable();
		for (int x = Math.max(minX, chunkBox.getMinX()); x <= Math.min(maxX, chunkBox.getMaxX()); x++) {
			for (int y = Math.max(minY, chunkBox.getMinY()); y <= Math.min(maxY, chunkBox.getMaxY()); y++) {
				for (int z = Math.max(minZ, chunkBox.getMinZ()); z <= Math.min(maxZ, chunkBox.getMaxZ()); z++) {
					m.set(x, y, z);
					world.setBlockState(m, state, Block.NOTIFY_LISTENERS);
				}
			}
		}
	}

	private void setSafe(StructureWorldAccess world, BlockBox chunkBox, int x, int y, int z, BlockState state) {
		BlockPos bp = new BlockPos(x, y, z);
		if (chunkBox.contains(bp)) {
			world.setBlockState(bp, state, Block.NOTIFY_LISTENERS);
		}
	}

	private void fillDownToSolid(StructureWorldAccess world, BlockBox chunkBox, int x, int startY, int z, BlockState state) {
		if (x < chunkBox.getMinX() || x > chunkBox.getMaxX() || z < chunkBox.getMinZ() || z > chunkBox.getMaxZ()) {
			return;
		}
		BlockPos.Mutable m = new BlockPos.Mutable(x, startY, z);
		int minY = Math.max(world.getBottomY(), startY - 24);
		while (m.getY() >= minY) {
			BlockState existing = world.getBlockState(m);
			if (!existing.isAir() && existing.isOpaqueFullCube(world, m)) {
				break;
			}
			world.setBlockState(m, state, Block.NOTIFY_LISTENERS);
			m.setY(m.getY() - 1);
		}
	}
}
