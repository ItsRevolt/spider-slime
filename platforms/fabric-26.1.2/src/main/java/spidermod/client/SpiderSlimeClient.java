package spidermod.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import spidermod.common.HeartParticles;
import spidermod.common.ModInfo;
import spidermod.common.RendererMap;
import spidermod.common.SlimeEffects;
import spidermod.common.SlimeScale;
import spidermod.common.SpiderSlimeConfig;
import spidermod.common.SquishState;
import spidermod.common.SquishTracker;

import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.client.Minecraft;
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
		if (!config.autoDetectSpiders || !EXAMINED.add(type) || !(entity instanceof Spider)) return false;
		REPLACED.add(type);
		ADOPTED.add(type);
		LOG.info("Auto-detected spider type: " + type);
		return true;
	}

	private static void ensureRenderer(EntityType<?> type) {
		if (SpiderSlimeRenderer.lastContext == null) return;
		if (rendererMap == null) rendererMap = RendererMap.find(Minecraft.getInstance().getEntityRenderDispatcher(), EntityType.class);
		if (rendererMap == null) { ADOPTED.clear(); return; } // unsupported layout: give up quietly
		if (!rendererMap.isRenderedBy(type, SpiderSlimeRenderer.class))
			rendererMap.put(type, new SpiderSlimeRenderer<>(SpiderSlimeRenderer.lastContext));
	}


	@Override
	public void onInitializeClient() {
		config = SpiderSlimeConfig.load(SpiderSlimeConfig.fileIn(FabricLoader.getInstance().getConfigDir()));

		register(EntityType.SPIDER);
		register(EntityType.CAVE_SPIDER);
		for (String id : config.extraSpiders) {
			Identifier ident = Identifier.tryParse(id);
			if (ident != null && BuiltInRegistries.ENTITY_TYPE.containsKey(ident)) {
				register(BuiltInRegistries.ENTITY_TYPE.getValue(ident));
			} else {
				LOG.fine("Skipping unknown entity id in extraSpiders: " + id);
			}
		}
		ClientTickEvents.END_LEVEL_TICK.register(SpiderSlimeClient::tickLevel);
	}

	@SuppressWarnings("unchecked")
	private static void register(EntityType<?> type) {
		if (!REPLACED.add(type)) return;
		EntityRendererRegistry.register((EntityType<? extends Mob>) type, SpiderSlimeRenderer::new);
	}

	private static void tickLevel(ClientLevel level) {
		SQUISH.beginTick();
		for (Entity entity : level.entitiesForRendering()) {
			if (entity.isRemoved() || (!REPLACED.contains(entity.getType()) && !adopt(entity))) continue;
			if (ADOPTED.contains(entity.getType())) ensureRenderer(entity.getType());
			float size = SlimeScale.sizeFor(entity.getBbWidth());
			int event = SQUISH.get(entity.getId()).tick(entity.onGround());

			if (event == SquishState.LANDED && config.landingEffects) {
				for (int i = 0; i < SlimeEffects.landingParticleCount(size); i++) {
					double[] o = SlimeEffects.landingParticleOffset(size, RNG);
					level.addParticle(ParticleTypes.ITEM_SLIME, entity.getX() + o[0], entity.getY(), entity.getZ() + o[1], 0, 0, 0);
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
