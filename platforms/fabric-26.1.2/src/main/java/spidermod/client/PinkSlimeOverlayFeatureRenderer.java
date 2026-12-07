package spidermod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.slime.SlimeModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.SlimeRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

public class PinkSlimeOverlayFeatureRenderer extends RenderLayer<SlimeRenderState, SlimeModel> {
	private final SlimeModel model;

	public PinkSlimeOverlayFeatureRenderer(RenderLayerParent<SlimeRenderState, SlimeModel> context,
			EntityModelSet loader) {
		super(context);
		this.model = new SlimeModel(loader.bakeLayer(ModelLayers.SLIME_OUTER));
	}

	@Override
	public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int light,
			SlimeRenderState state, float limbAngle, float limbDistance) {
		if (state.isInvisible && !state.appearsGlowing()) {
			return;
		}

		int overlay = LivingEntityRenderer.getOverlayCoords(state, 0.0F);
		var renderType = state.appearsGlowing()
			? RenderTypes.outline(SpiderSlimeRenderer.TEXTURE)
			: RenderTypes.entityTranslucent(SpiderSlimeRenderer.TEXTURE);

		submitNodeCollector.order(1).submitModel(
			this.model, state, poseStack, renderType, light, overlay, state.outlineColor, null
		);
	}
}
