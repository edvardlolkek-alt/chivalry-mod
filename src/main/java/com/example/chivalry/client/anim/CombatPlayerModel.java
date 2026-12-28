package com.example.chivalry.client.anim;

import com.example.chivalry.combat.CombatState;
import com.example.chivalry.combat.WeaponProfile;
import com.example.chivalry.weapon.Weapons;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.model.PlayerModel;
import net.minecraft.entity.LivingEntity;

/** The vanilla player model with the combat pose applied on top. Armor and held items follow it. */
public final class CombatPlayerModel<T extends LivingEntity> extends PlayerModel<T> {
    private static final float RAD = (float) Math.PI / 180.0F;

    public CombatPlayerModel(boolean slim) {
        super(0.0F, slim);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        // Age 0 means the game is only drawing a first person arm.
        if (ageInTicks == 0.0F) {
            return;
        }
        Animations.Actor actor = Animations.get(entity.getId());
        if (!actor.isActive()) {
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
        // A one-handed weapon leaves the other arm free, except while blocking.
        WeaponProfile weapon = Weapons.profile(entity.getMainHandItem().getItem());
        if (weapon == null || weapon.twoHanded || actor.getState() == CombatState.BLOCK) {
            leftArm.xRot = pose[AnimationLibrary.L_PITCH] * RAD;
            leftArm.yRot = pose[AnimationLibrary.L_YAW] * RAD + twist;
            leftArm.zRot = pose[AnimationLibrary.L_ROLL] * RAD;
        }

        // Fighting stance while standing still.
        if (limbSwingAmount < 0.1F && !riding) {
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
}
