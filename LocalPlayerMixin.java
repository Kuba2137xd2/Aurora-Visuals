package com.aurora.visuals.mixin;

import com.aurora.visuals.features.ItemLock;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientPlayerEntity.class)
public abstract class LocalPlayerMixin {
	@Inject(method = "dropSelectedItem", at = @At("HEAD"), cancellable = true)
	private void aurora$lockDrop(boolean entireStack, CallbackInfoReturnable<Boolean> cir) {
		if (ItemLock.isSelectedSlotLocked()) cir.setReturnValue(false);
	}
}
