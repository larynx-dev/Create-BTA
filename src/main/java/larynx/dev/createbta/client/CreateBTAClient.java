package larynx.dev.createbta.client;

import larynx.dev.createbta.CreateBTA;
import larynx.dev.createbta.CreateBTABlocks;
import larynx.dev.createbta.CreateBTAItems;
import larynx.dev.createbta.kinetics.TileEntityKinetic;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.TileEntityRenderDispatcher;
import net.minecraft.client.render.block.model.BlockModelDispatcher;
import net.minecraft.client.render.block.model.BlockModelStandard;
import net.minecraft.client.render.item.model.ItemModelStandard;
import turniplabs.halplibe.event.defs.ClientEvents;
import turniplabs.halplibe.util.dependency.Key;

@Environment(EnvType.CLIENT)
public class CreateBTAClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ClientEvents.BLOCK_MODEL_RELOAD.listen(Key.of(CreateBTA.MOD_ID), CreateBTAClient::registerBlockModels);
		ClientEvents.ITEM_MODEL_RELOAD.listen(Key.of(CreateBTA.MOD_ID), dispatcher ->
			dispatcher.addDispatch(CreateBTAItems.GAUGE, new ItemModelStandard(CreateBTAItems.GAUGE)));
		ClientEvents.TILE_ENTITY_RENDERER_RELOAD.listen(Key.of(CreateBTA.MOD_ID), CreateBTAClient::registerRenderers);
	}

	private static void registerBlockModels(BlockModelDispatcher dispatcher) {
		KineticMeshes.reload();
		dispatcher.addDispatch(CreateBTABlocks.SHAFT, new BlockModelRotating<>(CreateBTABlocks.SHAFT, "shaft", 1));
		dispatcher.addDispatch(CreateBTABlocks.COGWHEEL, new BlockModelRotating<>(CreateBTABlocks.COGWHEEL, "cog_wood", 0.9f));
		dispatcher.addDispatch(CreateBTABlocks.LARGE_COGWHEEL, new BlockModelRotating<>(CreateBTABlocks.LARGE_COGWHEEL, "cog_wood", 0.55f));
		dispatcher.addDispatch(CreateBTABlocks.HAND_CRANK, new BlockModelRotating<>(CreateBTABlocks.HAND_CRANK, "cog_wood", 1));
		dispatcher.addDispatch(CreateBTABlocks.GEARBOX, new BlockModelCased<>(CreateBTABlocks.GEARBOX, "casing_shaft", "casing", "casing"));
		dispatcher.addDispatch(CreateBTABlocks.CLUTCH, new BlockModelCased<>(CreateBTABlocks.CLUTCH, "casing_shaft", "clutch", "clutch_powered"));
		dispatcher.addDispatch(CreateBTABlocks.GEARSHIFT, new BlockModelCased<>(CreateBTABlocks.GEARSHIFT, "casing_shaft", "gearshift", "gearshift_powered"));
		dispatcher.addDispatch(CreateBTABlocks.MOTOR, new BlockModelMachine<>(CreateBTABlocks.MOTOR, "motor_front", "motor_back", "motor_side"));
		dispatcher.addDispatch(CreateBTABlocks.DRILL, new BlockModelMachine<>(CreateBTABlocks.DRILL, "casing", "casing_shaft", "casing"));
		dispatcher.addDispatch(CreateBTABlocks.FAN, new BlockModelMachine<>(CreateBTABlocks.FAN, "casing_shaft", "casing_shaft", "casing"));
		dispatcher.addDispatch(CreateBTABlocks.WATER_WHEEL, new BlockModelRotating<>(CreateBTABlocks.WATER_WHEEL, "wheel_paddle", 0.6f));
		dispatcher.addDispatch(CreateBTABlocks.MILLSTONE, new BlockModelStandard<>(CreateBTABlocks.MILLSTONE)
			.withTextures("create-bta:block/mill_body", "create-bta:block/casing_shaft", "create-bta:block/mill_body"));
	}

	private static void registerRenderers(TileEntityRenderDispatcher dispatcher) {
		dispatcher.assignRenderer(TileEntityKinetic.class, new KineticRenderer<>());
	}
}
