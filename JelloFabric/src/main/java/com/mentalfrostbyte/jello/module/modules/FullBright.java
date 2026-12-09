package com.mentalfrostbyte.jello.module.modules;

import com.mentalfrostbyte.jello.module.Category;
import com.mentalfrostbyte.jello.module.Module;
import com.mentalfrostbyte.jello.setting.ModeValue;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/** Sets gamma to the maximum while enabled. */
public class FullBright extends Module {
	/** Meteor Client variant selector. */
	private final ModeValue source = addValue(new ModeValue("Source", "Sigma", "Sigma", "Meteor"));
	private double previous;

	public FullBright() {
		super("FullBright", 0, Category.RENDER);
	}

	@Override
	public void onEnable() {
		if (mc.options != null) {
			previous = mc.options.gamma().get();
			mc.options.gamma().set(1.0);
		}
	}

	@Override
	public void onUpdate() {
		if (!isToggled()) {
			return;
		}
		mc.options.gamma().set(1.0);
		if (source.is("Meteor") && mc.player != null) {
			// Meteor's FullBright also keeps night vision applied, so caves stay lit even where the
			// gamma option is clamped by a server-side shader.
			mc.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, false, false, false));
		}
	}

	@Override
	public void onDisable() {
		if (mc.options != null) {
			mc.options.gamma().set(previous);
		}
		if (source.is("Meteor") && mc.player != null) {
			mc.player.removeEffect(MobEffects.NIGHT_VISION);
		}
	}
}
