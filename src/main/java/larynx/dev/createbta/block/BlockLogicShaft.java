package larynx.dev.createbta.block;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.material.Material;
import net.minecraft.core.util.helper.Axis;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;
import org.jetbrains.annotations.NotNull;
import org.joml.primitives.AABBd;
import org.joml.primitives.AABBdc;

public class BlockLogicShaft extends BlockLogicKinetic {
	private final AABBdc[] boundsByAxis = new AABBdc[3];

	public BlockLogicShaft(@NotNull Block<?> block, @NotNull Material material) {
		this(block, material, 5 / 16.0, 0);
	}

	/**
	 * @param radial margin around the rotation axis
	 * @param axial  margin at both ends of the rotation axis
	 */
	protected BlockLogicShaft(@NotNull Block<?> block, @NotNull Material material, double radial, double axial) {
		super(block, material);
		this.boundsByAxis[0] = new AABBd(axial, radial, radial, 1 - axial, 1 - radial, 1 - radial);
		this.boundsByAxis[1] = new AABBd(radial, axial, radial, 1 - radial, 1 - axial, 1 - radial);
		this.boundsByAxis[2] = new AABBd(radial, radial, axial, 1 - radial, 1 - radial, 1 - axial);
	}

	@NotNull
	@Override
	public AABBdc getBoundsFromState(@NotNull WorldSource source, @NotNull TilePosc tilePos) {
		Axis axis = this.getRotationAxis(source.getBlockData(tilePos));
		return this.boundsByAxis[axis.xyzIndex];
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
