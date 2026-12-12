package com.yuqixiaodong.nailong.entity;

import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public interface RaidParticipant {
	boolean isRaidMember();

	void setRaidMember(boolean raidMember);

	@Nullable
	UUID getRaidId();

	void setRaidId(@Nullable UUID raidId);
}
