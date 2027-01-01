package com.example.bladewound;

import com.example.bladewound.client.CaliphateModel;
import com.example.bladewound.client.CrusaderModel;
import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** The two armies wear armour with shapes of their own. */
public final class SetArmorItem extends ArmorItem {
    SetArmorItem(WarArmor material, EquipmentSlotType slot, Properties properties) {
        super(material, slot, properties);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    @SuppressWarnings("unchecked")
    public <A extends BipedModel<?>> A getArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlotType slot,
                                                     A normal) {
        return (A) (getMaterial() == WarArmor.CRUSADER ? CrusaderModel.of(slot) : CaliphateModel.of(slot));
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
        return BladeWound.MOD_ID + ":textures/models/armor/"
                + (getMaterial() == WarArmor.CRUSADER ? "crusader_knight" : "caliphate_warrior") + ".png";
    }
}
