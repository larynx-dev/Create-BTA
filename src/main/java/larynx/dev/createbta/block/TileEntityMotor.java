package larynx.dev.createbta.block;

import com.mojang.nbt.tags.CompoundTag;
import larynx.dev.createbta.kinetics.RotationPropagator;
import larynx.dev.createbta.kinetics.TileEntityGenerator;
import org.jetbrains.annotations.NotNull;

public class TileEntityMotor extends TileEntityGenerator {
	private static final int DEFAULT_SPEED = 16;

	private int generatedSpeed = DEFAULT_SPEED;

	@Override
	public float getGeneratedSpeed() {
		return this.generatedSpeed;
	}

	public void setGeneratedSpeed(int speed) {
		int max = (int) RotationPropagator.MAX_SPEED;
		this.generatedSpeed = Math.max(-max, Math.min(max, speed));
		this.updateGeneratedRotation();
	}

	/** Doubles the speed until the limit is reached, then starts over. */
	public void cycleSpeed(boolean reverse) {
		if (reverse) {
			this.setGeneratedSpeed(-this.generatedSpeed);
			return;
		}
		int next = this.generatedSpeed * 2;
		if (Math.abs(next) > RotationPropagator.MAX_SPEED) {
			next = this.generatedSpeed > 0 ? 4 : -4;
		}
		this.setGeneratedSpeed(next);
	}

	@Override
	public void writeAdditionalData(@NotNull CompoundTag tag) {
		super.writeAdditionalData(tag);
		tag.putInt("GeneratedSpeed", this.generatedSpeed);
	}

	@Override
	public void readAdditionalData(@NotNull CompoundTag tag) {
		super.readAdditionalData(tag);
		this.generatedSpeed = tag.getIntegerOrDefault("GeneratedSpeed", DEFAULT_SPEED);
	}
}
