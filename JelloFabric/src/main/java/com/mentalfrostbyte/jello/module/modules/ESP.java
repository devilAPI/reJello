package com.mentalfrostbyte.jello.module.modules;

import com.mentalfrostbyte.jello.event.EventTarget;
import com.mentalfrostbyte.jello.event.events.EventRender2D;
import com.mentalfrostbyte.jello.module.Category;
import com.mentalfrostbyte.jello.module.Module;
import com.mentalfrostbyte.jello.render.Render2D;
import com.mentalfrostbyte.jello.setting.BooleanValue;
import com.mentalfrostbyte.jello.setting.ModeValue;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Simple 2D entity boxes, keyed by angle/distance instead of a full 3D projection. */
public class ESP extends Module {
	/** Meteor Client variant selector. */
	private final ModeValue source = addValue(new ModeValue("Source", "Sigma", "Sigma", "Meteor"));
	private final ModeValue mode = addValue(new ModeValue("Mode", "Fill", "Fill", "Box", "Outline", "2D", "CSGO"));
	private final ModeValue colorMode = addValue(new ModeValue("ColorMode", "Health", "Health", "Team", "Custom", "Rainbow", "SigmaTest"));
	private final BooleanValue armor = addValue(new BooleanValue("Armor", true));

	public ESP() {
		super("ESP", 0, Category.RENDER);
	}

	@EventTarget
	public void onRender(EventRender2D event) {
		if (!isToggled() || mc.player == null || mc.level == null || mc.gameRenderer == null) {
			return;
		}
		boolean meteor = source.is("Meteor");
		float guiW = event.graphics.guiWidth();
		float guiH = event.graphics.guiHeight();
		for (Entity entity : mc.level.entitiesForRendering()) {
			if (!(entity instanceof LivingEntity living) || entity == mc.player) {
				continue;
			}
			// Players and hostile mobs only: fish/sheep boxes made the overlay unreadable.
			if (!(living instanceof Player) && !(living instanceof net.minecraft.world.entity.monster.Monster)) {
				continue;
			}
			if (meteor && !(living instanceof Player)) {
				continue;
			}
			double distance = mc.player.distanceTo(entity);
			if (distance > 64) {
				continue;
			}
			float pt = event.partialTicks;
			Vec3 base = entity.getPosition(pt);
			// Project the real bounding box (8 corners) so the box hugs the model at any angle
			// and distance instead of guessing a width from the projected height.
			double hw = entity.getBbWidth() / 2.0;
			float x0 = Float.MAX_VALUE, x1 = -Float.MAX_VALUE;
			float y0 = Float.MAX_VALUE, y1 = -Float.MAX_VALUE;
			int corners = 0;
			for (int cx = 0; cx < 2; cx++) {
				for (int cy = 0; cy < 2; cy++) {
					for (int cz = 0; cz < 2; cz++) {
						Vec3 corner = base.add(cx == 0 ? -hw : hw, cy == 0 ? 0 : entity.getBbHeight(), cz == 0 ? -hw : hw);
						Vec3 p = mc.gameRenderer.projectPointToScreen(corner);
						if (p.z < -1 || p.z > 1) {
							continue;
						}
						float sx = (float) ((p.x * 0.5 + 0.5) * guiW);
						float sy = (float) ((-p.y * 0.5 + 0.5) * guiH);
						x0 = Math.min(x0, sx);
						x1 = Math.max(x1, sx);
						y0 = Math.min(y0, sy);
						y1 = Math.max(y1, sy);
						corners++;
					}
				}
			}
			if (corners < 4) {
				continue;
			}
			int color = meteor ? 0xFFC06BFF : (living instanceof Player ? 0xFFFF5555 : 0xFF55FF55);
			float x = (x0 + x1) / 2f;
			float width = Math.max(2, x1 - x0);
			float height = Math.max(4, y1 - y0);
			y0 = Math.max(0, y0);
			y1 = Math.min(guiH, y1);
			y1 = Math.max(y0 + height, y1);
			if (meteor) {
				Render2D.rect(event.graphics, x0, y0, x1, y1, (color & 0x00FFFFFF) | 0x3A000000);
				Render2D.rect(event.graphics, x0, y0, x1, y0 + 1, 0xFFFFFFFF);
				Render2D.rect(event.graphics, x0, y1 - 1, x1, y1, 0xFFFFFFFF);
				Render2D.rect(event.graphics, x0, y0, x0 + 1, y1, 0xFFFFFFFF);
				Render2D.rect(event.graphics, x1 - 1, y0, x1, y1, 0xFFFFFFFF);
				continue;
			}
			if (mode.is("Fill") || mode.is("2D")) {
				Render2D.rect(event.graphics, x0, y0, x1, y1, (color & 0x00FFFFFF) | 0x33000000);
			}
			if (mode.is("Box") || mode.is("Outline") || mode.is("2D")) {
				Render2D.rect(event.graphics, x0, y0, x1, y0 + 1.5f, color);
				Render2D.rect(event.graphics, x0, y1 - 1.5f, x1, y1, color);
				Render2D.rect(event.graphics, x0, y0, x0 + 1.5f, y1, color);
				Render2D.rect(event.graphics, x1 - 1.5f, y0, x1, y1, color);
			}
			if (mode.is("CSGO")) {
				float corner = Math.min(7, width / 3);
				Render2D.rect(event.graphics, x0, y0, x0 + corner, y0 + 1.5f, color);
				Render2D.rect(event.graphics, x0, y0, x0 + 1.5f, y0 + corner, color);
				Render2D.rect(event.graphics, x1 - corner, y0, x1, y0 + 1.5f, color);
				Render2D.rect(event.graphics, x1 - 1.5f, y0, x1, y0 + corner, color);
				Render2D.rect(event.graphics, x0, y1 - 1.5f, x0 + corner, y1, color);
				Render2D.rect(event.graphics, x0, y1 - corner, x0 + 1.5f, y1, color);
				Render2D.rect(event.graphics, x1 - corner, y1 - 1.5f, x1, y1, color);
				Render2D.rect(event.graphics, x1 - 1.5f, y1 - corner, x1, y1, color);
			}
			if (armor.getValue() && living instanceof Player) {
				float barY = y1 + 3;
				float health = Math.max(0, living.getHealth() / living.getMaxHealth());
				float barWidth = width + 2;
				Render2D.rect(event.graphics, x - barWidth / 2, barY, x + barWidth / 2, barY + 1.5f, 0x88000000);
				Render2D.rect(event.graphics, x - barWidth / 2, barY, x - barWidth / 2 + barWidth * health, barY + 1.5f,
					0xFF55FF55);
			}
		}
	}
}
