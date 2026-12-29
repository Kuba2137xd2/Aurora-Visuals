package com.aurora.visuals.mixin;

import com.aurora.visuals.Modules;
import com.aurora.visuals.features.Hitboxes;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.debug.DebugRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DebugRenderer.class)
public abstract class DebugRendererMixin {
	@Inject(method = "render", at = @At("HEAD"))
	private void aurora$hitboxes(Frustum frustum, double cameraX, double cameraY, double cameraZ, float tickProgress, CallbackInfo ci) {
		if (Modules.HITBOXES.enabled) Hitboxes.draw(tickProgress);
	}
}
