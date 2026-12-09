package com.mentalfrostbyte.jello.module.modules;

import com.mentalfrostbyte.jello.module.Category;
import com.mentalfrostbyte.jello.module.Module;
import com.mentalfrostbyte.jello.setting.ModeValue;
import net.minecraft.client.CameraType;
import net.minecraft.client.player.LocalPlayer;

/** Detached camera. The 26.3 camera is rebuilt from the render state, so flight stands in for it. */
public class Freecam extends Module {
	/** Meteor Client variant selector. */
	private final ModeValue source = addValue(new ModeValue("Source", "Sigma", "Sigma", "Meteor"));
	private CameraType previousCamera;
	private boolean previousNoPhysics;

	public Freecam() {
		super("Freecam", 0, Category.RENDER);
	}

	@Override
	public void onEnable() {
		LocalPlayer p = mc.player;
		if (p == null) {
			return;
		}
		previousCamera = mc.options.getCameraType();
		previousNoPhysics = p.noPhysics;
		if (source.is("Meteor")) {
			// Meteor stays in first person and lets the camera pass through blocks.
			mc.options.setCameraType(CameraType.FIRST_PERSON);
			p.noPhysics = true;
		} else {
			// Sigma pulls the camera back to third person so the detached body is visible.
			mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
			p.noPhysics = false;
		}
	}

	@Override
	public void onUpdate() {
		LocalPlayer p = mc.player;
		if (!isToggled() || p == null) {
			return;
		}
		boolean meteor = source.is("Meteor");
		p.getAbilities().mayfly = true;
		p.getAbilities().flying = true;
		p.getAbilities().setFlyingSpeed(meteor ? 0.12f : 0.05f);
		p.onUpdateAbilities();
		if (meteor) {
			p.noPhysics = true;
			double vy = 0;
			if (mc.options.keyJump.isDown()) {
				vy = 0.12;
			} else if (mc.options.keyShift.isDown()) {
				vy = -0.12;
			}
			p.setDeltaMovement(p.getDeltaMovement().x, vy, p.getDeltaMovement().z);
		}
		p.resetFallDistance();
	}

	@Override
	public void onDisable() {
		LocalPlayer p = mc.player;
		if (p != null && previousCamera != null) {
			mc.options.setCameraType(previousCamera);
			p.noPhysics = previousNoPhysics;
			p.getAbilities().flying = false;
			if (!p.isCreative() && !p.isSpectator()) {
				p.getAbilities().mayfly = false;
			}
			p.onUpdateAbilities();
		}
	}
}
