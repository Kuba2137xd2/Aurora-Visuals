package com.aurora.visuals.features;

import com.aurora.visuals.AuroraClient;
import com.aurora.visuals.Config;
import com.aurora.visuals.Modules;
import com.aurora.visuals.mixin.HandledScreenAccessor;
import com.aurora.visuals.ui.Theme;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.slot.Slot;

public final class ItemLock {
	public static void register() {
		ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
			if (!(screen instanceof HandledScreen<?>)) return;
			ScreenKeyboardEvents.afterKeyPress(screen).register((current, input) -> {
				if (!Modules.ITEM_LOCK.enabled || !AuroraClient.lockKey.matchesKey(input)) return;
				Slot slot = ((HandledScreenAccessor) current).aurora$getFocusedSlot();
				if (slot == null || !(slot.inventory instanceof PlayerInventory)) return;
				int index = slot.getIndex();
				if (!Config.LOCKED_SLOTS.remove(index)) Config.LOCKED_SLOTS.add(index);
				Config.save();
			});
		});

		// Blokada zamiany z drugą ręką (klawisz F).
		ClientTickEvents.START_CLIENT_TICK.register(client -> {
			if (client.player == null || client.currentScreen != null) return;
			if (isLocked(client.player.getInventory().getSelectedSlot()) || isLocked(PlayerInventory.OFF_HAND_SLOT)) {
				while (client.options.swapHandsKey.wasPressed()) {
					// pochłaniamy naciśnięcie
				}
			}
		});
	}

	public static boolean isLocked(int inventoryIndex) {
		return Modules.ITEM_LOCK.enabled && Config.LOCKED_SLOTS.contains(inventoryIndex);
	}

	public static boolean isLocked(Slot slot) {
		return slot != null && slot.inventory instanceof PlayerInventory && isLocked(slot.getIndex());
	}

	public static boolean isSelectedSlotLocked() {
		MinecraftClient client = MinecraftClient.getInstance();
		return client.player != null && isLocked(client.player.getInventory().getSelectedSlot());
	}

	/** Mała kłódka w rogu slotu. */
	public static void drawMarker(DrawContext context, int x, int y) {
		context.createNewRootLayer();
		context.fill(x + 11, y, x + 15, y + 1, Theme.accent());
		context.fill(x + 11, y + 1, x + 12, y + 3, Theme.accent());
		context.fill(x + 14, y + 1, x + 15, y + 3, Theme.accent());
		context.fill(x + 10, y + 3, x + 16, y + 7, Theme.accent());
	}

	private ItemLock() {
	}
}
