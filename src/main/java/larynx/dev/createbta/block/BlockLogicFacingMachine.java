package larynx.dev.createbta.block;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.material.Material;
import org.jetbrains.annotations.NotNull;

/** A machine working on whatever is in front of it, driven from the back. */
public class BlockLogicFacingMachine extends BlockLogicFacingKinetic {
	private final float stressImpact;

	public BlockLogicFacingMachine(@NotNull Block<?> block, @NotNull Material material, float stressImpact) {
		super(block, material);
		this.stressImpact = stressImpact;
	}

	@Override
	public float getStressImpact() {
		return this.stressImpact;
	}
}
