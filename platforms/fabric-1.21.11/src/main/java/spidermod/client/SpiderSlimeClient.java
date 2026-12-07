package spidermod.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import spidermod.common.HeartParticles;
import spidermod.common.ModInfo;
import spidermod.common.RendererMap;
import spidermod.common.SlimeEffects;
import spidermod.common.SlimeScale;
import spidermod.common.SpiderSlimeConfig;
import spidermod.common.SquishState;
import spidermod.common.SquishTracker;

import net.minecraft.entity.mob.SpiderEntity;
import net.minecraft.client.MinecraftClient;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import java.util.logging.Logger;

public class SpiderSlimeClient implements ClientModInitializer {
	private static final Logger LOG = Logger.getLogger(ModInfo.MOD_ID);
	public static final SquishTracker SQUISH = new SquishTracker();
	public static SpiderSlimeConfig config;
	private static final Set<EntityType<?>> REPLACED = new HashSet<>();
	private static final Random RNG = new Random();

	/** Types already checked for "extends the vanilla spider class" (decided once per type). */
	private static final Set<EntityType<?>> EXAMINED = new HashSet<>();
	/** Auto-detected types: need our renderer swapped in at runtime (re-done after every resource reload). */
	private static final Set<EntityType<?>> ADOPTED = new HashSet<>();
	private static RendererMap rendererMap;

	/** Auto-detect: adopt any entity extending the vanilla spider class, whichever mod added it. */
	private static boolean adopt(Entity entity) {
		EntityType<?> type = entity.getType();
		if (!config.autoDetectSpiders || !EXAMINED.add(type) || !(entity instanceof SpiderEntity)) return false;
		REPLACED.add(type);
		ADOPTED.add(type);
		LOG.info("Auto-detected spider type: " + type);
		return true;
	}

	private static void ensureRenderer(EntityType<?> type) {
		if (SpiderSlimeRenderer.lastContext == null) return;
		if (rendererMap == null) rendererMap = RendererMap.find(MinecraftClient.getInstance().getEntityRenderDispatcher(), EntityType.class);
		if (rendererMap == null) { ADOPTED.clear(); return; } // unsupported layout: give up quietly
		if (!rendererMap.isRenderedBy(type, SpiderSlimeRenderer.class))
			rendererMap.put(type, new SpiderSlimeRenderer<>(SpiderSlimeRenderer.lastContext));
	}


	@Override
	@SuppressWarnings("unchecked")
	public void onInitializeClient() {
		config = SpiderSlimeConfig.load(SpiderSlimeConfig.fileIn(FabricLoader.getInstance().getConfigDir()));

		register(EntityType.SPIDER);
		register(EntityType.CAVE_SPIDER);
		for (String id : config.extraSpiders) {
			Identifier ident = Identifier.tryParse(id);
			if (ident != null && Registries.ENTITY_TYPE.containsId(ident)) {
				register(Registries.ENTITY_TYPE.get(ident));
			} else {
				LOG.fine("Skipping unknown entity id in extraSpiders: " + id);
			}
		}
		ClientTickEvents.END_WORLD_TICK.register(SpiderSlimeClient::tickWorld);
	}

	@SuppressWarnings("unchecked")
	private static void register(EntityType<?> type) {
		if (!REPLACED.add(type)) return;
		EntityRendererRegistry.register((EntityType<? extends MobEntity>) type, SpiderSlimeRenderer::new);
	}

	private static void tickWorld(ClientWorld world) {
		SQUISH.beginTick();
		for (Entity entity : world.getEntities()) {
			if (entity.isRemoved() || (!REPLACED.contains(entity.getType()) && !adopt(entity))) continue;
			if (ADOPTED.contains(entity.getType())) ensureRenderer(entity.getType());
			float size = SlimeScale.sizeFor(entity.getWidth());
			int event = SQUISH.get(entity.getId()).tick(entity.isOnGround());

			if (event == SquishState.LANDED && config.landingEffects) {
				for (int i = 0; i < SlimeEffects.landingParticleCount(size); i++) {
					double[] o = SlimeEffects.landingParticleOffset(size, RNG);
					world.addParticleClient(ParticleTypes.ITEM_SLIME, entity.getX() + o[0], entity.getY(), entity.getZ() + o[1], 0, 0, 0);
				}
				world.playSoundClient(entity.getX(), entity.getY(), entity.getZ(), SoundEvents.ENTITY_SLIME_SQUISH,
						SoundCategory.HOSTILE, SlimeEffects.squishVolume(size), SlimeEffects.squishPitch(RNG), false);
			}
			if (!entity.isInvisible() && HeartParticles.shouldSpawn(config, entity.age, entity.getId())) {
				for (int i = 0; i < config.heartsPerBurst; i++) {
					double[] o = HeartParticles.offset(size, RNG);
					world.addParticleClient(ParticleTypes.HEART, entity.getX() + o[0], entity.getY() + o[1], entity.getZ() + o[2], 0.0, 0.05, 0.0);
				}
			}
		}
		SQUISH.endTick();
	}
}
