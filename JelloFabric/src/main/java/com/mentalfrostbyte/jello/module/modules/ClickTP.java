package com.mentalfrostbyte.jello.module.modules;

import com.mentalfrostbyte.jello.module.Category;
import com.mentalfrostbyte.jello.module.Module;
import com.mentalfrostbyte.jello.setting.ModeValue;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/** Teleports to the looked-at block on right click. */
public class ClickTP extends Module {
	/** Meteor Client variant selector. */
	private final ModeValue source = addValue(new ModeValue("Source", "Sigma", "Sigma", "Meteor"));
	private double targetX;
	private double targetY;
	private double targetZ;
	private int steps;

	public ClickTP() {
		super("ClickTP", 0, Category.MOVEMENT);
	}

	@Override
	public void onDisable() {
		steps = 0;
	}

	@Override
	public void onUpdate() {
		if (!isToggled() || mc.player == null || mc.level == null) {
			return;
		}
		if (source.is("Meteor")) {
			// Meteor glides over four steps instead of snapping in one position packet, so the camera
			// travels with the player and the server does not reject the jump.
			if (steps > 0) {
				mc.player.setPos(
					mc.player.getX() + (targetX - mc.player.getX()) / steps,
					mc.player.getY() + (targetY - mc.player.getY()) / steps,
					mc.player.getZ() + (targetZ - mc.player.getZ()) / steps);
				steps--;
				return;
			}
		}
		if (!mc.options.keyUse.isDown()) {
			return;
		}
		HitResult hit = mc.hitResult;
		if (!(hit instanceof BlockHitResult blockHit) || hit.getType() != HitResult.Type.BLOCK) {
			return;
		}
		BlockPos pos = blockHit.getBlockPos();
		if (source.is("Meteor")) {
			double distance = mc.player.position().distanceTo(net.minecraft.world.phys.Vec3.atCenterOf(pos));
			// Meteor refuses targets that are further than the 100 block teleport limit.
			if (distance > 100) {
				return;
			}
			targetX = pos.getX() + 0.5;
			targetY = pos.getY() + 1.0;
			targetZ = pos.getZ() + 0.5;
			steps = 4;
			mc.player.setDeltaMovement(0, 0, 0);
		} else {
			mc.player.setPos(pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5);
			mc.player.setDeltaMovement(0, 0, 0);
		}
		mc.options.keyUse.setDown(false);
	}
}
