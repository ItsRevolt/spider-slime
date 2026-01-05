package lol.revolt.spidermod.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.SlimeEntityModel;
import net.minecraft.client.render.entity.state.SlimeEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.mob.SpiderEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class SpiderSlimeRenderer extends MobEntityRenderer<SpiderEntity, SpiderSlimeRenderState, SlimeEntityModel> {
	private static final Identifier SLIME_TEXTURE = Identifier.of("spider-mod", "textures/entity/slime/slime.png");
	private static final float DEFAULT_SHADOW_RADIUS = 0.5F;
	private static final float BASE_SLIME_WIDTH = 0.6F;

	public SpiderSlimeRenderer(EntityRendererFactory.Context context) {
		super(context, new SlimeEntityModel(context.getPart(EntityModelLayers.SLIME)), DEFAULT_SHADOW_RADIUS);
		this.addFeature(new PinkSlimeOverlayFeatureRenderer(this, context.getEntityModels()));
	}

	@Override
	public SpiderSlimeRenderState createRenderState() {
		return new SpiderSlimeRenderState();
	}

	@Override
	public void updateRenderState(SpiderEntity spider, SpiderSlimeRenderState state, float tickDelta) {
		super.updateRenderState(spider, state, tickDelta);
		float animationSpeed = spider.limbAnimator.getSpeed();
		state.stretch = MathHelper.clamp(animationSpeed * 0.2F, -0.25F, 0.25F);
		state.size = 1;
		state.scale = computeScale(spider);
		state.hasOutline = net.minecraft.client.MinecraftClient.getInstance().hasOutline(spider);
		// state.outlineColor = ... (if needed, otherwise default)
	}

	@Override
	protected float getShadowRadius(SpiderSlimeRenderState state) {
		return DEFAULT_SHADOW_RADIUS;
	}

	@Override
	protected void scale(SpiderSlimeRenderState state, MatrixStack matrices) {
		matrices.scale(0.999F, 0.999F, 0.999F);
		matrices.translate(0.0F, 0.001F, 0.0F);

		float size = state.scale;
		float stretch = state.stretch / (size * 0.5F + 1.0F);
		float inverse = 1.0F / (stretch + 1.0F);
		matrices.scale(inverse * size, 1.0F / inverse * size, inverse * size);
	}

	@Override
	public Identifier getTexture(SpiderSlimeRenderState state) {
		return SLIME_TEXTURE;
	}

	private float computeScale(SpiderEntity spider) {
		float width = spider.getWidth();
		float scale = width / BASE_SLIME_WIDTH;
		return MathHelper.clamp(scale, 1.2F, 2.5F);
	}
}
