package com.example.bladewound;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;

/** Rules of the warrior's table. */
public final class Forging {
    private static final int IRON = 4;

    private Forging() {
    }

    public static boolean carries(PlayerEntity player, Blueprint plan) {
        for (ItemStack stack : player.inventory.items) {
            if (stack.getItem() instanceof BlueprintItem && ((BlueprintItem) stack.getItem()).plan == plan) {
                return true;
            }
        }
        return false;
    }

    public static boolean affordable(PlayerEntity player) {
        if (player.isCreative()) {
            return true;
        }
        int found = 0;
        for (ItemStack stack : player.inventory.items) {
            if (stack.getItem() == Items.IRON_INGOT) {
                found += stack.getCount();
            }
        }
        return found >= IRON;
    }

    /** plan -1 empties the slot. */
    static void apply(ServerPlayerEntity player, BlockPos pos, int slot, int plan) {
        if (!player.level.isLoaded(pos) || player.distanceToSqr(pos.getX() + 0.5D, pos.getY() + 0.5D,
                pos.getZ() + 0.5D) > 64.0D || player.level.getBlockState(pos).getBlock() != Weapons.FORGE.get()) {
            return;
        }
        ItemStack stack = player.getMainHandItem();
        if (plan < 0) {
            if (slot >= 0 && slot < Plans.SLOTS) {
                Plans.remove(stack, slot);
            }
            return;
        }
        if (plan >= Blueprint.ALL.size()) {
            return;
        }
        Blueprint blueprint = Blueprint.ALL.get(plan);
        if (!Plans.fits(blueprint, stack) || Plans.installed(stack, blueprint.slot) == blueprint
                || !carries(player, blueprint) || !affordable(player)) {
            return;
        }
        if (!player.isCreative()) {
            int left = IRON;
            for (ItemStack material : player.inventory.items) {
                if (left > 0 && material.getItem() == Items.IRON_INGOT) {
                    int taken = Math.min(left, material.getCount());
                    material.shrink(taken);
                    left -= taken;
                }
            }
        }
        Plans.install(stack, blueprint);
        player.level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundCategory.BLOCKS, 0.8F, 1.1F);
    }
}
