package larynx.dev.createbta.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

/**
 * A handful of textured boxes. Coordinates are in pixels with the center of the block as the
 * origin, anything that rotates does so around the Y axis.
 */
@Environment(EnvType.CLIENT)
public final class Mesh {
	private final List<Quad> quads = new ArrayList<>();

	private record Quad(IconCoordinate texture, Vector3f[] corners, float[] u, float[] v, Vector3f normal) {
	}

	public Mesh box(String texture, float x0, float y0, float z0, float x1, float y1, float z1) {
		return this.box(texture, x0, y0, z0, x1, y1, z1, new Matrix4f());
	}

	public Mesh box(String texture, float x0, float y0, float z0, float x1, float y1, float z1, Matrix4f transform) {
		IconCoordinate icon = TextureRegistry.getTexture("create-bta:block/" + texture);
		this.quad(icon, transform, 0, -1, 0, x1 - x0, z1 - z0, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1);
		this.quad(icon, transform, 0, 1, 0, x1 - x0, z1 - z0, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0);
		this.quad(icon, transform, 0, 0, -1, x1 - x0, y1 - y0, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0);
		this.quad(icon, transform, 0, 0, 1, x1 - x0, y1 - y0, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1);
		this.quad(icon, transform, -1, 0, 0, z1 - z0, y1 - y0, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0);
		this.quad(icon, transform, 1, 0, 0, z1 - z0, y1 - y0, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1);
		return this;
	}

	/** Adds copies of another mesh turned around the Y axis. */
	public Mesh ring(int count, float offsetDegrees, Mesh part) {
		for (int i = 0; i < count; i++) {
			// Nudged a little so overlapping pieces don't flicker
			float nudge = 1 + (i % 2) * 0.004f;
			Matrix4f transform = new Matrix4f()
				.rotateY((float) Math.toRadians(offsetDegrees + 360f / count * i))
				.scale(1, nudge, 1);
			this.add(part, transform);
		}
		return this;
	}

	public Mesh add(Mesh part, Matrix4f transform) {
		for (Quad quad : part.quads) {
			Vector3f[] corners = new Vector3f[4];
			for (int i = 0; i < 4; i++) {
				corners[i] = transform.transformPosition(quad.corners[i], new Vector3f());
			}
			Vector3f normal = transform.transformDirection(quad.normal, new Vector3f()).normalize();
			this.quads.add(new Quad(quad.texture, corners, quad.u, quad.v, normal));
		}
		return this;
	}

	private void quad(IconCoordinate icon, Matrix4f transform, float nx, float ny, float nz, float width, float height, float... xyz) {
		Vector3f[] corners = new Vector3f[4];
		for (int i = 0; i < 4; i++) {
			corners[i] = transform.transformPosition(new Vector3f(xyz[i * 3], xyz[i * 3 + 1], xyz[i * 3 + 2]));
		}
		// Texture is centered on the face, long faces squeeze it instead of bleeding into the next icon
		float halfU = Math.min(width, 16) / 32f;
		float halfV = Math.min(height, 16) / 32f;
		float[] u = {0.5f - halfU, 0.5f + halfU, 0.5f + halfU, 0.5f - halfU};
		float[] v = {0.5f + halfV, 0.5f + halfV, 0.5f - halfV, 0.5f - halfV};
		this.quads.add(new Quad(icon, corners, u, v, transform.transformDirection(new Vector3f(nx, ny, nz)).normalize()));
	}

	/** Draws into a running tessellator, the item shader takes care of the lighting. */
	void emit(TessellatorGeneral tessellator, Matrix4f transform) {
		Vector3f vertex = new Vector3f();
		Vector3f normal = new Vector3f();
		for (Quad quad : this.quads) {
			transform.transformDirection(quad.normal, normal).normalize();
			tessellator.setNormal(normal.x, normal.y, normal.z);
			for (int i = 0; i < 4; i++) {
				transform.transformPosition(quad.corners[i], vertex);
				tessellator.addVertexWithUV(
					vertex.x / 16.0, vertex.y / 16.0, vertex.z / 16.0,
					quad.texture.getSubIconU(quad.u[i]), quad.texture.getSubIconV(quad.v[i])
				);
			}
		}
	}
}
