package com.aurora.visuals.ui;

import com.aurora.visuals.Config;
import com.aurora.visuals.Module;
import com.aurora.visuals.Modules;
import com.aurora.visuals.Setting;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class AuroraScreen extends Screen {
	private static final int SIDEBAR_WIDTH = 92;
	private static final int HEADER = 30;
	private static int category;

	private final Set<Module> expanded = new HashSet<>();
	private final Map<Module, Float> knobs = new HashMap<>();
	/** Klikalne wiersze z ostatnio narysowanej klatki. */
	private final List<Row> rows = new ArrayList<>();
	private final long openedAt = Util.getMeasuringTimeMs();
	private long lastFrame = openedAt;
	private float highlightY = -1;
	private float scroll;
	private float targetScroll;
	private float maxScroll;
	private Setting dragging;
	private Row draggingRow;
	private int left, top, panelWidth, panelHeight;

	private record Row(Module module, Setting setting, int x, int y, int width, int height) {
		boolean contains(double mx, double my) {
			return mx >= x && mx < x + width && my >= y && my < y + height;
		}
	}

	public AuroraScreen() {
		super(Text.literal("Aurora Visuals"));
	}

	@Override
	public boolean shouldPause() {
		return false;
	}

	@Override
	public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
		// Własne półprzezroczyste tło zamiast domyślnego rozmycia.
		float open = openProgress();
		context.fillGradient(0, 0, width, height, Theme.withAlpha(0x99041012, open), Theme.withAlpha(0xCC02080A, open));
	}

	private float openProgress() {
		float t = Math.min(1f, (Util.getMeasuringTimeMs() - openedAt) / 220f);
		return 1f - (1f - t) * (1f - t) * (1f - t);
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		long now = Util.getMeasuringTimeMs();
		float step = Math.min(1f, (now - lastFrame) / 70f);
		lastFrame = now;

		boolean compact = Modules.STYLE_VALUE.index() == 2;
		panelWidth = Math.min(compact ? 320 : 400, width - 16);
		panelHeight = Math.min(compact ? 210 : 250, height - 16);
		left = (width - panelWidth) / 2;
		top = (height - panelHeight) / 2 + Math.round((1f - openProgress()) * 24);

		Theme.box(context, left, top, panelWidth, panelHeight, Theme.PANEL);
		Theme.box(context, left, top, SIDEBAR_WIDTH, panelHeight, Theme.SIDEBAR);
		context.drawTextWithShadow(textRenderer, "Aurora", left + 10, top + 8, Theme.accent());
		context.drawTextWithShadow(textRenderer, "Visuals", left + 10, top + 19, Theme.TEXT);
		context.drawTextWithShadow(textRenderer, Modules.CATEGORIES.get(category), left + SIDEBAR_WIDTH + 10, top + 11, Theme.TEXT);
		context.fill(left + SIDEBAR_WIDTH + 10, top + HEADER - 5, left + panelWidth - 10, top + HEADER - 4, Theme.withAlpha(Theme.accent(), 0.5f));

		int categoryTop = top + 38;
		float wanted = categoryTop + category * 22;
		highlightY = highlightY < 0 ? wanted : highlightY + (wanted - highlightY) * step;
		Theme.box(context, left + 6, Math.round(highlightY), SIDEBAR_WIDTH - 12, 19, Theme.withAlpha(Theme.accent(), 0.22f));
		context.fill(left + 6, Math.round(highlightY) + 4, left + 8, Math.round(highlightY) + 15, Theme.accent());
		for (int i = 0; i < Modules.CATEGORIES.size(); i++) {
			int color = i == category ? Theme.TEXT : Theme.MUTED;
			context.drawTextWithShadow(textRenderer, Modules.CATEGORIES.get(i), left + 14, categoryTop + i * 22 + 6, color);
		}

		int listX = left + SIDEBAR_WIDTH + 8;
		int listWidth = panelWidth - SIDEBAR_WIDTH - 16;
		int listTop = top + HEADER;
		int listBottom = top + panelHeight - 6;
		scroll += (targetScroll - scroll) * step;

		rows.clear();
		context.enableScissor(listX, listTop, listX + listWidth, listBottom);
		int y = listTop - Math.round(scroll);
		for (Module module : Modules.ALL) {
			if (!module.category.equals(Modules.CATEGORIES.get(category))) continue;
			y = drawModule(context, module, listX, y, listWidth, mouseX, mouseY, step);
		}
		context.disableScissor();
		maxScroll = Math.max(0, y + Math.round(scroll) - listBottom);
		targetScroll = Math.max(0, Math.min(maxScroll, targetScroll));
	}

	private int drawModule(DrawContext context, Module module, int x, int y, int w, int mouseX, int mouseY, float step) {
		Row row = new Row(module, null, x, y, w, 28);
		rows.add(row);
		Theme.box(context, x, y, w, 28, row.contains(mouseX, mouseY) ? Theme.CARD_HOVER : Theme.CARD);
		boolean open = !module.toggleable || expanded.contains(module);
		String arrow = module.toggleable && !module.settings.isEmpty() ? (open ? "  -" : "  +") : "";
		context.drawTextWithShadow(textRenderer, module.name + arrow, x + 8, y + 5, Theme.TEXT);
		context.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(module.description, w - 44), x + 8, y + 16, Theme.MUTED);

		if (module.toggleable) {
			float target = module.enabled ? 1 : 0;
			float knob = knobs.getOrDefault(module, target);
			knob += (target - knob) * step;
			knobs.put(module, knob);
			int sx = x + w - 30;
			Theme.box(context, sx, y + 8, 22, 12, module.enabled ? Theme.accent() : 0xFF34444C);
			Theme.box(context, sx + 2 + Math.round(knob * 10), y + 10, 8, 8, 0xFFFFFFFF);
		}
		y += 31;

		if (!open) return y;
		for (Setting setting : module.settings) {
			Row settingRow = new Row(module, setting, x + 8, y, w - 8, 18);
			rows.add(settingRow);
			Theme.box(context, x + 8, y, w - 8, 18, settingRow.contains(mouseX, mouseY) ? Theme.CARD_HOVER : Theme.SIDEBAR);
			context.drawTextWithShadow(textRenderer, setting.name, x + 16, y + 5, Theme.MUTED);
			String value = setting.display();
			context.drawTextWithShadow(textRenderer, value, x + w - 8 - textRenderer.getWidth(value), y + 5, Theme.accent());
			if (setting.values == null) {
				double part = (setting.get() - setting.min) / (setting.max - setting.min);
				context.fill(x + 12, y + 15, x + w - 4, y + 16, 0xFF34444C);
				context.fill(x + 12, y + 15, x + 12 + (int) ((w - 16) * part), y + 16, Theme.accent());
			}
			y += 20;
		}
		return y + 2;
	}

	@Override
	public boolean mouseClicked(Click click, boolean doubled) {
		double mx = click.x();
		double my = click.y();
		for (int i = 0; i < Modules.CATEGORIES.size(); i++) {
			int y = top + 38 + i * 22;
			if (mx >= left + 6 && mx < left + SIDEBAR_WIDTH - 6 && my >= y && my < y + 19) {
				if (category != i) {
					category = i;
					scroll = targetScroll = 0;
					rows.clear();
					clickSound(1.2f);
				}
				return true;
			}
		}
		if (my < top + HEADER || my >= top + panelHeight - 6) return false;
		for (Row row : rows) {
			if (!row.contains(mx, my)) continue;
			if (row.setting == null) {
				Module module = row.module;
				boolean onSwitch = mx >= row.x + row.width - 34;
				if (module.toggleable && (onSwitch || module.settings.isEmpty()) && click.button() == 0) {
					module.enabled = !module.enabled;
					clickSound(module.enabled ? 1.3f : 0.9f);
				} else if (module.toggleable && !module.settings.isEmpty()) {
					if (!expanded.remove(module)) expanded.add(module);
					clickSound(1.1f);
				}
			} else if (row.setting.values != null) {
				row.setting.cycle(click.button() == 1 ? -1 : 1);
				clickSound(1.1f);
			} else {
				dragging = row.setting;
				draggingRow = row;
				drag(mx);
				clickSound(1.0f);
			}
			Config.save();
			return true;
		}
		return false;
	}

	private void drag(double mx) {
		double part = (mx - (draggingRow.x + 4)) / (draggingRow.width - 8);
		dragging.set(dragging.min + Math.max(0, Math.min(1, part)) * (dragging.max - dragging.min));
	}

	@Override
	public boolean mouseDragged(Click click, double deltaX, double deltaY) {
		if (dragging == null) return false;
		drag(click.x());
		return true;
	}

	@Override
	public boolean mouseReleased(Click click) {
		if (dragging == null) return false;
		dragging = null;
		Config.save();
		return true;
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
		targetScroll = (float) Math.max(0, Math.min(maxScroll, targetScroll - verticalAmount * 24));
		return true;
	}

	@Override
	public boolean keyPressed(KeyInput input) {
		if (com.aurora.visuals.AuroraClient.menuKey.matchesKey(input)) {
			close();
			return true;
		}
		return super.keyPressed(input);
	}

	@Override
	public void close() {
		Config.save();
		super.close();
	}

	private void clickSound(float pitch) {
		if (Modules.MENU_SOUNDS.enabled && client != null) {
			client.getSoundManager().play(PositionedSoundInstance.ui(SoundEvents.UI_BUTTON_CLICK.value(), pitch, 0.4f));
		}
	}
}
