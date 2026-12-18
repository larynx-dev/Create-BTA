package larynx.dev.createbta.block;

import larynx.dev.createbta.kinetics.TileEntityKinetic;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.material.Material;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import org.jetbrains.annotations.NotNull;

/** An encased shaft whose far end reacts to redstone, used by the clutch and the gearshift. */
public class BlockLogicSplitShaft extends BlockLogicKinetic {
	public static final int MASK_POWERED = 4;

	private final float poweredModifier;

	public BlockLogicSplitShaft(@NotNull Block<?> block, @NotNull Material material, float poweredModifier) {
		super(block, material);
		this.poweredModifier = poweredModifier;
	}

	public float getModifier(int data) {
		return (data & MASK_POWERED) != 0 ? this.poweredModifier : 1;
	}

	@Override
	public void onNeighborChanged(@NotNull World world, @NotNull TilePosc tilePos, @NotNull Block<?> block) {
		if (world.isClientSide) {
			return;
		}
		int data = world.getBlockData(tilePos);
		boolean powered = world.hasNeighborSignal(tilePos);
		if (powered == ((data & MASK_POWERED) != 0)) {
			return;
		}
		Runnable change = () -> world.setBlockDataNotify(tilePos, data ^ MASK_POWERED);
		if (world.getTileEntity(tilePos) instanceof TileEntityKinetic te) {
			te.reconnect(change);
		} else {
			change.run();
		}
	}
}
