package com.yuqixiaodong.nailong.entity;

/**
 * 奶蛙实体变体：复用同一套骨骼、互斥技能机与渲染管线，区分普通袭击奶蛙与地下遗迹专属守卫。
 */
public enum NaiWaVariant {
	NORMAL((byte) 0),
	FIT_NAI_WA((byte) 1),
	MUSCLE_WA_AXE((byte) 2),
	MUSCLE_WA_SWORD((byte) 3);

	private final byte id;

	NaiWaVariant(byte id) {
		this.id = id;
	}

	public byte getId() {
		return this.id;
	}

	public boolean isRuinGuard() {
		return this != NORMAL;
	}

	public boolean isMuscleWa() {
		return this == MUSCLE_WA_AXE || this == MUSCLE_WA_SWORD;
	}

	public static NaiWaVariant byId(int id) {
		for (NaiWaVariant variant : values()) {
			if (variant.id == id) {
				return variant;
			}
		}
		return NORMAL;
	}
}
