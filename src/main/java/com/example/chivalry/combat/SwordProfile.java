package com.example.chivalry.combat;

/** Sword numbers. Starting values for testing, to be tuned. */
public final class SwordProfile {
    public static final double REACH = 3.2D;

    private static final AttackTimings SLASH = new AttackTimings(9, 6, 10);
    private static final AttackTimings OVERHEAD = new AttackTimings(11, 6, 11);
    private static final AttackTimings STAB = new AttackTimings(10, 4, 11);

    private SwordProfile() {
    }

    public static AttackTimings timings(AttackDirection direction) {
        switch (direction) {
            case OVERHEAD:
                return OVERHEAD;
            case STAB:
                return STAB;
            default:
                return SLASH;
        }
    }

    /** Smallest cosine between the look vector and the target that still counts as a hit. */
    public static double minAimCos(AttackDirection direction) {
        switch (direction) {
            case STAB:
                return 0.92D;
            case OVERHEAD:
                return 0.80D;
            default:
                return 0.55D;
        }
    }

    public static float damageMultiplier(AttackDirection direction) {
        switch (direction) {
            case OVERHEAD:
                return 1.2F;
            case STAB:
                return 1.1F;
            default:
                return 1.0F;
        }
    }
}
