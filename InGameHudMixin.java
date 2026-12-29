package com.aurora.visuals.mixin;

import com.aurora.visuals.Modules;
import com.aurora.visuals.features.ItemBackground;
import com.aurora.visuals.features.ItemLock;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public abstract class InGameHudMixin {
	@Inject(method = "renderOverlay", at = @At("HEAD"), cancellable = true)
	private void aurora$pumpkin(DrawContext context, Identifier texture, float opacity, CallbackInfo ci) {
		if (Modules.PUMPKIN_VIEW.enabled && texture.getPath().contains("pumpkin")) ci.cancel();
	}

	@Inject(method = "renderHotbarItem", at = @At("HEAD"))
	private void aurora$background(DrawContext context, int x, int y, RenderTickCounter tickCounter,
			PlayerEntity player, ItemStack stack, int seed, CallbackInfo ci) {
		if (Modules.ITEM_BACKGROUNDS.enabled) ItemBackground.draw(context, stack, x, y);
	}

	@Inject(method = "renderHotbarItem", at = @At("RETURN"))
	private void aurora$lockMarker(DrawContext context, int x, int y, RenderTickCounter tickCounter,
			PlayerEntity player, ItemStack stack, int seed, CallbackInfo ci) {
		// seed 1..9 to sloty hotbara (0..8), druga ręka ma seed 10.
		int index = seed >= 1 && seed <= 9 ? seed - 1 : 40;
		if (ItemLock.isLocked(index)) ItemLock.drawMarker(context, x, y);
	}
}
