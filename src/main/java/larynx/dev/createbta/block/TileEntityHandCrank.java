package larynx.dev.createbta.block;

import com.mojang.nbt.tags.CompoundTag;
import larynx.dev.createbta.kinetics.TileEntityGenerator;
import org.jetbrains.annotations.NotNull;

public class TileEntityHandCrank extends TileEntityGenerator {
	private static final int SPEED = 32;
	private static final int TURN_TICKS = 10;

	private int remainingTicks;
	private boolean backwards;

	public void turn(boolean backwards) {
		boolean changed = this.remainingTicks == 0 || this.backwards != backwards;
		this.remainingTicks = TURN_TICKS;
		this.backwards = backwards;
		if (changed) {
			this.updateGeneratedRotation();
		}
	}

	@Override
	public void tick() {
		super.tick();
		if (this.worldObj != null && !this.worldObj.isClientSide && this.remainingTicks > 0 && --this.remainingTicks == 0) {
			this.updateGeneratedRotation();
		}
	}

	@Override
	public float getGeneratedSpeed() {
		if (this.remainingTicks == 0) {
			return 0;
		}
		return this.backwards ? -SPEED : SPEED;
	}

	@Override
	public void writeAdditionalData(@NotNull CompoundTag tag) {
		super.writeAdditionalData(tag);
		tag.putInt("RemainingTicks", this.remainingTicks);
		tag.putBoolean("Backwards", this.backwards);
	}

	@Override
	public void readAdditionalData(@NotNull CompoundTag tag) {
		super.readAdditionalData(tag);
		this.remainingTicks = tag.getInteger("RemainingTicks");
		this.backwards = tag.getBoolean("Backwards");
	}
}
