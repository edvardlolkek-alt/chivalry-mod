package com.example.chivalry.client.combat;

import com.example.chivalry.combat.AttackDirection;
import com.example.chivalry.combat.AttackPhase;
import com.example.chivalry.combat.AttackTimings;

/** Copy of the server's attack, used only for display. */
public final class ClientAttackState {
    private static final int REQUEST_TIMEOUT = 10;

    private static AttackDirection direction;
    private static AttackTimings timings;
    private static int elapsed;
    private static int waiting;

    private ClientAttackState() {
    }

    public static boolean canRequest() {
        return timings == null && waiting == 0;
    }

    public static void requested() {
        waiting = REQUEST_TIMEOUT;
    }

    public static void start(AttackDirection newDirection, AttackTimings newTimings) {
        waiting = 0;
        elapsed = 0;
        direction = newDirection;
        timings = newTimings.total() > 0 ? newTimings : null;
    }

    public static void tick() {
        if (waiting > 0) {
            waiting--;
        }
        if (timings != null && ++elapsed >= timings.total()) {
            timings = null;
        }
    }

    public static void reset() {
        timings = null;
        waiting = 0;
    }

    public static boolean isAttacking() {
        return timings != null;
    }

    public static AttackDirection getDirection() {
        return direction;
    }

    public static AttackPhase getPhase() {
        return timings == null ? AttackPhase.DONE : timings.phaseAt(elapsed);
    }

    public static float getProgress() {
        return timings == null ? 0.0F : (float) elapsed / timings.total();
    }
}
