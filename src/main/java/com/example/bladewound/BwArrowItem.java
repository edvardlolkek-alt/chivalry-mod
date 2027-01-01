package com.example.bladewound;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.item.ArrowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** Arrows for the bows, bolts for the crossbows. */
public final class BwArrowItem extends ArrowItem {
    public final boolean bolt;

    BwArrowItem(Properties properties, boolean bolt) {
        super(properties);
        this.bolt = bolt;
    }

    @Override
    public AbstractArrowEntity createArrow(World world, ItemStack stack, LivingEntity shooter) {
        BwArrowEntity arrow = new BwArrowEntity(shooter, world, bolt);
        // A crossbow has no hook for its damage, so the bolt asks who is shooting it.
        for (ItemStack held : shooter.getHandSlots()) {
            if (bolt && held.getItem() instanceof BwCrossbowItem) {
                arrow.setBaseDamage(((BwCrossbowItem) held.getItem()).damage);
                break;
            }
        }
        return arrow;
    }
}
