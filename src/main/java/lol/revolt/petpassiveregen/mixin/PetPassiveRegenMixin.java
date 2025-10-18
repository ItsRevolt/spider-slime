package lol.revolt.petpassiveregen.mixin;

import net.minecraft.entity.LazyEntityReference;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.AbstractHorseEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.AxolotlEntity;
import net.minecraft.entity.passive.FoxEntity;
import net.minecraft.entity.passive.OcelotEntity;
import net.minecraft.entity.passive.TameableEntity;

import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;


@Mixin(AnimalEntity.class)
public class PetPassiveRegenMixin {
	private static final String MOD_ID = "pet-passive-regen";
	private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Inject(at = @At("TAIL"), method = "tickMovement")
	private void injectHealing(CallbackInfo info) {
		AnimalEntity entity = (AnimalEntity) (Object) this;

		if (entity.getEntityWorld().isClient())
			return;

		if (!entity.isAlive() || entity.getHealth() >= entity.getMaxHealth())
			return;

		// Rideable tames automatically have regeneration
		// includes horses, donkeys, mules, skeleton horses and llamas
		// all these are based on AbstractHorseEntity
		if (entity instanceof AbstractHorseEntity)
			return;

		if (entity instanceof TameableEntity tameable) {
			handleTameableEntity(tameable);
		} else if (entity instanceof AxolotlEntity tameable) {
			handleAxolotlEntity(tameable);
		} else if (entity instanceof FoxEntity tameable) {
			handleFoxEntity(tameable);
		} else if (entity instanceof OcelotEntity tameable) {
			handleOcelotEntity(tameable);
		}
	}

	private void handleTameableEntity(TameableEntity entity) {
		if (entity.isTamed()) {
			attemptHeal(entity);
		}
	}

	private void handleAxolotlEntity(AxolotlEntity entity) {
		if (entity.isFromBucket()) {
			attemptHeal(entity);
		}
	}

	private void handleOcelotEntity(OcelotEntity entity) {
		boolean isTrusting = ((OcelotEntityAccessor) entity).invokeIsTrusting();
		// boolean isTrusting = self.isTrusting();
		if (isTrusting) {
			attemptHeal(entity);
		}
	}

	private void handleFoxEntity(FoxEntity entity) {
		Stream<LazyEntityReference<LivingEntity>> trustedEntities = ((FoxEntityInvoker) entity).invokeGetTrustedEntities();
		if (trustedEntities.count() > 0) {
			attemptHeal(entity);
		}
	}

	@Unique
	private void attemptHeal(AnimalEntity entity) {
		if (entity.getEntityWorld().random.nextInt(900) == 0 && entity.deathTime == 0) {
			entity.heal(1.0F);
			LOGGER.info("Healed: " + entity.getType());
		}
	}
}