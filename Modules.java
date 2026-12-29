package com.aurora.visuals;

import java.util.ArrayList;
import java.util.List;

import static com.aurora.visuals.Setting.choice;
import static com.aurora.visuals.Setting.slider;

/** Lista wszystkich opcji moda. Nową opcję dodaje się właśnie tutaj. */
public final class Modules {
	public static final List<String> CATEGORIES = List.of("Menu", "HUD", "Sounds", "Combat", "World", "Items");
	public static final List<Module> ALL = new ArrayList<>();

	// Menu
	public static final Setting STYLE_VALUE = choice("Kształt", "Zaokrąglony", "Kanciasty", "Kompaktowy");
	public static final Setting THEME_VALUE = choice("Kolor", "Turkus", "Ocean", "Mięta", "Fiolet");
	public static final Module STYLE = add("Menu", "Style", "Wygląd okna menu", false, true).with(STYLE_VALUE);
	public static final Module THEME = add("Menu", "Theme", "Kolor akcentu (ciemne tło)", false, true).with(THEME_VALUE);
	public static final Module MENU_SOUNDS = add("Menu", "Menu Sounds", "Kliknięcia w menu", true, true);

	// HUD
	public static final Module COORDS = add("HUD", "Coords", "Pozycja, kierunek i biom", true, true);
	public static final Module ARMOR_HUD = add("HUD", "Armor HUD", "Zbroja i wytrzymałość", true, false);
	public static final Module POTION_HUD = add("HUD", "Potion HUD", "Aktywne efekty z czasem", true, false);
	public static final Setting ZOOM_FACTOR = slider("Przybliżenie", 2, 10, 0.5, 4);
	public static final Setting ZOOM_SMOOTH = choice("Płynna kamera", "Tak", "Nie");
	public static final Module ZOOM = add("HUD", "Zoom (C)", "Przytrzymaj C", true, true).with(ZOOM_FACTOR, ZOOM_SMOOTH);
	public static final Module INVENTORY_HUD = add("HUD", "Inventory HUD", "Podgląd ekwipunku", true, false);
	public static final Module COOLDOWNS = add("HUD", "Cooldowns", "Czas odnowienia przedmiotów", true, false);
	public static final Setting FIRE_HEIGHT = slider("Obniżenie", 0.1, 0.6, 0.05, 0.3);
	public static final Module LOW_FIRE = add("HUD", "Low Fire", "Niższy ogień na ekranie", true, false).with(FIRE_HEIGHT);
	public static final Module PUMPKIN_VIEW = add("HUD", "Pumpkin View", "Bez nakładki dyni", true, false);

	// Sounds
	public static final Setting HIT_SOUND = choice("Dźwięk", "Kapelusz", "Pling", "Klik", "Orb");
	public static final Setting CRIT_SOUND = choice("Dźwięk", "Dzwonek", "Kryształ", "Kowadło", "Pling");
	public static final Setting KILL_SOUND_VALUE = choice("Dźwięk", "Level up", "Orb", "Dzwonek", "Kryształ");
	public static final Setting HIT_VOLUME = slider("Głośność", 0.1, 1, 0.1, 0.6);
	public static final Setting CRIT_VOLUME = slider("Głośność", 0.1, 1, 0.1, 0.8);
	public static final Setting KILL_VOLUME = slider("Głośność", 0.1, 1, 0.1, 0.8);
	public static final Module HIT_SOUNDS = add("Sounds", "Hit Sounds", "Dźwięk trafienia", true, false).with(HIT_SOUND, HIT_VOLUME);
	public static final Module CRIT_SOUNDS = add("Sounds", "Crit Sounds", "Dźwięk trafienia krytycznego", true, false).with(CRIT_SOUND, CRIT_VOLUME);
	public static final Module KILL_SOUND = add("Sounds", "Kill Sound", "Dźwięk po zabiciu", true, false).with(KILL_SOUND_VALUE, KILL_VOLUME);

	// Combat
	public static final Module HITBOXES = add("Combat", "Hitboxes", "Obrys istot (nie przez ściany)", true, false);
	public static final Module NO_HURT_CAM = add("Combat", "No Hurt Cam", "Bez przechyłu przy obrażeniach", true, false);
	public static final Module TARGET_HUD = add("Combat", "Target HUD", "Życie celu", true, false);
	public static final Setting DEATH_PARTICLE = choice("Cząsteczki", "Dusze", "Płomień", "Gwiazdki", "Totem");
	public static final Module DEATH_EFFECT = add("Combat", "Death Effect", "Efekt przy śmierci istoty", true, false).with(DEATH_PARTICLE);

	// World
	public static final Module NO_BOB = add("World", "No Screen Bob", "Bez kołysania ekranu", true, false);
	public static final Module HIDE_CLOUDS = add("World", "Hide Clouds", "Ukrywa chmury", true, false);
	public static final Module CLEAR_WATER = add("World", "Clear Water", "Przejrzysta woda", true, false);
	public static final Module CLEAR_LAVA = add("World", "Clear Lava", "Lepsza widoczność w lawie", true, false);
	public static final Module FULLBRIGHT = add("World", "Fullbright", "Jasno w ciemności", true, false);
	public static final Module DISABLE_RAIN = add("World", "Disable Rain", "Bez deszczu i śniegu", true, false);
	public static final Setting SKY_COLOR = choice("Kolor nieba", "Turkus", "Noc", "Zachód", "Róż", "Fiolet");
	public static final Module SKY = add("World", "Sky", "Własny kolor nieba", true, false).with(SKY_COLOR);
	public static final Setting FOG_DISTANCE = choice("Mgła", "Brak", "Daleko", "Blisko");
	public static final Setting FOG_COLOR = choice("Kolor", "Z gry", "Turkus", "Szary", "Fiolet");
	public static final Module FOG = add("World", "Fog", "Własna mgła", true, false).with(FOG_DISTANCE, FOG_COLOR);

	// Items
	public static final Setting ITEM_X = slider("Poziomo", -1, 1, 0.05, 0);
	public static final Setting ITEM_Y = slider("Pionowo", -1, 1, 0.05, 0);
	public static final Setting ITEM_Z = slider("Głębokość", -1, 1, 0.05, 0);
	public static final Setting ITEM_SCALE = slider("Rozmiar", 0.5, 1.5, 0.05, 1);
	public static final Module ITEM_POSITION = add("Items", "Item Position", "Przedmiot w ręce", true, false).with(ITEM_X, ITEM_Y, ITEM_Z, ITEM_SCALE);
	public static final Setting GLINT_MODE = choice("Tryb", "Ukryj", "Na wszystkim");
	public static final Module ENCHANT_GLINT = add("Items", "Enchant Glint", "Zmienia błysk zaklęć", true, false).with(GLINT_MODE);
	public static final Setting SHIELD_LOWER = slider("Obniżenie", 0, 0.8, 0.05, 0.25);
	public static final Setting SHIELD_SCALE = slider("Rozmiar", 0.4, 1, 0.05, 0.85);
	public static final Module SHIELD = add("Items", "Shield", "Niższa, mniejsza tarcza", true, false).with(SHIELD_LOWER, SHIELD_SCALE);
	public static final Module ITEM_BACKGROUNDS = add("Items", "Item Backgrounds", "Tło wg rzadkości", true, false);
	public static final Module ITEM_LOCK = add("Items", "Item Lock", "L nad slotem w ekwipunku", true, false);

	private static Module add(String category, String name, String description, boolean toggleable, boolean enabled) {
		Module module = new Module(category, name, description, toggleable, enabled);
		ALL.add(module);
		return module;
	}

	private Modules() {
	}
}
