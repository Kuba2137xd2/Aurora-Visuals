package com.aurora.visuals.mixin;

import com.aurora.visuals.Modules;
import com.aurora.visuals.features.Zoom;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
	@Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
	private void aurora$zoom(Camera camera, float tickProgress, boolean changingFov, CallbackInfoReturnable<Float> cir) {
		if (changingFov) cir.setReturnValue(cir.getReturnValueF() * Zoom.fovMultiplier());
	}

	@Inject(method = "tiltViewWhenHurt", at = @At("HEAD"), cancellable = true)
	private void aurora$noHurtCam(CallbackInfo ci) {
		if (Modules.NO_HURT_CAM.enabled) ci.cancel();
	}

	@Inject(method = "bobView", at = @At("HEAD"), cancellable = true)
	private void aurora$noBob(CallbackInfo ci) {
		if (Modules.NO_BOB.enabled) ci.cancel();
	}
}
