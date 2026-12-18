package com.yuqixiaodong.nailong.attachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * 玩家偷吃「运动犬蛋白粉」彩蛋的持久化状态，防小退/死亡逃课或刷物品。
 *
 * @param pendingSportDogProteinReturn 复活后是否需要严格返还 1 罐运动犬蛋白粉
 * @param sportDogProteinDeathTicks    距离爆体处决的剩余刻数（0 表示未在计时）
 */
public record SportDogProteinData(
	boolean pendingSportDogProteinReturn,
	int sportDogProteinDeathTicks
) {
	public static final SportDogProteinData EMPTY = new SportDogProteinData(false, 0);

	public static final Codec<SportDogProteinData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
		Codec.BOOL.optionalFieldOf("pending_sport_dog_protein_return", false)
			.forGetter(SportDogProteinData::pendingSportDogProteinReturn),
		Codec.INT.optionalFieldOf("sport_dog_protein_death_ticks", 0)
			.forGetter(SportDogProteinData::sportDogProteinDeathTicks)
	).apply(instance, SportDogProteinData::new));

	public SportDogProteinData {
		sportDogProteinDeathTicks = Math.max(0, sportDogProteinDeathTicks);
	}

	public SportDogProteinData withDeathTicks(int newTicks) {
		return new SportDogProteinData(this.pendingSportDogProteinReturn, newTicks);
	}
}
