package com.mentalfrostbyte.jello.module.modules;

import com.mentalfrostbyte.jello.module.Category;
import com.mentalfrostbyte.jello.module.Module;
import com.mentalfrostbyte.jello.setting.ModeValue;
import com.mentalfrostbyte.jello.setting.NumberValue;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** Extends the entity/block interaction range attributes. */
public class Reach extends Module {
	/** Meteor Client variant selector. */
	private final ModeValue source = addValue(new ModeValue("Source", "Sigma", "Sigma", "Meteor"));
	private final NumberValue reach = addValue(new NumberValue("Reach", 4.0, 3.0, 6.0, 0.1));
	private double oldEntity = 3;
	private double oldBlock = 3;

	public Reach() {
		super("Reach", 0, Category.COMBAT);
	}

	/**
	 * Sigma keeps the 1.8 base of 3.0 and adds half of the slider on top. Meteor Client starts at 3.5, scales
	 * the slider harder and snaps to the nearest 0.5 so the attribute never sits on an odd value.
	 */
	private double reachValue() {
		double setting = reach.getValue();
		double value = source.is("Meteor")
			? 3.5 + (setting - 3.0) * 0.6
			: 3.0 + (setting - 3.0) * 0.5;
		value = Math.max(3.0, Math.min(6.0, value));
		return source.is("Meteor") ? Math.round(value * 2.0) / 2.0 : value;
	}

	@Override
	public void onEnable() {
		if (mc.player != null) {
			AttributeInstance entity = mc.player.getAttribute(Attributes.ENTITY_INTERACTION_RANGE);
			AttributeInstance block = mc.player.getAttribute(Attributes.BLOCK_INTERACTION_RANGE);
			if (entity != null) {
				oldEntity = entity.getBaseValue();
				entity.setBaseValue(reachValue());
			}
			if (block != null) {
				oldBlock = block.getBaseValue();
				block.setBaseValue(reachValue());
			}
		}
	}

	@Override
	public void onUpdate() {
		if (!isToggled() || mc.player == null) {
			return;
		}
		AttributeInstance entity = mc.player.getAttribute(Attributes.ENTITY_INTERACTION_RANGE);
		AttributeInstance block = mc.player.getAttribute(Attributes.BLOCK_INTERACTION_RANGE);
		if (entity != null) {
			entity.setBaseValue(reachValue());
		}
		if (block != null) {
			block.setBaseValue(reachValue());
		}
	}

	@Override
	public void onDisable() {
		if (mc.player != null) {
			AttributeInstance entity = mc.player.getAttribute(Attributes.ENTITY_INTERACTION_RANGE);
			AttributeInstance block = mc.player.getAttribute(Attributes.BLOCK_INTERACTION_RANGE);
			if (entity != null) {
				entity.setBaseValue(oldEntity);
			}
			if (block != null) {
				block.setBaseValue(oldBlock);
			}
		}
	}
}
