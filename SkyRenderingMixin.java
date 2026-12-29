package com.aurora.visuals.mixin;

import com.aurora.visuals.Modules;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.SkyRendering;
import net.minecraft.client.render.state.SkyRenderState;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRendering.class)
public abstract class SkyRenderingMixin {
	@Inject(method = "updateRenderState", at = @At("RETURN"))
	private void aurora$skyColor(ClientWorld world, float tickProgress, Camera camera, SkyRenderState state, CallbackInfo ci) {
		if (!Modules.SKY.enabled) return;
		int[] colors = {0xFF17B8AE, 0xFF0B1030, 0xFFE8774A, 0xFFF29AC2, 0xFF6B4FC4};
		state.skyColor = colors[Modules.SKY_COLOR.index()];
	}
}
