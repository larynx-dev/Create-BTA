package larynx.dev.createbta.block;

import larynx.dev.createbta.kinetics.KineticBlock;
import larynx.dev.createbta.kinetics.TileEntityKinetic;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogicAxisAligned;
import net.minecraft.core.block.material.Material;
import net.minecraft.core.util.helper.Axis;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import org.jetbrains.annotations.NotNull;

/** Base for kinetic blocks that are aligned to one of the three axes. */
public abstract class BlockLogicKinetic extends BlockLogicAxisAligned implements KineticBlock {
	protected BlockLogicKinetic(@NotNull Block<?> block, @NotNull Material material) {
		super(block, material);
	}

	@Override
	public Axis getRotationAxis(int data) {
		return metaToAxis(data & MASK_DIRECTION);
	}

	@Override
	public boolean hasShaftTowards(int data, Side side) {
		return side.axis() == this.getRotationAxis(data);
	}

	@Override
	public void onRemoved(@NotNull World world, @NotNull TilePosc tilePos, int data) {
		detach(world, tilePos);
		super.onRemoved(world, tilePos, data);
	}

	static void detach(World world, TilePosc tilePos) {
		if (world.getTileEntity(tilePos) instanceof TileEntityKinetic te) {
			te.onKineticRemoved();
		}
	}
}
