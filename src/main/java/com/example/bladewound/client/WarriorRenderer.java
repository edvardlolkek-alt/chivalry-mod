package com.example.bladewound.client;

import com.example.bladewound.BladeWound;
import com.example.bladewound.WarriorEntity;
import net.minecraft.client.renderer.entity.BipedRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.layers.BipedArmorLayer;
import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.util.ResourceLocation;

final class WarriorRenderer extends BipedRenderer<WarriorEntity, BipedModel<WarriorEntity>> {
    private static final ResourceLocation CRUSADER =
            new ResourceLocation(BladeWound.MOD_ID, "textures/entity/crusader.png");
    private static final ResourceLocation SARACEN =
            new ResourceLocation(BladeWound.MOD_ID, "textures/entity/saracen.png");

    WarriorRenderer(EntityRendererManager manager) {
        super(manager, new BipedModel<>(0.0F), 0.5F);
        addLayer(new BipedArmorLayer<>(this, new BipedModel<>(0.5F), new BipedModel<>(1.0F)));
    }

    @Override
    public ResourceLocation getTextureLocation(WarriorEntity warrior) {
        return warrior.crusader() ? CRUSADER : SARACEN;
    }
}
