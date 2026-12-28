package com.example.chivalry.combat;

/** Tunable numbers of the state machine. All durations are in ticks. */
public final class CombatRules {
    public float maxStamina = 100;
    public float windupScale = 2.0F;
    public float regenPerTick = 1.2F;
    public int regenDelay = 20;
    public boolean mirrorSlashCounter = false;

    public float attackCost = 8;
    public float missCost = 6;
    public float feintCost = 10;
    public float morphCost = 8;
    public float blockCost = 20;
    public float parryCost = 6;

    public int parryWindow = 5;
    public int maxBlock = 30;
    public int blockCooldown = 8;
    public int parriedRecovery = 18;
    public int hitStagger = 8;
    public int guardBreakStagger = 24;
    public int riposteWindow = 10;
    public int counterWindow = 7;
    public int pointOfNoReturn = 3;
    public int comboInput = 5;
    public int maxChain = 3;
}
