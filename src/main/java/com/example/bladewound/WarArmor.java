package com.example.bladewound;

import net.minecraft.entity.LivingEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Item;
import net.minecraft.item.IArmorMaterial;
import net.minecraft.item.Items;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;

/** The crusader is heavier and steadier, the caliphate warrior lighter and quicker. */
public enum WarArmor implements IArmorMaterial {
    // Vanilla takes 4% off a blow per point: full plate stops about 45%, not the 70% of diamond.
    CRUSADER("crusader", new int[]{2, 4, 5, 2}, 0.5F, 0.05F),
    CALIPHATE("caliphate", new int[]{1, 3, 4, 2}, 0.0F, 0.0F),
    PLATE("plate", new int[]{2, 4, 6, 2}, 1.0F, 0.05F),
    BRIGANDINE("brigandine", new int[]{1, 4, 5, 2}, 0.5F, 0.0F),
    GAMBESON("gambeson", new int[]{1, 3, 3, 1}, 0.0F, 0.0F);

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

    /** The share of a blow of this kind that gets through to a part wearing this armour. */
    float damage(Kind kind) {
        switch (this) {
            case PLATE:
                return kind == Kind.CUT ? 0.75F : kind == Kind.BLUNT ? 1.15F : 0.95F;
            case BRIGANDINE:
                return kind == Kind.CHOP ? 0.75F : 0.95F;
            case GAMBESON:
                return kind == Kind.BLUNT ? 0.7F : kind == Kind.CUT ? 1.1F : 1.0F;
            default:
                return 1.0F;
        }
    }

    /** How much of the chance of this kind's effect (bleeding, crack, fracture) is left. */
    float effect(Kind kind) {
        boolean guards = this == PLATE && kind == Kind.CUT || this == BRIGANDINE && kind == Kind.CHOP
                || this == GAMBESON && kind == Kind.BLUNT;
        return guards ? 0.25F : 1.0F;
    }

    /** The armour over this part of the body, or null. Boots only add armour points. */
    static WarArmor over(LivingEntity entity, int part) {
        EquipmentSlotType slot = part == Body.HEAD ? EquipmentSlotType.HEAD
                : part == Body.LEFT_LEG || part == Body.RIGHT_LEG ? EquipmentSlotType.LEGS : EquipmentSlotType.CHEST;
        Item item = entity.getItemBySlot(slot).getItem();
        return item instanceof ArmorItem && ((ArmorItem) item).getMaterial() instanceof WarArmor
                ? (WarArmor) ((ArmorItem) item).getMaterial() : null;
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
