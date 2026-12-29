package com.aurora.visuals;

import com.aurora.visuals.features.Combat;
import com.aurora.visuals.features.Fullbright;
import com.aurora.visuals.features.Hud;
import com.aurora.visuals.features.ItemLock;
import com.aurora.visuals.features.Zoom;
import com.aurora.visuals.ui.AuroraScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public final class AuroraClient implements ClientModInitializer {
	private static final KeyBinding.Category CATEGORY = KeyBinding.Category.create(Identifier.of("auroravisuals", "main"));
	public static KeyBinding menuKey;
	public static KeyBinding zoomKey;
	public static KeyBinding lockKey;

	@Override
	public void onInitializeClient() {
		Config.load();

		menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.auroravisuals.menu", GLFW.GLFW_KEY_RIGHT_SHIFT, CATEGORY));
		zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.auroravisuals.zoom", GLFW.GLFW_KEY_C, CATEGORY));
		lockKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.auroravisuals.lock", GLFW.GLFW_KEY_L, CATEGORY));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (menuKey.wasPressed()) {
				if (client.currentScreen == null) client.setScreen(new AuroraScreen());
			}
			Zoom.tick(client);
			Combat.tick(client);
			Fullbright.tick(client);
		});
		ClientLifecycleEvents.CLIENT_STOPPING.register(client -> Config.save());

		Hud.register();
		Combat.register();
		ItemLock.register();
	}
}
