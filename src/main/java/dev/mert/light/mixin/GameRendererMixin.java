package dev.mert.light.mixin;

import dev.mert.light.LightConfig;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
	// Hasar alinca ekranin sallanmasini engeller.
	@Inject(method = "bobHurt", at = @At("HEAD"), cancellable = true)
	private void light$noShake(CallbackInfo ci) {
		if (LightConfig.noShake) {
			ci.cancel();
		}
	}
}
