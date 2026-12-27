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
