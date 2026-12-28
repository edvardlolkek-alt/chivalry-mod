package com.example.chivalry.config;

import com.example.chivalry.combat.CombatRules;
import net.minecraftforge.common.ForgeConfigSpec;

public final class CommonConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue DEBUG_LOG;
    public static final ForgeConfigSpec.DoubleValue MAX_STAMINA;
    public static final ForgeConfigSpec.DoubleValue REGEN_PER_TICK;
    public static final ForgeConfigSpec.IntValue REGEN_DELAY;
    public static final ForgeConfigSpec.IntValue PARRY_WINDOW;
    public static final ForgeConfigSpec.DoubleValue WINDUP_SCALE;
    public static final ForgeConfigSpec.IntValue MAX_COMPENSATION_MS;
    public static final ForgeConfigSpec.BooleanValue MIRROR_SLASH_COUNTER;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.push("general");
        DEBUG_LOG = builder.comment("Extra combat logging for testing").define("debugLog", false);
        builder.pop();
        builder.push("combat");
        MAX_STAMINA = builder.defineInRange("maxStamina", 100.0D, 20.0D, 500.0D);
        REGEN_PER_TICK = builder.defineInRange("staminaRegenPerTick", 1.2D, 0.0D, 20.0D);
        REGEN_DELAY = builder.defineInRange("staminaRegenDelayTicks", 20, 0, 200);
        WINDUP_SCALE = builder.comment("Windup length compared with Chivalry 2 (1.0 = same, very fast)")
                .defineInRange("windupScale", 2.0D, 1.0D, 4.0D);
        MAX_COMPENSATION_MS = builder.comment("Most ping (ms) that hit detection and parry make up for, 0 = off")
                .defineInRange("maxLagCompensationMs", 200, 0, 500);
        PARRY_WINDOW = builder.defineInRange("parryWindowTicks", 5, 1, 20);
        MIRROR_SLASH_COUNTER = builder.comment("Counter a slash with the opposite slash")
                .define("mirrorSlashCounter", false);
        builder.pop();
        SPEC = builder.build();
    }

    private CommonConfig() {
    }

    public static CombatRules rules() {
        CombatRules rules = new CombatRules();
        rules.maxStamina = MAX_STAMINA.get().floatValue();
        rules.regenPerTick = REGEN_PER_TICK.get().floatValue();
        rules.regenDelay = REGEN_DELAY.get();
        rules.parryWindow = PARRY_WINDOW.get();
        rules.windupScale = WINDUP_SCALE.get().floatValue();
        rules.mirrorSlashCounter = MIRROR_SLASH_COUNTER.get();
        return rules;
    }
}
