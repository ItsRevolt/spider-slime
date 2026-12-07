package spidermod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.SlimeModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.Mob;

/** The translucent outer shell of the slime (vanilla SlimeOuterLayer behaviour). */
public class PinkSlimeOverlayFeatureRenderer extends RenderLayer<Mob, SlimeModel<Mob>> {
    private final SlimeModel<Mob> model;

    public PinkSlimeOverlayFeatureRenderer(RenderLayerParent<Mob, SlimeModel<Mob>> parent, EntityModelSet modelSet) {
        super(parent);
        this.model = new SlimeModel<>(modelSet.bakeLayer(ModelLayers.SLIME_OUTER));
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int light, Mob entity,
            float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        boolean outline = Minecraft.getInstance().shouldEntityAppearGlowing(entity) && entity.isInvisible();
        if (entity.isInvisible() && !outline) {
            return;
        }
        VertexConsumer consumer = bufferSource.getBuffer(outline
                ? RenderType.outline(SpiderSlimeRenderer.TEXTURE)
                : RenderType.entityTranslucent(SpiderSlimeRenderer.TEXTURE));
        this.getParentModel().copyPropertiesTo(this.model);
        this.model.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTicks);
        this.model.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        this.model.renderToBuffer(poseStack, consumer, light, LivingEntityRenderer.getOverlayCoords(entity, 0.0F),
                1.0F, 1.0F, 1.0F, 1.0F);
    }
}
