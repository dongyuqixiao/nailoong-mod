package com.yuqixiaodong.nailong.attachment;

import com.yuqixiaodong.nailong.Nailoong;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;

@SuppressWarnings("UnstableApiUsage")
public class ModAttachments {
	// 不使用 copyOnDeath()，由 ServerPlayerEvents.COPY_FROM 精确控制普通死亡保留与同化死亡重置
	public static final AttachmentType<AssimilationData> ASSIMILATION_DATA = AttachmentRegistry.create(
		Nailoong.id("assimilation_data"),
		builder -> builder
			.persistent(AssimilationData.CODEC)
			.initializer(() -> AssimilationData.EMPTY)
	);

	// 由 SportDogProteinManager 在 COPY_FROM 与 AFTER_RESPAWN 精确控制返还守恒
	public static final AttachmentType<SportDogProteinData> SPORT_DOG_PROTEIN_DATA = AttachmentRegistry.create(
		Nailoong.id("sport_dog_protein_data"),
		builder -> builder
			.persistent(SportDogProteinData.CODEC)
			.initializer(() -> SportDogProteinData.EMPTY)
	);

	// 由 AccessoryManager 与 PlayerEntityMixin 精确控制死亡掉落与 keepInventory 保留
	public static final AttachmentType<AccessoryData> ACCESSORY_DATA = AttachmentRegistry.create(
		Nailoong.id("accessory_data"),
		builder -> builder
			.persistent(AccessoryData.CODEC)
			.initializer(() -> AccessoryData.EMPTY)
	);

	// 玩家跨 Boss 首杀进度记录（死亡保留）
	public static final AttachmentType<BossProgressData> BOSS_PROGRESS_DATA = AttachmentRegistry.create(
		Nailoong.id("boss_progress_data"),
		builder -> builder
			.persistent(BossProgressData.CODEC)
			.initializer(() -> BossProgressData.EMPTY)
	);

	public static void registerModAttachments() {
		Nailoong.LOGGER.info("Registering Mod Attachments for " + Nailoong.MOD_ID);
	}
}
