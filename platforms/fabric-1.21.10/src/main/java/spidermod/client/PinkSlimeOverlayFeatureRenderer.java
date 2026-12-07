package spidermod.client;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.LoadedEntityModels;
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
	public void render(MatrixStack matrices, OrderedRenderCommandQueue queue, int light,
			SpiderSlimeRenderState state, float limbAngle, float limbDistance) {
		boolean outline = state.hasOutline();
		if (state.invisible && !outline) {
			return;
		}
		int overlay = LivingEntityRenderer.getOverlay(state, 0.0F);
		RenderLayer layer = outline
				? RenderLayer.getOutline(SpiderSlimeRenderer.TEXTURE)
				: RenderLayer.getEntityTranslucent(SpiderSlimeRenderer.TEXTURE);
		queue.getBatchingQueue(1).submitModel(this.model, state, matrices, layer, light, overlay, -1, null,
				state.outlineColor, null);
	}
}
