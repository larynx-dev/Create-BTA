package larynx.dev.createbta.block;

import larynx.dev.createbta.kinetics.CogSize;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.material.Material;
import org.jetbrains.annotations.NotNull;

public class BlockLogicCogwheel extends BlockLogicShaft {
	private final CogSize size;

	public BlockLogicCogwheel(@NotNull Block<?> block, @NotNull Material material, CogSize size) {
		super(block, material, 1 / 16.0, 5 / 16.0);
		this.size = size;
	}

	@Override
	public CogSize getCogSize() {
		return this.size;
	}
}
