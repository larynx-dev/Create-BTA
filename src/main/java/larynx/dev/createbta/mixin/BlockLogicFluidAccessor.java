package larynx.dev.createbta.mixin;

import net.minecraft.core.block.BlockLogicFluid;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;
import org.joml.Vector3dc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value = BlockLogicFluid.class, remap = false)
public interface BlockLogicFluidAccessor {
	@Invoker("getFlow")
	Vector3dc createbta$getFlow(WorldSource world, TilePosc tilePos);
}
