package com.example.chivalry.combat;

/** Numbers of one weapon. */
public final class WeaponProfile {
    public static final WeaponProfile DEFAULT =
            new WeaponProfile("sword", DamageType.CUT, false, 3.2D, 1.0F, 6, 1.1F, 1.2F);

    public final String id;
    public final DamageType type;
    public final boolean twoHanded;
    public final double reach;
    public final float speed;
    public final float damage;
    public final float stabMultiplier;
    public final float overheadMultiplier;

    public WeaponProfile(String id, DamageType type, boolean twoHanded, double reach, float speed,
                         float damage, float stabMultiplier, float overheadMultiplier) {
        this.id = id;
        this.type = type;
        this.twoHanded = twoHanded;
        this.reach = reach;
        this.speed = speed;
        this.damage = damage;
        this.stabMultiplier = stabMultiplier;
        this.overheadMultiplier = overheadMultiplier;
    }

    public AttackTimings timings(AttackDirection direction) {
        switch (direction) {
            case OVERHEAD:
                return scaled(11, 6, 11);
            case STAB:
                return scaled(10, 4, 11);
            default:
                return scaled(9, 6, 10);
        }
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

    private AttackTimings scaled(int windup, int release, int recovery) {
        return new AttackTimings(Math.max(4, Math.round(windup * speed)),
                Math.max(3, Math.round(release * speed)), Math.max(5, Math.round(recovery * speed)));
    }
}
