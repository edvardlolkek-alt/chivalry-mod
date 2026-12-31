package com.example.bladewound;

/** How a weapon moves when it strikes. */
public enum SwingStyle {
    SLASH, CHOP, THRUST, SWEEP;

    public static SwingStyle of(WeaponItem item) {
        String id = item.getRegistryName().getPath();
        if (id.endsWith("spear") || id.equals("katar") || id.equals("rapier") || id.equals("knife")
                || id.equals("dagger")) {
            return THRUST;
        }
        if (id.equals("greatsword") || id.equals("highland_sword") || id.equals("glaive")
                || id.equals("quarterstaff") || id.equals("tarim_sword")) {
            return SWEEP;
        }
        return item.stats.kind == Kind.CUT ? SLASH : CHOP;
    }
}
