package com.yuqixiaodong.nailong.client.render;

import com.yuqixiaodong.nailong.Nailoong;
import com.yuqixiaodong.nailong.client.model.NaiKidModel;
import com.yuqixiaodong.nailong.entity.NaiKidEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;

public class NaiKidRenderer extends MobEntityRenderer<NaiKidEntity, NaiKidModel> {
	private static final Identifier TEXTURE = Nailoong.id("textures/entity/nai_kid.png");

	public NaiKidRenderer(EntityRendererFactory.Context context) {
		super(context, new NaiKidModel(context.getPart(NaiKidModel.LAYER)), 0.42f);
	}

	@Override
	public Identifier getTexture(NaiKidEntity entity) {
		return TEXTURE;
	}
}
