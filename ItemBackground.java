package com.aurora.visuals.features;

import com.aurora.visuals.ui.Theme;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;

public final class ItemBackground {
	public static void draw(DrawContext context, ItemStack stack, int x, int y) {
		if (stack.isEmpty()) return;
		Integer rarity = stack.getRarity().getFormatting().getColorValue();
		// Zwykłe (białe) przedmioty dostają kolor motywu.
		int rgb = rarity == null || rarity == 0xFFFFFF ? Theme.accent() : rarity;
		context.fill(x, y, x + 16, y + 16, 0x50000000 | (rgb & 0xFFFFFF));
		context.fill(x, y + 15, x + 16, y + 16, 0xD0000000 | (rgb & 0xFFFFFF));
	}

	private ItemBackground() {
	}
}
