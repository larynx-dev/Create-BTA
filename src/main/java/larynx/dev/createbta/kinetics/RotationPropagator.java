package larynx.dev.createbta.kinetics;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.enums.EnumDropCause;
import net.minecraft.core.util.helper.Axis;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Spreads rotation from one component to the next. Based on Create's RotationPropagator,
 * but working through a queue instead of recursing so the length of a shaft isn't limited
 * by the stack.
 */
public final class RotationPropagator {
	public static final float MAX_SPEED = 256;
	private static final int MAX_FLICKER = 128;
	private static final Axis[] AXES = {Axis.X, Axis.Y, Axis.Z};

	private RotationPropagator() {
	}

	public static void handleAdded(TileEntityKinetic te) {
		propagateFrom(te);
	}

	/** Cuts everything loose that was driven by the given component. */
	public static void handleRemoved(TileEntityKinetic te) {
		if (te.getTheoreticalSpeed() == 0) {
			return;
		}
		for (TilePos pos : getPotentialNeighbours(te)) {
			TileEntityKinetic neighbour = getKinetic(te.worldObj, pos);
			if (neighbour != null && neighbour.hasSource() && neighbour.source.equals(te.tilePos)) {
				propagateMissingSource(neighbour, te);
			}
		}
	}

	private static void propagateFrom(TileEntityKinetic start) {
		Deque<TileEntityKinetic> queue = new ArrayDeque<>();
		queue.add(start);
		while (!queue.isEmpty()) {
			TileEntityKinetic current = queue.poll();
			if (!current.isInvalid()) {
				spreadToNeighbours(current, queue);
			}
		}
	}

	private static void spreadToNeighbours(TileEntityKinetic current, Deque<TileEntityKinetic> queue) {
		for (TileEntityKinetic neighbour : getConnectedNeighbours(current)) {
			float currentSpeed = current.getTheoreticalSpeed();
			float neighbourSpeed = neighbour.getTheoreticalSpeed();
			float conveyed = currentSpeed * getSpeedModifier(current, neighbour);
			float received = neighbourSpeed * getSpeedModifier(neighbour, current);
			if (conveyed == 0 && received == 0) {
				continue;
			}

			boolean tooFast = Math.abs(conveyed) > MAX_SPEED || Math.abs(received) > MAX_SPEED;
			boolean opposed = conveyed != 0 && neighbourSpeed != 0 && Math.signum(conveyed) != Math.signum(neighbourSpeed);
			if (tooFast || opposed || current.getFlicker() > MAX_FLICKER) {
				breakComponent(current);
				return;
			}

			// The neighbour is faster, it takes over this component
			if (Math.abs(received) > Math.abs(currentSpeed)) {
				drive(neighbour, current, received);
				queue.add(current);
				return;
			}

			if (Math.abs(conveyed) >= Math.abs(neighbourSpeed)) {
				if (current.network == null || current.network.equals(neighbour.network)) {
					// Looped back into the own network, fine as long as the gear ratios agree
					float tolerance = Math.abs(neighbourSpeed) / 65536f;
					if (Math.abs(conveyed) > Math.abs(neighbourSpeed) + tolerance) {
						breakComponent(current);
						return;
					}
					continue;
				}
				if (current.hasSource() && current.source.equals(neighbour.tilePos)) {
					current.removeSource();
				}
				drive(current, neighbour, conveyed);
				queue.add(neighbour);
			}
		}
	}

	private static void drive(TileEntityKinetic driver, TileEntityKinetic driven, float speed) {
		float previous = driven.getSpeed();
		driven.setSpeed(speed);
		driven.setSource(driver);
		driven.onSpeedChanged(previous);
		driven.sync();
	}

	private static void propagateMissingSource(TileEntityKinetic start, TileEntityKinetic missing) {
		List<TileEntityKinetic> newSources = new ArrayList<>();
		Deque<TileEntityKinetic> queue = new ArrayDeque<>();
		queue.add(start);
		while (!queue.isEmpty()) {
			TileEntityKinetic current = queue.poll();
			List<TileEntityKinetic> neighbours = getConnectedNeighbours(current);
			current.removeSource();
			for (TileEntityKinetic neighbour : neighbours) {
				if (neighbour == missing || neighbour.getTheoreticalSpeed() == 0) {
					continue;
				}
				if (neighbour.hasSource() && neighbour.source.equals(current.tilePos)) {
					queue.add(neighbour);
				} else {
					// Driven from elsewhere, might be able to drive the part that was cut off
					newSources.add(neighbour);
				}
			}
		}
		for (TileEntityKinetic source : newSources) {
			if (!source.isInvalid() && source.getTheoreticalSpeed() != 0) {
				propagateFrom(source);
			}
		}
	}

	static void breakComponent(TileEntityKinetic te) {
		World world = te.worldObj;
		TilePos pos = new TilePos(te.tilePos);
		Block<?> block = world.getBlockType(pos);
		int data = world.getBlockData(pos);
		world.playBlockEvent(pos, 2001, block.id());
		block.dropWithCause(world, EnumDropCause.WORLD, pos, data, te, null);
		world.setBlockTypeNotify(pos, Blocks.AIR);
	}

	// Connections

	public static boolean areConnected(TileEntityKinetic from, TileEntityKinetic to) {
		return getSpeedModifier(from, to) != 0 || getSpeedModifier(to, from) != 0;
	}

	/** Change in rotation on the way from one component to another, zero if they aren't connected. */
	static float getSpeedModifier(TileEntityKinetic from, TileEntityKinetic to) {
		KineticBlock fromBlock = from.getKineticBlock();
		KineticBlock toBlock = to.getKineticBlock();
		if (fromBlock == null || toBlock == null) {
			return 0;
		}
		int dx = to.tilePos.x - from.tilePos.x;
		int dy = to.tilePos.y - from.tilePos.y;
		int dz = to.tilePos.z - from.tilePos.z;

		Side side = getAdjacentSide(dx, dy, dz);
		if (side != null
			&& fromBlock.hasShaftTowards(from.getKineticData(), side)
			&& toBlock.hasShaftTowards(to.getKineticData(), side.opposite())) {
			float out = getShaftModifier(from, side);
			float in = getShaftModifier(to, side.opposite());
			return in == 0 ? 0 : out / in;
		}

		CogSize fromCog = fromBlock.getCogSize();
		CogSize toCog = toBlock.getCogSize();
		if (fromCog == CogSize.NONE || toCog == CogSize.NONE) {
			return 0;
		}
		Axis fromAxis = fromBlock.getRotationAxis(from.getKineticData());
		Axis toAxis = toBlock.getRotationAxis(to.getKineticData());

		if (fromCog == CogSize.LARGE && toCog == CogSize.LARGE) {
			return getCrossedCogModifier(fromAxis, toAxis, dx, dy, dz);
		}
		if (fromAxis != toAxis || choose(fromAxis, dx, dy, dz) != 0) {
			return 0;
		}
		if (fromCog == CogSize.SMALL && toCog == CogSize.SMALL) {
			return side != null ? -1 : 0;
		}
		// Large and small cogs mesh diagonally
		if (Math.abs(dx) + Math.abs(dy) + Math.abs(dz) != 2 || Math.max(Math.abs(dx), Math.max(Math.abs(dy), Math.abs(dz))) != 1) {
			return 0;
		}
		return fromCog == CogSize.LARGE ? -2 : -0.5f;
	}

	/** Two large cogs at a right angle to each other. */
	private static float getCrossedCogModifier(Axis fromAxis, Axis toAxis, int dx, int dy, int dz) {
		if (fromAxis == toAxis) {
			return 0;
		}
		for (Axis axis : AXES) {
			int offset = Math.abs(choose(axis, dx, dy, dz));
			if (offset != (axis == fromAxis || axis == toAxis ? 1 : 0)) {
				return 0;
			}
		}
		return choose(fromAxis, dx, dy, dz) > 0 ^ choose(toAxis, dx, dy, dz) > 0 ? -1 : 1;
	}

	private static float getShaftModifier(TileEntityKinetic te, Side side) {
		return te.hasSource() || te.isSource() ? te.getShaftModifier(side) : 1;
	}

	private static List<TileEntityKinetic> getConnectedNeighbours(TileEntityKinetic te) {
		List<TileEntityKinetic> neighbours = new ArrayList<>();
		for (TilePos pos : getPotentialNeighbours(te)) {
			TileEntityKinetic neighbour = getKinetic(te.worldObj, pos);
			if (neighbour != null && areConnected(te, neighbour)) {
				neighbours.add(neighbour);
			}
		}
		return neighbours;
	}

	private static List<TilePos> getPotentialNeighbours(TileEntityKinetic te) {
		List<TilePos> positions = new ArrayList<>(18);
		TilePos origin = te.tilePos;
		KineticBlock block = te.getKineticBlock();
		boolean diagonals = block != null && block.getCogSize() != CogSize.NONE;
		for (int x = -1; x <= 1; x++) {
			for (int y = -1; y <= 1; y++) {
				for (int z = -1; z <= 1; z++) {
					int distance = Math.abs(x) + Math.abs(y) + Math.abs(z);
					if (distance == 1 || diagonals && distance == 2) {
						positions.add(new TilePos(origin.x + x, origin.y + y, origin.z + z));
					}
				}
			}
		}
		return positions;
	}

	private static @Nullable TileEntityKinetic getKinetic(World world, TilePos pos) {
		// Looking up a tile entity loads its chunk
		if (!pos.inBounds(world) || !world.isBlockLoaded(pos)) {
			return null;
		}
		return world.getTileEntity(pos) instanceof TileEntityKinetic te && !te.isInvalid() ? te : null;
	}

	private static @Nullable Side getAdjacentSide(int dx, int dy, int dz) {
		for (Side side : Side.sides) {
			if (side.offsetX() == dx && side.offsetY() == dy && side.offsetZ() == dz) {
				return side;
			}
		}
		return null;
	}

	private static int choose(Axis axis, int x, int y, int z) {
		return switch (axis) {
			case X -> x;
			case Y -> y;
			case Z -> z;
			default -> 0;
		};
	}
}
