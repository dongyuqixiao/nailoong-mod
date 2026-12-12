package com.yuqixiaodong.nailong.client.render;

import com.yuqixiaodong.nailong.Nailoong;
import com.yuqixiaodong.nailong.client.model.DounaiModel;
import com.yuqixiaodong.nailong.entity.DounaiEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;

public class DounaiRenderer extends MobEntityRenderer<DounaiEntity, DounaiModel> {
	private static final Identifier TEXTURE = Nailoong.id("textures/entity/dounai.png");

	public DounaiRenderer(EntityRendererFactory.Context context) {
		super(context, new DounaiModel(context.getPart(DounaiModel.LAYER)), 0.50f);
	}

	@Override
	public Identifier getTexture(DounaiEntity entity) {
		return TEXTURE;
	}
}
