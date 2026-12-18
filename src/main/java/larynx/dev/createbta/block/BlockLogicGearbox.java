package larynx.dev.createbta.block;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.material.Material;
import net.minecraft.core.util.helper.Side;
import org.jetbrains.annotations.NotNull;

/** Turns rotation around a corner. The block data holds the one axis without any shafts. */
public class BlockLogicGearbox extends BlockLogicKinetic {
	public BlockLogicGearbox(@NotNull Block<?> block, @NotNull Material material) {
		super(block, material);
	}

	@Override
	public boolean hasShaftTowards(int data, Side side) {
		return side.axis() != this.getRotationAxis(data);
	}
}
