package com.example.bladewound.client;

import com.example.bladewound.BwArrowEntity;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;

/** Flies with the look of a vanilla arrow. */
final class BoltRenderer extends ArrowRenderer<BwArrowEntity> {
    private static final ResourceLocation TEXTURE = new ResourceLocation("textures/entity/projectiles/arrow.png");

    BoltRenderer(EntityRendererManager manager) {
        super(manager);
    }

    @Override
    public ResourceLocation getTextureLocation(BwArrowEntity entity) {
        return TEXTURE;
    }
}
