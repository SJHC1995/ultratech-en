package com.halfsword.ultratech.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class UltraTechConfig {
    public static final ForgeConfigSpec COMMON_SPEC;

    public static final ForgeConfigSpec.BooleanValue ENABLE_MAINTENANCE;
    public static final ForgeConfigSpec.DoubleValue MAINTENANCE_DECAY_PER_TICK;
    public static final ForgeConfigSpec.IntValue WRENCH_REPAIR_PER_USE;

    public static final ForgeConfigSpec.DoubleValue ANIMAL_MILL_BASE_SU;
    public static final ForgeConfigSpec.DoubleValue ANIMAL_MILL_SU_PER_ANIMAL;
    public static final ForgeConfigSpec.IntValue ANIMAL_MILL_MAX_ANIMALS;
    public static final ForgeConfigSpec.IntValue ANIMAL_MILL_FEED_TICKS_PER_ITEM;

    public static final ForgeConfigSpec.DoubleValue WATER_WHEEL_BASE_SU;
    public static final ForgeConfigSpec.DoubleValue WATER_WHEEL_SU_PER_SPEED_LEVEL;
    public static final ForgeConfigSpec.DoubleValue WATER_WHEEL_SU_PER_IMMERSION;
    public static final ForgeConfigSpec.DoubleValue WATER_WHEEL_COLD_TEMPERATURE_PENALTY;

    public static final ForgeConfigSpec.DoubleValue WINDMILL_BASE_SU;
    public static final ForgeConfigSpec.DoubleValue WINDMILL_HEIGHT_BONUS_PER_16_BLOCKS;
    public static final ForgeConfigSpec.DoubleValue WINDMILL_OPENNESS_BONUS;
    public static final ForgeConfigSpec.DoubleValue WINDMILL_RAIN_MULTIPLIER;
    public static final ForgeConfigSpec.DoubleValue WINDMILL_THUNDER_MULTIPLIER;

    public static final ForgeConfigSpec.IntValue RESEARCH_COST_STAGE_1;
    public static final ForgeConfigSpec.IntValue RESEARCH_COST_STAGE_2;
    public static final ForgeConfigSpec.IntValue RESEARCH_COST_STAGE_3;
    public static final ForgeConfigSpec.IntValue RESEARCH_COST_MECHANICAL_GEARBOX;
    public static final ForgeConfigSpec.IntValue RESEARCH_COST_LOW_PRESSURE_BOILER;
    public static final ForgeConfigSpec.IntValue RESEARCH_COST_HIGH_PRESSURE_BOILER;
    public static final ForgeConfigSpec.IntValue RESEARCH_COST_ADVANCED_KINETIC_BUFFER;

    public static final ForgeConfigSpec.DoubleValue GEARBOX_RATIO_MIN;
    public static final ForgeConfigSpec.DoubleValue GEARBOX_RATIO_MAX;
    public static final ForgeConfigSpec.DoubleValue GEARBOX_RATIO_STEP;
    public static final ForgeConfigSpec.DoubleValue GEARBOX_BASE_EFFICIENCY;
    public static final ForgeConfigSpec.DoubleValue GEARBOX_RATIO_EFFICIENCY_PENALTY;
    public static final ForgeConfigSpec.DoubleValue GEARBOX_MAINTENANCE_DECAY_PER_TICK;
    public static final ForgeConfigSpec.IntValue GEARBOX_WRENCH_REPAIR_PER_USE;
    public static final ForgeConfigSpec.IntValue GEARBOX_MAX_INPUT_PER_SIDE_MILLI_SU;
    public static final ForgeConfigSpec.IntValue STRAIN_PIPE_TRANSFER_MILLI_SU;
    public static final ForgeConfigSpec.IntValue REINFORCED_STRAIN_PIPE_TRANSFER_MILLI_SU;
    public static final ForgeConfigSpec.IntValue RESONANT_STRAIN_PIPE_TRANSFER_MILLI_SU;

    public static final ForgeConfigSpec.DoubleValue LOW_PRESSURE_BOILER_BASE_SU;
    public static final ForgeConfigSpec.IntValue LOW_PRESSURE_BOILER_WATER_PER_TICK;
    public static final ForgeConfigSpec.IntValue LOW_PRESSURE_BOILER_WATER_PULL_PER_TICK;
    public static final ForgeConfigSpec.IntValue LOW_PRESSURE_BOILER_PREHEAT_TICKS;
    public static final ForgeConfigSpec.DoubleValue LOW_PRESSURE_BOILER_TEMP_RISE_PER_TICK;
    public static final ForgeConfigSpec.DoubleValue LOW_PRESSURE_BOILER_TEMP_FALL_PER_TICK;
    public static final ForgeConfigSpec.DoubleValue LOW_PRESSURE_BOILER_MAINTENANCE_DECAY_PER_TICK;

    public static final ForgeConfigSpec.DoubleValue HIGH_PRESSURE_BOILER_BASE_SU;
    public static final ForgeConfigSpec.IntValue HIGH_PRESSURE_BOILER_WATER_PER_TICK;
    public static final ForgeConfigSpec.IntValue HIGH_PRESSURE_BOILER_WATER_PULL_PER_TICK;
    public static final ForgeConfigSpec.IntValue HIGH_PRESSURE_BOILER_PREHEAT_TICKS;
    public static final ForgeConfigSpec.DoubleValue HIGH_PRESSURE_BOILER_TEMP_RISE_PER_TICK;
    public static final ForgeConfigSpec.DoubleValue HIGH_PRESSURE_BOILER_TEMP_FALL_PER_TICK;
    public static final ForgeConfigSpec.DoubleValue HIGH_PRESSURE_BOILER_PRESSURE_RISE_PER_TICK;
    public static final ForgeConfigSpec.DoubleValue HIGH_PRESSURE_BOILER_PRESSURE_FALL_PER_TICK;
    public static final ForgeConfigSpec.DoubleValue HIGH_PRESSURE_BOILER_MAINTENANCE_DECAY_PER_TICK;
    public static final ForgeConfigSpec.IntValue ADVANCED_KINETIC_BUFFER_CAPACITY_SU;
    public static final ForgeConfigSpec.IntValue ADVANCED_KINETIC_BUFFER_MAX_OUTPUT_SU;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.push("maintenance");
        ENABLE_MAINTENANCE = builder.comment("Enable maintenance decay for low-stage realtime SU machines.")
                .define("enableMaintenance", true);
        MAINTENANCE_DECAY_PER_TICK = builder.comment("Maintenance percentage lost per tick. 0.001 means 100 -> 0 in about 100000 ticks.")
                .defineInRange("maintenanceDecayPerTick", 0.001D, 0.0D, 1.0D);
        WRENCH_REPAIR_PER_USE = builder.comment("Maintenance percentage restored by one wrench use.")
                .defineInRange("wrenchRepairPerUse", 25, 1, 100);
        builder.pop();

        builder.push("animalMill");
        ANIMAL_MILL_BASE_SU = builder.comment("Animal mill base realtime output in SU/t, even without animals.")
                .defineInRange("baseSu", 0.5D, 0.0D, 1024.0D);
        ANIMAL_MILL_SU_PER_ANIMAL = builder.comment("Extra realtime output in SU/t per valid leashed animal.")
                .defineInRange("suPerAnimal", 2.0D, 0.0D, 1024.0D);
        ANIMAL_MILL_MAX_ANIMALS = builder.comment("Maximum animals counted by the animal mill. The machine hard-caps this at two tethered animals.")
                .defineInRange("maxAnimals", 2, 0, 2);
        ANIMAL_MILL_FEED_TICKS_PER_ITEM = builder.comment("Ticks of operation supplied by one hay feed item.")
                .defineInRange("feedTicksPerItem", 600, 1, 20000);
        builder.pop();

        builder.push("waterWheel");
        WATER_WHEEL_BASE_SU = builder.comment("Base realtime output when the water wheel detects valid water flow.")
                .defineInRange("baseSu", 2.0D, 0.0D, 4096.0D);
        WATER_WHEEL_SU_PER_SPEED_LEVEL = builder.comment("Additional SU/t per water-flow speed level.")
                .defineInRange("suPerSpeedLevel", 2.0D, 0.0D, 4096.0D);
        WATER_WHEEL_SU_PER_IMMERSION = builder.comment("Additional SU/t per immersion-depth block.")
                .defineInRange("suPerImmersionBlock", 1.0D, 0.0D, 4096.0D);
        WATER_WHEEL_COLD_TEMPERATURE_PENALTY = builder.comment("Output multiplier in very cold biomes where water mechanisms ice up.")
                .defineInRange("coldTemperaturePenalty", 0.75D, 0.0D, 1.0D);
        builder.pop();

        builder.push("windmill");
        WINDMILL_BASE_SU = builder.comment("Windmill tower base realtime output in SU/t.")
                .defineInRange("baseSu", 3.0D, 0.0D, 4096.0D);
        WINDMILL_HEIGHT_BONUS_PER_16_BLOCKS = builder.comment("Additional SU/t per 16 blocks above sea level.")
                .defineInRange("heightBonusPer16Blocks", 1.0D, 0.0D, 4096.0D);
        WINDMILL_OPENNESS_BONUS = builder.comment("Maximum SU/t openness bonus at 100% sky exposure.")
                .defineInRange("opennessBonus", 6.0D, 0.0D, 4096.0D);
        WINDMILL_RAIN_MULTIPLIER = builder.comment("Windmill output multiplier during rain.")
                .defineInRange("rainMultiplier", 1.20D, 0.0D, 8.0D);
        WINDMILL_THUNDER_MULTIPLIER = builder.comment("Windmill output multiplier during thunder storms.")
                .defineInRange("thunderMultiplier", 1.50D, 0.0D, 8.0D);
        builder.pop();

        builder.push("research");
        RESEARCH_COST_STAGE_1 = builder.comment("Research Data Stage 1 items required by generated research unlock metadata for stage 1 machines.")
                .defineInRange("stage1ResearchData", 10, 0, 1024);
        RESEARCH_COST_STAGE_2 = builder.comment("Research Data Stage 2 items required by generated research unlock metadata for stage 2 machines.")
                .defineInRange("stage2ResearchData", 20, 0, 1024);
        RESEARCH_COST_STAGE_3 = builder.comment("Research Data Stage 3 items required by generated research unlock metadata for stage 3 machines.")
                .defineInRange("stage3ResearchData", 30, 0, 1024);
        RESEARCH_COST_MECHANICAL_GEARBOX = builder.comment("Research Data items consumed by the stage 4 Mechanical Gearbox research-shaped unlock metadata.")
                .defineInRange("mechanicalGearboxResearchData", 15, 0, 1024);
        RESEARCH_COST_LOW_PRESSURE_BOILER = builder.comment("Research Data items consumed by the stage 5 Low Pressure Steam Boiler research-shaped unlock metadata.")
                .defineInRange("lowPressureBoilerResearchData", 20, 0, 1024);
        RESEARCH_COST_HIGH_PRESSURE_BOILER = builder.comment("Research Data items consumed by the stage 6 High Pressure Steam Boiler research-shaped unlock metadata.")
                .defineInRange("highPressureBoilerResearchData", 25, 0, 1024);
        RESEARCH_COST_ADVANCED_KINETIC_BUFFER = builder.comment("Research Data items consumed by the Advanced Kinetic Buffer research-shaped unlock metadata.")
                .defineInRange("advancedKineticBufferResearchData", 20, 0, 1024);
        builder.pop();

        builder.push("mechanicalGearbox");
        GEARBOX_RATIO_MIN = builder.comment("Minimum realtime SU gear ratio for the stage 4 Mechanical Gearbox.")
                .defineInRange("gearRatioMin", 0.25D, 0.05D, 64.0D);
        GEARBOX_RATIO_MAX = builder.comment("Maximum realtime SU gear ratio for the stage 4 Mechanical Gearbox.")
                .defineInRange("gearRatioMax", 4.0D, 0.05D, 64.0D);
        GEARBOX_RATIO_STEP = builder.comment("Gear ratio adjustment step used by GUI buttons and the Torque Wrench.")
                .defineInRange("gearRatioStep", 0.05D, 0.01D, 1.0D);
        GEARBOX_BASE_EFFICIENCY = builder.comment("Mechanical Gearbox efficiency at 1.00 ratio before maintenance modifiers.")
                .defineInRange("baseEfficiency", 0.95D, 0.0D, 1.0D);
        GEARBOX_RATIO_EFFICIENCY_PENALTY = builder.comment("Efficiency lost per absolute ratio point away from 1.00.")
                .defineInRange("ratioEfficiencyPenalty", 0.01D, 0.0D, 1.0D);
        GEARBOX_MAINTENANCE_DECAY_PER_TICK = builder.comment("Mechanical Gearbox maintenance percentage lost per tick.")
                .defineInRange("maintenanceDecayPerTick", 0.002D, 0.0D, 1.0D);
        GEARBOX_WRENCH_REPAIR_PER_USE = builder.comment("Mechanical Gearbox maintenance percentage restored by one normal Wrench use.")
                .defineInRange("wrenchRepairPerUse", 20, 1, 100);
        GEARBOX_MAX_INPUT_PER_SIDE_MILLI_SU = builder.comment("Maximum milli-SU accepted per side per receive call. 1000 milli-SU = 1 SU.")
                .defineInRange("maxInputPerSideMilliSu", 256_000, 1, Integer.MAX_VALUE / 4);
        builder.pop();

        builder.push("strainPipe");
        STRAIN_PIPE_TRANSFER_MILLI_SU = builder.comment("Realtime SU pipe transfer limit per receive call. 1000 milli-SU = 1 SU.")
                .defineInRange("transferMilliSu", 128_000, 1, Integer.MAX_VALUE / 4);
        REINFORCED_STRAIN_PIPE_TRANSFER_MILLI_SU = builder.comment("Reinforced realtime SU pipe transfer limit per receive call. 1000 milli-SU = 1 SU.")
                .defineInRange("reinforcedTransferMilliSu", 512_000, 1, Integer.MAX_VALUE / 4);
        RESONANT_STRAIN_PIPE_TRANSFER_MILLI_SU = builder.comment("Resonant realtime SU pipe transfer limit per receive call. 1000 milli-SU = 1 SU.")
                .defineInRange("resonantTransferMilliSu", 2_048_000, 1, Integer.MAX_VALUE / 4);
        builder.pop();

        builder.push("lowPressureSteamBoiler");
        LOW_PRESSURE_BOILER_BASE_SU = builder.comment("Base realtime output in SU/t at 150C.")
                .defineInRange("baseSu", 8.0D, 0.0D, 4096.0D);
        LOW_PRESSURE_BOILER_WATER_PER_TICK = builder.comment("Water consumed per active heating tick in mB.")
                .defineInRange("waterPerTick", 4, 1, 1000);
        LOW_PRESSURE_BOILER_WATER_PULL_PER_TICK = builder.comment("Maximum water pulled from adjacent fluid handlers per tick in mB.")
                .defineInRange("waterPullPerTick", 80, 1, 4000);
        LOW_PRESSURE_BOILER_PREHEAT_TICKS = builder.comment("Nominal preheat time from ambient to working temperature; exposed for pack balancing.")
                .defineInRange("preheatTicks", 100, 1, 20000);
        LOW_PRESSURE_BOILER_TEMP_RISE_PER_TICK = builder.comment("Boiler temperature rise in Celsius per tick while supplied with fuel and water.")
                .defineInRange("temperatureRisePerTick", 0.5D, 0.0D, 100.0D);
        LOW_PRESSURE_BOILER_TEMP_FALL_PER_TICK = builder.comment("Boiler temperature fall in Celsius per tick while starved or inactive.")
                .defineInRange("temperatureFallPerTick", 1.0D, 0.0D, 100.0D);
        LOW_PRESSURE_BOILER_MAINTENANCE_DECAY_PER_TICK = builder.comment("Low Pressure Steam Boiler maintenance percentage lost per tick.")
                .defineInRange("maintenanceDecayPerTick", 0.0015D, 0.0D, 1.0D);
        builder.pop();

        builder.push("highPressureSteamBoiler");
        HIGH_PRESSURE_BOILER_BASE_SU = builder.comment("Base realtime output in SU/t at 200C and neutral pressure.")
                .defineInRange("baseSu", 18.0D, 0.0D, 8192.0D);
        HIGH_PRESSURE_BOILER_WATER_PER_TICK = builder.comment("Water consumed per active heating tick in mB.")
                .defineInRange("waterPerTick", 20, 1, 2000);
        HIGH_PRESSURE_BOILER_WATER_PULL_PER_TICK = builder.comment("Maximum water pulled from adjacent fluid handlers per tick in mB.")
                .defineInRange("waterPullPerTick", 400, 1, 8000);
        HIGH_PRESSURE_BOILER_PREHEAT_TICKS = builder.comment("Nominal preheat time from ambient to working temperature.")
                .defineInRange("preheatTicks", 150, 1, 20000);
        HIGH_PRESSURE_BOILER_TEMP_RISE_PER_TICK = builder.comment("Temperature rise in Celsius per tick while supplied with fuel and water.")
                .defineInRange("temperatureRisePerTick", 0.8D, 0.0D, 100.0D);
        HIGH_PRESSURE_BOILER_TEMP_FALL_PER_TICK = builder.comment("Temperature fall in Celsius per tick while starved or inactive.")
                .defineInRange("temperatureFallPerTick", 1.2D, 0.0D, 100.0D);
        HIGH_PRESSURE_BOILER_PRESSURE_RISE_PER_TICK = builder.comment("Pressure percentage gained per tick while at working temperature with enough water.")
                .defineInRange("pressureRisePerTick", 0.2D, 0.0D, 10.0D);
        HIGH_PRESSURE_BOILER_PRESSURE_FALL_PER_TICK = builder.comment("Pressure percentage lost per tick while cooling or starved.")
                .defineInRange("pressureFallPerTick", 0.35D, 0.0D, 10.0D);
        HIGH_PRESSURE_BOILER_MAINTENANCE_DECAY_PER_TICK = builder.comment("High Pressure Steam Boiler maintenance percentage lost per tick.")
                .defineInRange("maintenanceDecayPerTick", 0.002D, 0.0D, 1.0D);
        builder.pop();

        builder.push("advancedKineticBuffer");
        ADVANCED_KINETIC_BUFFER_CAPACITY_SU = builder.comment("Advanced Kinetic Buffer capacity in whole SU.")
                .defineInRange("capacitySu", 500_000, 1, Integer.MAX_VALUE / 1000);
        ADVANCED_KINETIC_BUFFER_MAX_OUTPUT_SU = builder.comment("Maximum Advanced Kinetic Buffer output in SU/t.")
                .defineInRange("maxOutputSu", 100, 1, 100_000);
        builder.pop();

        COMMON_SPEC = builder.build();
    }

    private UltraTechConfig() {
    }
}
