package com.yuqixiaodong.nailong.boss;

/**
 * 模组全 Boss 通用阶位接口，供跨阶破宠公式与战斗阶段查询使用。
 */
public interface NailoongTierBoss {
	/**
	 * 返回 Boss 阶位（如猛奶-Sigma 为 1）。
	 */
	int getBossTier();

	/**
	 * 返回当前是否已进入二阶段。
	 */
	boolean isSecondPhase();

	/**
	 * 返回当前 Boss 战是否处于激活交战状态。
	 */
	boolean isBossFightActive();
}
