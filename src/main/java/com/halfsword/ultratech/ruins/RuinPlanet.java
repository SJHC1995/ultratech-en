package com.halfsword.ultratech.ruins;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.content.SpaceBody;
import com.halfsword.ultratech.registry.ModItems;
import com.halfsword.ultratech.world.UltraTechDimensions;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.RegistryObject;

import java.util.Arrays;
import java.util.List;

public enum RuinPlanet {
    MOON("moon", UltraTechDimensions.LUNAR, 15_000, 2, 26, 26, 30,
            ModItems.LUNAR_TECH_FRAGMENT, ModItems.TITANIUM_ALLOY_SCRAP, ModItems.RESEARCH_DATA_FRAGMENT),
    MARS("mars", UltraTechDimensions.MARTIAN, 20_000, 3, 32, 30, 34,
            ModItems.MARTIAN_TECH_CORE, ModItems.RARE_ALLOY_SCRAP, ModItems.GEOLOGY_SAMPLE_CONTAINER),
    MERCURY("mercury", UltraTechDimensions.MERCURIAN, 40_000, 2, 28, 24, 28,
            ModItems.HEAT_RESISTANT_ALLOY_COMPONENT, ModItems.SOLAR_ARRAY_FRAGMENT, ModItems.RADIATION_SHIELDING_PLATE),
    CERES("ceres", UltraTechDimensions.CERES, 1_000, 3, 25, 25, 30,
            ModItems.ICE_DRILLING_CORE, ModItems.WATER_ICE_SAMPLE_CANISTER, ModItems.CARBONACEOUS_CHONDRITE_FRAGMENT),
    IO("io", UltraTechDimensions.IONIAN, 90_000, 2, 30, 26, 32,
            ModItems.CORROSION_RESISTANT_ALLOY, ModItems.SULFUR_CRYSTAL_SAMPLE, ModItems.VOLCANIC_ACTIVITY_RECORDER),
    PLUTO("pluto", UltraTechDimensions.PLUTONIAN, 100_000, 2, 34, 28, 36,
            ModItems.DEEP_SPACE_ARRAY_PART, ModItems.CRYOGENIC_SAMPLE_CANISTER, ModItems.PLUTONIAN_CRYSTAL);

    private final String id;
    private final ResourceKey<Level> dimension;
    private final int regionSize;
    private final int sitesPerRegion;
    private final int radius;
    private final int surfaceHeight;
    private final int buriedDepth;
    private final List<RegistryObject<Item>> artifacts;

    @SafeVarargs
    RuinPlanet(String id, ResourceKey<Level> dimension, int regionSize, int sitesPerRegion, int radius,
               int surfaceHeight, int buriedDepth, RegistryObject<Item>... artifacts) {
        this.id = id;
        this.dimension = dimension;
        this.regionSize = regionSize;
        this.sitesPerRegion = sitesPerRegion;
        this.radius = radius;
        this.surfaceHeight = surfaceHeight;
        this.buriedDepth = buriedDepth;
        this.artifacts = List.copyOf(Arrays.asList(artifacts));
    }

    public String id() {
        return id;
    }

    public ResourceKey<Level> dimension() {
        return dimension;
    }

    public int regionSize() {
        return regionSize;
    }

    public int sitesPerRegion() {
        return sitesPerRegion;
    }

    public int radius() {
        return radius;
    }

    public int surfaceHeight() {
        return surfaceHeight;
    }

    public int buriedDepth() {
        return buriedDepth;
    }

    public List<RegistryObject<Item>> artifacts() {
        return artifacts;
    }

    public static RuinPlanet byDimension(ResourceKey<Level> dimension) {
        for (RuinPlanet planet : values()) {
            if (planet.dimension == dimension) {
                return planet;
            }
        }
        return null;
    }

    public static RuinPlanet bySpaceBody(SpaceBody body) {
        return switch (body.chartBody()) {
            case "moon" -> MOON;
            case "mars" -> MARS;
            case "mercury" -> MERCURY;
            case "ceres" -> CERES;
            case "pluto" -> PLUTO;
            default -> null;
        };
    }
}
