package com.yuqixiaodong.nailong.raid;

import com.yuqixiaodong.nailong.entity.DounaiEntity;
import com.yuqixiaodong.nailong.entity.ModEntities;
import com.yuqixiaodong.nailong.entity.RaidParticipant;
import com.yuqixiaodong.nailong.item.ModItems;
import com.yuqixiaodong.nailong.network.DounaiNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import com.yuqixiaodong.nailong.sound.ModSounds;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * One running Dounai raid. Pure server-side logic; held in memory by {@link DounaiRaidManager}.
 * Raid state is intentionally not persisted: on stop / reload the raid is safely settled
 * (entity flags live in entity NBT and are cleaned by the manager's load hook).
 */
public class DounaiRaid {
	public static final int TOTAL_WAVES = 3;
	/** {kids, frogs} per wave: 4+5+7 = 16 kids, 0+1+2 = 3 frogs. */
	private static final int[][] WAVES = {{4, 0}, {5, 1}, {7, 2}};
	public static final int REST_TICKS = 100;
	private static final int FIRST_WAVE_DELAY_TICKS = 60;
	public static final int MAX_TICKS = 18000;
	public static final double RANGE = 64.0;
	public static final int VICTORY_GAMBLE_COUNT = 2;

	public enum Result { RUNNING, VICTORY, DEFEAT, ABORTED }

	public final UUID id;
	public final UUID dounaiUuid;
	public final RegistryKey<World> dimension;
	private BlockPos center;
	private final BlockPos anchorPos;
	private boolean dounaiSurvived = true;
	private final Random random = Random.create();

	private int elapsed = 0;
	private int wave = 0; // 0 = before first wave
	private int restTicks = FIRST_WAVE_DELAY_TICKS;
	private boolean resting = true;
	private int waveTotal = 0;
	private int dounaiMissing = 0;
	private int noPlayerTicks = 0;
	private Result result = Result.RUNNING;

	private final Set<UUID> mobs = new LinkedHashSet<>();
	private final Map<UUID, Integer> missing = new HashMap<>();
	private final Set<UUID> participants = new HashSet<>();
	private final ServerBossBar bossBar = new ServerBossBar(
		Text.translatable("message.nailoong.raid.bossbar.start"),
		BossBar.Color.YELLOW,
		BossBar.Style.NOTCHED_10
	);

	public DounaiRaid(UUID id, DounaiEntity dounai, @Nullable ServerPlayerEntity trigger) {
		this.id = id;
		this.dounaiUuid = dounai.getUuid();
		this.dimension = dounai.getWorld().getRegistryKey();
		this.center = dounai.getBlockPos();
		this.anchorPos = dounai.getBlockPos();
		this.bossBar.setPercent(1.0f);
		if (trigger != null) {
			this.participants.add(trigger.getUuid());
		}
	}

	public boolean isDounaiSurvived() {
		return this.dounaiSurvived;
	}

	public BlockPos getAnchorPos() {
		return this.anchorPos;
	}

	private BlockPos spawnCenter(ServerWorld world) {
		return world.getEntity(this.dounaiUuid) instanceof DounaiEntity d && d.isAlive() ? d.getBlockPos() : this.anchorPos;
	}

	private void markDounaiDead(ServerWorld world) {
		if (!this.dounaiSurvived) {
			return;
		}
		this.dounaiSurvived = false;
		this.bossBar.setColor(BossBar.Color.RED);
		Text msg = Text.translatable("message.nailoong.raid.dounai_died").formatted(Formatting.RED);
		for (ServerPlayerEntity p : playersNear(world)) {
			p.sendMessage(msg, false);
			p.sendMessage(msg, true);
		}
		updateBossBar();
	}

	public boolean isRunning() {
		return this.result == Result.RUNNING;
	}

	public BlockPos getCenter() {
		return this.center;
	}

	public int getWave() {
		return this.wave;
	}

	public int getAliveCount() {
		return this.mobs.size();
	}

	public int getElapsed() {
		return this.elapsed;
	}

	public boolean isResting() {
		return this.resting;
	}

	public void start(ServerWorld world, DounaiEntity dounai) {
		dounai.setInActiveRaid(true, this.id);
		world.playSound(null, dounai.getX(), dounai.getY(), dounai.getZ(),
			ModSounds.DOUNAI_RAID_START, SoundCategory.NEUTRAL, 3.0f, 1.0f);
		Text msg = Text.translatable("message.nailoong.raid.start").formatted(Formatting.GOLD);
		for (ServerPlayerEntity p : playersNear(world)) {
			p.sendMessage(msg, false);
			p.sendMessage(msg, true);
			this.participants.add(p.getUuid());
		}
		syncBossBarPlayers(world);
		updateBossBar();
	}

	/** Called every server tick. */
	public void tick(ServerWorld world) {
		if (!isRunning()) {
			return;
		}
		this.elapsed++;
		if (this.elapsed >= MAX_TICKS) {
			finish(world, Result.DEFEAT, "message.nailoong.raid.timeout");
			return;
		}
		if (this.elapsed % 10 != 0) {
			return;
		}

		Entity e = world.getEntity(this.dounaiUuid);
		DounaiEntity dounai = e instanceof DounaiEntity d && d.isAlive() ? d : null;
		if (dounai == null) {
			// Dounai death never ends the raid; it only cancels the gamble reward.
			if (this.dounaiSurvived && (e != null || ++this.dounaiMissing > 20)) {
				markDounaiDead(world);
			}
		} else {
			this.dounaiMissing = 0;
			this.center = dounai.getBlockPos();
		}

		java.util.List<ServerPlayerEntity> near = playersNear(world);
		for (ServerPlayerEntity p : near) {
			this.participants.add(p.getUuid());
		}
		if (near.isEmpty()) {
			this.noPlayerTicks += 10;
			if (this.noPlayerTicks >= 1200) {
				finish(world, Result.ABORTED, "message.nailoong.raid.abandoned");
				return;
			}
		} else {
			this.noPlayerTicks = 0;
		}
		syncBossBarPlayers(world);
		pruneMobs(world);

		if (this.resting) {
			this.restTicks -= 10;
			if (this.restTicks <= 0) {
				if (this.wave >= TOTAL_WAVES) {
					finish(world, Result.VICTORY, null);
					return;
				}
				startNextWave(world);
			}
		} else {
			if (this.mobs.isEmpty()) {
				if (this.wave >= TOTAL_WAVES) {
					finish(world, Result.VICTORY, null);
					return;
				}
				this.resting = true;
				this.restTicks = REST_TICKS;
				Text rest = Text.translatable("message.nailoong.raid.rest", this.wave, 5).formatted(Formatting.GREEN);
				for (ServerPlayerEntity p : near) {
					p.sendMessage(rest, true);
				}
			} else if (this.mobs.size() <= 3) {
				pushStragglers(world, dounai, near);
			}
		}
		updateBossBar();
	}

	private void startNextWave(ServerWorld world) {
		this.wave++;
		this.resting = false;
		int[] cfg = WAVES[this.wave - 1];
		int spawned = 0;
		for (int i = 0; i < cfg[0]; i++) {
			if (spawnRaider(world, ModEntities.NAI_KID)) {
				spawned++;
			}
		}
		for (int i = 0; i < cfg[1]; i++) {
			if (spawnRaider(world, ModEntities.NAI_WA)) {
				spawned++;
			}
		}
		this.waveTotal = Math.max(1, spawned);
		Text msg = Text.translatable("message.nailoong.raid.wave_start", this.wave, TOTAL_WAVES).formatted(Formatting.RED);
		for (ServerPlayerEntity p : playersNear(world)) {
			p.sendMessage(msg, true);
			p.sendMessage(msg, false);
		}
		BlockPos hp = spawnCenter(world);
		world.playSound(null, hp.getX() + 0.5, hp.getY(), hp.getZ() + 0.5,
			SoundEvents.EVENT_RAID_HORN.value(), SoundCategory.HOSTILE, 2.0f, 1.0f);
	}

	private <T extends MobEntity> boolean spawnRaider(ServerWorld world, EntityType<T> type) {
		BlockPos pos = findSpawnPos(world);
		T mob = type.spawn(world, pos, SpawnReason.EVENT);
		if (mob == null) {
			return false;
		}
		if (mob instanceof RaidParticipant rp) {
			rp.setRaidMember(true);
			rp.setRaidId(this.id);
		}
		this.mobs.add(mob.getUuid());
		return true;
	}

	/** Ring sampling with progressively smaller radii; never fails. */
	private BlockPos findSpawnPos(ServerWorld world) {
		BlockPos c = spawnCenter(world);
		int[][] rings = {{12, 22, 40}, {10, 20, 20}, {6, 14, 30}};
		for (int[] ring : rings) {
			for (int i = 0; i < ring[2]; i++) {
				double ang = this.random.nextDouble() * Math.PI * 2;
				double r = ring[0] + this.random.nextDouble() * (ring[1] - ring[0]);
				int x = c.getX() + (int) Math.round(Math.cos(ang) * r);
				int z = c.getZ() + (int) Math.round(Math.sin(ang) * r);
				if (!world.isChunkLoaded(x >> 4, z >> 4)) {
					continue;
				}
				for (int dy = 6; dy >= -8; dy--) {
					BlockPos p = new BlockPos(x, c.getY() + dy, z);
					if (isSafe(world, p)) {
						return p;
					}
				}
			}
		}
		return c;
	}

	private static boolean isSafe(ServerWorld world, BlockPos feet) {
		if (!world.isInBuildLimit(feet)) {
			return false;
		}
		BlockState below = world.getBlockState(feet.down());
		if (!below.isSideSolidFullSquare(world, feet.down(), net.minecraft.util.math.Direction.UP)) {
			return false;
		}
		BlockState a = world.getBlockState(feet);
		BlockState b = world.getBlockState(feet.up());
		return a.getCollisionShape(world, feet).isEmpty() && b.getCollisionShape(world, feet.up()).isEmpty()
			&& a.getFluidState().isEmpty() && b.getFluidState().isEmpty();
	}

	/** Drop mobs that died or vanished from the wave set. */
	private void pruneMobs(ServerWorld world) {
		Iterator<UUID> it = this.mobs.iterator();
		while (it.hasNext()) {
			UUID u = it.next();
			Entity e = world.getEntity(u);
			if (e instanceof MobEntity m && m.isAlive() && !m.isRemoved()) {
				this.missing.remove(u);
				continue;
			}
			if (e != null) { // dead / removed but still resolvable
				it.remove();
				this.missing.remove(u);
				continue;
			}
			int n = this.missing.merge(u, 10, Integer::sum);
			if (n >= 200) { // 10s gone (dead, discarded or unloaded for long)
				it.remove();
				this.missing.remove(u);
			}
		}
	}

	/** Called by manager when a tracked raider dies. */
	public void onMobDeath(UUID mobUuid) {
		this.mobs.remove(mobUuid);
		this.missing.remove(mobUuid);
	}

	private void pushStragglers(ServerWorld world, @Nullable DounaiEntity dounai, java.util.List<ServerPlayerEntity> near) {
		if (this.elapsed % 40 != 0) {
			return;
		}
		for (UUID u : this.mobs) {
			if (world.getEntity(u) instanceof MobEntity m && m.isAlive()) {
				m.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 100, 0, false, false, false));
				if (m.getTarget() == null) {
					if (dounai != null) {
						if (m.squaredDistanceTo(dounai) > 36.0) {
							m.getNavigation().startMovingTo(dounai, 1.1);
						}
					} else {
						ServerPlayerEntity nearest = null;
						for (ServerPlayerEntity p : near) {
							if (nearest == null || m.squaredDistanceTo(p) < m.squaredDistanceTo(nearest)) {
								nearest = p;
							}
						}
						if (nearest != null) {
							m.getNavigation().startMovingTo(nearest, 1.1);
						} else {
							m.getNavigation().startMovingTo(this.anchorPos.getX() + 0.5, this.anchorPos.getY(), this.anchorPos.getZ() + 0.5, 1.1);
						}
					}
				}
			}
		}
	}

	private java.util.List<ServerPlayerEntity> playersNear(ServerWorld world) {
		return world.getPlayers(p -> p.isAlive() && !p.isSpectator()
			&& p.squaredDistanceTo(this.center.getX() + 0.5, this.center.getY(), this.center.getZ() + 0.5) <= RANGE * RANGE);
	}

	private void syncBossBarPlayers(ServerWorld world) {
		Set<ServerPlayerEntity> want = new HashSet<>(world.getPlayers(p -> !p.isSpectator()
			&& p.squaredDistanceTo(this.center.getX() + 0.5, this.center.getY(), this.center.getZ() + 0.5) <= RANGE * RANGE));
		for (ServerPlayerEntity p : new java.util.ArrayList<>(this.bossBar.getPlayers())) {
			if (!want.contains(p)) {
				this.bossBar.removePlayer(p);
				sendBgm(p, false);
			}
		}
		for (ServerPlayerEntity p : want) {
			if (!this.bossBar.getPlayers().contains(p)) {
				sendBgm(p, true);
			}
			this.bossBar.addPlayer(p);
		}
	}

	private void updateBossBar() {
		updateBossBarInner();
		if (!this.dounaiSurvived) {
			this.bossBar.setName(this.bossBar.getName().copy().append(Text.translatable("message.nailoong.raid.bossbar.no_reward")));
		}
	}

	private void updateBossBarInner() {
		if (this.resting) {
			int secs = Math.max(0, (this.restTicks + 19) / 20);
			if (this.wave >= TOTAL_WAVES) {
				this.bossBar.setName(Text.translatable("message.nailoong.raid.bossbar.finishing"));
			} else {
				this.bossBar.setName(Text.translatable("message.nailoong.raid.bossbar.rest", this.wave + 1, TOTAL_WAVES, secs));
			}
			int full = this.wave == 0 ? FIRST_WAVE_DELAY_TICKS : REST_TICKS;
			this.bossBar.setPercent(Math.max(0f, Math.min(1f, 1f - (float) this.restTicks / full)));
		} else {
			int left = this.mobs.size();
			this.bossBar.setName(Text.translatable("message.nailoong.raid.bossbar.wave", this.wave, TOTAL_WAVES, left));
			this.bossBar.setPercent(Math.max(0f, Math.min(1f, (float) left / this.waveTotal)));
		}
	}

	/** Public termination entry (also used by command / server stop). */
	public void finish(ServerWorld world, Result res, @Nullable String reasonKey) {
		if (!isRunning()) {
			return;
		}
		this.result = res;
		Entity e = world.getEntity(this.dounaiUuid);
		DounaiEntity dounai = e instanceof DounaiEntity d ? d : null;
		boolean win = res == Result.VICTORY && this.dounaiSurvived && dounai != null && dounai.isAlive();

		if (dounai != null) {
			dounai.setInActiveRaid(false, null);
			if (dounai.isAlive() && win) {
				dounai.setHealth(dounai.getMaxHealth());
			}
		}
		releaseMobs(world, dounai);

		MinecraftServer server = world.getServer();
		java.util.List<ServerPlayerEntity> near = playersNear(world);
		if (win) {
			double x = dounai.getX(), y = dounai.getBodyY(0.6), z = dounai.getZ();
			world.spawnParticles(ParticleTypes.TOTEM_OF_UNDYING, x, y, z, 60, 1.2, 0.8, 1.2, 0.4);
			world.spawnParticles(ParticleTypes.FIREWORK, x, y, z, 40, 1.5, 1.0, 1.5, 0.15);
			world.spawnParticles(ParticleTypes.HAPPY_VILLAGER, x, y, z, 30, 1.5, 1.0, 1.5, 0.1);
			world.playSound(null, x, y, z, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.NEUTRAL, 2.0f, 1.0f);
			Text victory = Text.translatable("message.nailoong.raid.victory", VICTORY_GAMBLE_COUNT).formatted(Formatting.GOLD);
			Set<UUID> rewarded = new HashSet<>();
			for (UUID pu : this.participants) {
				ServerPlayerEntity p = server.getPlayerManager().getPlayer(pu);
				if (p == null || !rewarded.add(pu)) {
					continue;
				}
				giveReward(p);
				p.sendMessage(victory, false);
				p.sendMessage(victory, true);
			}
		} else if (res == Result.VICTORY) {
			Text cleared = Text.translatable("message.nailoong.raid.cleared_no_reward").formatted(Formatting.YELLOW);
			for (ServerPlayerEntity p : near) {
				p.sendMessage(cleared, false);
				p.sendMessage(cleared, true);
			}
		} else {
			Text fail = Text.translatable(reasonKey != null ? reasonKey : "message.nailoong.raid.failed").formatted(Formatting.RED);
			if (res == Result.DEFEAT) {
				Text defeat = Text.translatable("message.nailoong.raid.defeat").formatted(Formatting.RED);
				for (ServerPlayerEntity p : near) {
					p.sendMessage(defeat, true);
				}
			}
			for (ServerPlayerEntity p : near) {
				p.sendMessage(fail, false);
			}
		}
		stopBgmForAll();
		this.bossBar.clearPlayers();
		this.bossBar.setVisible(false);
	}

	private static void sendBgm(ServerPlayerEntity p, boolean active) {
		try {
			ServerPlayNetworking.send(p, new DounaiNetworking.RaidBgmPayload(active));
		} catch (RuntimeException ignored) {
			// player may be mid-disconnect
		}
	}

	private void stopBgmForAll() {
		for (ServerPlayerEntity p : new java.util.ArrayList<>(this.bossBar.getPlayers())) {
			sendBgm(p, false);
		}
	}

	public void closeBossBar() {
		stopBgmForAll();
		this.bossBar.clearPlayers();
		this.bossBar.setVisible(false);
	}

	private void giveReward(ServerPlayerEntity player) {
		ItemStack stack = new ItemStack(ModItems.LETS_GAMBLE, VICTORY_GAMBLE_COUNT);
		player.getInventory().insertStack(stack);
		if (!stack.isEmpty()) {
			player.dropItem(stack, false);
		}
	}

	private void releaseMobs(ServerWorld world, @Nullable DounaiEntity dounai) {
		for (UUID u : this.mobs) {
			if (world.getEntity(u) instanceof MobEntity m) {
				releaseMob(m);
			}
		}
		this.mobs.clear();
		this.missing.clear();
		// also sweep stragglers tagged with this raid id near the center
		for (MobEntity m : world.getEntitiesByClass(MobEntity.class,
			new net.minecraft.util.math.Box(this.center).expand(RANGE),
			m -> m instanceof RaidParticipant rp && this.id.equals(rp.getRaidId()))) {
			releaseMob(m);
		}
	}

	public static void releaseMob(MobEntity m) {
		if (m instanceof RaidParticipant rp) {
			rp.setRaidMember(false);
			rp.setRaidId(null);
		}
		if (m.getTarget() instanceof DounaiEntity) {
			m.setTarget(null);
		}
		m.removeStatusEffect(StatusEffects.GLOWING);
	}

	public boolean ownsMob(UUID u) {
		return this.mobs.contains(u);
	}
}
