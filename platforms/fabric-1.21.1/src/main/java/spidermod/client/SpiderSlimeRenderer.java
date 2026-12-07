package spidermod.client;

import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.SlimeEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.Identifier;
import spidermod.common.ModInfo;
import spidermod.common.SlimeScale;
import spidermod.common.SquishState;

public class SpiderSlimeRenderer<T extends MobEntity> extends MobEntityRenderer<T, SlimeEntityModel<T>> {
	static final Identifier TEXTURE = Identifier.of(ModInfo.MOD_ID, "textures/entity/slime/slime.png");

	/** Last context the game gave us; used to build renderers for auto-detected spiders. */

	static EntityRendererFactory.Context lastContext;


	public SpiderSlimeRenderer(EntityRendererFactory.Context context) {
		super(context, new SlimeEntityModel<>(context.getPart(EntityModelLayers.SLIME)), 0.25F);
		lastContext = context;
		this.addFeature(new PinkSlimeOverlayFeatureRenderer<>(this, context.getModelLoader()));
	}

	@Override
	public void render(T entity, float yaw, float tickDelta, MatrixStack matrices,
			VertexConsumerProvider vertexConsumers, int light) {
		this.shadowRadius = SlimeScale.shadowRadius(SlimeScale.sizeFor(entity.getWidth()));
		super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
	}

	@Override
	protected void scale(T entity, MatrixStack matrices, float tickDelta) {
		matrices.scale(0.999F, 0.999F, 0.999F);
		matrices.translate(0.0F, 0.001F, 0.0F);
		float size = SlimeScale.sizeFor(entity.getWidth());
		SquishState squish = SpiderSlimeClient.SQUISH.peek(entity.getId());
		float[] s = SlimeScale.squishScale(squish == null ? 0.0F : squish.interpolated(tickDelta), size);
		matrices.scale(s[0], s[1], s[0]);
	}

	@Override
	public Identifier getTexture(T entity) {
		return TEXTURE;
	}
}
