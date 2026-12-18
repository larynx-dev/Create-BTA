package larynx.dev.createbta.client;

import larynx.dev.createbta.block.BlockLogicFacingKinetic;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.block.model.BlockModelStandard;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;
import net.minecraft.core.block.Block;
import net.minecraft.core.util.helper.Side;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;

/** A cube with a front and a back, the item also shows the moving part. */
@Environment(EnvType.CLIENT)
public class BlockModelMachine<T extends BlockLogicFacingKinetic> extends BlockModelStandard<T> {
	private final IconCoordinate front;
	private final IconCoordinate back;

	public BlockModelMachine(Block<T> block, String front, String back, String side) {
		super(block);
		this.withTextures("create-bta:block/" + side);
		this.front = TextureRegistry.getTexture("create-bta:block/" + front);
		this.back = TextureRegistry.getTexture("create-bta:block/" + back);
	}

	@Override
	public IconCoordinate getBlockTextureFromSideAndMetadata(@NotNull Side side, int data) {
		Side facing = BlockLogicFacingKinetic.getFacing(data);
		if (side == facing) {
			return this.front;
		}
		return side == facing.opposite() ? this.back : super.getBlockTextureFromSideAndMetadata(side, data);
	}

	@Override
	public void renderStandalone(@NotNull TessellatorGeneral tessellator, int metadata, byte lightIndex) {
		super.renderStandalone(tessellator, Side.TOP.id, lightIndex);
		Mesh mesh = KineticMeshes.get(this.block);
		if (mesh != null) {
			tessellator.startDrawingQuads();
			tessellator.setLightmapCoord1i(lightIndex);
			tessellator.setColorOpaque3f(1, 1, 1);
			mesh.emit(tessellator, new Matrix4f());
			tessellator.draw();
		}
	}
}
