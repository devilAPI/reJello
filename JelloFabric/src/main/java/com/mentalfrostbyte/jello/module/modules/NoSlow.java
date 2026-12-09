package com.mentalfrostbyte.jello.module.modules;

import com.mentalfrostbyte.jello.event.EventTarget;
import com.mentalfrostbyte.jello.event.events.EventSlowDown;
import com.mentalfrostbyte.jello.module.Category;
import com.mentalfrostbyte.jello.module.Module;
import com.mentalfrostbyte.jello.setting.ModeValue;
import net.minecraft.client.player.LocalPlayer;

/** Removes the item-use slowdown (Delay/NCP/Matrix modes share the same 26.3 behaviour). */
public class NoSlow extends Module {
	/** Meteor Client variant selector. */
	private final ModeValue source = addValue(new ModeValue("Source", "Sigma", "Sigma", "Meteor"));
	public static boolean enabled;
	private final ModeValue mode = addValue(new ModeValue("Mode", "Delay", "Delay", "NCP", "Matrix"));

	public NoSlow() {
		super("NoSlow", 0, Category.MOVEMENT);
	}

	@Override
	public void onEnable() {
		enabled = true;
	}

	@Override
	public void onDisable() {
		enabled = false;
	}

	@EventTarget
	public void onSlowDown(EventSlowDown event) {
		boolean meteor = source.is("Meteor");
		LocalPlayer p = mc.player;
		if (!meteor || p == null) {
			// Sigma always drops the multiplier, no matter where the player is.
			event.setCancelled(true);
			return;
		}
		// Meteor only removes the slowdown on solid ground; while swimming or jumping the vanilla
		// multiplier stays, which is what makes Meteor's variant feel different in the air.
		event.setCancelled(p.onGround() && !p.isInWater() && !p.isInLava());
	}
}
