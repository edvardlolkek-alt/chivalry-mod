package com.example.bladewound.client;

import com.example.bladewound.ImpactMessage;
import com.example.bladewound.SwingStyle;
import com.example.bladewound.WeaponItem;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.ClientPlayerEntity;
import net.minecraft.client.renderer.model.ItemCameraTransforms;
import net.minecraft.util.Hand;
import net.minecraft.util.math.vector.Vector3f;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Own first person swings for every kind of weapon, recoil from a guard and camera shake. */
public final class SwingAnim {
    /** Moment of the blow, as a share of the whole swing. */
    private static final float STRIKE = 0.5F;
    // x, y, z, pitch, yaw, roll: wound up, then struck. Mirrored for the left hand.
    private static final float[][][] KEYS = {
            {{0.02F, 0.2F, -0.08F, 5, -10, -38}, {-0.45F, -0.05F, -0.2F, -65, 15, 80}},       // slash
            {{-0.1F, 0.24F, -0.14F, 18, 0, -12}, {-0.22F, -0.08F, -0.25F, -95, 0, 12}},          // chop
            {{0.0F, 0.08F, 0.22F, -68, 0, -5}, {-0.28F, 0.18F, -0.55F, -82, 8, 0}},            // thrust
            {{0.1F, 0.1F, 0.0F, -75, -60, 0}, {-0.55F, 0.12F, -0.2F, -82, 65, 0}}};            // sweep

    private static long start;
    private static long length = 1;
    private static boolean stopped;
    /** Alternate slashes come back the other way. */
    private static boolean backhand;
    private static float shake;
    private static long shakeAt;

    static void start(float attacksPerSecond) {
        start = System.currentTimeMillis();
        length = (long) Math.max(260, Math.min(650, 620 / Math.max(0.1F, attacksPerSecond)));
        stopped = false;
        backhand = !backhand;
    }

    public static void impact(int type, float strength) {
        long now = System.currentTimeMillis();
        if (type == ImpactMessage.STOPPED) {
            stopped = true;
        }
        // Your own blow is felt when the blade arrives, not when you click.
        shakeAt = type == ImpactMessage.TAKEN ? now : Math.max(now, start + (long) (length * STRIKE));
        shake = Math.min(1.0F, strength);
    }

    private static float smooth(float t) {
        t = Math.max(0, Math.min(1, t));
        return t * t * (3 - 2 * t);
    }

    /** 0..1 of the current swing; a stopped blade bounces back from the point of impact. */
    private static float progress() {
        float p = (System.currentTimeMillis() - start) / (float) length;
        if (stopped && p > STRIKE * 0.8F) {
            p = Math.max(0, STRIKE * 0.8F - (p - STRIKE * 0.8F) * 1.4F);
            return p <= 0 ? 1 : p;
        }
        return p;
    }

    private static void pose(MatrixStack matrix, SwingStyle style, int side, float p, float equip) {
        float[] wound = KEYS[style.ordinal()][0];
        float[] struck = KEYS[style.ordinal()][1];
        float[] now = new float[6];
        for (int i = 0; i < 6; i++) {
            if (p >= 1) {
                now[i] = 0;
            } else if (p < 0.25F) {
                now[i] = wound[i] * smooth(p / 0.25F);
            } else if (p < STRIKE) {
                now[i] = wound[i] + (struck[i] - wound[i]) * smooth((p - 0.25F) / (STRIKE - 0.25F));
            } else {
                now[i] = struck[i] * (1 - smooth((p - STRIKE) / (1 - STRIKE)));
            }
        }
        if (style == SwingStyle.SLASH && backhand) {
            now[5] *= 0.6F;
            now[4] = -now[4] * 2;
        }
        matrix.translate(side * (0.56F + now[0]), -0.52F + now[1] - equip * 0.3F, -0.72F + now[2]);
        matrix.mulPose(Vector3f.YP.rotationDegrees(side * now[4]));
        matrix.mulPose(Vector3f.ZP.rotationDegrees(side * now[5]));
        matrix.mulPose(Vector3f.XP.rotationDegrees(now[3]));
    }

    @SubscribeEvent
    public void onHand(RenderHandEvent event) {
        ClientPlayerEntity player = Minecraft.getInstance().player;
        if (player == null || player.isUsingItem() || player.isInvisible()
                || !(player.getMainHandItem().getItem() instanceof WeaponItem)
                || event.getHand() == Hand.OFF_HAND && !WeaponItem.paired(player)) {
            return;
        }
        int side = (event.getHand() == Hand.MAIN_HAND) == (player.getMainArm() == net.minecraft.util.HandSide.RIGHT)
                ? 1 : -1;
        float p = progress();
        if (p >= 1) {
            // Digging and the like still use the game's own swing timer.
            float vanilla = player.getAttackAnim(event.getPartialTicks());
            p = vanilla > 0 ? vanilla : 1;
        }
        MatrixStack matrix = event.getMatrixStack();
        matrix.pushPose();
        pose(matrix, SwingStyle.of((WeaponItem) player.getMainHandItem().getItem()), side, p,
                event.getEquipProgress());
        Minecraft.getInstance().getItemInHandRenderer().renderItem(player, event.getItemStack(),
                side > 0 ? ItemCameraTransforms.TransformType.FIRST_PERSON_RIGHT_HAND
                        : ItemCameraTransforms.TransformType.FIRST_PERSON_LEFT_HAND,
                side < 0, matrix, event.getBuffers(), event.getLight());
        matrix.popPose();
        event.setCanceled(true);
    }

    @SubscribeEvent
    public void onCamera(EntityViewRenderEvent.CameraSetup event) {
        float age = (System.currentTimeMillis() - shakeAt) / 220.0F;
        if (age < 0 || age >= 1) {
            return;
        }
        float power = shake * (1 - age) * (1 - age);
        event.setPitch(event.getPitch() + (float) Math.sin(age * 26) * 2.2F * power);
        event.setRoll(event.getRoll() + (float) Math.sin(age * 19) * 3.0F * power);
    }
}
