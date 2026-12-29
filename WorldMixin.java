package com.aurora.visuals.mixin;

import com.aurora.visuals.Modules;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(World.class)
public abstract class WorldMixin {
	@Inject(method = "getRainGradient", at = @At("HEAD"), cancellable = true)
	private void aurora$noRain(float tickProgress, CallbackInfoReturnable<Float> cir) {
		// Tylko świat klienta - serwer (także w single player) ma dalej prawdziwą pogodę.
		if (Modules.DISABLE_RAIN.enabled && (Object) this instanceof ClientWorld) cir.setReturnValue(0.0f);
	}
}
