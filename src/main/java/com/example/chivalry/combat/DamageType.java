package com.example.chivalry.combat;

public enum DamageType {
    /** Passes through several enemies, best speed and reach. */
    CUT(3, 0.0F, 1.0F),
    /** Cleaves the whole crowd, stronger against armour. */
    CHOP(Integer.MAX_VALUE, 0.01F, 1.2F),
    /** Stops on the first target so the next attack starts sooner; drains blockers. */
    BLUNT(1, 0.02F, 1.5F);

    public final int maxTargets;
    public final float bonusPerArmorPoint;
    public final float blockDrain;

    DamageType(int maxTargets, float bonusPerArmorPoint, float blockDrain) {
        this.maxTargets = maxTargets;
        this.bonusPerArmorPoint = bonusPerArmorPoint;
        this.blockDrain = blockDrain;
    }
}
