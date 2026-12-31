package com.example.bladewound;

import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.IArmorMaterial;
import net.minecraft.item.Items;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;

/** The crusader is heavier and steadier, the caliphate warrior lighter and quicker. */
public enum WarArmor implements IArmorMaterial {
    CRUSADER("crusader", new int[]{2, 5, 7, 3}, 1.0F, 0.05F),
    CALIPHATE("caliphate", new int[]{2, 5, 6, 2}, 0.0F, 0.0F);

    // Boots, leggings, chestplate, helmet.
    private static final int[] DURABILITY = {13, 15, 16, 11};
    private final String name;
    private final int[] defence;
    private final float toughness;
    private final float steadiness;

    WarArmor(String name, int[] defence, float toughness, float steadiness) {
        this.name = name;
        this.defence = defence;
        this.toughness = toughness;
        this.steadiness = steadiness;
    }

    @Override
    public int getDurabilityForSlot(EquipmentSlotType slot) {
        return DURABILITY[slot.getIndex()] * 18;
    }

    @Override
    public int getDefenseForSlot(EquipmentSlotType slot) {
        return defence[slot.getIndex()];
    }

    @Override
    public int getEnchantmentValue() {
        return 9;
    }

    @Override
    public SoundEvent getEquipSound() {
        return SoundEvents.ARMOR_EQUIP_IRON;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return Ingredient.of(Items.IRON_INGOT);
    }

    @Override
    public String getName() {
        return BladeWound.MOD_ID + ":" + name;
    }

    @Override
    public float getToughness() {
        return toughness;
    }

    @Override
    public float getKnockbackResistance() {
        return steadiness;
    }
}
