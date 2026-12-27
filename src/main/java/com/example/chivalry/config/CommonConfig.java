package com.example.chivalry.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class CommonConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue DEBUG_LOG;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.push("general");
        DEBUG_LOG = builder.comment("Extra combat logging for testing").define("debugLog", false);
        builder.pop();
        SPEC = builder.build();
    }

    private CommonConfig() {
    }
}
