package com.yuqixiaodong.nailong.effect;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

/**
 * 威压硬直效果：锁定非玩家实体的水平移动与寻路，玩家由服务端和客户端事件双端锁控。
 */
public class SigmaStunStatusEffect extends StatusEffect {
	public SigmaStunStatusEffect(StatusEffectCategory category, int color) {
		super(category, color);
	}

	@Override
	public boolean canApplyUpdateEffect(int duration, int amplifier) {
		return true;
	}

	@Override
	public boolean applyUpdateEffect(LivingEntity entity, int amplifier) {
		if (!entity.getWorld().isClient && !(entity instanceof PlayerEntity)) {
			if (entity instanceof MobEntity mob) {
				mob.getNavigation().stop();
			}
			Vec3d velocity = entity.getVelocity();
			entity.setVelocity(0.0, Math.min(velocity.y, 0.0), 0.0);
			entity.velocityModified = true;
			entity.clearActiveItem();
		}
		return true;
	}
}
