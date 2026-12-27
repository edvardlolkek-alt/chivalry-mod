package com.example.chivalry.combat;

/**
 * Where the blade is during the release, relative to the look direction, and whether it touches a target.
 * Because it follows the camera, turning with or against the swing makes contact earlier or later
 * (accel and drag).
 */
public final class BladeSweep {
    private static final double SLASH_ARC = 70;
    private static final int STEPS = 4;

    private BladeSweep() {
    }

    /**
     * Checks one tick of the release. Angles are in degrees, Minecraft convention
     * (yaw grows to the right, pitch grows downwards), positions are relative to the attacker's eyes.
     */
    public static boolean hits(AttackDirection direction, int tick, int releaseTicks,
                               float fromYaw, float toYaw, float fromPitch, float toPitch,
                               double dx, double minY, double maxY, double dz, double halfWidth, double reach) {
        double flat = Math.sqrt(dx * dx + dz * dz);
        double edge = Math.max(0, flat - halfWidth);
        double targetYaw = Math.toDegrees(Math.atan2(-dx, dz));
        double widthAngle = Math.toDegrees(Math.atan2(halfWidth, Math.max(flat, 0.1)));
        double near = Math.max(edge, 0.3);
        double topPitch = -Math.toDegrees(Math.atan2(maxY, near));
        double bottomPitch = -Math.toDegrees(Math.atan2(minY, near));

        for (int step = 0; step <= STEPS; step++) {
            double sub = (double) step / STEPS;
            double progress = (tick + sub) / releaseTicks;
            double yaw = fromYaw + wrap(toYaw - fromYaw) * sub;
            double pitch = fromPitch + (toPitch - fromPitch) * sub;
            double range = reach;
            double yawSlack = widthAngle + 9;
            switch (direction) {
                case SLASH_LEFT:
                    yaw += -SLASH_ARC + 2 * SLASH_ARC * progress;
                    break;
                case SLASH_RIGHT:
                    yaw += SLASH_ARC - 2 * SLASH_ARC * progress;
                    break;
                case OVERHEAD:
                    pitch += -70 + 115 * progress;
                    yawSlack = widthAngle + 18;
                    break;
                default:
                    range = 1.5 + (reach + 0.3 - 1.5) * progress;
                    break;
            }
            boolean vertical;
            if (direction == AttackDirection.SLASH_LEFT || direction == AttackDirection.SLASH_RIGHT) {
                double height = -Math.tan(Math.toRadians(Math.max(-80, Math.min(80, pitch)))) * flat;
                vertical = height >= minY - 0.6 && height <= maxY + 0.6;
            } else {
                vertical = pitch >= topPitch - 8 && pitch <= bottomPitch + 8;
            }
            if (vertical && edge <= range && Math.abs(wrap(targetYaw - yaw)) <= yawSlack) {
                return true;
            }
        }
        return false;
    }

    static double wrap(double degrees) {
        double result = degrees % 360;
        if (result >= 180) {
            result -= 360;
        }
        return result < -180 ? result + 360 : result;
    }
}
