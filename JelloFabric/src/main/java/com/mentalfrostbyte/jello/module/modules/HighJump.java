package com.mentalfrostbyte.jello.module.modules;

import com.mentalfrostbyte.jello.module.Category;
import com.mentalfrostbyte.jello.module.Module;
import com.mentalfrostbyte.jello.setting.BooleanValue;
import com.mentalfrostbyte.jello.setting.ModeValue;
import com.mentalfrostbyte.jello.setting.NumberValue;
import net.minecraft.client.player.LocalPlayer;

/** Jump boost with the Reborn modes. */
public class HighJump extends Module {
	/** Meteor Client variant selector. */
	private final ModeValue source = addValue(new ModeValue("Source", "Sigma", "Sigma", "Meteor"));
	public static boolean enabled;
	private final ModeValue mode = addValue(new ModeValue("Mode", "Vanilla", "Vanilla", "Watchdog A"));
	private final BooleanValue silent = addValue(new BooleanValue("Silent Fly", true));
	private final NumberValue height = addValue(new NumberValue("Height", 3.0, 0.5, 5.0, 0.5));
	private int boostTicks;

	public HighJump() {
		super("HighJump", 0, Category.MOVEMENT);
	}

	@Override
	public void onEnable() {
		enabled = true;
		boostTicks = 0;
	}

	@Override
	public void onDisable() {
		enabled = false;
		boostTicks = 0;
	}

	@Override
	public void onUpdate() {
		LocalPlayer p = mc.player;
		if (!isToggled() || p == null) {
			return;
		}
		if (source.is("Meteor")) {
			// Meteor Client spreads the boost over a few ticks instead of one jump, which is what makes its
			// variant arc differently and keeps "Silent Fly" from calling jumpFromGround at all.
			if (p.onGround() && mc.options.keyJump.isDown()) {
				p.setDeltaMovement(p.getDeltaMovement().x, 0.36 + height.getValue() * 0.08, p.getDeltaMovement().z);
				boostTicks = 2;
				if (!silent.getValue()) {
					p.jumpFromGround();
				}
				return;
			}
			if (boostTicks > 0 && !p.onGround()) {
				p.setDeltaMovement(p.getDeltaMovement().x, p.getDeltaMovement().y + 0.11, p.getDeltaMovement().z);
				boostTicks--;
			}
			return;
		}
		if (!p.onGround() || !mc.options.keyJump.isDown()) {
			return;
		}
		double boost = 0.42 + height.getValue() * 0.12;
		p.setDeltaMovement(p.getDeltaMovement().x, boost, p.getDeltaMovement().z);
		p.jumpFromGround();
	}
}
