package lol.revolt.spidermod;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class spidermod implements ModInitializer {
	public static final String MOD_ID = "spider-mod";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Spider slime renderer server stub initialized. Client will handle visuals.");
	}
}
