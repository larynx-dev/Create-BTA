package larynx.dev.createbta.kinetics;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Stress bookkeeping for a group of connected components sharing one source of rotation.
 * Based on Create's KineticNetwork.
 */
public class KineticNetwork {
	public final long id;

	private final Map<TileEntityKinetic, Float> sources = new LinkedHashMap<>();
	private final Map<TileEntityKinetic, Float> members = new LinkedHashMap<>();

	private boolean initialized;
	private float capacity;
	private float stress;

	// Share of the members which currently sit in unloaded chunks
	private float unloadedCapacity;
	private float unloadedStress;
	private int unloadedMembers;

	KineticNetwork(long id) {
		this.id = id;
	}

	void markInitialized() {
		this.initialized = true;
	}

	/** Restores the totals from the first member that gets loaded from disk. */
	void initFromMember(float capacity, float stress, int size) {
		if (this.initialized) {
			return;
		}
		this.initialized = true;
		this.unloadedCapacity = capacity;
		this.unloadedStress = stress;
		this.unloadedMembers = size;
		this.capacity = capacity;
		this.stress = stress;
	}

	/** Adds a member that was already accounted for as unloaded. */
	void addLoaded(TileEntityKinetic te, float lastCapacity, float lastStress) {
		if (this.members.containsKey(te)) {
			return;
		}
		if (te.isSource()) {
			this.unloadedCapacity = Math.max(0, this.unloadedCapacity - lastCapacity * Math.abs(te.getGeneratedSpeed()));
			this.sources.put(te, te.calculateStressCapacity());
		}
		this.unloadedStress = Math.max(0, this.unloadedStress - lastStress * Math.abs(te.getTheoreticalSpeed()));
		this.unloadedMembers = Math.max(0, this.unloadedMembers - 1);
		this.members.put(te, te.calculateStressApplied());
	}

	/** The chunk of a member got unloaded, it keeps contributing with its last known values. */
	void unload(TileEntityKinetic te) {
		Float impact = this.members.remove(te);
		if (impact == null) {
			return;
		}
		this.unloadedStress += impact * Math.abs(te.getTheoreticalSpeed());
		this.unloadedMembers++;
		Float provided = this.sources.remove(te);
		if (provided != null) {
			this.unloadedCapacity += provided * Math.abs(te.getGeneratedSpeed());
		}
		if (this.members.isEmpty()) {
			KineticNetworks.discard(te.worldObj, this);
		}
	}

	void add(TileEntityKinetic te) {
		if (this.members.containsKey(te)) {
			return;
		}
		if (te.isSource()) {
			this.sources.put(te, te.calculateStressCapacity());
		}
		this.members.put(te, te.calculateStressApplied());
		te.updateFromNetwork(this.capacity, this.stress, this.size());
		te.networkDirty = true;
	}

	void remove(TileEntityKinetic te) {
		if (!this.members.containsKey(te)) {
			return;
		}
		this.sources.remove(te);
		this.members.remove(te);
		te.updateFromNetwork(0, 0, 0);

		if (this.members.isEmpty()) {
			KineticNetworks.discard(te.worldObj, this);
			return;
		}
		// Let one of the remaining members recalculate the totals on its next tick
		this.members.keySet().iterator().next().networkDirty = true;
	}

	void updateCapacityFor(TileEntityKinetic te, float capacity) {
		this.sources.put(te, capacity);
		this.recalculate();
	}

	void updateStressFor(TileEntityKinetic te, float stress) {
		this.members.put(te, stress);
		this.recalculate();
	}

	public void recalculate() {
		float newCapacity = this.unloadedCapacity;
		for (Map.Entry<TileEntityKinetic, Float> entry : this.sources.entrySet()) {
			newCapacity += entry.getValue() * Math.abs(entry.getKey().getGeneratedSpeed());
		}
		float newStress = this.unloadedStress;
		for (Map.Entry<TileEntityKinetic, Float> entry : this.members.entrySet()) {
			newStress += entry.getValue() * Math.abs(entry.getKey().getTheoreticalSpeed());
		}
		if (newCapacity == this.capacity && newStress == this.stress) {
			return;
		}
		this.capacity = newCapacity;
		this.stress = newStress;
		for (TileEntityKinetic member : new ArrayList<>(this.members.keySet())) {
			member.updateFromNetwork(this.capacity, this.stress, this.size());
		}
	}

	public float getCapacity() {
		return this.capacity;
	}

	public float getStress() {
		return this.stress;
	}

	public int size() {
		return this.unloadedMembers + this.members.size();
	}
}
