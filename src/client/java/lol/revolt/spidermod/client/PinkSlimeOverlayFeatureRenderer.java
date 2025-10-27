package lol.revolt.spidermod.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.command.RenderCommandQueue;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.LoadedEntityModels;
import net.minecraft.client.render.entity.model.SlimeEntityModel;
import net.minecraft.client.render.entity.state.SlimeEntityRenderState;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class PinkSlimeOverlayFeatureRenderer extends FeatureRenderer<SpiderSlimeRenderState, SlimeEntityModel> {
    private static final Identifier PINK_OVERLAY = Identifier.of("spider-mod", "textures/entity/slime.png");
    private final SlimeEntityModel model;

    public PinkSlimeOverlayFeatureRenderer(FeatureRendererContext<SpiderSlimeRenderState, SlimeEntityModel> context, LoadedEntityModels loader) {
        super(context);
        this.model = new SlimeEntityModel(loader.getModelPart(EntityModelLayers.SLIME_OUTER));
    }

    @Override
    public void render(MatrixStack matrices, OrderedRenderCommandQueue commandQueue, int light, SpiderSlimeRenderState state, float limbAngle, float limbDistance) {
        boolean invisible = state.invisible;
        boolean outline = state.hasOutline();
        if (invisible && !outline) {
            return;
        }

        int overlay = LivingEntityRenderer.getOverlay(state, 0.0F);
        Identifier tex = resolveOverlayTexture();
        RenderLayer layer = outline ? RenderLayer.getOutline(tex) : RenderLayer.getEntityTranslucent(tex);

        RenderCommandQueue queue = commandQueue.getBatchingQueue(1);
        queue.submitModel(this.model, state, matrices, layer, light, overlay, -1, null, state.outlineColor, null);
    }

    private Identifier resolveOverlayTexture() {
        ResourceManager rm = MinecraftClient.getInstance().getResourceManager();
        Resource res = rm.getResource(PINK_OVERLAY).orElse(null);
        return res != null ? PINK_OVERLAY : Identifier.of("spider-mod", "textures/entity/slime/slime.png");
    }
}
