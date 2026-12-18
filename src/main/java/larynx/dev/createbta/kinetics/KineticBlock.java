package larynx.dev.createbta.kinetics;

import net.minecraft.core.util.helper.Axis;
import net.minecraft.core.util.helper.Side;

/**
 * Implemented by the logic of every block that takes part in a rotational network.
 * Everything here has to be answerable from the block data alone, the block may already
 * be gone from the world when it gets detached from its network.
 */
public interface KineticBlock {
	Axis getRotationAxis(int data);

	boolean hasShaftTowards(int data, Side side);

	default CogSize getCogSize() {
		return CogSize.NONE;
	}

	/** Stress units consumed per RPM. */
	default float getStressImpact() {
		return 0;
	}

	/** Stress units provided per RPM of generated speed. */
	default float getStressCapacity() {
		return 0;
	}
}
