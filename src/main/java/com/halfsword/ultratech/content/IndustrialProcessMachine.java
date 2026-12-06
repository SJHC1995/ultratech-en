package com.halfsword.ultratech.content;

import java.util.ArrayList;
import java.util.List;

public record IndustrialProcessMachine(
        String id,
        String enName,
        String zhName,
        IndustrialProcessModule module,
        int energyCapacity,
        int energyPerTick,
        int processTicks,
        int inputTankCapacity,
        int outputTankCapacity
) {
    public String containerKey() {
        return "container.ultratech." + id;
    }

    private static final List<IndustrialProcessMachine> BASE_MACHINES = List.of(
            primitive("primitive_mortar_workbench", "Primitive Mortar Workbench", "Primitive Mortar Workbench", 0, 0, 100, 2000, 0),
            primitive("primitive_kiln", "Primitive Kiln", "Primitive Kiln", 0, 0, 200, 0, 0),
            primitive("primitive_comminutor", "Primitive Comminutor", "Primitive Comminutor", 0, 0, 120, 0, 0),
            primitive("primitive_wooden_tank", "Primitive Wooden Tank", "Primitive Wooden Tank", 0, 0, 20, 2000, 2000),
            primitive("primitive_ceramic_tank", "Primitive Ceramic Tank", "Primitive Ceramic Tank", 1000, 4, 200, 8000, 8000),

            integration("industrial_contract_interface", "Industrial Contract Interface", "Industrial Contract Interface", 1_000_000, 4_000, 240, 16_000, 16_000),
            integration("botanic_metallurgical_infuser", "Botanic Metallurgical Infuser", "Botanic Metallurgical Infuser", 2_000_000, 8_000, 320, 16_000, 16_000),
            integration("hematic_polymer_infuser", "Hematic Polymer Infuser", "Hematic Polymer Infuser", 2_500_000, 10_000, 360, 16_000, 16_000),
            integration("draconic_mineralizer", "Draconic Mineralizer", "Draconic Mineralizer", 4_000_000, 16_000, 400, 16_000, 16_000),
            integration("controlled_draconic_converter", "Controlled Draconic Converter", "Controlled Draconic Converter", 12_000_000, 48_000, 480, 16_000, 16_000),
            integration("ritual_industrialization_array", "Ritual Industrialization Array", "Ritual Industrialization Array", 24_000_000, 96_000, 600, 32_000, 32_000),
            integration("hematic_rendering_tower", "Hematic Rendering Tower", "Hematic Rendering Tower", 24_000_000, 100_000, 600, 32_000, 32_000),
            integration("draconic_replication_furnace", "Draconic Replication Furnace", "Draconic Replication Furnace", 40_000_000, 160_000, 800, 32_000, 32_000),
            integration("ecological_simulator", "Ecological Simulator", "Ecological Simulator", 48_000_000, 200_000, 800, 32_000, 32_000),
            integration("avaritia_preform_foundry", "Terminal Preform Foundry", "Terminal Preform Foundry", 128_000_000, 600_000, 1_200, 64_000, 64_000),

            sorghum("sorghum_harvester", "Sorghum Harvester", "Sorghum Harvester", 4000, 12, 160, 0, 0),
            sorghum("sorghum_crusher", "Sorghum Crusher", "Sorghum Crusher", 3000, 10, 120, 0, 0),
            sorghum("starch_separator", "Starch Separator", "Starch Separator", 6000, 16, 160, 4000, 4000),
            sorghum("liquefaction_reactor", "Liquefaction Reactor", "Liquefaction Reactor", 8000, 22, 180, 4000, 4000),
            sorghum("saccharification_tank", "Saccharification Tank", "Saccharification Tank", 7000, 18, 180, 4000, 4000),
            sorghum("fermentation_tank", "Fermentation Tank", "Fermentation Tank", 7000, 14, 240, 4000, 4000),
            sorghum("molecular_sieve_dehydration_tower", "Molecular Sieve Dehydration Tower", "Molecular Sieve Dehydration Tower", 9000, 24, 180, 4000, 4000),
            sorghum("steam_explosion_machine", "Steam Explosion Machine", "Steam Explosion Machine", 10000, 28, 200, 4000, 4000),
            sorghum("alkali_treatment_tank", "Alkali Treatment Tank", "Alkali Treatment Tank", 8000, 20, 180, 4000, 4000),
            sorghum("bleaching_system", "Bleaching System", "Bleaching System", 8000, 20, 160, 4000, 4000),
            sorghum("pyrolysis_reactor", "Pyrolysis Reactor", "Pyrolysis Reactor", 12000, 36, 220, 0, 4000),
            sorghum("activation_furnace", "Activation Furnace", "Activation Furnace", 9000, 24, 180, 4000, 0),
            sorghum("ethylene_synthesis_tower", "Ethylene Synthesis Tower", "Ethylene Synthesis Tower", 12000, 34, 200, 4000, 4000),
            sorghum("polymerization_reactor", "Polymerization Reactor", "Polymerization Reactor", 14000, 38, 220, 4000, 4000),
            sorghum("ethylene_glycol_line", "Ethylene Glycol Production Line", "Ethylene Glycol Production Line", 14000, 38, 220, 4000, 4000),
            sorghum("synthetic_rubber_line", "Synthetic Rubber Line", "Synthetic Rubber Line", 14000, 38, 220, 4000, 4000),
            sorghum("esterification_reactor", "Esterification Reactor", "Esterification Reactor", 12000, 32, 200, 4000, 4000),
            sorghum("spinning_machine", "Spinning Machine", "Spinning Machine", 9000, 24, 160, 0, 0),
            sorghum("bioplastic_molder", "Bioplastic Molder", "Bioplastic Molder", 9000, 24, 160, 0, 0),

            rubber("latex_coagulation_vat", "Latex Coagulation Vat", "Latex Coagulation Vat", 0, 0, 180, 4000, 0),
            rubber("rubber_sheet_roller", "Rubber Sheet Roller", "Rubber Sheet Roller", 1200, 4, 120, 0, 0),
            rubber("rubber_smokehouse", "Rubber Smokehouse", "Rubber Smokehouse", 0, 0, 240, 0, 0),
            rubber("rubber_seed_oil_press", "Rubber Seed Oil Press", "Rubber Seed Oil Press", 4500, 14, 160, 0, 4000),
            rubber("rubber_vulcanization_tank", "Rubber Vulcanization Tank", "Rubber Vulcanization Tank", 9000, 26, 200, 4000, 0),
            rubber("rubber_compound_mixer", "Rubber Compound Mixer", "Rubber Compound Mixer", 11000, 30, 180, 2000, 0),

            oilPalm("oil_palm_plantation", "Oil Palm Plantation", "Oil Palm Plantation", 0, 0, 120000, 0, 0),
            oilPalm("palm_steaming_tank", "Palm Sterilizer Tank", "Palm Sterilizer Tank", 24000, 80, 200, 4000, 0),
            oilPalm("palm_thresher", "Palm Thresher", "Palm Thresher", 18000, 60, 160, 0, 0),
            oilPalm("palm_digester_tank", "Palm Digester Tank", "Palm Digester Tank", 28000, 100, 180, 0, 4000),
            oilPalm("palm_screw_press", "Palm Screw Press", "Palm Screw Press", 32000, 120, 240, 4000, 4000),
            oilPalm("palm_clarification_pool", "Palm Clarification Tank", "Palm Clarification Tank", 12000, 40, 150, 4000, 4000),
            oilPalm("palm_refining_tower", "Palm Refining Tower", "Palm Refining Tower", 48000, 150, 300, 4000, 4000),
            oilPalm("palm_fractionation_crystallizer", "Palm Fractionation Crystallizer", "Palm Fractionation Crystallizer", 24000, 80, 200, 4000, 4000),
            oilPalm("palm_kernel_press", "Palm Kernel Press", "Palm Kernel Press", 22000, 90, 200, 0, 4000),
            oilPalm("palm_kernel_refining_tower", "Palm Kernel Oil Refining Tower", "Palm Kernel Oil Refining Tower", 42000, 130, 250, 4000, 4000),
            oilPalm("palm_transesterification_reactor", "Palm Transesterification Reactor", "Palm Transesterification Reactor", 54000, 180, 300, 4000, 4000),
            oilPalm("palm_saponification_kettle", "Palm Saponification Kettle", "Palm Saponification Kettle", 18000, 60, 200, 4000, 4000),
            oilPalm("palm_biomass_power_furnace", "Palm Biomass Power Furnace", "Palm Biomass Power Furnace", 24000, 0, 600, 0, 0),
            oilPalm("palm_activation_kiln", "Palm Shell Activation Kiln", "Palm Shell Activation Kiln", 32000, 100, 300, 4000, 0),
            oilPalm("palm_feed_pelletizer", "Palm Feed Pelletizer", "Palm Feed Pelletizer", 10000, 40, 100, 0, 0),

            pine("pine_plantation", "Pine Plantation", "Pine Plantation", 0, 0, 192000, 0, 4000),
            pine("pine_resin_distiller", "Pine Resin Distiller", "Pine Resin Distiller", 48000, 120, 400, 4000, 4000),
            pine("rosin_refining_kettle", "Rosin Refining Kettle", "Rosin Refining Kettle", 32000, 80, 300, 4000, 0),
            pine("turpentine_rectifier", "Turpentine Rectifier", "Turpentine Rectifier", 40000, 100, 250, 4000, 4000),
            pine("pine_paper_digester", "Pine Paper Digester", "Pine Paper Digester", 60000, 150, 500, 4000, 4000),
            pine("pine_paper_former", "Pine Paper Former", "Pine Paper Former", 16000, 40, 150, 4000, 0),
            pine("pine_paint_mixing_kettle", "Pine Paint Mixing Kettle", "Pine Paint Mixing Kettle", 24000, 60, 200, 4000, 0),
            pine("pine_adhesive_reactor", "Pine Adhesive Reactor", "Pine Adhesive Reactor", 20000, 50, 180, 4000, 0),
            pine("terpene_synthesis_tower", "Terpene Synthesis Tower", "Terpene Synthesis Tower", 52000, 130, 350, 4000, 4000),
            pine("pine_woodwork_table", "Pine Woodwork Table", "Pine Woodwork Table", 8000, 20, 60, 0, 0),

            eucalyptus("eucalyptus_plantation", "Eucalyptus Plantation", "Eucalyptus Plantation", 0, 0, 96000, 0, 0),
            eucalyptus("eucalyptus_harvester", "Eucalyptus Harvester", "Eucalyptus Harvester", 24000, 60, 240, 0, 0),
            eucalyptus("eucalyptus_chipper", "Eucalyptus Chipper", "Eucalyptus Chipper", 20000, 50, 120, 0, 0),
            eucalyptus("eucalyptus_leaf_distillation_kettle", "Eucalyptus Leaf Distillation Kettle", "Eucalyptus Leaf Distillation Kettle", 40000, 100, 300, 4000, 4000),
            eucalyptus("eucalyptus_oil_rectifier", "Eucalyptus Oil Rectifier", "Eucalyptus Oil Rectifier", 32000, 80, 200, 4000, 4000),
            eucalyptus("eucalyptus_tannin_extraction_tank", "Eucalyptus Tannin Extraction Tank", "Eucalyptus Tannin Extraction Tank", 28000, 70, 250, 4000, 4000),
            eucalyptus("eucalyptus_tannin_dryer", "Eucalyptus Tannin Dryer", "Eucalyptus Tannin Dryer", 36000, 90, 200, 4000, 0),
            eucalyptus("eucalyptus_board_press", "Eucalyptus Board Press", "Eucalyptus Board Press", 48000, 120, 300, 0, 0),

            eucommia("eucommia_plantation", "Eucommia Plantation", "Eucommia Plantation", 0, 0, 240000, 0, 0),
            eucommia("eucommia_leaf_collector", "Eucommia Leaf Collector", "Eucommia Leaf Collector", 12000, 30, 160, 0, 0),
            eucommia("eucommia_extract_tank", "Eucommia Extract Tank", "Eucommia Extract Tank", 56000, 140, 500, 4000, 4000),
            eucommia("eucommia_precipitation_tank", "Eucommia Precipitation Tank", "Eucommia Precipitation Tank", 24000, 60, 200, 4000, 0),
            eucommia("eucommia_refiner", "Eucommia Refiner", "Eucommia Refiner", 48000, 120, 300, 0, 0),
            eucommia("eucommia_vulcanization_tank", "Eucommia Vulcanization Tank", "Eucommia Vulcanization Tank", 40000, 100, 250, 0, 0),

            lacquer("lacquer_tree_plantation", "Lacquer Tree Plantation", "Lacquer Tree Plantation", 0, 0, 288000, 0, 4000),
            lacquer("lacquer_filter", "Lacquer Filter", "Lacquer Filter", 12000, 30, 150, 4000, 4000),
            lacquer("lacquer_refining_kettle", "Lacquer Refining Kettle", "Lacquer Refining Kettle", 32000, 80, 250, 4000, 0),
            lacquer("lacquer_modifier_reactor", "Lacquer Modifier Reactor", "Lacquer Modifier Reactor", 40000, 100, 300, 0, 0),
            lacquer("lacquer_paint_mixer", "Lacquer Paint Mixer", "Lacquer Paint Mixer", 24000, 60, 200, 4000, 0),

            castor("castor_dehuller", "Castor Dehuller", "Castor Dehuller", 6000, 18, 150, 0, 0),
            castor("castor_oil_press", "Castor Oil Press", "Castor Oil Press", 7000, 22, 180, 0, 4000),
            castor("castor_hydrolysis_kettle", "Castor Hydrolysis Kettle", "Castor Hydrolysis Kettle", 11000, 32, 220, 4000, 4000),
            castor("castor_cracking_reactor", "Castor Cracking Reactor", "Castor Cracking Reactor", 14000, 42, 240, 4000, 0),
            castor("castor_polymerization_kettle", "Castor Polymerization Kettle", "Castor Polymerization Kettle", 15000, 46, 240, 4000, 0),
            castor("castor_isocyanate_synthesis_tower", "Castor Isocyanate Synthesis Tower", "Castor Isocyanate Synthesis Tower", 16000, 48, 260, 4000, 4000),
            castor("castor_esterification_reactor", "Castor Esterification Reactor", "Castor Esterification Reactor", 13000, 36, 220, 4000, 4000),

            sisal("sisal_decorticator", "Sisal Decorticator", "Sisal Decorticator", 1600, 6, 140, 0, 0),
            sisal("sisal_washing_trough", "Sisal Washing Trough", "Sisal Washing Trough", 0, 0, 140, 4000, 0),
            sisal("sisal_drying_kiln", "Sisal Drying Kiln", "Sisal Drying Kiln", 2500, 8, 180, 0, 0),
            sisal("sisal_carding_machine", "Sisal Carding Machine", "Sisal Carding Machine", 4000, 14, 150, 0, 0),
            sisal("sisal_spinning_machine", "Sisal Spinning Machine", "Sisal Spinning Machine", 7000, 22, 170, 0, 0),
            sisal("sisal_rope_maker", "Sisal Rope Maker", "Sisal Rope Maker", 7000, 22, 170, 0, 0),
            sisal("sisal_loom", "Sisal Loom", "Sisal Loom", 9000, 26, 190, 0, 0),
            sisal("sisal_wet_former", "Sisal Wet Former", "Sisal Wet Former", 10000, 30, 200, 4000, 0),

            jojoba("jojoba_dehuller", "Jojoba Dehuller", "Jojoba Dehuller", 9000, 26, 160, 0, 0),
            jojoba("jojoba_cold_press", "Jojoba Cold Press", "Jojoba Cold Press", 10000, 28, 180, 0, 4000),
            jojoba("jojoba_precision_filter", "Jojoba Precision Filter", "Jojoba Precision Filter", 12000, 34, 200, 4000, 4000),
            jojoba("jojoba_winterization_crystallizer", "Jojoba Winterization Crystallizer", "Jojoba Winterization Crystallizer", 13000, 38, 220, 4000, 0),
            jojoba("jojoba_blending_kettle", "Jojoba Blending Kettle", "Jojoba Blending Kettle", 15000, 44, 220, 4000, 4000),
            jojoba("jojoba_vacuum_deaerator", "Jojoba Vacuum Deaerator", "Jojoba Vacuum Deaerator", 16000, 46, 240, 4000, 4000),

            iron("iron_ore_crusher", "Iron Ore Crusher", "Iron Ore Crusher", 4200, 12, 120, 0, 0),
            iron("iron_screening_machine", "Iron Screening Machine", "Iron Screening Machine", 4200, 12, 120, 0, 0),
            iron("iron_sintering_furnace", "Iron Sintering Furnace", "Iron Sintering Furnace", 6500, 18, 180, 0, 0),
            iron("iron_coke_oven", "Iron Coke Oven", "Iron Coke Oven", 6000, 16, 220, 0, 4000),
            iron("iron_blast_furnace", "Iron Blast Furnace", "Iron Blast Furnace", 11000, 30, 260, 1000, 4000),
            iron("iron_basic_oxygen_converter", "Basic Oxygen Converter", "Basic Oxygen Converter", 12000, 34, 220, 1000, 0),
            iron("iron_electric_arc_furnace", "Electric Arc Furnace", "Electric Arc Furnace", 15000, 44, 220, 0, 0),
            iron("iron_continuous_caster", "Continuous Caster", "Continuous Caster", 10000, 28, 180, 0, 0),
            iron("iron_rolling_mill", "Steel Rolling Mill", "Steel Rolling Mill", 12000, 34, 180, 0, 0),
            iron("iron_alloy_furnace", "Alloy Steel Furnace", "Alloy Steel Furnace", 15000, 42, 220, 0, 0),
            iron("iron_quenching_tank", "Steel Quenching Tank", "Steel Quenching Tank", 9000, 24, 160, 4000, 0),

            copper("copper_ore_crusher", "Copper Ore Crusher", "Copper Ore Crusher", 4200, 12, 120, 0, 0),
            copper("copper_ball_mill", "Copper Ball Mill", "Copper Ball Mill", 5200, 16, 140, 0, 0),
            copper("copper_flotation_cell", "Copper Flotation Cell", "Copper Flotation Cell", 6500, 18, 180, 4000, 0),
            copper("copper_smelting_furnace", "Copper Smelting Furnace", "Copper Smelting Furnace", 9000, 26, 220, 0, 0),
            copper("copper_converting_furnace", "Copper Converting Furnace", "Copper Converting Furnace", 9000, 28, 200, 1000, 0),
            copper("copper_anode_furnace", "Copper Anode Furnace", "Copper Anode Furnace", 8000, 24, 180, 0, 0),
            copper("copper_electrolytic_cell", "Copper Electrolytic Cell", "Copper Electrolytic Cell", 120000, 300, 240, 4000, 0),
            copper("copper_wire_drawing_machine", "Copper Wire Drawing Machine", "Copper Wire Drawing Machine", 8000, 24, 160, 0, 0),
            copper("copper_rolling_mill", "Copper Rolling Mill", "Copper Rolling Mill", 8000, 24, 160, 0, 0),
            copper("copper_bronze_furnace", "Bronze Furnace", "Bronze Furnace", 7000, 20, 180, 0, 0),
            copper("copper_brass_furnace", "Brass Furnace", "Brass Furnace", 8000, 24, 180, 0, 0),

            aluminum("aluminum_bauxite_crusher", "Bauxite Crusher", "Bauxite Crusher", 9000, 26, 140, 0, 0),
            aluminum("aluminum_ball_mill", "Bauxite Ball Mill", "Bauxite Ball Mill", 10000, 30, 160, 0, 0),
            aluminum("aluminum_digestion_reactor", "Bayer Digestion Reactor", "Bayer Digestion Reactor", 14000, 40, 240, 4000, 4000),
            aluminum("aluminum_precipitation_tank", "Alumina Precipitation Tank", "Alumina Precipitation Tank", 12000, 34, 220, 4000, 0),
            aluminum("aluminum_rotary_kiln", "Alumina Rotary Kiln", "Alumina Rotary Kiln", 14000, 42, 240, 0, 0),
            aluminum("aluminum_molten_salt_cell", "Aluminum Molten Salt Cell", "Aluminum Molten Salt Cell", 20000, 64, 280, 2000, 0),
            aluminum("aluminum_ingot_caster", "Aluminum Ingot Caster", "Aluminum Ingot Caster", 12000, 36, 180, 0, 0),
            aluminum("aluminum_extrusion_press", "Aluminum Extrusion Press", "Aluminum Extrusion Press", 15000, 46, 200, 0, 0),
            aluminum("aluminum_alloy_furnace", "Aluminum Alloy Furnace", "Aluminum Alloy Furnace", 17000, 52, 220, 0, 0),

            chlorAlkali("chlor_alkali_salt_crusher", "Salt Crusher", "Salt Crusher", 5000, 14, 120, 0, 0),
            chlorAlkali("chlor_alkali_dissolution_tank", "Salt Dissolution Tank", "Salt Dissolution Tank", 6000, 10, 160, 4000, 4000),
            chlorAlkali("chlor_alkali_electrolytic_cell", "Chlor-Alkali Electrolytic Cell", "Chlor-Alkali Electrolytic Cell", 80000, 200, 220, 4000, 4000),
            chlorAlkali("chlor_alkali_hydrochloric_acid_tower", "Hydrochloric Acid Synthesis Tower", "Hydrochloric Acid Synthesis Tower", 9000, 28, 180, 4000, 4000),
            chlorAlkali("chlor_alkali_chlorination_reactor", "Chlorination Reactor", "Chlorination Reactor", 12000, 36, 220, 4000, 4000),

            electrochemistry("water_electrolyzer", "Water Electrolyzer", "Water Electrolyzer", 60000, 150, 200, 4000, 4000),
            electrochemistry("electroplating_tank", "Electroplating Tank", "Electroplating Tank", 40000, 100, 180, 4000, 0),
            electrochemistry("anodizing_tank", "Anodizing Tank", "Anodizing Tank", 32000, 80, 160, 4000, 0),
            electrochemistry("electrodialyzer", "Electrodialyzer", "Electrodialyzer", 48000, 120, 220, 4000, 4000),
            electrochemistry("organic_electrosynthesis_reactor", "Organic Electrosynthesis Reactor", "Organic Electrosynthesis Reactor", 60000, 150, 260, 4000, 4000),
            electrochemistry("plating_thickness_tester", "Plating Thickness Tester", "Plating Thickness Tester", 16000, 40, 100, 0, 0),

            silicon("silicon_quartz_crusher", "Quartz Crusher", "Quartz Crusher", 6500, 18, 120, 0, 0),
            silicon("silicon_sand_washer", "Sand Washer", "Sand Washer", 7000, 20, 160, 4000, 0),
            silicon("silicon_smelting_furnace", "Silicon Smelting Furnace", "Silicon Smelting Furnace", 12000, 38, 220, 0, 0),
            silicon("silicon_glass_melting_kiln", "Glass Melting Kiln", "Glass Melting Kiln", 10000, 30, 200, 0, 0),
            silicon("silicon_polysilicon_reactor", "Polysilicon Reactor", "Polysilicon Reactor", 15000, 46, 260, 2000, 0),
            silicon("silicon_crystal_furnace", "Monocrystal Furnace", "Monocrystal Furnace", 18000, 56, 280, 0, 0),
            silicon("silicon_slicing_machine", "Silicon Slicing Machine", "Silicon Slicing Machine", 14000, 40, 200, 0, 0),
            silicon("silicon_photovoltaic_assembly_line", "Photovoltaic Cell Assembly Line", "Photovoltaic Cell Assembly Line", 16000, 48, 240, 0, 0),

            precious("precious_anode_slime_collector", "Anode Slime Collector", "Anode Slime Collector", 8000, 22, 160, 0, 0),
            precious("precious_acid_leach_reactor", "Precious Metal Acid Leach Reactor", "Precious Metal Acid Leach Reactor", 12000, 34, 220, 4000, 4000),
            precious("precious_solvent_extraction_tower", "Solvent Extraction Tower", "Solvent Extraction Tower", 14000, 42, 240, 4000, 0),
            precious("precious_reduction_furnace", "Precious Metal Reduction Furnace", "Precious Metal Reduction Furnace", 13000, 38, 200, 0, 0),

            nonferrous("mineral_jaw_crusher", "Mineral Jaw Crusher", "Mineral Jaw Crusher", 6500, 18, 120, 0, 0),
            nonferrous("mineral_cone_crusher", "Mineral Cone Crusher", "Mineral Cone Crusher", 7600, 22, 130, 0, 0),
            nonferrous("mineral_ball_mill", "Mineral Ball Mill", "Mineral Ball Mill", 9000, 28, 160, 0, 0),
            nonferrous("mineral_jig", "Mineral Jig", "Mineral Jig", 7200, 20, 160, 4000, 0),
            nonferrous("mineral_shaking_table", "Shaking Table", "Shaking Table", 7200, 20, 160, 4000, 0),
            nonferrous("mineral_flotation_cell", "Mineral Flotation Cell", "Mineral Flotation Cell", 9000, 28, 180, 4000, 0),
            nonferrous("mineral_filter_press", "Mineral Filter Press", "Mineral Filter Press", 8000, 24, 120, 4000, 4000),
            nonferrous("mineral_drying_kiln", "Mineral Drying Kiln", "Mineral Drying Kiln", 8000, 24, 160, 0, 0),
            nonferrous("mineral_reverberatory_furnace", "Reverberatory Furnace", "Reverberatory Furnace", 12000, 36, 220, 0, 0),
            nonferrous("mineral_blast_furnace", "Mineral Blast Furnace", "Mineral Blast Furnace", 14000, 42, 240, 1000, 4000),
            nonferrous("mineral_converter", "Mineral Converter", "Mineral Converter", 13000, 40, 210, 1000, 0),
            nonferrous("mineral_electrolytic_cell", "Mineral Electrolytic Cell", "Mineral Electrolytic Cell", 112000, 280, 240, 4000, 0),
            nonferrous("zinc_leaching_tank", "Zinc Leaching Tank", "Zinc Leaching Tank", 11000, 34, 220, 4000, 4000),
            nonferrous("zinc_purification_tank", "Zinc Purification Tank", "Zinc Purification Tank", 11000, 34, 200, 4000, 0),
            nonferrous("magnesium_chlorination_reactor", "Magnesium Chlorination Reactor", "Magnesium Chlorination Reactor", 15000, 48, 240, 4000, 0),
            nonferrous("molten_salt_electrolytic_cell", "Molten Salt Electrolytic Cell", "Molten Salt Electrolytic Cell", 240000, 600, 280, 4000, 4000),

            refractory("mineral_magnetic_separator", "Mineral Magnetic Separator", "Mineral Magnetic Separator", 9000, 28, 170, 0, 0),
            refractory("titanium_chlorination_furnace", "Titanium Chlorination Furnace", "Titanium Chlorination Furnace", 17000, 54, 260, 4000, 4000),
            refractory("titanium_distillation_column", "Titanium Distillation Column", "Titanium Distillation Column", 15000, 46, 240, 4000, 4000),
            refractory("kroll_reduction_vessel", "Kroll Reduction Vessel", "Kroll Reduction Vessel", 18000, 58, 280, 4000, 0),
            refractory("vacuum_arc_remelting_furnace", "Vacuum Arc Remelting Furnace", "Vacuum Arc Remelting Furnace", 22000, 72, 300, 0, 0),
            refractory("tungsten_alkali_digestion_reactor", "Tungsten Alkali Digestion Reactor", "Tungsten Alkali Digestion Reactor", 16000, 50, 260, 4000, 4000),
            refractory("mineral_ion_exchange_column", "Mineral Ion Exchange Column", "Mineral Ion Exchange Column", 14000, 42, 230, 4000, 4000),
            refractory("hydrogen_reduction_furnace", "Hydrogen Reduction Furnace", "Hydrogen Reduction Furnace", 17000, 52, 260, 2000, 0),
            refractory("powder_metallurgy_press", "Powder Metallurgy Press", "Powder Metallurgy Press", 15000, 44, 220, 0, 0),
            refractory("zirconium_chlorination_furnace", "Zirconium Chlorination Furnace", "Zirconium Chlorination Furnace", 17000, 54, 260, 4000, 4000),

            rareEarth("rare_earth_decomposition_reactor", "Rare Earth Decomposition Reactor", "Rare Earth Decomposition Reactor", 18000, 56, 260, 4000, 4000),
            rareEarth("rare_earth_solvent_extraction_tower", "Rare Earth Solvent Extraction Tower", "Rare Earth Solvent Extraction Tower", 20000, 64, 280, 4000, 4000),
            rareEarth("rare_earth_ion_exchange_column", "Rare Earth Ion Exchange Column", "Rare Earth Ion Exchange Column", 18000, 56, 260, 4000, 4000),
            rareEarth("rare_earth_precipitation_kiln", "Rare Earth Precipitation Kiln", "Rare Earth Precipitation Kiln", 18000, 58, 260, 4000, 0),
            rareEarth("rare_earth_molten_salt_cell", "Rare Earth Molten Salt Cell", "Rare Earth Molten Salt Cell", 22000, 72, 300, 4000, 0),

            dispersed("dispersed_metal_leaching_tank", "Dispersed Metal Leaching Tank", "Dispersed Metal Leaching Tank", 15000, 46, 230, 4000, 4000),
            dispersed("dispersed_solvent_extraction_tower", "Dispersed Metal Solvent Extraction Tower", "Dispersed Metal Solvent Extraction Tower", 17000, 54, 250, 4000, 4000),
            dispersed("dispersed_reduction_furnace", "Dispersed Metal Reduction Furnace", "Dispersed Metal Reduction Furnace", 16000, 50, 230, 2000, 0),
            dispersed("chlorination_distillation_column", "Chlorination Distillation Column", "Chlorination Distillation Column", 17000, 54, 250, 4000, 4000),
            dispersed("vanadium_roasting_kiln", "Vanadium Roasting Kiln", "Vanadium Roasting Kiln", 16000, 50, 240, 0, 0),
            dispersed("fluoride_extraction_column", "Fluoride Extraction Column", "Fluoride Extraction Column", 18000, 58, 260, 4000, 4000),

            nonmetallic("nonmetallic_crusher", "Nonmetallic Mineral Crusher", "Nonmetallic Mineral Crusher", 6500, 18, 120, 0, 0),
            nonmetallic("nonmetallic_ball_mill", "Nonmetallic Mineral Ball Mill", "Nonmetallic Mineral Ball Mill", 7600, 22, 150, 0, 0),
            nonmetallic("nonmetallic_flotation_cell", "Nonmetallic Flotation Cell", "Nonmetallic Flotation Cell", 8500, 26, 170, 4000, 0),
            nonmetallic("nonmetallic_drying_kiln", "Nonmetallic Drying Kiln", "Nonmetallic Drying Kiln", 8000, 24, 160, 0, 0),
            nonmetallic("graphite_purification_reactor", "Graphite Purification Reactor", "Graphite Purification Reactor", 12000, 36, 220, 4000, 4000),
            nonmetallic("graphitization_furnace", "Graphitization Furnace", "Graphitization Furnace", 18000, 58, 280, 0, 0),
            nonmetallic("fluorite_dryer", "Fluorite Dryer", "Fluorite Dryer", 8000, 24, 150, 0, 0),
            nonmetallic("barite_gravity_table", "Barite Gravity Table", "Barite Gravity Table", 7200, 20, 160, 4000, 0),
            nonmetallic("magnesite_sintering_kiln", "Magnesite Sintering Kiln", "Magnesite Sintering Kiln", 14000, 42, 240, 0, 0),
            nonmetallic("kaolin_pulping_tank", "Kaolin Pulping Tank", "Kaolin Pulping Tank", 8000, 24, 170, 4000, 4000),
            nonmetallic("kaolin_hydrocyclone", "Kaolin Hydrocyclone", "Kaolin Hydrocyclone", 9000, 28, 180, 4000, 0),
            nonmetallic("kaolin_bleaching_separator", "Kaolin Bleaching Separator", "Kaolin Bleaching Separator", 11000, 34, 200, 4000, 0),
            nonmetallic("phosphate_acidulation_tank", "Phosphate Acidulation Tank", "Phosphate Acidulation Tank", 12000, 36, 220, 4000, 4000),
            nonmetallic("phosphorus_electric_furnace", "Phosphorus Electric Furnace", "Phosphorus Electric Furnace", 17000, 54, 260, 0, 0),

            petroleum("petroleum_drilling_platform", "Oil Drilling Platform", "Oil Drilling Platform", 14000, 40, 260, 0, 4000),
            petroleum("petroleum_oil_gas_separator", "Oil-Gas Separator", "Oil-Gas Separator", 10000, 28, 180, 4000, 4000),
            petroleum("petroleum_storage_tank", "Oil Storage Tank", "Oil Storage Tank", 6000, 8, 80, 8000, 8000),
            petroleum("petroleum_desalter", "Crude Oil Desalter", "Crude Oil Desalter", 11000, 30, 180, 4000, 4000),
            petroleum("petroleum_atmospheric_distillation_tower", "Atmospheric Distillation Tower", "Atmospheric Distillation Tower", 16000, 46, 260, 4000, 4000),
            petroleum("petroleum_vacuum_distillation_tower", "Vacuum Distillation Tower", "Vacuum Distillation Tower", 16000, 46, 240, 4000, 4000),
            petroleum("petroleum_catalytic_cracking_reactor", "Catalytic Cracking Reactor", "Catalytic Cracking Reactor", 18000, 54, 240, 4000, 4000),
            petroleum("petroleum_hydrocracking_reactor", "Hydrocracking Reactor", "Hydrocracking Reactor", 19000, 58, 260, 4000, 4000),
            petroleum("petroleum_delayed_coker", "Delayed Coker", "Delayed Coker", 17000, 50, 260, 4000, 4000),
            petroleum("petroleum_catalytic_reformer", "Catalytic Reformer", "Catalytic Reformer", 18000, 54, 240, 4000, 4000),
            petroleum("petroleum_hydrotreating_reactor", "Hydrotreating Reactor", "Hydrotreating Reactor", 17000, 50, 220, 4000, 4000),
            petroleum("petroleum_steam_cracker", "Steam Cracker", "Steam Cracker", 20000, 64, 280, 4000, 4000),
            petroleum("petroleum_polyethylene_kettle", "Polyethylene Polymerization Kettle", "Polyethylene Polymerization Kettle", 18000, 54, 240, 4000, 0),
            petroleum("petroleum_polypropylene_kettle", "Polypropylene Polymerization Kettle", "Polypropylene Polymerization Kettle", 18000, 54, 240, 4000, 0),
            petroleum("petroleum_ethylene_glycol_reactor", "Ethylene Glycol Reactor", "Ethylene Glycol Reactor", 18000, 54, 240, 4000, 4000),
            petroleum("petroleum_pvc_polymerization_kettle", "PVC Polymerization Kettle", "PVC Polymerization Kettle", 18000, 54, 240, 4000, 0),
            petroleum("petroleum_styrene_reactor", "Styrene Reactor", "Styrene Reactor", 19000, 58, 240, 4000, 4000),
            petroleum("petroleum_polyester_polycondensation_kettle", "Polyester Polycondensation Kettle", "Polyester Polycondensation Kettle", 19000, 58, 260, 0, 0),
            petroleum("petroleum_nylon_polymerization_kettle", "Nylon Polymerization Kettle", "Nylon Polymerization Kettle", 19000, 58, 260, 0, 0),

            nanomaterials("sol_gel_reactor", "Sol-Gel Reactor", "Sol-Gel Reactor", 48000, 120, 220, 8000, 8000),
            nanomaterials("coprecipitation_reactor", "Co-precipitation Reactor", "Co-precipitation Reactor", 42000, 100, 200, 8000, 8000),
            nanomaterials("hydrothermal_autoclave", "Hydrothermal Autoclave", "Hydrothermal Autoclave", 72000, 200, 260, 8000, 8000),
            nanomaterials("high_energy_ball_mill", "High-Energy Ball Mill", "High-Energy Ball Mill", 64000, 150, 240, 8000, 0),
            nanomaterials("nano_cvd_furnace", "Nano CVD Furnace", "Nano CVD Furnace", 128000, 400, 320, 8000, 8000),
            nanomaterials("electrospinning_machine", "Electrospinning Machine", "Electrospinning Machine", 72000, 180, 240, 8000, 0),
            nanomaterials("nano_plasma_reactor", "Nano Plasma Reactor", "Nano Plasma Reactor", 160000, 500, 320, 8000, 8000),
            nanomaterials("supercritical_dryer", "Supercritical Dryer", "Supercritical Dryer", 112000, 300, 300, 8000, 8000),
            nanomaterials("nano_classifier", "Nano Classifier", "Nano Classifier", 32000, 80, 180, 0, 0),
            nanomaterials("dialysis_purification_system", "Dialysis Purification System", "Dialysis Purification System", 28000, 60, 200, 8000, 8000),
            nanomaterials("nano_pelletizer", "Nano Pelletizer", "Nano Pelletizer", 42000, 100, 200, 0, 0),
            nanomaterials("nano_spray_coater", "Nano Spray Coater", "Nano Spray Coater", 48000, 120, 220, 8000, 0),

            cryogenic("air_filtration_compression_unit", "Air Filtration and Compression Unit", "Air Filtration and Compression Unit", 80000, 200, 240, 8000, 8000),
            cryogenic("hydrogen_purifier", "Hydrogen Purifier", "Hydrogen Purifier", 36000, 80, 200, 8000, 8000),
            cryogenic("helium_extraction_tower", "Helium Extraction Tower", "Helium Extraction Tower", 112000, 300, 320, 8000, 8000),
            cryogenic("air_fractionation_column", "Air Fractionation Column", "Air Fractionation Column", 220000, 500, 360, 16000, 16000),
            cryogenic("hydrogen_liquefier", "Hydrogen Liquefier", "Hydrogen Liquefier", 260000, 600, 380, 8000, 8000),
            cryogenic("helium_liquefier", "Helium Liquefier", "Helium Liquefier", 320000, 800, 420, 8000, 8000),
            cryogenic("cryogenic_storage_tank", "Cryogenic Insulated Storage Tank", "Cryogenic Insulated Storage Tank", 40000, 12, 40, 100000, 100000),
            cryogenic("cryogenic_distribution_manifold", "Cryogenic Distribution Manifold", "Cryogenic Distribution Manifold", 16000, 20, 40, 16000, 16000),
            cryogenic("dilution_refrigerator", "Dilution Refrigerator", "Dilution Refrigerator", 120000, 200, 300, 16000, 8000),
            cryogenic("superconductivity_test_platform", "Superconductivity Test Platform", "Superconductivity Test Platform", 72000, 160, 240, 8000, 0),
            cryogenic("cryostat_array", "Cryostat Array", "Cryostat Array", 96000, 220, 260, 16000, 16000),

            optics("optical_glass_melting_furnace", "Optical Glass Melting Furnace", "Optical Glass Melting Furnace", 240000, 600, 360, 8000, 16000),
            optics("glass_annealing_furnace", "Glass Annealing Furnace", "Glass Annealing Furnace", 64000, 150, 260, 0, 0),
            optics("optical_glass_cutter", "Optical Glass Cutter", "Optical Glass Cutter", 48000, 120, 200, 0, 0),
            optics("optical_grinding_machine", "Optical Grinding Machine", "Optical Grinding Machine", 64000, 150, 220, 4000, 0),
            optics("optical_lapping_machine", "Optical Lapping Machine", "Optical Lapping Machine", 76000, 180, 260, 4000, 0),
            optics("optical_polishing_machine", "Optical Polishing Machine", "Optical Polishing Machine", 84000, 200, 280, 4000, 0),
            optics("optical_centering_edging_machine", "Optical Centering and Edging Machine", "Optical Centering and Edging Machine", 56000, 130, 200, 0, 0),
            optics("vacuum_coating_machine", "Vacuum Coating Machine", "Vacuum Coating Machine", 144000, 350, 320, 8000, 0),
            optics("ion_beam_assisted_coater", "Ion Beam Assisted Coater", "Ion Beam Assisted Coater", 160000, 400, 340, 8000, 0),
            optics("fiber_preform_fabrication_station", "Fiber Preform Fabrication Station", "Fiber Preform Fabrication Station", 120000, 300, 300, 8000, 0),
            optics("optical_fiber_drawing_tower", "Optical Fiber Drawing Tower", "Optical Fiber Drawing Tower", 220000, 500, 360, 8000, 0),
            optics("fiber_coating_curing_machine", "Fiber Coating and Curing Machine", "Fiber Coating and Curing Machine", 48000, 120, 220, 4000, 0),
            optics("laser_crystal_growth_furnace", "Laser Crystal Growth Furnace", "Laser Crystal Growth Furnace", 200000, 500, 360, 8000, 0),
            optics("laser_crystal_processing_system", "Laser Crystal Processing System", "Laser Crystal Processing System", 84000, 200, 300, 4000, 0),

            precision("cnc_milling_machine", "CNC Milling Machine", "CNC Milling Machine", 36000, 140, 220, 0, 0),
            precision("edm_machine", "Electrical Discharge Machine", "Electrical Discharge Machine", 42000, 170, 260, 4000, 0),
            precision("laser_cutting_machine", "Laser Cutting Machine", "Laser Cutting Machine", 44000, 180, 220, 0, 0),
            precision("vacuum_heat_treatment_furnace", "Vacuum Heat Treatment Furnace", "Vacuum Heat Treatment Furnace", 52000, 210, 280, 0, 0),
            precision("deep_hole_drilling_machine", "Deep-Hole Drilling Machine", "Deep-Hole Drilling Machine", 50000, 205, 260, 0, 0),
            precision("five_axis_machining_center", "Five-Axis Machining Center", "Five-Axis Machining Center", 62000, 260, 320, 0, 0),
            precision("electrolytic_polishing_machine", "Electrolytic Polishing Machine", "Electrolytic Polishing Machine", 56000, 230, 260, 4000, 0),
            precision("waterjet_cutting_machine", "Waterjet Cutting Machine", "Waterjet Cutting Machine", 68000, 280, 300, 4000, 0),
            precision("ultra_precision_lathe", "Ultra-Precision Lathe", "Ultra-Precision Lathe", 72000, 300, 340, 0, 0),
            precision("monocrystal_growth_furnace", "Monocrystal Growth Furnace", "Monocrystal Growth Furnace", 60000, 240, 360, 0, 0),
            precision("wafer_slicing_machine", "Wafer Slicing Machine", "Wafer Slicing Machine", 52000, 210, 260, 4000, 0),
            precision("wafer_lapping_machine", "Wafer Lapping Machine", "Wafer Lapping Machine", 56000, 230, 280, 4000, 0),
            precision("cmp_machine", "Chemical Mechanical Polishing Machine", "Chemical Mechanical Polishing Machine", 62000, 260, 300, 4000, 0),
            precision("photolithography_stepper", "Photolithography Stepper", "Photolithography Stepper", 76000, 340, 360, 4000, 0),
            precision("plasma_etcher", "Plasma Etcher", "Plasma Etcher", 72000, 320, 320, 4000, 0),
            precision("cvd_furnace", "Chemical Vapor Deposition Furnace", "Chemical Vapor Deposition Furnace", 86000, 380, 360, 4000, 0),
            precision("pvd_system", "Physical Vapor Deposition System", "Physical Vapor Deposition System", 86000, 390, 360, 0, 0),
            precision("ion_implanter", "Ion Implanter", "Ion Implanter", 90000, 420, 380, 0, 0),
            precision("wafer_annealing_furnace", "Wafer Annealing Furnace", "Wafer Annealing Furnace", 96000, 440, 340, 0, 0),
            precision("wafer_probe_station", "Wafer Probe Station", "Wafer Probe Station", 88000, 360, 260, 0, 0),
            precision("wafer_dicing_saw", "Wafer Dicing Saw", "Wafer Dicing Saw", 92000, 390, 300, 0, 0),
            precision("chip_packaging_machine", "Chip Packaging Machine", "Chip Packaging Machine", 110000, 480, 360, 0, 0),
            precision("mbe_growth_system", "Molecular Beam Epitaxy Growth System", "Molecular Beam Epitaxy Growth System", 78000, 320, 400, 0, 0),
            precision("electron_beam_lithography_machine", "Electron Beam Lithography Machine", "Electron Beam Lithography Machine", 90000, 420, 420, 4000, 0),
            precision("nanoimprint_machine", "Nanoimprint Machine", "Nanoimprint Machine", 94000, 430, 340, 0, 0),
            precision("ald_furnace", "Atomic Layer Deposition Furnace", "Atomic Layer Deposition Furnace", 98000, 460, 380, 4000, 0),
            precision("nanoparticle_synthesis_reactor", "Nanoparticle Synthesis Reactor", "Nanoparticle Synthesis Reactor", 104000, 500, 380, 4000, 0),
            precision("transparent_conductive_film_deposition_system", "Transparent Conductive Film Deposition System", "Transparent Conductive Film Deposition System", 108000, 520, 380, 0, 0),
            precision("laser_direct_write_lithography_machine", "Laser Direct-Write Lithography Machine", "Laser Direct-Write Lithography Machine", 120000, 600, 420, 4000, 0),
            precision("multiphoton_polymerization_3d_printer", "Multiphoton Polymerization 3D Printer", "Multiphoton Polymerization 3D Printer", 140000, 720, 460, 4000, 0),
            precision("superconducting_film_deposition_system", "Superconducting Film Deposition System", "Superconducting Film Deposition System", 150000, 760, 420, 0, 0),
            precision("quantum_dot_synthesis_reactor", "Quantum Dot Synthesis Reactor", "Quantum Dot Synthesis Reactor", 150000, 760, 420, 4000, 4000),
            precision("topological_insulator_preparation_system", "Topological Insulator Preparation System", "Topological Insulator Preparation System", 160000, 840, 460, 0, 0),
            precision("two_dimensional_material_cvd_furnace", "Two-Dimensional Material CVD Furnace", "Two-Dimensional Material CVD Furnace", 180000, 960, 500, 4000, 0),
            precision("squid_fabrication_line", "SQUID Fabrication Line", "SQUID Fabrication Line", 200000, 1100, 540, 0, 0),
            precision("molecular_assembler", "Molecular Assembler", "Molecular Assembler", 110000, 520, 420, 0, 0),
            precision("self_assembly_nano_reactor", "Self-Assembly Nano Reactor", "Self-Assembly Nano Reactor", 120000, 580, 420, 4000, 0),
            precision("plasma_catalytic_reactor", "Plasma Catalytic Reactor", "Plasma Catalytic Reactor", 126000, 620, 420, 4000, 4000),
            precision("directed_energy_workbench", "Directed Energy Workbench", "Directed Energy Workbench", 140000, 700, 440, 0, 0),
            precision("stress_field_forming_machine", "Stress Field Forming Machine", "Stress Field Forming Machine", 150000, 760, 440, 0, 0),
            precision("quantum_beam_etcher", "Quantum Beam Etcher", "Quantum Beam Etcher", 180000, 960, 500, 4000, 0),
            precision("topological_matter_synthesis_furnace", "Topological Matter Synthesis Furnace", "Topological Matter Synthesis Furnace", 200000, 1120, 540, 0, 0),
            precision("subspace_forge", "Subspace Forge", "Subspace Forge", 220000, 1280, 560, 4000, 0),
            precision("time_crystal_growth_furnace", "Time Crystal Growth Furnace", "Time Crystal Growth Furnace", 240000, 1420, 600, 0, 0),
            precision("dark_matter_purification_tower", "Dark Matter Purification Tower", "Dark Matter Purification Tower", 260000, 1600, 640, 4000, 0),

            standard("cold_header", "Cold Header", "Cold Header", 24000, 100, 180, 0, 0),
            standard("threading_machine", "Threading Machine", "Threading Machine", 28000, 120, 200, 0, 0),
            standard("gear_hobbing_machine", "Gear Hobbing Machine", "Gear Hobbing Machine", 32000, 150, 220, 0, 0),
            standard("gear_grinding_machine", "Gear Grinding Machine", "Gear Grinding Machine", 40000, 200, 260, 0, 0),
            standard("bearing_grinder", "Bearing Grinder", "Bearing Grinder", 36000, 180, 240, 0, 0),
            standard("bearing_assembler", "Bearing Assembler", "Bearing Assembler", 18000, 80, 160, 0, 0),
            standard("seal_vulcanizer", "Seal Vulcanizer", "Seal Vulcanizer", 24000, 100, 200, 0, 0),
            standard("precision_lathe", "Precision Lathe", "Precision Lathe", 36000, 160, 240, 0, 0),
            standard("precision_grinder", "Precision Grinder", "Precision Grinder", 40000, 180, 260, 0, 0),
            standard("standard_parts_inspection_station", "Standard Parts Inspection Station", "Standard Parts Inspection Station", 16000, 60, 140, 0, 0),
            standard("parts_washer", "Parts Washer", "Parts Washer", 18000, 70, 160, 4000, 0),
            standard("parts_packaging_machine", "Parts Packaging Machine", "Parts Packaging Machine", 12000, 30, 120, 0, 0),

            microwave("magnetron", "Magnetron", "Magnetron", 48000, 200, 240, 0, 0),
            microwave("klystron", "Klystron", "Klystron", 80000, 400, 320, 0, 0),
            microwave("traveling_wave_tube", "Traveling Wave Tube", "Traveling Wave Tube", 42000, 150, 220, 0, 0),
            microwave("waveguide_fabricator", "Waveguide Fabricator", "Waveguide Fabricator", 12000, 0, 140, 0, 0),
            microwave("microwave_coaxial_line_fabricator", "Microwave Coaxial Line Fabricator", "Microwave Coaxial Line Fabricator", 12000, 0, 140, 0, 0),
            microwave("microwave_sintering_furnace", "Microwave Sintering Furnace", "Microwave Sintering Furnace", 120000, 500, 360, 0, 0),
            microwave("microwave_dryer", "Microwave Dryer", "Microwave Dryer", 48000, 200, 220, 4000, 0),
            microwave("microwave_plasma_generator", "Microwave Plasma Generator", "Microwave Plasma Generator", 72000, 300, 280, 4000, 4000),
            microwave("microwave_assisted_extractor", "Microwave-Assisted Extractor", "Microwave-Assisted Extractor", 44000, 180, 240, 4000, 4000),
            microwave("microwave_radar_station", "Microwave Radar Station", "Microwave Radar Station", 72000, 300, 300, 0, 0),
            microwave("microwave_communication_station", "Microwave Communication Station", "Microwave Communication Station", 42000, 150, 220, 0, 0),

            quantum("quantum_mbe_system", "Quantum MBE System", "Quantum MBE System", 160000, 500, 420, 4000, 0),
            quantum("quantum_two_dimensional_cvd_furnace", "Quantum 2D Material CVD Furnace", "Quantum 2D Material CVD Furnace", 128000, 400, 360, 4000, 0),
            quantum("quantum_electron_beam_lithography_system", "Quantum Electron Beam Lithography System", "Quantum Electron Beam Lithography System", 192000, 600, 420, 0, 0),
            quantum("quantum_dot_self_assembly_reactor", "Quantum Dot Self-Assembly Reactor", "Quantum Dot Self-Assembly Reactor", 96000, 300, 300, 4000, 4000),
            quantum("josephson_junction_fabrication_system", "Josephson Junction Fabrication System", "Josephson Junction Fabrication System", 144000, 450, 360, 0, 0),
            quantum("topological_quantum_material_synthesis_furnace", "Topological Quantum Material Synthesis Furnace", "Topological Quantum Material Synthesis Furnace", 160000, 500, 380, 0, 0),
            quantum("quantum_dot_laser_packager", "Quantum Dot Laser Packager", "Quantum Dot Laser Packager", 112000, 350, 320, 0, 0),
            quantum("superconducting_qubit_fabrication_station", "Superconducting Qubit Fabrication Station", "Superconducting Qubit Fabrication Station", 192000, 600, 420, 0, 0),
            quantum("quantum_sensor_packager", "Quantum Sensor Packager", "Quantum Sensor Packager", 112000, 350, 320, 0, 0),
            quantum("quantum_communication_module_assembler", "Quantum Communication Module Assembler", "Quantum Communication Module Assembler", 128000, 400, 340, 0, 0),
            quantum("quantum_memory_fabrication_system", "Quantum Memory Fabrication System", "Quantum Memory Fabrication System", 144000, 450, 360, 0, 0),
            quantum("quantum_processor_assembly_table", "Quantum Processor Assembly Table", "Quantum Processor Assembly Table", 256000, 800, 480, 0, 0)
    );

    public static final List<IndustrialProcessMachine> MACHINES = mergeMachines();

    private static List<IndustrialProcessMachine> mergeMachines() {
        List<IndustrialProcessMachine> machines = new ArrayList<>(BASE_MACHINES);
        machines.addAll(MidgameIndustryContent.machines());
        machines.addAll(InfrastructureIndustryContent.machines());
        machines.addAll(MaterialProcessingContent.machines());
        return List.copyOf(machines);
    }

    public static IndustrialProcessMachine byId(String id) {
        return MACHINES.stream()
                .filter(machine -> machine.id().equals(id))
                .findFirst()
                .orElse(MACHINES.get(0));
    }

    private static IndustrialProcessMachine primitive(String id, String enName, String zhName, int energyCapacity,
                                                      int energyPerTick, int processTicks, int inputTankCapacity,
                                                      int outputTankCapacity) {
        return new IndustrialProcessMachine(id, enName, zhName, IndustrialProcessModule.PRIMITIVE,
                energyCapacity, energyPerTick, processTicks, inputTankCapacity, outputTankCapacity);
    }

    private static IndustrialProcessMachine sorghum(String id, String enName, String zhName, int energyCapacity,
                                                    int energyPerTick, int processTicks, int inputTankCapacity,
                                                    int outputTankCapacity) {
        return new IndustrialProcessMachine(id, enName, zhName, IndustrialProcessModule.SORGHUM_BIOPLASTIC,
                energyCapacity, energyPerTick, processTicks, inputTankCapacity, outputTankCapacity);
    }

    private static IndustrialProcessMachine rubber(String id, String enName, String zhName, int energyCapacity,
                                                   int energyPerTick, int processTicks, int inputTankCapacity,
                                                   int outputTankCapacity) {
        return new IndustrialProcessMachine(id, enName, zhName, IndustrialProcessModule.RUBBER_TREE,
                energyCapacity, energyPerTick, processTicks, inputTankCapacity, outputTankCapacity);
    }

    private static IndustrialProcessMachine oilPalm(String id, String enName, String zhName, int energyCapacity,
                                                    int energyPerTick, int processTicks, int inputTankCapacity,
                                                    int outputTankCapacity) {
        return new IndustrialProcessMachine(id, enName, zhName, IndustrialProcessModule.OIL_PALM,
                energyCapacity, energyPerTick, processTicks, inputTankCapacity, outputTankCapacity);
    }

    private static IndustrialProcessMachine pine(String id, String enName, String zhName, int energyCapacity,
                                                 int energyPerTick, int processTicks, int inputTankCapacity,
                                                 int outputTankCapacity) {
        return new IndustrialProcessMachine(id, enName, zhName, IndustrialProcessModule.PINE_TREE,
                energyCapacity, energyPerTick, processTicks, inputTankCapacity, outputTankCapacity);
    }

    private static IndustrialProcessMachine eucalyptus(String id, String enName, String zhName, int energyCapacity,
                                                       int energyPerTick, int processTicks, int inputTankCapacity,
                                                       int outputTankCapacity) {
        return new IndustrialProcessMachine(id, enName, zhName, IndustrialProcessModule.EUCALYPTUS_TREE,
                energyCapacity, energyPerTick, processTicks, inputTankCapacity, outputTankCapacity);
    }

    private static IndustrialProcessMachine eucommia(String id, String enName, String zhName, int energyCapacity,
                                                      int energyPerTick, int processTicks, int inputTankCapacity,
                                                      int outputTankCapacity) {
        return new IndustrialProcessMachine(id, enName, zhName, IndustrialProcessModule.EUCOMMIA_TREE,
                energyCapacity, energyPerTick, processTicks, inputTankCapacity, outputTankCapacity);
    }

    private static IndustrialProcessMachine lacquer(String id, String enName, String zhName, int energyCapacity,
                                                    int energyPerTick, int processTicks, int inputTankCapacity,
                                                    int outputTankCapacity) {
        return new IndustrialProcessMachine(id, enName, zhName, IndustrialProcessModule.LACQUER_TREE,
                energyCapacity, energyPerTick, processTicks, inputTankCapacity, outputTankCapacity);
    }

    private static IndustrialProcessMachine castor(String id, String enName, String zhName, int energyCapacity,
                                                   int energyPerTick, int processTicks, int inputTankCapacity,
                                                   int outputTankCapacity) {
        return new IndustrialProcessMachine(id, enName, zhName, IndustrialProcessModule.CASTOR,
                energyCapacity, energyPerTick, processTicks, inputTankCapacity, outputTankCapacity);
    }

    private static IndustrialProcessMachine sisal(String id, String enName, String zhName, int energyCapacity,
                                                  int energyPerTick, int processTicks, int inputTankCapacity,
                                                  int outputTankCapacity) {
        return new IndustrialProcessMachine(id, enName, zhName, IndustrialProcessModule.SISAL,
                energyCapacity, energyPerTick, processTicks, inputTankCapacity, outputTankCapacity);
    }

    private static IndustrialProcessMachine jojoba(String id, String enName, String zhName, int energyCapacity,
                                                   int energyPerTick, int processTicks, int inputTankCapacity,
                                                   int outputTankCapacity) {
        return new IndustrialProcessMachine(id, enName, zhName, IndustrialProcessModule.JOJOBA,
                energyCapacity, energyPerTick, processTicks, inputTankCapacity, outputTankCapacity);
    }

    private static IndustrialProcessMachine iron(String id, String enName, String zhName, int energyCapacity,
                                                 int energyPerTick, int processTicks, int inputTankCapacity,
                                                 int outputTankCapacity) {
        return new IndustrialProcessMachine(id, enName, zhName, IndustrialProcessModule.IRON_METALLURGY,
                energyCapacity, energyPerTick, processTicks, inputTankCapacity, outputTankCapacity);
    }

    private static IndustrialProcessMachine copper(String id, String enName, String zhName, int energyCapacity,
                                                   int energyPerTick, int processTicks, int inputTankCapacity,
                                                   int outputTankCapacity) {
        return new IndustrialProcessMachine(id, enName, zhName, IndustrialProcessModule.COPPER_METALLURGY,
                energyCapacity, energyPerTick, processTicks, inputTankCapacity, outputTankCapacity);
    }

    private static IndustrialProcessMachine aluminum(String id, String enName, String zhName, int energyCapacity,
                                                     int energyPerTick, int processTicks, int inputTankCapacity,
                                                     int outputTankCapacity) {
        return new IndustrialProcessMachine(id, enName, zhName, IndustrialProcessModule.ALUMINUM_METALLURGY,
                energyCapacity, energyPerTick, processTicks, inputTankCapacity, outputTankCapacity);
    }

    private static IndustrialProcessMachine chlorAlkali(String id, String enName, String zhName, int energyCapacity,
                                                        int energyPerTick, int processTicks, int inputTankCapacity,
                                                        int outputTankCapacity) {
        return new IndustrialProcessMachine(id, enName, zhName, IndustrialProcessModule.CHLOR_ALKALI,
                energyCapacity, energyPerTick, processTicks, inputTankCapacity, outputTankCapacity);
    }

    private static IndustrialProcessMachine electrochemistry(String id, String enName, String zhName, int energyCapacity,
                                                              int energyPerTick, int processTicks, int inputTankCapacity,
                                                              int outputTankCapacity) {
        return new IndustrialProcessMachine(id, enName, zhName, IndustrialProcessModule.ELECTROCHEMISTRY,
                energyCapacity, energyPerTick, processTicks, inputTankCapacity, outputTankCapacity);
    }

    private static IndustrialProcessMachine nanomaterials(String id, String enName, String zhName, int energyCapacity,
                                                           int energyPerTick, int processTicks, int inputTankCapacity,
                                                           int outputTankCapacity) {
        return new IndustrialProcessMachine(id, enName, zhName, IndustrialProcessModule.NANOMATERIALS,
                energyCapacity, energyPerTick, processTicks, inputTankCapacity, outputTankCapacity);
    }

    private static IndustrialProcessMachine cryogenic(String id, String enName, String zhName, int energyCapacity,
                                                       int energyPerTick, int processTicks, int inputTankCapacity,
                                                       int outputTankCapacity) {
        return new IndustrialProcessMachine(id, enName, zhName, IndustrialProcessModule.CRYOGENIC_ENGINEERING,
                energyCapacity, energyPerTick, processTicks, inputTankCapacity, outputTankCapacity);
    }

    private static IndustrialProcessMachine optics(String id, String enName, String zhName, int energyCapacity,
                                                    int energyPerTick, int processTicks, int inputTankCapacity,
                                                    int outputTankCapacity) {
        return new IndustrialProcessMachine(id, enName, zhName, IndustrialProcessModule.OPTICS,
                energyCapacity, energyPerTick, processTicks, inputTankCapacity, outputTankCapacity);
    }

    private static IndustrialProcessMachine standard(String id, String enName, String zhName, int energyCapacity,
                                                      int energyPerTick, int processTicks, int inputTankCapacity,
                                                      int outputTankCapacity) {
        return new IndustrialProcessMachine(id, enName, zhName, IndustrialProcessModule.STANDARD_INDUSTRY,
                energyCapacity, energyPerTick, processTicks, inputTankCapacity, outputTankCapacity);
    }

    private static IndustrialProcessMachine microwave(String id, String enName, String zhName, int energyCapacity,
                                                       int energyPerTick, int processTicks, int inputTankCapacity,
                                                       int outputTankCapacity) {
        return new IndustrialProcessMachine(id, enName, zhName, IndustrialProcessModule.MICROWAVE,
                energyCapacity, energyPerTick, processTicks, inputTankCapacity, outputTankCapacity);
    }

    private static IndustrialProcessMachine quantum(String id, String enName, String zhName, int energyCapacity,
                                                     int energyPerTick, int processTicks, int inputTankCapacity,
                                                     int outputTankCapacity) {
        return new IndustrialProcessMachine(id, enName, zhName, IndustrialProcessModule.QUANTUM_INDUSTRY,
                energyCapacity, energyPerTick, processTicks, inputTankCapacity, outputTankCapacity);
    }

    private static IndustrialProcessMachine silicon(String id, String enName, String zhName, int energyCapacity,
                                                    int energyPerTick, int processTicks, int inputTankCapacity,
                                                    int outputTankCapacity) {
        return new IndustrialProcessMachine(id, enName, zhName, IndustrialProcessModule.SILICON_INDUSTRY,
                energyCapacity, energyPerTick, processTicks, inputTankCapacity, outputTankCapacity);
    }

    private static IndustrialProcessMachine precious(String id, String enName, String zhName, int energyCapacity,
                                                     int energyPerTick, int processTicks, int inputTankCapacity,
                                                     int outputTankCapacity) {
        return new IndustrialProcessMachine(id, enName, zhName, IndustrialProcessModule.PRECIOUS_METAL,
                energyCapacity, energyPerTick, processTicks, inputTankCapacity, outputTankCapacity);
    }

    private static IndustrialProcessMachine nonferrous(String id, String enName, String zhName, int energyCapacity,
                                                       int energyPerTick, int processTicks, int inputTankCapacity,
                                                       int outputTankCapacity) {
        return new IndustrialProcessMachine(id, enName, zhName, IndustrialProcessModule.NONFERROUS_METALLURGY,
                energyCapacity, energyPerTick, processTicks, inputTankCapacity, outputTankCapacity);
    }

    private static IndustrialProcessMachine refractory(String id, String enName, String zhName, int energyCapacity,
                                                       int energyPerTick, int processTicks, int inputTankCapacity,
                                                       int outputTankCapacity) {
        return new IndustrialProcessMachine(id, enName, zhName, IndustrialProcessModule.REFRACTORY_METALLURGY,
                energyCapacity, energyPerTick, processTicks, inputTankCapacity, outputTankCapacity);
    }

    private static IndustrialProcessMachine rareEarth(String id, String enName, String zhName, int energyCapacity,
                                                      int energyPerTick, int processTicks, int inputTankCapacity,
                                                      int outputTankCapacity) {
        return new IndustrialProcessMachine(id, enName, zhName, IndustrialProcessModule.RARE_EARTH_METALLURGY,
                energyCapacity, energyPerTick, processTicks, inputTankCapacity, outputTankCapacity);
    }

    private static IndustrialProcessMachine dispersed(String id, String enName, String zhName, int energyCapacity,
                                                      int energyPerTick, int processTicks, int inputTankCapacity,
                                                      int outputTankCapacity) {
        return new IndustrialProcessMachine(id, enName, zhName, IndustrialProcessModule.DISPERSED_METAL_RECOVERY,
                energyCapacity, energyPerTick, processTicks, inputTankCapacity, outputTankCapacity);
    }

    private static IndustrialProcessMachine nonmetallic(String id, String enName, String zhName, int energyCapacity,
                                                        int energyPerTick, int processTicks, int inputTankCapacity,
                                                        int outputTankCapacity) {
        return new IndustrialProcessMachine(id, enName, zhName, IndustrialProcessModule.NONMETALLIC_MINERALS,
                energyCapacity, energyPerTick, processTicks, inputTankCapacity, outputTankCapacity);
    }

    private static IndustrialProcessMachine precision(String id, String enName, String zhName, int energyCapacity,
                                                      int energyPerTick, int processTicks, int inputTankCapacity,
                                                      int outputTankCapacity) {
        return new IndustrialProcessMachine(id, enName, zhName, IndustrialProcessModule.PRECISION_MANUFACTURING,
                energyCapacity, energyPerTick, processTicks, inputTankCapacity, outputTankCapacity);
    }

    private static IndustrialProcessMachine petroleum(String id, String enName, String zhName, int energyCapacity,
                                                      int energyPerTick, int processTicks, int inputTankCapacity,
                                                      int outputTankCapacity) {
        return new IndustrialProcessMachine(id, enName, zhName, IndustrialProcessModule.PETROLEUM,
                energyCapacity, energyPerTick, processTicks, inputTankCapacity, outputTankCapacity);
    }

    private static IndustrialProcessMachine integration(String id, String enName, String zhName, int energyCapacity,
                                                        int energyPerTick, int processTicks, int inputTankCapacity,
                                                        int outputTankCapacity) {
        return new IndustrialProcessMachine(id, enName, zhName, IndustrialProcessModule.INTEGRATION_FABRIC,
                energyCapacity, energyPerTick, processTicks, inputTankCapacity, outputTankCapacity);
    }
}
