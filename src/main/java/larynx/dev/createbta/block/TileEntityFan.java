package larynx.dev.createbta.block;

import larynx.dev.createbta.kinetics.TileEntityKinetic;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.pos.TilePos;
import org.joml.primitives.AABBd;

/** Pushes entities away while turning forwards and pulls them in while turning backwards. */
public class TileEntityFan extends TileEntityKinetic {
	private static final int MAX_RANGE = 12;
	private static final double MAX_VELOCITY = 0.6;

	@Override
	public void tick() {
		super.tick();
		// Runs on both sides, players move themselves on their client
		float speed = this.getSpeed();
		if (this.worldObj == null || this.isInvalid() || speed == 0) {
			return;
		}
		Side facing = BlockLogicFacingKinetic.getFacing(this.getKineticData());
		int range = this.findRange(facing, Math.min(MAX_RANGE, 2 + (int) (Math.abs(speed) / 16)));
		if (range == 0) {
			return;
		}
		int dx = facing.offsetX();
		int dy = facing.offsetY();
		int dz = facing.offsetZ();
		TilePos pos = this.tilePos;
		AABBd stream = new AABBd(
			pos.x + (dx < 0 ? -range : Math.max(dx, 0)), pos.y + (dy < 0 ? -range : Math.max(dy, 0)), pos.z + (dz < 0 ? -range : Math.max(dz, 0)),
			pos.x + (dx > 0 ? 1 + range : dx < 0 ? 0 : 1), pos.y + (dy > 0 ? 1 + range : dy < 0 ? 0 : 1), pos.z + (dz > 0 ? 1 + range : dz < 0 ? 0 : 1)
		);
		double force = Math.signum(speed) * Math.min(0.12, 0.03 + Math.abs(speed) / 2048);
		for (Entity entity : this.worldObj.getEntitiesWithinAABB(Entity.class, stream)) {
			if (entity.hasNoPhysics()) {
				continue;
			}
			entity.xd = accelerate(entity.xd, dx * force);
			entity.yd = accelerate(entity.yd, dy * force);
			entity.zd = accelerate(entity.zd, dz * force);
			if (dy != 0) {
				entity.fallDistance = 0;
			}
		}
	}

	/** Never slows down anything that is already faster than the air. */
	private static double accelerate(double velocity, double force) {
		if (force > 0) {
			return Math.max(velocity, Math.min(velocity + force, MAX_VELOCITY));
		}
		return force < 0 ? Math.min(velocity, Math.max(velocity + force, -MAX_VELOCITY)) : velocity;
	}

	private int findRange(Side facing, int max) {
		TilePos pos = new TilePos(this.tilePos);
		for (int i = 0; i < max; i++) {
			pos.add(facing, pos);
			if (!this.worldObj.isBlockLoaded(pos) || this.worldObj.isBlockNormalCube(pos)) {
				return i;
			}
		}
		return max;
	}
}
