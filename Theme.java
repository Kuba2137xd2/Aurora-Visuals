package com.aurora.visuals.ui;

import com.aurora.visuals.Modules;
import net.minecraft.client.gui.DrawContext;

/** Kolory (ARGB) i proste kształty. */
public final class Theme {
	public static final int PANEL = 0xE60D1317;
	public static final int SIDEBAR = 0xF0090E11;
	public static final int CARD = 0xFF141D23;
	public static final int CARD_HOVER = 0xFF1B2830;
	public static final int TEXT = 0xFFE8F4F4;
	public static final int MUTED = 0xFF7F959B;
	private static final int[] ACCENTS = {0xFF1FD6C4, 0xFF33A9FF, 0xFF4BE39A, 0xFFA77BFF};

	public static int accent() {
		return ACCENTS[Modules.THEME_VALUE.index()];
	}

	public static int withAlpha(int color, float alpha) {
		int a = (int) (((color >>> 24) & 0xFF) * Math.max(0, Math.min(1, alpha)));
		return (a << 24) | (color & 0xFFFFFF);
	}

	/** Prostokąt z rogami zaokrąglonymi zgodnie z wybranym stylem. */
	public static void box(DrawContext context, int x, int y, int width, int height, int color) {
		int r = Modules.STYLE_VALUE.index() == 1 ? 0 : 3;
		if (r == 0 || width < 8 || height < 8) {
			context.fill(x, y, x + width, y + height, color);
			return;
		}
		context.fill(x + 3, y, x + width - 3, y + 1, color);
		context.fill(x + 1, y + 1, x + width - 1, y + 3, color);
		context.fill(x, y + 3, x + width, y + height - 3, color);
		context.fill(x + 1, y + height - 3, x + width - 1, y + height - 1, color);
		context.fill(x + 3, y + height - 1, x + width - 3, y + height, color);
	}

	private Theme() {
	}
}
