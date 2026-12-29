package com.aurora.visuals.mixin;

import com.aurora.visuals.Modules;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ShieldItem;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin {
	@Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
	private void aurora$move(AbstractClientPlayerEntity player, float tickProgress, float pitch, Hand hand, float swingProgress,
			ItemStack item, float equipProgress, MatrixStack matrices, OrderedRenderCommandQueue queue, int light, CallbackInfo ci) {
		matrices.push();
		Arm arm = hand == Hand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
		float side = arm == Arm.RIGHT ? 1f : -1f;

		if (Modules.ITEM_POSITION.enabled && !item.isEmpty()) {
			float x = side * Modules.ITEM_X.getFloat();
			float y = Modules.ITEM_Y.getFloat();
			float z = Modules.ITEM_Z.getFloat();
			matrices.translate(x, y, z);
			scaleAround(matrices, side, Modules.ITEM_SCALE.getFloat());
		}
		if (Modules.SHIELD.enabled && item.getItem() instanceof ShieldItem) {
			matrices.translate(0f, -Modules.SHIELD_LOWER.getFloat(), 0f);
			scaleAround(matrices, side, Modules.SHIELD_SCALE.getFloat());
		}
	}

	@Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
	private void aurora$restore(AbstractClientPlayerEntity player, float tickProgress, float pitch, Hand hand, float swingProgress,
			ItemStack item, float equipProgress, MatrixStack matrices, OrderedRenderCommandQueue queue, int light, CallbackInfo ci) {
		matrices.pop();
	}

	/** Skaluje wokół miejsca, w którym normalnie znajduje się ręka. */
	private static void scaleAround(MatrixStack matrices, float side, float scale) {
		matrices.translate(side * 0.56f, -0.52f, -0.72f);
		matrices.scale(scale, scale, scale);
		matrices.translate(-side * 0.56f, 0.52f, 0.72f);
	}
}
