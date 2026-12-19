package com.yuqixiaodong.nailong.attachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;

/**
 * 玩家跨 Boss 首杀记录（持久化，死亡保留）。
 */
@SuppressWarnings("UnstableApiUsage")
public record BossProgressData(boolean hasKilledSigmaBoss) {
	public static final BossProgressData EMPTY = new BossProgressData(false);

	public static final Codec<BossProgressData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
		Codec.BOOL.optionalFieldOf("has_killed_sigma_boss", false)
			.forGetter(BossProgressData::hasKilledSigmaBoss)
	).apply(instance, BossProgressData::new));

	public BossProgressData withKilledSigmaBoss(boolean killed) {
		return new BossProgressData(killed);
	}

	public static void register() {
		ServerPlayerEvents.COPY_FROM.register((oldPlayer, newPlayer, alive) -> {
			BossProgressData oldData = oldPlayer.getAttachedOrCreate(ModAttachments.BOSS_PROGRESS_DATA);
			newPlayer.setAttached(ModAttachments.BOSS_PROGRESS_DATA, oldData);
		});
	}
}
