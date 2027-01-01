package com.example.bladewound;

import java.util.HashMap;
import java.util.Map;

/** The built in powers of the legendary weapons, counted like blueprints that cannot be removed. */
public final class Legends {
    private static final Map<String, float[]> ALL = new HashMap<>();

    static {
        add("naugladur_hammer", Plans.KNOCK, 0.7F, Plans.FRACT, 0.12F);
        add("turin_hammer", Plans.PIERCE, 0.35F, Plans.CRACK, 0.2F);
        add("magni_axe", Plans.EXECUTE, 0.3F, Plans.HOOK, 0.25F);
        add("maximus_gladius", Plans.CROWD, 0.15F, Plans.COUNTER, 0.15F);
        add("tarim_sword", Plans.BLEED, 0.15F, Plans.HEAL, 0.12F);
    }

    private Legends() {
    }

    private static void add(String id, int first, float a, int second, float b) {
        float[] values = new float[Blueprint.FX.length];
        values[first] = a;
        values[second] = b;
        ALL.put(id, values);
    }

    static boolean is(String id) {
        return ALL.containsKey(id);
    }

    static float value(String id, int effect) {
        float[] values = ALL.get(id);
        return values == null ? 0 : values[effect];
    }
}
