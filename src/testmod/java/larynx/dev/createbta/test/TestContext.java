package larynx.dev.createbta.test;

import com.mojang.nbt.tags.CompoundTag;
import larynx.dev.createbta.block.TileEntityMotor;
import larynx.dev.createbta.kinetics.TileEntityKinetic;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogicAxisAligned;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.block.entity.TileEntityDispatcher;
import net.minecraft.core.util.helper.Axis;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;

import java.util.ArrayList;
import java.util.List;

/** Places blocks relative to the area of a test and checks on them later. */
public final class TestContext {
	public final World world;
	private final TilePos origin;
	private final List<Step> steps = new ArrayList<>();

	TestContext(World world, TilePos origin) {
		this.world = world;
		this.origin = origin;
	}

	record Step(int delay, Runnable action) {
	}

	/** Queues an action that runs the given amount of ticks after the previous one. */
	public TestContext after(int ticks, Runnable action) {
		this.steps.add(new Step(ticks, action));
		return this;
	}

	List<Step> steps() {
		return this.steps;
	}

	public TilePos pos(int x, int y, int z) {
		return new TilePos(this.origin.x + x, this.origin.y + y, this.origin.z + z);
	}

	public void set(int x, int y, int z, Block<?> block, int data) {
		this.world.setBlockTypeDataNotify(this.pos(x, y, z), block, data);
	}

	public void set(int x, int y, int z, Block<?> block, Axis axis) {
		this.set(x, y, z, block, BlockLogicAxisAligned.axisToMeta(axis));
	}

	public void set(int x, int y, int z, Block<?> block, Side facing) {
		this.set(x, y, z, block, facing.id);
	}

	public void remove(int x, int y, int z) {
		this.set(x, y, z, Blocks.AIR, 0);
	}

	public void motorSpeed(int x, int y, int z, int speed) {
		((TileEntityMotor) this.world.getTileEntity(this.pos(x, y, z))).setGeneratedSpeed(speed);
	}

	/** Writes the tile entities of an area to NBT, unloads them and puts freshly loaded ones in their place. */
	public void reload(int x0, int y0, int z0, int x1, int y1, int z1) {
		List<CompoundTag> saved = new ArrayList<>();
		for (int x = x0; x <= x1; x++) {
			for (int y = y0; y <= y1; y++) {
				for (int z = z0; z <= z1; z++) {
					CompoundTag tag = new CompoundTag();
					TileEntity te = this.kinetic(x, y, z);
					te.writeToNBT(tag);
					saved.add(tag);
					// Same as what a chunk does with its tile entities when it unloads
					te.invalidate();
					this.world.tileEntityList.remove(te);
				}
			}
		}
		for (CompoundTag tag : saved) {
			TileEntity te = TileEntityDispatcher.createAndLoadEntity(tag);
			this.world.setTileEntity(new TilePos(te.tilePos), te);
		}
	}

	public TileEntityKinetic kinetic(int x, int y, int z) {
		if (this.world.getTileEntity(this.pos(x, y, z)) instanceof TileEntityKinetic te) {
			return te;
		}
		throw new AssertionError("No kinetic block at " + x + " " + y + " " + z);
	}

	public void assertSpeed(int x, int y, int z, float expected) {
		float speed = this.kinetic(x, y, z).getSpeed();
		if (Math.abs(speed - expected) > 1e-3) {
			throw new AssertionError("Expected " + expected + " RPM at " + x + " " + y + " " + z + " but got " + speed);
		}
	}

	public void assertBlock(int x, int y, int z, Block<?> expected) {
		Block<?> block = this.world.getBlockType(this.pos(x, y, z));
		if (block != expected) {
			throw new AssertionError("Expected " + expected.getKey() + " at " + x + " " + y + " " + z + " but got " + block.getKey());
		}
	}

	public void assertTrue(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
