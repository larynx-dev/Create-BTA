package larynx.dev.createbta.block;

import larynx.dev.createbta.kinetics.TileEntityKinetic;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogicFluid;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.enums.EnumDropCause;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.pos.TilePos;

public class TileEntityDrill extends TileEntityKinetic {
	/** Breaking a block takes this many ticks per point of hardness at one RPM. */
	private static final float WORK_PER_HARDNESS = 640;

	private float progress;
	private Block<?> target;

	@Override
	public void tick() {
		super.tick();
		if (this.worldObj == null || this.worldObj.isClientSide || this.isInvalid() || this.getSpeed() == 0) {
			return;
		}
		Side facing = BlockLogicFacingKinetic.getFacing(this.getKineticData());
		TilePos pos = this.tilePos.add(facing, new TilePos());
		if (!pos.inBounds(this.worldObj) || !this.worldObj.isBlockLoaded(pos)) {
			return;
		}
		Block<?> block = this.worldObj.getBlockType(pos);
		if (block != this.target) {
			this.target = block;
			this.progress = 0;
		}
		if (block == Blocks.AIR || block.getHardness() < 0 || block.getLogic() instanceof BlockLogicFluid) {
			return;
		}
		this.progress += Math.abs(this.getSpeed());
		if (this.progress < block.getHardness() * WORK_PER_HARDNESS) {
			return;
		}
		this.progress = 0;
		int data = this.worldObj.getBlockData(pos);
		this.worldObj.playBlockEvent(pos, 2001, block.id());
		block.dropWithCause(this.worldObj, EnumDropCause.PROPER_TOOL, pos, data, this.worldObj.getTileEntity(pos), null);
		this.worldObj.setBlockTypeNotify(pos, Blocks.AIR);
	}
}
