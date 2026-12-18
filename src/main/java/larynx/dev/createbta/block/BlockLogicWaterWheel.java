package larynx.dev.createbta.block;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.material.Material;
import org.jetbrains.annotations.NotNull;

public class BlockLogicWaterWheel extends BlockLogicShaft {
	public BlockLogicWaterWheel(@NotNull Block<?> block, @NotNull Material material) {
		super(block, material, 0, 0);
	}

	@Override
	public float getStressCapacity() {
		return 32;
	}
}
