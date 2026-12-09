package com.mentalfrostbyte.jello.module.modules;

import com.mentalfrostbyte.jello.module.Category;
import com.mentalfrostbyte.jello.module.Module;
import com.mentalfrostbyte.jello.setting.ModeValue;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.Vec3;

/** Item physicks require an entity-render mixin; the client-side motion is modified directly instead. */
public class ItemPhysics extends Module {
	/** Meteor Client variant selector. */
	private final ModeValue source = addValue(new ModeValue("Source", "Sigma", "Sigma", "Meteor"));

	public ItemPhysics() {
		super("ItemPhysics", 0, Category.RENDER);
	}

	@Override
	public void onUpdate() {
		if (!isToggled() || mc.player == null || mc.level == null) {
			return;
		}
		boolean meteor = source.is("Meteor");
		for (Entity entity : mc.level.entitiesForRendering()) {
			if (!(entity instanceof ItemEntity item) || mc.player.distanceTo(item) > 16) {
				continue;
			}
			Vec3 motion = item.getDeltaMovement();
			if (meteor) {
				// Meteor keeps gravity but adds bounce and drag, so dropped stacks hop around the floor.
				item.setNoGravity(false);
				if (item.onGround()) {
					item.setDeltaMovement(motion.x * 0.7, 0.18, motion.z * 0.7);
				} else {
					item.setDeltaMovement(motion.x, Math.max(-0.4, motion.y * 0.85), motion.z);
				}
			} else {
				// Sigma freezes the stacks in place mid-air, which is the classic "static item physics" look.
				item.setNoGravity(true);
				item.setDeltaMovement(motion.x * 0.4, 0, motion.z * 0.4);
			}
		}
	}

	@Override
	public void onDisable() {
		if (mc.player == null || mc.level == null) {
			return;
		}
		for (Entity entity : mc.level.entitiesForRendering()) {
			if (entity instanceof ItemEntity item && mc.player.distanceTo(item) <= 32) {
				item.setNoGravity(false);
			}
		}
	}
}
