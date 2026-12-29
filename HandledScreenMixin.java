package com.aurora.visuals.mixin;

import com.aurora.visuals.Modules;
import com.aurora.visuals.features.ItemBackground;
import com.aurora.visuals.features.ItemLock;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HandledScreen.class)
public abstract class HandledScreenMixin {
	@Inject(method = "drawSlot", at = @At("HEAD"))
	private void aurora$background(DrawContext context, Slot slot, int mouseX, int mouseY, CallbackInfo ci) {
		if (Modules.ITEM_BACKGROUNDS.enabled) ItemBackground.draw(context, slot.getStack(), slot.x, slot.y);
	}

	@Inject(method = "drawSlot", at = @At("TAIL"))
	private void aurora$lockMarker(DrawContext context, Slot slot, int mouseX, int mouseY, CallbackInfo ci) {
		if (ItemLock.isLocked(slot)) ItemLock.drawMarker(context, slot.x, slot.y);
	}

	// Blokuje przenoszenie, wyrzucanie i zamianę zablokowanych slotów.
	@Inject(method = "onMouseClick(Lnet/minecraft/screen/slot/Slot;IILnet/minecraft/screen/slot/SlotActionType;)V",
			at = @At("HEAD"), cancellable = true)
	private void aurora$lockClick(Slot slot, int slotId, int button, SlotActionType action, CallbackInfo ci) {
		if (ItemLock.isLocked(slot) || (action == SlotActionType.SWAP && ItemLock.isLocked(button))) ci.cancel();
	}
}
