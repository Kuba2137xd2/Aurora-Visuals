package com.aurora.visuals;

/** Suwak (values == null) albo lista wyboru (values != null). */
public final class Setting {
	public final String name;
	public final String[] values;
	public final double min;
	public final double max;
	public final double step;
	private double value;

	private Setting(String name, String[] values, double min, double max, double step, double value) {
		this.name = name;
		this.values = values;
		this.min = min;
		this.max = max;
		this.step = step;
		this.value = value;
	}

	public static Setting slider(String name, double min, double max, double step, double value) {
		return new Setting(name, null, min, max, step, value);
	}

	public static Setting choice(String name, String... values) {
		return new Setting(name, values, 0, values.length - 1, 1, 0);
	}

	public double get() {
		return value;
	}

	public float getFloat() {
		return (float) value;
	}

	public int index() {
		return (int) value;
	}

	public void set(double newValue) {
		if (!Double.isFinite(newValue)) return;
		double snapped = min + Math.round((newValue - min) / step) * step;
		value = Math.max(min, Math.min(max, snapped));
	}

	public void cycle(int direction) {
		value = Math.floorMod(index() + direction, values.length);
	}

	public String display() {
		if (values != null) return values[index()];
		return step >= 1 ? String.valueOf((int) value) : String.format(java.util.Locale.ROOT, "%.2f", value);
	}
}
