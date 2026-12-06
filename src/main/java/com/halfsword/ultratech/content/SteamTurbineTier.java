package com.halfsword.ultratech.content;

import com.halfsword.ultratech.registry.ModFluids;
import net.minecraft.world.level.material.Fluid;

import java.util.Locale;
import java.util.function.Supplier;

public enum SteamTurbineTier {
    LOW_PRESSURE("low_pressure_steam_turbine", 1, "low_pressure_steam", 16, 8_000, 4_000, 0xFF6E7782, 0xFF7CCBFF),
    HIGH_PRESSURE("high_pressure_steam_turbine", 2, "high_pressure_steam", 24, 18_000, 6_000, 0xFF49515B, 0xFFFFB15C),
    STAGE_L3("steam_turbine", 3, "steam", 100, 210_000, 12_000, 0xFF3C5364, 0xFF70D6FF);

    private final String id;
    private final int tier;
    private final String steamFluidId;
    private final int steamPerTick;
    private final int outputMilliSu;
    private final int tankCapacity;
    private final int casingColor;
    private final int accentColor;

    SteamTurbineTier(String id, int tier, String steamFluidId, int steamPerTick, int outputMilliSu,
                     int tankCapacity, int casingColor, int accentColor) {
        this.id = id;
        this.tier = tier;
        this.steamFluidId = steamFluidId;
        this.steamPerTick = steamPerTick;
        this.outputMilliSu = outputMilliSu;
        this.tankCapacity = tankCapacity;
        this.casingColor = casingColor;
        this.accentColor = accentColor;
    }

    public String id() {
        return id;
    }

    public int tier() {
        return tier;
    }

    public String steamFluidId() {
        return steamFluidId;
    }

    public int steamPerTick() {
        return steamPerTick;
    }

    public int outputMilliSu() {
        return outputMilliSu;
    }

    public int tankCapacity() {
        return tankCapacity;
    }

    public int casingColor() {
        return casingColor;
    }

    public int accentColor() {
        return accentColor;
    }

    public String containerKey() {
        return "container.ultratech." + id;
    }

    public String langKey() {
        return "block.ultratech." + id;
    }

    public Supplier<? extends Fluid> steamFluid() {
        if (this == STAGE_L3) {
            return () -> ModFluids.FLUID_SETS.get("high_pressure_steam").source.get();
        }
        return () -> ModFluids.FLUID_SETS.get(steamFluidId).source.get();
    }

    public boolean isRequiredSteam(Fluid fluid) {
        if (this == STAGE_L3) {
            return isSteamFluid(fluid, "low_pressure_steam") || isSteamFluid(fluid, "high_pressure_steam");
        }
        return isSteamFluid(fluid, steamFluidId);
    }

    private static boolean isSteamFluid(Fluid fluid, String fluidId) {
        ModFluids.FluidSet set = ModFluids.FLUID_SETS.get(fluidId);
        return set != null && (fluid.isSame(set.source.get()) || fluid.isSame(set.flowing.get()));
    }

    public String suffix() {
        return name().toLowerCase(Locale.ROOT);
    }
}
