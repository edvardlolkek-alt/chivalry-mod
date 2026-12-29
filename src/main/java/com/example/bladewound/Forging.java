package com.example.bladewound;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.RegistryObject;

import java.util.Map;

/** Prices and rules of the warrior's forge. */
public final class Forging {
    private static final int[] LEVELS = {5, 10, 18};
    private static final int[] AMOUNT = {4, 4, 2};

    private Forging() {
    }

    public static int levels(int level) {
        return LEVELS[level - 1];
    }

    public static int amount(int level) {
        return AMOUNT[level - 1];
    }

    public static Item material(int level) {
        return level == 1 ? Items.IRON_INGOT : level == 2 ? Items.GOLD_INGOT : Items.DIAMOND;
    }

    public static boolean affordable(PlayerEntity player, int level) {
        if (player.isCreative()) {
            return true;
        }
        int found = 0;
        for (ItemStack stack : player.inventory.items) {
            if (stack.getItem() == material(level)) {
                found += stack.getCount();
            }
        }
        return player.experienceLevel >= levels(level) && found >= amount(level);
    }

    /** index -1 removes every warrior enchantment. */
    static void apply(ServerPlayerEntity player, BlockPos pos, int index) {
        if (!player.level.isLoaded(pos) || player.distanceToSqr(pos.getX() + 0.5D, pos.getY() + 0.5D,
                pos.getZ() + 0.5D) > 64.0D || player.level.getBlockState(pos).getBlock() != Weapons.FORGE.get()) {
            return;
        }
        ItemStack stack = player.getMainHandItem();
        Map<Enchantment, Integer> current = EnchantmentHelper.getEnchantments(stack);
        if (index == -1) {
            for (RegistryObject<Enchantment> entry : Enchants.ALL) {
                current.remove(entry.get());
            }
            EnchantmentHelper.setEnchantments(current, stack);
            return;
        }
        if (index < 0 || index >= Enchants.ALL.size()) {
            return;
        }
        Enchantment enchantment = Enchants.ALL.get(index).get();
        int next = current.getOrDefault(enchantment, 0) + 1;
        long used = Enchants.ALL.stream().filter(entry -> current.containsKey(entry.get())).count();
        if (!enchantment.canEnchant(stack) || Enchants.clashes(enchantment, stack) || next > Enchants.MAX_LEVEL
                || next == 1 && used >= Enchants.PER_ITEM || !affordable(player, next)) {
            return;
        }
        if (!player.isCreative()) {
            player.giveExperienceLevels(-levels(next));
            int left = amount(next);
            for (ItemStack material : player.inventory.items) {
                if (left > 0 && material.getItem() == material(next)) {
                    int taken = Math.min(left, material.getCount());
                    material.shrink(taken);
                    left -= taken;
                }
            }
        }
        current.put(enchantment, next);
        EnchantmentHelper.setEnchantments(current, stack);
        player.level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundCategory.BLOCKS, 0.8F, 1.1F);
    }
}
