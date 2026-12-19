package com.yuqixiaodong.nailong.client.render;

import com.yuqixiaodong.nailong.Nailoong;
import com.yuqixiaodong.nailong.client.model.SigmaBossModel;
import com.yuqixiaodong.nailong.entity.SigmaBossEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;

public class SigmaBossRenderer extends MobEntityRenderer<SigmaBossEntity, SigmaBossModel> {
	private static final Identifier TEXTURE = Nailoong.id("textures/entity/sigma_boss.png");

	public SigmaBossRenderer(EntityRendererFactory.Context context) {
		super(context, new SigmaBossModel(context.getPart(SigmaBossModel.LAYER)), 1.05f);
		this.addFeature(new SigmaBossCrystalFeatureRenderer(this));
	}

	@Override
	public Identifier getTexture(SigmaBossEntity entity) {
		return TEXTURE;
	}
}
