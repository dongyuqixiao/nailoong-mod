package com.yuqixiaodong.nailong.raid;

import com.yuqixiaodong.nailong.entity.DounaiEntity;
import com.yuqixiaodong.nailong.entity.NaiDogEntity;
import com.yuqixiaodong.nailong.entity.NaiDogTaunt;
import com.yuqixiaodong.nailong.entity.RaidParticipant;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;

import java.util.EnumSet;

/**
 * Priority-1 raid aggro hub. While the raid's Dounai is alive:
 * 1) taunt: a player who hit this mob within 9s (and within 18 blocks) is targeted;
 * 2) body-block: a player within 7.5 blocks (hysteresis 11) is targeted;
 * 3) otherwise swarm the Dounai, ignoring line of sight.
 * When the Dounai is dead the goal never starts and normal player hunting resumes.
 */
public class RaidTargetDounaiGoal<T extends MobEntity & RaidParticipant> extends Goal {
	private static final int TAUNT_TICKS = 180;
	private static final double TAUNT_RANGE = 18.0;
	private static final double BLOCK_RANGE = 7.5;
	private static final double BLOCK_RELEASE_RANGE = 11.0;

	private final T mob;
	private DounaiEntity dounai;

	public RaidTargetDounaiGoal(T mob) {
		this.mob = mob;
		this.setControls(EnumSet.of(Control.TARGET));
	}

	private static boolean valid(PlayerEntity p) {
		return p != null && p.isAlive() && !p.isCreative() && !p.isSpectator();
	}

	private DounaiEntity findDounai() {
		if (!this.mob.isRaidMember() || !(this.mob.getWorld() instanceof ServerWorld world)) {
			return null;
		}
		return DounaiRaidManager.getRaidDounai(world, this.mob.getRaidId());
	}

	private LivingEntity chooseTarget() {
		// A living Nai Dog's taunt (5s) overrides everything else, including the Dounai swarm.
		NaiDogEntity taunter = NaiDogTaunt.getTauntingDog(this.mob);
		if (taunter != null) {
			return taunter;
		}
		LivingEntity attacker = this.mob.getAttacker();
		if (attacker instanceof PlayerEntity p && valid(p)
			&& this.mob.age - this.mob.getLastAttackedTime() <= TAUNT_TICKS
			&& this.mob.squaredDistanceTo(p) <= TAUNT_RANGE * TAUNT_RANGE) {
			return p;
		}
		LivingEntity current = this.mob.getTarget();
		double r = current instanceof PlayerEntity cp && valid(cp) ? BLOCK_RELEASE_RANGE : BLOCK_RANGE;
		PlayerEntity best = null;
		for (PlayerEntity p : this.mob.getWorld().getEntitiesByClass(
			PlayerEntity.class, this.mob.getBoundingBox().expand(r), GoalPlayerFilter.INSTANCE)) {
			if (this.mob.squaredDistanceTo(p) <= r * r
				&& (best == null || this.mob.squaredDistanceTo(p) < this.mob.squaredDistanceTo(best))) {
				best = p;
			}
		}
		if (best != null) {
			return best;
		}
		return this.dounai;
	}

	@Override
	public boolean canStart() {
		this.dounai = findDounai();
		return this.dounai != null;
	}

	@Override
	public boolean shouldContinue() {
		this.dounai = findDounai();
		return this.dounai != null;
	}

	@Override
	public boolean shouldRunEveryTick() {
		return true;
	}

	@Override
	public void start() {
		apply();
	}

	@Override
	public void tick() {
		if (this.mob.age % 5 == 0) {
			apply();
		}
	}

	private void apply() {
		LivingEntity wanted = chooseTarget();
		if (wanted != null && this.mob.getTarget() != wanted) {
			this.mob.setTarget(wanted);
		}
	}

	@Override
	public void stop() {
		this.dounai = null;
	}

	private enum GoalPlayerFilter implements java.util.function.Predicate<PlayerEntity> {
		INSTANCE;

		@Override
		public boolean test(PlayerEntity p) {
			return valid(p);
		}
	}
}
