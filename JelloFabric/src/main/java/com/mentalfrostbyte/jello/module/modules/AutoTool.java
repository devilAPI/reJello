package com.mentalfrostbyte.jello.module.modules;

import com.mentalfrostbyte.jello.module.Category;
import com.mentalfrostbyte.jello.module.Module;
import com.mentalfrostbyte.jello.setting.ModeValue;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/** Selects the fastest hotbar tool for the block being mined. */
public class AutoTool extends Module {
	/** Meteor Client variant selector. */
	private final ModeValue source = addValue(new ModeValue("Source", "Sigma", "Sigma", "Meteor"));
	private int previousSlot = -1;
	private boolean switched;

	public AutoTool() {
		super("AutoTool", 0, Category.PLAYER);
	}

	@Override
	public void onDisable() {
		previousSlot = -1;
		switched = false;
	}

	@Override
	public void onUpdate() {
		if (!isToggled() || mc.player == null || mc.level == null) {
			return;
		}
		boolean meteor = source.is("Meteor");
		if (!mc.options.keyAttack.isDown()) {
			// Meteor Client swaps back to the slot you were holding when the mining stops.
			if (meteor && switched && previousSlot != -1) {
				mc.player.getInventory().setSelectedSlot(previousSlot);
				previousSlot = -1;
				switched = false;
			}
			return;
		}
		HitResult hit = mc.hitResult;
		if (!(hit instanceof BlockHitResult blockHit) || hit.getType() != HitResult.Type.BLOCK) {
			return;
		}
		BlockPos pos = blockHit.getBlockPos();
		BlockState state = mc.level.getBlockState(pos);
		int selected = mc.player.getInventory().getSelectedSlot();
		float heldSpeed = mc.player.getInventory().getItem(selected).getDestroySpeed(state);
		int best = -1;
		float bestSpeed = Math.max(1.0f, heldSpeed * (meteor ? 1.05f : 1.0f));
		for (int i = 0; i < 9; i++) {
			ItemStack stack = mc.player.getInventory().getItem(i);
			if (stack.isEmpty()) {
				continue;
			}
			// Meteor skips tools that are about to break; Sigma will happily burn the last durability.
			if (meteor && stack.isDamageableItem()) {
				int left = stack.getMaxDamage() - stack.getDamageValue();
				if (left <= stack.getMaxDamage() / 10) {
					continue;
				}
			}
			float speed = stack.getDestroySpeed(state);
			if (speed > bestSpeed) {
				bestSpeed = speed;
				best = i;
			}
		}
		if (best != -1 && selected != best) {
			if (meteor && !switched) {
				previousSlot = selected;
			}
			switched = true;
			mc.player.getInventory().setSelectedSlot(best);
		}
	}
}
