package com.example.chivalry.combat;

public enum CombatState {
    IDLE,
    WINDUP,
    RELEASE,
    RECOVERY,
    BLOCK,
    STAGGER;

    public String translationKey() {
        return "chivalry.state." + name().toLowerCase(java.util.Locale.ROOT);
    }
}
