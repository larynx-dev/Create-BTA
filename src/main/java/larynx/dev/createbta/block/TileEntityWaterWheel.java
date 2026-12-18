package larynx.dev.createbta.block;

import com.mojang.nbt.tags.CompoundTag;
import larynx.dev.createbta.kinetics.KineticBlock;
import larynx.dev.createbta.kinetics.TileEntityGenerator;
import larynx.dev.createbta.mixin.BlockLogicFluidAccessor;
import net.minecraft.core.block.BlockLogicFluid;
import net.minecraft.core.util.helper.Axis;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.pos.TilePos;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3d;

/** Turned by the fluids flowing past its four sides. Based on Create's WaterWheelBlockEntity. */
public class TileEntityWaterWheel extends TileEntityGenerator {
	private static final int SPEED = 8;
	private static final int CHECK_INTERVAL = 20;
	private static final int FALLING = 8;

	private int flow;
	private int countdown;

	@Override
	public void tick() {
		// Fluids change their direction without notifying anybody
		if (this.worldObj != null && !this.worldObj.isClientSide && this.countdown-- <= 0) {
			this.countdown = CHECK_INTERVAL;
			int flow = this.measureFlow();
			if (flow != this.flow) {
				this.flow = flow;
				this.updateGeneratedRotation();
			}
		}
		super.tick();
	}

	private int measureFlow() {
		KineticBlock block = this.getKineticBlock();
		if (block == null) {
			return 0;
		}
		Axis axis = block.getRotationAxis(this.getKineticData());
		int flow = 0;
		for (Side side : Side.sides) {
			if (side.axis() == axis) {
				continue;
			}
			TilePos pos = this.tilePos.add(side, new TilePos());
			if (!this.worldObj.isBlockLoaded(pos) || !(this.worldObj.getBlockType(pos).getLogic() instanceof BlockLogicFluid fluid)) {
				continue;
			}
			Vector3d motion = this.worldObj.getBlockData(pos) >= FALLING
				? new Vector3d(0, -1, 0)
				: new Vector3d(((BlockLogicFluidAccessor) fluid).createbta$getFlow(this.worldObj, pos));
			// Direction in which this side of the wheel moves while turning forwards
			Vector3d forwards = new Vector3d(axis == Axis.X ? 1 : 0, axis == Axis.Y ? 1 : 0, axis == Axis.Z ? 1 : 0)
				.cross(side.offsetX(), side.offsetY(), side.offsetZ());
			double push = motion.dot(forwards);
			if (Math.abs(push) > 0.5) {
				flow += push > 0 ? 1 : -1;
			}
		}
		return flow;
	}

	@Override
	public float getGeneratedSpeed() {
		return this.flow * SPEED;
	}

	@Override
	public void writeAdditionalData(@NotNull CompoundTag tag) {
		super.writeAdditionalData(tag);
		tag.putInt("Flow", this.flow);
	}

	@Override
	public void readAdditionalData(@NotNull CompoundTag tag) {
		super.readAdditionalData(tag);
		this.flow = tag.getInteger("Flow");
	}
}
