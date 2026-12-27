package com.example.chivalry.combat;

public enum AttackPhase {
    WINDUP,
    RELEASE,
    RECOVERY,
    DONE;

    public String translationKey() {
        return "chivalry.phase." + name().toLowerCase(java.util.Locale.ROOT);
    }
}
