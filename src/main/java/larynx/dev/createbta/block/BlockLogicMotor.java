package larynx.dev.createbta.block;

import larynx.dev.createbta.item.ItemGauge;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.material.Material;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** Creative only source of rotation, interacting with it cycles through the speeds. */
public class BlockLogicMotor extends BlockLogicFacingKinetic {
	public BlockLogicMotor(@NotNull Block<?> block, @NotNull Material material) {
		super(block, material);
	}

	@Override
	public boolean hasShaftTowards(int data, Side side) {
		return side == getFacing(data);
	}

	@Override
	public float getStressCapacity() {
		return 16384;
	}

	@Override
	public boolean onInteracted(@NotNull World world, @NotNull TilePosc tilePos, @NotNull Player player, @Nullable Side side, double xHit, double yHit) {
		if (ItemGauge.isHeldBy(player)) {
			return false;
		}
		if (!world.isClientSide && world.getTileEntity(tilePos) instanceof TileEntityMotor motor) {
			motor.cycleSpeed(player.isSneaking());
			player.sendStatusMessage((int) motor.getGeneratedSpeed() + " RPM");
		}
		return true;
	}
}
