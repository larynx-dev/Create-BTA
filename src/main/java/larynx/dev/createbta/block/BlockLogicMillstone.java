package larynx.dev.createbta.block;

import larynx.dev.createbta.item.ItemGauge;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.material.Material;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** Always upright and driven from below. */
public class BlockLogicMillstone extends BlockLogicKinetic {
	public BlockLogicMillstone(@NotNull Block<?> block, @NotNull Material material) {
		super(block, material);
	}

	@Override
	public boolean hasShaftTowards(int data, Side side) {
		return side == Side.BOTTOM;
	}

	@Override
	public float getStressImpact() {
		return 4;
	}

	@Override
	public void onPlacedByMob(@NotNull World world, @NotNull TilePosc tilePos, @NotNull Side side, @NotNull Mob mob, double xHit, double yHit) {
	}

	@Override
	public void onPlacedOnSide(@NotNull World world, @NotNull TilePosc tilePos, @NotNull Side side, double xHit, double yHit) {
	}

	@Override
	public boolean onInteracted(@NotNull World world, @NotNull TilePosc tilePos, @NotNull Player player, @Nullable Side side, double xHit, double yHit) {
		if (ItemGauge.isHeldBy(player)) {
			return false;
		}
		if (!world.isClientSide && world.getTileEntity(tilePos) instanceof TileEntityMillstone millstone) {
			millstone.interact(player);
		}
		return true;
	}
}
