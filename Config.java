package com.aurora.visuals;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Zapis ustawień do config/auroravisuals.json. */
public final class Config {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("auroravisuals.json");

	/** Numery zablokowanych slotów ekwipunku gracza (0-8 to hotbar). */
	public static final Set<Integer> LOCKED_SLOTS = new HashSet<>();

	private static final class Data {
		Map<String, Boolean> enabled = new HashMap<>();
		Map<String, Double> settings = new HashMap<>();
		Set<Integer> lockedSlots = new HashSet<>();
	}

	public static void load() {
		if (!Files.exists(FILE)) return;
		try {
			Data data = GSON.fromJson(Files.readString(FILE), Data.class);
			if (data == null) return;
			for (Module module : Modules.ALL) {
				if (module.toggleable && data.enabled != null) {
					Boolean on = data.enabled.get(module.name);
					if (on != null) module.enabled = on;
				}
				for (Setting setting : module.settings) {
					Double value = data.settings == null ? null : data.settings.get(module.name + "/" + setting.name);
					if (value != null) setting.set(value);
				}
			}
			if (data.lockedSlots != null) LOCKED_SLOTS.addAll(data.lockedSlots);
		} catch (IOException | RuntimeException e) {
			// Uszkodzony plik nie może wysypać gry - zostają ustawienia domyślne.
			System.err.println("[Aurora Visuals] Nie udało się wczytać ustawień: " + e);
		}
	}

	public static void save() {
		Data data = new Data();
		for (Module module : Modules.ALL) {
			data.enabled.put(module.name, module.enabled);
			for (Setting setting : module.settings) {
				data.settings.put(module.name + "/" + setting.name, setting.get());
			}
		}
		data.lockedSlots.addAll(LOCKED_SLOTS);
		try {
			Path temp = FILE.resolveSibling("auroravisuals.json.tmp");
			Files.writeString(temp, GSON.toJson(data));
			Files.move(temp, FILE, StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			System.err.println("[Aurora Visuals] Nie udało się zapisać ustawień: " + e);
		}
	}

	private Config() {
	}
}
