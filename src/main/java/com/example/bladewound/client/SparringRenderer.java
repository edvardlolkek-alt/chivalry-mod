package com.example.bladewound.client;

import com.example.bladewound.BladeWound;
import com.example.bladewound.SparringEntity;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.entity.BipedRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.layers.BipedArmorLayer;
import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.util.ResourceLocation;

/** Shows what the bot is about to do: a raised arm is a blow coming, a crossed one a guard. */
final class SparringRenderer extends BipedRenderer<SparringEntity, BipedModel<SparringEntity>> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(BladeWound.MOD_ID, "textures/entity/sparring.png");

    SparringRenderer(EntityRendererManager manager) {
        super(manager, new BipedModel<>(0.0F), 0.5F);
        addLayer(new BipedArmorLayer<>(this, new BipedModel<>(0.5F), new BipedModel<>(1.0F)));
    }

    @Override
    public void render(SparringEntity bot, float yaw, float partial, MatrixStack matrix, IRenderTypeBuffer buffer,
                       int light) {
        int stance = bot.stance();
        model.rightArmPose = stance == SparringEntity.GUARD ? BipedModel.ArmPose.BLOCK
                : stance == SparringEntity.WINDUP ? BipedModel.ArmPose.THROW_SPEAR : BipedModel.ArmPose.ITEM;
        model.leftArmPose = stance == SparringEntity.GUARD ? BipedModel.ArmPose.BLOCK : BipedModel.ArmPose.EMPTY;
        super.render(bot, yaw, partial, matrix, buffer, light);
    }

    @Override
    public ResourceLocation getTextureLocation(SparringEntity bot) {
        return TEXTURE;
    }
}
