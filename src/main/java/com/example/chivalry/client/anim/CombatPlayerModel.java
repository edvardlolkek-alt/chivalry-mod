package com.example.chivalry.client.anim;

import com.example.chivalry.combat.CombatState;
import com.example.chivalry.combat.WeaponProfile;
import com.example.chivalry.weapon.Weapons;
import net.minecraft.client.Minecraft;
import net.minecraft.util.math.vector.Vector3f;
import net.minecraft.util.HandSide;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.model.PlayerModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;

/** The vanilla player model with the combat pose applied on top. Armor and held items follow it. */
public final class CombatPlayerModel<T extends LivingEntity> extends PlayerModel<T> {
    private static final float RAD = (float) Math.PI / 180.0F;

    /** Where the fist holds the weapon, in the arm's own pixels. */
    private static final float GRIP_X = -1.0F, GRIP_Y = 8.0F, GRIP_Z = -1.5F;
    private float wrist;
    private float lean;

    public CombatPlayerModel(boolean slim) {
        super(0.0F, slim);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        wrist = 0.0F;
        lean = 0.0F;
        // Age 0 means the game is only drawing a first person arm.
        if (ageInTicks == 0.0F) {
            return;
        }
        WeaponProfile weapon = Weapons.profile(entity.getMainHandItem().getItem());
        Animations.Actor actor = Animations.get(entity.getId());
        if (weapon != null) {
            actor.setStance(Stances.of(weapon));
        }
        boolean fighting = actor.getState() != CombatState.IDLE;
        // Without a weapon, or while swimming, gliding or eating, the vanilla pose stays.
        if (!fighting && (weapon == null || entity.isSwimming() || entity.isFallFlying() || entity.isUsingItem())) {
            return;
        }
        float[] pose = actor.pose(Minecraft.getInstance().getFrameTime());
        float twist = pose[AnimationLibrary.BODY_YAW] * RAD;
        float push = pose[AnimationLibrary.R_PUSH];

        body.yRot = twist;
        rightArm.x = -(float) Math.cos(twist) * 5.0F;
        rightArm.z = (float) Math.sin(twist) * 5.0F + push * 3.0F;
        leftArm.x = (float) Math.cos(twist) * 5.0F;
        leftArm.z = -(float) Math.sin(twist) * 5.0F;

        rightArm.xRot = pose[AnimationLibrary.R_PITCH] * RAD;
        rightArm.yRot = pose[AnimationLibrary.R_YAW] * RAD + twist;
        rightArm.zRot = pose[AnimationLibrary.R_ROLL] * RAD;
        wrist = weapon == null ? 0.0F : pose[AnimationLibrary.R_WRIST];
        lean = weapon == null ? 0.0F : pose[AnimationLibrary.R_LEAN];
        // A one-handed weapon leaves the other arm free, except while blocking.
        if (weapon == null || weapon.twoHanded || actor.getState() == CombatState.BLOCK) {
            leftArm.xRot = pose[AnimationLibrary.L_PITCH] * RAD;
            leftArm.yRot = pose[AnimationLibrary.L_YAW] * RAD + twist;
            leftArm.zRot = pose[AnimationLibrary.L_ROLL] * RAD;
        }

        if (!fighting) {
            // Breathing, the sway of walking, and the weapon dropping back while sprinting.
            float breath = MathHelper.sin(ageInTicks * 0.07F) * 0.035F;
            float step = MathHelper.cos(limbSwing * 0.6662F) * 0.18F * limbSwingAmount;
            float run = entity.isSprinting() ? 0.55F : 0.0F;
            rightArm.xRot += breath + step + run;
            leftArm.xRot += breath - step + (weapon.twoHanded ? run : 0.0F);
            rightArm.zRot += breath * 0.5F;
        }

        // A two-handed weapon is really held with both hands: the free arm reaches for the grip.
        if (weapon != null && weapon.twoHanded) {
            reachForGrip(Stances.offHand(actor.getStance()));
        }

        // Fighting stance while standing still.
        if (fighting && limbSwingAmount < 0.1F && !riding) {
            rightLeg.xRot = 0.25F;
            leftLeg.xRot = -0.25F;
            rightLeg.yRot = 0.15F;
            leftLeg.yRot = -0.15F;
        }

        rightSleeve.copyFrom(rightArm);
        leftSleeve.copyFrom(leftArm);
        rightPants.copyFrom(rightLeg);
        leftPants.copyFrom(leftLeg);
        jacket.copyFrom(body);
    }

    private void reachForGrip(float along) {
        float bend = wrist * RAD;
        Vector3f grip = new Vector3f(GRIP_X, GRIP_Y + along * MathHelper.sin(bend),
                GRIP_Z - along * MathHelper.cos(bend));
        grip.transform(Vector3f.XP.rotation(rightArm.xRot));
        grip.transform(Vector3f.YP.rotation(rightArm.yRot));
        grip.transform(Vector3f.ZP.rotation(rightArm.zRot));
        float dx = rightArm.x + grip.x() - leftArm.x - 1.0F;
        float dy = rightArm.y + grip.y() - leftArm.y;
        float dz = rightArm.z + grip.z() - leftArm.z;
        float length = MathHelper.sqrt(dx * dx + dy * dy + dz * dz);
        if (length < 0.001F) {
            return;
        }
        dx /= length;
        dy /= length;
        dz /= length;
        leftArm.xRot = -(float) Math.acos(MathHelper.clamp(dy, -1.0F, 1.0F));
        leftArm.yRot = (float) MathHelper.atan2(-dx, -dz);
        leftArm.zRot = 0.0F;
        // The shoulder gives a little so the hand lands on the grip.
        float give = MathHelper.clamp(length - 8.0F, -3.0F, 3.0F);
        leftArm.x += dx * give;
        leftArm.y += dy * give;
        leftArm.z += dz * give;
    }

    @Override
    public void translateToHand(HandSide side, MatrixStack matrix) {
        super.translateToHand(side, matrix);
        if (side == HandSide.RIGHT && (wrist != 0.0F || lean != 0.0F)) {
            matrix.translate(GRIP_X / 16.0F, GRIP_Y / 16.0F, GRIP_Z / 16.0F);
            matrix.mulPose(Vector3f.ZP.rotationDegrees(-lean));
            matrix.mulPose(Vector3f.XP.rotationDegrees(wrist));
            matrix.translate(-GRIP_X / 16.0F, -GRIP_Y / 16.0F, -GRIP_Z / 16.0F);
        }
    }
}
