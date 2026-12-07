package spidermod.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.EntityModelLoader;
import net.minecraft.client.render.entity.model.SlimeEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.mob.MobEntity;

/** The translucent outer shell of the slime (vanilla SlimeOverlayFeatureRenderer behaviour). */
public class PinkSlimeOverlayFeatureRenderer<T extends MobEntity> extends FeatureRenderer<T, SlimeEntityModel<T>> {
	private final SlimeEntityModel<T> model;

	public PinkSlimeOverlayFeatureRenderer(FeatureRendererContext<T, SlimeEntityModel<T>> context, EntityModelLoader loader) {
		super(context);
		this.model = new SlimeEntityModel<>(loader.getModelPart(EntityModelLayers.SLIME_OUTER));
	}

	@Override
	public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, T entity,
			float limbAngle, float limbDistance, float tickDelta, float animationProgress, float headYaw, float headPitch) {
		boolean outline = MinecraftClient.getInstance().hasOutline(entity) && entity.isInvisible();
		if (entity.isInvisible() && !outline) {
			return;
		}
		VertexConsumer consumer = outline
				? vertexConsumers.getBuffer(RenderLayer.getOutline(SpiderSlimeRenderer.TEXTURE))
				: vertexConsumers.getBuffer(RenderLayer.getEntityTranslucent(SpiderSlimeRenderer.TEXTURE));
		this.getContextModel().copyStateTo(this.model);
		this.model.animateModel(entity, limbAngle, limbDistance, tickDelta);
		this.model.setAngles(entity, limbAngle, limbDistance, animationProgress, headYaw, headPitch);
		this.model.render(matrices, consumer, light, LivingEntityRenderer.getOverlay(entity, 0.0F), -1);
	}
}
