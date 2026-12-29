package com.aurora.visuals.features;

import com.aurora.visuals.Modules;
import com.aurora.visuals.ui.Theme;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Util;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Dźwięki walki, Target HUD i Death Effect. */
public final class Combat {
	private record Attack(LivingEntity target, long time) {
	}

	private static final Map<Integer, Attack> ATTACKED = new HashMap<>();
	private static final Set<Integer> DEAD = new HashSet<>();
	private static ClientWorld lastWorld;
	private static LivingEntity hudTarget;
	private static long hudSeen;
	private static float hudHealth;
	private static float hudAppear;
	private static long hudFrame;

	public static void register() {
		AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
			if (world instanceof ClientWorld && !player.isSpectator()
					&& entity instanceof LivingEntity target && target.isAlive() && !(target instanceof ArmorStandEntity)) {
				ATTACKED.put(target.getId(), new Attack(target, Util.getMeasuringTimeMs()));
				if (Modules.CRIT_SOUNDS.enabled && isCritical(player)) {
					Sounds.crit(Modules.CRIT_SOUND, Modules.CRIT_VOLUME);
				} else if (Modules.HIT_SOUNDS.enabled) {
					Sounds.hit(Modules.HIT_SOUND, Modules.HIT_VOLUME);
				}
			}
			return ActionResult.PASS;
		});
	}

	/** Te same warunki, których gra używa dla ciosu krytycznego. */
	private static boolean isCritical(PlayerEntity player) {
		return player.getAttackCooldownProgress(0.5f) > 0.9f
				&& player.fallDistance > 0
				&& !player.isOnGround()
				&& !player.isClimbing()
				&& !player.isTouchingWater()
				&& !player.hasStatusEffect(StatusEffects.BLINDNESS)
				&& !player.hasVehicle()
				&& !player.isSprinting();
	}

	public static void tick(MinecraftClient client) {
		if (client.world != lastWorld) {
			lastWorld = client.world;
			ATTACKED.clear();
			DEAD.clear();
			hudTarget = null;
		}
		if (client.world == null) return;

		long now = Util.getMeasuringTimeMs();
		ATTACKED.values().removeIf(attack -> {
			if (attack.target.isDead()) {
				if (Modules.KILL_SOUND.enabled) Sounds.kill(Modules.KILL_SOUND_VALUE, Modules.KILL_VOLUME);
				return true;
			}
			return attack.target.isRemoved() || now - attack.time > 5000;
		});

		Set<Integer> deadNow = new HashSet<>();
		for (Entity entity : client.world.getEntities()) {
			if (!(entity instanceof LivingEntity living) || !living.isDead()) continue;
			deadNow.add(entity.getId());
			if (!DEAD.contains(entity.getId()) && Modules.DEATH_EFFECT.enabled) deathEffect(client.world, living);
		}
		DEAD.clear();
		DEAD.addAll(deadNow);
	}

	private static void deathEffect(ClientWorld world, LivingEntity entity) {
		ParticleEffect particle = switch (Modules.DEATH_PARTICLE.index()) {
			case 1 -> ParticleTypes.FLAME;
			case 2 -> ParticleTypes.END_ROD;
			case 3 -> ParticleTypes.TOTEM_OF_UNDYING;
			default -> ParticleTypes.SOUL;
		};
		for (int i = 0; i < 30; i++) {
			double angle = i * Math.PI * 2 / 15;
			double radius = 0.3 + (i % 3) * 0.1;
			world.addParticleClient(particle, false, false,
					entity.getX() + Math.cos(angle) * radius,
					entity.getY() + (i / 30.0) * entity.getHeight(),
					entity.getZ() + Math.sin(angle) * radius,
					Math.cos(angle) * 0.05, 0.08, Math.sin(angle) * 0.05);
		}
	}

	static void renderTargetHud(DrawContext context, MinecraftClient client) {
		long now = Util.getMeasuringTimeMs();
		if (client.targetedEntity instanceof LivingEntity living && living.isAlive()
				&& !(living instanceof ArmorStandEntity) && !living.isInvisibleTo(client.player)) {
			if (living != hudTarget) hudHealth = living.getHealth();
			hudTarget = living;
			hudSeen = now;
		}
		float step = Math.min(1f, (now - hudFrame) / 90f);
		hudFrame = now;
		boolean visible = hudTarget != null && now - hudSeen < 1500 && !hudTarget.isRemoved();
		hudAppear += ((visible ? 1 : 0) - hudAppear) * step;
		if (hudTarget == null || hudAppear < 0.05f) return;

		float max = Math.max(1, hudTarget.getMaxHealth());
		hudHealth += (hudTarget.getHealth() - hudHealth) * step;
		float part = Math.max(0, Math.min(1, hudHealth / max));

		int width = 130;
		int x = context.getScaledWindowWidth() / 2 + 14 + Math.round((1 - hudAppear) * 12);
		int y = context.getScaledWindowHeight() / 2 + 10;
		Theme.box(context, x, y, width, 34, Theme.withAlpha(0xD00D1317, hudAppear));
		context.drawTextWithShadow(client.textRenderer,
				client.textRenderer.trimToWidth(hudTarget.getName().getString(), width - 12),
				x + 6, y + 5, Theme.withAlpha(Theme.TEXT, hudAppear));
		String info = String.format("%.1f HP   %.1f m", hudTarget.getHealth(), client.player.distanceTo(hudTarget));
		context.drawTextWithShadow(client.textRenderer, info, x + 6, y + 17, Theme.withAlpha(Theme.MUTED, hudAppear));
		context.fill(x + 6, y + 28, x + width - 6, y + 30, Theme.withAlpha(0xFF34444C, hudAppear));
		context.fill(x + 6, y + 28, x + 6 + Math.round((width - 12) * part), y + 30, Theme.withAlpha(Theme.accent(), hudAppear));
	}

	private Combat() {
	}
}
