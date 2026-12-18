package larynx.dev.createbta.kinetics;

import net.minecraft.core.world.pos.TilePosc;

/**
 * A component that can turn on its own. Based on Create's GeneratingKineticBlockEntity.
 */
public abstract class TileEntityGenerator extends TileEntityKinetic {
	private boolean reactivate = true;

	@Override
	public void tick() {
		super.tick();
		if (this.worldObj == null || this.worldObj.isClientSide || this.isInvalid()) {
			return;
		}
		if (this.reactivate) {
			this.reactivate = false;
			this.updateGeneratedRotation();
		}
	}

	@Override
	public void removeSource() {
		// The network that was driving us is gone, go back to our own rotation
		if (this.isSource()) {
			this.reactivate = true;
		}
		super.removeSource();
	}

	@Override
	void setSource(TileEntityKinetic te) {
		super.setSource(te);
		this.reactivate = false;
	}

	/** Has to be called whenever the result of {@link #getGeneratedSpeed()} changes. */
	public void updateGeneratedRotation() {
		if (this.worldObj == null || this.worldObj.isClientSide) {
			return;
		}
		float generated = this.getGeneratedSpeed();
		float previous = this.speed;
		if (previous != generated) {
			this.applyGeneratedSpeed(previous, generated);
		}
		if (this.network != null && generated != 0) {
			this.getNetwork().updateCapacityFor(this, this.calculateStressCapacity());
			this.getNetwork().updateStressFor(this, this.calculateStressApplied());
		}
		this.onSpeedChanged(previous);
		this.sync();
	}

	private void applyGeneratedSpeed(float previous, float generated) {
		if (generated == 0) {
			if (this.hasSource()) {
				// Still driven by somebody else, just stop contributing
				this.getNetwork().updateCapacityFor(this, 0);
				return;
			}
			RotationPropagator.handleRemoved(this);
			this.setSpeed(0);
			this.setNetwork(null);
			return;
		}
		if (previous == 0) {
			this.startNetwork(generated);
			return;
		}
		if (this.hasSource()) {
			if (Math.abs(previous) >= Math.abs(generated)) {
				if (Math.signum(previous) != Math.signum(generated)) {
					RotationPropagator.breakComponent(this);
				}
				return;
			}
			// Faster than whatever is driving us, take over
			RotationPropagator.handleRemoved(this);
			this.startNetwork(generated);
			return;
		}
		RotationPropagator.handleRemoved(this);
		this.setSpeed(generated);
		RotationPropagator.handleAdded(this);
	}

	private void startNetwork(float generated) {
		this.setSpeed(generated);
		this.clearSource();
		// Leave the old network first, a restarted generator reuses its own id
		this.setNetwork(null);
		this.setNetwork(networkIdFor(this.tilePos));
		RotationPropagator.handleAdded(this);
	}

	private static long networkIdFor(TilePosc pos) {
		return (pos.x() & 0x3FFFFFFL) << 38 | (pos.z() & 0x3FFFFFFL) << 12 | pos.y() & 0xFFFL;
	}
}
