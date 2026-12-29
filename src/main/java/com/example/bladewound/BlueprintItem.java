package com.example.bladewound;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.IFormattableTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;

import java.util.List;

/** A drawing of one improvement. It is kept after use: installing costs only iron. */
public final class BlueprintItem extends Item {
    private static final String[] CLASSES = {"sword", "dagger", "axe", "blunt", "pole", "shield"};
    public final Blueprint plan;

    public BlueprintItem(Blueprint plan, Properties properties) {
        super(properties.stacksTo(1));
        this.plan = plan;
    }

    @Override
    public void appendHoverText(ItemStack stack, World world, List<ITextComponent> lines, ITooltipFlag flag) {
        boolean shield = plan.fits == Blueprint.SHIELD;
        lines.add(new TranslationTextComponent((shield ? "bladewound.shield_slot." : "bladewound.slot.") + plan.slot)
                .withStyle(TextFormatting.GOLD));
        IFormattableTextComponent classes = new StringTextComponent("");
        boolean first = true;
        for (int i = 0; i < CLASSES.length; i++) {
            if ((plan.fits & 1 << i) != 0) {
                classes.append(first ? "" : ", ").append(new TranslationTextComponent("bladewound.class." + CLASSES[i]));
                first = false;
            }
        }
        lines.add(new TranslationTextComponent("bladewound.plan.fits", classes).withStyle(TextFormatting.GRAY));
        lines.addAll(Plans.effects(plan));
    }
}
