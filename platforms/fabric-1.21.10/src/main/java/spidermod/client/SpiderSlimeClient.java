package spidermod.client;

import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ItemStackParticleEffect;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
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
		if (!(entity instanceof MobEntity) || SpiderSlimeRenderer.lastContext == null || !EXAMINED.add(type)) return;
		boolean wanted = REPLACED.contains(type)
				|| config.extraSpiders.contains(String.valueOf(Registries.ENTITY_TYPE.getId(type)))
				|| (config.autoDetectSpiders && entity instanceof SpiderEntity);
		if (!wanted) return;
		// 1) swap the live renderer now
		RendererMap map = RendererMap.find(MinecraftClient.getInstance().getEntityRenderDispatcher(), EntityType.class);
		if (map == null || !map.put(type, new SpiderSlimeRenderer<>(SpiderSlimeRenderer.lastContext))) return;
		// 2) register it too, so resource reloads rebuild ours with no gap
		EntityRendererRegistry.register((EntityType<? extends MobEntity>) type, SpiderSlimeRenderer::new);
		REPLACED.add(type);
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
		ClientEntityEvents.ENTITY_LOAD.register((entity, world) -> onEntityLoad(entity));
	}

	@SuppressWarnings("unchecked")
	private static void register(EntityType<?> type) {
		if (!REPLACED.add(type)) return;
		EntityRendererRegistry.register((EntityType<? extends MobEntity>) type, SpiderSlimeRenderer::new);
	}

	/** Same fragment particle a real slime uses, taken from a pink item (vanilla has no pink slime ball). */
	private static ItemStackParticleEffect pinkParticle() {
		return new ItemStackParticleEffect(ParticleTypes.ITEM, new ItemStack(Items.MAGENTA_CONCRETE_POWDER));
	}

	private static void tickWorld(ClientWorld world) {
		SQUISH.beginTick();
		for (Entity entity : world.getEntities()) {
			if (entity.isRemoved() || !REPLACED.contains(entity.getType())) continue;
			float size = SlimeScale.sizeFor(entity.getWidth());
			int event = SQUISH.get(entity.getId()).tick(entity.isOnGround());

			if (event == SquishState.LANDED && config.landingEffects) {
				for (int i = 0; i < SlimeEffects.landingParticleCount(size); i++) {
					double[] o = SlimeEffects.landingParticleOffset(size, RNG);
					double[] v = SlimeEffects.landingParticleVelocity(RNG);
					world.addParticleClient(pinkParticle(), entity.getX() + o[0], entity.getY(), entity.getZ() + o[1], v[0], v[1], v[2]);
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
