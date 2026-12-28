package com.example.chivalry.combat;

import java.util.EnumSet;
import java.util.Set;

/** Numbers of one weapon. */
public final class WeaponProfile {
    public static final WeaponProfile DEFAULT = new WeaponProfile("sword", DamageType.CUT, false, 3.0D, 1.6F,
            6, .2F, .225F, .2F, 1.1F, 1.2F, 3, 0, 0);

    public final String id;
    public final DamageType type;
    public final boolean twoHanded;
    public final double reach;
    /** Attacks per second, decides how long the recovery is. */
    public final float speed;
    public final float damage;
    private final float slashWindup;
    private final float stabWindup;
    private final float overheadWindup;
    public final float stabMultiplier;
    public final float overheadMultiplier;
    public final int maxTargets;
    public final float armorPierce;
    public final float knockback;
    private final Set<Trait> traits = EnumSet.noneOf(Trait.class);

    public WeaponProfile(String id, DamageType type, boolean twoHanded, double reach, float speed, float damage,
                         float slashWindup, float stabWindup, float overheadWindup, float stabMultiplier,
                         float overheadMultiplier, int maxTargets, float armorPierce, float knockback,
                         Trait... traits) {
        this.id = id;
        this.type = type;
        this.twoHanded = twoHanded;
        this.reach = reach;
        this.speed = speed;
        this.damage = damage;
        this.slashWindup = slashWindup;
        this.stabWindup = stabWindup;
        this.overheadWindup = overheadWindup;
        this.stabMultiplier = stabMultiplier;
        this.overheadMultiplier = overheadMultiplier;
        this.maxTargets = maxTargets;
        this.armorPierce = armorPierce;
        this.knockback = knockback;
        for (Trait trait : traits) {
            this.traits.add(trait);
        }
    }

    public boolean has(Trait trait) {
        return traits.contains(trait);
    }

    /**
     * @param scale how much longer than in Chivalry 2 the windups are; Minecraft's 20 ticks per second
     *              and network delay need more time to react
     */
    public AttackTimings timings(AttackDirection direction, float scale) {
        float windup = direction == AttackDirection.STAB ? stabWindup
                : direction == AttackDirection.OVERHEAD ? overheadWindup : slashWindup;
        return new AttackTimings(Math.max(4, Math.round(windup * 20 * scale)),
                direction == AttackDirection.STAB ? 4 : 6,
                Math.max(5, Math.round(16 / speed)));
    }

    public float damageMultiplier(AttackDirection direction) {
        switch (direction) {
            case OVERHEAD:
                return overheadMultiplier;
            case STAB:
                return stabMultiplier;
            default:
                return 1.0F;
        }
    }
}
