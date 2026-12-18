package larynx.dev.cogwork.client;

import larynx.dev.cogwork.block.BlockLogicFacingKinetic;
import larynx.dev.cogwork.block.BlockLogicMotor;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.block.model.BlockModelStandard;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;
import net.minecraft.core.block.Block;
import net.minecraft.core.util.helper.Side;
import org.jetbrains.annotations.NotNull;

@Environment(EnvType.CLIENT)
public class BlockModelMotor extends BlockModelStandard<BlockLogicMotor> {
	private final IconCoordinate front = TextureRegistry.getTexture("cogwork:block/motor_front");
	private final IconCoordinate back = TextureRegistry.getTexture("cogwork:block/motor_back");

	public BlockModelMotor(Block<BlockLogicMotor> block) {
		super(block);
		this.withTextures("cogwork:block/motor_side");
	}

	@Override
	public IconCoordinate getBlockTextureFromSideAndMetadata(@NotNull Side side, int data) {
		Side facing = BlockLogicFacingKinetic.getFacing(data);
		if (side == facing) {
			return this.front;
		}
		return side == facing.opposite() ? this.back : super.getBlockTextureFromSideAndMetadata(side, data);
	}
}
