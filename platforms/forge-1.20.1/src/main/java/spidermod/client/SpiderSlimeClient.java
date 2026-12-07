package spidermod.client;

import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.registries.ForgeRegistries;
import spidermod.common.HeartParticles;
import spidermod.common.ModInfo;
import spidermod.common.RendererMap;
import spidermod.common.SlimeEffects;
import spidermod.common.SlimeScale;
import spidermod.common.SpiderSlimeConfig;
import spidermod.common.SquishState;
import spidermod.common.SquishTracker;

import net.minecraft.world.entity.monster.Spider;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import java.util.logging.Logger;

/** Client-only mod entry. Mod-bus and Forge-bus handlers are registered via the annotations below. */
@Mod(ModInfo.MOD_ID)
public class SpiderSlimeClient {
    private static final Logger LOG = Logger.getLogger(ModInfo.MOD_ID);
    public static final SquishTracker SQUISH = new SquishTracker();
    static SpiderSlimeConfig config = SpiderSlimeConfig.load(SpiderSlimeConfig.fileIn(FMLPaths.CONFIGDIR.get()));
    private static final Set<EntityType<?>> REPLACED = new HashSet<>();
    private static final Random RNG = new Random();

    /** Entity types already looked at (decided once per type). */
    private static final Set<EntityType<?>> EXAMINED = new HashSet<>();

    /**
     * Runs as an entity enters the client world, i.e. before it can ever be drawn, so there is no frame
     * with the original model. Handles auto-detected spider subclasses, and extraSpiders whose mod
     * registered after this one.
     */
    @SuppressWarnings("unchecked")
    private static void onEntityLoad(Entity entity) {
        EntityType<?> type = entity.getType();
        if (!(entity instanceof Mob) || SpiderSlimeRenderer.lastContext == null || !EXAMINED.add(type)) return;
        boolean wanted = REPLACED.contains(type)
                || config.extraSpiders.contains(String.valueOf(BuiltInRegistries.ENTITY_TYPE.getKey(type)))
                || (config.autoDetectSpiders && entity instanceof Spider);
        if (!wanted) return;
        // 1) swap the live renderer now
        RendererMap map = RendererMap.find(Minecraft.getInstance().getEntityRenderDispatcher(), EntityType.class);
        if (map == null || !map.put(type, new SpiderSlimeRenderer(SpiderSlimeRenderer.lastContext))) return;
        // 2) register it too, so resource reloads rebuild ours with no gap
        EntityRenderers.register((EntityType<? extends Mob>) type, SpiderSlimeRenderer::new);
        REPLACED.add(type);
    }


    @Mod.EventBusSubscriber(modid = ModInfo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class ModBus {
        @SubscribeEvent
        public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
            register(event, EntityType.SPIDER);
            register(event, EntityType.CAVE_SPIDER);
            for (String id : config.extraSpiders) {
                ResourceLocation rl = ResourceLocation.tryParse(id);
                if (rl != null && ForgeRegistries.ENTITY_TYPES.containsKey(rl)) {
                    register(event, ForgeRegistries.ENTITY_TYPES.getValue(rl));
                } else {
                    LOG.fine("Skipping unknown entity id in extraSpiders: " + id);
                }
            }
        }

        @SuppressWarnings("unchecked")
        private static void register(EntityRenderersEvent.RegisterRenderers event, EntityType<?> type) {
            if (!REPLACED.add(type)) return;
            event.registerEntityRenderer((EntityType<? extends Mob>) type, SpiderSlimeRenderer::new);
        }
    }

    @Mod.EventBusSubscriber(modid = ModInfo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    public static final class ForgeBus {
        @SubscribeEvent
        public static void onEntityJoin(EntityJoinLevelEvent event) {
            if (event.getLevel().isClientSide) onEntityLoad(event.getEntity());
        }

        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            ClientLevel level = Minecraft.getInstance().level;
            if (level == null || Minecraft.getInstance().isPaused()) return;
            tickLevel(level);
        }
    }

    /** Same fragment particle a real slime uses, taken from a pink item (vanilla has no pink slime ball). */
    private static ItemParticleOption pinkParticle() {
        return new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.MAGENTA_CONCRETE_POWDER));
    }

    private static void tickLevel(ClientLevel level) {
        SQUISH.beginTick();
        for (Entity entity : level.entitiesForRendering()) {
            if (entity.isRemoved() || !REPLACED.contains(entity.getType())) continue;
            float size = SlimeScale.sizeFor(entity.getBbWidth());
            int event = SQUISH.get(entity.getId()).tick(entity.onGround());

            if (event == SquishState.LANDED && config.landingEffects) {
                for (int i = 0; i < SlimeEffects.landingParticleCount(size); i++) {
                    double[] o = SlimeEffects.landingParticleOffset(size, RNG);
                    double[] v = SlimeEffects.landingParticleVelocity(RNG);
                    level.addParticle(pinkParticle(), entity.getX() + o[0], entity.getY(), entity.getZ() + o[1], v[0], v[1], v[2]);
                }
                level.playLocalSound(entity.getX(), entity.getY(), entity.getZ(), SoundEvents.SLIME_SQUISH,
                        SoundSource.HOSTILE, SlimeEffects.squishVolume(size), SlimeEffects.squishPitch(RNG), false);
            }
            if (!entity.isInvisible() && HeartParticles.shouldSpawn(config, entity.tickCount, entity.getId())) {
                for (int i = 0; i < config.heartsPerBurst; i++) {
                    double[] o = HeartParticles.offset(size, RNG);
                    level.addParticle(ParticleTypes.HEART, entity.getX() + o[0], entity.getY() + o[1], entity.getZ() + o[2], 0.0, 0.05, 0.0);
                }
            }
        }
        SQUISH.endTick();
    }
}
