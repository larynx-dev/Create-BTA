package larynx.dev.cogwork.test.mixin;

import larynx.dev.cogwork.test.Showcase;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Minecraft.class, remap = false)
public abstract class MinecraftMixin {
	@Unique
	private final Showcase cogwork$showcase = new Showcase();

	@Inject(method = "runTick", at = @At("TAIL"))
	private void cogwork$tick(CallbackInfo ci) {
		if (Boolean.getBoolean("cogwork.showcase")) {
			this.cogwork$showcase.tick((Minecraft) (Object) this);
		}
	}

	@Inject(method = "screenshotListener", at = @At("HEAD"))
	private void cogwork$frameDone(CallbackInfo ci) {
		this.cogwork$showcase.frameDone((Minecraft) (Object) this);
	}
}
