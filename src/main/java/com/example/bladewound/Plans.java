package com.example.bladewound;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.IFormattableTextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;

import java.util.ArrayList;
import java.util.List;

/** The blueprints installed on an item: three slots, stored in the item's own data. */
public final class Plans {
    private static final String TAG = "bw_plans";
    public static final int SLOTS = 3;
    // Indexes into Blueprint.FX.
    public static final int DMG = 0, SPD = 1, REACH = 2, STAM = 3, BLOCK = 4, BLEED = 5, FRACT = 6, CRACK = 7,
            PIERCE = 8, KNOCK = 9, COUNTER = 10, HEAL = 11, DUEL = 12, CROWD = 13, EXECUTE = 14, BACK = 15,
            HOOK = 16, COST = 17, PARRY = 18, BASH = 19;

    private Plans() {
    }

    public static Blueprint installed(ItemStack stack, int slot) {
        CompoundNBT tag = stack.getTagElement(TAG);
        if (tag == null) {
            return null;
        }
        String id = tag.getString("s" + slot);
        for (Blueprint plan : Blueprint.ALL) {
            if (plan.id.equals(id)) {
                return plan;
            }
        }
        return null;
    }

    static void install(ItemStack stack, Blueprint plan) {
        stack.getOrCreateTagElement(TAG).putString("s" + plan.slot, plan.id);
    }

    static void remove(ItemStack stack, int slot) {
        CompoundNBT tag = stack.getTagElement(TAG);
        if (tag != null) {
            tag.remove("s" + slot);
        }
    }

    public static float sum(ItemStack stack, int effect) {
        float total = stack.getItem() instanceof WeaponItem
                ? Legends.value(stack.getItem().getRegistryName().getPath(), effect) : 0;
        for (int slot = 0; slot < SLOTS; slot++) {
            Blueprint plan = installed(stack, slot);
            if (plan != null) {
                total += plan.value(effect);
            }
        }
        return total;
    }

    /** The class bit of a weapon or shield, or 0 for anything else. */
    private static int classOf(ItemStack stack) {
        if (stack.getItem() instanceof BwShieldItem) {
            return Blueprint.SHIELD;
        }
        return stack.getItem() instanceof WeaponItem
                ? Blueprint.CLASS.getOrDefault(stack.getItem().getRegistryName().getPath(), 0) : 0;
    }

    public static boolean fits(Blueprint plan, ItemStack stack) {
        return (plan.fits & classOf(stack)) != 0;
    }

    public static float damage(ItemStack stack) {
        return ((WeaponItem) stack.getItem()).stats.damage + sum(stack, DMG);
    }

    public static float speed(ItemStack stack) {
        return ((WeaponItem) stack.getItem()).stats.speed * (1 + sum(stack, SPD));
    }

    public static double reach(ItemStack stack) {
        return ((WeaponItem) stack.getItem()).stats.reach + sum(stack, REACH);
    }

    public static float stamina(ItemStack stack) {
        return ((WeaponItem) stack.getItem()).stats.stamina * (1 + sum(stack, STAM));
    }

    public static float block(ItemStack stack) {
        float base = stack.getItem() instanceof BwShieldItem ? ((BwShieldItem) stack.getItem()).kind.block
                : ((WeaponItem) stack.getItem()).stats.block;
        return Math.max(0, Math.min(1, base + sum(stack, BLOCK)));
    }

    /** "+1.5 damage" in green, its drawbacks in red. */
    public static List<ITextComponent> effects(Blueprint plan) {
        return lines(plan::value);
    }

    static List<ITextComponent> lines(java.util.function.IntFunction<Float> values) {
        List<ITextComponent> lines = new ArrayList<>();
        for (int i = 0; i < Blueprint.FX.length; i++) {
            float value = values.apply(i);
            if (value == 0) {
                continue;
            }
            boolean percent = !(i == DMG || i == REACH || i == KNOCK || i == DUEL || i == CROWD
                    || i == PARRY || i == BASH);
            String number = percent ? Math.round(value * 100) + "%"
                    : value == Math.round(value) ? String.valueOf(Math.round(value)) : String.valueOf(value);
            boolean good = (i == STAM || i == COST) ? value < 0 : value > 0;
            lines.add(new TranslationTextComponent("bladewound.fx." + Blueprint.FX[i],
                    (value > 0 ? "+" : "") + number)
                    .withStyle(good ? TextFormatting.GREEN : TextFormatting.RED));
        }
        return lines;
    }

    static void describe(ItemStack stack, List<ITextComponent> lines) {
        for (int slot = 0; slot < SLOTS; slot++) {
            Blueprint plan = installed(stack, slot);
            IFormattableTextComponent line = new TranslationTextComponent(slotKey(stack, slot))
                    .append(": ").withStyle(TextFormatting.DARK_AQUA);
            line.append(plan == null ? new StringTextComponent("-")
                    : new TranslationTextComponent("bladewound.plan." + plan.id));
            lines.add(line);
        }
    }

    public static String slotKey(ItemStack stack, int slot) {
        return (stack.getItem() instanceof BwShieldItem ? "bladewound.shield_slot." : "bladewound.slot.") + slot;
    }
}
