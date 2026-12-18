package larynx.dev.createbta.block;

import com.mojang.nbt.tags.CompoundTag;
import larynx.dev.createbta.kinetics.TileEntityKinetic;
import net.minecraft.core.entity.EntityItem;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.world.World;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.primitives.AABBd;

public class TileEntityMillstone extends TileEntityKinetic {
	/** Grinding one item takes this many ticks at one RPM. */
	private static final int WORK_PER_ITEM = 1600;

	private @Nullable ItemStack input;
	private @Nullable ItemStack output;
	private float progress;

	@Override
	public void tick() {
		super.tick();
		if (this.worldObj == null || this.worldObj.isClientSide || this.isInvalid() || this.getSpeed() == 0) {
			return;
		}
		this.collectItems();
		ItemStack result = MillingRecipes.find(this.input);
		if (result == null || !this.canOutput(result)) {
			this.progress = 0;
			return;
		}
		this.progress += Math.abs(this.getSpeed());
		if (this.progress < WORK_PER_ITEM) {
			return;
		}
		this.progress = 0;
		if (--this.input.stackSize <= 0) {
			this.input = null;
		}
		if (this.output == null) {
			this.output = result;
		} else {
			this.output.stackSize += result.stackSize;
		}
		this.sync();
	}

	private boolean canOutput(ItemStack result) {
		return this.output == null
			|| this.output.canStackWith(result) && this.output.stackSize + result.stackSize <= this.output.getMaxStackSize();
	}

	/** Picks up items that were dropped onto the millstone. */
	private void collectItems() {
		AABBd above = new AABBd(
			this.tilePos.x, this.tilePos.y + 1, this.tilePos.z,
			this.tilePos.x + 1, this.tilePos.y + 1.5, this.tilePos.z + 1
		);
		for (EntityItem entity : this.worldObj.getEntitiesWithinAABB(EntityItem.class, above)) {
			if (!entity.removed && entity.item != null && this.insert(entity.item) && entity.item.stackSize <= 0) {
				entity.remove();
			}
		}
	}

	/** Takes as much of the stack as fits, the remainder stays in it. */
	public boolean insert(ItemStack stack) {
		if (MillingRecipes.find(stack) == null) {
			return false;
		}
		if (this.input == null) {
			this.input = stack.splitStack(Math.min(stack.stackSize, stack.getMaxStackSize()));
		} else {
			int amount = this.input.canStackWith(stack)
				? Math.min(stack.stackSize, this.input.getMaxStackSize() - this.input.stackSize) : 0;
			if (amount <= 0) {
				return false;
			}
			this.input.stackSize += amount;
			stack.stackSize -= amount;
		}
		this.sync();
		return true;
	}

	void interact(Player player) {
		ItemStack held = player.getHeldItem();
		if (held != null && this.insert(held)) {
			if (held.stackSize <= 0) {
				player.inventory.setItem(player.inventory.getCurrentSlot(), null);
			}
			return;
		}
		ItemStack taken = this.output != null ? this.output : this.input;
		if (taken == null) {
			return;
		}
		if (this.output != null) {
			this.output = null;
		} else {
			this.input = null;
		}
		player.inventory.insertItem(taken, true);
		if (taken.stackSize > 0) {
			this.worldObj.dropItem(this.tilePos, taken);
		}
		this.sync();
	}

	public @Nullable ItemStack getInput() {
		return this.input;
	}

	public @Nullable ItemStack getOutput() {
		return this.output;
	}

	@Override
	public void dropContents(World world, int x, int y, int z) {
		if (this.input != null) {
			world.dropItem(x, y, z, this.input);
			this.input = null;
		}
		if (this.output != null) {
			world.dropItem(x, y, z, this.output);
			this.output = null;
		}
	}

	@Override
	public void writeAdditionalData(@NotNull CompoundTag tag) {
		super.writeAdditionalData(tag);
		tag.putFloat("Progress", this.progress);
		if (this.input != null) {
			tag.putCompound("Input", this.input.writeToNBT(new CompoundTag()));
		}
		if (this.output != null) {
			tag.putCompound("Output", this.output.writeToNBT(new CompoundTag()));
		}
	}

	@Override
	public void readAdditionalData(@NotNull CompoundTag tag) {
		super.readAdditionalData(tag);
		this.progress = tag.getFloat("Progress");
		this.input = tag.containsKey("Input") ? ItemStack.readItemStackFromNbt(tag.getCompound("Input")) : null;
		this.output = tag.containsKey("Output") ? ItemStack.readItemStackFromNbt(tag.getCompound("Output")) : null;
	}
}
