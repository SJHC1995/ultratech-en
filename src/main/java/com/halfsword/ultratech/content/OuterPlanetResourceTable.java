package com.halfsword.ultratech.content;

import java.util.List;
import java.util.Map;

public final class OuterPlanetResourceTable {
    public static final Map<String, PlanetResources> PLANETS = Map.of(
            "saturnian", new PlanetResources(
                    "Saturn",
                    List.of("ammonia ice", "water ice", "liquid methane", "deep nickel-cobalt metals"),
                    List.of(
                            layer("0~-50", "ice crust", "water ice, ammonia ice, methane ice"),
                            layer("-50~-120", "ammonia ice layer", "ammonia ice"),
                            layer("-120~-200", "rock layer", "ilmenite"),
                            layer("-200~-320", "metal core", "nickel, cobalt"))),
            "uranian", new PlanetResources(
                    "Uranus",
                    List.of("water ice", "methane ice", "helium-3 traces", "rare earth metals"),
                    List.of(
                            layer("0~-40", "ice crust", "water ice, methane ice"),
                            layer("-40~-130", "water ice rock", "water ice, helium-3 traces"),
                            layer("-130~-240", "silicate rock", "rare earth ore"),
                            layer("-240~-320", "iron-nickel core", "iron, nickel"))),
            "neptunian", new PlanetResources(
                    "Neptune",
                    List.of("nitrogen ice", "methane ice", "water ice", "platinum group metals"),
                    List.of(
                            layer("0~-30", "surface ice", "nitrogen ice, methane ice"),
                            layer("-30~-100", "nitrogen ice layer", "nitrogen ice, methane ice"),
                            layer("-100~-220", "silicate rock", "water ice pockets"),
                            layer("-220~-320", "metal core", "platinum, iridium"))),
            "plutonian", new PlanetResources(
                    "Pluto",
                    List.of("nitrogen ice", "methane ice", "water ice", "pluto stone"),
                    List.of(
                            layer("0~-40", "volatile ice crust", "nitrogen ice, methane ice"),
                            layer("-40~-120", "water ice rock", "water ice"),
                            layer("-120~-220", "carbonaceous chondrite layer", "pluto stone"),
                            layer("-220~-320", "metal core", "iron-nickel sulfides")))
    );

    private OuterPlanetResourceTable() {
    }

    private static ResourceLayer layer(String yRange, String name, String resources) {
        return new ResourceLayer(yRange, name, resources);
    }

    public record PlanetResources(String displayName, List<String> coreResources, List<ResourceLayer> layers) {
    }

    public record ResourceLayer(String yRange, String name, String resources) {
    }
}
