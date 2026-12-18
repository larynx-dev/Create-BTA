package larynx.dev.createbta;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import turniplabs.halplibe.HalpLibe;
import turniplabs.halplibe.event.defs.CommonEvents;
import turniplabs.halplibe.util.dependency.Key;

public class CreateBTA implements ModInitializer {
	public static final String MOD_ID = HalpLibe.registerMod("create-bta", true);
	public static final Logger LOGGER = LoggerFactory.getLogger("Create-BTA");

	@Override
	public void onInitialize() {
		CreateBTABlocks.init();
		CreateBTAItems.init();
		CommonEvents.RECIPES_NAMESPACE_INIT.listen(Key.of(MOD_ID), CreateBTARecipes::initNamespace);
		CommonEvents.RECIPES_READY.listen(Key.of(MOD_ID), CreateBTARecipes::register);
		LOGGER.info("Create-BTA initialized.");
	}
}
