package dev.mert.light.mixin;

import dev.mert.light.LightClient;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public class MinecraftMixin {
	@Inject(method = "shouldEntityAppearGlowing", at = @At("HEAD"), cancellable = true)
	private void light$glow(Entity entity, CallbackInfoReturnable<Boolean> cir) {
		if (LightClient.isGlowing(entity)) {
			cir.setReturnValue(true);
		}
	}
}
