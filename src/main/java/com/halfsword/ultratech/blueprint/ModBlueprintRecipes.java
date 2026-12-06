package com.halfsword.ultratech.blueprint;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.integration.IntegrationMode;
import com.halfsword.ultratech.registry.ModFluids;
import com.halfsword.ultratech.registry.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class ModBlueprintRecipes {
    private static final Map<String, BlueprintRecipe> RECIPES = new LinkedHashMap<>();

    static {
        add("large_blast_furnace_cluster", "blueprint.ultratech.large_blast_furnace_cluster",
                BlueprintCategory.RAW_MATERIAL, 15,
                items(Items.IRON_BLOCK, 12, Items.BRICKS, 16, Items.BLAZE_ROD, 4),
                fluids(Fluids.LAVA, 2_000), 1_200_000L, 240_000D, 2_400,
                "blueprint.ultratech.facility.large_blast_furnace_cluster.output",
                "blueprint.ultratech.facility.large_blast_furnace_cluster.input", BlueprintLocationRestriction.GROUND);
        add("offshore_oil_platform", "blueprint.ultratech.offshore_oil_platform",
                BlueprintCategory.RAW_MATERIAL, 15,
                items(Items.IRON_BLOCK, 16, Items.COPPER_BLOCK, 8, Items.HEART_OF_THE_SEA, 1),
                fluids(fluid("lubricant_oil"), 1_500), 1_800_000L, 360_000D, 3_000,
                "blueprint.ultratech.facility.offshore_oil_platform.output",
                "blueprint.ultratech.facility.offshore_oil_platform.input", BlueprintLocationRestriction.OCEAN);
        add("particle_collider", "blueprint.ultratech.particle_collider",
                BlueprintCategory.INTERMEDIATE, 18,
                items(Items.DIAMOND_BLOCK, 4, Items.GOLD_BLOCK, 8, Items.ENDER_PEARL, 16),
                fluids(fluid("cryogenic_coolant"), 2_000), 4_800_000L, 1_250_000D, 5_400,
                "blueprint.ultratech.facility.particle_collider.output",
                "blueprint.ultratech.facility.particle_collider.input", BlueprintLocationRestriction.UNDERGROUND);
        add("nanomaterial_synthesis_plant", "blueprint.ultratech.nanomaterial_synthesis_plant",
                BlueprintCategory.INTERMEDIATE, 18,
                items(Items.QUARTZ_BLOCK, 12, Items.DIAMOND, 16, Items.REDSTONE_BLOCK, 8),
                fluids(fluid("nano_sol_gel"), 2_000), 3_600_000L, 960_000D, 4_800,
                "blueprint.ultratech.facility.nanomaterial_synthesis_plant.output",
                "blueprint.ultratech.facility.nanomaterial_synthesis_plant.input", BlueprintLocationRestriction.GROUND);
        add("large_chemical_complex", "blueprint.ultratech.large_chemical_complex",
                BlueprintCategory.INTERMEDIATE, 17,
                items(Items.IRON_BLOCK, 12, Items.COPPER_BLOCK, 12, Items.GLASS, 32),
                fluids(fluid("sulfuric_acid"), 2_000), 3_000_000L, 720_000D, 4_200,
                "blueprint.ultratech.facility.large_chemical_complex.output",
                "blueprint.ultratech.facility.large_chemical_complex.input", BlueprintLocationRestriction.GROUND);
        add("dark_matter_fabricator", "blueprint.ultratech.dark_matter_fabricator",
                BlueprintCategory.ACCELERATION, 24,
                items(Items.NETHER_STAR, 2, Items.OBSIDIAN, 32, Items.ENDER_EYE, 8),
                fluids(fluid("dark_matter_slurry"), 1_000), 8_000_000L, 2_600_000D, 7_200,
                "blueprint.ultratech.facility.dark_matter_fabricator.output",
                "blueprint.ultratech.facility.dark_matter_fabricator.input", BlueprintLocationRestriction.UNDERGROUND);
        add("quantum_computing_center", "blueprint.ultratech.quantum_computing_center",
                BlueprintCategory.ACCELERATION, 23,
                items(Items.DIAMOND_BLOCK, 8, Items.AMETHYST_BLOCK, 16, Items.ENDER_PEARL, 32),
                fluids(fluid("quantum_dot_colloid"), 1_000), 7_200_000L, 2_200_000D, 6_600,
                "blueprint.ultratech.facility.quantum_computing_center.output",
                "blueprint.ultratech.facility.quantum_computing_center.input", BlueprintLocationRestriction.HIGH_ALTITUDE);
        add("universal_material_fabricator", "blueprint.ultratech.universal_material_fabricator",
                BlueprintCategory.ENDGAME, 30,
                items(Items.NETHER_STAR, 8, Items.DRAGON_EGG, 1, Items.BEACON, 4),
                fluids(fluid("subspace_field_plasma"), 2_000), 24_000_000L, 8_000_000D, 12_000,
                "blueprint.ultratech.facility.universal_material_fabricator.output",
                "blueprint.ultratech.facility.universal_material_fabricator.input", BlueprintLocationRestriction.ANY);

        addMagic("botanic_metallurgical_infuser", 16, "botania", "botanic_energy_infusion",
                items(Items.GOLD_BLOCK, 4, Items.AMETHYST_BLOCK, 8, Items.MOSS_BLOCK, 16),
                fluids(fluid("industrial_water"), 1_000), 2_400_000L, 480_000D, 3_600);
        addMagic("hematic_polymer_infuser", 17, "bloodmagic", "hematic_entropy_infusion",
                items(Items.REDSTONE_BLOCK, 8, Items.SLIME_BLOCK, 8, Items.OBSIDIAN, 16),
                fluids(fluid("sulfuric_acid"), 1_000), 3_600_000L, 720_000D, 4_200);
        addMagic("controlled_draconic_converter", 19, "draconicevolution", "draconic_mineral_imprinting",
                items(Items.DIAMOND_BLOCK, 8, Items.ENDER_EYE, 16, Items.CRYING_OBSIDIAN, 12),
                fluids(fluid("cryogenic_coolant"), 1_000), 6_400_000L, 1_800_000D, 5_400);
        addMagic("avaritia_preform_foundry", 26, "avaritia", "terminal_material_compression",
                items(Items.NETHER_STAR, 4, Items.OBSIDIAN, 32, Items.BEACON, 2),
                fluids(fluid("dark_matter_slurry"), 1_000), 16_000_000L, 5_400_000D, 9_600);
    }

    private ModBlueprintRecipes() {
    }

    private static void add(String id, String displayNameKey, BlueprintCategory category, int stage,
                            Map<Item, Integer> items, Map<Fluid, Integer> fluids,
                            long fe, double compute, int ticks, String outputKey, String inputKey,
                            BlueprintLocationRestriction restriction) {
        RECIPES.put(id, new BlueprintRecipe(
                UltraTech.id(id).toString(), displayNameKey, category,
                stage, List.of("ac_substation_tower", "precision_assembly_machine", "research_station_level_2", "stage:" + stage),
                items, fluids, fe, compute, ticks, ModItems.ACTIVATED_INDUSTRIAL_BLUEPRINT.get(),
                outputKey, inputKey, restriction));
    }

    private static void addMagic(String id, int stage, String requiredMod, String researchId,
                                 Map<Item, Integer> items, Map<Fluid, Integer> fluids,
                                 long fe, double compute, int ticks) {
        if (!IntegrationMode.has(requiredMod)) {
            return;
        }
        RECIPES.put(id, new BlueprintRecipe(
                UltraTech.id(id).toString(), "blueprint.ultratech." + id, BlueprintCategory.ACCELERATION,
                stage, List.of("stage:" + stage, researchId),
                items, fluids, fe, compute, ticks, ModItems.ACTIVATED_INDUSTRIAL_BLUEPRINT.get(),
                "blueprint.ultratech." + id + ".output",
                "blueprint.ultratech." + id + ".input", BlueprintLocationRestriction.GROUND));
    }

    private static Map<Item, Integer> items(Object... values) {
        Map<Item, Integer> map = new LinkedHashMap<>();
        for (int index = 0; index < values.length; index += 2) {
            map.put((Item) values[index], (Integer) values[index + 1]);
        }
        return Map.copyOf(map);
    }

    private static Map<Fluid, Integer> fluids(Fluid fluid, int amount) {
        return Map.of(fluid, amount);
    }

    private static Fluid fluid(String id) {
        ModFluids.FluidSet set = ModFluids.FLUID_SETS.get(id);
        return set == null ? Fluids.WATER : set.source.get();
    }

    public static List<BlueprintRecipe> all() {
        return List.copyOf(RECIPES.values());
    }

    public static Optional<BlueprintRecipe> byId(String id) {
        return Optional.ofNullable(RECIPES.get(normalizeId(id)));
    }

    public static Optional<BlueprintRecipe> byIndex(int index) {
        List<BlueprintRecipe> recipes = all();
        return index >= 0 && index < recipes.size() ? Optional.of(recipes.get(index)) : Optional.empty();
    }

    public static int indexOf(String id) {
        String normalized = normalizeId(id);
        int index = 0;
        for (String candidate : RECIPES.keySet()) {
            if (candidate.equals(normalized)) return index;
            index++;
        }
        return -1;
    }

    private static String normalizeId(String id) {
        if (id == null || id.isBlank()) {
            return "";
        }
        ResourceLocation location = ResourceLocation.tryParse(id);
        return location == null ? id : location.getPath();
    }
}
