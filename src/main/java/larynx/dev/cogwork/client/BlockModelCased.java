package larynx.dev.cogwork.client;

import larynx.dev.cogwork.block.BlockLogicSplitShaft;
import larynx.dev.cogwork.kinetics.KineticBlock;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.block.model.BlockModelStandard;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.util.helper.Side;
import org.jetbrains.annotations.NotNull;

/** A full cube showing a socket on every side that has a shaft. */
@Environment(EnvType.CLIENT)
public class BlockModelCased<T extends BlockLogic & KineticBlock> extends BlockModelStandard<T> {
	private final IconCoordinate socket;
	private final IconCoordinate side;
	private final IconCoordinate sidePowered;

	public BlockModelCased(Block<T> block, String socket, String side, String sidePowered) {
		super(block);
		this.withTextures("cogwork:block/" + side);
		this.socket = TextureRegistry.getTexture("cogwork:block/" + socket);
		this.side = TextureRegistry.getTexture("cogwork:block/" + side);
		this.sidePowered = TextureRegistry.getTexture("cogwork:block/" + sidePowered);
	}

	@Override
	public IconCoordinate getBlockTextureFromSideAndMetadata(@NotNull Side side, int data) {
		if (this.block.getLogic().hasShaftTowards(data, side)) {
			return this.socket;
		}
		boolean powered = this.block.getLogic() instanceof BlockLogicSplitShaft && (data & BlockLogicSplitShaft.MASK_POWERED) != 0;
		return powered ? this.sidePowered : this.side;
	}
}
