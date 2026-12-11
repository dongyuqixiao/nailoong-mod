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

	public static void registerModAttachments() {
		Nailoong.LOGGER.info("Registering Mod Attachments for " + Nailoong.MOD_ID);
	}
}
