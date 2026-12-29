package com.aurora.visuals;

import java.util.ArrayList;
import java.util.List;

/** Jedna opcja w menu: przełącznik i ewentualne ustawienia pod nim. */
public final class Module {
	public final String category;
	public final String name;
	public final String description;
	public final boolean toggleable;
	public final List<Setting> settings = new ArrayList<>();
	public boolean enabled;

	Module(String category, String name, String description, boolean toggleable, boolean enabled) {
		this.category = category;
		this.name = name;
		this.description = description;
		this.toggleable = toggleable;
		this.enabled = enabled;
	}

	Module with(Setting... more) {
		settings.addAll(List.of(more));
		return this;
	}
}
