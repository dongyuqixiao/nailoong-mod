package com.yuqixiaodong.nailong.block;

import net.minecraft.block.BlockState;
import net.minecraft.block.TransparentBlock;
import net.minecraft.util.math.Direction;

/**
 * 琥珀晶体屏障：开战瞬间由 Sigma 试炼祭坛动态铺满 Boss 房门洞的半透明不可破坏能量墙。
 */
public class AmberCrystalBarrierBlock extends TransparentBlock {
	public AmberCrystalBarrierBlock(Settings settings) {
		super(settings);
	}

	@Override
	protected boolean isSideInvisible(BlockState state, BlockState stateFrom, Direction direction) {
		return stateFrom.isOf(this) || super.isSideInvisible(state, stateFrom, direction);
	}
}
