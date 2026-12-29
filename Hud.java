package com.aurora.visuals.features;

import com.aurora.visuals.Modules;
import com.aurora.visuals.ui.Theme;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Wszystkie elementy rysowane na ekranie podczas gry. */
public final class Hud {
	private static final EquipmentSlot[] EQUIPMENT = {
			EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET,
			EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND
	};

	public static void register() {
		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Identifier.of("auroravisuals", "hud"), (context, tickCounter) -> {
			MinecraftClient client = MinecraftClient.getInstance();
			if (client.player == null || client.world == null || client.debugHudEntryList.isF3Enabled()) return;

			int y = 4;
			if (Modules.COORDS.enabled) y = coords(context, client, y);
			if (Modules.POTION_HUD.enabled) potions(context, client, y);
			if (Modules.ARMOR_HUD.enabled) armor(context, client);
			if (Modules.INVENTORY_HUD.enabled) inventory(context, client);
			if (Modules.COOLDOWNS.enabled) cooldowns(context, client, tickCounter.getTickProgress(false));
			if (Modules.TARGET_HUD.enabled) Combat.renderTargetHud(context, client);
		});
	}

	private static int coords(DrawContext context, MinecraftClient client, int y) {
		ClientPlayerEntity player = client.player;
		BlockPos pos = BlockPos.ofFloored(player.getX(), player.getY(), player.getZ());
		String biome = client.world.getBiome(pos).getKey()
				.map(key -> key.getValue().getPath().replace('_', ' '))
				.orElse("?");
		List<String> lines = List.of(
				"XYZ " + pos.getX() + " " + pos.getY() + " " + pos.getZ(),
				"Kierunek " + player.getHorizontalFacing().getId(),
				"Biom " + biome);
		return panel(context, client.textRenderer, lines, 4, y);
	}

	private static void potions(DrawContext context, MinecraftClient client, int y) {
		List<String> lines = new ArrayList<>();
		for (StatusEffectInstance effect : client.player.getStatusEffects()) {
			if (!effect.shouldShowIcon()) continue;
			String name = effect.getEffectType().value().getName().getString();
			if (effect.getAmplifier() > 0) name += " " + (effect.getAmplifier() + 1);
			int seconds = effect.getDuration() / 20;
			String time = effect.isInfinite() ? "∞" : String.format("%d:%02d", seconds / 60, seconds % 60);
			lines.add(name + "  " + time);
		}
		if (!lines.isEmpty()) panel(context, client.textRenderer, lines, 4, y);
	}

	private static int panel(DrawContext context, TextRenderer text, List<String> lines, int x, int y) {
		int width = 0;
		for (String line : lines) width = Math.max(width, text.getWidth(line));
		int height = lines.size() * 11 + 7;
		Theme.box(context, x, y, width + 14, height, 0xB00D1317);
		context.fill(x, y + 3, x + 2, y + height - 3, Theme.accent());
		for (int i = 0; i < lines.size(); i++) {
			context.drawTextWithShadow(text, lines.get(i), x + 8, y + 5 + i * 11, Theme.TEXT);
		}
		return y + height + 4;
	}

	private static void armor(DrawContext context, MinecraftClient client) {
		List<ItemStack> stacks = new ArrayList<>();
		for (EquipmentSlot slot : EQUIPMENT) {
			ItemStack stack = client.player.getEquippedStack(slot);
			if (!stack.isEmpty()) stacks.add(stack);
		}
		if (stacks.isEmpty()) return;
		int x = 4;
		int y = context.getScaledWindowHeight() - stacks.size() * 18 - 24;
		Theme.box(context, x, y - 2, 54, stacks.size() * 18 + 4, 0xB00D1317);
		for (ItemStack stack : stacks) {
			context.drawItem(stack, x + 2, y);
			context.drawStackOverlay(client.textRenderer, stack, x + 2, y);
			if (stack.isDamageable()) {
				float left = 1f - (float) stack.getDamage() / stack.getMaxDamage();
				int color = left > 0.5f ? 0xFF5CE08A : left > 0.2f ? 0xFFFFC857 : 0xFFFF5D5D;
				context.drawTextWithShadow(client.textRenderer, Math.round(left * 100) + "%", x + 22, y + 4, color);
			}
			y += 18;
		}
	}

	private static void inventory(DrawContext context, MinecraftClient client) {
		int width = 9 * 18 + 6;
		int height = 3 * 18 + 6;
		int x = context.getScaledWindowWidth() - width - 4;
		int y = context.getScaledWindowHeight() - height - 30;
		Theme.box(context, x, y, width, height, 0xA00D1317);
		context.fill(x + 3, y, x + width - 3, y + 1, Theme.accent());
		for (int i = 0; i < 27; i++) {
			ItemStack stack = client.player.getInventory().getStack(9 + i);
			int sx = x + 4 + (i % 9) * 18;
			int sy = y + 4 + (i / 9) * 18;
			context.drawItem(stack, sx, sy);
			context.drawStackOverlay(client.textRenderer, stack, sx, sy);
		}
	}

	private static void cooldowns(DrawContext context, MinecraftClient client, float tickProgress) {
		Set<Object> seen = new HashSet<>();
		int y = context.getScaledWindowHeight() / 2 - 20;
		for (int i = 0; i < client.player.getInventory().size(); i++) {
			ItemStack stack = client.player.getInventory().getStack(i);
			if (stack.isEmpty() || !seen.add(stack.getItem())) continue;
			float progress = client.player.getItemCooldownManager().getCooldownProgress(stack, tickProgress);
			if (progress <= 0) continue;
			Theme.box(context, 4, y, 64, 20, 0xB00D1317);
			context.drawItem(stack, 6, y + 2);
			context.fill(26, y + 9, 62, y + 11, 0xFF34444C);
			context.fill(26, y + 9, 26 + Math.round(36 * progress), y + 11, Theme.accent());
			y += 23;
		}
	}

	private Hud() {
	}
}
