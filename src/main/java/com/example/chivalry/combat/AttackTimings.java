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
}
