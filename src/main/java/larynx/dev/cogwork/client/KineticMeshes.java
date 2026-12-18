package larynx.dev.cogwork.client;

import larynx.dev.cogwork.CogworkBlocks;
import larynx.dev.cogwork.kinetics.CogSize;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.block.Block;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

import java.util.HashMap;
import java.util.Map;

/** The rotating parts of all blocks, built once the textures are known. */
@Environment(EnvType.CLIENT)
public final class KineticMeshes {
	public static final int SMALL_TEETH = 8;
	public static final int LARGE_TEETH = 16;

	private static final Map<Block<?>, Mesh> MESHES = new HashMap<>();

	private KineticMeshes() {
	}

	static void reload() {
		MESHES.clear();
		MESHES.put(CogworkBlocks.SHAFT, shaft(-8, 8));
		MESHES.put(CogworkBlocks.COGWHEEL, cogwheel(CogSize.SMALL));
		MESHES.put(CogworkBlocks.LARGE_COGWHEEL, cogwheel(CogSize.LARGE));
		MESHES.put(CogworkBlocks.HAND_CRANK, handCrank());
	}

	public static @Nullable Mesh get(Block<?> block) {
		return MESHES.get(block);
	}

	/** A hexagonal rod, made of three flat bars through the center. */
	private static Mesh shaft(float from, float to) {
		Mesh bar = new Mesh().box("shaft", -1.15f, from, -2, 1.15f, to, 2);
		return new Mesh().ring(3, 0, bar);
	}

	/** An open wheel: hub, spokes, an iron rim and wooden teeth. */
	private static Mesh cogwheel(CogSize size) {
		boolean large = size == CogSize.LARGE;
		int teeth = large ? LARGE_TEETH : SMALL_TEETH;
		float rim = large ? 13 : 6;
		float tip = large ? 16.2f : 9;
		float toothWidth = large ? 1.4f : 1.6f;
		// Segments have to be as long as the side of the polygon they form
		float segment = (float) (rim * Math.tan(Math.PI / teeth)) + 0.05f;

		Mesh mesh = new Mesh().add(shaft(-8, 8), new Matrix4f());
		mesh.ring(4, 0, new Mesh().box("cog_wood", -2.6f, -2.5f, -2.6f, 2.6f, 2.5f, 2.6f, new Matrix4f().rotateY(0.4f)));
		mesh.ring(large ? 8 : 4, 0, new Mesh().box("cog_wood", -0.9f, -1, 2, 0.9f, 1, rim));
		mesh.ring(teeth, 0, new Mesh().box("cog_rim", -segment, -1.75f, rim - 1.5f, segment, 1.75f, rim));
		mesh.ring(teeth, 0, new Mesh().box("cog_wood", -toothWidth, -1.5f, rim - 0.5f, toothWidth, 1.5f, tip));
		return mesh;
	}

	private static Mesh handCrank() {
		return new Mesh().add(shaft(-8, -1), new Matrix4f())
			.box("cog_wood", -1.5f, -2, -2.5f, 1.5f, 0, 6)
			.box("crank_grip", -1, 0, 3.5f, 1, 6, 5.5f);
	}
}
