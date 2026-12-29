package com.aurora.visuals.features;

import com.aurora.visuals.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

public final class Sounds {
	public static void hit(Setting choice, Setting volume) {
		SoundEvent sound = switch (choice.index()) {
			case 1 -> SoundEvents.BLOCK_NOTE_BLOCK_PLING.value();
			case 2 -> SoundEvents.UI_BUTTON_CLICK.value();
			case 3 -> SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP;
			default -> SoundEvents.BLOCK_NOTE_BLOCK_HAT.value();
		};
		play(sound, 1.4f, volume);
	}

	public static void crit(Setting choice, Setting volume) {
		SoundEvent sound = switch (choice.index()) {
			case 1 -> SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME;
			case 2 -> SoundEvents.BLOCK_ANVIL_LAND;
			case 3 -> SoundEvents.BLOCK_NOTE_BLOCK_PLING.value();
			default -> SoundEvents.BLOCK_NOTE_BLOCK_BELL.value();
		};
		play(sound, 1.2f, volume);
	}

	public static void kill(Setting choice, Setting volume) {
		SoundEvent sound = switch (choice.index()) {
			case 1 -> SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP;
			case 2 -> SoundEvents.BLOCK_NOTE_BLOCK_BELL.value();
			case 3 -> SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME;
			default -> SoundEvents.ENTITY_PLAYER_LEVELUP;
		};
		play(sound, 1.0f, volume);
	}

	private static void play(SoundEvent sound, float pitch, Setting volume) {
		MinecraftClient.getInstance().getSoundManager().play(PositionedSoundInstance.ui(sound, pitch, volume.getFloat()));
	}

	private Sounds() {
	}
}
