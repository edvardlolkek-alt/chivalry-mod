package com.example.bladewound;

/** The five shields. All numbers of their balance are here. */
public enum ShieldKind {
    //            block  stamina  parry  durability  bash
    BUCKLER("buckler", 0.60F, 2.4F, 8, 200, 2.0F),
    ROUND("round_shield", 0.75F, 1.9F, 6, 336, 2.0F),
    KITE("kite_shield", 0.85F, 1.7F, 5, 420, 2.0F),
    TOWER("tower_shield", 1.00F, 1.5F, 3, 600, 3.0F),
    SPIKED("spiked_shield", 0.65F, 2.1F, 5, 300, 4.0F);

    public final String id;
    /** Share of a hit that is stopped. */
    public final float block;
    /** Stamina spent per point of damage blocked. */
    public final float cost;
    /** A block raised this many ticks before the hit is a parry. */
    public final int parryTicks;
    public final int durability;
    public final float bashDamage;

    ShieldKind(String id, float block, float cost, int parryTicks, int durability, float bashDamage) {
        this.id = id;
        this.block = block;
        this.cost = cost;
        this.parryTicks = parryTicks;
        this.durability = durability;
        this.bashDamage = bashDamage;
    }
}
