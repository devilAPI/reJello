package com.mentalfrostbyte.jello.module.modules;

import com.mentalfrostbyte.jello.event.EventTarget;
import com.mentalfrostbyte.jello.event.events.EventSlowDown;
import com.mentalfrostbyte.jello.mixin.MinecraftAccessor;
import com.mentalfrostbyte.jello.module.Category;
import com.mentalfrostbyte.jello.module.Module;
import com.mentalfrostbyte.jello.setting.ModeValue;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;

/** Reborn's FastUse sent extra C03 packets; 26.x item use is server-timed. */
public class FastUse extends Module {
	/** Meteor Client variant selector. */
	private final ModeValue source = addValue(new ModeValue("Source", "Sigma", "Sigma", "Meteor"));
	private final ModeValue mode = addValue(new ModeValue("Mode", "Instant", "Instant", "Matrix"));

	public FastUse() {
		super("FastUse", 0, Category.PLAYER);
	}

	@Override
	public void onUpdate() {
		if (!isToggled() || mc.player == null) {
			return;
		}
		((MinecraftAccessor) Minecraft.getInstance()).jello$setRightClickDelay(0);
		if (source.is("Meteor")) {
			// Meteor re-uses the held item the moment the previous use ends and keeps sprinting while
			// eating/drinking, which is the visible part of its FastUse.
			if (mc.gameMode != null && mc.options.keyUse.isDown() && !mc.player.isUsingItem()) {
				mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
			}
			if (mc.player.isUsingItem()) {
				mc.player.setSprinting(!mc.player.isShiftKeyDown());
			}
		}
	}

	@Override
	public void onDisable() {
		((MinecraftAccessor) Minecraft.getInstance()).jello$setRightClickDelay(4);
	}

	@EventTarget
	public void onSlowDown(EventSlowDown event) {
		// Meteor's FastUse also walks at full speed while the item is in use; Sigma keeps the item penalty.
		if (source.is("Meteor")) {
			event.setCancelled(true);
		}
	}
}
