package com.yuqixiaodong.nailong.client.render;

import com.yuqixiaodong.nailong.Nailoong;
import com.yuqixiaodong.nailong.client.model.NaiDogEntityModel;
import com.yuqixiaodong.nailong.entity.NaiDogEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class NaiDogEntityRenderer extends MobEntityRenderer<NaiDogEntity, NaiDogEntityModel> {
	private static final Identifier TEXTURE = Nailoong.id("textures/entity/nai_dog.png");

	public NaiDogEntityRenderer(EntityRendererFactory.Context context) {
		super(context, new NaiDogEntityModel(context.getPart(NaiDogEntityModel.LAYER)), 0.45f);
	}

	@Override
	protected void scale(NaiDogEntity entity, MatrixStack matrices, float amount) {
		matrices.scale(0.85f, 0.85f, 0.85f);
	}

	@Override
	public Identifier getTexture(NaiDogEntity entity) {
		return TEXTURE;
	}
}
