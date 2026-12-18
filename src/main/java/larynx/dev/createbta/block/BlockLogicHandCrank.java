package larynx.dev.createbta.block;

import larynx.dev.createbta.item.ItemGauge;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.material.Material;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.primitives.AABBd;
import org.joml.primitives.AABBdc;

public class BlockLogicHandCrank extends BlockLogicFacingKinetic {
	private final AABBdc[] boundsBySide = new AABBdc[6];

	public BlockLogicHandCrank(@NotNull Block<?> block, @NotNull Material material) {
		super(block, material);
		for (Side side : Side.sides) {
			this.boundsBySide[side.id] = new AABBd(
				side.offsetX() < 0 ? 0.375 : side.offsetX() > 0 ? 0 : 0.125,
				side.offsetY() < 0 ? 0.375 : side.offsetY() > 0 ? 0 : 0.125,
				side.offsetZ() < 0 ? 0.375 : side.offsetZ() > 0 ? 0 : 0.125,
				side.offsetX() > 0 ? 0.625 : side.offsetX() < 0 ? 1 : 0.875,
				side.offsetY() > 0 ? 0.625 : side.offsetY() < 0 ? 1 : 0.875,
				side.offsetZ() > 0 ? 0.625 : side.offsetZ() < 0 ? 1 : 0.875
			);
		}
	}

	@Override
	public float getStressCapacity() {
		return 8;
	}

	/** Sticks out of the clicked side. */
	@Override
	public void onPlacedByMob(@NotNull World world, @NotNull TilePosc tilePos, @NotNull Side side, @NotNull Mob mob, double xHit, double yHit) {
		this.onPlacedOnSide(world, tilePos, side, xHit, yHit);
	}

	@Override
	public boolean onInteracted(@NotNull World world, @NotNull TilePosc tilePos, @NotNull Player player, @Nullable Side side, double xHit, double yHit) {
		if (ItemGauge.isHeldBy(player)) {
			return false;
		}
		if (!world.isClientSide && world.getTileEntity(tilePos) instanceof TileEntityHandCrank crank) {
			crank.turn(player.isSneaking());
		}
		return true;
	}

	@NotNull
	@Override
	public AABBdc getBoundsFromState(@NotNull WorldSource source, @NotNull TilePosc tilePos) {
		return this.boundsBySide[getFacing(source.getBlockData(tilePos)).id];
	}

	@Override
	public boolean isSolidRender() {
		return false;
	}

	@Override
	public boolean isCubeShaped() {
		return false;
	}
}
