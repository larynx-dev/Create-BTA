package larynx.dev.createbta.block;

import larynx.dev.createbta.kinetics.KineticBlock;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.block.material.Material;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.enums.PlacementMode;
import net.minecraft.core.util.helper.Axis;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import org.jetbrains.annotations.NotNull;

/** Base for kinetic blocks pointing in one of the six directions, with a shaft on the back. */
public abstract class BlockLogicFacingKinetic extends BlockLogic implements KineticBlock {
	public static final int MASK_DIRECTION = 7;

	protected BlockLogicFacingKinetic(@NotNull Block<?> block, @NotNull Material material) {
		super(block, material);
	}

	public static Side getFacing(int data) {
		int id = data & MASK_DIRECTION;
		return id < Side.sides.length ? Side.sides[id] : Side.TOP;
	}

	@Override
	public Axis getRotationAxis(int data) {
		return getFacing(data).axis();
	}

	@Override
	public boolean hasShaftTowards(int data, Side side) {
		return side == getFacing(data).opposite();
	}

	@Override
	public void onPlacedByMob(@NotNull World world, @NotNull TilePosc tilePos, @NotNull Side side, @NotNull Mob mob, double xHit, double yHit) {
		world.setBlockDataNotify(tilePos, mob.getPlacementDirection(side, PlacementMode.FACING).side().opposite().id);
	}

	@Override
	public void onPlacedOnSide(@NotNull World world, @NotNull TilePosc tilePos, @NotNull Side side, double xHit, double yHit) {
		world.setBlockDataNotify(tilePos, side.id);
	}

	@Override
	public void onRemoved(@NotNull World world, @NotNull TilePosc tilePos, int data) {
		BlockLogicKinetic.detach(world, tilePos);
		super.onRemoved(world, tilePos, data);
	}
}
