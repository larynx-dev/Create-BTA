package larynx.dev.createbta.test.mixin;

import larynx.dev.createbta.test.TestRunner;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = MinecraftServer.class, remap = false)
public abstract class MinecraftServerMixin {
	@Unique
	private final TestRunner createbta$tests = new TestRunner();

	@Inject(method = "doTick", at = @At("TAIL"))
	private void createbta$runTests(CallbackInfo ci) {
		MinecraftServer server = (MinecraftServer) (Object) this;
		if (this.createbta$tests.tick(server.getDimensionWorld(0))) {
			server.initiateShutdown();
		}
	}
}
