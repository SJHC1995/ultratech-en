package com.halfsword.ultratech.content;

import com.halfsword.ultratech.UltraTech;
import net.minecraft.resources.ResourceLocation;

import java.math.BigInteger;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Presentation-only UltraTech research catalog.
 *
 * Runtime research stays stage-based. This catalog supplies the localized
 * dossier metadata, stage-machine tooltip cards, and client-facing UI copy.
 */
public final class UltraResearchCatalog {
    private static final Map<String, ResearchEntry> RESEARCH_BY_ID = new LinkedHashMap<>();
    private static final Map<String, MachineProfile> MACHINE_BY_ITEM = new LinkedHashMap<>();
    private static final List<ResearchEntry> RESEARCH_ENTRIES;
    private static final List<MachineProfile> MACHINE_PROFILES;

    static {
        for (StageMachine machine : StageMachine.MACHINES) {
            registerStageMachine(machine);
        }
        for (IndustrialProcessModule module : IndustrialProcessModule.values()) {
            representativeMachine(module).ifPresent(UltraResearchCatalog::registerIndustrialMachine);
        }
        for (TheoryResearchCatalog.Definition theory : TheoryResearchCatalog.DEFINITIONS) {
            registerTheory(theory);
        }
        registerIntegrationResearch();
        RESEARCH_ENTRIES = RESEARCH_BY_ID.values().stream()
                .sorted(Comparator.comparingInt(ResearchEntry::stage).thenComparing(ResearchEntry::id))
                .toList();
        MACHINE_PROFILES = MACHINE_BY_ITEM.values().stream()
                .sorted(Comparator.comparingInt(MachineProfile::stage).thenComparing(MachineProfile::id))
                .toList();
    }

    private UltraResearchCatalog() {
    }

    private static void registerStageMachine(StageMachine machine) {
        int stage = machine.stage();
        String id = machine.id();
        register(id, id, stage, machine.enName(), machine.zhName(), stageTitle(id), machine.powerSystemId(),
                stageInputFamily(stage), stageOutputFamily(stage), stageRate(machine),
                minimumComputeFor(stage), StageResearchPlan.mainlinePrerequisites(stage),
                ResearchKind.MAINLINE, 0, List.of(), List.of(id), StageResearchPlan.allocationFor(stage).mainline(),
                hazardous(machine));
    }

    private static void registerIndustrialMachine(IndustrialProcessMachine machine) {
        int stage = stageFor(machine.module());
        register(machine.id(), machine.id(), stage, machine.enName(), machine.zhName(),
                industrialTitle(machine.module()), machine.module().id(),
                "item/fluid bus", "processed material", machine.energyPerTick() + " FE/t",
                minimumComputeFor(stage), List.of("stage:" + stage), false, false);
    }

    /**
     * The terminal is a progression archive, not a catalogue of every
     * identical workstation. Each industrial chain is represented by its
     * highest-throughput process node; the remaining machines stay available
     * through recipes, JEI and the industrial archive.
     */
    private static Optional<IndustrialProcessMachine> representativeMachine(IndustrialProcessModule module) {
        return IndustrialProcessMachine.MACHINES.stream()
                .filter(machine -> machine.module() == module)
                .max(Comparator.comparingInt(IndustrialProcessMachine::energyPerTick)
                        .thenComparingInt(IndustrialProcessMachine::processTicks)
                        .thenComparing(IndustrialProcessMachine::id));
    }

    private static ResearchTitle stageTitle(String id) {
        return switch (id) {
            case "animal_power_millstone" -> title("Mechanical Transmission: Draft Coupling", "Mechanical Transmission: Draft Coupling");
            case "water_wheel" -> title("Fluid Mechanics: Hydraulic Head", "Fluid Mechanics: Hydraulic Head");
            case "windmill_tower" -> title("Aerodynamics: Wind Capture", "Aerodynamics: Wind Capture");
            case "mechanical_gearbox" -> title("Mechanical Transmission: Ratio Transformation", "Mechanical Transmission: Ratio Transformation");
            case "low_pressure_boiler" -> title("Thermodynamics: Low-Pressure Phase Change", "Thermodynamics: Low-Pressure Phase Change");
            case "high_pressure_boiler" -> title("Thermodynamics: Pressure Containment", "Thermodynamics: Pressure Containment");
            case "steam_turbine" -> title("Fluid Mechanics: High-Speed Rotor", "Fluid Mechanics: High-Speed Rotor");
            case "stirling_engine" -> title("Temperature Gradient: Closed Heat Cycle", "Temperature Gradient: Closed Heat Cycle");
            case "piston_combustion_engine" -> title("Chemical Energy: Reciprocating Combustion", "Chemical Energy: Reciprocating Combustion");
            case "turbo_combustion_engine" -> title("Aerodynamics: Pressurized Combustion", "Aerodynamics: Pressurized Combustion");
            case "gas_turbine" -> title("Chemical Energy: Gas Expansion", "Chemical Energy: Gas Expansion");
            case "thermoelectric_generator" -> title("Temperature Gradient: Charge Displacement", "Temperature Gradient: Charge Displacement");
            case "dc_converter_station" -> title("Power Conversion: Direct-Current Modulation", "Power Conversion: Direct-Current Modulation");
            case "ac_substation_tower" -> title("Power Conversion: Alternating-Current Grid", "Power Conversion: Alternating-Current Grid");
            case "photovoltaic_matrix" -> title("Optoelectronics: Junction Separation", "Optoelectronics: Junction Separation");
            case "solar_thermal_collector" -> title("Solar Thermal: Focal-Spot Control", "Solar Thermal: Focal-Spot Control");
            case "fission_reactor" -> title("Neutron Economy: Reactivity Control", "Neutron Economy: Reactivity Control");
            case "breeder_reactor" -> title("Neutron Economy: Fuel Breeding", "Neutron Economy: Fuel Breeding");
            case "molten_salt_reactor" -> title("Thermodynamics: Salt-Phase Heat Transfer", "Thermodynamics: Salt-Phase Heat Transfer");
            case "deuterium_fusion_reactor" -> title("Fusion Ignition: Plasma Threshold", "Fusion Ignition: Plasma Threshold");
            case "helium_fusion_reactor" -> title("Fusion Ignition: Rare-Isotope Window", "Fusion Ignition: Rare-Isotope Window");
            case "proton_accelerator" -> title("Quantum Chromodynamics: Relativistic Beams", "Quantum Chromodynamics: Relativistic Beams");
            case "tokamak_ring" -> title("Magnetic Confinement: Toroidal Surfaces", "Magnetic Confinement: Toroidal Surfaces");
            case "laser_fusion_chamber" -> title("Inertial Confinement: Target Compression", "Inertial Confinement: Target Compression");
            case "muon_generator" -> title("Quantum Chromodynamics: Decay Channels", "Quantum Chromodynamics: Decay Channels");
            case "strange_matter_compressor" -> title("Quantum Degeneracy: Quark Binding", "Quantum Degeneracy: Quark Binding");
            case "degenerate_matter_generator" -> title("Quantum Degeneracy: Pauli Pressure", "Quantum Degeneracy: Pauli Pressure");
            case "antimatter_collector" -> title("Antimatter: Annihilation Isolation", "Antimatter: Annihilation Isolation");
            case "casimir_extractor" -> title("Vacuum Fluctuation: Boundary Extraction", "Vacuum Fluctuation: Boundary Extraction");
            case "singularity_generator" -> title("Spacetime Curvature: Local Well Control", "Spacetime Curvature: Local Well Control");
            case "void_energy_siphon" -> title("Void Energy: Zero-Point Extraction", "Void Energy: Zero-Point Extraction");
            case "cosmic_gate" -> title("Spacetime Folding: Stellar Mapping", "Spacetime Folding: Stellar Mapping");
            case "nihility_engine" -> title("Negative Energy State: Lightless Boundary", "Negative Energy State: Lightless Boundary");
            case "genesis_core" -> title("Cosmological Constant: Controlled Rewrite", "Cosmological Constant: Controlled Rewrite");
            default -> title("Industrial Principle: Controlled Transfer", "Industrial Principle: Controlled Transfer");
        };
    }

    private static ResearchTitle industrialTitle(IndustrialProcessModule module) {
        return switch (module) {
            case PRIMITIVE -> title("Porous State: Ceramic Containment", "Porous State: Ceramic Containment");
            case SORGHUM_BIOPLASTIC -> title("Biomass Chemistry: Carbon-Chain Polymerization", "Biomass Chemistry: Carbon-Chain Polymerization");
            case RUBBER_TREE -> title("Polymer State: Elastic Network", "Polymer State: Elastic Network");
            case OIL_PALM -> title("Lipid Chemistry: Ester Rearrangement", "Lipid Chemistry: Ester Rearrangement");
            case PINE_TREE -> title("Terpene Chemistry: Resin Fractionation", "Terpene Chemistry: Resin Fractionation");
            case EUCALYPTUS_TREE -> title("Plant Chemistry: Lignin Separation", "Plant Chemistry: Lignin Separation");
            case EUCOMMIA_TREE -> title("Polymer State: Eucommia Precipitation", "Polymer State: Eucommia Precipitation");
            case LACQUER_TREE -> title("Interface Chemistry: Urushiol Crosslinking", "Interface Chemistry: Urushiol Crosslinking");
            case CASTOR -> title("Chemical Energy: Castor Carbon Chains", "Chemical Energy: Castor Carbon Chains");
            case SISAL -> title("Fiber State: Long-Fiber Orientation", "Fiber State: Long-Fiber Orientation");
            case JOJOBA -> title("Lipid Chemistry: Wax-Ester Grading", "Lipid Chemistry: Wax-Ester Grading");
            case IRON_METALLURGY -> title("Metallurgical Thermodynamics: Iron-Carbon Phase Map", "Metallurgical Thermodynamics: Iron-Carbon Phase Map");
            case COPPER_METALLURGY -> title("Power Conversion: Copper-Ion Refining", "Power Conversion: Copper-Ion Refining");
            case ALUMINUM_METALLURGY -> title("Electrochemistry: Cryolite Melt", "Electrochemistry: Cryolite Melt");
            case CHLOR_ALKALI -> title("Electrochemistry: Ion-Membrane Separation", "Electrochemistry: Ion-Membrane Separation");
            case ELECTROCHEMISTRY -> title("Electrochemistry: Interfacial Charge", "Electrochemistry: Interfacial Charge");
            case NANOMATERIALS -> title("Quantum Degeneracy: Nanoscale Order", "Quantum Degeneracy: Nanoscale Order");
            case CRYOGENIC_ENGINEERING -> title("Temperature Gradient: Deep-Cryogenic Fractionation", "Temperature Gradient: Deep-Cryogenic Fractionation");
            case OPTICS -> title("Optoelectronics: Transparent Media", "Optoelectronics: Transparent Media");
            case FLUID_DYNAMICS -> title("Fluid Mechanics: Continuous Media", "Fluid Mechanics: Continuous Media");
            case STANDARD_INDUSTRY -> title("Mechanical Transmission: Tolerance Chain", "Mechanical Transmission: Tolerance Chain");
            case MICROWAVE -> title("Power Conversion: Microwave Coupling", "Power Conversion: Microwave Coupling");
            case QUANTUM_INDUSTRY -> title("Quantum Degeneracy: Coherent Computation", "Quantum Degeneracy: Coherent Computation");
            case NUCLEAR_FUEL_CYCLE -> title("Neutron Economy: Closed Fuel Cycle", "Neutron Economy: Closed Fuel Cycle");
            case CERAMICS -> title("Dense State: Engineering Ceramics", "Dense State: Engineering Ceramics");
            case TEXTILE_COMPOSITES -> title("Fiber State: Composite Load Paths", "Fiber State: Composite Load Paths");
            case SURFACE_ENGINEERING -> title("Interface Chemistry: Surface Barrier", "Interface Chemistry: Surface Barrier");
            case POWDER_METALLURGY -> title("Dense State: Powder Sintering", "Dense State: Powder Sintering");
            case PAPER_PACKAGING -> title("Fiber State: Paper-Base Forming", "Fiber State: Paper-Base Forming");
            case BIOCHEMISTRY -> title("Catalysis: Enzymatic Conversion", "Catalysis: Enzymatic Conversion");
            case REFRIGERATION -> title("Thermodynamics: Reverse Carnot Cycle", "Thermodynamics: Reverse Carnot Cycle");
            case INDUSTRIAL_GASES -> title("Fluid Mechanics: Air Fractionation", "Fluid Mechanics: Air Fractionation");
            case FUSION_FUEL -> title("Isotopes: Deuterium-Tritium Loop", "Isotopes: Deuterium-Tritium Loop");
            case HELIUM3_EXTRACTION -> title("Isotopes: Helium-3 Enrichment", "Isotopes: Helium-3 Enrichment");
            case SUPERALLOYS -> title("Dense State: Nickel-Based Lattice", "Dense State: Nickel-Based Lattice");
            case INDUSTRIAL_WATER_TREATMENT -> title("Fluid Mechanics: Water-Quality Loop", "Fluid Mechanics: Water-Quality Loop");
            case INDUSTRIAL_CATALYSIS -> title("Catalysis: Active-Site Regeneration", "Catalysis: Active-Site Regeneration");
            case PLASTIC_PROCESSING -> title("Polymer State: Melt Rheology", "Polymer State: Melt Rheology");
            case RUBBER_PROCESSING -> title("Polymer State: Vulcanized Network", "Polymer State: Vulcanized Network");
            case COMPRESSED_AIR_SYSTEM -> title("Aerodynamics: Compressed Storage", "Aerodynamics: Compressed Storage");
            case SILICON_INDUSTRY -> title("Optoelectronics: Silicon Crystallization", "Optoelectronics: Silicon Crystallization");
            case PRECIOUS_METAL -> title("Dense State: Precious-Metal Recovery", "Dense State: Precious-Metal Recovery");
            case NONFERROUS_METALLURGY -> title("Metallurgical Thermodynamics: Nonferrous Phase Map", "Metallurgical Thermodynamics: Nonferrous Phase Map");
            case REFRACTORY_METALLURGY -> title("Dense State: Refractory Alloying", "Dense State: Refractory Alloying");
            case RARE_EARTH_METALLURGY -> title("Catalysis: Rare-Earth Coordination", "Catalysis: Rare-Earth Coordination");
            case DISPERSED_METAL_RECOVERY -> title("Catalysis: Trace Enrichment", "Catalysis: Trace Enrichment");
            case NONMETALLIC_MINERALS -> title("Mineral State: Inorganic Phase Selection", "Mineral State: Inorganic Phase Selection");
            case PRECISION_MANUFACTURING -> title("Mechanical Transmission: Submicron Positioning", "Mechanical Transmission: Submicron Positioning");
            case PETROLEUM -> title("Catalysis: Hydrocarbon Cracking", "Catalysis: Hydrocarbon Cracking");
            case INTEGRATION_FABRIC -> title("Information Logistics: Contracted Matter Flow", "Information Logistics: Contracted Matter Flow");
        };
    }

    private static ResearchTitle title(String en, String zh) {
        return new ResearchTitle(en, zh);
    }

    private static void register(String id, String itemId, int stage, String enName, String zhName,
                                  ResearchTitle title,
                                   String domain, String inputFamily, String outputFamily, String rate,
                                   BigInteger minimumCompute, List<String> prerequisites,
                                   boolean stageMachine, boolean hazardous) {
        register(id, itemId, stage, enName, zhName, title, domain, inputFamily, outputFamily, rate,
                minimumCompute, prerequisites,
                stageMachine ? ResearchKind.MAINLINE : ResearchKind.ARCHIVE,
                0, List.of(), List.of(itemId), 0, hazardous);
    }

    private static void register(String id, String itemId, int stage, String enName, String zhName,
                                 ResearchTitle title,
                                 String domain, String inputFamily, String outputFamily, String rate,
                                 BigInteger minimumCompute, List<String> prerequisites,
                                 ResearchKind kind, int branchSlot, List<String> requiredMods,
                                 List<String> unlockTargets, int researchPointOverride, boolean hazardous) {
        ResearchEntry entry = new ResearchEntry(
                id,
                itemId,
                stage,
                levelFor(stage),
                tierFor(stage),
                pointBaseFor(stage),
                pointFactorFor(stage),
                minimumCompute,
                prerequisites,
                kind,
                branchSlot,
                requiredMods,
                unlockTargets,
                researchPointOverride,
                title.en(),
                title.zh(),
                "research.ultratech." + id + ".title",
                "research.ultratech." + id + ".intro",
                "research.ultratech." + id + ".intro_detail",
                "research.ultratech." + id + ".complete",
                "research.ultratech." + id + ".archive",
                "research.ultratech." + id + ".quote",
                "research.ultratech." + id + ".unlock");
        RESEARCH_BY_ID.put(id, entry);
        MACHINE_BY_ITEM.put(itemId, new MachineProfile(
                id, itemId, stage, enName, zhName, domain, inputFamily, outputFamily, rate,
                minimumCompute, kind == ResearchKind.MAINLINE, hazardous, recommendationFor(stage, domain)));
    }

    private static void registerTheory(TheoryResearchCatalog.Definition theory) {
        ResearchKind kind = StageResearchPlan.isMagicStage(theory.stage())
                ? ResearchKind.ARCHIVE : ResearchKind.KEY_BRANCH;
        int branchSlot = kind == ResearchKind.KEY_BRANCH
                ? StageResearchPlan.branchIdsForStage(theory.stage()).indexOf(theory.id()) + 1 : 0;
        int points = kind == ResearchKind.KEY_BRANCH
                ? StageResearchPlan.allocationFor(theory.stage()).branchCost(branchSlot) : 0;
        ResearchEntry entry = new ResearchEntry(
                theory.id(),
                theory.previewItem(),
                theory.stage(),
                levelFor(theory.stage()),
                tierFor(theory.stage()),
                pointBaseFor(theory.stage()),
                pointFactorFor(theory.stage()),
                minimumComputeFor(theory.stage()),
                theory.prerequisites(),
                kind,
                branchSlot,
                List.of(),
                List.of(),
                points,
                theory.titleEn(),
                theory.titleZh(),
                "research.ultratech." + theory.id() + ".title",
                "research.ultratech." + theory.id() + ".intro",
                "research.ultratech." + theory.id() + ".intro_detail",
                "research.ultratech." + theory.id() + ".complete",
                "research.ultratech." + theory.id() + ".archive",
                "research.ultratech." + theory.id() + ".quote",
                "research.ultratech." + theory.id() + ".unlock");
        RESEARCH_BY_ID.put(theory.id(), entry);
    }

    private static void registerIntegrationResearch() {
        registerFusionInfrastructureResearch();
        register("ae2_material_network", "industrial_network_core", 15,
                "Industrial Network Core", "Industrial Network Core",
                title("Information Logistics: Classified Storage", "Information Logistics: Classified Storage"),
                "ae2_integration", "classified material buffers", "factory subnet authority", "4 contracts",
                minimumComputeFor(15), List.of("ac_substation_tower"), false, false);
        register("botanic_energy_infusion", "botanic_metal_substrate", 16,
                "Botanic Metal Substrate", "Botanic Metal Substrate",
                title("Biogenic Metallurgy: Energy Imprinting", "Biogenic Metallurgy: Energy Imprinting"),
                "botania_integration", "industrial substrate + living energy", "catalyst-grade metal substrate", "8,000 FE/t",
                minimumComputeFor(16), List.of("ae2_material_network"), false, false);
        register("hematic_entropy_infusion", "hematic_polymer_substrate", 17,
                "Hematic Polymer Substrate", "Hematic Polymer Substrate",
                title("Entropy Polymerization: Biomass Binding", "Entropy Polymerization: Biomass Binding"),
                "bloodmagic_integration", "industrial substrate + biological mass", "resilient polymer substrate", "10,000 FE/t",
                minimumComputeFor(17), List.of("botanic_energy_infusion"), false, false);
        register("contract_pattern_automation", "factory_subnet_controller", 18,
                "Factory Subnet Controller", "Factory Subnet Controller",
                title("Production Contracts: Verified Batches", "Production Contracts: Verified Batches"),
                "ae2_integration", "reserved pattern batch", "checked material delivery and recovery", "16 contracts",
                minimumComputeFor(18), List.of("hematic_entropy_infusion"), false, false);
        register("draconic_mineral_imprinting", "draconic_mineral_substrate", 19,
                "Draconic Mineral Substrate", "Draconic Mineral Substrate",
                title("Crystalline Fields: Mineral Imprinting", "Crystalline Fields: Mineral Imprinting"),
                "draconic_integration", "industrial substrate + boss-origin mineral", "field-stable lattice material", "16,000 FE/t",
                minimumComputeFor(19), List.of("contract_pattern_automation"), false, true);
        register("remote_logistics_leases", "quantum_bridge_anchor", 22,
                "Quantum Bridge Anchor", "Quantum Bridge Anchor",
                title("Quantum Logistics: Remote Lease Control", "Quantum Logistics: Remote Lease Control"),
                "ae2_integration", "paired bridge anchors", "bounded cross-area material routing", "8 remote leases",
                minimumComputeFor(22), List.of("contract_pattern_automation"), false, false);
        register("controlled_energy_transformation", "controlled_energy_transformer", 23,
                "Controlled Energy Transformer", "Controlled Energy Transformer",
                title("High-Density Energy: Controlled Transfer", "High-Density Energy: Controlled Transfer"),
                "draconic_integration", "metered dense FE", "limited and stable industrial feed", "48,000 FE/t",
                minimumComputeFor(23), List.of("draconic_mineral_imprinting"), false, true);
        register("ritual_industrialization", "terminal_preform", 26,
                "Terminal Preform", "Terminal Preform",
                title("Industrial Replacement: Ritual Throughput", "Industrial Replacement: Ritual Throughput"),
                "three_domain_integration", "three-domain industrial batches", "automated domain material supply", "600,000 FE/t",
                minimumComputeFor(26), List.of("controlled_energy_transformation", "remote_logistics_leases"), false, true);
        register("terminal_material_compression", "infinity_feedback_matrix", 26,
                "Infinity Feedback Matrix", "Infinity Feedback Matrix",
                title("Terminal Compression: Scarce-Value Forming", "Terminal Compression: Scarce-Value Forming"),
                "avaritia_integration", "megastructure preforms", "endgame feedback and final assembly", "900,000 FE/t",
                minimumComputeFor(26), List.of("ritual_industrialization"), false, true);

        registerMagic("botanic_mana_regulation", "botanic_metal_substrate", 16, 1, "botania",
                "Mana Regulation Interface", "Mana Regulation Interface",
                title("Living Energy: Controlled Resonance", "Living Energy: Controlled Resonance"),
                "industrial bus + mana field", "stable mana transfer", "4,000 FE/t",
                List.of("stage:16"), List.of("botanic_metallurgical_infuser"));
        registerMagic("botanic_energy_infusion", "botanic_metal_substrate", 16, 2, "botania",
                "Botanic Metal Substrate", "Botanic Metal Substrate",
                title("Biogenic Metallurgy: Energy Imprinting", "Biogenic Metallurgy: Energy Imprinting"),
                "industrial substrate + living energy", "catalyst-grade metal substrate", "8,000 FE/t",
                List.of("botanic_mana_regulation"), List.of("botanic_metallurgical_infuser"));

        registerMagic("hematic_essence_containment", "hematic_polymer_substrate", 17, 1, "bloodmagic",
                "Hematic Essence Containment", "Hematic Essence Containment",
                title("Life Essence: Controlled Containment", "Life Essence: Controlled Containment"),
                "industrial vessel + life essence", "safe biological reagent buffer", "6,000 FE/t",
                List.of("stage:17"), List.of("hematic_polymer_infuser"));
        registerMagic("hematic_entropy_infusion", "hematic_polymer_substrate", 17, 2, "bloodmagic",
                "Hematic Polymer Substrate", "Hematic Polymer Substrate",
                title("Entropy Polymerization: Biomass Binding", "Entropy Polymerization: Biomass Binding"),
                "industrial substrate + biological mass", "resilient polymer substrate", "10,000 FE/t",
                List.of("hematic_essence_containment"), List.of("hematic_polymer_infuser", "hematic_rendering_tower"));

        registerMagic("draconic_field_stabilization", "draconic_mineral_substrate", 19, 1, "draconicevolution",
                "Draconic Field Stabilization", "Draconic Field Stabilization",
                title("High-Density Field: Stabilized Containment", "High-Density Field: Stabilized Containment"),
                "dense FE + crystalline field", "stable high-energy lattice", "12,000 FE/t",
                List.of("stage:19"), List.of("draconic_mineralizer"));
        registerMagic("draconic_mineral_imprinting", "draconic_mineral_substrate", 19, 2, "draconicevolution",
                "Draconic Mineral Substrate", "Draconic Mineral Substrate",
                title("Crystalline Fields: Mineral Imprinting", "Crystalline Fields: Mineral Imprinting"),
                "industrial substrate + boss-origin mineral", "field-stable lattice material", "16,000 FE/t",
                List.of("draconic_field_stabilization"),
                List.of("draconic_mineralizer", "controlled_draconic_converter", "draconic_replication_furnace"));

        registerMagic("avaritia_singularity_preform", "infinity_feedback_matrix", 26, 1, "avaritia",
                "Singularity Preform Safety", "Singularity Preform Safety",
                title("Terminal Compression: Controlled Preforming", "Terminal Compression: Controlled Preforming"),
                "megastructure preform", "stable singularity preform", "600,000 FE/t",
                List.of("stage:26"), List.of("avaritia_preform_foundry"));
        registerMagic("terminal_material_compression", "infinity_feedback_matrix", 26, 2, "avaritia",
                "Infinity Feedback Matrix", "Infinity Feedback Matrix",
                title("Terminal Compression: Scarce-Value Forming", "Terminal Compression: Scarce-Value Forming"),
                "megastructure preforms", "endgame feedback and final assembly", "900,000 FE/t",
                List.of("avaritia_singularity_preform"), List.of("avaritia_preform_foundry"));

        registerMagicApplicationArchive("botanic", "botanic_metal_substrate", 16, "botania",
                "botanic_energy_infusion", "botanic_metallurgical_infuser",
                new String[]{"Mana Field Survey", "Livingwood Bus Isolation", "Floral Catalyst Recovery",
                        "Runic Heat Exchange", "Terrestrial Alloy Conditioning", "Gaia-Grade Safety Envelope"},
                new String[]{"Mana Field Survey", "Livingwood Bus Isolation", "Floral Catalyst Recovery",
                        "Runic Heat Exchange", "Terrestrial Alloy Conditioning", "Gaia-Grade Safety Envelope"});
        registerMagicApplicationArchive("hematic", "hematic_polymer_substrate", 17, "bloodmagic",
                "hematic_entropy_infusion", "hematic_polymer_infuser",
                new String[]{"Essence Buffer Hygiene", "Ritual Feed Metering", "Vitality Polymer Crosslinking",
                        "Bound-Will Containment", "Entropy Slag Recovery", "Sacrificial Load Interlock"},
                new String[]{"Essence Buffer Hygiene", "Ritual Feed Metering", "Vitality Polymer Crosslinking",
                        "Bound-Will Containment", "Entropy Slag Recovery", "Sacrificial Load Interlock"});
        registerMagicApplicationArchive("draconic", "draconic_mineral_substrate", 19, "draconicevolution",
                "draconic_mineral_imprinting", "controlled_draconic_converter",
                new String[]{"Draconic Flux Sampling", "Crystal Matrix Annealing", "Reactor Field Grounding",
                        "Awakened Core Handling", "Chaotic Feedback Damping", "Replication Furnace Quench"},
                new String[]{"Draconic Flux Sampling", "Crystal Matrix Annealing", "Reactor Field Grounding",
                        "Awakened Core Handling", "Chaotic Feedback Damping", "Replication Furnace Quench"});
        registerMagicApplicationArchive("avaritia", "infinity_feedback_matrix", 26, "avaritia",
                "terminal_material_compression", "avaritia_preform_foundry",
                new String[]{"Singularity Feed Accounting", "Neutronium Preform Stress", "Extreme Crafting Fixture",
                        "Infinity Matrix Recirculation", "Compression Fault Recovery", "Terminal Assembly Audit"},
                new String[]{"Singularity Feed Accounting", "Neutronium Preform Stress", "Extreme Crafting Fixture",
                        "Infinity Matrix Recirculation", "Compression Fault Recovery", "Terminal Assembly Audit"});
    }

    /**
     * Catalogue anchors for the conditional Extended Crafting / Mystical
     * Agriculture family.  They are archive research: no existing stage budget
     * or mandatory branch is changed, while the terminal can still present a
     * stable research mapping for every generated product.
     */
    private static void registerFusionInfrastructureResearch() {
        registerFusionArchive("extended_crafting_stage_4", "mechanical_gearbox", 4, "extendedcrafting",
                "Extended Crafting Framework", "Extended Crafting Framework",
                "Mechanical fixtures establish the first controlled large-grid assembly contract.", List.of());
        registerFusionArchive("extended_crafting_stage_8", "stirling_engine", 8, "extendedcrafting",
                "Extended Crafting Thermal Fixture", "Extended Crafting Thermal Fixture",
                "Thermal stabilization converts the framework into a repeatable 5x5 assembly workflow.", List.of());
        registerFusionArchive("extended_crafting_stage_12", "thermoelectric_generator", 12, "extendedcrafting",
                "Extended Crafting Power Bus", "Extended Crafting Power Bus",
                "A monitored power bus keeps wide-grid component assembly traceable.", List.of());
        registerFusionArchive("extended_crafting_stage_16", "solar_thermal_collector", 16, "extendedcrafting",
                "Extended Crafting Field Matrix", "Extended Crafting Field Matrix",
                "Higher-density field fixtures prepare the factory for controlled fusion assembly.", List.of());
        registerFusionArchive("extended_crafting_stage_19", "fusion_assembly_l6_8x8", 19, "extendedcrafting",
                "L6 Fusion Assembly Deck", "L6 Fusion Assembly Deck",
                "An 8x8 Extended Crafting frame deck becomes an UltraTech-controlled multiblock.", List.of("fusion_assembly_l6_8x8"));
        registerFusionArchive("extended_crafting_stage_23", "fusion_assembly_l7_9x9", 23, "extendedcrafting",
                "L7 Fusion Assembly Deck", "L7 Fusion Assembly Deck",
                "A 9x9 ultimate frame deck carries terminal-grade multi-mod batches.", List.of("fusion_assembly_l7_9x9"));
        registerFusionArchive("extended_crafting_stage_27", "fusion_assembly_l8_10x10", 27, "extendedcrafting",
                "L8 Genesis Assembly Deck", "L8 Genesis Assembly Deck",
                "UltraTech provides the 10x10 genesis deck without assuming an unverified external table API.",
                List.of("fusion_assembly_l8_10x10"));

        registerFusionArchive("mystical_agriculture_stage_6", "high_pressure_boiler", 6, "mysticalagriculture",
                "Essence Feedstock Handling", "Essence Feedstock Handling",
                "Early essence is treated as constrained industrial feedstock, not a free bypass.", List.of());
        registerFusionArchive("mystical_agriculture_stage_10", "turbo_combustion_engine", 10, "mysticalagriculture",
                "Essence Batch Stabilization", "Essence Batch Stabilization",
                "Batch discipline keeps crop output connected to real industrial throughput.", List.of());
        registerFusionArchive("mystical_agriculture_stage_14", "ac_substation_tower", 14, "mysticalagriculture",
                "Essence Grid Coupling", "Essence Grid Coupling",
                "Essence-derived intermediates receive visible grid and logistics constraints.", List.of());
        registerFusionArchive("mystical_agriculture_stage_18", "breeder_reactor", 18, "mysticalagriculture",
                "Essence High-Density Interface", "Essence High-Density Interface",
                "High-tier essence is introduced only after the factory can support recovery and containment.", List.of());
        registerFusionArchive("mystical_agriculture_stage_22", "proton_accelerator", 22, "mysticalagriculture",
                "Essence Precision Matrix", "Essence Precision Matrix",
                "Precision agricultural materials become consumers of advanced machine capability.", List.of());
        registerFusionArchive("mystical_agriculture_stage_26", "strange_matter_compressor", 26, "mysticalagriculture",
                "Essence Terminal Compression", "Essence Terminal Compression",
                "Terminal crop products remain bounded by industrial compression and recovery loops.", List.of());
        registerFusionArchive("mystical_agriculture_stage_30", "genesis_core", 30, "mysticalagriculture",
                "Genesis Essence Covenant", "Genesis Essence Covenant",
                "Creation-grade essence is a documented terminal material, never an unchecked stage skip.", List.of());
    }

    private static void registerFusionArchive(String id, String itemId, int stage, String requiredMod,
                                              String enName, String zhName, String detail,
                                              List<String> unlockTargets) {
        register(id, itemId, stage, enName, zhName, title(enName, zhName),
                "fusion_infrastructure", "conditional external material interface", detail, "archive",
                minimumComputeFor(stage), List.of("stage:" + stage),
                ResearchKind.ARCHIVE, 0, List.of(requiredMod), unlockTargets, 0, false);
    }

    private static void registerMagic(String id, String itemId, int stage, int branchSlot, String requiredMod,
                                      String enName, String zhName, ResearchTitle title,
                                      String inputFamily, String outputFamily, String rate,
                                      List<String> prerequisites, List<String> unlockTargets) {
        register(id, itemId, stage, enName, zhName, title, "magic_integration",
                inputFamily, outputFamily, rate, minimumComputeFor(stage), prerequisites,
                ResearchKind.MAGIC_INTEGRATION, branchSlot, List.of(requiredMod), unlockTargets,
                StageResearchPlan.allocationFor(stage).branchCost(branchSlot), false);
    }

    private static void registerMagicApplicationArchive(String prefix, String itemId, int stage, String requiredMod,
                                                        String prerequisite, String unlockTarget,
                                                        String[] titlesEn, String[] titlesZh) {
        for (int index = 0; index < titlesEn.length; index++) {
            String id = prefix + "_application_" + String.format(Locale.ROOT, "%02d", index + 1);
            register(id, itemId, stage, titlesEn[index], titlesZh[index], title(titlesEn[index], titlesZh[index]),
                    "magic_application_archive", "applied magical interface", "documented industrial procedure",
                    "archive", minimumComputeFor(stage), List.of(prerequisite),
                    ResearchKind.ARCHIVE, 0, List.of(requiredMod), List.of(unlockTarget), 0, false);
        }
    }

    public static List<ResearchEntry> researchEntries() {
        return RESEARCH_ENTRIES;
    }

    public static List<MachineProfile> machineProfiles() {
        return MACHINE_PROFILES;
    }

    public static Optional<MachineProfile> forItem(ResourceLocation itemId) {
        return Optional.ofNullable(MACHINE_BY_ITEM.get(itemId.getPath()));
    }

    public static Optional<MachineProfile> forResearch(String id) {
        return Optional.ofNullable(MACHINE_BY_ITEM.get(id));
    }

    public static Optional<ResearchEntry> byId(String id) {
        return Optional.ofNullable(RESEARCH_BY_ID.get(id));
    }

    public static ResearchEntry forStage(int stage) {
        int normalized = Math.max(1, Math.min(30, stage));
        return RESEARCH_ENTRIES.stream()
                .filter(entry -> entry.stageMachine() && entry.stage() == normalized)
                .findFirst()
                .orElse(RESEARCH_ENTRIES.get(0));
    }

    public static String levelFor(int stage) {
        int normalized = Math.max(1, Math.min(30, stage));
        if (normalized == 1) return "1.0";
        if (normalized == 2) return "1.1";
        if (normalized == 3) return "2.0";
        if (normalized == 4) return "3.0";
        if (normalized == 5) return "3.1";
        if (normalized == 6) return "4.0";
        if (normalized >= 28) return "14.1";
        int major = 5 + (normalized - 7) / 2;
        return major + "." + ((normalized - 7) % 2);
    }

    public static String tierFor(int stage) {
        int normalized = Math.max(1, Math.min(30, stage));
        int tier = normalized <= 8 ? 1 : normalized <= 16 ? 2 : normalized <= 24 ? 3 : normalized <= 28 ? 4 : 5;
        int firstStage = switch (tier) {
            case 1 -> 1;
            case 2 -> 9;
            case 3 -> 17;
            case 4 -> 25;
            default -> 29;
        };
        return "tier_" + tier + "-" + Math.min(2, (normalized - firstStage) / 3);
    }

    public static String computeDisplay(long computePerTick) {
        return computeDisplay(BigInteger.valueOf(Math.max(0L, computePerTick)));
    }

    public static String computeDisplay(BigInteger computePerTick) {
        return ComputeTier.formatCompute(computePerTick);
    }

    public static String researchPointDisplay(int points) {
        int value = Math.max(0, points);
        if (value < 1_000_000) {
            return String.format(Locale.ROOT, "%,d", value);
        }
        return ComputeTier.formatAmount(BigInteger.valueOf(value));
    }

    private static int pointBaseFor(int stage) {
        return StageBalanceProfile.forStage(stage).researchPointBaseFor(stage);
    }

    private static int pointFactorFor(int stage) {
        return StageBalanceProfile.forStage(stage).researchPointFactorFor(stage);
    }

    private static BigInteger minimumComputeFor(int stage) {
        return StageBalanceProfile.researchMinimumFloPsFor(stage);
    }

    private static String stageInputFamily(int stage) {
        return switch (stage) {
            case 1 -> "animal draft + wheat or hay";
            case 2 -> "flowing water";
            case 3 -> "wind + open sky";
            case 4 -> "rotational SU";
            case 5 -> "water + solid fuel";
            case 6 -> "pressurized water + solid fuel";
            case 7 -> "low/high-pressure steam";
            case 8 -> "hot source + cold sink";
            case 9, 10 -> "refined fuel + air";
            case 11 -> "combustion gas + air";
            case 12 -> "stable temperature gradient";
            case 13 -> "DC grid + copper bus";
            case 14 -> "high-voltage AC grid";
            case 15 -> "daylight";
            case 16 -> "sunlight + heat-transfer fluid";
            case 17 -> "uranium fuel rods + coolant";
            case 18 -> "fertile fuel + coolant";
            case 19 -> "molten salt fuel + coolant";
            case 20 -> "deuterium fuel + magnetic field";
            case 21 -> "helium-3 fuel + magnetic field";
            case 22 -> "proton feed + superconducting magnets";
            case 23 -> "DT fuel + magnetic confinement";
            case 24 -> "fusion target + laser charge";
            case 25 -> "high-energy particle feed";
            case 26 -> "strange-matter precursor + containment";
            case 27 -> "compressed exotic matter";
            case 28 -> "vacuum field + containment coils";
            case 29 -> "singularity/void containment feed";
            default -> "cosmic materials + spacetime field";
        };
    }

    private static String stageOutputFamily(int stage) {
        return switch (stage) {
            case 1, 2, 3, 4 -> "mechanical strain energy";
            case 5, 6 -> "pressurized steam";
            case 7, 8, 9, 10, 11 -> "rotary strain energy";
            case 12, 13, 14, 15, 16 -> "regulated FE";
            case 17, 18, 19 -> "nuclear FE";
            case 20, 21, 22, 23, 24 -> "fusion/plasma FE";
            case 25, 26, 27 -> "exotic energy/materials";
            case 28, 29, 30 -> "terminal energy and spacetime products";
            default -> "industrial energy";
        };
    }

    private static String stageRate(StageMachine machine) {
        return machine.managedPowerRateText() + " " + (machine.stage() <= 11 ? "SU/t" : "FE/t");
    }

    private static boolean hazardous(StageMachine machine) {
        return machine.stage() >= 17 || "high_pressure_boiler".equals(machine.id());
    }

    public static int stageFor(IndustrialProcessModule module) {
        return switch (module) {
            case PRIMITIVE -> 2;
            case SORGHUM_BIOPLASTIC, RUBBER_TREE, OIL_PALM, PINE_TREE, EUCALYPTUS_TREE, EUCOMMIA_TREE,
                    LACQUER_TREE, CASTOR, SISAL, JOJOBA, IRON_METALLURGY, COPPER_METALLURGY,
                    STANDARD_INDUSTRY -> 8;
            case ALUMINUM_METALLURGY, CHLOR_ALKALI, ELECTROCHEMISTRY, FLUID_DYNAMICS,
                    PAPER_PACKAGING, BIOCHEMISTRY, REFRIGERATION, INDUSTRIAL_WATER_TREATMENT,
                    PLASTIC_PROCESSING, RUBBER_PROCESSING, COMPRESSED_AIR_SYSTEM, PETROLEUM -> 12;
            case CERAMICS, TEXTILE_COMPOSITES, SURFACE_ENGINEERING, POWDER_METALLURGY,
                    INDUSTRIAL_GASES, INDUSTRIAL_CATALYSIS, SILICON_INDUSTRY, PRECISION_MANUFACTURING -> 16;
            case NUCLEAR_FUEL_CYCLE, SUPERALLOYS, NONFERROUS_METALLURGY, REFRACTORY_METALLURGY,
                    RARE_EARTH_METALLURGY, DISPERSED_METAL_RECOVERY, NONMETALLIC_MINERALS,
                    MICROWAVE, OPTICS -> 20;
            case NANOMATERIALS, CRYOGENIC_ENGINEERING, QUANTUM_INDUSTRY, FUSION_FUEL, HELIUM3_EXTRACTION,
                    PRECIOUS_METAL -> 22;
            case INTEGRATION_FABRIC -> 18;
        };
    }

    private static Recommendation recommendationFor(int stage, String domain) {
        if (stage <= 14 || domain.equals("standard_industry")) return Recommendation.ESSENTIAL;
        if (stage <= 22) return Recommendation.RECOMMENDED;
        if (stage <= 28) return Recommendation.SITUATIONAL;
        return Recommendation.OPTIONAL;
    }

    public record ResearchEntry(String id, String previewItem, int stage, String technologyLevel, String tier,
                                  int pointBase, int pointFactor, BigInteger minimumComputePerTick,
                                  List<String> prerequisites, ResearchKind kind, int branchSlot,
                                  List<String> requiredMods, List<String> unlockTargets, int researchPointOverride,
                                  String titleEn, String titleZh, String titleKey,
                                  String introKey, String introDetailKey, String completionKey,
                                  String archiveKey, String quoteKey, String unlockKey) {
        public int researchPoints() {
            return researchPointOverride > 0 ? researchPointOverride : pointBase * pointFactor;
        }

        public BigInteger computeCost() {
            StageResearchPlan.ComputeAllocation allocation = StageResearchPlan.computeAllocationFor(stage);
            if (stageMachine()) {
                return allocation.mainline();
            }
            if (branchSlot > 0) {
                return allocation.branchCost(branchSlot);
            }
            return BigInteger.valueOf(Math.max(1, researchPoints()))
                    .multiply(ComputeTier.RESEARCH_COST_MULTIPLIER)
                    .max(minimumComputePerTick.multiply(BigInteger.valueOf(24_000L)));
        }

        public boolean stageMachine() {
            return kind == ResearchKind.MAINLINE;
        }

        public boolean theory() {
            return kind == ResearchKind.KEY_BRANCH || kind == ResearchKind.ARCHIVE;
        }

        public boolean researchable() {
            return kind != ResearchKind.ARCHIVE;
        }
    }

    public record MachineProfile(String id, String itemId, int stage, String enName, String zhName, String domain,
                                 String inputFamily, String outputFamily, String rate, BigInteger minimumComputePerTick,
                                 boolean stageMachine, boolean hazardous, Recommendation recommendation) {
        public String descriptionKey() { return "tooltip.ultratech.nova." + id + ".description"; }
        public String inputKey() { return "tooltip.ultratech.nova." + id + ".input"; }
        public String outputKey() { return "tooltip.ultratech.nova." + id + ".output"; }
        public String rateKey() { return "tooltip.ultratech.nova." + id + ".rate"; }
        public String riskKey() { return "tooltip.ultratech.nova." + id + ".risk"; }
        public String quoteKey() { return "tooltip.ultratech.nova." + id + ".quote"; }
        public String recommendationKey() { return "tooltip.ultratech.nova." + id + ".recommendation"; }
        public String alternativeKey() { return "tooltip.ultratech.nova." + id + ".alternative"; }
    }

    public enum Recommendation {
        ESSENTIAL(5), RECOMMENDED(4), SITUATIONAL(3), OPTIONAL(2), DISCOURAGED(1);
        private final int stars;
        Recommendation(int stars) { this.stars = stars; }
        public int stars() { return stars; }
        public String key() { return "tooltip.ultratech.nova.recommendation." + stars; }
    }

    private record ResearchTitle(String en, String zh) {
    }
}
