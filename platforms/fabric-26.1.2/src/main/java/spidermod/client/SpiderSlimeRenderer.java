package spidermod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.slime.SlimeModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.SlimeRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;
import spidermod.common.ModInfo;
import spidermod.common.SlimeScale;
import spidermod.common.SquishState;

public class SpiderSlimeRenderer<T extends Mob> extends MobRenderer<T, SlimeRenderState, SlimeModel> {
	static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, "textures/entity/slime/slime.png");

	/** Extra per-render data, keyed through the render state (set in extractRenderState). */
	public static final class State extends SlimeRenderState {
		public float slimeSize = 1.0F;
		public float squishFactor;
	}

	/** Last context the game gave us; used to build renderers for auto-detected spiders. */

	static EntityRendererProvider.Context lastContext;


	public SpiderSlimeRenderer(EntityRendererProvider.Context context) {
		super(context, new SlimeModel(context.bakeLayer(ModelLayers.SLIME)), 0.25F);
		lastContext = context;
		this.addLayer(new PinkSlimeOverlayFeatureRenderer(this, context.getModelSet()));
	}

	@Override
	public SlimeRenderState createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(T entity, SlimeRenderState state, float partialTick) {
		super.extractRenderState(entity, state, partialTick);
		State s = (State) state;
		s.slimeSize = SlimeScale.sizeFor(entity.getBbWidth());
		SquishState squish = SpiderSlimeClient.SQUISH.peek(entity.getId());
		s.squishFactor = squish == null ? 0.0F : squish.interpolated(partialTick);
	}

	@Override
	protected float getShadowRadius(SlimeRenderState state) {
		return SlimeScale.shadowRadius(((State) state).slimeSize);
	}

	@Override
	protected void scale(SlimeRenderState state, PoseStack poseStack) {
		State s = (State) state;
		poseStack.scale(0.999F, 0.999F, 0.999F);
		poseStack.translate(0.0F, 0.001F, 0.0F);
		float[] sc = SlimeScale.squishScale(s.squishFactor, s.slimeSize);
		poseStack.scale(sc[0], sc[1], sc[0]);
	}

	@Override
	public Identifier getTextureLocation(SlimeRenderState state) {
		return TEXTURE;
	}
}
