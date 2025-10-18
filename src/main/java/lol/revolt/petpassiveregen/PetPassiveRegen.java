package lol.revolt.petpassiveregen;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PetPassiveRegen implements ModInitializer {
	public static final String MOD_ID = "pet-passive-regen";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Pet Passive Regen Loaded!");
	}
}