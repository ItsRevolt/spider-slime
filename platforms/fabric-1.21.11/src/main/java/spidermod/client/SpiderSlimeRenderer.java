package spidermod.client;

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

public class SpiderSlimeRenderer<T extends MobEntity>
		extends MobEntityRenderer<T, SpiderSlimeRenderState, SlimeEntityModel> {
	static final Identifier TEXTURE = Identifier.of(ModInfo.MOD_ID, "textures/entity/slime/slime.png");

	/** Last context the game gave us; used to build renderers for auto-detected spiders. */

	static EntityRendererFactory.Context lastContext;


	public SpiderSlimeRenderer(EntityRendererFactory.Context context) {
		super(context, new SlimeEntityModel(context.getPart(EntityModelLayers.SLIME)), 0.25F);
		lastContext = context;
		this.addFeature(new PinkSlimeOverlayFeatureRenderer(this, context.getEntityModels()));
	}

	@Override
	public SpiderSlimeRenderState createRenderState() {
		return new SpiderSlimeRenderState();
	}

	@Override
	public void updateRenderState(T entity, SpiderSlimeRenderState state, float tickDelta) {
		super.updateRenderState(entity, state, tickDelta);
		state.slimeSize = SlimeScale.sizeFor(entity.getWidth());
		SquishState squish = SpiderSlimeClient.SQUISH.peek(entity.getId());
		state.squishFactor = squish == null ? 0.0F : squish.interpolated(tickDelta);
	}

	@Override
	protected float getShadowRadius(SpiderSlimeRenderState state) {
		return SlimeScale.shadowRadius(state.slimeSize);
	}

	@Override
	protected void scale(SpiderSlimeRenderState state, MatrixStack matrices) {
		matrices.scale(0.999F, 0.999F, 0.999F);
		matrices.translate(0.0F, 0.001F, 0.0F);
		float[] s = SlimeScale.squishScale(state.squishFactor, state.slimeSize);
		matrices.scale(s[0], s[1], s[0]);
	}

	@Override
	public Identifier getTexture(SpiderSlimeRenderState state) {
		return TEXTURE;
	}
}
