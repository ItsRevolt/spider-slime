package spidermod.client;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.LoadedEntityModels;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.SlimeEntityModel;
import net.minecraft.client.util.math.MatrixStack;

/** The translucent outer shell of the slime (vanilla SlimeOverlayFeatureRenderer behaviour). */
public class PinkSlimeOverlayFeatureRenderer extends FeatureRenderer<SpiderSlimeRenderState, SlimeEntityModel> {
	private final SlimeEntityModel model;

	public PinkSlimeOverlayFeatureRenderer(FeatureRendererContext<SpiderSlimeRenderState, SlimeEntityModel> context,
			LoadedEntityModels loader) {
		super(context);
		this.model = new SlimeEntityModel(loader.getModelPart(EntityModelLayers.SLIME_OUTER));
	}

	@Override
	public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light,
			SpiderSlimeRenderState state, float limbAngle, float limbDistance) {
		boolean outline = state.hasOutline;
		if (state.invisible && !outline) {
			return;
		}
		VertexConsumer consumer = outline
				? vertexConsumers.getBuffer(RenderLayer.getOutline(SpiderSlimeRenderer.TEXTURE))
				: vertexConsumers.getBuffer(RenderLayer.getEntityTranslucent(SpiderSlimeRenderer.TEXTURE));
		this.model.setAngles(state);
		this.model.render(matrices, consumer, light, LivingEntityRenderer.getOverlay(state, 0.0F));
	}
}
