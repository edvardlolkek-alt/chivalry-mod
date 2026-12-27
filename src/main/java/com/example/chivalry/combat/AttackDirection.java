package com.example.chivalry.combat;

public enum AttackDirection {
    OVERHEAD,
    SLASH_LEFT,
    SLASH_RIGHT,
    STAB;

    public String translationKey() {
        return "chivalry.direction." + name().toLowerCase(java.util.Locale.ROOT);
    }
}
