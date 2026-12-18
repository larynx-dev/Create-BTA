package larynx.dev.createbta.client;

import larynx.dev.createbta.block.BlockLogicFacingKinetic;
import larynx.dev.createbta.kinetics.CogSize;
import larynx.dev.createbta.kinetics.KineticBlock;
import larynx.dev.createbta.kinetics.TileEntityKinetic;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.renderer.Shaders;
import net.minecraft.client.render.renderer.State;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;
import net.minecraft.client.render.tileentity.TileEntityRenderer;
import net.minecraft.core.util.helper.Axis;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.pos.TilePos;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class KineticRenderer<T extends TileEntityKinetic> extends TileEntityRenderer<T> {
	/** RPM to degrees per tick. */
	private static final double DEGREES_PER_TICK = 360 / 60.0 / 20.0;

	@Override
	public void doRender(TessellatorGeneral tessellator, T te, double x, double y, double z, float partialTick) {
		Mesh mesh = KineticMeshes.get(te.getBlock());
		KineticBlock block = te.getKineticBlock();
		if (mesh == null || block == null) {
			return;
		}
		float angle = getAngle(te, partialTick) + getPhase(block, te.getKineticData(), te.tilePos);
		this.draw(tessellator, te, mesh, getOrientation(block, te.getKineticData()).rotateY((float) Math.toRadians(angle)), x, y, z);
	}

	protected void draw(TessellatorGeneral tessellator, T te, Mesh mesh, Matrix4f transform, double x, double y, double z) {
		TextureRegistry.worldAtlas.bind();
		GLRenderer.setShader(Shaders.ITEM);
		GLRenderer.disableState(State.BLEND);
		GLRenderer.enableState(State.CULL_FACE);
		tessellator.startDrawingQuads();
		tessellator.setLightmapCoord1i(te.worldObj.getLightIndex(getLightPos(te), 0));
		tessellator.setTranslation(x + 0.5, y + 0.5, z + 0.5);
		tessellator.setColorOpaque3f(1, 1, 1);
		mesh.emit(tessellator, transform);
		tessellator.setTranslation(0, 0, 0);
		tessellator.draw();
	}

	/** It is pitch black inside of solid blocks, their moving parts are lit by the block they reach into. */
	private static TilePos getLightPos(TileEntityKinetic te) {
		if (!te.getBlock().isSolidRender()) {
			return te.tilePos;
		}
		Side side = te.getKineticBlock() instanceof BlockLogicFacingKinetic
			? BlockLogicFacingKinetic.getFacing(te.getKineticData()) : Side.TOP;
		return te.tilePos.add(side, new TilePos());
	}

	protected static float getAngle(TileEntityKinetic te, float partialTick) {
		double time = te.worldObj.getWorldTime() + (double) partialTick;
		return (float) (time * te.getSpeed() * DEGREES_PER_TICK % 360);
	}

	/** Turns a mesh from the Y axis to the one the block rotates around. */
	protected static Matrix4f getOrientation(KineticBlock block, int data) {
		Axis axis = block.getRotationAxis(data);
		boolean flipped = block instanceof BlockLogicFacingKinetic && BlockLogicFacingKinetic.getFacing(data).direction().sign() < 0;
		Matrix4f transform = new Matrix4f();
		if (axis == Axis.X) {
			transform.rotateZ((float) -Math.PI / 2);
		} else if (axis == Axis.Z) {
			transform.rotateX((float) Math.PI / 2);
		}
		return flipped ? transform.rotateX((float) Math.PI) : transform;
	}

	/** Every other cogwheel is turned by half a tooth, so that the teeth interlock. */
	private static float getPhase(KineticBlock block, int data, TilePos pos) {
		CogSize size = block.getCogSize();
		if (size == CogSize.NONE) {
			return 0;
		}
		Axis axis = block.getRotationAxis(data);
		boolean odd = (pos.x + pos.y + pos.z - pos.get(axis) & 1) != 0;
		if (size == CogSize.SMALL) {
			return odd ? 180f / KineticMeshes.SMALL_TEETH : 0;
		}
		return odd ? 0 : 180f / KineticMeshes.LARGE_TEETH;
	}
}
