package com.halfsword.ultratech.content;

import java.util.ArrayList;
import java.util.List;

public record HydraulicPipeSpec(
        String id,
        String enName,
        String zhName,
        int stage,
        int transferRate,
        int capacity,
        int lossPermille
) {
    public static final List<HydraulicPipeSpec> SPECS = createSpecs();

    private static List<HydraulicPipeSpec> createSpecs() {
        List<HydraulicPipeSpec> specs = new ArrayList<>();
        addMaterial(specs, "copper", "Copper", "Copper", 12, 500, 2);
        addMaterial(specs, "steel", "Steel", "Steel", 14, 1_000, 2);
        addMaterial(specs, "stainless_steel", "Stainless Steel", "Stainless Steel", 16, 2_000, 1);
        addMaterial(specs, "titanium", "Titanium", "Titanium", 18, 4_000, 1);
        addMaterial(specs, "pvc", "PVC", "PVC", 12, 750, 3);
        addMaterial(specs, "polyethylene", "Polyethylene", "Polyethylene", 13, 1_000, 2);
        addHose(specs, "rubber", "Rubber", "Rubber", 14, 500);
        addHose(specs, "corrugated_steel", "Corrugated Steel", "Corrugated Steel", 16, 1_000);
        addHose(specs, "pvc", "PVC", "PVC", 13, 400);
        addHose(specs, "polyethylene", "Polyethylene", "Polyethylene", 14, 600);
        return List.copyOf(specs);
    }

    private static void addMaterial(List<HydraulicPipeSpec> specs, String material, String enName, String zhName,
                                    int stage, int baseRate, int lossPermille) {
        String[] diameters = {"small", "standard", "large", "industrial"};
        int[] multipliers = {1, 2, 4, 8};
        for (int index = 0; index < diameters.length; index++) {
            int rate = baseRate * multipliers[index];
            specs.add(new HydraulicPipeSpec(material + "_" + diameters[index] + "_pipe",
                    enName + " " + diameters[index] + " Pipe",
                    zhName + diameterZh(diameters[index]) + "Pipe",
                    stage + Math.min(index, 2), rate, Math.max(2_000, rate * 4), lossPermille));
        }
    }

    private static String diameterZh(String diameter) {
        return switch (diameter) {
            case "small" -> "Small caliber";
            case "standard" -> "Standard";
            case "large" -> "Large caliber";
            case "industrial" -> "Industrial";
            default -> "";
        };
    }

    private static void addHose(List<HydraulicPipeSpec> specs, String material, String enName, String zhName,
                                int stage, int rate) {
        specs.add(new HydraulicPipeSpec(material + "_short_flexible_hose", enName + " Short Flexible Hose",
                zhName + "Short Flexible Hose", stage, rate, rate * 4, 3));
        specs.add(new HydraulicPipeSpec(material + "_long_flexible_hose", enName + " Long Flexible Hose",
                zhName + "Long Flexible Hose", stage, rate * 2, rate * 8, 3));
    }
}
