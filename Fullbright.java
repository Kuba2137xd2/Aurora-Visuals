package com.aurora.visuals.features;

import com.aurora.visuals.Modules;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

/** Lokalny efekt widzenia w ciemności, bez ikonki i cząsteczek. Serwer o nim nie wie. */
public final class Fullbright {
	public static void tick(MinecraftClient client) {
		if (client.player == null) return;
		StatusEffectInstance current = client.player.getStatusEffect(StatusEffects.NIGHT_VISION);
		if (Modules.FULLBRIGHT.enabled) {
			if (current == null) {
				client.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, -1, 0, false, false, false));
			}
		} else if (current != null && current.isInfinite() && !current.shouldShowIcon()) {
			// Usuwamy tylko efekt dodany przez nas, nie prawdziwą miksturę.
			client.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
		}
	}

	private Fullbright() {
	}
}
