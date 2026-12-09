package com.mentalfrostbyte.jello.module.modules;

import com.mentalfrostbyte.jello.event.EventTarget;
import com.mentalfrostbyte.jello.event.events.EventRender2D;
import com.mentalfrostbyte.jello.module.Category;
import com.mentalfrostbyte.jello.module.Module;
import com.mentalfrostbyte.jello.render.Render2D;
import com.mentalfrostbyte.jello.setting.ModeValue;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** 3D chams need a render-pipeline hook; the module projects the boxes it can draw in 2D instead. */
public class Chams extends Module {
	/** Meteor Client variant selector. */
	private final ModeValue source = addValue(new ModeValue("Source", "Sigma", "Sigma", "Meteor"));

	public Chams() {
		super("Chams", 0, Category.RENDER);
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
			if (!(entity instanceof LivingEntity) || entity == mc.player) {
				continue;
			}
			if (mc.player.distanceTo(entity) > 48) {
				continue;
			}
			Vec3 base = entity.getPosition(event.partialTicks);
			Vec3 feet = mc.gameRenderer.projectPointToScreen(base);
			Vec3 head = mc.gameRenderer.projectPointToScreen(base.add(0, entity.getBbHeight(), 0));
			if (feet.z < -1 || feet.z > 1 || head.z < -1 || head.z > 1) {
				continue;
			}
			float x = (float) ((feet.x * 0.5 + 0.5) * guiW);
			float headY = (float) ((-head.y * 0.5 + 0.5) * guiH);
			float feetY = (float) ((-feet.y * 0.5 + 0.5) * guiH);
			float height = Math.max(10, Math.abs(feetY - headY));
			float width = height * 0.55f;
			float x0 = x - width / 2;
			float x1 = x + width / 2;
			float y0 = (headY + feetY) / 2 - height / 2;
			float y1 = y0 + height;
			if (meteor) {
				// Meteor's chams keep a visible fill plus the white outline and a small health tick.
				Render2D.rect(event.graphics, x0, y0, x1, y1, 0x4000FF88);
				Render2D.rect(event.graphics, x0, y0, x1, y0 + 1.5f, 0xFF00FF88);
				Render2D.rect(event.graphics, x0, y1 - 1.5f, x1, y1, 0xFF00FF88);
				Render2D.rect(event.graphics, x0, y0, x0 + 1.5f, y1, 0xFF00FF88);
				Render2D.rect(event.graphics, x1 - 1.5f, y0, x1, y1, 0xFF00FF88);
				float health = Math.max(0f, ((LivingEntity) entity).getHealth() / ((LivingEntity) entity).getMaxHealth());
				Render2D.rect(event.graphics, x0, y1 + 2, x1, y1 + 3.5f, 0xAA000000);
				Render2D.rect(event.graphics, x0, y1 + 2, x0 + width * health, y1 + 3.5f, 0xFF00FF88);
			} else {
				// Sigma paints one flat translucent colour over the whole box.
				Render2D.rect(event.graphics, x0, y0, x1, y1, 0x66FF3B3B);
			}
		}
	}
}
