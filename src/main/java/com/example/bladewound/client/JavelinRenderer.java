package com.example.bladewound.client;

import com.example.bladewound.JavelinEntity;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.model.ItemCameraTransforms;
import net.minecraft.client.renderer.texture.AtlasTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3f;

/** The javelin picture laid along the line of flight, twice and crossed so it shows from any side. */
final class JavelinRenderer extends EntityRenderer<JavelinEntity> {
    /** The picture is 1.24 blocks from corner to corner; a javelin is 1.8. */
    private static final float SCALE = 1.45F;

    JavelinRenderer(EntityRendererManager manager) {
        super(manager);
    }

    @Override
    public void render(JavelinEntity entity, float yaw, float partial, MatrixStack matrix, IRenderTypeBuffer buffer,
                       int light) {
        matrix.pushPose();
        matrix.mulPose(Vector3f.YP.rotationDegrees(MathHelper.lerp(partial, entity.yRotO, entity.yRot) - 90.0F));
        matrix.mulPose(Vector3f.ZP.rotationDegrees(MathHelper.lerp(partial, entity.xRotO, entity.xRot)));
        // The point goes a little into what it hit, the shaft stays outside.
        matrix.translate(-0.6D, 0.0D, 0.0D);
        for (int side = 0; side < 2; side++) {
            matrix.pushPose();
            matrix.mulPose(Vector3f.XP.rotationDegrees(side * 90.0F));
            matrix.mulPose(Vector3f.ZP.rotationDegrees(-45.0F));
            matrix.scale(SCALE, SCALE, SCALE);
            Minecraft.getInstance().getItemRenderer().renderStatic(entity.item(),
                    ItemCameraTransforms.TransformType.NONE, light, OverlayTexture.NO_OVERLAY, matrix, buffer);
            matrix.popPose();
        }
        matrix.popPose();
        super.render(entity, yaw, partial, matrix, buffer, light);
    }

    @Override
    public ResourceLocation getTextureLocation(JavelinEntity entity) {
        return AtlasTexture.LOCATION_BLOCKS;
    }
}
