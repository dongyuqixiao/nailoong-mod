package com.yuqixiaodong.nailong.block;

import com.yuqixiaodong.nailong.boss.SigmaArenaManager;
import com.yuqixiaodong.nailong.entity.ModEntities;
import com.yuqixiaodong.nailong.entity.NaiDogEntity;
import com.yuqixiaodong.nailong.entity.NaiKidEntity;
import com.yuqixiaodong.nailong.entity.NaiWaEntity;
import com.yuqixiaodong.nailong.entity.SigmaBossEntity;
import com.yuqixiaodong.nailong.network.SigmaNetworking;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Sigma 试炼祭坛权威持久化控制器：
 * 管理初见 11.5s 演出（8.5s 实机运镜 + 3.0s 不可打断开场震地）、1.5s 快切、
 * 动态「琥珀晶体屏障」封门/撤门、守卫禁入弹回、团灭满血复位与首杀后「蛋白粉」重燃。
 */
public class SigmaTrialAltarBlockEntity extends BlockEntity {
	public static final int INITIAL_CUTSCENE_TICKS = 170; // 8.5s
	public static final int OPENING_SLAM_TICKS = 60;      // 3.0s (total 11.5s!)
	public static final int FAST_CUTSCENE_TICKS = 30;     // 1.5s
	private static final int REIGNITE_COOLDOWN_TICKS = 100; // 5.0s
	private static final int WIPE_EMPTY_TICKS = 40;         // 2.0s

	private static final DustParticleEffect AMBER_PARTICLE = new DustParticleEffect(new Vector3f(1.0f, 0.78f, 0.16f), 1.4f);

	public enum FightState {
		IDLE_INITIAL,
		CUTSCENE,
		FIGHTING,
		IDLE_REIGNITABLE
	}

	private boolean configured = false;
	private Box arenaBounds = new Box(0, 0, 0, 0, 0, 0);
	private final List<BlockPos> doorwayBlocks = new ArrayList<>();
	private BlockPos pushbackPos = BlockPos.ORIGIN;
	private Vec3d playerDuelPos = Vec3d.ZERO;
	private float playerDuelYaw = 180.0f;
	private Vec3d bossDuelPos = Vec3d.ZERO;
	private float bossDuelYaw = 0.0f;

	@Nullable
	private UUID activeBossUuid = null;
	private boolean hasFirstCleared = false;
	private boolean hasPlayedInitialCutscene = false;
	private FightState fightState = FightState.IDLE_INITIAL;
	private int cutsceneTick = 0;
	private boolean isFastCutscene = false;
	private int reigniteCooldownTicks = 0;
	private int emptyArenaTicks = 0;
	private int maintenanceTicker = 0;
	private final Set<UUID> activeParticipants = new HashSet<>();
	private final Set<UUID> activeCutsceneDogs = new HashSet<>();

	public SigmaTrialAltarBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.SIGMA_TRIAL_ALTAR, pos, state);
	}

	public void configureArena(
		Box arenaBounds,
		List<BlockPos> doorwayBlocks,
		BlockPos pushbackPos,
		Vec3d playerDuelPos,
		float playerDuelYaw,
		Vec3d bossDuelPos,
		float bossDuelYaw,
		@Nullable UUID initialBossUuid
	) {
		this.configured = true;
		this.arenaBounds = arenaBounds;
		this.doorwayBlocks.clear();
		for (BlockPos bp : doorwayBlocks) {
			this.doorwayBlocks.add(bp.toImmutable());
		}
		this.pushbackPos = pushbackPos.toImmutable();
		this.playerDuelPos = playerDuelPos;
		this.playerDuelYaw = playerDuelYaw;
		this.bossDuelPos = bossDuelPos;
		this.bossDuelYaw = bossDuelYaw;
		this.activeBossUuid = initialBossUuid;
		this.fightState = FightState.IDLE_INITIAL;
		this.markDirty();
	}

	public void setActiveBossUuid(@Nullable UUID bossUuid) {
		this.activeBossUuid = bossUuid;
		this.markDirty();
	}

	public static void tick(World world, BlockPos pos, BlockState state, SigmaTrialAltarBlockEntity altar) {
		if (!(world instanceof ServerWorld serverWorld) || !altar.configured) {
			return;
		}
		altar.maintenanceTicker++;

		if (altar.reigniteCooldownTicks > 0) {
			altar.reigniteCooldownTicks--;
		}

		// 每 20 ticks 巡检守卫禁区绑定
		if (altar.maintenanceTicker % 20 == 0) {
			altar.enforceGuardBounds(serverWorld);
		}

		switch (altar.fightState) {
			case IDLE_INITIAL -> altar.tickIdleInitial(serverWorld);
			case CUTSCENE -> altar.tickCutscene(serverWorld);
			case FIGHTING -> altar.tickFighting(serverWorld);
			case IDLE_REIGNITABLE -> {
				if (altar.maintenanceTicker % 15 == 0) {
					serverWorld.spawnParticles(
						AMBER_PARTICLE,
						pos.getX() + 0.5, pos.getY() + 1.25, pos.getZ() + 0.5,
						2, 0.25, 0.15, 0.25, 0.02
					);
				}
			}
		}
	}

	private void tickIdleInitial(ServerWorld world) {
		if (this.maintenanceTicker % 5 != 0) {
			return;
		}
		List<ServerPlayerEntity> intruders = world.getEntitiesByClass(
			ServerPlayerEntity.class,
			this.arenaBounds,
			SigmaTrialAltarBlockEntity::isTrialPlayer
		);
		if (!intruders.isEmpty()) {
			boolean fast = this.hasPlayedInitialCutscene;
			this.startEncounter(world, fast, false);
		}
	}

	public void tryReignite(ServerWorld world, PlayerEntity player, ItemStack stack) {
		if (!this.configured) {
			return;
		}
		if (this.fightState != FightState.IDLE_REIGNITABLE) {
			return;
		}
		if (this.reigniteCooldownTicks > 0) {
			int sec = Math.max(1, (this.reigniteCooldownTicks + 19) / 20);
			player.sendMessage(Text.translatable("message.nailoong.sigma_altar.cooldown", sec).formatted(Formatting.YELLOW), true);
			return;
		}
		stack.decrementUnlessCreative(1, player);
		world.playSound(null, this.pos, SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.BLOCKS, 1.5f, 0.8f);
		world.spawnParticles(AMBER_PARTICLE, this.pos.getX() + 0.5, this.pos.getY() + 1.3, this.pos.getZ() + 0.5, 28, 0.5, 0.5, 0.5, 0.08);
		this.startEncounter(world, true, true);
	}

	private void startEncounter(ServerWorld world, boolean fastCutscene, boolean spawnFreshBoss) {
		// 1. 将房内及门洞附近所有奶蛙/奶娃弹回前厅并绑定禁入边界
		this.enforceGuardBounds(world);
		// 2. 动态封门
		this.setDoorwayBarrier(world, true);

		// 3. 收集房内与入口 16 格内全部生存/冒险玩家，统一拉入决斗位
		this.activeParticipants.clear();
		Box gatherBox = this.arenaBounds.expand(16.0, 4.0, 16.0);
		List<ServerPlayerEntity> nearbyPlayers = world.getEntitiesByClass(
			ServerPlayerEntity.class,
			gatherBox,
			p -> isTrialPlayer(p) && (this.arenaBounds.contains(p.getPos()) || p.squaredDistanceTo(this.playerDuelPos) <= 16.0 * 16.0)
		);
		for (ServerPlayerEntity p : nearbyPlayers) {
			this.activeParticipants.add(p.getUuid());
			p.teleport(world, this.playerDuelPos.x, this.playerDuelPos.y, this.playerDuelPos.z, Set.of(), this.playerDuelYaw, 0.0f);
			p.setVelocity(Vec3d.ZERO);
			p.velocityModified = true;
			SigmaArenaManager.setPlayerArena(p.getUuid(), this.pos, this.arenaBounds);
			SigmaArenaManager.setCutsceneLocked(p.getUuid(), true);
		}
		// 3.1 同步拉入参战玩家处于 FOLLOW/GUARD 状态的已驯服奶狗（严格尊重 SIT 模式留守门外）
		this.gatherAndLockParticipantDogs(world, nearbyPlayers, fastCutscene);

		// 4. 确保 Boss 就位于 bossDuelPos
		SigmaBossEntity boss = this.resolveOrSpawnBoss(world, spawnFreshBoss);
		if (boss == null) {
			this.releaseBarrierAndLocks(world, true);
			return;
		}
		boss.setArenaHome(this.pos, this.arenaBounds);
		boss.resetForArenaWipe(this.bossDuelPos, this.bossDuelYaw);
		boss.setArenaFightEngaged(true);
		boss.startCutsceneIntro(!fastCutscene);

		// 5. 启动状态与 11.5s / 1.5s 演出同步
		this.fightState = FightState.CUTSCENE;
		this.isFastCutscene = fastCutscene;
		this.cutsceneTick = 0;
		this.emptyArenaTicks = 0;
		if (!fastCutscene) {
			this.hasPlayedInitialCutscene = true;
		}
		this.setAltarBlockState(world, SigmaTrialAltarBlock.AltarState.ACTIVE);
		this.markDirty();

		// 6. 对所有参战玩家 t=0.0s 精准同步启动 BGM（restart=true）与实机运镜
		for (UUID uuid : this.activeParticipants) {
			ServerPlayerEntity p = world.getServer().getPlayerManager().getPlayer(uuid);
			if (p != null) {
				SigmaNetworking.sendSigmaBgm(p, true, false, true);
				SigmaNetworking.sendSigmaCutscene(
					p,
					true,
					!fastCutscene,
					boss.getId(),
					this.bossDuelPos.x, this.bossDuelPos.y, this.bossDuelPos.z,
					this.playerDuelPos.x, this.playerDuelPos.y, this.playerDuelPos.z,
					this.bossDuelYaw,
					this.playerDuelYaw
				);
			}
		}
	}

	private void tickCutscene(ServerWorld world) {
		this.cutsceneTick++;

		// 读档/重启后内存态 activeParticipants 为空时，重新纳管场内玩家并立即解除运镜冻结，防 Boss 永久罚站
		if (this.activeParticipants.isEmpty()) {
			for (ServerPlayerEntity p : world.getEntitiesByClass(ServerPlayerEntity.class, this.arenaBounds, SigmaTrialAltarBlockEntity::isTrialPlayer)) {
				this.activeParticipants.add(p.getUuid());
				SigmaArenaManager.setPlayerArena(p.getUuid(), this.pos, this.arenaBounds);
			}
			this.finishCutsceneAndEngage(world);
			return;
		}

		// 检查是否仍有存活玩家（防止运镜期全体掉线/死于虚空卡死）
		if (this.countAlivePlayersInArena(world) == 0) {
			this.emptyArenaTicks++;
			if (this.emptyArenaTicks >= WIPE_EMPTY_TICKS) {
				this.handleWipeOrAbandon(world);
			}
			return;
		}
		this.emptyArenaTicks = 0;

		// 锁定参战玩家站位
		for (UUID uuid : this.activeParticipants) {
			ServerPlayerEntity p = world.getServer().getPlayerManager().getPlayer(uuid);
			if (p != null && p.isAlive() && isTrialPlayer(p)) {
				if (p.squaredDistanceTo(this.playerDuelPos) > 1.2 * 1.2) {
					p.teleport(world, this.playerDuelPos.x, this.playerDuelPos.y, this.playerDuelPos.z, Set.of(), this.playerDuelYaw, 0.0f);
				}
			}
		}

		int targetTicks = this.isFastCutscene ? FAST_CUTSCENE_TICKS : INITIAL_CUTSCENE_TICKS;
		if (this.cutsceneTick >= targetTicks) {
			this.finishCutsceneAndEngage(world);
		}
	}

	public void trySkipFastCutscene(ServerWorld world, ServerPlayerEntity requester) {
		if (this.fightState == FightState.CUTSCENE && this.isFastCutscene && this.activeParticipants.contains(requester.getUuid())) {
			this.finishCutsceneAndEngage(world);
		}
	}

	private void finishCutsceneAndEngage(ServerWorld world) {
		SigmaBossEntity boss = this.findActiveBoss(world);
		for (UUID uuid : this.activeParticipants) {
			SigmaArenaManager.setCutsceneLocked(uuid, false);
			ServerPlayerEntity p = world.getServer().getPlayerManager().getPlayer(uuid);
			if (p != null) {
				SigmaNetworking.sendSigmaCutscene(p, false, false, -1, 0, 0, 0, 0, 0, 0, 0, 0);
			}
		}
		this.fightState = FightState.FIGHTING;
		this.cutsceneTick = 0;
		this.unlockCutsceneDogs(world);
		this.markDirty();

		if (boss != null && boss.isAlive()) {
			if (!this.isFastCutscene) {
				// t=8.5s 归还控制权，触发 3.0s 强制不可打断开场高潮裂地重锤 -> t=11.5s 准点砸地！
				boss.triggerOpeningSlam(OPENING_SLAM_TICKS);
			} else {
				boss.setCutsceneFrozen(false);
			}
		}
	}

	private void tickFighting(ServerWorld world) {
		// 1. 每 5 ticks 重新纳管读档/重进玩家并巡检越界拉回
		if (this.maintenanceTicker % 5 == 0) {
			for (ServerPlayerEntity p : world.getEntitiesByClass(ServerPlayerEntity.class, this.arenaBounds, SigmaTrialAltarBlockEntity::isTrialPlayer)) {
				if (this.activeParticipants.add(p.getUuid())) {
					SigmaArenaManager.setPlayerArena(p.getUuid(), this.pos, this.arenaBounds);
				}
			}
			for (UUID uuid : new HashSet<>(this.activeParticipants)) {
				ServerPlayerEntity p = world.getServer().getPlayerManager().getPlayer(uuid);
				if (p == null) {
					continue;
				}
				if (p.isAlive() && isTrialPlayer(p) && p.getServerWorld() == world && !this.arenaBounds.contains(p.getPos())) {
					p.teleport(world, this.playerDuelPos.x, this.playerDuelPos.y, this.playerDuelPos.z, Set.of(), this.playerDuelYaw, 0.0f);
					p.sendMessage(Text.translatable("message.nailoong.sigma_arena.teleport_blocked").formatted(Formatting.GOLD), true);
				}
			}
		}

		// 2. 监听 Boss 存活与胜利结算
		SigmaBossEntity boss = this.findActiveBoss(world);
		if (boss == null || !boss.isAlive()) {
			this.handleVictory(world);
			return;
		}

		// 3. 检测团灭 / 脱战自动解锁与满血复位（绝不清除掉落物！）
		if (this.countAlivePlayersInArena(world) == 0) {
			this.emptyArenaTicks++;
			if (this.emptyArenaTicks >= WIPE_EMPTY_TICKS) {
				this.handleWipeOrAbandon(world);
			}
		} else {
			this.emptyArenaTicks = 0;
		}
	}

	private void handleVictory(ServerWorld world) {
		this.releaseBarrierAndLocks(world, true);
		this.hasFirstCleared = true;
		this.activeBossUuid = null;
		this.fightState = FightState.IDLE_REIGNITABLE;
		this.reigniteCooldownTicks = REIGNITE_COOLDOWN_TICKS;
		this.setAltarBlockState(world, SigmaTrialAltarBlock.AltarState.REIGNITABLE);
		this.markDirty();

		world.playSound(null, this.pos, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.BLOCKS, 1.3f, 1.0f);
		for (ServerPlayerEntity p : world.getEntitiesByClass(ServerPlayerEntity.class, this.arenaBounds.expand(16.0), e -> true)) {
			p.sendMessage(Text.translatable("message.nailoong.sigma_altar.reignite_unlocked").formatted(Formatting.GOLD, Formatting.BOLD), false);
		}
	}

	private void handleWipeOrAbandon(ServerWorld world) {
		this.releaseBarrierAndLocks(world, true);
		SigmaBossEntity boss = this.findActiveBoss(world);
		if (boss != null && boss.isAlive()) {
			// 无论初见还是蛋白粉再战团灭，都保留满血一阶段 Boss 等玩家回来捡装备继续打！
			boss.resetForArenaWipe(this.bossDuelPos, this.bossDuelYaw);
		}
		this.fightState = FightState.IDLE_INITIAL;
		this.emptyArenaTicks = 0;
		this.cutsceneTick = 0;
		this.setAltarBlockState(world, SigmaTrialAltarBlock.AltarState.IDLE_INITIAL);
		this.markDirty();
	}

	/**
	 * 供 OP 调试指令 `/nailoong_assimilation reset_nearest_altar` 使用：
	 * 将祭坛完全重置为初见未通关、未播过初见运镜的满血待机态并撤除全部屏障。
	 */
	public boolean resetToInitialState(ServerWorld world) {
		if (!this.configured) {
			return false;
		}
		this.releaseBarrierAndLocks(world, true);
		for (ServerPlayerEntity p : world.getEntitiesByClass(ServerPlayerEntity.class, this.arenaBounds.expand(16.0), e -> true)) {
			SigmaArenaManager.clearPlayerArena(p.getUuid());
			SigmaNetworking.sendSigmaCutscene(p, false, false, -1, 0, 0, 0, 0, 0, 0, 0, 0);
			SigmaNetworking.sendSigmaBgm(p, false, true, false);
		}

		SigmaBossEntity boss = this.findActiveBoss(world);
		if (boss == null || !boss.isAlive()) {
			List<SigmaBossEntity> fallback = world.getEntitiesByClass(
				SigmaBossEntity.class,
				this.arenaBounds.expand(4.0),
				Entity::isAlive
			);
			boss = fallback.isEmpty() ? this.resolveOrSpawnBoss(world, true) : fallback.get(0);
		}
		if (boss != null && boss.isAlive()) {
			boss.setArenaHome(this.pos, this.arenaBounds);
			boss.resetForArenaWipe(this.bossDuelPos, this.bossDuelYaw);
			this.activeBossUuid = boss.getUuid();
		}

		this.hasFirstCleared = false;
		this.hasPlayedInitialCutscene = false;
		this.fightState = FightState.IDLE_INITIAL;
		this.cutsceneTick = 0;
		this.isFastCutscene = false;
		this.reigniteCooldownTicks = 0;
		this.emptyArenaTicks = 0;
		this.setAltarBlockState(world, SigmaTrialAltarBlock.AltarState.IDLE_INITIAL);
		this.markDirty();
		return true;
	}

	private void releaseBarrierAndLocks(ServerWorld world, boolean stopBgm) {
		this.setDoorwayBarrier(world, false);
		this.unlockCutsceneDogs(world);
		for (UUID uuid : this.activeParticipants) {
			SigmaArenaManager.clearPlayerArena(uuid);
			ServerPlayerEntity p = world.getServer().getPlayerManager().getPlayer(uuid);
			if (p != null) {
				SigmaNetworking.sendSigmaCutscene(p, false, false, -1, 0, 0, 0, 0, 0, 0, 0, 0);
				if (stopBgm) {
					SigmaNetworking.sendSigmaBgm(p, false, true, false);
				}
			}
		}
		this.activeParticipants.clear();
	}

	private void gatherAndLockParticipantDogs(ServerWorld world, List<ServerPlayerEntity> participants, boolean fastCutscene) {
		this.activeCutsceneDogs.clear();
		if (participants.isEmpty() || this.activeParticipants.isEmpty()) {
			return;
		}
		List<NaiDogEntity> dogsToPull = new ArrayList<>();
		Set<UUID> seenUuids = new HashSet<>();
		this.collectEligibleDogs(world, this.arenaBounds.expand(32.0), dogsToPull, seenUuids);
		for (ServerPlayerEntity p : participants) {
			this.collectEligibleDogs(world, p.getBoundingBox().expand(32.0), dogsToPull, seenUuids);
		}
		if (dogsToPull.isEmpty()) {
			return;
		}

		Vec3d facing = Vec3d.fromPolar(0.0f, this.playerDuelYaw).normalize();
		Vec3d back = facing.multiply(-1.0);
		Vec3d side = new Vec3d(-back.z, 0.0, back.x);
		int lockDuration = (fastCutscene ? FAST_CUTSCENE_TICKS : INITIAL_CUTSCENE_TICKS) + 10;
		double minX = this.arenaBounds.minX + 1.0;
		double maxX = this.arenaBounds.maxX - 1.0;
		double minZ = this.arenaBounds.minZ + 1.0;
		double maxZ = this.arenaBounds.maxZ - 1.0;

		for (int i = 0; i < dogsToPull.size(); i++) {
			NaiDogEntity dog = dogsToPull.get(i);
			double sideSign = (i % 2 == 0) ? 1.0 : -1.0;
			int ring = i / 2;
			double backDist = 1.55 + Math.min(ring, 3) * 0.45;
			double sideDist = 1.15 + (ring % 2) * 0.55;
			Vec3d raw = this.playerDuelPos.add(back.multiply(backDist)).add(side.multiply(sideSign * sideDist));
			double tx = minX <= maxX ? MathHelper.clamp(raw.x, minX, maxX) : this.playerDuelPos.x;
			double tz = minZ <= maxZ ? MathHelper.clamp(raw.z, minZ, maxZ) : this.playerDuelPos.z;
			double ty = this.playerDuelPos.y;

			dog.refreshPositionAndAngles(tx, ty, tz, this.playerDuelYaw, 0.0f);
			dog.setHeadYaw(this.playerDuelYaw);
			dog.setBodyYaw(this.playerDuelYaw);
			dog.setVelocity(Vec3d.ZERO);
			dog.velocityModified = true;
			dog.getNavigation().stop();
			dog.setTarget(null);
			if (dog.getMode() == NaiDogEntity.Mode.GUARD) {
				dog.setGuardPos(BlockPos.ofFloored(this.playerDuelPos));
			}
			dog.setCutsceneLocked(lockDuration);
			this.activeCutsceneDogs.add(dog.getUuid());
		}
	}

	private void collectEligibleDogs(ServerWorld world, Box scanBox, List<NaiDogEntity> out, Set<UUID> seenUuids) {
		for (NaiDogEntity dog : world.getEntitiesByClass(NaiDogEntity.class, scanBox, Entity::isAlive)) {
			if (!dog.isTamed() || dog.getOwnerUuid() == null || !this.activeParticipants.contains(dog.getOwnerUuid())) {
				continue;
			}
			if (dog.getMode() == NaiDogEntity.Mode.SIT) {
				continue;
			}
			if (seenUuids.add(dog.getUuid())) {
				out.add(dog);
			}
		}
	}

	private void unlockCutsceneDogs(ServerWorld world) {
		for (UUID uuid : this.activeCutsceneDogs) {
			if (world.getEntity(uuid) instanceof NaiDogEntity dog) {
				dog.setCutsceneLocked(0);
			}
		}
		this.activeCutsceneDogs.clear();
		for (NaiDogEntity dog : world.getEntitiesByClass(NaiDogEntity.class, this.arenaBounds.expand(6.0), NaiDogEntity::isCutsceneLocked)) {
			dog.setCutsceneLocked(0);
		}
	}

	private void setDoorwayBarrier(ServerWorld world, boolean sealed) {
		for (BlockPos bp : this.doorwayBlocks) {
			if (!world.isChunkLoaded(bp)) {
				continue;
			}
			if (sealed) {
				world.setBlockState(bp, ModBlocks.AMBER_CRYSTAL_BARRIER.getDefaultState(), Block.NOTIFY_ALL);
			} else if (world.getBlockState(bp).isOf(ModBlocks.AMBER_CRYSTAL_BARRIER)) {
				world.setBlockState(bp, Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL);
				world.spawnParticles(AMBER_PARTICLE, bp.getX() + 0.5, bp.getY() + 0.5, bp.getZ() + 0.5, 6, 0.35, 0.35, 0.35, 0.06);
			}
		}
		if (!this.doorwayBlocks.isEmpty()) {
			BlockPos soundPos = this.doorwayBlocks.get(0);
			world.playSound(
				null,
				soundPos,
				sealed ? SoundEvents.BLOCK_AMETHYST_CLUSTER_PLACE : SoundEvents.BLOCK_AMETHYST_CLUSTER_BREAK,
				SoundCategory.BLOCKS,
				1.6f,
				sealed ? 0.65f : 0.95f
			);
		}
	}

	private void enforceGuardBounds(ServerWorld world) {
		if (!this.configured) {
			return;
		}
		Box scan = this.arenaBounds.expand(18.0, 6.0, 18.0);
		for (NaiWaEntity wa : world.getEntitiesByClass(NaiWaEntity.class, scan, Entity::isAlive)) {
			wa.setForbiddenArenaBounds(this.arenaBounds, this.pushbackPos);
			if (this.arenaBounds.contains(wa.getPos())) {
				Vec3d pb = Vec3d.ofBottomCenter(this.pushbackPos);
				wa.refreshPositionAndAngles(pb.x, pb.y, pb.z, wa.getYaw(), wa.getPitch());
				wa.getNavigation().stop();
			}
		}
		for (NaiKidEntity kid : world.getEntitiesByClass(NaiKidEntity.class, this.arenaBounds.expand(2.0), Entity::isAlive)) {
			if (this.arenaBounds.contains(kid.getPos())) {
				Vec3d pb = Vec3d.ofBottomCenter(this.pushbackPos);
				kid.refreshPositionAndAngles(pb.x, pb.y, pb.z, kid.getYaw(), kid.getPitch());
				kid.getNavigation().stop();
			}
		}
	}

	@Nullable
	private SigmaBossEntity findActiveBoss(ServerWorld world) {
		if (this.activeBossUuid != null && world.getEntity(this.activeBossUuid) instanceof SigmaBossEntity boss) {
			return boss;
		}
		return null;
	}

	@Nullable
	private SigmaBossEntity resolveOrSpawnBoss(ServerWorld world, boolean forceFresh) {
		if (!forceFresh) {
			SigmaBossEntity existing = this.findActiveBoss(world);
			if (existing != null && existing.isAlive()) {
				return existing;
			}
		}
		SigmaBossEntity boss = ModEntities.SIGMA_BOSS.create(world);
		if (boss == null) {
			return null;
		}
		boss.refreshPositionAndAngles(this.bossDuelPos.x, this.bossDuelPos.y, this.bossDuelPos.z, this.bossDuelYaw, 0.0f);
		boss.setArenaHome(this.pos, this.arenaBounds);
		boss.setArenaFightEngaged(false);
		world.spawnEntity(boss);
		this.activeBossUuid = boss.getUuid();
		this.markDirty();
		return boss;
	}

	private int countAlivePlayersInArena(ServerWorld world) {
		int count = 0;
		for (ServerPlayerEntity p : world.getEntitiesByClass(ServerPlayerEntity.class, this.arenaBounds.expand(1.5), SigmaTrialAltarBlockEntity::isTrialPlayer)) {
			if (p.isAlive() && !p.isDead()) {
				count++;
			}
		}
		return count;
	}

	private void setAltarBlockState(ServerWorld world, SigmaTrialAltarBlock.AltarState altarState) {
		BlockState current = world.getBlockState(this.pos);
		if (current.isOf(ModBlocks.SIGMA_TRIAL_ALTAR) && current.get(SigmaTrialAltarBlock.STATE) != altarState) {
			world.setBlockState(this.pos, current.with(SigmaTrialAltarBlock.STATE, altarState), Block.NOTIFY_ALL);
		}
	}

	private static boolean isTrialPlayer(ServerPlayerEntity p) {
		return p != null && p.isAlive() && !p.isCreative() && !p.isSpectator();
	}

	// ==================== NBT 持久化 ====================
	@Override
	protected void writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
		super.writeNbt(nbt, registryLookup);
		nbt.putBoolean("Configured", this.configured);
		nbt.putDouble("MinX", this.arenaBounds.minX);
		nbt.putDouble("MinY", this.arenaBounds.minY);
		nbt.putDouble("MinZ", this.arenaBounds.minZ);
		nbt.putDouble("MaxX", this.arenaBounds.maxX);
		nbt.putDouble("MaxY", this.arenaBounds.maxY);
		nbt.putDouble("MaxZ", this.arenaBounds.maxZ);
		nbt.putInt("PushX", this.pushbackPos.getX());
		nbt.putInt("PushY", this.pushbackPos.getY());
		nbt.putInt("PushZ", this.pushbackPos.getZ());
		nbt.putDouble("PlayerX", this.playerDuelPos.x);
		nbt.putDouble("PlayerY", this.playerDuelPos.y);
		nbt.putDouble("PlayerZ", this.playerDuelPos.z);
		nbt.putFloat("PlayerYaw", this.playerDuelYaw);
		nbt.putDouble("BossX", this.bossDuelPos.x);
		nbt.putDouble("BossY", this.bossDuelPos.y);
		nbt.putDouble("BossZ", this.bossDuelPos.z);
		nbt.putFloat("BossYaw", this.bossDuelYaw);
		if (this.activeBossUuid != null) {
			nbt.putUuid("ActiveBossUuid", this.activeBossUuid);
		}
		nbt.putBoolean("HasFirstCleared", this.hasFirstCleared);
		nbt.putBoolean("HasPlayedInitialCutscene", this.hasPlayedInitialCutscene);
		nbt.putString("FightState", this.fightState.name());
		nbt.putInt("CutsceneTick", this.cutsceneTick);
		nbt.putBoolean("IsFastCutscene", this.isFastCutscene);
		nbt.putInt("ReigniteCooldown", this.reigniteCooldownTicks);
		nbt.putInt("EmptyArenaTicks", this.emptyArenaTicks);

		NbtList doors = new NbtList();
		for (BlockPos bp : this.doorwayBlocks) {
			NbtCompound d = new NbtCompound();
			d.putInt("X", bp.getX());
			d.putInt("Y", bp.getY());
			d.putInt("Z", bp.getZ());
			doors.add(d);
		}
		nbt.put("Doorways", doors);
	}

	@Override
	protected void readNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
		super.readNbt(nbt, registryLookup);
		this.configured = nbt.getBoolean("Configured");
		this.arenaBounds = new Box(
			nbt.getDouble("MinX"), nbt.getDouble("MinY"), nbt.getDouble("MinZ"),
			nbt.getDouble("MaxX"), nbt.getDouble("MaxY"), nbt.getDouble("MaxZ")
		);
		this.pushbackPos = new BlockPos(nbt.getInt("PushX"), nbt.getInt("PushY"), nbt.getInt("PushZ"));
		this.playerDuelPos = new Vec3d(nbt.getDouble("PlayerX"), nbt.getDouble("PlayerY"), nbt.getDouble("PlayerZ"));
		this.playerDuelYaw = nbt.getFloat("PlayerYaw");
		this.bossDuelPos = new Vec3d(nbt.getDouble("BossX"), nbt.getDouble("BossY"), nbt.getDouble("BossZ"));
		this.bossDuelYaw = nbt.getFloat("BossYaw");
		this.activeBossUuid = nbt.containsUuid("ActiveBossUuid") ? nbt.getUuid("ActiveBossUuid") : null;
		this.hasFirstCleared = nbt.getBoolean("HasFirstCleared");
		this.hasPlayedInitialCutscene = nbt.getBoolean("HasPlayedInitialCutscene");
		try {
			this.fightState = FightState.valueOf(nbt.getString("FightState"));
		} catch (IllegalArgumentException ignored) {
			this.fightState = FightState.IDLE_INITIAL;
		}
		this.cutsceneTick = nbt.getInt("CutsceneTick");
		this.isFastCutscene = nbt.getBoolean("IsFastCutscene");
		this.reigniteCooldownTicks = nbt.getInt("ReigniteCooldown");
		this.emptyArenaTicks = nbt.getInt("EmptyArenaTicks");

		this.doorwayBlocks.clear();
		NbtList doors = nbt.getList("Doorways", NbtElement.COMPOUND_TYPE);
		for (int i = 0; i < doors.size(); i++) {
			NbtCompound d = doors.getCompound(i);
			this.doorwayBlocks.add(new BlockPos(d.getInt("X"), d.getInt("Y"), d.getInt("Z")));
		}
	}
}
