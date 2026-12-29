package com.aurora.visuals.features;

import com.aurora.visuals.ui.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.debug.gizmo.GizmoDrawing;

public final class Hitboxes {
	public static void draw(float tickProgress) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.world == null || client.player == null) return;
		DrawStyle style = DrawStyle.stroked(Theme.accent());
		for (Entity entity : client.world.getEntities()) {
			if (!(entity instanceof LivingEntity) || entity.isInvisibleTo(client.player)) continue;
			if (entity == client.player && client.options.getPerspective().isFirstPerson()) continue;
			// Przesunięcie obrysu do płynnej pozycji między tickami.
			Vec3d smooth = entity.getLerpedPos(tickProgress);
			Box box = entity.getBoundingBox().offset(
					smooth.x - entity.getX(), smooth.y - entity.getY(), smooth.z - entity.getZ());
			GizmoDrawing.box(box, style);
		}
	}

	private Hitboxes() {
	}
}
