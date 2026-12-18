package larynx.dev.createbta.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.block.model.BlockModelStandard;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;

/** For blocks that consist of nothing but moving parts, those are drawn by their tile entity. */
@Environment(EnvType.CLIENT)
public class BlockModelRotating<T extends BlockLogic> extends BlockModelStandard<T> {
	private final float itemScale;

	public BlockModelRotating(Block<T> block, String particle, float itemScale) {
		super(block);
		this.withTextures("create-bta:block/" + particle);
		this.itemScale = itemScale;
	}

	@Override
	public boolean render(@NotNull TessellatorGeneral tessellator, @NotNull WorldSource worldSource, @NotNull TilePosc tilePos) {
		return false;
	}

	@Override
	public void renderStandalone(@NotNull TessellatorGeneral tessellator, int metadata, byte lightIndex) {
		Mesh mesh = KineticMeshes.get(this.block);
		if (mesh == null) {
			return;
		}
		tessellator.startDrawingQuads();
		tessellator.setLightmapCoord1i(lightIndex);
		tessellator.setColorOpaque3f(1, 1, 1);
		mesh.emit(tessellator, new Matrix4f().scale(this.itemScale));
		tessellator.draw();
	}
}
