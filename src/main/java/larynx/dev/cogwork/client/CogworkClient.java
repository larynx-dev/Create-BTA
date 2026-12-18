package larynx.dev.cogwork.client;

import larynx.dev.cogwork.Cogwork;
import larynx.dev.cogwork.CogworkBlocks;
import larynx.dev.cogwork.kinetics.TileEntityKinetic;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.TileEntityRenderDispatcher;
import net.minecraft.client.render.block.model.BlockModelDispatcher;
import turniplabs.halplibe.event.defs.ClientEvents;
import turniplabs.halplibe.util.dependency.Key;

@Environment(EnvType.CLIENT)
public class CogworkClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ClientEvents.BLOCK_MODEL_RELOAD.listen(Key.of(Cogwork.MOD_ID), CogworkClient::registerBlockModels);
		ClientEvents.TILE_ENTITY_RENDERER_RELOAD.listen(Key.of(Cogwork.MOD_ID), CogworkClient::registerRenderers);
	}

	private static void registerBlockModels(BlockModelDispatcher dispatcher) {
		KineticMeshes.reload();
		dispatcher.addDispatch(CogworkBlocks.SHAFT, new BlockModelRotating<>(CogworkBlocks.SHAFT, "shaft", 1));
		dispatcher.addDispatch(CogworkBlocks.COGWHEEL, new BlockModelRotating<>(CogworkBlocks.COGWHEEL, "cog_wood", 0.9f));
		dispatcher.addDispatch(CogworkBlocks.LARGE_COGWHEEL, new BlockModelRotating<>(CogworkBlocks.LARGE_COGWHEEL, "cog_wood", 0.55f));
		dispatcher.addDispatch(CogworkBlocks.HAND_CRANK, new BlockModelRotating<>(CogworkBlocks.HAND_CRANK, "cog_wood", 1));
		dispatcher.addDispatch(CogworkBlocks.GEARBOX, new BlockModelCased<>(CogworkBlocks.GEARBOX, "casing_shaft", "casing", "casing"));
		dispatcher.addDispatch(CogworkBlocks.CLUTCH, new BlockModelCased<>(CogworkBlocks.CLUTCH, "casing_shaft", "clutch", "clutch_powered"));
		dispatcher.addDispatch(CogworkBlocks.GEARSHIFT, new BlockModelCased<>(CogworkBlocks.GEARSHIFT, "casing_shaft", "gearshift", "gearshift_powered"));
		dispatcher.addDispatch(CogworkBlocks.MOTOR, new BlockModelMotor(CogworkBlocks.MOTOR));
	}

	private static void registerRenderers(TileEntityRenderDispatcher dispatcher) {
		dispatcher.assignRenderer(TileEntityKinetic.class, new KineticRenderer<>());
	}
}
