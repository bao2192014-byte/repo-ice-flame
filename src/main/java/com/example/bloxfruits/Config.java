package com.example.bloxfruits;

import net.minecraftforge.common.ForgeConfigSpec;

public final class Config {
    private static final ForgeConfigSpec.Builder B = new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec.IntValue MAX_LEVEL = B.defineInRange("maxLevel", 300, 1, 300);
    public static final ForgeConfigSpec.DoubleValue XP_MULTIPLIER = B.defineInRange("xpMultiplier", 1.0, 0.0, 1000.0);
    public static final ForgeConfigSpec.LongValue MAX_XP_PER_LEVEL = B.defineInRange("maxXpPerLevel", 1000L, 1L, 1_000_000_000L);
    public static final ForgeConfigSpec.DoubleValue DAMAGE_PER_POINT = B.defineInRange("damagePerPoint", 0.005, 0.0, 0.1);
    public static final ForgeConfigSpec.DoubleValue MAX_DAMAGE_BONUS = B.defineInRange("maxDamageBonus", 1.5, 0.0, 10.0);
    public static final ForgeConfigSpec.DoubleValue SPEED_PER_POINT = B.defineInRange("speedPerPoint", 0.0005, 0.0, 0.01);
    public static final ForgeConfigSpec.DoubleValue MAX_SPEED_BONUS = B.defineInRange("maxSpeedBonus", 0.10, 0.0, 0.5);
    public static final ForgeConfigSpec.BooleanValue KEEP_STATS_ON_DEATH = B.define("keepStatsOnDeath", true);
    public static final ForgeConfigSpec.BooleanValue CONSUME_VANILLA_XP = B.comment("true: mob XP feeds only the fruit level (no orbs)").define("consumeVanillaXp", false);
    public static final ForgeConfigSpec.DoubleValue BASE_ENERGY = B.defineInRange("baseEnergy", 100.0, 1.0, 10000.0);
    public static final ForgeConfigSpec.DoubleValue ENERGY_PER_LEVEL = B.defineInRange("energyPerLevel", 1.0, 0.0, 100.0);
    public static final ForgeConfigSpec.DoubleValue MAX_ENERGY_BONUS = B.defineInRange("maxEnergyBonus", 200.0, 0.0, 10000.0);
    public static final ForgeConfigSpec.DoubleValue ENERGY_REGEN = B.comment("per tick").defineInRange("energyRegen", 0.5, 0.0, 100.0);
    public static final ForgeConfigSpec.BooleanValue LOGIA = B.define("logiaReflex", true);
    public static final ForgeConfigSpec.DoubleValue LOGIA_CHANCE = B.defineInRange("logiaChance", 0.5, 0.0, 1.0);
    public static final ForgeConfigSpec.DoubleValue LOGIA_MAX_DAMAGE = B.defineInRange("logiaMaxDamage", 5.0, 0.0, 100.0);
    public static final ForgeConfigSpec.BooleanValue DASH_IFRAMES = B.define("dashIframes", true);
    public static final ForgeConfigSpec.DoubleValue LOOT_MULTIPLIER = B.defineInRange("lootChanceMultiplier", 1.0, 0.0, 100.0);
    public static final ForgeConfigSpec SPEC = B.build();
}
