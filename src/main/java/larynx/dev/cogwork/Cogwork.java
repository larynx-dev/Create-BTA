package larynx.dev.cogwork;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import turniplabs.halplibe.HalpLibe;
import turniplabs.halplibe.event.defs.CommonEvents;
import turniplabs.halplibe.util.dependency.Key;

public class Cogwork implements ModInitializer {
	public static final String MOD_ID = HalpLibe.registerMod("cogwork", true);
	public static final Logger LOGGER = LoggerFactory.getLogger("Cogwork");

	@Override
	public void onInitialize() {
		CogworkBlocks.init();
		CogworkItems.init();
		CommonEvents.RECIPES_NAMESPACE_INIT.listen(Key.of(MOD_ID), CogworkRecipes::initNamespace);
		CommonEvents.RECIPES_READY.listen(Key.of(MOD_ID), CogworkRecipes::register);
		LOGGER.info("Cogwork initialized.");
	}
}
