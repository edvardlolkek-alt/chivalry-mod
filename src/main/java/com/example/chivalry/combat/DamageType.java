package com.example.chivalry.combat;

public enum DamageType {
    /** Passes through several enemies, best speed and reach. */
    CUT(1.0F),
    /** Cleaves crowds and disables shields. */
    CHOP(1.2F),
    /** Stops on the first target so the next attack starts sooner; drains blockers. */
    BLUNT(1.5F);

    public final float blockDrain;

    DamageType(float blockDrain) {
        this.blockDrain = blockDrain;
    }
}
