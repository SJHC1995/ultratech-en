package com.halfsword.ultratech.content;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * List-driven catalogue for the Extended Crafting / Mystical Agriculture
 * fusion family.  It deliberately has no dependency on third-party Java APIs:
 * every external reference stays in data as a verified resource location and
 * every generated recipe receives Forge mod-loaded conditions.
 */
public final class ExtendedAgricultureFusionCatalog {
    public static final int TOTAL_PRODUCTS = 512;
    private static final List<FusionProductSpec> PRODUCTS;
    private static final Map<String, FusionProductSpec> BY_ID;

    private static final String EXTENDED = "extendedcrafting";
    private static final String AGRICULTURE = "mysticalagriculture";
    private static final String[] TECH_MODS = {
            "mekanism", "thermal", "pneumaticcraft", "enderio", "avaritia"
    };
    private static final String[] TECH_INGREDIENTS = {
            "mekanism:alloy_infused",
            "thermal:machine_pulverizer",
            "pneumaticcraft:compressed_iron_ingot",
            "enderio:conduit_binder",
            "avaritia:neutron_ingot"
    };
    private static final String[] ESSENCE_IDS = {
            "inferium_essence", "prudentium_essence", "tertium_essence",
            "imperium_essence", "supremium_essence"
    };
    private static final String[] ESSENCE_EN = {
            "Inferium", "Prudentium", "Tertium", "Imperium", "Supremium"
    };
    private static final String[] ESSENCE_ZH = {
            "Supremium", "Medium-Face", "Advanced Fine", "The ultimate cumin", "The most noble"
    };
    private static final String[] BASE_IDS = {
            "carbon_fiber", "silicon_wafer", "ceramic_matrix", "copper_busbar",
            "steel_laminate", "titanium_mesh", "nickel_foam", "graphite_die",
            "polymer_resin", "glass_fiber", "bearing_cage", "heat_sink",
            "precision_gear", "circuit_substrate", "coil_winding", "pressure_shell",
            "fluid_manifold", "cable_harness", "sensor_array", "filter_membrane",
            "catalyst_bed", "pump_impeller", "alloy_plate", "machine_casing",
            "quantum_dot", "superconductor", "field_lattice", "genesis_plate"
    };
    private static final String[] BASE_EN = {
            "Carbon Fiber", "Silicon Wafer", "Ceramic Matrix", "Copper Busbar",
            "Steel Laminate", "Titanium Mesh", "Nickel Foam", "Graphite Die",
            "Polymer Resin", "Glass Fiber", "Bearing Cage", "Heat Sink",
            "Precision Gear", "Circuit Substrate", "Coil Winding", "Pressure Shell",
            "Fluid Manifold", "Cable Harness", "Sensor Array", "Filter Membrane",
            "Catalyst Bed", "Pump Impeller", "Alloy Plate", "Machine Casing",
            "Quantum Dot", "Superconductor", "Field Lattice", "Genesis Plate"
    };
    private static final String[] BASE_ZH = {
            "Carbon Fiber", "Silicon Wafer", "Ceramic matrix", "Copper mother chops", "Steel laminate", "Titanium Net", "Nickel foam", "graphite molds",
            "Aggregated resin", "Glass fibre", "Bearing Cage", "Thermostat", "Precision Gear", "Circuit Board", "Circle Circle", "Pressure case",
            "Fluid", "Wirelined beams", "Sensor Array", "Filter", "Catalytic bed", "Pumping wheel", "Alloyboard", "Machine shell",
            "Quantum point", "Superconductor", "Field crystal", "Genesis Board"
    };

    static {
        List<FusionProductSpec> products = new ArrayList<>(TOTAL_PRODUCTS);
        essenceProducts(products);
        singularityProducts(products);
        worktableProducts(products);
        crossModProducts(products);
        machineProducts(products);
        consumableProducts(products);
        if (products.size() != TOTAL_PRODUCTS) {
            throw new IllegalStateException("Extended Agriculture fusion catalogue expected "
                    + TOTAL_PRODUCTS + " entries but generated " + products.size());
        }
        PRODUCTS = List.copyOf(products);
        Map<String, FusionProductSpec> byId = new LinkedHashMap<>();
        PRODUCTS.forEach(spec -> {
            if (byId.put(spec.id(), spec) != null) {
                throw new IllegalStateException("Duplicate fusion product id: " + spec.id());
            }
        });
        BY_ID = Map.copyOf(byId);
    }

    private ExtendedAgricultureFusionCatalog() {
    }

    public static List<FusionProductSpec> products() {
        return PRODUCTS;
    }

    public static FusionProductSpec byId(String id) {
        return BY_ID.get(id);
    }

    public static Map<FusionProductCategory, Long> categoryCounts() {
        Map<FusionProductCategory, Long> counts = new LinkedHashMap<>();
        for (FusionProductCategory category : FusionProductCategory.values()) {
            counts.put(category, PRODUCTS.stream().filter(spec -> spec.category() == category).count());
        }
        return Map.copyOf(counts);
    }

    private static void essenceProducts(List<FusionProductSpec> products) {
        for (int tier = 0; tier < ESSENCE_IDS.length; tier++) {
            for (int base = 0; base < BASE_IDS.length; base++) {
                String id = ESSENCE_IDS[tier].replace("_essence", "") + "_" + BASE_IDS[base];
                int technology = (tier + base) % TECH_MODS.length;
                int stage = 6 + tier * 4 + base % 3;
                FusionFacility facility = stage < 8 ? FusionFacility.L2_4X4
                        : stage < 12 ? FusionFacility.L3_5X5
                        : stage < 16 ? FusionFacility.L4_6X6
                        : stage < 19 ? FusionFacility.L5_7X7
                        : FusionFacility.L6_8X8;
                add(products, id, FusionProductCategory.ESSENCE_CROP, facility, stage,
                        "mystical_agriculture_stage_" + nearestAgricultureResearch(stage),
                        ESSENCE_EN[tier] + " " + BASE_EN[base],
                        ESSENCE_ZH[tier] + BASE_ZH[base],
                        "Stable agricultural feedstock for " + BASE_EN[base].toLowerCase() + " industrial batches.",
                        List.of(AGRICULTURE, TECH_MODS[technology]),
                        List.of(AGRICULTURE + ":" + ESSENCE_IDS[tier], TECH_INGREDIENTS[technology]));
            }
        }
    }

    private static void singularityProducts(List<FusionProductSpec> products) {
        String[] cores = {"compressed", "quantized", "resonant", "digital", "catalytic", "cryogenic", "entangled",
                "recursive", "stabilized", "terminal", "lattice", "inertial", "spectral", "genesis", "recovery",
                "field", "pulse", "fusion", "inventory", "assembly", "routing", "reactive"};
        String[] bases = {"substrate", "alloy", "ceramic", "coil", "matrix"};
        for (int index = 0; index < 110; index++) {
            String core = cores[index % cores.length];
            String base = bases[index % bases.length];
            int technology = index % TECH_MODS.length;
            int stage = 19 + index % 12;
            FusionFacility facility = index < 36 ? FusionFacility.L6_8X8
                    : index < 70 ? FusionFacility.L7_9X9
                    : index < 92 ? FusionFacility.PRECISION_ASSEMBLY_LINE
                    : FusionFacility.INDUSTRIAL_ASSEMBLER;
            add(products, "singularity_" + core + "_" + base + "_" + (index / 5 + 1),
                    FusionProductCategory.SINGULARITY_TERMINAL, facility, stage,
                    "extended_crafting_stage_" + nearestExtendedResearch(stage),
                    title(core) + " Singularity " + title(base),
                    singularityZh(core) + "Singularity" + baseZh(base),
                    "High-density terminal intermediate with an explicit recovery-oriented consumer.",
                    List.of(EXTENDED, "avaritia", TECH_MODS[technology]),
                    List.of("extendedcrafting:ultimate_singularity", "avaritia:neutron_ingot", TECH_INGREDIENTS[technology]));
        }
    }

    private static void worktableProducts(List<FusionProductSpec> products) {
        String[] components = {"frame", "core", "accelerator", "stabilizer", "matrix", "bus", "anchor", "manifold",
                "injector", "buffer", "router", "catalyst", "cooler", "shroud", "fixture", "clamp", "lattice",
                "controller", "pedestal", "bridge"};
        for (int index = 0; index < 100; index++) {
            int level = 4 + index % 5;
            int technology = index % TECH_MODS.length;
            int stage = switch (level) {
                case 4 -> 8;
                case 5 -> 12;
                case 6 -> 19;
                case 7 -> 23;
                default -> 27;
            };
            FusionFacility facility = switch (level) {
                case 4 -> FusionFacility.L4_6X6;
                case 5 -> FusionFacility.L5_7X7;
                case 6 -> FusionFacility.L6_8X8;
                case 7 -> FusionFacility.L7_9X9;
                default -> FusionFacility.L8_10X10;
            };
            String component = components[index % components.length];
            add(products, "assembly_l" + level + "_" + component + "_" + (index / components.length + 1),
                    FusionProductCategory.WORKTABLE_COMPONENT, facility, stage,
                    "extended_crafting_stage_" + nearestExtendedResearch(stage),
                    "Level " + level + " Assembly " + title(component),
                    "L" + level + "L" + componentZh(component),
                    "Structural or control component for the staged large-worktable upgrade path.",
                    List.of(EXTENDED, TECH_MODS[technology]),
                    List.of("extendedcrafting:crafting_core", TECH_INGREDIENTS[technology]));
        }
    }

    private static void crossModProducts(List<FusionProductSpec> products) {
        String[] concepts = {"crystallized", "digital", "essence_redstone", "crop_inductive", "pneumatic_essence",
                "ender_singularity", "quantum_harvest", "thermal_growth", "conduit_seed", "compressed_biomass"};
        String[] bases = {"alloy", "matrix", "conduit", "controller", "cartridge", "catalyst", "array", "capsule"};
        for (int index = 0; index < 80; index++) {
            int technology = index % TECH_MODS.length;
            int stage = 10 + index % 18;
            FusionFacility facility = stage < 16 ? FusionFacility.L4_6X6
                    : stage < 19 ? FusionFacility.L5_7X7
                    : stage < 23 ? FusionFacility.L6_8X8
                    : FusionFacility.L7_9X9;
            String concept = concepts[index % concepts.length];
            String base = bases[index % bases.length];
            add(products, concept + "_" + base + "_" + (index / 10 + 1),
                    FusionProductCategory.CROSS_MOD_PROCESS, facility, stage,
                    stage >= 18 ? "mystical_agriculture_stage_" + nearestAgricultureResearch(stage)
                            : "extended_crafting_stage_" + nearestExtendedResearch(stage),
                    title(concept) + " " + title(base),
                    crossZh(concept) + baseZh(base),
                    "Cross-mod process bridge that turns a separate automation subsystem into a traceable industrial input.",
                    List.of(EXTENDED, AGRICULTURE, TECH_MODS[technology]),
                    List.of("extendedcrafting:crafting_core", AGRICULTURE + ":tertium_essence", TECH_INGREDIENTS[technology]));
        }
    }

    private static void machineProducts(List<FusionProductSpec> products) {
        String[] roles = {"cultivation_driver", "singularity_feeder", "matrix_regulator", "quantum_press",
                "essence_reclaimer", "terminal_router", "precision_injector", "harvest_condenser", "field_laminator",
                "assembly_buffer"};
        for (int index = 0; index < 50; index++) {
            int technology = index % TECH_MODS.length;
            int stage = 16 + index % 15;
            FusionFacility facility = index < 15 ? FusionFacility.L5_7X7
                    : index < 30 ? FusionFacility.L6_8X8
                    : index < 40 ? FusionFacility.PRECISION_ASSEMBLY_LINE
                    : FusionFacility.INDUSTRIAL_ASSEMBLER;
            String role = roles[index % roles.length];
            add(products, role + "_module_" + (index / roles.length + 1),
                    FusionProductCategory.MACHINE_DEVICE, facility, stage,
                    stage >= 23 ? "extended_crafting_stage_23" : "mystical_agriculture_stage_" + nearestAgricultureResearch(stage),
                    title(role) + " Module",
                    roleZh(role) + "Modules",
                    "Controller-grade device module; consumed by a future complete machine implementation rather than placed as a fake machine.",
                    List.of(EXTENDED, AGRICULTURE, TECH_MODS[technology]),
                    List.of("extendedcrafting:ultimate_singularity", AGRICULTURE + ":imperium_essence", TECH_INGREDIENTS[technology]));
        }
    }

    private static void consumableProducts(List<FusionProductSpec> products) {
        String[] consumables = {"growth_catalyst", "compression_medium", "precision_flux", "singularity_seal",
                "essence_coolant", "assembly_solvent", "crop_resonator", "terminal_stabilizer"};
        for (int index = 0; index < 32; index++) {
            int technology = index % TECH_MODS.length;
            int stage = 8 + index % 20;
            FusionFacility facility = stage < 16 ? FusionFacility.L4_6X6
                    : stage < 19 ? FusionFacility.L5_7X7
                    : stage < 23 ? FusionFacility.L6_8X8
                    : FusionFacility.L7_9X9;
            String name = consumables[index % consumables.length];
            add(products, name + "_" + (index / consumables.length + 1),
                    FusionProductCategory.CONSUMABLE_CATALYST, facility, stage,
                    "mystical_agriculture_stage_" + nearestAgricultureResearch(stage),
                    title(name),
                    consumableZh(name),
                    "Consumed catalyst that preserves a visible operating cost for high-density fusion assembly.",
                    List.of(EXTENDED, AGRICULTURE, TECH_MODS[technology]),
                    List.of("extendedcrafting:crafting_core", AGRICULTURE + ":prudentium_essence", TECH_INGREDIENTS[technology]));
        }
    }

    private static void add(List<FusionProductSpec> products, String id, FusionProductCategory category,
                            FusionFacility facility, int stage, String researchId, String english, String chinese,
                            String purpose, List<String> mods, List<String> ingredients) {
        products.add(new FusionProductSpec(id, category, facility, Math.max(1, Math.min(30, stage)),
                researchId, english, chinese, purpose, mods, ingredients));
    }

    private static int nearestExtendedResearch(int stage) {
        if (stage >= 27) return 27;
        if (stage >= 23) return 23;
        if (stage >= 19) return 19;
        if (stage >= 16) return 16;
        if (stage >= 12) return 12;
        if (stage >= 8) return 8;
        return 4;
    }

    private static int nearestAgricultureResearch(int stage) {
        if (stage >= 30) return 30;
        if (stage >= 26) return 26;
        if (stage >= 22) return 22;
        if (stage >= 18) return 18;
        if (stage >= 14) return 14;
        if (stage >= 10) return 10;
        return 6;
    }

    private static String title(String value) {
        String[] parts = value.split("_");
        StringBuilder result = new StringBuilder();
        for (String part : parts) {
            if (!result.isEmpty()) result.append(' ');
            result.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return result.toString();
    }

    private static String singularityZh(String value) {
        return switch (value) {
            case "compressed" -> "Compression";
            case "quantized" -> "Quantumization";
            case "resonant" -> "Resonance";
            case "digital" -> "Numbers";
            case "catalytic" -> "Catalyzed";
            case "cryogenic" -> "Temperature";
            case "entangled" -> "- A entanglement";
            case "recursive" -> "Recursive";
            case "stabilized" -> "Steady";
            case "terminal" -> "Terminal";
            case "lattice" -> "Crystal";
            case "inertial" -> "inertia";
            case "spectral" -> "Spectra";
            case "genesis" -> "Genesis";
            case "recovery" -> "Recovery";
            case "field" -> "Field";
            case "pulse" -> "Pulse";
            case "fusion" -> "fusion";
            case "inventory" -> "Inventory";
            case "assembly" -> "L";
            case "routing" -> "Route";
            default -> "Response";
        };
    }

    private static String baseZh(String value) {
        return switch (value) {
            case "substrate" -> "Base";
            case "alloy" -> "Totals";
            case "ceramic" -> "Ceramic";
            case "coil" -> "Loop";
            case "matrix" -> "Matrix";
            case "conduit" -> "A conduit";
            case "controller" -> "Controller";
            case "cartridge" -> "Cassette";
            case "catalyst" -> "Catalyst";
            case "array" -> "Array";
            case "capsule" -> "The capsule";
            case "frame" -> "Frame";
            case "core" -> "Core";
            case "accelerator" -> "Accelerator";
            case "stabilizer" -> "Stabilityer";
            case "bus" -> "- The bus";
            case "anchor" -> "anchor";
            case "manifold" -> "Discrimination";
            case "injector" -> "Injectors";
            case "buffer" -> "Buffer";
            case "router" -> "Router";
            case "cooler" -> "Refrigerator";
            case "shroud" -> "Cover";
            case "fixture" -> "Plugins";
            case "clamp" -> "Cutting";
            case "lattice" -> "Crystal";
            case "pedestal" -> "Base";
            case "bridge" -> "Bridges";
            default -> "Component";
        };
    }

    private static String crossZh(String value) {
        return switch (value) {
            case "crystallized" -> "Crystal";
            case "digital" -> "Numbers";
            case "essence_redstone" -> "The fine red stone";
            case "crop_inductive" -> "Crop Sensory";
            case "pneumatic_essence" -> "Pressure";
            case "ender_singularity" -> "The last shadows";
            case "quantum_harvest" -> "Quantum harvest";
            case "thermal_growth" -> "Heat growth";
            case "conduit_seed" -> "A pipe seed";
            default -> "Compressed biomass";
        };
    }

    private static String componentZh(String value) {
        return baseZh(value);
    }

    private static String roleZh(String value) {
        return switch (value) {
            case "cultivation_driver" -> "Cultivation Drive";
            case "singularity_feeder" -> "Stranger feed";
            case "matrix_regulator" -> "Matrix Reconciliation";
            case "quantum_press" -> "Quantum suppression";
            case "essence_reclaimer" -> "Precision Recovery";
            case "terminal_router" -> "Terminal route";
            case "precision_injector" -> "Precision injection";
            case "harvest_condenser" -> "Harvesting condensation";
            case "field_laminator" -> "Level pressure";
            default -> "Organise buffer";
        };
    }

    private static String consumableZh(String value) {
        return switch (value) {
            case "growth_catalyst" -> "Growth Catalyst";
            case "compression_medium" -> "Compression Medium";
            case "precision_flux" -> "Precision Flux";
            case "singularity_seal" -> "Singularity Seal";
            case "essence_coolant" -> "Essence Coolant";
            case "assembly_solvent" -> "Assembly Solvent";
            case "crop_resonator" -> "Crop Resonator";
            default -> "Terminal Stabilizer";
        };
    }
}
