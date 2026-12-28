package com.example.chivalry.client.anim;

import com.example.chivalry.client.input.CombatInputHandler;
import com.example.chivalry.combat.CombatState;
import com.example.chivalry.weapon.Weapons;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.ClientPlayerEntity;
import net.minecraft.client.renderer.entity.PlayerRenderer;
import net.minecraft.client.renderer.model.ItemCameraTransforms;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Quaternion;
import net.minecraft.util.math.vector.Vector3f;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Draws the sword arm from the current pose instead of the vanilla hand. */
public final class FirstPersonAnimator {
    private static final float SHOULDER_X = 0.75F;
    private static final float SHOULDER_Y = -1.15F;
    private static final float SHOULDER_Z = -0.05F;

    private final CombatInputHandler input;
    private float sprint;

    public FirstPersonAnimator(CombatInputHandler input) {
        this.input = input;
    }

    @SubscribeEvent
    public void onRenderHand(RenderHandEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientPlayerEntity player = minecraft.player;
        if (event.getHand() != Hand.MAIN_HAND || player == null
                || !Weapons.isWeapon(event.getItemStack().getItem())) {
            return;
        }
        Animations.Actor actor = Animations.get(player.getId());
        if (!input.isCombatMode() && !actor.isActive()) {
            return;
        }
        actor.setStance(Stances.of(Weapons.profile(event.getItemStack().getItem())));
        event.setCanceled(true);
        float[] pose = actor.pose(event.getPartialTicks());
        boolean idle = actor.getState() == CombatState.IDLE;
        sprint += ((idle && player.isSprinting() ? 1.0F : 0.0F) - sprint) * 0.12F;
        float breath = idle
                ? MathHelper.sin((player.tickCount + event.getPartialTicks()) * 0.07F) * 0.01F : 0.0F;
        MatrixStack matrix = event.getMatrixStack();
        float x = pose[AnimationLibrary.FP_X];
        float y = pose[AnimationLibrary.FP_Y] + breath - 0.14F * sprint;
        float z = pose[AnimationLibrary.FP_Z];

        if (!player.isInvisible()) {
            drawArm(minecraft, player, event, matrix, x, y - 0.12F, z + 0.08F);
        }

        matrix.pushPose();
        matrix.translate(x, y, z);
        matrix.mulPose(Vector3f.YP.rotationDegrees(pose[AnimationLibrary.FP_YAW]));
        matrix.mulPose(Vector3f.ZP.rotationDegrees(pose[AnimationLibrary.FP_ROLL] + 22.0F * sprint));
        matrix.mulPose(Vector3f.XP.rotationDegrees(pose[AnimationLibrary.FP_PITCH] - 18.0F * sprint));
        minecraft.getItemInHandRenderer().renderItem(player, event.getItemStack(),
                ItemCameraTransforms.TransformType.FIRST_PERSON_RIGHT_HAND, false,
                matrix, event.getBuffers(), event.getLight());
        matrix.popPose();
    }

    /** Stretches the arm from a fixed shoulder to the grip, so hand and sword stay together. */
    private void drawArm(Minecraft minecraft, ClientPlayerEntity player, RenderHandEvent event,
                         MatrixStack matrix, float x, float y, float z) {
        float dx = x - SHOULDER_X;
        float dy = y - SHOULDER_Y;
        float dz = z - SHOULDER_Z;
        float length = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        dx /= length;
        dy /= length;
        dz /= length;
        float axisLength = (float) Math.sqrt(dz * dz + dx * dx);

        matrix.pushPose();
        matrix.translate(x, y, z);
        if (axisLength > 0.001F) {
            float angle = (float) Math.toDegrees(Math.acos(dy));
            matrix.mulPose(new Quaternion(new Vector3f(dz / axisLength, 0, -dx / axisLength), angle, true));
        }
        // Move the hand end of the arm model to the origin.
        matrix.translate(6.0F / 16.0F, -12.0F / 16.0F, 0.0F);
        PlayerRenderer renderer = (PlayerRenderer) (Object) minecraft.getEntityRenderDispatcher().getRenderer(player);
        renderer.renderRightHand(matrix, event.getBuffers(), event.getLight(), player);
        matrix.popPose();
    }

    /** A slight camera lean into the swing. */
    @SubscribeEvent
    public void onCamera(EntityViewRenderEvent.CameraSetup event) {
        ClientPlayerEntity player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        Animations.Actor actor = Animations.get(player.getId());
        if (actor.getState() != CombatState.WINDUP && actor.getState() != CombatState.RELEASE
                && actor.getState() != CombatState.RECOVERY) {
            return;
        }
        float twist = actor.pose((float) event.getRenderPartialTicks())[AnimationLibrary.BODY_YAW];
        event.setRoll(event.getRoll() + twist * 0.05F);
    }
}
