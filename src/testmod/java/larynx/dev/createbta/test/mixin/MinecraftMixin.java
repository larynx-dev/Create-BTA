package larynx.dev.createbta.test.mixin;

import larynx.dev.createbta.test.Showcase;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Minecraft.class, remap = false)
public abstract class MinecraftMixin {
	@Unique
	private final Showcase createbta$showcase = new Showcase();

	@Inject(method = "runTick", at = @At("TAIL"))
	private void createbta$tick(CallbackInfo ci) {
		if (Boolean.getBoolean("createbta.showcase")) {
			this.createbta$showcase.tick((Minecraft) (Object) this);
		}
	}

	@Inject(method = "screenshotListener", at = @At("HEAD"))
	private void createbta$frameDone(CallbackInfo ci) {
		this.createbta$showcase.frameDone((Minecraft) (Object) this);
	}
}
