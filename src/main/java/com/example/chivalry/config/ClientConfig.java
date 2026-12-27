package com.example.chivalry.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class ClientConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.DoubleValue SENSITIVITY;
    public static final ForgeConfigSpec.DoubleValue THRESHOLD;
    public static final ForgeConfigSpec.DoubleValue DOMINANCE;
    public static final ForgeConfigSpec.IntValue WINDOW_MS;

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
        builder.pop();
        SPEC = builder.build();
    }

    private ClientConfig() {
    }
}
