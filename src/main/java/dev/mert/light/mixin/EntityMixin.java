package dev.mert.light.mixin;

import dev.mert.light.LightClient;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class EntityMixin {
	@Inject(method = "getTeamColor", at = @At("HEAD"), cancellable = true)
	private void light$color(CallbackInfoReturnable<Integer> cir) {
		if (LightClient.isGlowing((Entity) (Object) this)) {
			cir.setReturnValue(LightClient.PURPLE);
		}
	}
}
