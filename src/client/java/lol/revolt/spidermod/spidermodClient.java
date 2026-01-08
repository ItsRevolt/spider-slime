package lol.revolt.spidermod;

import lol.revolt.spidermod.client.SpiderSlimeRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.entity.EntityType;

@Environment(EnvType.CLIENT)
public class spidermodClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(EntityType.SPIDER, SpiderSlimeRenderer::new);
        EntityRendererRegistry.register(EntityType.CAVE_SPIDER, SpiderSlimeRenderer::new);
    }
}
