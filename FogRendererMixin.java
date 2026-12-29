package com.aurora.visuals.mixin;

import com.aurora.visuals.Modules;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.fog.FogRenderer;
import net.minecraft.entity.effect.StatusEffects;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(FogRenderer.class)
public abstract class FogRendererMixin {
	// Argumenty: 0 bufor, 1 pozycja, 2 kolor, 3-4 mgła otoczenia (start, koniec),
	// 5-6 mgła zasięgu widzenia (start, koniec), 7 niebo, 8 chmury.
	@ModifyArgs(
			method = "applyFog(Lnet/minecraft/client/render/Camera;ILnet/minecraft/client/render/RenderTickCounter;FLnet/minecraft/client/world/ClientWorld;)Lorg/joml/Vector4f;",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/fog/FogRenderer;applyFog(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V"))
	private void aurora$fog(Args args) {
		MinecraftClient client = MinecraftClient.getInstance();
		CameraSubmersionType submersion = client.gameRenderer.getCamera().getSubmersionType();

		if (submersion == CameraSubmersionType.WATER) {
			if (Modules.CLEAR_WATER.enabled) push(args, 512f);
			return;
		}
		if (submersion == CameraSubmersionType.LAVA) {
			if (Modules.CLEAR_LAVA.enabled) push(args, 96f);
			return;
		}
		if (!Modules.FOG.enabled || submersion == CameraSubmersionType.POWDER_SNOW) return;
		// Nie usuwamy ślepoty ani ciemności.
		if (client.player == null || client.player.hasStatusEffect(StatusEffects.BLINDNESS)
				|| client.player.hasStatusEffect(StatusEffects.DARKNESS)) return;

		int color = Modules.FOG_COLOR.index();
		if (color > 0) {
			float[][] colors = {{0.10f, 0.62f, 0.60f}, {0.55f, 0.58f, 0.62f}, {0.36f, 0.24f, 0.58f}};
			Vector4f fog = args.get(2);
			fog.set(colors[color - 1][0], colors[color - 1][1], colors[color - 1][2], fog.w);
		}

		int distance = Modules.FOG_DISTANCE.index();
		if (distance == 0) {
			push(args, 100000f);
			args.set(5, 100000f);
			args.set(6, 100001f);
		} else {
			args.set(3, distance == 1 ? 64f : 4f);
			args.set(4, distance == 1 ? 256f : 48f);
		}
	}

	/** Odsuwa mgłę otoczenia tak, żeby nie zasłaniała widoku. */
	private static void push(Args args, float end) {
		args.set(3, end * 0.5f);
		args.set(4, end);
	}
}
