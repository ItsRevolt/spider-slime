package lol.revolt.spidermod.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.LoadedEntityModels;
import net.minecraft.client.render.entity.model.SlimeEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

/**
 * Renders the translucent outer layer of the pink slime,
 * mimicking the vanilla SlimeOverlayFeatureRenderer behavior.
 */
@Environment(EnvType.CLIENT)
public class PinkSlimeOverlayFeatureRenderer extends FeatureRenderer<SpiderSlimeRenderState, SlimeEntityModel> {
    // Pink slime texture - should have alpha channel for translucency like vanilla
    // slime
    private static final Identifier TEXTURE = Identifier.of("spider-mod", "textures/entity/slime/slime.png");
    private final SlimeEntityModel model;

    public PinkSlimeOverlayFeatureRenderer(FeatureRendererContext<SpiderSlimeRenderState, SlimeEntityModel> context,
            LoadedEntityModels loader) {
        super(context);
        // Use SLIME_OUTER model layer for the translucent outer shell
        this.model = new SlimeEntityModel(loader.getModelPart(EntityModelLayers.SLIME_OUTER));
    }

    @Override
    public void render(MatrixStack matrices, OrderedRenderCommandQueue queue, int light,
            SpiderSlimeRenderState state, float limbAngle, float limbDistance) {
        boolean invisible = state.invisible;
        boolean hasOutline = state.hasOutline;

        // Skip rendering if invisible and no outline needed
        if (invisible && !hasOutline) {
            return;
        }

        int overlay = LivingEntityRenderer.getOverlay(state, 0.0F);

        // Get the appropriate render layer - outline for outline mode, translucent
        // otherwise
        // This mimics vanilla SlimeOverlayFeatureRenderer behavior
        RenderLayer renderLayer;
        int color;

        if (hasOutline) {
            // Use outline rendering with no culling
            renderLayer = RenderLayers.outlineNoCull(TEXTURE);
            color = state.outlineColor;
        } else {
            // Use translucent entity rendering for the see-through outer layer
            renderLayer = RenderLayers.entityTranslucent(TEXTURE);
            color = -1; // White/default color (0xFFFFFFFF)
        }

        // Submit the model to the render queue using the batching system
        // This is how vanilla renders the translucent outer slime layer
        queue.getBatchingQueue(overlay).submitModel(
                this.model,
                null, // No crumbling overlay
                matrices,
                renderLayer,
                light,
                overlay,
                color,
                null, // No sprite
                0, // Queue order
                null // No crumbling overlay command
        );
    }
}
