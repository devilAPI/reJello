package com.mentalfrostbyte.jello.module.modules;

import com.mentalfrostbyte.jello.event.EventTarget;
import com.mentalfrostbyte.jello.event.events.EventReceivePacket;
import com.mentalfrostbyte.jello.module.Category;
import com.mentalfrostbyte.jello.module.Module;
import com.mentalfrostbyte.jello.setting.ModeValue;
import com.mentalfrostbyte.jello.setting.NumberValue;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.world.phys.Vec3;

/** Cancels the knockback packets (explosions and the velocity packet). */
public class AntiKnockback extends Module {
	/** Meteor Client variant selector. */
	private final ModeValue source = addValue(new ModeValue("Source", "Sigma", "Sigma", "Meteor"));
	public static boolean isEnabled;
	private final ModeValue mode = addValue(new ModeValue("Mode", "Reverse", "Cancel", "Reverse", "MatrixSimple", "Spoof",
		"MatrixReverse", "Normal", "Hypixel", "Legit", "MatrixAdvanced"));
	private final NumberValue hMotion = addValue(new NumberValue("H Motion", 0, 0, 100, 5));
	private final NumberValue vMotion = addValue(new NumberValue("V Motion", 0, 0, 100, 5));

	public AntiKnockback() {
		super("AntiKnockback", 0, Category.COMBAT);
	}

	@Override
	public void onEnable() {
		isEnabled = true;
	}

	@Override
	public void onDisable() {
		isEnabled = false;
	}

	@EventTarget
	public void onKnockback(EventReceivePacket event) {
		Packet<?> packet = event.getPacket();
		if (!(packet instanceof ClientboundExplodePacket) && !(packet instanceof ClientboundSetEntityMotionPacket)) {
			return;
		}
		event.setCancelled(true);
		if (mc.player == null) {
			return;
		}
		if (source.is("Meteor")) {
			// Meteor Client only strips the push you get from the hit, but keeps whatever lifts you up:
			// the vertical part of the packet is written back after the cancel.
			Vec3 motion = null;
			if (packet instanceof ClientboundSetEntityMotionPacket velocity) {
				motion = velocity.movement();
			} else if (packet instanceof ClientboundExplodePacket explosion) {
				motion = explosion.playerKnockback().orElse(null);
			}
			if (motion != null) {
				mc.player.setDeltaMovement(mc.player.getDeltaMovement().x, motion.y, mc.player.getDeltaMovement().z);
			}
			return;
		}
		if (mode.is("Reverse") && hMotion.getValue() > 0) {
			Vec3 motion = mc.player.getDeltaMovement();
			mc.player.setDeltaMovement(-motion.x, vMotion.getValue() / 100.0, -motion.z);
		}
	}
}
