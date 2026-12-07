package spidermod.client;

import net.minecraft.client.model.ModelSlime;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.entity.EntityLiving;

/** The translucent outer shell of the slime (vanilla LayerSlimeGel behaviour). */
public class PinkSlimeOverlayLayer implements LayerRenderer<EntityLiving> {
    private final SpiderSlimeRenderer renderer;
    private final ModelSlime model = new ModelSlime(0);

    public PinkSlimeOverlayLayer(SpiderSlimeRenderer renderer) {
        this.renderer = renderer;
    }

    @Override
    public void doRenderLayer(EntityLiving entity, float limbSwing, float limbSwingAmount, float partialTicks,
            float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        if (entity.isInvisible()) {
            return;
        }
        this.renderer.bindTexture(SpiderSlimeRenderer.TEXTURE);
        GlStateManager.enableNormalize();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        this.model.setModelAttributes(this.renderer.getMainModel());
        this.model.render(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
        GlStateManager.disableBlend();
        GlStateManager.disableNormalize();
    }

    @Override
    public boolean shouldCombineTextures() {
        return true;
    }
}
