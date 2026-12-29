package com.aurora.visuals.mixin;

import com.aurora.visuals.Modules;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public abstract class WorldRendererMixin {
	@Inject(method = "renderClouds", at = @At("HEAD"), cancellable = true)
	private void aurora$hideClouds(CallbackInfo ci) {
		if (Modules.HIDE_CLOUDS.enabled) ci.cancel();
	}
}
