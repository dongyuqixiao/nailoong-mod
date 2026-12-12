package com.yuqixiaodong.nailong.screen;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;

/**
 * Initial opening payload sent when opening Dounai's trade screen.
 */
public record DounaiScreenData(int entityId, int level, int xp, int freeMask) {
	public static final PacketCodec<RegistryByteBuf, DounaiScreenData> CODEC = PacketCodec.tuple(
		PacketCodecs.VAR_INT, DounaiScreenData::entityId,
		PacketCodecs.VAR_INT, DounaiScreenData::level,
		PacketCodecs.VAR_INT, DounaiScreenData::xp,
		PacketCodecs.VAR_INT, DounaiScreenData::freeMask,
		DounaiScreenData::new
	);
}
