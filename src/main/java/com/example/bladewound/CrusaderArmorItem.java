package com.example.bladewound;

import com.example.bladewound.client.CrusaderModel;
import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** Crusader armour has its own shape: great helm, pauldrons, tabard and cape. */
public final class CrusaderArmorItem extends ArmorItem {
    CrusaderArmorItem(EquipmentSlotType slot, Properties properties) {
        super(WarArmor.CRUSADER, slot, properties);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    @SuppressWarnings("unchecked")
    public <A extends BipedModel<?>> A getArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlotType slot,
                                                     A normal) {
        return (A) CrusaderModel.of(slot);
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
        return BladeWound.MOD_ID + ":textures/models/armor/crusader_knight.png";
    }
}
