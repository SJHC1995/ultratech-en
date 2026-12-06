package com.halfsword.ultratech.content;

import java.util.List;

/**
 * Downstream material forming and pneumatic utility content. The three
 * modules are intentionally isolated from the crop and petrochemical source
 * chains while consuming their established feedstocks.
 */
public final class MaterialProcessingContent {
    private MaterialProcessingContent() {
    }

    public static List<IndustrialProcessMachine> machines() {
        return List.of(
                plastic("plastic_dryer", "Plastic Dryer", "Plastic Dryer", 16_000, 80, 160),
                plastic("plastic_color_mixer", "Plastic Color Mixer", "Plastic Color Mixer", 10_000, 50, 120),
                plastic("plastic_compounding_pelletizer", "Plastic Compounding Pelletizer", "Plastic Compounding Pelletizer", 24_000, 120, 220),
                plastic("single_screw_extruder", "Single-Screw Extruder", "Single-Screw Extruder", 40_000, 200, 240),
                plastic("twin_screw_extruder", "Twin-Screw Extruder", "Twin-Screw Extruder", 56_000, 280, 260),
                plastic("injection_molding_machine", "Injection Molding Machine", "Injection Molding Machine", 50_000, 250, 240),
                plastic("blow_molding_machine", "Blow Molding Machine", "Blow Molding Machine", 36_000, 180, 220),
                plastic("thermoforming_machine", "Thermoforming Machine", "Thermoforming Machine", 30_000, 150, 200),
                plastic("plastic_recycling_pelletizer", "Plastic Recycling Pelletizer", "Plastic Recycling Pelletizer", 26_000, 130, 220),
                plastic("plastic_welding_machine", "Plastic Welding Machine", "Plastic Welding Machine", 20_000, 100, 180),
                plastic("plastic_trimming_machine", "Plastic Trimming Machine", "Plastic Trimming Machine", 12_000, 60, 140),
                plastic("plastic_foaming_machine", "Plastic Foaming Machine", "Plastic Foaming Machine", 34_000, 170, 220),
                plastic("cast_film_machine", "Cast Film Machine", "Cast Film Machine", 32_000, 160, 220),
                plastic("plastic_pipe_extrusion_line", "Plastic Pipe Extrusion Line", "Plastic Pipe Extrusion Line", 44_000, 220, 260),

                rubber("rubber_masticator", "Rubber Masticator", "Rubber Masticator", 30_000, 150, 220),
                rubber("rubber_internal_mixer", "Rubber Internal Mixer", "Rubber Internal Mixer", 40_000, 200, 240),
                rubber("rubber_final_mill", "Rubber Final Mixing Mill", "Rubber Final Mixing Mill", 26_000, 130, 200),
                rubber("rubber_calender", "Rubber Calender", "Rubber Calender", 36_000, 180, 220),
                rubber("rubber_profile_extruder", "Rubber Extruder", "Rubber Extruder", 40_000, 200, 240),
                rubber("plate_vulcanizer", "Plate Vulcanizer", "Plate Vulcanizer", 44_000, 220, 260),
                rubber("tire_vulcanizer", "Tire Vulcanizer", "Tire Vulcanizer", 60_000, 300, 320),
                rubber("rubber_injection_vulcanizer", "Rubber Injection Vulcanizer", "Rubber Injection Vulcanizer", 50_000, 250, 280),
                rubber("rubber_cutting_machine", "Rubber Cutting Machine", "Rubber Cutting Machine", 12_000, 60, 140),
                rubber("rubber_abrasion_tester", "Rubber Abrasion Tester", "Rubber Abrasion Tester", 8_000, 40, 120),
                rubber("rubber_hose_crimper", "Rubber Hose Crimper", "Rubber Hose Crimper", 20_000, 100, 180),
                rubber("rubber_reclaiming_machine", "Rubber Reclaiming Machine", "Rubber Reclaiming Machine", 32_000, 160, 240),

                air("pneumatic_primary_air_filter", "Primary Air Filter", "Primary Air Filter", 4_000, 10, 100, 0, 4_000),
                air("screw_air_compressor", "Screw Air Compressor", "Screw Air Compressor", 60_000, 300, 220, 4_000, 8_000),
                air("piston_air_compressor", "Piston Air Compressor", "Piston Air Compressor", 40_000, 200, 240, 4_000, 8_000),
                air("centrifugal_air_compressor", "Centrifugal Air Compressor", "Centrifugal Air Compressor", 100_000, 500, 200, 4_000, 12_000),
                air("compressed_air_aftercooler", "Compressed Air Aftercooler", "Compressed Air Aftercooler", 8_000, 30, 120, 8_000, 8_000),
                air("compressed_air_water_separator", "Compressed Air Water Separator", "Compressed Air Water Separator", 4_000, 10, 120, 8_000, 8_000),
                air("refrigerated_air_dryer", "Refrigerated Air Dryer", "Refrigerated Air Dryer", 30_000, 150, 180, 8_000, 8_000),
                air("desiccant_air_dryer", "Desiccant Air Dryer", "Desiccant Air Dryer", 16_000, 80, 220, 8_000, 8_000),
                air("pneumatic_precision_filter", "Pneumatic Precision Filter", "Pneumatic Precision Filter", 6_000, 15, 120, 8_000, 8_000),
                air("pneumatic_air_receiver", "Pneumatic Air Receiver", "Pneumatic Air Receiver", 0, 0, 40, 10_000, 10_000),
                air("compressed_air_distributor", "Compressed Air Distributor", "Compressed Air Distributor", 2_000, 5, 60, 12_000, 12_000),
                air("pneumatic_service_unit", "Pneumatic Service Unit", "Pneumatic Service Unit", 2_000, 5, 80, 8_000, 8_000),
                air("compressed_air_flow_meter", "Compressed Air Flow Meter", "Compressed Air Flow Meter", 4_000, 20, 40, 4_000, 4_000),
                air("compressed_air_dewpoint_meter", "Compressed Air Dew-Point Meter", "Compressed Air Dew-Point Meter", 3_000, 15, 40, 4_000, 4_000)
        );
    }

    public static List<IndustrialProcessMaterial> materials() {
        return List.of(
                plasticMaterial("dry_plastic_pellet", "Dry Plastic Pellet", "Dry Plastic Pellet"),
                plasticMaterial("colored_plastic_pellet", "Colored Plastic Pellet", "Colored Plastic Pellet"),
                plasticMaterial("modified_plastic_pellet", "Modified Plastic Pellet", "Modified Plastic Pellet"),
                plasticMaterial("plastic_profile", "Plastic Profile", "Plastic Profile"),
                plasticMaterial("plastic_pipe_stock", "Plastic Pipe Stock", "Plastic Pipe Stock"),
                plasticMaterial("plastic_rod_stock", "Plastic Rod Stock", "Plastic Rod Stock"),
                plasticMaterial("plastic_sheet", "Plastic Sheet", "Plastic Sheet"),
                plasticMaterial("injection_molded_part", "Injection Molded Part", "Injection Molded Part"),
                plasticMaterial("blow_molded_part", "Blow Molded Part", "Blow Molded Part"),
                plasticMaterial("thermoformed_part", "Thermoformed Part", "Thermoformed Part"),
                plasticMaterial("recycled_plastic_pellet", "Recycled Plastic Pellet", "Recycled Plastic Pellet"),
                plasticMaterial("plastic_welded_assembly", "Plastic Welded Assembly", "Plastic Welded Assembly"),
                plasticMaterial("trimmed_plastic_part", "Trimmed Plastic Part", "Trimmed Plastic Part"),
                plasticMaterial("foam_plastic_part", "Foamed Plastic Part", "Foamed Plastic Part"),
                plasticMaterial("plastic_film", "Plastic Film", "Plastic Film"),
                plasticMaterial("foam_plastic_board", "Foam Plastic Board", "Foam Plastic Board"),
                plasticMaterial("plastic_pipe", "Plastic Pipe", "Plastic Pipe"),
                plasticMaterial("plastic_elbow", "Plastic Elbow", "Plastic Elbow"),
                plasticMaterial("plastic_tee", "Plastic Tee", "Plastic Tee"),
                plasticMaterial("plastic_flange", "Plastic Flange", "Plastic Flange"),
                plasticMaterial("plastic_container", "Plastic Container", "Plastic Container"),
                plasticMaterial("plastic_gear", "Plastic Gear", "Plastic Gear"),
                plasticMaterial("plastic_bearing_cage", "Plastic Bearing Cage", "Plastic Bearing Cage"),
                plasticMaterial("plastic_valve_body", "Plastic Valve Body", "Plastic Valve Body"),
                plasticMaterial("plastic_housing", "Plastic Housing", "Plastic Housing"),
                plasticMaterial("color_masterbatch", "Color Masterbatch", "Color Masterbatch"),
                plasticMaterial("impact_modifier", "Impact Modifier", "Impact Modifier"),
                plasticMaterial("reinforcement_additive", "Reinforcement Additive", "Reinforcement Additive"),
                plasticMaterial("flame_retardant_additive", "Flame Retardant Additive", "Flame Retardant Additive"),
                plasticMaterial("anti_aging_additive", "Anti-Aging Additive", "Anti-Aging Additive"),
                plasticMaterial("foaming_agent", "Foaming Agent", "Foaming Agent"),
                plasticMaterial("plastic_parison", "Plastic Parison", "Plastic Parison"),
                plasticMaterial("plastic_scrap", "Plastic Scrap", "Plastic Scrap"),

                rubberMaterial("masticated_rubber", "Masticated Rubber", "Masticated Rubber"),
                rubberMaterial("compounded_rubber", "Compounded Rubber", "Compounded Rubber"),
                rubberMaterial("final_mix_rubber", "Final-Mix Rubber", "Final-Mix Rubber"),
                rubberMaterial("carbon_black_n330", "N330 Carbon Black", "N330 Carbon Black"),
                rubberMaterial("carbon_black_n660", "N660 Carbon Black", "N660 Carbon Black"),
                rubberMaterial("rubber_process_oil", "Rubber Process Oil", "Rubber Process Oil"),
                rubberMaterial("vulcanizing_sulfur", "Vulcanizing Sulfur", "Vulcanizing Sulfur"),
                rubberMaterial("rubber_accelerator_mbt", "MBT Rubber Accelerator", "MBT Rubber Accelerator"),
                rubberMaterial("rubber_accelerator_cz", "CZ Rubber Accelerator", "CZ Rubber Accelerator"),
                rubberMaterial("rubber_accelerator_tmtd", "TMTD Rubber Accelerator", "TMTD Rubber Accelerator"),
                rubberMaterial("rubber_antioxidant_rd", "RD Rubber Antioxidant", "RD Rubber Antioxidant"),
                rubberMaterial("rubber_antioxidant_4010na", "4010NA Rubber Antioxidant", "4010NA Rubber Antioxidant"),
                rubberMaterial("rubber_zinc_oxide", "Rubber Zinc Oxide", "Rubber Zinc Oxide"),
                rubberMaterial("rubber_stearic_acid", "Rubber Stearic Acid", "Rubber Stearic Acid"),
                rubberMaterial("rubber_sheet", "Rubber Sheet", "Rubber Sheet"),
                rubberMaterial("rubberized_cord_fabric", "Rubberized Cord Fabric", "Rubberized Cord Fabric"),
                rubberMaterial("rubber_profile", "Rubber Profile", "Rubber Profile"),
                rubberMaterial("rubber_precured_blank", "Rubber Precured Blank", "Rubber Precured Blank"),
                rubberMaterial("vulcanized_rubber_seal", "Vulcanized Rubber Seal", "Vulcanized Rubber Seal"),
                rubberMaterial("vulcanized_rubber_sheet", "Vulcanized Rubber Sheet", "Vulcanized Rubber Sheet"),
                rubberMaterial("rubber_sole", "Rubber Sole", "Rubber Sole"),
                rubberMaterial("precision_rubber_part", "Precision Rubber Part", "Precision Rubber Part"),
                rubberMaterial("passenger_tire", "Passenger Tire", "Passenger Tire"),
                rubberMaterial("truck_tire", "Truck Tire", "Truck Tire"),
                rubberMaterial("offroad_tire", "Off-Road Tire", "Off-Road Tire"),
                rubberMaterial("hydraulic_hose_assembly", "Hydraulic Hose Assembly", "Hydraulic Hose Assembly"),
                rubberMaterial("pneumatic_hose_assembly", "Pneumatic Hose Assembly", "Pneumatic Hose Assembly"),
                rubberMaterial("water_hose_assembly", "Water Hose Assembly", "Water Hose Assembly"),
                rubberMaterial("rubber_test_coupon", "Rubber Test Coupon", "Rubber Test Coupon"),
                rubberMaterial("rubber_wear_report", "Rubber Wear Report", "Rubber Wear Report"),
                rubberMaterial("reclaimed_rubber", "Reclaimed Rubber", "Reclaimed Rubber"),
                rubberMaterial("waste_rubber", "Waste Rubber", "Waste Rubber"),

                airMaterial("air_filter_element", "Air Filter Element", "Air Filter Element"),
                airMaterial("desiccant_pellet", "Desiccant Pellet", "Desiccant Pellet"),
                airMaterial("pneumatic_lubricant", "Pneumatic Lubricant", "Pneumatic Lubricant"),
                airMaterial("compressed_air_joint", "Compressed Air Joint", "Compressed Air Joint"),
                airMaterial("pneumatic_quick_connector", "Pneumatic Quick Connector", "Pneumatic Quick Connector"),
                airMaterial("airflow_report", "Compressed Air Flow Report", "Compressed Air Flow Report"),
                airMaterial("dewpoint_report", "Compressed Air Dew-Point Report", "Compressed Air Dew-Point Report")
        );
    }

    public static List<IndustrialFluid> fluids() {
        return List.of(
                airFluid("pneumatic_filtered_air", "Filtered Air", "Filtered Air", 0x887EC4E8),
                airFluid("pneumatic_hot_compressed_air", "Hot Compressed Air", "Hot Compressed Air", 0x99F0A45A),
                airFluid("pneumatic_cooled_air", "Cooled Compressed Air", "Cooled Compressed Air", 0x8893D9F2),
                airFluid("pneumatic_dewatered_air", "Dewatered Compressed Air", "Dewatered Compressed Air", 0x8893E8EF),
                airFluid("pneumatic_refrigerated_dry_air", "Refrigerated Dry Air", "Dry Compressed Air", 0x88B6EEF8),
                airFluid("pneumatic_adsorption_dry_air", "High-Dry Compressed Air", "High-Dry Compressed Air", 0x88D5F6FF),
                airFluid("pneumatic_clean_air", "Clean Compressed Air", "Clean Compressed Air", 0x88E3F8FF),
                airFluid("pneumatic_service_air", "Conditioned Pneumatic Air", "Conditioned Pneumatic Air", 0x88D8F1B4),
                new IndustrialFluid("pneumatic_condensate", "Compressed Air Condensate", "Compressed Air Condensate",
                        "compressed_air", 15, 1000, 1, 100, "Low", 0xCC607C92)
        );
    }

    private static IndustrialProcessMachine plastic(String id, String enName, String zhName, int capacity, int energy, int time) {
        return new IndustrialProcessMachine(id, enName, zhName, IndustrialProcessModule.PLASTIC_PROCESSING,
                capacity, energy, time, 4_000, 4_000);
    }

    private static IndustrialProcessMachine rubber(String id, String enName, String zhName, int capacity, int energy, int time) {
        return new IndustrialProcessMachine(id, enName, zhName, IndustrialProcessModule.RUBBER_PROCESSING,
                capacity, energy, time, 4_000, 4_000);
    }

    private static IndustrialProcessMachine air(String id, String enName, String zhName, int capacity, int energy,
                                                int time, int inputCapacity, int outputCapacity) {
        return new IndustrialProcessMachine(id, enName, zhName, IndustrialProcessModule.COMPRESSED_AIR_SYSTEM,
                capacity, energy, time, inputCapacity, outputCapacity);
    }

    private static IndustrialProcessMaterial plasticMaterial(String id, String enName, String zhName) {
        return new IndustrialProcessMaterial(id, enName, zhName, IndustrialProcessModule.PLASTIC_PROCESSING);
    }

    private static IndustrialProcessMaterial rubberMaterial(String id, String enName, String zhName) {
        return new IndustrialProcessMaterial(id, enName, zhName, IndustrialProcessModule.RUBBER_PROCESSING);
    }

    private static IndustrialProcessMaterial airMaterial(String id, String enName, String zhName) {
        return new IndustrialProcessMaterial(id, enName, zhName, IndustrialProcessModule.COMPRESSED_AIR_SYSTEM);
    }

    private static IndustrialFluid airFluid(String id, String enName, String zhName, int color) {
        return new IndustrialFluid(id, enName, zhName, "compressed_air", 15, 8, 2, -194, "None", color);
    }
}
