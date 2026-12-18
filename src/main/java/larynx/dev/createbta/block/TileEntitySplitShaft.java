package larynx.dev.createbta.block;

import larynx.dev.createbta.kinetics.TileEntityKinetic;
import net.minecraft.core.util.helper.Side;

public class TileEntitySplitShaft extends TileEntityKinetic {
	@Override
	public float getShaftModifier(Side side) {
		Side source = this.getSourceSide();
		if (source == null || source == side || !(this.getKineticBlock() instanceof BlockLogicSplitShaft block)) {
			return 1;
		}
		return block.getModifier(this.getKineticData());
	}
}
