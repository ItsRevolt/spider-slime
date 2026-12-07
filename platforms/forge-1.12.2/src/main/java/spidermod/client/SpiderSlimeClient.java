package spidermod.client;

import net.minecraft.item.Item;
import net.minecraft.init.Blocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.monster.EntityCaveSpider;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.init.SoundEvents;
import net.minecraft.world.World;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.registry.EntityEntry;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import spidermod.common.HeartParticles;
import spidermod.common.ModInfo;
import spidermod.common.SlimeEffects;
import spidermod.common.SlimeScale;
import spidermod.common.SpiderSlimeConfig;
import spidermod.common.SquishState;
import spidermod.common.SquishTracker;

import java.nio.file.Path;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import java.util.logging.Logger;

/** All client logic for 1.12.2. Only ever referenced from the client side. */
public class SpiderSlimeClient {
    private static final Logger LOG = Logger.getLogger(ModInfo.MOD_ID);
    public static final SquishTracker SQUISH = new SquishTracker();
    private static SpiderSlimeConfig config;
    private static final Set<Class<?>> REPLACED = new HashSet<Class<?>>();
    private static final Random RNG = new Random();
    private static boolean injected;

    public static void preInit(Path configDir) {
        config = SpiderSlimeConfig.load(SpiderSlimeConfig.fileIn(configDir));
        // Vanilla spiders can be registered right away.
        RenderingRegistry.registerEntityRenderingHandler(EntitySpider.class, SpiderSlimeRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityCaveSpider.class, SpiderSlimeRenderer::new);
        REPLACED.add(EntitySpider.class);
        REPLACED.add(EntityCaveSpider.class);
        MinecraftForge.EVENT_BUS.register(new SpiderSlimeClient());
    }

    /**
     * Modded spiders: inject when the first client world is created. Every mod's renderers are registered
     * by then, and no entity has been drawn yet.
     */
    @SubscribeEvent
    public void onWorldLoad(WorldEvent.Load event) {
        if (injected || !event.getWorld().isRemote) return;
        injected = true;
        injectModdedRenderers(Minecraft.getMinecraft().getRenderManager());
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.phase != TickEvent.Phase.END || mc.world == null) return;
        if (mc.isGamePaused()) return;
        tickWorld(mc.world);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void injectModdedRenderers(RenderManager rm) {
        if (config.autoDetectSpiders) {
            for (EntityEntry entry : ForgeRegistries.ENTITIES) {
                Class<?> cls = entry.getEntityClass();
                if (cls != null && EntitySpider.class.isAssignableFrom(cls)) apply(rm, cls, entry.getName());
            }
        }
        for (String name : config.extraSpiders) {
            if (name == null || name.isEmpty()) continue;
            EntityEntry entry = ForgeRegistries.ENTITIES.getValue(new ResourceLocation(name));
            if (entry != null) apply(rm, entry.getEntityClass(), name);
            else LOG.fine("Skipping unknown entity id in extraSpiders: " + name);
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void apply(RenderManager rm, Class<?> cls, String name) {
        if (!REPLACED.add(cls)) return;
        rm.entityRenderMap.put((Class) cls, new SpiderSlimeRenderer(rm));
    }

    private static void tickWorld(World world) {
        SQUISH.beginTick();
        for (Entity e : world.loadedEntityList) {
            if (!(e instanceof EntityLiving) || e.isDead || !REPLACED.contains(e.getClass())) continue;
            float size = SlimeScale.sizeFor(e.width);
            int event = SQUISH.get(e.getEntityId()).tick(e.onGround);

            if (event == SquishState.LANDED && config.landingEffects) {
                for (int i = 0; i < SlimeEffects.landingParticleCount(size); i++) {
                    double[] o = SlimeEffects.landingParticleOffset(size, RNG);
                    double[] v = SlimeEffects.landingParticleVelocity(RNG);
                    // pink: fragments of magenta concrete powder (meta 2)
                    world.spawnParticle(EnumParticleTypes.ITEM_CRACK, e.posX + o[0], e.getEntityBoundingBox().minY, e.posZ + o[1], v[0], v[1], v[2],
                            Item.getIdFromItem(Item.getItemFromBlock(Blocks.CONCRETE_POWDER)), 2);
                }
                world.playSound(e.posX, e.posY, e.posZ, SoundEvents.ENTITY_SLIME_SQUISH, SoundCategory.HOSTILE,
                        SlimeEffects.squishVolume(size), SlimeEffects.squishPitch(RNG), false);
            }
            if (!e.isInvisible() && HeartParticles.shouldSpawn(config, e.ticksExisted, e.getEntityId())) {
                for (int i = 0; i < config.heartsPerBurst; i++) {
                    double[] o = HeartParticles.offset(size, RNG);
                    world.spawnParticle(EnumParticleTypes.HEART, e.posX + o[0], e.posY + o[1], e.posZ + o[2], 0.0, 0.05, 0.0);
                }
            }
        }
        SQUISH.endTick();
    }
}
