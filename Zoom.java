package com.aurora.visuals.features;

import com.aurora.visuals.AuroraClient;
import com.aurora.visuals.Modules;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Util;

public final class Zoom {
	private static boolean active;
	private static boolean previousSmooth;
	private static float current = 1f;
	private static long lastFrame;

	public static void tick(MinecraftClient client) {
		boolean wanted = Modules.ZOOM.enabled && client.currentScreen == null && AuroraClient.zoomKey.isPressed();
		if (wanted == active) return;
		active = wanted;
		if (wanted) {
			previousSmooth = client.options.smoothCameraEnabled;
			if (Modules.ZOOM_SMOOTH.index() == 0) client.options.smoothCameraEnabled = true;
		} else {
			client.options.smoothCameraEnabled = previousSmooth;
		}
	}

	/** Mnożnik kąta widzenia, płynnie dążący do celu. */
	public static float fovMultiplier() {
		long now = Util.getMeasuringTimeMs();
		float step = Math.min(1f, (now - lastFrame) / 60f);
		lastFrame = now;
		float target = active ? 1f / Modules.ZOOM_FACTOR.getFloat() : 1f;
		current += (target - current) * step;
		return current;
	}

	private Zoom() {
	}
}
