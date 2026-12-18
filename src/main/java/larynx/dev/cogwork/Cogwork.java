package larynx.dev.cogwork;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import turniplabs.halplibe.HalpLibe;

public class Cogwork implements ModInitializer {
	public static final String MOD_ID = HalpLibe.registerMod("cogwork", true);
	public static final Logger LOGGER = LoggerFactory.getLogger("Cogwork");

	@Override
	public void onInitialize() {
		CogworkBlocks.init();
		LOGGER.info("Cogwork initialized.");
	}
}
