package spidermod.client;

import net.minecraft.client.model.ModelSlime;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.ResourceLocation;
import spidermod.common.ModInfo;
import spidermod.common.SlimeScale;
import spidermod.common.SquishState;

public class SpiderSlimeRenderer extends RenderLiving<EntityLiving> {
    static final ResourceLocation TEXTURE = new ResourceLocation(ModInfo.MOD_ID, "textures/entity/slime/slime.png");

    public SpiderSlimeRenderer(RenderManager manager) {
        super(manager, new ModelSlime(16), 0.25F);
        this.addLayer(new PinkSlimeOverlayLayer(this));
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityLiving entity) {
        return TEXTURE;
    }

    @Override
    protected void preRenderCallback(EntityLiving entity, float partialTicks) {
        float size = SlimeScale.sizeFor(entity.width);
        this.shadowSize = SlimeScale.shadowRadius(size);
        GlStateManager.scale(0.999F, 0.999F, 0.999F);
        GlStateManager.translate(0.0F, 0.001F, 0.0F);
        SquishState squish = SpiderSlimeClient.SQUISH.peek(entity.getEntityId());
        float[] s = SlimeScale.squishScale(squish == null ? 0.0F : squish.interpolated(partialTicks), size);
        GlStateManager.scale(s[0], s[1], s[0]);
    }
}
