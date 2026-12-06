package com.halfsword.ultratech.content;

import java.util.ArrayList;
import java.util.List;

public record IndustrialProcessMaterial(
        String id,
        String enName,
        String zhName,
        IndustrialProcessModule module
) {
    private static final List<IndustrialProcessMaterial> BASE_MATERIALS = List.of(
            primitive("mixed_mortar_ball", "Mixed Mortar Ball", "Mixed Mortar Ball"),
            primitive("loess", "Loess", "Loess"),
            primitive("imperfection", "Impurity Residue", "Impurity Residue"),
            primitive("plant_ash", "Plant Ash", "Plant Ash"),
            primitive("briquette", "Briquette", "Briquette"),
            primitive("simple_calcium_oxide", "Quicklime", "Quicklime"),
            primitive("simple_calcium_hydroxide", "Slaked Lime", "Slaked Lime"),
            primitive("simple_brick_embryo", "Unfired Brick", "Unfired Brick"),
            primitive("condensed_brick", "Condensed Brick", "Condensed Brick"),
            primitive("furnace_brick", "Furnace Brick", "Furnace Brick"),
            primitive("unfired_clay_bowl", "Unfired Clay Bowl", "Unfired Clay Bowl"),
            primitive("ceramic_bowl", "Ceramic Bowl", "Ceramic Bowl"),
            primitive("mixed_mortar_hard_ceramic_pot_embryo", "Unfired Mortar Ceramic Pot", "Unfired Mortar Ceramic Pot"),
            primitive("mixed_mortar_hard_ceramic_pot", "Mortar Ceramic Pot", "Mortar Ceramic Pot"),
            primitive("mold_clay_ingot", "Clay Ingot Mold", "Clay Ingot Mold"),
            primitive("mold_hardened_clay_ingot", "Hardened Clay Ingot Mold", "Hardened Clay Ingot Mold"),
            primitive("powder_cassiterite", "Cassiterite Powder", "Cassiterite Powder"),
            primitive("powder_malachite", "Malachite Powder", "Malachite Powder"),
            primitive("powder_galena", "Galena Powder", "Galena Powder"),
            primitive("ingot_rough_bronze", "Rough Bronze Ingot", "Rough Bronze Ingot"),

            sorghum("sorghum_grain", "Sorghum Grain", "Sorghum Grain"),
            sorghum("sorghum_stalk", "Sorghum Stalk", "Sorghum Stalk"),
            sorghum("crushed_sorghum_stalk", "Crushed Sorghum Stalk", "Crushed Sorghum Stalk"),
            sorghum("bran", "Sorghum Bran", "Sorghum Bran"),
            sorghum("gelatinized_starch", "Gelatinized Starch", "Gelatinized Starch"),
            sorghum("enzyme", "Industrial Enzyme", "Industrial Enzyme"),
            sorghum("yeast", "Yeast Culture", "Yeast Culture"),
            sorghum("exploded_stalk", "Steam-Exploded Stalk", "Steam-Exploded Stalk"),
            sorghum("cellulose_slurry", "Cellulose Slurry", "Cellulose Slurry"),
            sorghum("high_purity_cellulose", "High-Purity Cellulose", "High-Purity Cellulose"),
            sorghum("lignin", "Lignin", "Lignin"),
            sorghum("biochar", "Biochar", "Biochar"),
            sorghum("activated_carbon", "Activated Carbon", "Activated Carbon"),
            sorghum("cellulose_acetate", "Cellulose Acetate", "Cellulose Acetate"),
            sorghum("bioplastic_pellet", "Bioplastic Pellet", "Bioplastic Pellet"),
            sorghum("bioplastic_part", "Bioplastic Industrial Part", "Bioplastic Industrial Part"),
            sorghum("polyethylene_pellet", "Polyethylene Pellet", "Polyethylene Pellet"),
            sorghum("synthetic_rubber", "Synthetic Rubber", "Synthetic Rubber"),
            sorghum("antifreeze", "Antifreeze", "Antifreeze"),
            sorghum("catalyst", "Polymer Catalyst", "Polymer Catalyst"),
            sorghum("oxidizer", "Oxidizer", "Oxidizer"),
            sorghum("polymer_additive", "Polymer Additive", "Polymer Additive"),
            biochemistry("biomass_pulp", "Biomass Pulp", "Biomass Pulp"),

            rubber("rubber_log_slice", "Rubber Tree Bark Slice", "Rubber Tree Bark Slice"),
            rubber("latex_cup", "Latex Cup", "Latex Cup"),
            rubber("coagulated_latex_sheet", "Coagulated Latex Sheet", "Coagulated Latex Sheet"),
            rubber("pressed_latex_sheet", "Pressed Latex Sheet", "Pressed Latex Sheet"),
            rubber("smoked_rubber_sheet", "Smoked Rubber Sheet", "Smoked Rubber Sheet"),
            rubber("hand_kneaded_rubber", "Hand-Kneaded Rubber", "Hand-Kneaded Rubber"),
            rubber("rough_rubber_ring", "Rough Rubber Ring", "Rough Rubber Ring"),
            rubber("industrial_rubber", "Industrial Rubber", "Industrial Rubber"),
            rubber("rubber_seal", "Rubber Seal", "Rubber Seal"),
            rubber("rubber_tire_blank", "Rubber Tire Blank", "Rubber Tire Blank"),
            rubber("rubber_conveyor_belt", "Rubber Conveyor Belt", "Rubber Conveyor Belt"),
            rubber("rubber_seed", "Rubber Seed", "Rubber Seed"),
            rubber("rubber_wood", "Rubber Wood", "Rubber Wood"),

            oilPalm("oil_palm_fresh_fruit_bunch", "Oil Palm Fresh Fruit Bunch", "Oil Palm Fresh Fruit Bunch"),
            oilPalm("sterilized_palm_fruit_bunch", "Sterilized Palm Fruit Bunch", "Sterilized Palm Fruit Bunch"),
            oilPalm("palm_fruit", "Palm Fruit", "Palm Fruit"),
            oilPalm("empty_palm_bunch", "Empty Palm Bunch", "Empty Palm Bunch"),
            oilPalm("palm_kernel", "Palm Kernel", "Palm Kernel"),
            oilPalm("palm_sludge", "Palm Sludge", "Palm Sludge"),
            oilPalm("palm_stearin", "Palm Stearin", "Palm Stearin"),
            oilPalm("palm_olein", "Palm Olein", "Palm Olein"),
            oilPalm("palm_fatty_acid_salt", "Palm Fatty Acid Salt", "Palm Fatty Acid Salt"),
            oilPalm("palm_biodiesel", "Palm Biodiesel", "Palm Biodiesel"),
            oilPalm("industrial_grease", "Industrial Grease", "Industrial Grease"),
            oilPalm("soap_bar", "Soap Bar", "Soap Bar"),
            oilPalm("palm_glycerol", "Palm Glycerol", "Palm Glycerol"),

            pine("pine_sapling", "Pine Sapling", "Pine Sapling"),
            pine("pine_log", "Pine Log", "Pine Log"),
            pine("pine_wood_chip", "Pine Wood Chip", "Pine Wood Chip"),
            pine("pine_plank", "Pine Plank", "Pine Plank"),
            pine("pine_beam", "Pine Beam", "Pine Beam"),
            pine("pine_charcoal", "Pine Charcoal", "Pine Charcoal"),
            pine("refined_rosin", "Refined Rosin", "Refined Rosin"),
            pine("pine_paper", "Pine Paper", "Pine Paper"),
            pine("pine_paint", "Pine Paint", "Pine Paint"),
            pine("pine_adhesive", "Pine Adhesive", "Pine Adhesive"),
            pine("terpene_catalyst", "Terpene Catalyst", "Terpene Catalyst"),

            eucalyptus("eucalyptus_sapling", "Eucalyptus Sapling", "Eucalyptus Sapling"),
            eucalyptus("eucalyptus_log", "Eucalyptus Log", "Eucalyptus Log"),
            eucalyptus("eucalyptus_branch_leaf", "Eucalyptus Branches and Leaves", "Eucalyptus Branches and Leaves"),
            eucalyptus("eucalyptus_chip", "Eucalyptus Wood Chip", "Eucalyptus Wood Chip"),
            eucalyptus("eucalyptus_bark", "Eucalyptus Bark", "Eucalyptus Bark"),
            eucalyptus("tannin_powder", "Tannin Powder", "Tannin Powder"),
            eucalyptus("eucalyptus_board", "Eucalyptus Engineered Board", "Eucalyptus Engineered Board"),

            eucommia("eucommia_sapling", "Eucommia Sapling", "Eucommia Sapling"),
            eucommia("eucommia_bark", "Eucommia Bark", "Eucommia Bark"),
            eucommia("eucommia_leaf", "Eucommia Leaf", "Eucommia Leaf"),
            eucommia("crude_eucommia_rubber", "Crude Eucommia Rubber", "Crude Eucommia Rubber"),
            eucommia("refined_eucommia_rubber", "Refined Eucommia Rubber", "Refined Eucommia Rubber"),
            eucommia("eucommia_rubber_product", "Eucommia Rubber Product", "Eucommia Rubber Product"),

            lacquer("lacquer_tree_sapling", "Lacquer Tree Sapling", "Lacquer Tree Sapling"),
            lacquer("refined_lacquer", "Refined Lacquer", "Refined Lacquer"),
            lacquer("lacquer_additive", "Lacquer Additive", "Lacquer Additive"),
            lacquer("modified_lacquer_resin", "Modified Lacquer Resin", "Modified Lacquer Resin"),
            lacquer("industrial_lacquer_paint", "Industrial Lacquer Paint", "Industrial Lacquer Paint"),

            castor("castor_capsule", "Castor Capsule", "Castor Capsule"),
            castor("hulled_castor_seed", "Hulled Castor Seed", "Hulled Castor Seed"),
            castor("castor_husk", "Castor Husk", "Castor Husk"),
            castor("castor_meal", "Castor Meal", "Castor Meal"),
            castor("castor_oil_acid", "Castor Oil Acid", "Castor Oil Acid"),
            castor("castor_glycerol", "Castor Glycerol", "Castor Glycerol"),
            castor("castor_esterification_reagent", "Castor Esterification Reagent", "Castor Esterification Reagent"),
            castor("sebacic_acid", "Sebacic Acid", "Sebacic Acid"),
            castor("heptaldehyde", "Heptaldehyde", "Heptaldehyde"),
            castor("nylon_11_pellet", "Nylon 11 Pellet", "Nylon 11 Pellet"),
            castor("polyurethane_prepolymer", "Polyurethane Prepolymer", "Polyurethane Prepolymer"),
            castor("bio_lubricant_base", "Bio Lubricant Base", "Bio Lubricant Base"),

            sisal("sisal_leaf", "Sisal Leaf", "Sisal Leaf"),
            sisal("scraped_sisal_fiber", "Scraped Sisal Fiber", "Scraped Sisal Fiber"),
            sisal("washed_sisal_fiber", "Washed Sisal Fiber", "Washed Sisal Fiber"),
            sisal("dried_sisal_fiber", "Dried Sisal Fiber", "Dried Sisal Fiber"),
            sisal("carded_sisal_sliver", "Carded Sisal Sliver", "Carded Sisal Sliver"),
            sisal("sisal_yarn", "Sisal Yarn", "Sisal Yarn"),
            sisal("sisal_rope", "Sisal Rope", "Sisal Rope"),
            sisal("industrial_sisal_cloth", "Industrial Sisal Cloth", "Industrial Sisal Cloth"),
            sisal("insulation_paper", "Insulation Paper", "Insulation Paper"),
            sisal("filter_paper", "Filter Paper", "Filter Paper"),
            sisal("polishing_wheel", "Polishing Wheel", "Polishing Wheel"),
            sisal("sisal_residue", "Sisal Residue", "Sisal Residue"),
            sisal("short_sisal_fiber", "Short Sisal Fiber", "Short Sisal Fiber"),

            jojoba("jojoba_seed", "Jojoba Seed", "Jojoba Seed"),
            jojoba("hulled_jojoba_seed", "Hulled Jojoba Seed", "Hulled Jojoba Seed"),
            jojoba("jojoba_husk", "Jojoba Husk", "Jojoba Husk"),
            jojoba("filtered_jojoba_oil", "Filtered Jojoba Oil", "Filtered Jojoba Oil"),
            jojoba("winterized_jojoba_wax_ester", "Winterized Jojoba Wax Ester", "Winterized Jojoba Wax Ester"),
            jojoba("precision_lubricant", "Precision Lubricant", "Precision Lubricant"),
            jojoba("aviation_hydraulic_oil", "Aviation Hydraulic Oil", "Aviation Hydraulic Oil"),
            jojoba("premium_rust_preventive", "Premium Rust Preventive", "Premium Rust Preventive"),
            jojoba("wax_ester_residue", "Wax Ester Residue", "Wax Ester Residue"),
            jojoba("antioxidant_additive", "Antioxidant Additive", "Antioxidant Additive"),
            jojoba("extreme_pressure_additive", "Extreme-Pressure Additive", "Extreme-Pressure Additive"),

            iron("crushed_iron_ore", "Crushed Iron Ore", "Crushed Iron Ore"),
            iron("screened_iron_concentrate", "Screened Iron Concentrate", "Screened Iron Concentrate"),
            iron("iron_sinter", "Iron Sinter", "Iron Sinter"),
            iron("coke", "Coke", "Coke"),
            iron("pig_iron", "Pig Iron", "Pig Iron"),
            iron("converter_steel", "Converter Steel", "Converter Steel"),
            iron("electric_furnace_steel", "Electric Furnace Steel", "Electric Furnace Steel"),
            iron("steel_billet", "Steel Billet", "Steel Billet"),
            iron("rolled_steel_stock", "Rolled Steel Stock", "Rolled Steel Stock"),
            iron("alloy_steel", "Alloy Steel", "Alloy Steel"),
            iron("hardened_steel", "Hardened Steel", "Hardened Steel"),
            iron("blast_furnace_slag", "Blast Furnace Slag", "Blast Furnace Slag"),
            iron("steelmaking_slag", "Steelmaking Slag", "Steelmaking Slag"),

            copper("crushed_copper_ore", "Crushed Copper Ore", "Crushed Copper Ore"),
            copper("milled_copper_ore", "Milled Copper Ore", "Milled Copper Ore"),
            copper("copper_concentrate", "Copper Concentrate", "Copper Concentrate"),
            copper("copper_matte", "Copper Matte", "Copper Matte"),
            copper("blister_copper", "Blister Copper", "Blister Copper"),
            copper("copper_anode", "Copper Anode", "Copper Anode"),
            copper("cathode_copper", "Cathode Copper", "Cathode Copper"),
            copper("copper_wire_rod", "Copper Wire Rod", "Copper Wire Rod"),
            copper("rolled_copper_plate", "Rolled Copper Plate", "Rolled Copper Plate"),
            copper("bronze_charge", "Bronze Charge", "Bronze Charge"),
            copper("brass_charge", "Brass Charge", "Brass Charge"),
            copper("copper_anode_slime", "Copper Anode Slime", "Copper Anode Slime"),

            aluminum("crushed_bauxite", "Crushed Bauxite", "Crushed Bauxite"),
            aluminum("milled_bauxite", "Milled Bauxite", "Milled Bauxite"),
            aluminum("sodium_aluminate_liquor", "Sodium Aluminate Liquor", "Sodium Aluminate Liquor"),
            aluminum("aluminum_hydroxide_precipitate", "Aluminum Hydroxide Precipitate", "Aluminum Hydroxide Precipitate"),
            aluminum("alumina", "Alumina", "Alumina"),
            aluminum("cryolite_flux", "Cryolite Flux", "Cryolite Flux"),
            aluminum("molten_aluminum_charge", "Molten Aluminum Charge", "Molten Aluminum Charge"),
            aluminum("aluminum_ingot_cast", "Aluminum Ingot Cast", "Aluminum Ingot Cast"),
            aluminum("aluminum_profile", "Aluminum Profile", "Aluminum Profile"),
            aluminum("aluminum_alloy", "Aluminum Alloy", "Aluminum Alloy"),
            aluminum("red_mud", "Red Mud", "Red Mud"),

            chlorAlkali("rock_salt_chunk", "Rock Salt Chunk", "Rock Salt Chunk"),
            chlorAlkali("crushed_salt", "Crushed Salt", "Crushed Salt"),
            chlorAlkali("pvc_resin", "PVC Resin", "PVC Resin"),
            chlorAlkali("bleaching_chloride", "Bleaching Chloride", "Bleaching Chloride"),

            electrochemistry("electrochemical_catalyst", "Electrochemical Catalyst", "Electrochemical Catalyst"),
            electrochemistry("copper_plated_component", "Copper-Plated Component", "Copper-Plated Component"),
            electrochemistry("nickel_plated_component", "Nickel-Plated Component", "Nickel-Plated Component"),
            electrochemistry("chromium_plated_component", "Chromium-Plated Component", "Chromium-Plated Component"),
            electrochemistry("zinc_plated_component", "Zinc-Plated Component", "Zinc-Plated Component"),
            electrochemistry("gold_plated_component", "Gold-Plated Component", "Gold-Plated Component"),
            electrochemistry("silver_plated_component", "Silver-Plated Component", "Silver-Plated Component"),
            electrochemistry("platinum_plated_component", "Platinum-Plated Component", "Platinum-Plated Component"),
            electrochemistry("anodized_aluminum_natural", "Natural Anodized Aluminum Component", "Natural Anodized Aluminum Component"),
            electrochemistry("anodized_aluminum_red", "Red Anodized Aluminum Component", "Red Anodized Aluminum Component"),
            electrochemistry("anodized_aluminum_blue", "Blue Anodized Aluminum Component", "Blue Anodized Aluminum Component"),
            electrochemistry("anodized_aluminum_gold", "Gold Anodized Aluminum Component", "Gold Anodized Aluminum Component"),
            electrochemistry("anodized_aluminum_green", "Green Anodized Aluminum Component", "Green Anodized Aluminum Component"),
            electrochemistry("anodized_aluminum_purple", "Purple Anodized Aluminum Component", "Purple Anodized Aluminum Component"),
            electrochemistry("anodized_aluminum_black", "Black Anodized Aluminum Component", "Black Anodized Aluminum Component"),
            electrochemistry("plating_quality_report", "Plating Quality Report", "Plating Quality Report"),

            nanomaterials("metal_salt_precursor", "Metal Salt Precursor", "Metal Salt Precursor"),
            nanomaterials("precipitation_agent", "Precipitation Agent", "Precipitation Agent"),
            nanomaterials("nano_crystal_feedstock", "Nano Crystal Feedstock", "Nano Crystal Feedstock"),
            nanomaterials("grinding_media", "Cryogenic Grinding Media", "Cryogenic Grinding Media"),
            nanomaterials("carbon_catalyst_substrate", "Carbon Catalyst Substrate", "Carbon Catalyst Substrate"),
            nanomaterials("polymer_spinning_polymer", "Electrospinning Polymer", "Electrospinning Polymer"),
            nanomaterials("nano_oxide_mixture", "Nano Oxide Mixture", "Nano Oxide Mixture"),
            nanomaterials("nano_particle_concentrate", "Nano Particle Concentrate", "Nano Particle Concentrate"),
            nanomaterials("nano_silica_powder", "Nano Silica Powder", "Nano Silica Powder"),
            nanomaterials("nano_titania_powder", "Nano Titania Powder", "Nano Titania Powder"),
            nanomaterials("nano_alumina_powder", "Nano Alumina Powder", "Nano Alumina Powder"),
            nanomaterials("nano_zirconia_powder", "Nano Zirconia Powder", "Nano Zirconia Powder"),
            nanomaterials("nano_iron_powder", "Nano Iron Powder", "Nano Iron Powder"),
            nanomaterials("nano_nickel_powder", "Nano Nickel Powder", "Nano Nickel Powder"),
            nanomaterials("nano_silver_powder", "Nano Silver Powder", "Nano Silver Powder"),
            nanomaterials("nano_gold_powder", "Nano Gold Powder", "Nano Gold Powder"),
            nanomaterials("carbon_nanotube_powder", "Carbon Nanotube Powder", "Carbon Nanotube Powder"),
            nanomaterials("carbon_nanotube_film", "Carbon Nanotube Film", "Carbon Nanotube Film"),
            nanomaterials("graphene_oxide", "Graphene Oxide", "Graphene Oxide"),
            nanomaterials("graphene_powder", "Graphene Powder", "Graphene Powder"),
            nanomaterials("graphene_film", "Graphene Film", "Graphene Film"),
            nanomaterials("nanofiber_mat", "Nanofiber Mat", "Nanofiber Mat"),
            nanomaterials("carbon_nanofiber_mat", "Carbon Nanofiber Mat", "Carbon Nanofiber Mat"),
            nanomaterials("silica_aerogel", "Silica Aerogel", "Silica Aerogel"),
            nanomaterials("carbon_aerogel", "Carbon Aerogel", "Carbon Aerogel"),
            nanomaterials("metal_oxide_aerogel", "Metal Oxide Aerogel", "Metal Oxide Aerogel"),
            nanomaterials("cadmium_selenide_quantum_dots", "Cadmium Selenide Quantum Dots", "Cadmium Selenide Quantum Dots"),
            nanomaterials("indium_phosphide_quantum_dots", "Indium Phosphide Quantum Dots", "Indium Phosphide Quantum Dots"),
            nanomaterials("perovskite_quantum_dots", "Perovskite Quantum Dots", "Perovskite Quantum Dots"),
            nanomaterials("nano_pellet_target", "Nano Pellet Target", "Nano Pellet Target"),

            cryogenic("air_filter_cartridge", "Air Filter Cartridge", "Air Filter Cartridge"),
            cryogenic("high_purity_hydrogen_cartridge", "High-Purity Hydrogen Cartridge", "High-Purity Hydrogen Cartridge"),
            cryogenic("helium_feedstock_cartridge", "Helium Feedstock Cartridge", "Helium Feedstock Cartridge"),
            cryogenic("crude_helium_cartridge", "Crude Helium Cartridge", "Crude Helium Cartridge"),
            cryogenic("helium_tail_gas_cartridge", "Helium Tail Gas Cartridge", "Helium Tail Gas Cartridge"),
            cryogenic("cryogenic_insulation_panel", "Cryogenic Insulation Panel", "Cryogenic Insulation Panel"),
            cryogenic("cryogenic_flow_meter", "Cryogenic Flow Meter", "Cryogenic Flow Meter"),
            cryogenic("liquid_nitrogen_tank", "Liquid Nitrogen Tank", "Liquid Nitrogen Tank"),
            cryogenic("liquid_oxygen_tank", "Liquid Oxygen Tank", "Liquid Oxygen Tank"),
            cryogenic("liquid_argon_tank", "Liquid Argon Tank", "Liquid Argon Tank"),
            cryogenic("liquid_hydrogen_tank", "Liquid Hydrogen Tank", "Liquid Hydrogen Tank"),
            cryogenic("liquid_helium_tank", "Liquid Helium Tank", "Liquid Helium Tank"),
            cryogenic("millikelvin_environment_module", "Millikelvin Environment Module", "Millikelvin Environment Module"),
            cryogenic("superconductivity_quality_report", "Superconductivity Quality Report", "Superconductivity Quality Report"),

            optics("optical_glass_batch", "Optical Glass Batch", "Optical Glass Batch"),
            optics("optical_glass_ingot", "Optical Glass Ingot", "Optical Glass Ingot"),
            optics("formed_optical_glass_blank", "Formed Optical Glass Blank", "Formed Optical Glass Blank"),
            optics("annealed_optical_glass_blank", "Annealed Optical Glass Blank", "Annealed Optical Glass Blank"),
            optics("rough_optical_blank", "Rough-Ground Optical Blank", "Rough-Ground Optical Blank"),
            optics("lapped_optical_blank", "Fine-Lapped Optical Blank", "Fine-Lapped Optical Blank"),
            optics("polished_optical_blank", "Polished Optical Blank", "Polished Optical Blank"),
            optics("optical_lens", "Optical Lens", "Optical Lens"),
            optics("optical_prism", "Optical Prism", "Optical Prism"),
            optics("optical_window", "Optical Window", "Optical Window"),
            optics("optical_mirror", "Optical Mirror", "Optical Mirror"),
            optics("beam_splitter", "Beam Splitter", "Beam Splitter"),
            optics("optical_filter", "Optical Filter", "Optical Filter"),
            optics("optical_coating_target", "Optical Coating Target", "Optical Coating Target"),
            optics("ar_coated_optics", "AR-Coated Optics", "AR-Coated Optics"),
            optics("hr_coated_optics", "HR-Coated Optics", "HR-Coated Optics"),
            optics("ion_assisted_optics", "Ion-Assisted Coated Optics", "Ion-Assisted Coated Optics"),
            optics("high_purity_quartz_tube", "High-Purity Quartz Tube", "High-Purity Quartz Tube"),
            optics("rare_earth_optical_dopant", "Rare-Earth Optical Dopant", "Rare-Earth Optical Dopant"),
            optics("fiber_preform", "Optical Fiber Preform", "Optical Fiber Preform"),
            optics("bare_optical_fiber", "Bare Optical Fiber", "Bare Optical Fiber"),
            optics("coated_optical_fiber", "Coated Optical Fiber", "Coated Optical Fiber"),
            optics("optical_cable", "Optical Cable", "Optical Cable"),
            optics("laser_crystal_charge", "Laser Crystal Charge", "Laser Crystal Charge"),
            optics("laser_crystal_rod", "Laser Crystal Rod", "Laser Crystal Rod"),
            optics("laser_crystal", "Laser Crystal", "Laser Crystal"),
            optics("optical_adhesive", "Optical Adhesive", "Optical Adhesive"),
            optics("cerium_polishing_powder", "Cerium Polishing Powder", "Cerium Polishing Powder"),

            silicon("crushed_quartz_sand", "Crushed Quartz Sand", "Crushed Quartz Sand"),
            silicon("washed_quartz_sand", "Washed Quartz Sand", "Washed Quartz Sand"),
            silicon("industrial_silicon", "Industrial Silicon", "Industrial Silicon"),
            silicon("glass_batch", "Glass Batch", "Glass Batch"),
            silicon("industrial_glass", "Industrial Glass", "Industrial Glass"),
            silicon("polysilicon", "Polysilicon", "Polysilicon"),
            silicon("monocrystal_silicon_ingot", "Monocrystal Silicon Ingot", "Monocrystal Silicon Boule"),
            silicon("silicon_wafer_blank", "Silicon Wafer Blank", "Silicon Wafer Blank"),
            silicon("photovoltaic_cell", "Photovoltaic Cell", "Photovoltaic Cell"),

            precious("acid_leached_anode_slime", "Acid-Leached Anode Slime", "Acid-Leached Anode Slime"),
            precious("precious_metal_solution", "Precious Metal Solution", "Precious Metal Solution"),
            precious("gold_salt", "Gold Salt", "Gold Salt"),
            precious("silver_salt", "Silver Salt", "Silver Salt"),
            precious("platinum_salt", "Platinum Salt", "Platinum Salt"),
            precious("palladium_salt", "Palladium Salt", "Palladium Salt"),
            precious("refined_gold", "Refined Gold", "Refined Gold"),
            precious("refined_silver", "Refined Silver", "Refined Silver"),
            precious("refined_platinum", "Refined Platinum", "Refined Platinum"),
            precious("refined_palladium", "Refined Palladium", "Refined Palladium"),

            nonferrous("crushed_lead_ore", "Crushed Lead Ore", "Crushed Lead Ore"),
            nonferrous("lead_concentrate", "Lead Concentrate", "Lead Concentrate"),
            nonferrous("lead_sinter", "Lead Sinter", "Lead Sinter"),
            nonferrous("crude_lead", "Crude Lead", "Crude Lead"),
            nonferrous("refined_lead", "Refined Lead", "Refined Lead"),
            nonferrous("pure_lead_cathode", "Pure Lead Cathode", "Pure Lead Cathode"),
            nonferrous("lead_anode_slime", "Lead Anode Slime", "Lead Anode Slime"),
            nonferrous("crushed_zinc_ore", "Crushed Zinc Ore", "Crushed Zinc Ore"),
            nonferrous("zinc_concentrate", "Zinc Concentrate", "Zinc Concentrate"),
            nonferrous("zinc_oxide", "Zinc Oxide", "Zinc Oxide"),
            nonferrous("purified_zinc_liquor", "Purified Zinc Liquor", "Purified Zinc Liquor"),
            nonferrous("cathode_zinc", "Cathode Zinc", "Cathode Zinc"),
            nonferrous("zinc_ingot_cast", "Zinc Ingot Cast", "Zinc Ingot Cast"),
            nonferrous("cadmium_byproduct", "Cadmium Byproduct", "Cadmium Byproduct"),
            nonferrous("nickel_concentrate", "Nickel Concentrate", "Nickel Concentrate"),
            nonferrous("low_grade_nickel_matte", "Low-Grade Nickel Matte", "Low-Grade Nickel Matte"),
            nonferrous("high_grade_nickel_matte", "High-Grade Nickel Matte", "High-Grade Nickel Matte"),
            nonferrous("separated_nickel_concentrate", "Separated Nickel Concentrate", "Separated Nickel Concentrate"),
            nonferrous("electrolytic_nickel", "Electrolytic Nickel", "Electrolytic Nickel"),
            nonferrous("nickel_powder", "Nickel Powder", "Nickel Powder"),
            nonferrous("crushed_cobalt_ore", "Crushed Cobalt Ore", "Crushed Cobalt Ore"),
            nonferrous("roasted_cobalt_ore", "Roasted Cobalt Ore", "Roasted Cobalt Ore"),
            nonferrous("cobalt_purified_liquor", "Purified Cobalt Liquor", "Purified Cobalt Liquor"),
            nonferrous("cathode_cobalt", "Cathode Cobalt", "Cathode Cobalt"),
            nonferrous("cobalt_powder", "Cobalt Powder", "Cobalt Powder"),
            nonferrous("crushed_tin_ore", "Crushed Tin Ore", "Crushed Tin Ore"),
            nonferrous("tin_concentrate", "Tin Concentrate", "Tin Concentrate"),
            nonferrous("roasted_tin_ore", "Roasted Tin Ore", "Roasted Tin Ore"),
            nonferrous("crude_tin", "Crude Tin", "Crude Tin"),
            nonferrous("refined_tin", "Refined Tin", "Refined Tin"),
            nonferrous("crushed_magnesite_dolomite", "Crushed Magnesite-Dolomite", "Crushed Magnesite-Dolomite"),
            nonferrous("calcined_magnesia", "Calcined Magnesia", "Calcined Magnesia"),
            nonferrous("anhydrous_magnesium_chloride", "Anhydrous Magnesium Chloride", "Anhydrous Magnesium Chloride"),
            nonferrous("molten_magnesium_charge", "Molten Magnesium Charge", "Molten Magnesium Charge"),
            nonferrous("magnesium_ingot_cast", "Magnesium Ingot Cast", "Magnesium Ingot Cast"),

            refractory("titanium_concentrate", "Titanium Concentrate", "Titanium Concentrate"),
            refractory("refined_titanium_tetrachloride", "Refined Titanium Tetrachloride", "Refined Titanium Tetrachloride"),
            refractory("sponge_titanium", "Sponge Titanium", "Sponge Titanium"),
            refractory("titanium_ingot_cast", "Titanium Ingot Cast", "Titanium Ingot Cast"),
            refractory("titanium_stock", "Titanium Stock", "Titanium Stock"),
            refractory("tungsten_concentrate", "Tungsten Concentrate", "Tungsten Concentrate"),
            refractory("ammonium_paratungstate", "Ammonium Paratungstate", "Ammonium Paratungstate"),
            refractory("tungsten_oxide", "Tungsten Oxide", "Tungsten Oxide"),
            refractory("process_tungsten_powder", "Process Tungsten Powder", "Process Tungsten Powder"),
            refractory("tungsten_stock", "Tungsten Stock", "Tungsten Stock"),
            refractory("molybdenum_concentrate", "Molybdenum Concentrate", "Molybdenum Concentrate"),
            refractory("molybdenum_oxide", "Molybdenum Oxide", "Molybdenum Oxide"),
            refractory("ammonium_molybdate", "Ammonium Molybdate", "Ammonium Molybdate"),
            refractory("process_molybdenum_powder", "Process Molybdenum Powder", "Process Molybdenum Powder"),
            refractory("molybdenum_stock", "Molybdenum Stock", "Molybdenum Stock"),
            refractory("rhenium_byproduct", "Rhenium Byproduct", "Rhenium Byproduct"),
            refractory("zircon_concentrate", "Zircon Concentrate", "Zircon Concentrate"),
            refractory("refined_zirconium_tetrachloride", "Refined Zirconium Tetrachloride", "Refined Zirconium Tetrachloride"),
            refractory("hafnium_fraction", "Hafnium Fraction", "Hafnium Fraction"),
            refractory("sponge_zirconium", "Sponge Zirconium", "Sponge Zirconium"),

            rareEarth("rare_earth_concentrate", "Rare Earth Concentrate", "Rare Earth Concentrate"),
            rareEarth("mixed_rare_earth_chloride", "Mixed Rare Earth Chloride", "Mixed Rare Earth Chloride"),
            rareEarth("light_rare_earth_group", "Light Rare Earth Group", "Light Rare Earth Group"),
            rareEarth("heavy_rare_earth_group", "Heavy Rare Earth Group", "Heavy Rare Earth Group"),
            rareEarth("single_rare_earth_chloride", "Single Rare Earth Chloride", "Single Rare Earth Chloride"),
            rareEarth("rare_earth_oxide", "Rare Earth Oxide", "Rare Earth Oxide"),
            rareEarth("rare_earth_metal", "Rare Earth Metal", "Rare Earth Metal"),
            rareEarth("rare_earth_polishing_powder", "Rare Earth Polishing Powder", "Rare Earth Polishing Powder"),
            rareEarth("rare_earth_magnet_blend", "Rare Earth Magnet Blend", "Rare Earth Magnet Blend"),

            dispersed("gallium_mother_liquor_residue", "Gallium Mother Liquor Residue", "Gallium Mother Liquor Residue"),
            dispersed("electrolytic_gallium", "Electrolytic Gallium", "Electrolytic Gallium"),
            dispersed("indium_bearing_dust", "Indium-Bearing Dust", "Indium-Bearing Dust"),
            dispersed("crude_indium", "Crude Indium", "Crude Indium"),
            dispersed("indium_ingot_cast", "Indium Ingot Cast", "Indium Ingot Cast"),
            dispersed("germanium_bearing_dust", "Germanium-Bearing Dust", "Germanium-Bearing Dust"),
            dispersed("germanium_hydrolysate", "Germanium Hydrolysate", "Germanium Hydrolysate"),
            dispersed("germanium_ingot_cast", "Germanium Ingot Cast", "Germanium Ingot Cast"),
            dispersed("selenium_tellurium_bearing_material", "Selenium-Tellurium Bearing Material", "Selenium-Tellurium Bearing Material"),
            dispersed("crude_selenium", "Crude Selenium", "Crude Selenium"),
            dispersed("crude_tellurium", "Crude Tellurium", "Crude Tellurium"),
            dispersed("bismuth_slag", "Bismuth Slag", "Bismuth Slag"),
            dispersed("refined_bismuth", "Refined Bismuth", "Refined Bismuth"),
            dispersed("antimony_concentrate", "Antimony Concentrate", "Antimony Concentrate"),
            dispersed("crude_antimony", "Crude Antimony", "Crude Antimony"),
            dispersed("sponge_cadmium", "Sponge Cadmium", "Sponge Cadmium"),
            dispersed("cadmium_ingot_cast", "Cadmium Ingot Cast", "Cadmium Ingot Cast"),
            dispersed("vanadium_roasted_material", "Vanadium Roasted Material", "Vanadium Roasted Material"),
            dispersed("vanadium_pentoxide", "Vanadium Pentoxide", "Vanadium Pentoxide"),
            dispersed("ferrovanadium", "Ferrovanadium", "Ferrovanadium"),
            dispersed("niobium_hydroxide", "Niobium Hydroxide", "Niobium Hydroxide"),
            dispersed("niobium_pentoxide", "Niobium Pentoxide", "Niobium Pentoxide"),
            dispersed("niobium_metal", "Niobium Metal", "Niobium Metal"),
            dispersed("potassium_fluorotantalate", "Potassium Fluorotantalate", "Potassium Fluorotantalate"),
            dispersed("tantalum_metal_powder", "Tantalum Metal Powder", "Tantalum Metal Powder"),

            nonmetallic("graphite_powder", "Graphite Powder", "Graphite Powder"),
            nonmetallic("graphite_concentrate", "Graphite Concentrate", "Graphite Concentrate"),
            nonmetallic("high_purity_graphite", "High-Purity Graphite", "High-Purity Graphite"),
            nonmetallic("artificial_graphite", "Artificial Graphite", "Artificial Graphite"),
            nonmetallic("fluorite_powder", "Fluorite Powder", "Fluorite Powder"),
            nonmetallic("fluorite_concentrate", "Fluorite Concentrate", "Fluorite Concentrate"),
            nonmetallic("acid_grade_fluorite", "Acid-Grade Fluorite", "Acid-Grade Fluorite"),
            nonmetallic("metallurgical_fluorite", "Metallurgical Fluorite", "Metallurgical Fluorite"),
            nonmetallic("crushed_barite", "Crushed Barite", "Crushed Barite"),
            nonmetallic("barite_concentrate", "Barite Concentrate", "Barite Concentrate"),
            nonmetallic("barite_powder", "Barite Powder", "Barite Powder"),
            nonmetallic("crushed_magnesite", "Crushed Magnesite", "Crushed Magnesite"),
            nonmetallic("light_burned_magnesia", "Light-Burned Magnesia", "Light-Burned Magnesia"),
            nonmetallic("dead_burned_magnesia", "Dead-Burned Magnesia", "Dead-Burned Magnesia"),
            nonmetallic("refractory_brick_batch", "Refractory Brick Batch", "Refractory Brick Batch"),
            nonmetallic("raw_kaolin", "Raw Kaolin", "Raw Kaolin"),
            nonmetallic("kaolin_slurry_item", "Kaolin Slurry", "Kaolin Slurry"),
            nonmetallic("fine_kaolin", "Fine Kaolin", "Fine Kaolin"),
            nonmetallic("high_white_kaolin", "High-White Kaolin", "High-White Kaolin"),
            nonmetallic("calcined_kaolin", "Calcined Kaolin", "Calcined Kaolin"),
            nonmetallic("phosphate_concentrate", "Phosphate Concentrate", "Phosphate Concentrate"),
            nonmetallic("ammonium_phosphate", "Ammonium Phosphate", "Ammonium Phosphate"),
            nonmetallic("yellow_phosphorus", "Yellow Phosphorus", "Yellow Phosphorus"),

            precision("precision_design_blueprint", "Precision Design Blueprint", "Precision Design Blueprint"),
            precision("precision_metal_blank", "Precision Metal Blank", "Precision Metal Blank"),
            precision("precision_component", "Precision Component", "Precision Component"),
            precision("gearbox_housing", "Gearbox Housing", "Gearbox Housing"),
            precision("turbine_blade_blank", "Turbine Blade Blank", "Turbine Blade Blank"),
            precision("edm_electrode", "EDM Electrode", "EDM Electrode"),
            precision("high_precision_cavity", "High-Precision Cavity", "High-Precision Cavity"),
            precision("laser_tube", "Laser Tube", "Laser Tube"),
            precision("precision_sheet", "Precision Sheet", "Precision Sheet"),
            precision("vacuum_hardened_part", "Vacuum-Hardened Metal Part", "Vacuum-Hardened Metal Part"),
            precision("vacuum_annealed_part", "Vacuum-Annealed Metal Part", "Vacuum-Annealed Metal Part"),
            precision("deep_bore_precision_shaft", "Deep-Bore Precision Shaft", "Deep-Bore Precision Shaft"),
            precision("carbide_cutting_tool", "Carbide Cutting Tool", "Carbide Cutting Tool"),
            precision("five_axis_surface_component", "Five-Axis Surface Component", "Five-Axis Surface Component"),
            precision("mirror_metal_part", "Mirror Metal Part", "Mirror Metal Part"),
            precision("abrasive_garnet", "Abrasive Garnet", "Abrasive Garnet"),
            precision("high_precision_cut_part", "High-Precision Cut Part", "High-Precision Cut Part"),
            precision("ultra_precision_rotor", "Ultra-Precision Rotor", "Ultra-Precision Rotor"),
            precision("seed_crystal", "Seed Crystal", "Seed Crystal"),
            precision("monocrystal_silicon_boule", "Monocrystal Silicon Boule", "Monocrystal Silicon Boule"),
            precision("raw_wafer_slice", "Raw Wafer Slice", "Raw Wafer Slice"),
            precision("ground_wafer", "Ground Wafer", "Ground Wafer"),
            precision("ultra_flat_wafer", "Ultra-Flat Wafer", "Ultra-Flat Wafer"),
            precision("mask_reticle", "Mask Reticle", "Mask Reticle"),
            precision("patterned_wafer", "Patterned Wafer", "Patterned Wafer"),
            precision("microstructured_wafer", "Microstructured Wafer", "Microstructured Wafer"),
            precision("oxide_film_wafer", "Oxide Film Wafer", "Oxide Film Wafer"),
            precision("pvd_target", "PVD Target", "PVD Target"),
            precision("metallized_wafer", "Metallized Wafer", "Metallized Wafer"),
            precision("dopant_source", "Dopant Source", "Dopant Source"),
            precision("doped_wafer", "Doped Wafer", "Doped Wafer"),
            precision("activated_wafer", "Activated Wafer", "Activated Wafer"),
            precision("tested_wafer", "Tested Wafer", "Tested Wafer"),
            precision("chip_die", "Chip Die", "Chip Die"),
            precision("lead_frame", "Lead Frame", "Lead Frame"),
            precision("molding_compound", "Molding Compound", "Molding Compound"),
            precision("packaged_chip", "Packaged High-End Chip", "Packaged High-End Chip"),
            precision("epitaxy_substrate", "Epitaxy Substrate", "Epitaxy Substrate"),
            precision("mbe_source_material", "MBE Source Material", "MBE Source Material"),
            precision("superlattice_material", "Superlattice Material", "Superlattice Material"),
            precision("electron_resist", "Electron Resist", "Electron Resist"),
            precision("nano_patterned_wafer", "Nano-Patterned Wafer", "Nano-Patterned Wafer"),
            precision("nanoimprint_template", "Nanoimprint Template", "Nanoimprint Template"),
            precision("nanostructured_wafer", "Nanostructured Wafer", "Nanostructured Wafer"),
            precision("ald_precursor", "ALD Precursor", "ALD Precursor"),
            precision("nano_film_substrate", "Nano Film Substrate", "Nano Film Substrate"),
            precision("metal_salt", "Metal Salt", "Metal Salt"),
            precision("nanoreductant", "Nano Reductant", "Nano Reductant"),
            precision("metal_nanoparticles", "Metal Nanoparticles", "Metal Nanoparticles"),
            precision("ito_target", "ITO Target", "ITO Target"),
            precision("conductive_glass", "Conductive Glass", "Conductive Glass"),
            precision("laser_resist_substrate", "Laser Resist Substrate", "Laser Resist Substrate"),
            precision("micro_nano_structure", "Micro-Nano Structure", "Micro-Nano Structure"),
            precision("multiphoton_resin", "Multiphoton Resin", "Multiphoton Resin"),
            precision("micro_3d_structure", "Micro 3D Structure", "Micro 3D Structure"),
            precision("superconducting_target", "Superconducting Target", "Superconducting Target"),
            precision("superconducting_film", "Superconducting Film", "Superconducting Film"),
            precision("quantum_dot_precursor", "Quantum Dot Precursor", "Quantum Dot Precursor"),
            precision("quantum_dot_solution", "Quantum Dot Solution", "Quantum Dot Solution"),
            precision("topological_target", "Topological Target", "Topological Target"),
            precision("topological_insulator_film", "Topological Insulator Film", "Topological Insulator Film"),
            precision("two_dimensional_precursor", "Two-Dimensional Material Precursor", "Two-Dimensional Material Precursor"),
            precision("graphene_mos2_film", "Graphene/MoS2 Film", "Graphene/MoS2 Film"),
            precision("squid_sensor", "SQUID Sensor", "SQUID Sensor"),
            precision("molecular_feedstock", "Molecular Feedstock", "Molecular Feedstock"),
            precision("molecular_precision_structure", "Molecular Precision Structure", "Molecular Precision Structure"),
            precision("dna_scaffold", "DNA Scaffold", "DNA Scaffold"),
            precision("self_assembled_nanostructure", "Self-Assembled Nanostructure", "Self-Assembled Nanostructure"),
            precision("plasma_catalyst", "Plasma Catalyst", "Plasma Catalyst"),
            precision("high_energy_chemical", "High-Energy Chemical", "High-Energy Chemical"),
            precision("directed_energy_lens", "Directed Energy Lens", "Directed Energy Lens"),
            precision("directed_precision_part", "Directed Precision Part", "Directed Precision Part"),
            precision("stress_forming_powder", "Stress-Forming Powder", "Stress-Forming Powder"),
            precision("near_net_shape_part", "Near-Net-Shape Part", "Near-Net-Shape Part"),
            precision("quantum_beam_source", "Quantum Beam Source", "Quantum Beam Source"),
            precision("atomic_flat_wafer", "Atomic-Flat Wafer", "Atomic-Flat Wafer"),
            precision("topological_inducer", "Topological Inducer", "Topological Inducer"),
            precision("topological_quantum_material", "Topological Quantum Material", "Topological Quantum Material"),
            precision("subspace_field_coil", "Subspace Field Coil", "Subspace Field Coil"),
            precision("compressed_state_alloy", "Compressed-State Alloy", "Compressed-State Alloy"),
            precision("time_crystal_seed", "Time Crystal Seed", "Time Crystal Seed"),
            precision("time_crystal", "Time Crystal", "Time Crystal"),
            precision("dark_matter_crude", "Crude Dark Matter", "Crude Dark Matter"),
            precision("pure_dark_matter", "High-Purity Dark Matter", "High-Purity Dark Matter"),

            petroleum("drill_bit", "Oil Drill Bit", "Oil Drill Bit"),
            petroleum("oil_sand_clump", "Oil Sand Clump", "Oil Sand Clump"),
            petroleum("oil_shale_chunk", "Oil Shale Chunk", "Oil Shale Chunk"),
            petroleum("petroleum_coke", "Petroleum Coke", "Petroleum Coke"),
            petroleum("asphalt_block_compound", "Asphalt Compound", "Asphalt Compound"),
            petroleum("polyethylene_pellet_petro", "Petroleum Polyethylene Pellet", "Petroleum Polyethylene Pellet"),
            petroleum("polypropylene_pellet", "Polypropylene Pellet", "Polypropylene Pellet"),
            petroleum("pvc_pellet_petro", "Petroleum PVC Pellet", "Petroleum PVC Pellet"),
            petroleum("polystyrene_pellet", "Polystyrene Pellet", "Polystyrene Pellet"),
            petroleum("pet_pellet", "PET Pellet", "PET Pellet"),
            petroleum("nylon6_pellet", "Nylon 6 Pellet", "Nylon 6 Pellet"),
            petroleum("petrochemical_catalyst", "Petrochemical Catalyst", "Petrochemical Catalyst"),

            oilPalm("oil_palm_sapling", "Oil Palm Sapling", "Oil Palm Sapling"),
            oilPalm("palm_fiber", "Palm Press Fiber", "Palm Press Fiber"),
            oilPalm("palm_shell", "Palm Fruit Shell", "Palm Fruit Shell"),
            oilPalm("palm_kernel_expeller", "Palm Kernel Expeller", "Palm Kernel Expeller"),
            oilPalm("palm_activated_carbon", "Palm Shell Activated Carbon", "Palm Shell Activated Carbon"),
            oilPalm("feed_pellet", "Palm Feed Pellet", "Palm Feed Pellet"),
            oilPalm("palm_wood", "Oil Palm Wood", "Oil Palm Wood"),
            oilPalm("palm_shell_charcoal", "Palm Shell Charcoal", "Palm Shell Charcoal"),
            oilPalm("crude_palm_glycerol", "Crude Palm Glycerol", "Crude Palm Glycerol"),
            oilPalm("refined_palm_glycerol", "Refined Palm Glycerol", "Refined Palm Glycerol"),
            oilPalm("palm_fatty_acid", "Palm Fatty Acid", "Palm Fatty Acid"),
            oilPalm("stearic_acid", "Stearic Acid", "Stearic Acid"),
            oilPalm("oleic_acid", "Oleic Acid", "Oleic Acid"),
            oilPalm("palm_wax", "Palm Wax", "Palm Wax"),
            oilPalm("oleochemical_intermediate", "Oleochemical Intermediate", "Oleochemical Intermediate"),
            oilPalm("palm_surfactant", "Palm Surfactant", "Palm Surfactant"),
            oilPalm("palm_bio_lubricant", "Palm Bio-lubricant", "Palm Bio-lubricant"),

            standard("fastener_blank", "Fastener Blank", "Fastener Blank"),
            standard("threaded_fastener", "Threaded Fastener", "Threaded Fastener"),
            standard("machined_gear_blank", "Machined Gear Blank", "Machined Gear Blank"),
            standard("precision_gear", "Precision Gear", "Precision Gear"),
            standard("ultra_precision_gear", "Ultra-Precision Gear", "Ultra-Precision Gear"),
            standard("bearing_ring_blank", "Bearing Ring Blank", "Bearing Ring Blank"),
            standard("precision_bearing_ring", "Precision Bearing Ring", "Precision Bearing Ring"),
            standard("rolling_element_set", "Rolling Element Set", "Rolling Element Set"),
            standard("bearing_cage", "Bearing Cage", "Bearing Cage"),
            standard("bearing_assembly", "Bearing Assembly", "Bearing Assembly"),
            standard("seal_blank", "Seal Blank", "Seal Blank"),
            standard("vulcanized_seal", "Vulcanized Seal", "Vulcanized Seal"),
            standard("shaft_blank", "Shaft Blank", "Shaft Blank"),
            standard("precision_shaft", "Precision Shaft", "Precision Shaft"),
            standard("high_precision_shaft", "High-Precision Shaft", "High-Precision Shaft"),
            standard("machine_housing_blank", "Machine Housing Blank", "Machine Housing Blank"),
            standard("machine_housing", "Machine Housing", "Machine Housing"),
            standard("clean_standard_part", "Clean Standard Part", "Clean Standard Part"),
            standard("certified_standard_part", "Certified Standard Part", "Certified Standard Part"),
            standard("standard_part_reject", "Rejected Standard Part", "Rejected Standard Part"),
            standard("standard_parts_quality_report", "Standard Parts Quality Report", "Standard Parts Quality Report"),
            standard("fastener_kit", "Fastener Kit", "Fastener Kit"),
            standard("transmission_kit", "Transmission Kit", "Transmission Kit"),
            standard("sealing_kit", "Sealing Kit", "Sealing Kit"),
            standard("standard_parts_kit", "Standard Parts Kit", "Standard Parts Kit"),

            microwave("magnetron_module", "Magnetron Module", "Magnetron Module"),
            microwave("klystron_module", "Klystron Module", "Klystron Module"),
            microwave("traveling_wave_tube_module", "Traveling Wave Tube Module", "Traveling Wave Tube Module"),
            microwave("waveguide_section", "Waveguide Section", "Waveguide Section"),
            microwave("microwave_coaxial_line", "Microwave Coaxial Line", "Microwave Coaxial Line"),
            microwave("microwave_sintered_component", "Microwave-Sintered Component", "Microwave-Sintered Component"),
            microwave("dried_process_material", "Microwave-Dried Process Material", "Microwave-Dried Process Material"),
            microwave("microwave_plasma_treated_part", "Microwave Plasma-Treated Part", "Microwave Plasma-Treated Part"),
            microwave("microwave_extract_concentrate", "Microwave Extract Concentrate", "Microwave Extract Concentrate"),
            microwave("microwave_radar_data", "Microwave Radar Data", "Microwave Radar Data"),
            microwave("microwave_communication_link", "Microwave Communication Link", "Microwave Communication Link"),
            microwave("microwave_shielding_panel", "Microwave Shielding Panel", "Microwave Shielding Panel"),

            quantum("quantum_well_wafer", "Quantum Well Wafer", "Quantum Well Wafer"),
            quantum("two_dimensional_material_film", "Two-Dimensional Material Film", "Two-Dimensional Material Film"),
            quantum("quantum_nanopatterned_substrate", "Quantum Nanopatterned Substrate", "Quantum Nanopatterned Substrate"),
            quantum("quantum_dot_colloid_capsule", "Quantum Dot Colloid Capsule", "Quantum Dot Colloid Capsule"),
            quantum("josephson_junction", "Josephson Junction", "Josephson Junction"),
            quantum("topological_quantum_crystal", "Topological Quantum Crystal", "Topological Quantum Crystal"),
            quantum("optical_microcavity", "Optical Microcavity", "Optical Microcavity"),
            quantum("single_photon_detector", "Single-Photon Detector", "Single-Photon Detector"),
            quantum("superconducting_resonator", "Superconducting Resonator", "Superconducting Resonator"),
            quantum("quantum_readout_circuit", "Quantum Readout Circuit", "Quantum Readout Circuit"),
            quantum("quantum_dot_laser", "Quantum Dot Laser", "Quantum Dot Laser"),
            quantum("superconducting_qubit_chip", "Superconducting Qubit Chip", "Superconducting Qubit Chip"),
            quantum("quantum_sensor", "Quantum Sensor", "Quantum Sensor"),
            quantum("quantum_communication_module", "Quantum Communication Module", "Quantum Communication Module"),
            quantum("quantum_memory_unit", "Quantum Memory Unit", "Quantum Memory Unit"),
            quantum("quantum_processor_module", "Quantum Processor Module", "Quantum Processor Module")
    );

    public static final List<IndustrialProcessMaterial> MATERIALS = mergeMaterials();

    private static List<IndustrialProcessMaterial> mergeMaterials() {
        List<IndustrialProcessMaterial> materials = new ArrayList<>(BASE_MATERIALS);
        materials.addAll(MidgameIndustryContent.materials());
        materials.addAll(InfrastructureIndustryContent.materials());
        materials.addAll(MaterialProcessingContent.materials());
        return List.copyOf(materials);
    }

    private static IndustrialProcessMaterial primitive(String id, String enName, String zhName) {
        return new IndustrialProcessMaterial(id, enName, zhName, IndustrialProcessModule.PRIMITIVE);
    }

    private static IndustrialProcessMaterial sorghum(String id, String enName, String zhName) {
        return new IndustrialProcessMaterial(id, enName, zhName, IndustrialProcessModule.SORGHUM_BIOPLASTIC);
    }

    private static IndustrialProcessMaterial rubber(String id, String enName, String zhName) {
        return new IndustrialProcessMaterial(id, enName, zhName, IndustrialProcessModule.RUBBER_TREE);
    }

    private static IndustrialProcessMaterial oilPalm(String id, String enName, String zhName) {
        return new IndustrialProcessMaterial(id, enName, zhName, IndustrialProcessModule.OIL_PALM);
    }

    private static IndustrialProcessMaterial pine(String id, String enName, String zhName) {
        return new IndustrialProcessMaterial(id, enName, zhName, IndustrialProcessModule.PINE_TREE);
    }

    private static IndustrialProcessMaterial eucalyptus(String id, String enName, String zhName) {
        return new IndustrialProcessMaterial(id, enName, zhName, IndustrialProcessModule.EUCALYPTUS_TREE);
    }

    private static IndustrialProcessMaterial eucommia(String id, String enName, String zhName) {
        return new IndustrialProcessMaterial(id, enName, zhName, IndustrialProcessModule.EUCOMMIA_TREE);
    }

    private static IndustrialProcessMaterial lacquer(String id, String enName, String zhName) {
        return new IndustrialProcessMaterial(id, enName, zhName, IndustrialProcessModule.LACQUER_TREE);
    }

    private static IndustrialProcessMaterial castor(String id, String enName, String zhName) {
        return new IndustrialProcessMaterial(id, enName, zhName, IndustrialProcessModule.CASTOR);
    }

    private static IndustrialProcessMaterial sisal(String id, String enName, String zhName) {
        return new IndustrialProcessMaterial(id, enName, zhName, IndustrialProcessModule.SISAL);
    }

    private static IndustrialProcessMaterial jojoba(String id, String enName, String zhName) {
        return new IndustrialProcessMaterial(id, enName, zhName, IndustrialProcessModule.JOJOBA);
    }

    private static IndustrialProcessMaterial iron(String id, String enName, String zhName) {
        return new IndustrialProcessMaterial(id, enName, zhName, IndustrialProcessModule.IRON_METALLURGY);
    }

    private static IndustrialProcessMaterial copper(String id, String enName, String zhName) {
        return new IndustrialProcessMaterial(id, enName, zhName, IndustrialProcessModule.COPPER_METALLURGY);
    }

    private static IndustrialProcessMaterial aluminum(String id, String enName, String zhName) {
        return new IndustrialProcessMaterial(id, enName, zhName, IndustrialProcessModule.ALUMINUM_METALLURGY);
    }

    private static IndustrialProcessMaterial chlorAlkali(String id, String enName, String zhName) {
        return new IndustrialProcessMaterial(id, enName, zhName, IndustrialProcessModule.CHLOR_ALKALI);
    }

    private static IndustrialProcessMaterial electrochemistry(String id, String enName, String zhName) {
        return new IndustrialProcessMaterial(id, enName, zhName, IndustrialProcessModule.ELECTROCHEMISTRY);
    }

    private static IndustrialProcessMaterial nanomaterials(String id, String enName, String zhName) {
        return new IndustrialProcessMaterial(id, enName, zhName, IndustrialProcessModule.NANOMATERIALS);
    }

    private static IndustrialProcessMaterial cryogenic(String id, String enName, String zhName) {
        return new IndustrialProcessMaterial(id, enName, zhName, IndustrialProcessModule.CRYOGENIC_ENGINEERING);
    }

    private static IndustrialProcessMaterial optics(String id, String enName, String zhName) {
        return new IndustrialProcessMaterial(id, enName, zhName, IndustrialProcessModule.OPTICS);
    }

    private static IndustrialProcessMaterial standard(String id, String enName, String zhName) {
        return new IndustrialProcessMaterial(id, enName, zhName, IndustrialProcessModule.STANDARD_INDUSTRY);
    }

    private static IndustrialProcessMaterial microwave(String id, String enName, String zhName) {
        return new IndustrialProcessMaterial(id, enName, zhName, IndustrialProcessModule.MICROWAVE);
    }

    private static IndustrialProcessMaterial quantum(String id, String enName, String zhName) {
        return new IndustrialProcessMaterial(id, enName, zhName, IndustrialProcessModule.QUANTUM_INDUSTRY);
    }

    private static IndustrialProcessMaterial biochemistry(String id, String enName, String zhName) {
        return new IndustrialProcessMaterial(id, enName, zhName, IndustrialProcessModule.BIOCHEMISTRY);
    }

    private static IndustrialProcessMaterial silicon(String id, String enName, String zhName) {
        return new IndustrialProcessMaterial(id, enName, zhName, IndustrialProcessModule.SILICON_INDUSTRY);
    }

    private static IndustrialProcessMaterial precious(String id, String enName, String zhName) {
        return new IndustrialProcessMaterial(id, enName, zhName, IndustrialProcessModule.PRECIOUS_METAL);
    }

    private static IndustrialProcessMaterial nonferrous(String id, String enName, String zhName) {
        return new IndustrialProcessMaterial(id, enName, zhName, IndustrialProcessModule.NONFERROUS_METALLURGY);
    }

    private static IndustrialProcessMaterial refractory(String id, String enName, String zhName) {
        return new IndustrialProcessMaterial(id, enName, zhName, IndustrialProcessModule.REFRACTORY_METALLURGY);
    }

    private static IndustrialProcessMaterial rareEarth(String id, String enName, String zhName) {
        return new IndustrialProcessMaterial(id, enName, zhName, IndustrialProcessModule.RARE_EARTH_METALLURGY);
    }

    private static IndustrialProcessMaterial dispersed(String id, String enName, String zhName) {
        return new IndustrialProcessMaterial(id, enName, zhName, IndustrialProcessModule.DISPERSED_METAL_RECOVERY);
    }

    private static IndustrialProcessMaterial nonmetallic(String id, String enName, String zhName) {
        return new IndustrialProcessMaterial(id, enName, zhName, IndustrialProcessModule.NONMETALLIC_MINERALS);
    }

    private static IndustrialProcessMaterial precision(String id, String enName, String zhName) {
        return new IndustrialProcessMaterial(id, enName, zhName, IndustrialProcessModule.PRECISION_MANUFACTURING);
    }

    private static IndustrialProcessMaterial petroleum(String id, String enName, String zhName) {
        return new IndustrialProcessMaterial(id, enName, zhName, IndustrialProcessModule.PETROLEUM);
    }
}
