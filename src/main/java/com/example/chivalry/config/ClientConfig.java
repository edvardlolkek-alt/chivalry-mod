package com.example.chivalry.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class ClientConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.DoubleValue SENSITIVITY;
    public static final ForgeConfigSpec.DoubleValue THRESHOLD;
    public static final ForgeConfigSpec.DoubleValue DOMINANCE;
    public static final ForgeConfigSpec.IntValue WINDOW_MS;
    public static final ForgeConfigSpec.DoubleValue VERTICAL_BIAS;
    public static final ForgeConfigSpec.BooleanValue WHEEL_ATTACKS;
    public static final ForgeConfigSpec.BooleanValue AUTO_COMBAT;
    public static final ForgeConfigSpec.BooleanValue HINTS;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.push("directionalInput");
        SENSITIVITY = builder.comment("Mouse movement multiplier for direction detection")
                .defineInRange("sensitivity", 1.0D, 0.1D, 5.0D);
        THRESHOLD = builder.comment("Minimum movement that changes the direction. Higher = fewer accidental changes")
                .defineInRange("threshold", 30.0D, 5.0D, 300.0D);
        DOMINANCE = builder.comment("How clearly one axis must win over the other (rejects diagonals)")
                .defineInRange("dominance", 1.3D, 1.0D, 3.0D);
        WINDOW_MS = builder.comment("Time window of counted movement, milliseconds")
                .defineInRange("windowMs", 100, 30, 400);
        VERTICAL_BIAS = builder.comment("Higher = overhead and stab are easier to select")
                .defineInRange("verticalBias", 1.8D, 1.0D, 4.0D);
        WHEEL_ATTACKS = builder.comment("Mouse wheel up stabs, wheel down strikes overhead (sword in combat mode)")
                .define("wheelAttacks", true);
        AUTO_COMBAT = builder.comment("Turn combat mode on when a weapon is taken in hand")
                .define("autoCombatMode", true);
        HINTS = builder.comment("Show what to do in the current situation")
                .define("hints", true);
        builder.pop();
        SPEC = builder.build();
    }

    private ClientConfig() {
    }
}
