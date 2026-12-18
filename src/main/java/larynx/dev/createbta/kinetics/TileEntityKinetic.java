package larynx.dev.createbta.kinetics;

import com.mojang.nbt.tags.CompoundTag;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.net.packet.Packet;
import net.minecraft.core.net.packet.PacketTileEntityData;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.pos.TilePosc;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * A component of a rotational network. Based on Create's KineticBlockEntity.
 */
public class TileEntityKinetic extends TileEntity {
	private static final int VALIDATION_INTERVAL = 60;

	protected float speed;
	protected @Nullable TilePos source;
	protected @Nullable Long network;
	protected boolean overStressed;
	protected float capacity;
	protected float stress;

	boolean networkDirty;

	private boolean needsAttaching = true;
	private boolean initialized;
	private boolean detached;
	private int networkSize;
	private int flicker;
	private int validationCountdown;
	private float lastStressApplied;
	private float lastCapacityProvided;

	private @Nullable KineticBlock kineticBlock;
	private int kineticData;

	// Block state

	/**
	 * The logic this tile entity was last seen with. While a block gets replaced the world
	 * already reports the new one, so this must not be looked up during removal.
	 */
	public @Nullable KineticBlock getKineticBlock() {
		this.refreshState();
		return this.kineticBlock;
	}

	public int getKineticData() {
		this.refreshState();
		return this.kineticData;
	}

	private void refreshState() {
		if (this.detached || this.worldObj == null || this.isInvalid()) {
			return;
		}
		if (this.worldObj.getBlockType(this.tilePos).getLogic() instanceof KineticBlock block) {
			this.kineticBlock = block;
			this.kineticData = this.worldObj.getBlockData(this.tilePos);
		}
	}

	// Lifecycle

	@Override
	public void tick() {
		if (this.worldObj == null || this.worldObj.isClientSide || this.detached) {
			return;
		}
		this.refreshState();
		if (!this.initialized) {
			this.initialized = true;
			this.joinSavedNetwork();
		}
		if (this.needsAttaching) {
			this.needsAttaching = false;
			RotationPropagator.handleAdded(this);
			if (this.detached) {
				return;
			}
		}
		if (this.validationCountdown-- <= 0) {
			this.validationCountdown = VALIDATION_INTERVAL;
			this.validateSource();
		}
		if (this.flicker > 0) {
			this.flicker--;
		}
		if (this.networkDirty) {
			this.networkDirty = false;
			if (this.network != null) {
				this.getNetwork().recalculate();
			}
		}
	}

	private void joinSavedNetwork() {
		if (this.network == null) {
			return;
		}
		KineticNetwork network = this.getNetwork();
		network.initFromMember(this.capacity, this.stress, this.networkSize);
		network.addLoaded(this, this.lastCapacityProvided, this.lastStressApplied);
	}

	private void validateSource() {
		if (this.source == null) {
			if (this.speed != 0 && !this.isSource()) {
				this.removeSource();
			}
			return;
		}
		if (this.network == null) {
			this.removeSource();
			return;
		}
		if (!this.worldObj.isBlockLoaded(this.source)) {
			return;
		}
		if (!(this.worldObj.getTileEntity(this.source) instanceof TileEntityKinetic te) || te.speed == 0) {
			RotationPropagator.handleRemoved(this);
			this.removeSource();
			this.needsAttaching = true;
		}
	}

	/** Called while the block is being removed from the world. */
	public void onKineticRemoved() {
		if (this.detached || this.worldObj == null || this.worldObj.isClientSide) {
			return;
		}
		this.detached = true;
		if (this.network != null) {
			this.getNetwork().remove(this);
		}
		RotationPropagator.handleRemoved(this);
	}

	/** Takes the component out of its network and lets it connect again, for changes to the block data. */
	public void reconnect(Runnable change) {
		if (this.worldObj == null || this.worldObj.isClientSide) {
			change.run();
			return;
		}
		this.refreshState();
		RotationPropagator.handleRemoved(this);
		this.removeSource();
		change.run();
		this.needsAttaching = true;
	}

	@Override
	public void invalidate() {
		if (!this.detached && this.initialized && this.network != null && this.worldObj != null && !this.worldObj.isClientSide) {
			this.getNetwork().unload(this);
			this.initialized = false;
		}
		super.invalidate();
	}

	// Rotation

	/** Speed in RPM, zero if the network is overstressed. */
	public float getSpeed() {
		return this.overStressed ? 0 : this.speed;
	}

	/** Speed the component would have without any stress. */
	public float getTheoreticalSpeed() {
		return this.speed;
	}

	public float getGeneratedSpeed() {
		return 0;
	}

	public boolean isSource() {
		return this.getGeneratedSpeed() != 0;
	}

	public boolean hasSource() {
		return this.source != null;
	}

	public @Nullable TilePosc getSource() {
		return this.source;
	}

	/** The side rotation enters from, null for components that turn by themselves. */
	public @Nullable Side getSourceSide() {
		if (this.source == null) {
			return null;
		}
		for (Side side : Side.sides) {
			if (this.source.equals(this.tilePos.x + side.offsetX(), this.tilePos.y + side.offsetY(), this.tilePos.z + side.offsetZ())) {
				return side;
			}
		}
		return null;
	}

	/** Ratio between the rotation of a shaft stub and the rotation entering the block. */
	public float getShaftModifier(Side side) {
		return 1;
	}

	void setSpeed(float speed) {
		this.speed = speed;
	}

	void setSource(TileEntityKinetic te) {
		this.source = new TilePos(te.tilePos);
		this.setNetwork(te.network);
	}

	void clearSource() {
		this.source = null;
	}

	public void removeSource() {
		float previous = this.getSpeed();
		this.speed = 0;
		this.source = null;
		this.setNetwork(null);
		this.onSpeedChanged(previous);
		this.sync();
	}

	protected void onSpeedChanged(float previous) {
		float current = this.getSpeed();
		if (previous == current) {
			return;
		}
		if (Math.signum(previous) != Math.signum(current)) {
			this.flicker += 5;
		}
	}

	int getFlicker() {
		return this.flicker;
	}

	// Stress

	public float calculateStressApplied() {
		KineticBlock block = this.getKineticBlock();
		this.lastStressApplied = block == null ? 0 : block.getStressImpact();
		return this.lastStressApplied;
	}

	public float calculateStressCapacity() {
		KineticBlock block = this.getKineticBlock();
		this.lastCapacityProvided = block == null ? 0 : block.getStressCapacity();
		return this.lastCapacityProvided;
	}

	public boolean isOverStressed() {
		return this.overStressed;
	}

	public float getNetworkStress() {
		return this.stress;
	}

	public float getNetworkCapacity() {
		return this.capacity;
	}

	public @Nullable Long getNetworkId() {
		return this.network;
	}

	KineticNetwork getNetwork() {
		return KineticNetworks.getOrCreate(this.worldObj, this.network);
	}

	void setNetwork(@Nullable Long id) {
		if (this.network != null && this.network.equals(id) || this.network == null && id == null) {
			return;
		}
		if (this.network != null) {
			this.getNetwork().remove(this);
		}
		this.network = id;
		if (id != null) {
			KineticNetwork network = this.getNetwork();
			network.markInitialized();
			network.add(this);
		}
	}

	void updateFromNetwork(float capacity, float stress, int size) {
		this.capacity = capacity;
		this.stress = stress;
		this.networkSize = size;
		boolean overStressed = capacity < stress;
		if (overStressed != this.overStressed) {
			float previous = this.getSpeed();
			this.overStressed = overStressed;
			this.onSpeedChanged(previous);
		}
		this.sync();
	}

	// Persistence

	protected void sync() {
		if (this.worldObj != null && !this.detached) {
			this.setChanged();
		}
	}

	@Override
	public Packet getDescriptionPacket() {
		return new PacketTileEntityData(this);
	}

	@Override
	public void writeAdditionalData(@NotNull CompoundTag tag) {
		tag.putFloat("Speed", this.speed);
		tag.putBoolean("NeedsAttaching", this.needsAttaching);
		if (this.source != null) {
			tag.putInt("SourceX", this.source.x);
			tag.putInt("SourceY", this.source.y);
			tag.putInt("SourceZ", this.source.z);
		}
		if (this.network != null) {
			tag.putLong("Network", this.network);
			tag.putFloat("Capacity", this.capacity);
			tag.putFloat("Stress", this.stress);
			tag.putInt("Size", this.networkSize);
			tag.putFloat("AddedStress", this.lastStressApplied);
			tag.putFloat("AddedCapacity", this.lastCapacityProvided);
		}
	}

	@Override
	public void readAdditionalData(@NotNull CompoundTag tag) {
		this.speed = tag.getFloat("Speed");
		this.needsAttaching = tag.getBooleanOrDefault("NeedsAttaching", true);
		this.source = tag.containsKey("SourceX")
			? new TilePos(tag.getInteger("SourceX"), tag.getInteger("SourceY"), tag.getInteger("SourceZ"))
			: null;
		this.network = tag.containsKey("Network") ? tag.getLong("Network") : null;
		this.capacity = tag.getFloatOrDefault("Capacity", 0);
		this.stress = tag.getFloatOrDefault("Stress", 0);
		this.networkSize = tag.getIntegerOrDefault("Size", 0);
		this.lastStressApplied = tag.getFloatOrDefault("AddedStress", 0);
		this.lastCapacityProvided = tag.getFloatOrDefault("AddedCapacity", 0);
		this.overStressed = this.network != null && this.capacity < this.stress;
	}
}
