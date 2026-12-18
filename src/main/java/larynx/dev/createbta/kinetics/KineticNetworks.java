package larynx.dev.createbta.kinetics;

import net.minecraft.core.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

public final class KineticNetworks {
	private static final Map<World, Map<Long, KineticNetwork>> NETWORKS = new WeakHashMap<>();

	private KineticNetworks() {
	}

	public static KineticNetwork getOrCreate(World world, long id) {
		return NETWORKS.computeIfAbsent(world, w -> new HashMap<>()).computeIfAbsent(id, KineticNetwork::new);
	}

	static void discard(@Nullable World world, KineticNetwork network) {
		Map<Long, KineticNetwork> networks = NETWORKS.get(world);
		if (networks != null) {
			networks.remove(network.id, network);
		}
	}

	public static int count(World world) {
		Map<Long, KineticNetwork> networks = NETWORKS.get(world);
		return networks == null ? 0 : networks.size();
	}
}
