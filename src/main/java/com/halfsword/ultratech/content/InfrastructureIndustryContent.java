package com.halfsword.ultratech.content;

import java.util.List;

/**
 * Stage 28 and 29 infrastructure industries. These two systems deliberately
 * remain separate from the older chemical lines: water grades move through
 * dedicated fluids, while catalyst bodies have their own item lifecycle.
 */
public final class InfrastructureIndustryContent {
    private InfrastructureIndustryContent() {
    }

    public static List<IndustrialProcessMachine> machines() {
        return List.of(
                water("industrial_water_intake_station", "Industrial Water Intake Station", "Industrial Water Intake Station", 6000, 30, 120),
                water("water_coagulation_reactor", "Water Coagulation Reactor", "Water Coagulation Reactor", 10000, 50, 160),
                water("water_sedimentation_basin", "Water Sedimentation Basin", "Water Sedimentation Basin", 4000, 20, 140),
                water("multimedia_water_filter", "Multimedia Water Filter", "Multimedia Water Filter", 6000, 30, 160),
                water("water_softener", "Water Softener", "Water Softener", 8000, 40, 180),
                water("boiler_deaerator", "Boiler Deaerator", "Boiler Deaerator", 16000, 80, 220),
                water("activated_carbon_water_filter", "Activated Carbon Water Filter", "Activated Carbon Water Filter", 4000, 20, 140),
                water("ultrafiltration_system", "Ultrafiltration System", "Ultrafiltration System", 12000, 60, 200),
                water("reverse_osmosis_system", "Reverse Osmosis System", "Reverse Osmosis System", 30000, 150, 260),
                water("mixed_bed_ion_exchanger", "Mixed-Bed Ion Exchanger", "Mixed-Bed Ion Exchanger", 10000, 50, 180),
                water("electrodeionization_system", "Electrodeionization System", "Electrodeionization System", 20000, 100, 240),
                water("terminal_ultrafilter", "Terminal Ultrafiltration Unit", "Terminal Ultrafiltration Unit", 8000, 40, 160),
                water("wastewater_collection_basin", "Wastewater Collection Basin", "Wastewater Collection Basin", 2000, 10, 100),
                water("wastewater_ph_neutralization_tank", "Wastewater pH Neutralization Tank", "Wastewater pH Neutralization Tank", 6000, 30, 160),
                water("dissolved_air_flotation_unit", "Dissolved Air Flotation Unit", "Dissolved Air Flotation Unit", 12000, 60, 220),
                water("biological_wastewater_reactor", "Biological Wastewater Reactor", "Biological Wastewater Reactor", 24000, 120, 300),
                water("secondary_clarifier", "Secondary Clarifier", "Secondary Clarifier", 3000, 15, 140),
                water("advanced_oxidation_system", "Advanced Oxidation System", "Advanced Oxidation System", 30000, 150, 280),
                water("water_reclamation_system", "Water Reclamation System", "Water Reclamation System", 8000, 40, 180),
                water("sludge_dewatering_machine", "Sludge Dewatering Machine", "Sludge Dewatering Machine", 16000, 80, 220),
                water("circulating_cooling_water_system", "Circulating Cooling Water System", "Circulating Cooling Water System", 24000, 100, 240),
                water("water_quality_monitoring_station", "Water Quality Monitoring Station", "Water Quality Monitoring Station", 6000, 30, 100),

                catalyst("catalyst_carrier_forming_machine", "Catalyst Carrier Forming Machine", "Catalyst Carrier Forming Machine", 20000, 100, 180),
                catalyst("carrier_dryer", "Carrier Dryer", "Carrier Dryer", 16000, 80, 180),
                catalyst("carrier_calcination_furnace", "Carrier Calcination Furnace", "Carrier Calcination Furnace", 60000, 300, 300),
                catalyst("active_component_impregnation_machine", "Active Component Impregnation Machine", "Active Component Impregnation Machine", 12000, 60, 200),
                catalyst("catalyst_dryer", "Catalyst Dryer", "Catalyst Dryer", 14000, 70, 180),
                catalyst("catalyst_calcination_activation_furnace", "Catalyst Calcination Activation Furnace", "Catalyst Calcination Activation Furnace", 70000, 350, 320),
                catalyst("catalyst_reduction_activator", "Catalyst Reduction Activator", "Catalyst Reduction Activator", 30000, 150, 220),
                catalyst("catalyst_regeneration_furnace", "Catalyst Regeneration Furnace", "Catalyst Regeneration Furnace", 50000, 250, 280),
                catalyst("catalyst_acid_regeneration_tank", "Catalyst Acid Regeneration Tank", "Catalyst Acid Regeneration Tank", 16000, 80, 200),
                catalyst("precious_metal_catalyst_recovery_system", "Precious Metal Catalyst Recovery System", "Precious Metal Catalyst Recovery System", 40000, 200, 260),
                catalyst("catalyst_evaluation_test_bench", "Catalyst Evaluation Test Bench", "Catalyst Evaluation Test Bench", 10000, 50, 160),
                catalyst("molecular_sieve_synthesis_reactor", "Molecular Sieve Synthesis Reactor", "Molecular Sieve Synthesis Reactor", 36000, 180, 280),
                catalyst("molecular_sieve_ion_exchange_tank", "Molecular Sieve Ion Exchange Tank", "Molecular Sieve Ion Exchange Tank", 14000, 70, 200),
                catalyst("catalyst_coating_machine", "Catalyst Coating Machine", "Catalyst Coating Machine", 18000, 90, 220),
                catalyst("photocatalyst_preparation_system", "Photocatalyst Preparation System", "Photocatalyst Preparation System", 26000, 130, 240),
                catalyst("immobilized_enzyme_preparation_system", "Immobilized Enzyme Preparation System", "Immobilized Enzyme Preparation System", 12000, 60, 200)
        );
    }

    public static List<IndustrialProcessMaterial> materials() {
        return List.of(
                waterMaterial("water_coagulant", "Water Coagulant", "Water Coagulant"),
                waterMaterial("water_flocculant", "Water Flocculant", "Water Flocculant"),
                waterMaterial("ion_exchange_resin", "Ion Exchange Resin", "Ion Exchange Resin"),
                waterMaterial("activated_carbon_filter_media", "Activated Carbon Filter Media", "Activated Carbon Filter Media"),
                waterMaterial("reverse_osmosis_membrane_element", "RO Membrane Element", "RO Membrane Element"),
                waterMaterial("edi_membrane_stack", "EDI Membrane Stack", "EDI Membrane Stack"),
                waterMaterial("ultrafiltration_membrane_module", "Ultrafiltration Membrane Module", "Ultrafiltration Membrane Module"),
                waterMaterial("ph_adjustment_agent", "pH Adjustment Agent", "pH Adjustment Agent"),
                waterMaterial("biological_nutrient_salt", "Biological Nutrient Salt", "Biological Nutrient Salt"),
                waterMaterial("antifoaming_agent", "Antifoaming Agent", "Antifoaming Agent"),
                waterMaterial("scale_inhibitor", "Scale Inhibitor", "Scale Inhibitor"),
                waterMaterial("water_biocide", "Water Biocide", "Water Biocide"),
                waterMaterial("water_treatment_sludge", "Water Treatment Sludge", "Water Treatment Sludge"),
                waterMaterial("sludge_cake", "Sludge Cake", "Sludge Cake"),
                waterMaterial("regeneration_brine", "Regeneration Brine", "Regeneration Brine"),
                waterMaterial("spent_activated_carbon", "Spent Activated Carbon", "Spent Activated Carbon"),
                waterMaterial("spent_reverse_osmosis_membrane", "Spent RO Membrane", "Spent RO Membrane"),
                waterMaterial("water_quality_report", "Water Quality Report", "Water Quality Report"),

                catalystMaterial("alumina_carrier_powder", "Alumina Carrier Powder", "Alumina Carrier Powder"),
                catalystMaterial("silica_carrier_powder", "Silica Carrier Powder", "Silica Carrier Powder"),
                catalystMaterial("molecular_sieve_carrier_powder", "Molecular Sieve Powder", "Molecular Sieve Powder"),
                catalystMaterial("honeycomb_ceramic_carrier", "Honeycomb Ceramic Carrier", "Honeycomb Ceramic Carrier"),
                catalystMaterial("carrier_green_body", "Carrier Green Body", "Carrier Green Body"),
                catalystMaterial("dried_catalyst_carrier", "Dried Catalyst Carrier", "Dried Catalyst Carrier"),
                catalystMaterial("finished_catalyst_carrier", "Finished Catalyst Carrier", "Finished Catalyst Carrier"),
                catalystMaterial("impregnated_catalyst", "Impregnated Catalyst", "Impregnated Catalyst"),
                catalystMaterial("dried_catalyst", "Dried Catalyst", "Dried Catalyst"),
                catalystMaterial("active_catalyst", "Active Catalyst", "Active Catalyst"),
                catalystMaterial("reduced_catalyst", "Reduced-State Catalyst", "Reduced-State Catalyst"),
                catalystMaterial("spent_catalyst", "Spent Catalyst", "Spent Catalyst"),
                catalystMaterial("regenerated_catalyst", "Regenerated Catalyst", "Regenerated Catalyst"),
                catalystMaterial("acid_washed_catalyst", "Acid-Washed Regenerated Catalyst", "Acid-Washed Regenerated Catalyst"),
                catalystMaterial("catalyst_quality_report", "Catalyst Quality Report", "Catalyst Quality Report"),
                catalystMaterial("precious_metal_salt_residue", "Precious Metal Salt Residue", "Precious Metal Salt Residue"),
                catalystMaterial("spent_catalyst_carrier", "Spent Catalyst Carrier", "Spent Catalyst Carrier"),
                catalystMaterial("zeolite_raw_powder", "Zeolite Raw Powder", "Zeolite Raw Powder"),
                catalystMaterial("modified_zeolite", "Modified Zeolite", "Modified Zeolite"),
                catalystMaterial("catalyst_coating_slurry", "Catalyst Coating Slurry", "Catalyst Coating Slurry"),
                catalystMaterial("coated_catalyst", "Coated Catalyst", "Coated Catalyst"),
                catalystMaterial("photocatalyst", "Photocatalyst", "Photocatalyst"),
                catalystMaterial("catalyst_regenerator", "Catalyst Regenerator", "Catalyst Regenerator"),
                catalystMaterial("catalyst_protector", "Catalyst Protector", "Catalyst Protector"),
                catalystMaterial("titanium_dioxide_precursor", "Titanium Dioxide Precursor", "Titanium Dioxide Precursor"),
                catalystMaterial("catalyst_dopant", "Catalyst Dopant", "Catalyst Dopant")
        );
    }

    public static List<IndustrialFluid> fluids() {
        return List.of(
                waterFluid("surface_water", "Surface Water", "Surface Water", 0xCC5B9BD5),
                waterFluid("groundwater", "Groundwater", "Groundwater", 0xCC6CA6B8),
                waterFluid("lifted_water", "Lifted Water", "Lifted Water", 0xCC6AAFE0),
                waterFluid("coagulated_water", "Coagulated Water", "Coagulated Water", 0xCC8FA2A4),
                waterFluid("clarified_water", "Clarified Water", "Clarified Water", 0xCC94D8E8),
                waterFluid("filtered_water", "Filtered Water", "Filtered Water", 0xCC75CFF0),
                waterFluid("softened_water", "Softened Water", "Softened Water", 0xCC7ED8F7),
                waterFluid("deaerated_water", "Deaerated Water", "Deaerated Water", 0xCCB1E9F5),
                waterFluid("dechlorinated_water", "Dechlorinated Water", "Dechlorinated Water", 0xCC83DBEA),
                waterFluid("ultrafiltered_water", "Ultrafiltered Water", "Ultrafiltered Water", 0xCC8DE9FF),
                waterFluid("reverse_osmosis_permeate", "RO Permeate", "RO Permeate", 0xCCAAECFF),
                waterFluid("reverse_osmosis_brine", "RO Concentrate", "RO Concentrate", 0xCC6589A7),
                waterFluid("process_pure_water", "Process Pure Water", "Process Pure Water", 0xCCC0F4FF),
                waterFluid("high_purity_water", "High-Purity Water", "High-Purity Water", 0xCCD3F8FF),
                waterFluid("ultrapure_water", "Ultrapure Water", "Ultrapure Water", 0xCCF0FDFF),
                waterFluid("mixed_wastewater", "Mixed Wastewater", "Mixed Wastewater", 0xCC64706B),
                waterFluid("neutralized_wastewater", "Neutralized Wastewater", "Neutralized Wastewater", 0xCC7A8C7C),
                waterFluid("flotation_effluent", "Flotation Effluent", "Flotation Effluent", 0xCC93BFA7),
                waterFluid("biologically_treated_water", "Biologically Treated Water", "Biologically Treated Water", 0xCC75B99B),
                waterFluid("advanced_treated_water", "Advanced Treated Water", "Advanced Treated Water", 0xCC96D8E6),
                waterFluid("reclaimed_water", "Reclaimed Water", "Reclaimed Water", 0xCC75B6CC),
                waterFluid("industrial_cooling_water", "Industrial Cooling Water", "Cooling Water", 0xCC6EC4ED),
                waterFluid("industrial_cooling_return_water", "Cooling Return Water", "Cooling Return Water", 0xCC7DA0B2),
                waterFluid("water_treatment_blowdown", "Water Treatment Blowdown", "Water Treatment Blowdown", 0xCC58636A),

                catalystFluid("catalyst_impregnation_liquor", "Catalyst Impregnation Liquor", "Catalyst Impregnation Liquor", 0xCC8E78B8),
                catalystFluid("catalyst_regeneration_acid", "Catalyst Regeneration Acid", "Catalyst Regeneration Acid", 0xCCE2B86D),
                catalystFluid("catalyst_coating_slurry_fluid", "Catalyst Coating Slurry", "Catalyst Coating Slurry", 0xCCB6BFC8),
                catalystFluid("enzyme_solution", "Enzyme Solution", "Enzyme Solution", 0xCC8AC79A)
        );
    }

    private static IndustrialProcessMachine water(String id, String enName, String zhName, int capacity,
                                                  int energyPerTick, int processTicks) {
        return new IndustrialProcessMachine(id, enName, zhName, IndustrialProcessModule.INDUSTRIAL_WATER_TREATMENT,
                capacity, energyPerTick, processTicks, 8000, 8000);
    }

    private static IndustrialProcessMachine catalyst(String id, String enName, String zhName, int capacity,
                                                     int energyPerTick, int processTicks) {
        return new IndustrialProcessMachine(id, enName, zhName, IndustrialProcessModule.INDUSTRIAL_CATALYSIS,
                capacity, energyPerTick, processTicks, 8000, 8000);
    }

    private static IndustrialProcessMaterial waterMaterial(String id, String enName, String zhName) {
        return new IndustrialProcessMaterial(id, enName, zhName, IndustrialProcessModule.INDUSTRIAL_WATER_TREATMENT);
    }

    private static IndustrialProcessMaterial catalystMaterial(String id, String enName, String zhName) {
        return new IndustrialProcessMaterial(id, enName, zhName, IndustrialProcessModule.INDUSTRIAL_CATALYSIS);
    }

    private static IndustrialFluid waterFluid(String id, String enName, String zhName, int color) {
        return new IndustrialFluid(id, enName, zhName, "industrial_water_treatment", 12, 1000, 1, 100,
                "Low", color);
    }

    private static IndustrialFluid catalystFluid(String id, String enName, String zhName, int color) {
        return new IndustrialFluid(id, enName, zhName, "industrial_catalysis", 14, 1080, 18, 120,
                "Medium", color);
    }
}
