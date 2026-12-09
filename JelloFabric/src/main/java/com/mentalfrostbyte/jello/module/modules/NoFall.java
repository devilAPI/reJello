package com.mentalfrostbyte.jello.module.modules;

import com.mentalfrostbyte.jello.Jello;
import com.mentalfrostbyte.jello.module.Category;
import com.mentalfrostbyte.jello.module.Module;
import com.mentalfrostbyte.jello.setting.ModeValue;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;

/** Tells the server the player is on the ground while falling. */
public class NoFall extends Module {
	/** Meteor Client variant selector. */
	private final ModeValue source = addValue(new ModeValue("Source", "Sigma", "Sigma", "Meteor"));
	private final ModeValue mode = addValue(new ModeValue("Mode", "Normal", "Normal", "Matrix", "Matrix2", "Verus", "OldHypixel"));

	public NoFall() {
		super("NoFall", 0, Category.PLAYER);
	}

	@Override
	public void onUpdate() {
		if (!isToggled() || mc.player == null || mc.getConnection() == null) {
			return;
		}
		if (source.is("Meteor")) {
			// Meteor Client sends the ground flag on every airborne tick and clears the fall distance,
			// so even falls longer than the 1.8 20-block window are covered.
			if (!mc.player.onGround() && !AirWalk.isEnabled && !Jello.isEnabled("Rush")) {
				mc.getConnection().send(new ServerboundMovePlayerPacket.StatusOnly(true, mc.player.horizontalCollision));
				mc.player.resetFallDistance();
			}
			return;
		}
		if (mc.player.fallDistance > 2 && mc.player.fallDistance < 20 && !AirWalk.isEnabled && !Jello.isEnabled("Rush")) {
			mc.getConnection().send(new ServerboundMovePlayerPacket.StatusOnly(true, mc.player.horizontalCollision));
		}
	}
}
