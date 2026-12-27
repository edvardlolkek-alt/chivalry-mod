package com.example.chivalry.combat;

/** Phase lengths of one attack, in ticks. */
public final class AttackTimings {
    public final int windup;
    public final int release;
    public final int recovery;

    public AttackTimings(int windup, int release, int recovery) {
        this.windup = windup;
        this.release = release;
        this.recovery = recovery;
    }

    public int total() {
        return windup + release + recovery;
    }

    public AttackPhase phaseAt(int elapsed) {
        if (elapsed < windup) {
            return AttackPhase.WINDUP;
        }
        if (elapsed < windup + release) {
            return AttackPhase.RELEASE;
        }
        return elapsed < total() ? AttackPhase.RECOVERY : AttackPhase.DONE;
    }
}
