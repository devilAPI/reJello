package com.mentalfrostbyte.jello.module.modules;

import com.mentalfrostbyte.jello.event.EventTarget;
import com.mentalfrostbyte.jello.event.events.EventMove;
import com.mentalfrostbyte.jello.module.Category;
import com.mentalfrostbyte.jello.module.Module;
import com.mentalfrostbyte.jello.setting.ModeValue;
import com.mentalfrostbyte.jello.setting.NumberValue;
import com.mentalfrostbyte.jello.util.PlayerUtil;
import net.minecraft.server.MinecraftServer;

/** Client tick-rate modifier. 26.3 owns the tick loop, so the two sources use different levers. */
public class TimerModule extends Module {
	/** Meteor Client variant selector. */
	private final ModeValue source = addValue(new ModeValue("Source", "Sigma", "Sigma", "Meteor"));
	private final NumberValue timer = addValue(new NumberValue("Timer Speed", 1.0, 0.1, 10.0, 0.1));

	public TimerModule() {
		super("Timer", 0, Category.WORLD);
	}

	@EventTarget
	public void onMove(EventMove event) {
		// Meteor does not touch the world tick rate: it scales the local player's own motion, so only
		// you speed up/slow down while the rest of the world keeps running.
		if (!isToggled() || !source.is("Meteor") || mc.player == null || !PlayerUtil.isMoving()) {
			return;
		}
		double factor = Math.max(0.5, Math.min(2.5, timer.getValue()));
		event.x *= factor;
		event.z *= factor;
	}

	@Override
	public void onUpdate() {
		if (!isToggled() || mc.level == null || source.is("Meteor")) {
			return;
		}
		// Sigma feeds the tick-rate manager, which is what the 1.8 client's timer speed used to change:
		// the client level plus the integrated server in singleplayer.
		float rate = (float) Math.max(1.0, Math.min(1000.0, timer.getValue() * 20.0));
		mc.level.tickRateManager().setTickRate(rate);
		MinecraftServer server = mc.getSingleplayerServer();
		if (server != null) {
			server.tickRateManager().setTickRate(rate);
		}
	}

	@Override
	public void onDisable() {
		if (mc.level != null) {
			mc.level.tickRateManager().setFrozen(false);
			mc.level.tickRateManager().setTickRate(20.0f);
		}
		MinecraftServer server = mc.getSingleplayerServer();
		if (server != null) {
			server.tickRateManager().setTickRate(20.0f);
		}
	}
}
