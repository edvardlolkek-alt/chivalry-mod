package com.example.chivalry.weapon;

import com.example.chivalry.combat.WeaponProfile;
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
    public void appendHoverText(ItemStack stack, World world, List<ITextComponent> lines, ITooltipFlag flag) {
        lines.add(new TranslationTextComponent("chivalry.type." + profile.type.name().toLowerCase(Locale.ROOT))
                .withStyle(TextFormatting.GOLD));
        lines.add(new TranslationTextComponent(profile.twoHanded ? "chivalry.hands.two" : "chivalry.hands.one")
                .withStyle(TextFormatting.GRAY));
    }
}
