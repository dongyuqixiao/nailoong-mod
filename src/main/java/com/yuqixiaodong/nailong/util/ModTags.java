package com.yuqixiaodong.nailong.util;

import com.yuqixiaodong.nailong.Nailoong;
import net.minecraft.block.Block;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;

public class ModTags {
	public static class Blocks {
		public static final TagKey<Block> INCORRECT_FOR_NAILOONG_EGG_TOOL = createTag("incorrect_for_nailoong_egg_tool");
		public static final TagKey<Block> INCORRECT_FOR_NAILOONG_GEM_TOOL = createTag("incorrect_for_nailoong_gem_tool");
		public static final TagKey<Block> NEEDS_NAILOONG_EGG_TOOL = createTag("needs_nailoong_egg_tool");

		private static TagKey<Block> createTag(String name) {
			return TagKey.of(RegistryKeys.BLOCK, Nailoong.id(name));
		}
	}
}
