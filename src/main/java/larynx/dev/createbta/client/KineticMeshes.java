package larynx.dev.createbta.client;

import larynx.dev.createbta.CreateBTABlocks;
import larynx.dev.createbta.kinetics.CogSize;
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
		MESHES.put(CreateBTABlocks.SHAFT, shaft(-8, 8));
		MESHES.put(CreateBTABlocks.COGWHEEL, cogwheel(CogSize.SMALL));
		MESHES.put(CreateBTABlocks.LARGE_COGWHEEL, cogwheel(CogSize.LARGE));
		MESHES.put(CreateBTABlocks.HAND_CRANK, handCrank());
		MESHES.put(CreateBTABlocks.WATER_WHEEL, waterWheel());
		MESHES.put(CreateBTABlocks.MILLSTONE, new Mesh().box("mill_stone", -5, 8, -5, 5, 11, 5));
		MESHES.put(CreateBTABlocks.DRILL, drillHead());
		MESHES.put(CreateBTABlocks.FAN, fanBlades());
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

	private static Mesh waterWheel() {
		Mesh mesh = new Mesh().add(shaft(-8, 8), new Matrix4f());
		mesh.ring(8, 0, new Mesh().box("wheel_paddle", -0.75f, -6.5f, 2, 0.75f, 6.5f, 14));
		for (float y : new float[]{-5, 5}) {
			float segment = (float) (10 * Math.tan(Math.PI / 8)) + 0.05f;
			mesh.ring(8, 22.5f, new Mesh().box("cog_wood", -segment, y - 1, 9, segment, y + 1, 10));
		}
		return mesh;
	}

	/** Steps that get narrower towards the tip, each turned a little further. */
	private static Mesh drillHead() {
		Mesh mesh = new Mesh();
		for (int i = 0; i < 5; i++) {
			float half = 5 - i;
			mesh.add(new Mesh().box("cog_rim", -half, 8 + i * 1.6f, -half, half, 9.6f + i * 1.6f, half), new Matrix4f().rotateY(i * 0.35f));
		}
		return mesh;
	}

	private static Mesh fanBlades() {
		Mesh mesh = new Mesh().box("shaft_end", -1.5f, 8, -1.5f, 1.5f, 10, 1.5f);
		for (int i = 0; i < 4; i++) {
			Matrix4f transform = new Matrix4f().rotateY((float) (Math.PI / 2 * i)).translate(0, 9, 0).rotateZ(0.5f);
			mesh.add(new Mesh().box("cog_rim", -1.75f, -0.25f, 1.5f, 1.75f, 0.25f, 7), transform);
		}
		return mesh;
	}
}
