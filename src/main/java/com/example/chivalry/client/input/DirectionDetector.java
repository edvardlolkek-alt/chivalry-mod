package com.example.chivalry.client.input;

import com.example.chivalry.combat.AttackDirection;

/**
 * Turns recent mouse movement into an attack direction.
 * Pure Java, no Minecraft classes. Samples live in fixed arrays, so nothing is allocated per frame.
 */
public final class DirectionDetector {
    private static final int CAPACITY = 256;

    private final long[] times = new long[CAPACITY];
    private final double[] dx = new double[CAPACITY];
    private final double[] dy = new double[CAPACITY];
    private int next;
    private int size;
    private AttackDirection direction = AttackDirection.SLASH_RIGHT;

    /**
     * @param time      current time in milliseconds
     * @param moveX     mouse movement to the right
     * @param moveY     mouse movement downwards
     * @param windowMs  how far back movement is counted
     * @param threshold minimum movement inside the window
     * @param dominance how many times one axis must exceed the other
     * @param verticalBias weight of vertical movement; hands move sideways more easily than up and down
     */
    public AttackDirection update(long time, double moveX, double moveY,
                                  long windowMs, double threshold, double dominance, double verticalBias) {
        times[next] = time;
        dx[next] = moveX;
        dy[next] = moveY;
        next = (next + 1) % CAPACITY;
        size = Math.min(size + 1, CAPACITY);

        double sumX = 0;
        double sumY = 0;
        for (int i = 1; i <= size; i++) {
            int index = (next - i + CAPACITY) % CAPACITY;
            if (time - times[index] > windowMs) {
                break;
            }
            sumX += dx[index];
            sumY += dy[index];
        }

        double absX = Math.abs(sumX);
        double absY = Math.abs(sumY) * verticalBias;
        if (Math.max(absX, absY) >= threshold) {
            if (absX >= absY * dominance) {
                direction = sumX < 0 ? AttackDirection.SLASH_LEFT : AttackDirection.SLASH_RIGHT;
            } else if (absY >= absX * dominance) {
                direction = sumY < 0 ? AttackDirection.OVERHEAD : AttackDirection.STAB;
            }
        }
        return direction;
    }

    public AttackDirection getDirection() {
        return direction;
    }

    public void force(AttackDirection forced) {
        clearSamples();
        direction = forced;
    }

    public void clearSamples() {
        next = 0;
        size = 0;
    }
}
