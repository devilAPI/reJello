package com.mentalfrostbyte.jello.module.modules;

import com.mentalfrostbyte.jello.module.Category;
import com.mentalfrostbyte.jello.module.Module;
import com.mentalfrostbyte.jello.setting.ModeValue;
import net.minecraft.network.chat.Component;

/** Hides the local player name in chat. The 1.18 build also only flipped a static flag. */
public class NameProtector extends Module {
	/** Meteor Client variant selector. */
	private final ModeValue source = addValue(new ModeValue("Source", "Sigma", "Sigma", "Meteor"));
	public static String name = "JelloSigma";

	public NameProtector() {
		super("NameProtect", 0, Category.RENDER);
	}

	@Override
	public void onEnable() {
		apply();
	}

	@Override
	public void onUpdate() {
		if (isToggled()) {
			apply();
		}
	}

	@Override
	public void onDisable() {
		if (mc.player != null) {
			mc.player.setCustomName(null);
			mc.player.setCustomNameVisible(false);
		}
	}

	private void apply() {
		// Sigma replaces the name with its own tag; Meteor uses the generic "Player" alias and makes the
		// custom name visible, so the difference also shows on the third-person nametag.
		boolean meteor = source.is("Meteor");
		name = meteor ? "Player" : "JelloSigma";
		if (mc.player != null) {
			mc.player.setCustomName(Component.literal(name));
			mc.player.setCustomNameVisible(true);
		}
	}
}
