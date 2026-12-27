package com.example.chivalry.client.combat;

import com.example.chivalry.combat.AttackDirection;
import com.example.chivalry.combat.CombatState;

/** Copy of the server's state, used only for display. */
public final class ClientCombatState {
    private static CombatState state = CombatState.IDLE;
    private static AttackDirection direction = AttackDirection.SLASH_RIGHT;
    private static int elapsed;
    private static int duration;
    private static float stamina = 100;
    private static float maxStamina = 100;
    private static boolean riposte;

    private ClientCombatState() {
    }

    public static void apply(CombatState newState, AttackDirection newDirection, int newElapsed,
                             int newDuration, float newStamina, float newMax, boolean newRiposte) {
        state = newState;
        direction = newDirection;
        elapsed = newElapsed;
        duration = newDuration;
        stamina = newStamina;
        maxStamina = newMax;
        riposte = newRiposte;
    }

    public static void tick() {
        if (state != CombatState.IDLE && elapsed < duration) {
            elapsed++;
        }
    }

    public static void reset() {
        apply(CombatState.IDLE, direction, 0, 0, maxStamina, maxStamina, false);
    }

    public static CombatState getState() { return state; }
    public static AttackDirection getDirection() { return direction; }
    public static float getProgress() { return duration == 0 ? 0 : (float) elapsed / duration; }
    public static float getStaminaRatio() { return maxStamina <= 0 ? 0 : stamina / maxStamina; }
    public static boolean hasRiposte() { return riposte; }
}
