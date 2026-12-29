package com.aurora.visuals.mixin;

import com.aurora.visuals.Modules;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
	@Inject(method = "hasGlint", at = @At("HEAD"), cancellable = true)
	private void aurora$glint(CallbackInfoReturnable<Boolean> cir) {
		if (Modules.ENCHANT_GLINT.enabled) cir.setReturnValue(Modules.GLINT_MODE.index() == 1);
	}
}
