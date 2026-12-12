package com.yuqixiaodong.nailong.client.render;

import com.yuqixiaodong.nailong.Nailoong;
import com.yuqixiaodong.nailong.client.model.NaiWaModel;
import com.yuqixiaodong.nailong.entity.NaiWaEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;

public class NaiWaRenderer extends MobEntityRenderer<NaiWaEntity, NaiWaModel> {
	private static final Identifier TEXTURE_NORMAL = Nailoong.id("textures/entity/nai_wa.png");
	private static final Identifier TEXTURE_ANGRY = Nailoong.id("textures/entity/nai_wa_angry.png");
	private static final Identifier TEXTURE_LAUGH = Nailoong.id("textures/entity/nai_wa_laugh.png");

	public NaiWaRenderer(EntityRendererFactory.Context context) {
		super(context, new NaiWaModel(context.getPart(NaiWaModel.LAYER)), 0.62f);
	}

	@Override
	public Identifier getTexture(NaiWaEntity entity) {
		if (entity.isLaughing()) {
			return TEXTURE_LAUGH;
		}
		if (entity.isEnraged()) {
			return TEXTURE_ANGRY;
		}
		return TEXTURE_NORMAL;
	}
}
