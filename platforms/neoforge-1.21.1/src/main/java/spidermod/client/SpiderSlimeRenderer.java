package spidermod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.SlimeModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import spidermod.common.ModInfo;
import spidermod.common.SlimeScale;
import spidermod.common.SquishState;

public class SpiderSlimeRenderer extends MobRenderer<Mob, SlimeModel<Mob>> {
    static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(ModInfo.MOD_ID, "textures/entity/slime/slime.png");

    /** Last context the game gave us; used to build renderers for auto-detected spiders. */

    static EntityRendererProvider.Context lastContext;


    public SpiderSlimeRenderer(EntityRendererProvider.Context context) {
        super(context, new SlimeModel<>(context.bakeLayer(ModelLayers.SLIME)), 0.25F);
        lastContext = context;
        this.addLayer(new PinkSlimeOverlayFeatureRenderer(this, context.getModelSet()));
    }

    @Override
    public void render(Mob entity, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int light) {
        this.shadowRadius = SlimeScale.shadowRadius(SlimeScale.sizeFor(entity.getBbWidth()));
        super.render(entity, yaw, partialTicks, poseStack, buffer, light);
    }

    @Override
    protected void scale(Mob entity, PoseStack poseStack, float partialTicks) {
        poseStack.scale(0.999F, 0.999F, 0.999F);
        poseStack.translate(0.0F, 0.001F, 0.0F);
        float size = SlimeScale.sizeFor(entity.getBbWidth());
        SquishState squish = SpiderSlimeClient.SQUISH.peek(entity.getId());
        float[] s = SlimeScale.squishScale(squish == null ? 0.0F : squish.interpolated(partialTicks), size);
        poseStack.scale(s[0], s[1], s[0]);
    }

    @Override
    public ResourceLocation getTextureLocation(Mob entity) {
        return TEXTURE;
    }
}
