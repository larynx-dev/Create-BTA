package larynx.dev.createbta.block;

import larynx.dev.createbta.kinetics.TileEntityKinetic;
import net.minecraft.core.util.helper.Side;

public class TileEntityGearbox extends TileEntityKinetic {
	@Override
	public float getShaftModifier(Side side) {
		Side source = this.getSourceSide();
		if (source == null) {
			return 1;
		}
		if (side.axis() == source.axis()) {
			return side == source ? 1 : -1;
		}
		return side.direction().sign() == source.direction().sign() ? -1 : 1;
	}
}
