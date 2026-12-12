package com.yuqixiaodong.nailong.attachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

/**
 * 玩家「奶龙化」同化进度持久化状态。
 *
 * @param assimilationTicks 穿齐二阶奶龙宝石盔甲的累计刻数
 * @param curseStack        LIFO 有序负面效果 ID 栈
 * @param assimilatedDeath  是否正在进行同化处决死亡（用于在 COPY_FROM 区分重置或继承）
 * @param freezeTicks       三阶抗同化药剂提供的同化时间冻结剩余刻数
 */
public record AssimilationData(
	int assimilationTicks,
	List<Identifier> curseStack,
	boolean assimilatedDeath,
	int freezeTicks
) {
	private static final Identifier LEGACY_GLOWING_ID = Identifier.ofVanilla("glowing");

	public static final AssimilationData EMPTY = new AssimilationData(0, List.of(), false, 0);

	public static final Codec<AssimilationData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
		Codec.INT.optionalFieldOf("assimilation_ticks", 0).forGetter(AssimilationData::assimilationTicks),
		Identifier.CODEC.listOf().optionalFieldOf("curse_stack", List.of()).forGetter(AssimilationData::curseStack),
		Codec.BOOL.optionalFieldOf("assimilated_death", false).forGetter(AssimilationData::assimilatedDeath),
		Codec.INT.optionalFieldOf("freeze_ticks", 0).forGetter(AssimilationData::freezeTicks)
	).apply(instance, AssimilationData::new));

	public AssimilationData {
		assimilationTicks = Math.max(0, assimilationTicks);
		freezeTicks = Math.max(0, freezeTicks);
		curseStack = curseStack.stream()
			.filter(id -> !LEGACY_GLOWING_ID.equals(id))
			.toList();
	}

	public AssimilationData withTicks(int newTicks) {
		return new AssimilationData(newTicks, this.curseStack, this.assimilatedDeath, this.freezeTicks);
	}

	public AssimilationData withPushedCurse(Identifier effectId) {
		List<Identifier> next = new ArrayList<>(this.curseStack);
		next.add(effectId);
		return new AssimilationData(this.assimilationTicks, next, this.assimilatedDeath, this.freezeTicks);
	}

	public AssimilationData withReduced(int newTicks, List<Identifier> trimmedStack) {
		return new AssimilationData(newTicks, trimmedStack, false, this.freezeTicks);
	}

	public AssimilationData withAssimilatedDeath(boolean flag) {
		return new AssimilationData(this.assimilationTicks, this.curseStack, flag, this.freezeTicks);
	}

	public AssimilationData withFreezeTicks(int newFreezeTicks) {
		return new AssimilationData(this.assimilationTicks, this.curseStack, this.assimilatedDeath, newFreezeTicks);
	}
}
