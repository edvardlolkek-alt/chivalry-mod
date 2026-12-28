package com.example.chivalry.weapon;

import com.example.chivalry.combat.Trait;
import com.example.chivalry.combat.WeaponProfile;
import net.minecraft.block.BlockState;
import net.minecraftforge.common.ToolType;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemTier;
import net.minecraft.item.SwordItem;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;

import java.util.List;
import java.util.Locale;

public final class WeaponItem extends SwordItem {
    private final WeaponProfile profile;

    public WeaponItem(WeaponProfile profile, Properties properties) {
        // Total attack damage = 1 (hand) + 2 (iron) + bonus.
        super(ItemTier.IRON, Math.round(profile.damage) - 3, -2.4F, properties);
        this.profile = profile;
    }

    public WeaponProfile getProfile() {
        return profile;
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        for (ToolType tool : getToolTypes(stack)) {
            if (state.isToolEffective(tool)) {
                return profile.has(Trait.BREAKS_BLOCKS) ? 12.0F : 6.0F;
            }
        }
        return super.getDestroySpeed(stack, state);
    }

    @Override
    public void appendHoverText(ItemStack stack, World world, List<ITextComponent> lines, ITooltipFlag flag) {
        lines.add(new TranslationTextComponent("chivalry.type." + profile.type.name().toLowerCase(Locale.ROOT))
                .withStyle(TextFormatting.GOLD));
        lines.add(new TranslationTextComponent(profile.twoHanded ? "chivalry.hands.two" : "chivalry.hands.one")
                .withStyle(TextFormatting.GRAY));
        lines.add(new TranslationTextComponent("chivalry.reach", String.valueOf(profile.reach))
                .withStyle(TextFormatting.GRAY));
        lines.add(new TranslationTextComponent("chivalry.damage", String.valueOf(profile.damage))
                .withStyle(TextFormatting.GRAY));
        if (profile.armorPierce > 0) {
            lines.add(new TranslationTextComponent("chivalry.pierce", Math.round(profile.armorPierce * 100))
                    .withStyle(TextFormatting.AQUA));
        }
        if (profile.knockback > 0) {
            lines.add(new TranslationTextComponent("chivalry.knockback").withStyle(TextFormatting.AQUA));
        }
        for (Trait trait : Trait.values()) {
            if (profile.has(trait)) {
                lines.add(new TranslationTextComponent("chivalry.trait." + trait.name().toLowerCase(Locale.ROOT))
                        .withStyle(TextFormatting.AQUA));
            }
        }
    }
}
