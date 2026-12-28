package com.example.chivalry.client.anim;

import com.example.chivalry.combat.AttackDirection;
import com.example.chivalry.combat.CombatState;

/**
 * All keyframes in one place. Pure data and math.
 *
 * First person: hand position in camera space and blade rotation in degrees
 * (pitch: negative tips the blade forward; yaw: positive sweeps to the left; roll: positive tilts left).
 * Third person: arm and body angles in degrees (arm pitch -90 is forward, -180 is up;
 * positive yaw turns to the player's right) and how far the right shoulder is pushed back.
 */
public final class AnimationLibrary {
    public static final int FP_X = 0, FP_Y = 1, FP_Z = 2, FP_PITCH = 3, FP_YAW = 4, FP_ROLL = 5;
    public static final int R_PITCH = 6, R_YAW = 7, R_ROLL = 8, L_PITCH = 9, L_YAW = 10, L_ROLL = 11;
    public static final int BODY_YAW = 12, R_PUSH = 13;
    public static final int SIZE = 14;

    public static final int ONE_HAND = 0, DAGGER = 1, GREATSWORD = 2, POLE = 3, SPEAR = 4, SHORT_SPEAR = 5,
            SHOULDER = 6;
    /** How each kind of weapon is held while nothing else happens. */
    private static final float[][] STANCES = {
            pose(0.56F, -0.52F, -0.72F, 0, 0, 0, -25, 0, 5, 0, 0, 0, 0, 0),
            pose(0.50F, -0.46F, -0.68F, -25, 0, 8, -50, -8, 5, 0, 0, 0, -5, 0),
            pose(0.30F, -0.55F, -0.80F, -15, 0, 20, -50, -20, 0, -55, 38, 0, 10, 0),
            pose(0.50F, -0.62F, -0.75F, -35, 15, 38, -35, -25, 10, -75, 40, 0, 18, 0),
            pose(0.48F, -0.48F, -0.60F, -80, 6, 0, -15, -5, 8, -68, 35, 0, 28, 0.5F),
            pose(0.58F, -0.40F, -0.58F, -75, 3, 0, -20, 0, 10, 0, 0, 0, 5, 0),
            pose(0.66F, -0.46F, -0.60F, 30, 0, -28, -112, 5, 12, -40, 30, 0, 6, 0),
    };
    private static final float[] BLOCK =
            pose(0.20F, -0.28F, -0.75F, -10, 0, 78, -95, -35, 0, -85, 45, 0, -10, 0);
    private static final float[] STAGGER =
            pose(0.70F, -0.80F, -0.65F, 25, -20, -35, 15, 30, 35, 15, -30, -35, 20, 1);

    // Order: end of windup, middle of release, end of release.
    private static final float[][] SLASH_RIGHT = {
            pose(0.85F, -0.25F, -0.70F, -40, -80, -25, -100, 100, 25, -40, 20, 0, 40, 1),
            pose(0.25F, -0.35F, -1.00F, -85, 0, 0, -90, 5, 0, -30, 0, -10, 0, 0),
            pose(-0.35F, -0.45F, -0.85F, -85, 80, 20, -80, -70, -10, -10, -30, -20, -40, -1),
    };
    private static final float[][] SLASH_LEFT = {
            pose(-0.15F, -0.25F, -0.70F, -40, 80, 25, -105, -75, -10, -70, -20, 0, -40, -1),
            pose(0.30F, -0.35F, -1.00F, -85, 0, 0, -90, 5, 0, -40, 25, 0, 0, 0),
            pose(0.95F, -0.45F, -0.80F, -85, -80, -20, -80, 90, 20, -20, 10, -20, 40, 1),
    };
    private static final float[][] OVERHEAD = {
            pose(0.40F, -0.05F, -0.70F, 45, 0, -10, -195, -10, 10, -185, 20, -10, 15, 1),
            pose(0.35F, -0.20F, -0.95F, -45, 0, 0, -110, -15, 0, -100, 25, 0, 0, 0),
            pose(0.30F, -0.80F, -0.95F, -115, 0, 0, -25, -20, 0, -25, 25, 0, -20, -1),
    };
    private static final float[][] STAB = {
            pose(0.62F, -0.45F, -0.40F, -85, -5, 0, 20, 10, 10, -70, 30, 0, 45, 1),
            pose(0.35F, -0.38F, -1.00F, -88, 0, 0, -30, -5, 0, -40, 10, -15, 0, -0.3F),
            pose(0.15F, -0.33F, -1.40F, -90, 3, 0, -60, -15, 0, -15, -10, -25, -35, -1.5F),
    };

    private AnimationLibrary() {
    }

    private static float[] pose(float... values) {
        if (values.length != SIZE) {
            throw new IllegalArgumentException("pose needs " + SIZE + " values");
        }
        return values;
    }

    /** Writes the pose for a state at the given progress (0..1) into {@code out}. */
    public static void sample(CombatState state, AttackDirection direction, float progress, float[] out,
                              int stance) {
        float[] guard = STANCES[stance];
        float t = Math.max(0, Math.min(1, progress));
        float[][] keys = keys(direction);
        switch (state) {
            case WINDUP:
                // Fast pull back, then a readable hold before the strike.
                blend(guard, keys[0], 1 - (1 - t) * (1 - t) * (1 - t), out);
                break;
            case RELEASE:
                if (t < 0.5F) {
                    blend(keys[0], keys[1], t * 2, out);
                } else {
                    blend(keys[1], keys[2], t * 2 - 1, out);
                }
                break;
            case RECOVERY:
                blend(keys[2], guard, t * t * (3 - 2 * t), out);
                break;
            case BLOCK:
                blend(BLOCK, BLOCK, 0, out);
                break;
            case STAGGER:
                blend(STAGGER, guard, t * t, out);
                break;
            default:
                blend(guard, guard, 0, out);
        }
    }

    public static void blend(float[] from, float[] to, float t, float[] out) {
        for (int i = 0; i < SIZE; i++) {
            out[i] = from[i] + (to[i] - from[i]) * t;
        }
    }

    private static float[][] keys(AttackDirection direction) {
        switch (direction) {
            case OVERHEAD:
                return OVERHEAD;
            case STAB:
                return STAB;
            case SLASH_LEFT:
                return SLASH_LEFT;
            default:
                return SLASH_RIGHT;
        }
    }
}
