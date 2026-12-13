package com.halfsword.ultratech.datagen;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.registry.ModItems;
import com.halfsword.ultratech.content.FluidContainerMaterial;
import com.halfsword.ultratech.content.IndustrialFluid;
import com.halfsword.ultratech.content.IndustrialProcessMachine;
import com.halfsword.ultratech.content.IndustrialProcessMaterial;
import com.halfsword.ultratech.content.IndustrialProcessModule;
import com.halfsword.ultratech.content.IndustrialIntegrationLink;
import com.halfsword.ultratech.content.IndustrialRoute;
import com.halfsword.ultratech.content.ProgressionAudit;
import com.halfsword.ultratech.content.ProgressionMilestone;
import com.halfsword.ultratech.content.RouteVariant;
import com.halfsword.ultratech.content.CoreFacilityProfile;
import com.halfsword.ultratech.content.ExtendedAgricultureFusionCatalog;
import com.halfsword.ultratech.content.FusionProductSpec;
import com.halfsword.ultratech.content.SpiralAuxiliaryKind;
import com.halfsword.ultratech.content.TheoryResearchCatalog;
import com.halfsword.ultratech.content.UltraResearchCatalog;
import com.halfsword.ultratech.content.StageMachine;
import com.halfsword.ultratech.content.HydraulicDeviceSpec;
import com.halfsword.ultratech.content.HydraulicPipeSpec;
import com.halfsword.ultratech.content.HydraulicFitting;
import com.halfsword.ultratech.content.PneumaticPipeSpec;
import com.halfsword.ultratech.superconducting.SuperconductingFactoryKind;
import com.halfsword.ultratech.superconducting.SuperconductingLinkKind;
import com.halfsword.ultratech.scifi.SciFiMegastructureKind;
import com.halfsword.ultratech.scifi.ConceptMachineKind;
import com.halfsword.ultratech.scifi.CosmicMegamachineKind;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.data.LanguageProvider;
import net.minecraftforge.registries.RegistryObject;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Generates English UI text for every supported UltraTech locale alias. */
public final class ModLanguageProvider extends LanguageProvider {
    private final Set<String> emittedKeys = new HashSet<>();

    private static final Map<String, Translation> ADVANCEMENTS = Map.ofEntries(
            entry("industrial.root", "Industrial Dawn", "Industrial Dawn", "Begin the UltraTech industrial journey.", "Begin the UltraTech industrial journey"),
            entry("industrial.first_machine", "First Machine", "First Machine", "Craft any UltraTech machine.", "Craft any UltraTech machine"),
            entry("industrial.three_machines", "Factory Floor", "Factory Floor", "Keep three different machines ready to work.", "Keep three different machines ready to work"),
            entry("industrial.first_su", "Motion Becomes Power", "Motion Becomes Power", "Build a machine that produces strain energy.", "Build a machine that produces strain energy"),
            entry("industrial.su_network", "Transmission Line", "Transmission Line", "Establish an SU transmission line.", "Establish an SU transmission line"),
            entry("industrial.first_gear", "The First Gear", "The First Gear", "Craft a wooden gear.", "Craft a wooden gear"),

            entry("energy.first_fe", "Current of Progress", "Current of Progress", "Build a DC converter station.", "Build a DC converter station"),
            entry("energy.solar_power", "Sun Harvest", "Sun Harvest", "Build a photovoltaic matrix.", "Build a photovoltaic matrix"),
            entry("energy.solar_thermal", "Stored Sunlight", "Stored Sunlight", "Build a solar thermal collector.", "Build a solar thermal collector"),
            entry("energy.fission_power", "Split the Atom", "Split the Atom", "Build a fission reactor.", "Build a fission reactor"),
            entry("energy.breeder_power", "Breeding Fire", "Breeding Fire", "Build a breeder reactor.", "Build a breeder reactor"),
            entry("energy.molten_salt", "Salt of the Reactor", "Salt of the Reactor", "Build a molten salt reactor.", "Build a molten salt reactor"),
            entry("energy.fusion_deuterium", "A Star Ignites", "A Star Ignites", "Build a deuterium fusion reactor.", "Build a deuterium fusion reactor"),
            entry("energy.fusion_helium", "Helium Flame", "Helium Flame", "Build a helium-3 fusion reactor.", "Build a helium-3 fusion reactor"),
            entry("energy.proton_chain", "Proton Chain", "Proton Chain", "Build a proton accelerator.", "Build a proton accelerator"),
            entry("energy.tokamak", "Magnetic Bottle", "Magnetic Bottle", "Build a tokamak ring.", "Build a tokamak ring"),
            entry("energy.laser_fusion", "Inertial Flash", "Inertial Flash", "Build a laser fusion chamber.", "Build a laser fusion chamber"),
            entry("energy.antimatter", "Opposite Charge", "Opposite Charge", "Build an antimatter collector.", "Build an antimatter collector"),
            entry("energy.casimir", "Vacuum Dividend", "Vacuum Dividend", "Build a Casimir extractor.", "Build a Casimir extractor"),
            entry("energy.genesis", "Genesis Power", "Genesis Power", "Build a genesis core.", "Build a genesis core"),

            entry("materials.first_ingot", "First Ingot", "First Ingot", "Obtain an industrial metal ingot.", "Obtain an industrial metal ingot"),
            entry("materials.alloy_bronze", "Bronze Age, Reforged", "Bronze Age, Reforged", "Craft bronze.", "Craft bronze"),
            entry("materials.alloy_steel", "Steel Heart", "Steel Heart", "Craft steel.", "Craft steel"),
            entry("materials.alloy_titanium", "Titanium Horizon", "Titanium Horizon", "Craft titanium alloy.", "Craft titanium alloy"),
            entry("materials.endgame_shadow", "Shadow Alloy", "Shadow Alloy", "Craft shadow alloy.", "Craft shadow alloy"),
            entry("materials.endgame_quantum", "Quantum Alloy", "Quantum Alloy", "Craft quantum alloy.", "Craft quantum alloy"),
            entry("materials.endgame_spacetime", "Spacetime Alloy", "Spacetime Alloy", "Craft spacetime alloy.", "Craft spacetime alloy"),
            entry("materials.endgame_cosmic", "Cosmic Alloy", "Cosmic Alloy", "Craft cosmic alloy.", "Craft cosmic alloy"),
            entry("materials.endgame_nihility", "Nihility Alloy", "Nihility Alloy", "Craft nihility alloy.", "Craft nihility alloy"),
            entry("materials.all_endgame", "Matter Beyond Matter", "Matter Beyond Matter", "Obtain all five terminal alloys.", "Obtain all five terminal alloys"),

            entry("space.first_probe", "Eyes Beyond Earth", "Eyes Beyond Earth", "Acquire a planetary probe.", "Acquire a planetary probe"),
            entry("space.probe_moon", "Lunar Signal", "Lunar Signal", "Reach the Moon.", "Reach the Moon"),
            entry("space.relay_moon", "Moon Relay", "Moon Relay", "Prepare a relay signal station for the Moon.", "Prepare a relay signal station for the Moon"),
            entry("space.probe_mars", "Mars Signal", "Mars Signal", "Reach Mars.", "Reach Mars"),
            entry("space.relay_mars", "Mars Relay", "Mars Relay", "Prepare a relay signal station for Mars.", "Prepare a relay signal station for Mars"),
            entry("space.probe_mercury", "Mercury Signal", "Mercury Signal", "Reach Mercury.", "Reach Mercury"),
            entry("space.probe_venus", "Venus Signal", "Venus Signal", "Reach Venus.", "Reach Venus"),
            entry("space.probe_ceres", "Ceres Signal", "Ceres Signal", "Reach Ceres.", "Reach Ceres"),
            entry("space.probe_vesta", "Vesta Signal", "Vesta Signal", "Reach Vesta.", "Reach Vesta"),
            entry("space.probe_io", "Io Signal", "Io Signal", "Reach Io.", "Reach Io"),
            entry("space.probe_pluto", "Pluto Signal", "Pluto Signal", "Reach Pluto.", "Reach Pluto"),
            entry("space.space_station", "L1 Compute Station", "L1 Compute Station", "Assemble a space compute station package.", "Assemble a space compute station package"),

            entry("agriculture.plant_crop", "Industrial Seed", "Industrial Seed", "Obtain an industrial crop seed.", "Obtain an industrial crop seed"),
            entry("agriculture.harvest_sorghum", "Sorghum Harvest", "Sorghum Harvest", "Harvest sorghum.", "Harvest sorghum"),
            entry("agriculture.bioethanol", "Biofuel Route", "Biofuel Route", "Process sorghum into industrial bioplastic feedstock.", "Process sorghum into industrial bioplastic feedstock"),
            entry("agriculture.bioplastic", "Bio Plastic", "Bio Plastic", "Produce an industrial bioplastic part.", "Produce an industrial bioplastic part"),
            entry("agriculture.rubber", "Latex Harvest", "Latex Harvest", "Harvest rubber tree fruit.", "Harvest rubber tree fruit"),
            entry("agriculture.vulcanized", "Vulcanized", "Vulcanized", "Produce industrial rubber.", "Produce industrial rubber"),
            entry("agriculture.palm_oil", "Palm Fruit", "Palm Fruit", "Harvest oil palm fruit.", "Harvest oil palm fruit"),
            entry("agriculture.biodiesel", "Biodiesel", "Biodiesel", "Produce palm biodiesel.", "Produce palm biodiesel"),
            entry("agriculture.castor_oil", "Castor Route", "Castor Route", "Harvest castor beans.", "Harvest castor beans"),
            entry("agriculture.nylon", "Nylon 11", "Nylon 11", "Produce nylon-11 pellets.", "Produce nylon-11 pellets"),
            entry("agriculture.sisal", "Sisal Harvest", "Sisal Harvest", "Harvest sisal.", "Harvest sisal"),
            entry("agriculture.rope", "Industrial Rope", "Industrial Rope", "Produce sisal rope.", "Produce sisal rope"),
            entry("agriculture.jojoba", "Jojoba Harvest", "Jojoba Harvest", "Harvest jojoba beans.", "Harvest jojoba beans"),
            entry("agriculture.precision_oil", "Precision Lubricant", "Precision Lubricant", "Produce precision lubricant.", "Produce precision lubricant"),
            entry("agriculture.all_plants", "Green Industrialist", "Green Industrialist", "Complete every industrial crop product route.", "Complete every industrial crop product route"),

            entry("endgame.endgame_material", "Beyond the Horizon", "Beyond the Horizon", "Obtain a terminal alloy.", "Obtain a terminal alloy"),
            entry("endgame.dyson_cloud", "Dyson Cloud", "Dyson Cloud", "Prepare cosmic-alloy infrastructure.", "Prepare cosmic-alloy infrastructure"),
            entry("endgame.dyson_50", "Half a Sun", "Half a Sun", "Assemble a tier-five orbital compute package.", "Assemble a tier-five orbital compute package"),
            entry("endgame.dyson_complete", "A Captured Star", "A Captured Star", "Assemble a tier-seven orbital compute package.", "Assemble a tier-seven orbital compute package"),
            entry("endgame.interstellar", "Interstellar Route", "Interstellar Route", "Acquire interstellar navigation data.", "Acquire interstellar navigation data"),
            entry("endgame.proxima", "Proxima Vector", "Proxima Vector", "Enter deep space with interstellar data.", "Enter deep space with interstellar data"),
            entry("endgame.genesis_core", "The First Constant", "The First Constant", "Build a genesis core.", "Build a genesis core"),

            entry("hidden.root", "Classified", "Classified", "Some industrial secrets are not listed in the handbook.", "Some industrial secrets are not listed in the handbook"),
            entry("hidden.cdk", "Kilo Vision 5", "Kilo Vision 5", "Redeem the classified access code.", "Redeem the classified access code"),
            entry("hidden.moon_survivor", "Lunar Survivor", "Lunar Survivor", "Reach the Moon without relying on the guide rails.", "Reach the Moon without relying on the guide rails"),
            entry("hidden.reactor_meltdown", "Red Line", "Red Line", "Build a fission reactor and face its risk.", "Build a fission reactor and face its risk"),
            entry("hidden.space_walk", "Space Walk", "Space Walk", "Enter the space dimension.", "Enter the space dimension"),
            entry("hidden.max_energy", "All Three Currents", "All Three Currents", "Hold SU, FE, and wireless-energy equipment together.", "Hold SU, FE, and wireless-energy equipment together")
    );

    /**
     * Legacy registrations without structured Chinese metadata. Keeping these
     * exact names here prevents generic registry-id fallbacks from leaking
     * English fragments into inventory, container, and tooltip labels.
     */
    private static final Map<String, String> GENERATED_CHINESE_NAME_OVERRIDES = Map.ofEntries(
            Map.entry("blueberry_crop", "Blueberry Crop"),
            Map.entry("industrial_hemp_crop", "Industrial Hemp Crop"),
            Map.entry("sorghum_crop", "Sorghum Crop"),
            Map.entry("windmill_tower_placeholder", "Windmill Tower Placeholder"),
            Map.entry("water_wheel_placeholder", "Water Wheel Placeholder"),
            Map.entry("advanced_machine_vent", "Advanced Machine Vent"),
            Map.entry("basic_machine_vent", "Basic Machine Vent"),
            Map.entry("elite_machine_vent", "Elite Machine Vent"),
            Map.entry("nihility_machine_vent", "Nihility Machine Vent"),
            Map.entry("singularity_machine_vent", "Singularity Machine Vent"),
            Map.entry("spacetime_machine_vent", "Spacetime Machine Vent"),
            Map.entry("ultimate_machine_vent", "Ultimate Machine Vent"),
            Map.entry("advanced_reinforced_machine_casing", "Advanced Reinforced Machine Casing"),
            Map.entry("basic_reinforced_machine_casing", "Basic Reinforced Machine Casing"),
            Map.entry("elite_reinforced_machine_casing", "Elite Reinforced Machine Casing"),
            Map.entry("nihility_reinforced_machine_casing", "Nihility Reinforced Machine Casing"),
            Map.entry("singularity_reinforced_machine_casing", "Singularity Reinforced Machine Casing"),
            Map.entry("spacetime_reinforced_machine_casing", "Spacetime Reinforced Machine Casing"),
            Map.entry("ultimate_reinforced_machine_casing", "Ultimate Reinforced Machine Casing"),
            Map.entry("reinforced_gearbox_casing", "Reinforced Gearbox Casing"),
            Map.entry("reinforced_machine_casing", "Reinforced Machine Casing"),
            Map.entry("reinforced_machine_circuitry", "Reinforced Machine Circuitry"),
            Map.entry("reinforced_machine_vent", "Reinforced Machine Vent"),
            Map.entry("reinforced_reinforced_machine_casing", "Reinforced Reinforced Machine Casing"),
            Map.entry("reinforced_strain_energy_pipe", "Reinforced Strain Energy Pipe"),
            Map.entry("resonant_strain_energy_pipe", "Resonant Strain Energy Pipe"),
            Map.entry("strain_energy_pipe", "Strain Energy Pipe"),
            Map.entry("lunar_heater", "Lunar Heater"),
            Map.entry("water_flow_sensor", "Water Flow Sensor"),
            Map.entry("water_powered_conveyor", "Water Powered Conveyor"),
            Map.entry("low_pressure_steam_turbine", "Low-pressure steam turbines"),
            Map.entry("mining_robot_collection_terminal", "Mining Robot Collection Terminal"),
            Map.entry("multi_environment_assembly_robot_cluster_deployment_terminal", "Multi-Environment Assembly Robot Cluster Deployment Terminal"),
            Map.entry("multi_environment_assembly_robot_cluster_monitor_terminal", "Multi-environmental assembly robot cluster monitoring terminals"),
            Map.entry("planet_ground_transfer_station_deploy_terminal", "Planet Ground Transfer Station Deploy Terminal"),
            Map.entry("planet_ground_transfer_station_monitor_terminal", "Planet Ground Transfer Station Monitor Terminal"),
            Map.entry("planet_orbit_transfer_station_deploy_terminal", "Planet Orbit Transfer Station Deploy Terminal"),
            Map.entry("planet_orbit_transfer_station_monitor_terminal", "Planet Orbit Transfer Station Monitor Terminal"),
            Map.entry("probe_transceiver_terminal", "Probe Transceiver Terminal"),
            Map.entry("wireless_energy_request_terminal", "Wireless Energy Request Terminal"),
            Map.entry("botanic_metal_substrate", "Botanic Metal Substrate"),
            Map.entry("controlled_energy_transformer", "Controlled Energy Transformer"),
            Map.entry("draconic_mineral_substrate", "Draconic Mineral Substrate"),
            Map.entry("factory_subnet_controller", "Factory Subnet Controller"),
            Map.entry("hematic_polymer_substrate", "Hematic Polymer Substrate"),
            Map.entry("infinity_feedback_matrix", "Infinity Feedback Matrix"),
            Map.entry("infusion_failure_fragment", "Infusion Failure Fragment"),
            Map.entry("infusion_substrate", "Infusion Substrate"),
            Map.entry("monster_essence_catalyst", "Monster Essence Catalyst"),
            Map.entry("quantum_bridge_anchor", "Quantum Bridge Anchor"),
            Map.entry("sealed_migration_recovery_crate", "Sealed Migration Recovery Crate"),
            Map.entry("segmentation_fault_ingot", "Segmentation Fault Ingot"),
            Map.entry("terminal_preform", "Terminal Preform"),
            Map.entry("triple_domain_circuit", "Triple Domain Circuit")
    );

    /**
     * The research terminal is a dossier, not a bare tech-tree label. Stage
     * machines carry the main narrative; each industrial chain keeps one
     * representative dossier so the archive stays readable.
     */
    private static final Map<String, ResearchNarrative> STAGE_MACHINE_RESEARCH = Map.ofEntries(
            Map.entry("animal_power_millstone", narrative(
                    "You stand in an empty field with wood, stone, iron, and the first question of industry: how does effort become repeatable power?",
                    "Animal-Power Millstone connects the existing material base to the next energy-density step. Its research becomes available only after the prior stage has become a reliable part of the factory",
                    "Unlock the formula: Animal-Power Millstone. Youve got animal power in a replicable structure, Food, For the first time, the powder and the coarse material were able to reach the processing line in a stable manner. Its slow, But I let\"Manual\"First time back behind the machine. ",
                    "Industrial age, Start with a cow. ")),
            Map.entry("water_wheel", narrative(
                    "The current production line has reached the limit of mechanical. This research explains why Water Wheel is the next stable step",
                    "Water Wheel connects the existing material base to the next energy-density step. Its research becomes available only after the prior stage has become a reliable part of the factory",
                    "Unlock the formula: Water Wheel. The water starts day and night driving the grinding board and the early transmission line, The animal equipment can be moved to a support post. The factory has a class that doesnt need to be fed for the first time. ",
                    "The river wont sign, But itll be on time. ")),
            Map.entry("windmill_tower", narrative(
                    "The current production line has reached the limit of mechanical. This research explains why Windmill Tower is the next stable step",
                    "Windmill Tower connects the existing material base to the next energy-density step. Its research becomes available only after the prior stage has become a reliable part of the factory",
                    "Unlock the formula: Windmill Tower. Youve got a distributed power node separate from the river; Sunshine, The ridge and the open plains can be an extension of the early factory. ",
                    "The wind is not for anyone, Until you put a gear on it. ")),
            Map.entry("mechanical_gearbox", narrative(
                    "A grinder, Water and windmills can be turned, But theyre going too fast, Too slow, Or just when you need to twist it. Rotation alone is not the same as power; Industry needs to allocate speed and power to the right place. ",
                    "You started locking gears of different sizes into the same shell, Let every turn of the input end be re-interpreted. ",
                    "Unlock the formula: Mechanical Gearbox. Low-level power is gaining speed, Increased ability to twist and distribute, The original separate-war-making machine finally formed a moving network. ",
                    "The rotation is just the beginning; The ratio is control. ")),
            Map.entry("low_pressure_boiler", narrative(
                    "The current production line has reached the limit of steam. This research explains why Low-Pressure Boiler is the next stable step",
                    "Low-Pressure Boiler connects the existing material base to the next energy-density step. Its research becomes available only after the prior stage has become a reliable part of the factory",
                    "Unlock the formula: Low-Pressure Boiler. Vapour is no longer natural, Be a moving power medium; It feeds the steam machine, And youll be forced to respect the pressure. ",
                    "First whistle, It means the factory doesnt wait for the weather. ")),
            Map.entry("high_pressure_boiler", narrative(
                    "The low-pressure steam is already powering the equipment, But it still carries too little energy. The larger line needs higher temperatures, A thicker steel plate and a more secure border; You must decide whether you want to put more power in the same container. ",
                    "- Get the band up, Double valves and safe vents are no longer decorative. Theyre the ones that blew up from the blast\"Its just a matter of time before it happens\"Renumber as\"Its avoided\"Project language. ",
                    "Unlock the formula: High-Pressure Boiler. Steam can go through a step, The engine and the high load equipment finally had enough pressure; Meanwhile, The cost of losing control became clear for the first time. ",
                    "Pressure doesnt forgive luck. ")),
            Map.entry("steam_turbine", narrative(
                    "The boiler can already make steam, but steam escaping through a single nozzle is only heat and noise. A turbine gives that pressure a continuous rotary path",
                    "L3 Steam Turbine connects the existing material base to the next energy-density step. Its research becomes available only after the prior stage has become a reliable part of the factory",
                    "Unlock the formula: L3 Steam turbines. The steam is converted into a high-speed, continuous mechanical output, The early boilers are no longer just heat, And become the heart of the whole factory. ",
                    "Steam command, Turn around. ")),
            Map.entry("stirling_engine", narrative(
                    "The steam system put you under pressure, But I brought the boiler, Complexity of pipelines and fuel management. You started asking questions: If you dont let the work escape the machine,, Can we just go between the heat and the cold?, Turn the temperature differential into a reliable rotation?",
                    "Its a quiet, almost stubborn machine. It doesnt seek an instant explosion, Only heat and cold will sustain the border for a long time. ",
                    "Unlock the formula: Stirling Engine. Heat, The lava and cryogenic end is connected to a closed cycle, The temperature difference that was abandoned began to become a power source. ",
                    "As long as the two ends are different, The pistons have reason to keep going. ")),
            Map.entry("piston_combustion_engine", narrative(
                    "The current production line has reached the limit of combustion. This research explains why Piston Combustion Engine is the next stable step",
                    "Piston Combustion Engine connects the existing material base to the next energy-density step. Its research becomes available only after the prior stage has become a reliable part of the factory",
                    "Unlock the formula: Piston Combustion Engine. The first direct drive of refined fuel is the axis, Plants acquire high power density independent power units, And officially into the fuel industry. ",
                    "When the flames are locked in the air tank,, Start talking at the turn. ")),
            Map.entry("turbo_combustion_engine", narrative(
                    "Pistols are strong enough, But the infusion is still wasting the energy that comes from the outpour. You watch the hot air get out of the exhaust, I realized it could have pushed a turbine first, And then put more air back into the burner room. ",
                    "Pressure is not just stuffed into more air; Temperature, The blast and the lubrication will come back to you under higher pressure. ",
                    "Unlock the formula: Turbo Combustion Engine. The exhaust energy is recycled for pressure enhancement, Every drop of fuel can drive a larger load, The old piston can be converted to a stable auxiliary power. ",
                    "You shouldnt have left the factory for nothing. ")),
            Map.entry("gas_turbine", narrative(
                    "The current production line has reached the limit of combustion. This research explains why Gas Turbine is the next stable step",
                    "Gas Turbine connects the existing material base to the next energy-density step. Its research becomes available only after the prior stage has become a reliable part of the factory",
                    "Unlock the formula: Gas Turbine. High temperature gas is directly converted to large rotation output, Provides the first truly continuous fuel power for electricization and high-energy chemical plants. ",
                    "Burning is no longer an explosion, Its a river thats tamed. ")),
            Map.entry("thermoelectric_generator", narrative(
                    "Youve been burning things. Coal, Charcoal, Ethanol, Natural gas--The fuel is in your hands, Fire turns to steam, The steam changes are working. But the flames are just\"High temperature\"A form, And the heat itself is the core. If you heat up, while cooling, The temperature differential in the middle produces currents: No need for a burn room, Just one hot side, Its cold. ",
                    "You start studying the Sebek effect, Trying to make a technical power source of precision in the lab, And let the heat go through complex axles for the first time. ",
                    "Unlock the formula: Thermoelectric Generator. You built the first industrial-grade heat and power plant: Lava on the side, On the side is ice, Intermediate semiconductor module output stable FE. Its not efficient, But it proves that energy is everywhere, Its just that it hasnt been correctly extracted. ",
                    "The hot side is the flame, Cold head is ice, The middle is industrial blood. ")),
            Map.entry("dc_converter_station", narrative(
                    "The current production line has reached the limit of electric. This research explains why DC Converter Station is the next stable step",
                    "DC Converter Station connects the existing material base to the next energy-density step. Its research becomes available only after the prior stage has become a reliable part of the factory",
                    "Unlock the formula: DC Converter Station. You got a steady straight-flow power bus, Early generation units can be fed into the same network, The first power-driven devices finally have a reliable power supply. ",
                    "Lights are not flashes; The electricity is the way its sorted. ")),
            Map.entry("ac_substation_tower", narrative(
                    "Straight-stream bus suitable for close-range devices, Its hard to get power to a much farther factory. The longer the line, the longer it is, The harder it is to hide the loss and the pressure. Communication allows the voltage to be converted, And it allows energy to cross the entire plant for the first time. ",
                    "Insulation, The transformer and the protection relay must keep the high pressure in the position, Otherwise, a power line would become a source of risk for the entire plant. ",
                    "Unlock the formula: AC Substation Tower. High-voltage exchange grid set up, Telepower transmission, Centralized power generation and sub-district power supply is possible; Old currents can be converted to a steady and whole-stream assistive node. ",
                    "Electricity grid, Its a promise of remote sharing. ")),
            Map.entry("photovoltaic_matrix", narrative(
                    "The current production line has reached the limit of electric. This research explains why Photovoltaic Matrix is the next stable step",
                    "Photovoltaic Matrix connects the existing material base to the next energy-density step. Its research becomes available only after the prior stage has become a reliable part of the factory",
                    "Unlock the formula: Photovoltaic Matrix. The sunlight begins to be directly translated into FE, The power of the day is so much more than enough to keep it alive, Hydrogen and low loads provide a quiet base supply. ",
                    "The sun never pays for it, Just please, just head up and catch it. ")),
            Map.entry("solar_thermal_collector", narrative(
                    "The voltage is good for stabilizing power, Its hard to get the heat from the sun in its entirety. You decided not to turn light into electricity, Its a mirror and a conductor medium that concentrates it at a temperature that drives industrial reactions. ",
                    "Focus Precision, Thermal media and thermal resistance of the tube dictates that this is not a mirror, Its a hot plant that seals the day. ",
                    "Unlock the formula: Solar Thermal Collector. High temperature conductor heat fluids become a programmable heat source, At night, you can also continue to work on heat storage; Solar energy enters the heavy industry for the first time. ",
                    "Fold the day, For night work. ")),
            Map.entry("fission_reactor", narrative(
                    "The electrical grid has reached its material limit. To feed the new industry, the energy locked inside atomic nuclei must become a controlled process",
                    "Fission Reactor connects the existing material base to the next energy-density step. Its research becomes available only after the prior stage has become a reliable part of the factory",
                    "Unlock the formula: Fission Reactor. Controlled cracks turn into plants that provide a stable, large-scale supply FE, And start the nuclear fuel cycle at the same time, Radiation management and high-level cooling systems. ",
                    "Atoms still remember how stars begin. ")),
            Map.entry("breeder_reactor", narrative(
                    "Fuel consumption in general fission reactors, But neutrons can do more of that. You started to make the reactor more than power, And its also operationalizing the conversion of fertilizable materials into new nuclear fuel, Let each reaction leave the seeds of the next reaction. ",
                    "Neutron economy, Fuel reprocessing and cooling sufficiency must be established simultaneously; Its efficiency improvement, Its a test of engineering discipline. ",
                    "Unlock the formula: Breeder Reactor. Nuclear fuel cycle extended, Plutonium and additional fuel entering production line, Provide deeper fuel reserves for sustained nuclear energy and subsequent high-density processes. ",
                    "If the flames leave the seeds,, The fuel is no longer a consumable. ")),
            Map.entry("molten_salt_reactor", narrative(
                    "The current production line has reached the limit of nuclear. This research explains why Molten Salt Reactor is the next stable step",
                    "Molten Salt Reactor connects the existing material base to the next energy-density step. Its research becomes available only after the prior stage has become a reliable part of the factory",
                    "Unlock the formula: Melting salt reactor. Cycleable melted salt fuel and high temperature output into industrial systems, Nuclear power and chemical engineering, Direct coupling of heat and material recovery. ",
                    "When the fuel flows,, The reactor began to look like a line. ")),
            Map.entry("deuterium_fusion_reactor", narrative(
                    "The current production line has reached the limit of fusion_plasma. This research explains why Deuterium Fusion Reactor is the next stable step",
                    "Deuterium Fusion Reactor connects the existing material base to the next energy-density step. Its research becomes available only after the prior stage has become a reliable part of the factory",
                    "Unlock the formula: Deuterium Fusion Reactor. The first fusion energy line is lit, Its a super-high energy density, New electricity ceiling for cold and terminal materials. ",
                    "Stars are not distant objects; Its a machine that wont blink. ")),
            Map.entry("helium_fusion_reactor", narrative(
                    "The current production line has reached the limit of fusion_plasma. This research explains why Helium Fusion Reactor is the next stable step",
                    "Helium Fusion Reactor connects the existing material base to the next energy-density step. Its research becomes available only after the prior stage has become a reliable part of the factory",
                    "Unlock the formula: Helium Fusion Reactor. Helium-3 Fuel into magnetic restraint, The fusion energy is more stable in the precision of the manufacturing, Space and superconductor network. ",
                    "Clean flames, Still needs the most dirty work. ")),
            Map.entry("proton_accelerator", narrative(
                    "The fusion reaction has given you the HP plasma, But deeper materials and particle processes need to be precise, Repetitive high-energy beams. Youre no longer content with the particles collating, And its about determining what energy they use, Whats the focus?, What rhythms are on the target?. ",
                    "Vacuum cavity, Focused magnets and beams must be more reliable than the particles themselves, Otherwise, the higher energy will be in the wrong place. ",
                    "Unlock the formula: Proton Accelerator. High-energy proton beams are isotopes, Particle materials and deep nuclear process supply portals, The creation of atomic scales began to have its own tools. ",
                    "Under Atom, Precision is more rare than power. ")),
            Map.entry("tokamak_ring", narrative(
                    "The current production line has reached the limit of fusion_plasma. This research explains why Tokamak Ring is the next stable step",
                    "Tokamak Ring connects the existing material base to the next energy-density step. Its research becomes available only after the prior stage has become a reliable part of the factory",
                    "Unlock the formula: Tokamak Ring. The constant magnetic bindings become a reality, DT Fuel and high ground works are connected to the main line, Plants get a truly scalable fusion platform. ",
                    "Put the sun in the bottle, First learn not to touch the bottle wall. ")),
            Map.entry("laser_fusion_chamber", narrative(
                    "The current production line has reached the limit of fusion_plasma. This research explains why Laser Fusion Chamber is the next stable step",
                    "Laser Fusion Chamber connects the existing material base to the next energy-density step. Its research becomes available only after the prior stage has become a reliable part of the factory",
                    "Unlock the formula: Laser Fusion Chamber. Irradiated binding fusion provides pulse-based ultra-high power output, The extreme material treatment and high-grade energy reserves were opened. ",
                    "Theres not enough light; All light must be agreed in the same moment. ")),
            Map.entry("muon_generator", narrative(
                    "The current production line has reached the limit of exotic_field. This research explains why Muon Generator is the next stable step",
                    "Muon Generator connects the existing material base to the next energy-density step. Its research becomes available only after the prior stage has become a reliable part of the factory",
                    "Unlock the formula: Muon Generator. The insects enter the final material line, For deep nuclear conversion, The pre-exposure and extreme detection of the ecstasy provides new response tools. ",
                    "Some particles are too short, Short enough to change fate. ")),
            Map.entry("strange_matter_compressor", narrative(
                    "High-energy particles touch the abnormal state, But theyre still too thin, Not usable as engineering material. You need extreme pressure and field restraint, Compressing the material that should not have been stable into a portable, Moveable expulsive. ",
                    "This step is not allowed to leak. The normal container is not functioning. It was an accident, The geisha container is inoperable, which means the rules themselves leave the factory. ",
                    "Unlock the formula: Strange Matter Compressor. The excavator of the strange material is solidified into the core of the final machine in the next layer, Material works into unknown areas. ",
                    "When density exceeds common sense, The container must also be beyond common sense. ")),
            Map.entry("degenerate_matter_generator", narrative(
                    "The current production line has reached the limit of exotic_field. This research explains why Degenerate Matter Generator is the next stable step",
                    "Degenerate Matter Generator connects the existing material base to the next energy-density step. Its research becomes available only after the prior stage has become a reliable part of the factory",
                    "Unlock the formula: Degenerate Matter Generator. High density and materials to gravity, Generic base for dimensions and end-end structures, The traditional metallurgical has lost its definition here. ",
                    "When the matter is squeezed without a crack, The quantum rules are taking over the support. ")),
            Map.entry("antimatter_collector", narrative(
                    "The current production line has reached the limit of spacetime_quantum. This research explains why Antimatter Collector is the next stable step",
                    "Antimatter Collector connects the existing material base to the next energy-density step. Its research becomes available only after the prior stage has become a reliable part of the factory",
                    "Unlock the formula: Antimatter Collector. Antimatters are stabilized and sent to final energy and reaction chains, Extremist advance, Energy crystallization and high-dimensional engineering provide key media. ",
                    "The most expensive fuel, Not even a touch. ")),
            Map.entry("casimir_extractor", narrative(
                    "The current production line has reached the limit of spacetime_quantum. This research explains why Casimir Extractor is the next stable step",
                    "Casimir Extractor connects the existing material base to the next energy-density step. Its research becomes available only after the prior stage has become a reliable part of the factory",
                    "Unlock the formula: Casimir Extractor. A vacuum can enter the line with a Casmir crystal, Negative energy, The first repertoire of replicable materials was obtained from the dimensions folding and terminal works. ",
                    "The vacuum is not silent; Its just talking on a smaller scale. ")),
            Map.entry("singularity_generator", narrative(
                    "The current production line has reached the limit of spacetime_quantum. This research explains why Singularity Generator is the next stable step",
                    "Singularity Generator connects the existing material base to the next energy-density step. Its research becomes available only after the prior stage has become a reliable part of the factory",
                    "Unlock the formula: Oddspot. Micro-chips and their high-density field outputs are integrated into the final network, To a giant structure, The core components of the time and space engineering and high-dimensional energy supply. ",
                    "Put the infinite in front of the container, Learn to fear the container first. ")),
            Map.entry("void_energy_siphon", narrative(
                    "The current production line has reached the limit of void_field. This research explains why Void Energy Siphon is the next stable step",
                    "Void Energy Siphon connects the existing material base to the next energy-density step. Its research becomes available only after the prior stage has become a reliable part of the factory",
                    "Unlock the formula: Void Energy Siphon. The void can be imported into the high-end final formulation, become a time and space structure, Zero-empty materials and stable supply of final engines. ",
                    "Nothing is nothing; Its something thats not allowed to exist. ")),
            Map.entry("cosmic_gate", narrative(
                    "The current production line has reached the limit of spacetime_quantum. This research explains why Cosmic Gate is the next stable step",
                    "Cosmic Gate connects the existing material base to the next energy-density step. Its research becomes available only after the prior stage has become a reliable part of the factory",
                    "Unlock the formula: Cosmic Gate. Cross-regional, The interface between logistics and exploration across dimensions and even across stars was created, The final industry has a real space extension. ",
                    "Distance is just a material that has not been properly folded. ")),
            Map.entry("nihility_engine", narrative(
                    "The current production line has reached the limit of void_field. This research explains why Nihility Engine is the next stable step",
                    "Nihility Engine connects the existing material base to the next energy-density step. Its research becomes available only after the prior stage has become a reliable part of the factory",
                    "Unlock the formula: Nihility Engine. The absence of field output is the energy support for the last few final types of material and protection structures, The factory began to touch the back of the physical rules. ",
                    "Not every power comes from the existence of the world. ")),
            Map.entry("genesis_core", narrative(
                    "The previous machine controlled the substance, Energy, Particle and time field. The last research inquiry: The basic constant that sustains all of this, Can it be engineered??The core of creation is not the shortcut to making everything, Its a crystal that allows you to reschedule in a tiny area. ",
                    "Each input is from all previous industrial history. No old machine, Accumulation of old materials and old mistakes, The core is just a shell that wont respond. ",
                    "Unlock the formula: Genesis Core. Controlled constant crystal, The final energy and final synthesis route are open; Youre not just using the world anymore, And start rewriting it within the defined boundaries. ",
                    "Genesis is not a miracle, Its a controlled condition. "))
    );

    private final boolean chinese;
    private final Map<String, String> authoredChineseOverrides;
    private final Map<String, String> knownChineseNames = new LinkedHashMap<>();

    public ModLanguageProvider(PackOutput output, String locale) {
        super(output, UltraTech.MODID, locale);
        // Keep existing locale file paths compatible with resource packs, but
        // never regenerate translated display text or load legacy overrides.
        this.chinese = false;
        this.authoredChineseOverrides = Map.of();
    }

    @Override
    protected void addTranslations() {
        add("gui.ultratech.tank_r2.sides", "Sides");
        add("gui.ultratech.instrument.paused", "Paused");
        add("gui.ultratech.instrument.paused.detail", "Waiting for the configured redstone signal.");
        add("gui.ultratech.electrolyzer.short.paused", "Paused");
        add("gui.ultratech.electrolyzer.paused", "Waiting for the configured redstone signal.");
        add("gui.ultratech.ports.title", "Ports");
        add("gui.ultratech.ports.tab", "I/O");
        add("gui.ultratech.ports.items", "Items");
        add("gui.ultratech.ports.fluids", "Fluids");
        add("gui.ultratech.ports.default", "Default");
        add("gui.ultratech.ports.input", "Input");
        add("gui.ultratech.ports.output", "Output");
        add("gui.ultratech.ports.closed", "Closed");
        add("gui.ultratech.ports.pull", "Auto pull");
        add("gui.ultratech.ports.push", "Auto push");
        add("gui.ultratech.ports.on", "On");
        add("gui.ultratech.ports.off", "Off");
        add("gui.ultratech.ports.signal", "Signal");
        add("gui.ultratech.ports.ignore", "Ignore");
        add("gui.ultratech.ports.high", "High");
        add("gui.ultratech.ports.low", "Low");
        add("gui.ultratech.ports.help", "World directions. Configure items and fluids separately. FE is unchanged.");
        add("gui.ultratech.ports.face", "%s: %s. Click to cycle. Default keeps the original passive port.");
        add("gui.ultratech.ports.pull_help", "Pull matching ingredients from adjacent storage on explicit input faces only.");
        add("gui.ultratech.ports.push_help", "Send products into adjacent storage on explicit output faces only.");
        add("gui.ultratech.ports.signal_help", "High requires power; Low requires no power. Pauses work and automatic transfers, not external ports.");
        add("gui.ultratech.ports.down", "Down");
        add("gui.ultratech.ports.up", "Up");
        add("gui.ultratech.ports.north", "North");
        add("gui.ultratech.ports.south", "South");
        add("gui.ultratech.ports.west", "West");
        add("gui.ultratech.ports.east", "East");
        add("gui.ultratech.tank_r2.no_fluid", "No fluid");
        add("gui.ultratech.tank_r2.capacity", "of %s");
        add("gui.ultratech.tank_r2.pick", "Pick a side");
        add("gui.ultratech.tank_r2.world_axes", "World axes");
        add("gui.ultratech.tank_r2.face", "%s (%s)");
        add("gui.ultratech.tank_r2.config_help", "Side configuration. Click to open or close. Colors summarize the six world faces.");
        add("gui.ultratech.tank_r2.narrow", "Enlarge the game window to open side configuration.");
        add("gui.ultratech.tank_r2.side_tooltip", "%s: %s. Click to cycle. A maintenance wrench can also change a face in the world.");
        add("gui.ultratech.tank_r1.empty", "Empty");
        add("gui.ultratech.tank_r1.idle", "Idle");
        add("gui.ultratech.tank_r1.full", "Full");
        add("gui.ultratech.tank_r1.filling", "Filling");
        add("gui.ultratech.tank_r1.draining", "Draining");
        add("gui.ultratech.tank_r1.flowing", "Flowing");
        add("gui.ultratech.tank_r1.sealed", "Sealed");
        add("gui.ultratech.tank_r1.in", "IN");
        add("gui.ultratech.tank_r1.out", "OUT");
        add("gui.ultratech.tank_r1.cycle", "Click to cycle side mode.");
        add("top.ultratech.conduit_bundle.installed", "Installed: %s / %s");
        add("gui.ultratech.electrolyzer.water", "Water");
        add("fluid_type.ultratech.chlor_alkali_hydrogen", "Chlor-alkali Hydrogen");
        add("fluid_type.ultratech.electrochemical_oxygen", "Electrochemical Oxygen");
        add("gui.ultratech.electrolyzer.hydrogen", "Hydrogen");
        add("gui.ultratech.electrolyzer.oxygen", "Oxygen");
        add("gui.ultratech.electrolyzer.running", "Running");
        add("gui.ultratech.electrolyzer.waiting", "Awaiting input");
        add("gui.ultratech.electrolyzer.no_power", "No power");
        add("gui.ultratech.electrolyzer.blocked", "Output blocked");
        add("gui.ultratech.electrolyzer.recipe_missing", "Recipe unavailable");
        add("gui.ultratech.electrolyzer.amount", "%s mB");
        add("gui.ultratech.electrolyzer.ticks", "%s ticks");
        add("gui.ultratech.electrolyzer.recipe", "%s mB water -> %s H2 + %s O2");
        add("gui.ultratech.electrolyzer.demand", "%s FE/t");
        add("gui.ultratech.electrolyzer.buffers", "Shared item buffers");
        add("gui.ultratech.electrolyzer.input_tanks", "Input tanks (live server values)");
        add("gui.ultratech.electrolyzer.output_tanks", "Output tanks (live server values)");
        add("gui.ultratech.electrolyzer.empty", "Empty");
        add("gui.ultratech.electrolyzer.tank", "Tank %s: %s - %s / %s mB");
        add("gui.ultratech.electrolyzer.group_note", "Gauge capacity covers occupied tanks of this fluid.");
        add("gui.ultratech.electrolyzer.reserve_note", "Empty reserves are shared between output products.");
        add("gui.ultratech.electrolyzer.buffer_note", "Shared inventory slots; the standard water electrolysis recipe uses no items.");
        add("gui.ultratech.electrolyzer.short.running", "Running");
        add("gui.ultratech.electrolyzer.short.waiting", "No input");
        add("gui.ultratech.electrolyzer.short.no_power", "No power");
        add("gui.ultratech.electrolyzer.short.blocked", "Blocked");
        add("gui.ultratech.electrolyzer.short.recipe_missing", "No data");
        add("gui.ultratech.electrolyzer.in_tag", "IN");
        add("gui.ultratech.instrument.running", "Running");
        add("gui.ultratech.instrument.waiting", "Standby");
        add("gui.ultratech.instrument.blocked", "Blocked");
        add("gui.ultratech.instrument.no_power", "Low power");
        add("gui.ultratech.instrument.cycle", "Cycle");
        add("gui.ultratech.instrument.tank", "Tank %s: %s");
        add("gui.ultratech.instrument.amount", "%s / %s mB");
        add("gui.ultratech.instrument.running.detail", "Processing at %s FE/t.");
        add("gui.ultratech.instrument.waiting.detail", "Waiting for a matching batch.");
        add("gui.ultratech.instrument.blocked.detail", "Clear the output buffers to resume.");
        add("gui.ultratech.instrument.no_power.detail", "Not enough FE for the next tick.");
        add("gui.ultratech.centrifuge.waiting", "Standby");
        add("gui.ultratech.centrifuge.no_power", "Low power");
        add("gui.ultratech.centrifuge.running", "Running");
        add("gui.ultratech.centrifuge.blocked", "Blocked");
        add("gui.ultratech.centrifuge.waiting.detail", "Waiting for a valid input batch.");
        add("gui.ultratech.centrifuge.no_power.detail", "Not enough FE for the next tick.");
        add("gui.ultratech.centrifuge.running.detail", "Processing at %s FE/t.");
        add("gui.ultratech.centrifuge.blocked.detail", "Clear the output buffers to resume.");
        add("gui.ultratech.centrifuge.cycle", "Cycle");
        add("gui.ultratech.centrifuge.shield", "Shield");
        add("gui.ultratech.centrifuge.dose", "Dose");
        add("gui.ultratech.electrolyzer.out_tag", "OUT");
        add("gui.ultratech.electrolyzer.reaction_cell", "Electrolysis cell - recipe progress");
        add("gui.ultratech.electrolyzer.recipe_input", "Input: %s mB %s");
        add("gui.ultratech.electrolyzer.recipe_output", "Output: %s mB %s");
        add("gui.ultratech.electrolyzer.group_amount", "Stored group: %s / %s mB");
        add("gui.ultratech.electrolyzer.aggregate_warning", "Output blocked; the affected tank is not diagnosed.");
        add("gui.ultratech.electrolyzer.minimum_fill_note", "Nonempty display minimum: 2 px; exact amounts above.");
        add("gui.ultratech.electrolyzer.energy_note", "FE/t is nominal demand, not the live draw rate.");
        add("gui.ultratech.electrolyzer.motion_note", "Motion indicates activity, not measured throughput.");
        jeiProgressionTranslations();
        ADVANCEMENTS.forEach((id, text) -> {
            add("advancements.ultratech." + id + ".title", chinese ? text.zhTitle() : text.enTitle());
            add("advancements.ultratech." + id + ".description", chinese ? text.zhDescription() : text.enDescription());
        });
        machineGuiTranslations();
        industrialLoopTranslations();
        industrialIntegrationTranslations();
        novaPresentationTranslations();
        spiralProgressionTranslations();
        progressionAuditTranslations();
        ruinTranslations();
        superconductingFactoryTranslations();
        scifiMegastructureTranslations();
        conceptMachineTranslations();
        cosmicMegamachineTranslations();
        electrochemistryTranslations();
        nanoCryogenicTranslations();
        opticsTranslations();
        advancedIndustryTranslations();
        midgameIndustryTranslations();
        infrastructureIndustryTranslations();
        materialProcessingTranslations();
        fluidDynamicsTranslations();
        easterEggTranslations();
        runtimeLanguageCoverageTranslations();
        extendedAgricultureFusionTranslations();
        completeRegisteredBlockTranslations();
        completeRegisteredItemTranslations();
    }

    @Override
    public void add(String key, String value) {
        if (!emittedKeys.add(key)) {
            throw new IllegalStateException("Duplicate UltraTech language key: " + key);
        }
        String resolvedValue = chinese ? authoredChineseOverrides.getOrDefault(key, value) : value;
        if (chinese && (key.startsWith("block." + UltraTech.MODID + ".")
                || key.startsWith("item." + UltraTech.MODID + ".")
                || key.startsWith("container." + UltraTech.MODID + "."))) {
            knownChineseNames.putIfAbsent(key.substring(key.lastIndexOf('.') + 1), resolvedValue);
        }
        super.add(key, resolvedValue);
    }

    /**
     * The authored language file holds reviewed names for legacy registrations
     * and irregular industrial terms. DataGen must preserve those reviews
     * instead of rebuilding an English-looking name from a registry id.
     */
    private static Map<String, String> loadAuthoredChineseOverrides() {
        Path relativePath = Path.of("src", "main", "resources", "assets", UltraTech.MODID, "lang", "zh_cn.json");
        Path file = locateProjectFile(relativePath);
        if (file == null) {
            throw new IllegalStateException("Missing authored Chinese language file above "
                    + Path.of("").toAbsolutePath() + ": " + relativePath);
        }

        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
            Map<String, String> overrides = new LinkedHashMap<>();
            root.entrySet().forEach(entry -> {
                if (entry.getValue().isJsonPrimitive() && entry.getValue().getAsJsonPrimitive().isString()) {
                    overrides.put(entry.getKey(), entry.getValue().getAsString());
                }
            });
            return Collections.unmodifiableMap(overrides);
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to read authored Chinese language file: "
                    + file.toAbsolutePath(), exception);
        }
    }

    private static Path locateProjectFile(Path relativePath) {
        for (Path directory = Path.of("").toAbsolutePath(); directory != null; directory = directory.getParent()) {
            Path candidate = directory.resolve(relativePath);
            if (Files.isRegularFile(candidate)) {
                return candidate;
            }
        }
        return null;
    }

    private void easterEggTranslations() {
        add("item.ultratech.old_gear", text("Old Gear", "Old Gear"));
        add("item.ultratech.void_potato", text("Void Potato", "Void Potato"));
        add("item.ultratech.void_note", text("Void Courier Note", "Void Courier Note"));
        add("item.ultratech.mini_black_hole_replica", text("Miniature Black Hole Replica", "Miniature Black Hole Replica"));
        add("item.ultratech.void_delivery_receipt", text("Void Courier Receipt", "Void Courier Receipt"));
        add("item.ultratech.distilled_cactus_juice", text("Distilled Cactus Juice", "Distilled Cactus Juice"));
        add("item.ultratech.charred_cactus_slice", text("Charred Cactus Slice", "Charred Cactus Slice"));
        add("item.ultratech.cat_ore", text("Cat Ore", "Cat Ore"));
        add("item.ultratech.fluffy_coil", text("Fluffy Coil", "Fluffy Coil"));
        add("item.ultratech.not_found_ingot", text("404 Not Found Ingot", "404 Not Found Ingot"));
        add("item.ultratech.segmentation_fault_ingot", text("Segmentation Fault Ingot", "Segmentation Fault Ingot"));
        add("item.ultratech.old_version_part", text("Legacy Part", "Legacy Part"));
        add("item.ultratech.perfect_calculator", text("Perfect Calculator", "Perfect Calculator"));
        add("item.ultratech.signal_flare", text("Signal Flare", "Signal Flare"));
        add("item.ultratech.mantle_coat", text("Mantle Coat", "Mantle Coat"));
        add("item.ultratech.mantle_logistics_note", text("Mantle Logistics Note", "Mantle Logistics Note"));

        add("block.ultratech.steam_cactus", text("Steam Cactus", "Steam Cactus"));
        add("block.ultratech.charred_cactus", text("Charred Cactus", "Charred Cactus"));
        add("block.ultratech.bugged_machine", text("Programming Error Block", "Programming Error Block"));
        add("block.ultratech.legacy_tech_wreck", text("Legacy Technology Wreck", "Legacy Technology Wreck"));
        add("block.ultratech.wild_calculator", text("Wild Calculator", "Wild Calculator"));
        add("block.ultratech.cat_ore_block", text("Cat Ore Block", "Cat Ore Block"));
        add("block.ultratech.cat_paw_print", text("Cat Paw Print", "Cat Paw Print"));
        add("block.ultratech.mantle_cargo_crate", text("Mantle Cargo Crate", "Mantle Cargo Crate"));
        add("block.ultratech.industrial_ruin_console", text("Damaged Industrial Console", "Damaged Industrial Console"));
        add("block.ultratech.rusty_safe", text("Rusty Safe", "Rusty Safe"));
        add("block.ultratech.abandoned_mining_robot", text("Abandoned Mining Robot", "Abandoned Mining Robot"));
        add("entity.ultratech.gear_mouse", text("Gear Mouse", "Gear Mouse"));
        add("entity.ultratech.industrial_cat", text("Industrial Cat", "Industrial Cat"));
        add("entity.ultratech.pipe_ghost", text("Pipe Ghost", "Pipe Ghost"));

        add("message.ultratech.easter_egg.cactus_taunt", text("You drank my juice! Hahaha!", "You drank my juice! Hahaha!"));
        add("message.ultratech.easter_egg.charred_cactus_ready", text("The cactus answers with a spark.", "The cactus answers with a spark"));
        add("message.ultratech.easter_egg.void_receipt", text("Your order was delivered in 3.141592653589793 cosmic cycles.",
                "Your order was delivered in 3.141592653589793 cosmic cycles"));
        add("message.ultratech.easter_egg.mantle_drop", text("Mantle logistics has dropped a crate nearby.", "Mantle logistics has dropped a crate nearby"));
        add("message.ultratech.easter_egg.legacy_wreck", text("This machine was retired. Please upgrade to Industrial Age 2.0.",
                "This machine was retired. Please upgrade to Industrial Age 2.0"));
        add("message.ultratech.easter_egg.legacy_found", text("A legacy machine fragment surfaced from the rock.", "A legacy machine fragment surfaced from the rock"));
        add("message.ultratech.easter_egg.calculator_result", text("Calculator result: %s", "Calculator result: %s"));
        add("message.ultratech.easter_egg.pipe_knock", text("You hear a faint knock inside the pipe wall.",
                "You hear a faint knock inside the pipe wall"));
        add("message.ultratech.easter_egg.industrial_cat_arrived", text("An industrial cat settled onto a warm machine casing.",
                "An industrial cat settled onto a warm machine casing"));
        add("message.ultratech.easter_egg.ruin_console", text("Last log: anomaly found. Then we went on vacation. Good luck.",
                "Last log: anomaly found. Then we went on vacation. Good luck"));
        add("message.ultratech.easter_egg.rusty_safe", text("There is nothing here. Welcome to the industrial ruin.",
                "There is nothing here. Welcome to the industrial ruin"));
        add("message.ultratech.easter_egg.mining_robot", text("I... I used to be able to walk.",
                "I... I used to be able to walk"));
    }

    /**
     * Fixed UI and transition keys are not associated with registry entries,
     * so they are explicitly kept in the DataGen language source.
     */
    private void runtimeLanguageCoverageTranslations() {
        addIfAbsent("gui.ultratech.cryogenic.structure_required",
                text("Insulated cryogenic multiblock structure required", "Insulated cryogenic multiblock structure required"));
        addIfAbsent("message.ultratech.space_transition.overworld_missing",
                text("The Overworld is unavailable; return transition cancelled.", "The Overworld is unavailable; return transition cancelled"));

        addIfAbsent("gui.ultratech.star_chart_marker.targets", text("Targets", "Targets"));
        addIfAbsent("gui.ultratech.star_chart_marker.details", text("Marker Details", "Marker Details"));
        addIfAbsent("gui.ultratech.star_chart_marker.text", text("Marker Text", "Marker Text"));
        addIfAbsent("gui.ultratech.star_chart_marker.color", text("Marker Color", "Marker Color"));
        addIfAbsent("gui.ultratech.star_chart_marker.input", text("Enter marker text", "Enter marker text"));
        addIfAbsent("gui.ultratech.star_chart_marker.save", text("Save", "Save"));
        addIfAbsent("gui.ultratech.star_chart_marker.clear", text("Clear", "Clear"));
        addIfAbsent("gui.ultratech.star_chart_marker.slot", text("Slot %s", "Slot %s"));
        addIfAbsent("gui.ultratech.star_chart_marker.empty", text("(empty)", "(empty)"));
        addIfAbsent("container.ultratech.star_chart_marker_terminal",
                text("Star Chart Marker Terminal", "Star Chart Marker Terminal"));

        addIfAbsent("item.ultratech.knowledge_book", text("Knowledge Book", "Knowledge Book"));
        addIfAbsent("item.ultratech.knowledge_book.named", text("Knowledge Book: %s", "Knowledge Book: %s"));
        addIfAbsent("tooltip.ultratech.knowledge_book.topic", text("Subject: %s", "Subject: %s"));
        addIfAbsent("tooltip.ultratech.knowledge_book.use",
                text("Right-click to record this knowledge in your personal library.", "Right-click to record this knowledge in your personal library"));
        addIfAbsent("tooltip.ultratech.knowledge_book.scan",
                text("Scanner Terminal: extract 5% research credit for your next stage.", "Scanner Terminal: extract 5%% research credit for your next stage"));
        addIfAbsent("tooltip.ultratech.knowledge_book.invalid", text("Invalid knowledge record", "Invalid knowledge record"));
        addIfAbsent("message.ultratech.knowledge_book.invalid", text("This knowledge book contains an invalid record.", "This knowledge book contains an invalid record"));
        addIfAbsent("message.ultratech.knowledge_book.already_learned", text("You already know %s.", "You already know %s"));
        addIfAbsent("message.ultratech.knowledge_book.learned", text("Recorded %s in your knowledge library.", "Recorded %s in your knowledge library"));
        addIfAbsent("message.ultratech.knowledge_book.early_research_opened",
                text("Early research synchronized through Stage %s; the next research is now available.",
                        "Early research synchronized through Stage %s; the next research is now available"));

        addIfAbsent("gui.ultratech.research_table.assemble_hint",
                text("Write random knowledge: 8 same-stage fragments + one blank knowledge book.", "Write random knowledge: 8 same-stage fragments + one blank knowledge book"));
        addIfAbsent("gui.ultratech.research_table.status.8",
                text("Knowledge was written into the book slot.", "Knowledge was written into the book slot"));

        addIfAbsent("gui.ultratech.scanner_terminal.knowledge_book", text("Knowledge Book", "Knowledge Book"));
        addIfAbsent("gui.ultratech.scanner_terminal.buffer", text("Buffer", "Cache"));
        addIfAbsent("gui.ultratech.scanner_terminal.monitor_knowledge",
                text("Early Knowledge Digitizer", "Early Knowledge Digitizer"));
        addIfAbsent("gui.ultratech.scanner_terminal.monitor_credit",
                text("Research credit: +5%% toward Stage %s", "Research credit: +5%% toward Stage %s"));
        addIfAbsent("gui.ultratech.scanner_terminal.knowledge_scan_hint",
                text("Consume the knowledge book and write 5% of the next stage's research cost into your compute buffer.",
                        "Consume the knowledge book and write 5%% of the next stages research cost into your compute buffer"));
        addIfAbsent("gui.ultratech.scanner_terminal.status.8", text("The knowledge book record is invalid.", "The knowledge book record is invalid"));
        addIfAbsent("gui.ultratech.scanner_terminal.status.9",
                text("Research compute buffer is full; spend or expand it first.", "Research compute buffer is full; spend or expand it first"));
        addIfAbsent("gui.ultratech.scanner_terminal.status.10",
                text("Knowledge digitized: +5% next-stage research credit.", "Knowledge digitized: +5% next-stage research credit"));

        addIfAbsent("multiblock.ultratech.requirement.basic_machine_casing",
                text("Basic Machine Casing", "Basic Machine Casing"));
        addIfAbsent("multiblock.ultratech.requirement.integrated_machine_casing",
                text("Integrated Machine Casing", "Integrated Machine Casing"));
        addIfAbsent("multiblock.ultratech.requirement.heavy_machine_casing",
                text("Heavy Industrial Steel Machine Casing", "Heavy Industrial Steel Machine Casing"));
        addIfAbsent("multiblock.ultratech.requirement.quantum_machine_casing",
                text("Quantum Machine Casing", "Quantum Machine Casing"));
        addIfAbsent("multiblock.ultratech.requirement.spacetime_machine_casing",
                text("Spacetime Machine Casing", "Spacetime Machine Casing"));
        addIfAbsent("multiblock.ultratech.requirement.cosmic_machine_casing",
                text("Cosmic Machine Casing", "Cosmic Machine Casing"));
        addIfAbsent("multiblock.ultratech.requirement.void_machine_casing",
                text("Void Machine Casing", "Void Machine Casing"));
        addIfAbsent("multiblock.ultratech.requirement.nihility_machine_casing",
                text("Nihility Machine Casing", "Nihility Machine Casing"));
        addIfAbsent("multiblock.ultratech.requirement.heavy_energy_hatch",
                text("Heavy Energy Input Hatch", "Heavy Energy Input Hatch"));
        addIfAbsent("multiblock.ultratech.requirement.heavy_fluid_hatch",
                text("Heavy Fluid Input Hatch", "Heavy Fluid Input Hatch"));
        addIfAbsent("multiblock.ultratech.requirement.heavy_fluid_output_hatch",
                text("Heavy Fluid Output Hatch", "Heavy Fluid Output Hatch"));
        addIfAbsent("multiblock.ultratech.requirement.heavy_item_input_hatch",
                text("Heavy Item Input Hatch", "Heavy Item Input Hatch"));
        addIfAbsent("multiblock.ultratech.requirement.heavy_item_output_hatch",
                text("Heavy Item Output Hatch", "Heavy Item Output Hatch"));

        addIfAbsent("gui.ultratech.star_chart_marker.color.red", text("Red", "Red"));
        addIfAbsent("gui.ultratech.star_chart_marker.color.blue", text("Blue", "Blue"));
        addIfAbsent("gui.ultratech.star_chart_marker.color.green", text("Green", "Green"));
        addIfAbsent("gui.ultratech.star_chart_marker.color.yellow", text("Yellow", "Yellow"));
        addIfAbsent("gui.ultratech.star_chart_marker.color.purple", text("Purple", "Purple"));
        addIfAbsent("gui.ultratech.star_chart_marker.color.white", text("White", "White"));
    }

    private void machineGuiTranslations() {
        add("gui.ultratech.machine.energy", text("Energy: %s / %s FE", "Energy: %s / %s FE"));
        add("gui.ultratech.machine.progress", text("Progress: %s%%", "Progress: %s%%"));
        add("gui.ultratech.machine.input_state", text("Input state", "Input state"));
        add("gui.ultratech.machine.output_state", text("Output state", "Output state"));
        add("gui.ultratech.machine.maintenance_state", text("Maintenance state", "Maintenance state"));
        add("gui.ultratech.machine.primary_metric", text("Primary metric", "Primary metric"));
        add("gui.ultratech.machine.secondary_metric", text("Secondary metric", "Secondary metric"));
        add("gui.ultratech.machine.output", text("Output", "Output"));
        add("gui.ultratech.machine.maintenance", text("Maintenance", "Maintenance"));
        add("gui.ultratech.machine.connection", text("Network connection", "Network connection"));

        add("gui.ultratech.turbine.pressure", text("Steam pressure: %s kPa", "Steam pressure: %s kPa"));
        add("gui.ultratech.turbine.blade_temperature", text("Blade temperature: %s C", "Blade temperature: %s C"));
        add("gui.ultratech.fission.neutron_flux", text("Neutron flux: %s", "Neutron flux: %s"));
        add("gui.ultratech.tokamak.plasma_temperature", text("Plasma temperature: %s MK", "Plasma temperature: %s MK"));
    }

    private void industrialLoopTranslations() {
        add("jei.ultratech.industrial_loop", text("Industrial Loop", "Industrial Loop"));
        add("jei.ultratech.industrial_loop.energy_cost", text("Cost: %s FE", "Cost: %s FE"));
        add("jei.ultratech.industrial_loop.catalyst_consumed", text("Catalyst consumed", "Catalyst consumed"));
        add("jei.ultratech.industrial_loop.catalyst_reusable", text("Reusable catalyst", "Reusable catalyst"));

        loopTranslation("biomass.pyrolysis", "Biomass Pyrolysis", "Biomass Pyrolysis",
                "Convert lignin-rich biomass into biochar while recovering pyrolysis gas.",
                "Convert lignin-rich biomass into biochar while recovering pyrolysis gas",
                "Requires a controlled oxygen-poor pyrolysis loop.",
                "Requires a controlled oxygen-poor pyrolysis loop");
        loopTranslation("biomass.activation", "Biochar Activation", "Biochar Activation",
                "Activate recovered biochar with high-pressure steam for reuse in filtration.",
                "Activate recovered biochar with high-pressure steam for reuse in filtration",
                "Requires a high-pressure steam activation loop.",
                "Requires a high-pressure steam activation loop");
        loopTranslation("metal_recovery.titanium_scrap_reclaim", "Titanium Scrap Reclaim", "Titanium Scrap Reclaim",
                "Recover reusable titanium from alloy scrap and isolate furnace slag.",
                "Recover reusable titanium from alloy scrap and isolate furnace slag",
                "Requires a high-temperature reduction and slag separation loop.",
                "Requires a high-temperature reduction and slag separation loop");
        loopTranslation("metal_recovery.slag_recovery", "Slag Recovery", "Slag Recovery",
                "Concentrate residual iron from blast-furnace slag for re-smelting.",
                "Concentrate residual iron from blast-furnace slag for re-smelting",
                "Requires mineral recovery before re-smelting.",
                "Requires mineral recovery before re-smelting");
        loopTranslation("metal_recovery.iron_remelt", "Iron Dust Re-smelt", "Iron Dust Re-smelt",
                "Return recovered iron dust to ingots with a carbon reductant.",
                "Return recovered iron dust to ingots with a carbon reductant",
                "Requires a consumable carbon reductant.",
                "Requires a consumable carbon reductant");
        loopTranslation("petrochemistry.crude_fractionation", "Crude Fractionation", "Crude Fractionation",
                "Separate crude oil into a light naphtha stream and heavy-oil stream.",
                "Separate crude oil into a light naphtha stream and heavy-oil stream",
                "Requires a staged atmospheric fractionation loop.",
                "Requires a staged atmospheric fractionation loop");
        loopTranslation("petrochemistry.naphtha_cracking", "Naphtha Cracking", "Naphtha Cracking",
                "Crack light naphtha into ethylene and reusable cracked gas.",
                "Crack light naphtha into ethylene and reusable cracked gas",
                "Requires a reusable petrochemical catalyst.",
                "Requires a reusable petrochemical catalyst");
        loopTranslation("petrochemistry.heavy_oil_coking", "Heavy Oil Coking", "Heavy Oil Coking",
                "Convert heavy oil into petroleum coke while recovering asphalt.",
                "Convert heavy oil into petroleum coke while recovering asphalt",
                "Requires a delayed-coking thermal loop.",
                "Requires a delayed-coking thermal loop");
        loopTranslation("recovery.black_liquor_reclaim", "Black Liquor Recovery", "Black Liquor Recovery",
                "Recover process water and carbon feed from paper black liquor.",
                "Recover process water and carbon feed from paper black liquor",
                "Recovery returns less material than the primary pulp route.",
                "Recovery returns less material than the primary pulp route");
        loopTranslation("recovery.endgame_matter_reclaim", "Endgame Matter Recovery", "Endgame Matter Recovery",
                "Recombine waste particles and dimensional fragments into a reusable crystal feed.",
                "Recombine waste particles and dimensional fragments into a reusable crystal feed",
                "Requires entropy-reduction-grade energy and cannot exceed primary-route efficiency.",
                "Requires entropy-reduction-grade energy and cannot exceed primary-route efficiency");
    }

    private void industrialIntegrationTranslations() {
        add("jei.ultratech.industrial_link", text("Industrial Links", "Industrial Links"));
        add("jei.ultratech.integration.route", text("%s -> %s", "%s -> %s"));
        add("jei.ultratech.integration.stage", text("Stage %s", "Stage %s"));
        add("jei.ultratech.integration.metrics", text("%.1fs, %s FE/t", "%.1fs, %s FE/t"));
        add("jei.ultratech.integration.dual_route", text("Dual route: %s / %s", "Dual route: %s / %s"));
        add("jei.ultratech.integration.facility", text("Facility: %s", "Facility: %s"));
        add("jei.ultratech.integration.facility_role", text("Role: %s", "Role: %s"));
        add("jei.ultratech.integration.facility_bottleneck", text("Breakthrough: %s", "Breakthrough: %s"));
        add("jei.ultratech.integration.fallback", text("Fallback: %s", "Fallback: %s"));
        add("jei.ultratech.integration.route_recovery", text("Recovery: %s", "Recovery: %s"));
        add("tooltip.ultratech.industrial_link", text("Industrial link: %s -> %s", "Industrial link: %s -> %s"));
        add("tooltip.ultratech.route_variant", text("Alternative route: %s", "Alternative route: %s"));
        add("tooltip.ultratech.route_bonus", text("Complementary byproduct bonus: +%s%%", "Complementary byproduct bonus: +%s%%"));
        add("tooltip.ultratech.route_fallback", text("Fallback: %s", "Fallback: %s"));
        add("tooltip.ultratech.route_recovery", text("Recovery outlet: %s", "Recovery: %s"));
        add("tooltip.ultratech.core_facility", text("Core facility: %s", "Facility: %s"));
        add("tooltip.ultratech.core_facility.controller", text("Facility controller: %s", "Facility controller: %s"));
        add("tooltip.ultratech.core_facility.role", text("Facility role: %s", "Facility role: %s"));
        add("tooltip.ultratech.core_facility.legacy", text("Reuses: %s + %s", "Reuses: %s + %s"));
        add("tooltip.ultratech.core_facility.bottleneck", text("Removes bottleneck: %s", "Removes bottleneck: %s"));
        add("tooltip.ultratech.core_facility.startup", text("First start: %s", "First start: %s"));
        add("tooltip.ultratech.core_facility.operating", text("Operating contract: %s", "Operating contract: %s"));
        add("tooltip.ultratech.core_facility.benefit", text("Secondary benefit: %s", "Secondary benefit: %s"));
        add("tooltip.ultratech.core_facility.recovery", text("Recovery outlet: %s", "Recovery: %s"));
        add("tooltip.ultratech.progression_milestone", text("Stage objective: %s", "Stage objective: %s"));
        add("tooltip.ultratech.energy_budget.recommended",
                text("Recommended continuous factory supply: %s %s/t", "Recommended continuous factory supply: %s %s/t"));
        add("tooltip.ultratech.energy_budget.buffer",
                text("10-minute supply buffer: %s %s", "10-minute supply buffer: %s %s"));
        add("energy_carrier.ultratech.fe", text("FE", "FE"));
        add("energy_carrier.ultratech.su", text("SU", "SU"));
        add("energy_carrier.ultratech.low_pressure_steam",
                text("mB low-pressure steam", "mB low-pressure steam"));
        add("energy_carrier.ultratech.high_pressure_steam",
                text("mB high-pressure steam", "mB high-pressure steam"));
        add("energy_carrier.ultratech.thermal_fluid", text("mB thermal fluid", "mB thermal fluid"));
        add("energy_carrier.ultratech.chemical_fuel", text("mB chemical fuel", "mB chemical fuel"));
        add("energy_carrier.ultratech.nuclear_fuel", text("nuclear fuel units", "nuclear fuel units"));
        add("energy_carrier.ultratech.fusion_fuel", text("fusion fuel units", "fusion fuel units"));
        add("gui.ultratech.integration.route", text("%s -> %s", "%s -> %s"));
        add("gui.ultratech.integration.awaiting", text("Awaiting upstream material", "Awaiting upstream material"));
        add("gui.ultratech.integration.output_blocked", text("Output route blocked", "Output route blocked"));
        add("gui.ultratech.integration.online", text("Cross-system route online", "Cross-system route online"));
        add("gui.ultratech.integration.mode.full", text("Integration mode: full", "Integration mode: full"));
        add("gui.ultratech.integration.mode.core", text("Integration mode: Core compatibility", "Integration mode: Core compatibility"));
        add("gui.ultratech.integration.waiting_material", text("Waiting for material", "Waiting for material"));
        add("gui.ultratech.integration.waiting_compute", text("Waiting for compute", "Waiting for compute"));
        add("gui.ultratech.integration.waiting_bandwidth", text("Waiting for bandwidth", "Waiting for bandwidth"));
        add("gui.ultratech.integration.queue", text("Queued production contract", "Queued production contract"));
        add("gui.ultratech.integration.unstable", text("Infusion unstable", "Infusion unstable"));
        add("gui.ultratech.integration.permission_denied", text("Team or network permission denied", "Team or network permission denied"));
        add("gui.ultratech.integration.remote_paused", text("Remote lease paused", "Remote lease paused"));
        add("gui.ultratech.integration.migration_recovery", text("Migration recovery stored", "Migration recovery stored"));
        add("tooltip.ultratech.integration.failure_loss",
                text("Interrupted infusion consumes 12.5% of locked substrate; energy is not refunded.",
                        "Interrupted infusion consumes 12.5% of locked substrate; energy is not refunded"));
        add("tooltip.ultratech.integration.failure_recovery",
                text("Five failure fragments recover four low-grade substrates.",
                        "Five failure fragments recover four low-grade substrates"));
        add("gui.ultratech.research_terminal.integration_recommended",
                text("Unlocking industrial link: %s", "Unlocking industrial link: %s"));
        for (RouteVariant variant : RouteVariant.VARIANTS) {
            String kind = variant.kind() == RouteVariant.VariantKind.CAPITAL_PURITY
                    ? text("Capital / purity", "Capital / purity")
                    : text("Resource / circular", "Resource / circular");
            add("route_variant.ultratech." + variant.id(), kind);
        }
        for (IndustrialRoute route : IndustrialRoute.ROUTES) {
            add(route.fallbackKey(), text(route.alternativeRoute().replace('_', ' '),
                    industrialRouteFallbackChinese(route.id())));
            add(route.recoveryKey(), text(route.recoveryRoute().replace('_', ' '),
                    industrialRouteRecoveryChinese(route.id())));
        }
        for (CoreFacilityProfile facility : CoreFacilityProfile.FACILITIES) {
            FacilityContractCopy contractCopy = coreFacilityContractCopy(facility.id());
            add(facility.translationKey(),
                    text(coreFacilityEnglishTitle(facility.id()), coreFacilityChineseTitle(facility.id())));
            add(facility.capabilityKey(),
                    text(facility.capability().replace('_', ' '), coreFacilityChinese(facility.id())));
            add(facility.primaryRole().translationKey(),
                    text(coreFacilityRoleEnglish(facility.primaryRole()), coreFacilityRoleChinese(facility.primaryRole())));
            add(facility.primaryRoleKey(),
                    text(coreFacilityRoleEnglish(facility.primaryRole()), coreFacilityRoleChinese(facility.primaryRole())));
            add(facility.bottleneckKey(),
                    text(facility.bottleneckRemoved().replace('_', ' '), contractCopy.bottleneck()));
            add(facility.startupKey(),
                    text(facility.startupContract().replace('_', ' '), contractCopy.startup()));
            add(facility.operatingConstraintKey(),
                    text(facility.operatingConstraint().replace('_', ' '), contractCopy.operating()));
            add(facility.secondaryBenefitKey(),
                    text(facility.secondaryBenefit().replace('_', ' '), contractCopy.secondaryBenefit()));
            add(facility.recoveryKey(),
                    text(coreFacilityRecoveryEnglish(facility.id()), coreFacilityRecoveryChinese(facility.id())));
        }

        integrationTranslation("biomass_pulp", "Biomass Pulp Handoff", "Biomass Pulp Handoff",
                "Route plant residue into paper and biochemical feed.", "Route plant residue into paper and biochemical feed",
                "Plant and forestry", "Plant and forestry", "Paper and biochemistry", "Paper and biochemistry");
        integrationTranslation("fusion_fuel", "DT Fusion Fuel", "DT Fusion Fuel",
                "Blend deuterium and tritium for magnetic-confinement reactors.", "Blend deuterium and tritium for magnetic-confinement reactors",
                "Fusion fuel cycle", "Fusion fuel cycle", "Fusion reactors", "Fusion reactors");
        integrationTranslation("tree_extract_chemicals", "Tree Extract Chemistry", "Tree Extract Chemistry",
                "Refine resin and turpentine into shared chemical intermediates.", "Refine resin and turpentine into shared chemical intermediates",
                "Tree extraction", "Tree extraction", "Resin, adhesive and coating chemistry", "Resin, adhesive and coating chemistry");
        integrationTranslation("tannin_water_treatment", "Tannin Coagulation", "Tannin Coagulation",
                "Use eucalyptus tannin as a renewable water-treatment coagulant.", "Use eucalyptus tannin as a renewable water-treatment coagulant",
                "Eucalyptus extraction", "Eucalyptus extraction", "Industrial water treatment", "Industrial water treatment");
        integrationTranslation("palm_biodiesel_logistics", "Palm Biodiesel Logistics", "Palm Biodiesel Logistics",
                "Feed palm biodiesel into transitional combustion power.", "Feed palm biodiesel into transitional combustion power",
                "Oil palm", "Oil palm", "Combustion logistics", "Combustion logistics");
        integrationTranslation("rubber_pressure_seal", "Rubber Pressure Seal", "Rubber Pressure Seal",
                "Turn compounded natural rubber into pressure-safe seals.", "Turn compounded natural rubber into pressure-safe seals",
                "Rubber and Eucommia", "Rubber and Eucommia", "Standard industry and fluid mechanics", "Standard industry and fluid mechanics");
        integrationTranslation("chlorine_pvc", "Chlorine to PVC", "Chlorine to PVC",
                "React ethylene with chlorine to produce vinyl-chloride feed.", "React ethylene with chlorine to produce vinyl-chloride feed",
                "Chlor-alkali", "Chlor-alkali", "Plastic processing", "Plastic processing");
        integrationTranslation("caustic_pulp_alumina", "Caustic Materials Route", "Caustic Materials Route",
                "Send sodium hydroxide into pulping and bauxite digestion.", "Send sodium hydroxide into pulping and bauxite digestion",
                "Chlor-alkali", "Chlor-alkali", "Paper and aluminum processing", "Paper and aluminum processing");
        integrationTranslation("gas_catalyst", "Gas-Catalyst Route", "Gas-Catalyst Route",
                "Use purified gas streams for catalyst formation and regeneration.", "Use purified gas streams for catalyst formation and regeneration",
                "Industrial gases", "Industrial gases", "Industrial catalysts", "Industrial catalysts");
        integrationTranslation("ceramic_electronics", "Ceramic Electronics", "Ceramic Electronics",
                "Move electronic ceramics and ferrites into microwave hardware.", "Move electronic ceramics and ferrites into microwave hardware",
                "Ceramics and nanomaterials", "Ceramics and nanomaterials", "Microwave electronics", "Microwave electronics");
        integrationTranslation("nano_specialty_materials", "Nano Specialty Materials", "Nano Specialty Materials",
                "Route nanomaterials into catalysts, composites and quantum dots.", "Route nanomaterials into catalysts, composites and quantum dots",
                "Nanomaterials", "Nanomaterials", "Catalyst, composite and quantum industry", "Catalyst, composite and quantum industry");
        integrationTranslation("silicon_quantum", "Silicon-Quantum Interface", "Silicon-Quantum Interface",
                "Use semiconductor wafers and chips as quantum control feed.", "Use semiconductor wafers and chips as quantum control feed",
                "Silicon semiconductor", "Silicon semiconductor", "Quantum industry", "Quantum industry");
        integrationTranslation("optics_precision", "Optics Precision Route", "Optics Precision Route",
                "Route laser and coated optics into precision processing and navigation.", "Route laser and coated optics into precision processing and navigation",
                "Optics", "Optics", "Laser processing, radar and quantum communications", "Laser processing, radar and quantum communications");
        integrationTranslation("fusion_first_wall", "Fusion First Wall", "Fusion First Wall",
                "Combine protected first-wall material with DT target handling.", "Combine protected first-wall material with DT target handling",
                "Surface engineering and superalloys", "Surface engineering and superalloys", "Fusion fuel handling", "Fusion fuel handling");
        integrationTranslation("powder_precision_parts", "Powder Precision Parts", "Powder Precision Parts",
                "Upgrade powder-metallurgy blanks into standard precision parts.", "Upgrade powder-metallurgy blanks into standard precision parts",
                "Powder metallurgy", "Powder metallurgy", "Standard industry", "Standard industry");
        integrationTranslation("ruins_research", "Ruins Research Handoff", "Ruins Research Handoff",
                "Analyze recovered artifacts to advance late research.", "Analyze recovered artifacts to advance late research",
                "Space ruins and artifact analysis", "Space ruins and artifact analysis", "Research progression", "Research progression");
        integrationTranslation("helium3_fusion", "Helium-3 Fusion Blend", "Helium-3 Fusion Blend",
                "Blend liquid helium-3 and deuterium for helium fusion.", "Blend liquid helium-3 and deuterium for helium fusion",
                "Helium-3 extraction", "Helium-3 extraction", "Helium fusion", "Helium fusion");
        integrationTranslation("superconducting_containment", "Superconducting Containment", "Superconducting Containment",
                "Build magnetic containment hardware from cold superconducting coils.", "Build magnetic containment hardware from cold superconducting coils",
                "Superconducting technology", "Superconducting technology", "Antimatter and singularity systems", "Antimatter and singularity systems");
        integrationTranslation("scifi_cosmic_machine", "Cosmic Machine Feed", "Cosmic Machine Feed",
                "Route megastructure materials into independent cosmic machines.", "Route megastructure materials into independent cosmic machines",
                "Sci-Fi Industry 2.0", "Sci-Fi Industry 2.0", "Independent cosmic machines", "Independent cosmic machines");
        integrationTranslation("final_cosmic_projects", "Final Cosmic Projects", "Final cosmic projects",
                "Combine topology and negative energy for the final project choices.", "Combine topology and negative energy for the final project choices",
                "Topology and negative energy", "Topology and negative energy", "Final cosmic projects", "Final cosmic projects");
    }

    private void spiralProgressionTranslations() {
        add("gui.ultratech.spiral.auxiliary_mode", text("Auxiliary mode", "Auxiliary mode"));
        add("gui.ultratech.spiral.output_multiplier", text("Output multiplier: x%s", "Output multiplier: x%s"));
        add("jei.ultratech.spiral.legacy", text("Legacy: %s + %s", "Legacy: %s + %s"));
        add("jei.ultratech.spiral.breakthrough", text("Breakthrough: %s", "Breakthrough: %s"));
        for (SpiralAuxiliaryKind kind : SpiralAuxiliaryKind.values()) {
            String english = switch (kind) {
                case MECHANICAL_ASSIST_MODULE -> "Mechanical Assist Module";
                case THERMAL_PREHEATER_MODULE -> "Thermal Preheater Module";
                case COMBUSTION_STABILIZER_MODULE -> "Combustion Stabilizer Module";
                case GRID_REGULATOR_MODULE -> "Grid Regulator Module";
                case CRYOGENIC_RECIRCULATION_MODULE -> "Cryogenic Recirculation Module";
                case SINGULARITY_RETROFIT_MODULE -> "Singularity Retrofit Module";
            };
            String chinese = switch (kind) {
                case MECHANICAL_ASSIST_MODULE -> "Mechanical Assist Module";
                case THERMAL_PREHEATER_MODULE -> "Thermal Preheater Module";
                case COMBUSTION_STABILIZER_MODULE -> "Combustion Stabilizer Module";
                case GRID_REGULATOR_MODULE -> "Grid Regulator Module";
                case CRYOGENIC_RECIRCULATION_MODULE -> "Cryogenic Recirculation Module";
                case SINGULARITY_RETROFIT_MODULE -> "Singularity Retrofit Module";
            };
            add(kind.nameKey(), text(english, chinese));
        }
        for (IndustrialIntegrationLink.Link link : IndustrialIntegrationLink.LINKS) {
            String prefix = "integration.ultratech." + link.id() + ".spiral.";
            add(prefix + "bottleneck", text("Bottleneck: " + link.spiral().bottleneckKey(),
                    "Bottleneck:" + spiralChinese(link.spiral().bottleneckKey())));
            add(prefix + "breakthrough", text("Breakthrough: " + link.spiral().breakthroughKey(),
                    "Breakthrough:" + spiralChinese(link.spiral().breakthroughKey())));
            add(prefix + "reward", text("Legacy upgrade: " + link.spiral().crossingRewardKey(),
                    "Legacy upgrade:" + spiralChinese(link.spiral().crossingRewardKey())));
        }
    }

    private void progressionAuditTranslations() {
        add("progression.ultratech.audit.title", text("Progression Audit", "Progression Audit"));
        add("progression.ultratech.audit.clean", text("No blocking progression risks", "No blocking progression risks"));
        add("progression.ultratech.audit.findings", text("Audit findings: %s", "Audit findings: %s"));
        for (ProgressionAudit.RiskTag tag : ProgressionAudit.RiskTag.values()) {
            String english = switch (tag) {
                case MISSING_SOURCE -> "Missing source";
                case DEAD_BYPRODUCT -> "Dead byproduct";
                case RATIO_OUTLIER -> "Ratio outlier";
                case QUEST_TEXT_MISMATCH -> "Description mismatch";
                case JEI_HIDDEN -> "JEI traceability";
                case RESTART_STATE_RISK -> "Restart-state risk";
                case EXPLOIT_LOOP -> "Exploit loop";
                case RUNTIME_RECIPE_MISSING -> "Runtime recipe missing";
                case JEI_COVERAGE_GAP -> "JEI coverage gap";
                case MIGRATION_RISK -> "Migration risk";
                case STAGE_BUDGET_OUTLIER -> "Stage budget outlier";
                case MANUAL_ROUTE_BLOCKER -> "Manual route blocker";
                case RECIPE_ARCHETYPE_GAP -> "Recipe archetype gap";
                case ENERGY_BALANCE_GAP -> "Energy balance gap";
                case ROUTE_VARIANT_GAP -> "Route variant gap";
                case FACILITY_CONTRACT_GAP -> "Facility contract gap";
                case ROUTE_CONTRACT_GAP -> "Industrial route contract gap";
                case MILESTONE_ACCEPTANCE_GAP -> "Milestone acceptance gap";
            };
            String chinese = switch (tag) {
                case MISSING_SOURCE -> "Missing source";
                case DEAD_BYPRODUCT -> "Dead byproduct";
                case RATIO_OUTLIER -> "Ratio outlier";
                case QUEST_TEXT_MISMATCH -> "Description mismatch";
                case JEI_HIDDEN -> "JEI traceability";
                case RESTART_STATE_RISK -> "Restart-state risk";
                case EXPLOIT_LOOP -> "Exploit loop";
                case RUNTIME_RECIPE_MISSING -> "Runtime recipe missing";
                case JEI_COVERAGE_GAP -> "JEI coverage gap";
                case MIGRATION_RISK -> "Migration risk";
                case STAGE_BUDGET_OUTLIER -> "Stage budget outlier";
                case MANUAL_ROUTE_BLOCKER -> "Manual route blocker";
                case RECIPE_ARCHETYPE_GAP -> "Recipe archetype gap";
                case ENERGY_BALANCE_GAP -> "Energy balance gap";
                case ROUTE_VARIANT_GAP -> "Route variant gap";
                case FACILITY_CONTRACT_GAP -> "Facility contract gap";
                case ROUTE_CONTRACT_GAP -> "Industrial route contract gap";
                case MILESTONE_ACCEPTANCE_GAP -> "Milestone acceptance gap";
            };
            add("progression.ultratech.audit.risk." + tag.id(), text(english, chinese));
        }
        for (ProgressionMilestone milestone : ProgressionMilestone.MILESTONES) {
            String prefix = "progression.ultratech.milestone." + milestone.id() + ".";
            add(prefix + "title", text("Stages " + milestone.firstStage() + "-" + milestone.lastStage(),
                    "Stage " + milestone.firstStage() + "-" + milestone.lastStage()));
            add(prefix + "capability", text(milestone.capability(), milestoneCapabilityZh(milestone.id())));
            add(prefix + "throughput", text(milestone.throughput(), milestoneThroughputZh(milestone.id())));
            add(prefix + "infrastructure", text(milestone.infrastructure(), milestoneInfrastructureZh(milestone.id())));
            add(prefix + "recovery", text(milestone.recovery(), milestoneRecoveryZh(milestone.id())));
        }
    }

    private void jeiProgressionTranslations() {
        add("jei.ultratech.industrial_process", text("Industrial Process", "Industrial Process"));
        add("jei.ultratech.industrial_process.machine", text("Machine: %s", "Machine: %s"));
        add("jei.ultratech.industrial_process.energy", text("Energy: %s FE/t", "Energy Cost: %s FE/t"));
        add("jei.ultratech.industrial_process.stage_compute", text("Stage %s | %s", "Stage %s | %s"));
        add("jei.ultratech.industrial_process.route", text("Route: %s", "Route: %s"));
    }

    private void novaPresentationTranslations() {
        add("tooltip.ultratech.nova.input", text("Input: %s", "Input: %s"));
        add("tooltip.ultratech.nova.output", text("Output: %s %s", "Output: %s %s"));
        add("tooltip.ultratech.nova.rate", text("Rate: %s", "Rate: %s"));
        add("tooltip.ultratech.nova.compute", text("Minimum compute: %s", "Minimum compute: %s"));
        add("tooltip.ultratech.nova.alt_details", text("Hold ALT for detailed parameters", "Hold ALT for detailed parameters"));
        add("tooltip.ultratech.nova.warning", text("WARNING: %s", "WARNING: %s"));
        add("tooltip.ultratech.nova.recommendation.5", text("Recommendation: ***** Essential", "Recommendation: ***** Essential"));
        add("tooltip.ultratech.nova.recommendation.4", text("Recommendation: **** Recommended", "Recommendation: **** Recommended"));
        add("tooltip.ultratech.nova.recommendation.3", text("Recommendation: *** Situational", "Recommendation: *** Situational"));
        add("tooltip.ultratech.nova.recommendation.2", text("Recommendation: ** Optional", "Recommendation: ** Optional"));
        add("tooltip.ultratech.nova.recommendation.1", text("Recommendation: * Avoid", "Recommendation: * Avoid"));
        add("gui.ultratech.research_terminal.nova_level", text("Technology level: %s  [%s]", "Technology level: %s [%s]"));
        add("gui.ultratech.research_terminal.nova_points", text("Research points: %s x %s = %s", "Research points: %s x %s = %s"));
        add("gui.ultratech.research_terminal.nova_compute", text("Minimum compute: %s", "Minimum compute: %s"));
        add("gui.ultratech.research_terminal.nova_eta", text("ETA: %s", "ETA: %s"));
        add("gui.ultratech.research_terminal.nova_preview", text("Unlock preview: %s", "Unlock preview: %s"));
        add("gui.ultratech.research_terminal.nova_prerequisite",
                text("Prerequisite: Stage %s (%s)", "Prerequisite: Stage %s (%s)"));
        add("gui.ultratech.research_terminal.nova_tabs.0", text("1-5", "1-5"));
        add("gui.ultratech.research_terminal.nova_tabs.1", text("6-10", "6-10"));
        add("gui.ultratech.research_terminal.nova_tabs.2", text("11-15", "11-15"));
        add("gui.ultratech.research_terminal.nova_tabs.3", text("16-20", "16-20"));
        add("gui.ultratech.research_terminal.nova_tabs.4", text("21-30", "21-30"));
        add("gui.ultratech.research_terminal.nova_tab_tip", text("Research stage band: %s", "Research stage band: %s"));
        add("gui.ultratech.research_terminal.nova_prerequisite_ready", text("ready", "ready"));
        add("gui.ultratech.research_terminal.nova_prerequisite_locked", text("locked", "locked"));
        add("gui.ultratech.research_terminal.research_complete", text("Research complete", "Research complete"));
        add("gui.ultratech.research_terminal.hypernet.title", text("Research Terminal", "Research Terminal"));
        add("gui.ultratech.research_terminal.hypernet.search", text("Search research...", "Search research"));
        add("gui.ultratech.research_terminal.hypernet.filter_mainline",
                text("Mainline stages", "Mainline stages"));
        add("gui.ultratech.research_terminal.hypernet.filter_branches",
                text("Required mainline nodes", "Required mainline nodes"));
        add("gui.ultratech.research_terminal.hypernet.filter_magic",
                text("Required mainline magic", "Required mainline magic"));
        add("gui.ultratech.research_terminal.hypernet.kind_mainline",
                text("Mainline", "Mainline"));
        add("gui.ultratech.research_terminal.hypernet.kind_required",
                text("Required %s/%s", "Required %s/%s"));
        add("gui.ultratech.research_terminal.hypernet.kind_magic_required",
                text("Magic mainline %s/%s", "Magic mainline %s/%s"));
        add("gui.ultratech.research_terminal.hypernet.kind_archive",
                text("Archive", "Archive"));
        add("gui.ultratech.research_terminal.hypernet.magic_applied",
                text("Mainline magic: applied", "Mainline magic: applied"));
        add("gui.ultratech.research_terminal.hypernet.magic_theory_missing",
                text("Mainline magic theory: missing %s", "Mainline magic theory: missing %s"));
        add("gui.ultratech.research_terminal.hypernet.mainline_required",
                text("Mainline required: %s/%s", "Mainline required: %s/%s"));
        add("blueprint.ultratech.botanic_metallurgical_infuser",
                text("Botanic Metallurgical Infuser", "Botanic Metallurgical Infuser"));
        add("blueprint.ultratech.botanic_metallurgical_infuser.output",
                text("Unlocks the botanic metallurgical process entry.", "Unlocks the botanic metallurgical process entry"));
        add("blueprint.ultratech.botanic_metallurgical_infuser.input",
                text("Industrial substrate and stabilized mana interface.", "Industrial substrate and stabilized mana interface"));
        add("blueprint.ultratech.hematic_polymer_infuser",
                text("Hematic Polymer Infuser", "Hematic Polymer Infuser"));
        add("blueprint.ultratech.hematic_polymer_infuser.output",
                text("Unlocks the hematic polymer process entry.", "Unlocks the hematic polymer process entry"));
        add("blueprint.ultratech.hematic_polymer_infuser.input",
                text("Industrial vessel and contained life essence.", "Industrial vessel and contained life essence"));
        add("blueprint.ultratech.controlled_draconic_converter",
                text("Controlled Draconic Converter", "Controlled Draconic Converter"));
        add("blueprint.ultratech.controlled_draconic_converter.output",
                text("Unlocks the stabilized draconic conversion entry.", "Unlocks the stabilized draconic conversion entry"));
        add("blueprint.ultratech.controlled_draconic_converter.input",
                text("Dense power, crystal matrix, and field grounding.", "Dense power, crystal matrix, and field grounding"));
        add("blueprint.ultratech.avaritia_preform_foundry",
                text("Avaritia Preform Foundry", "Avaritia Preform Foundry"));
        add("blueprint.ultratech.avaritia_preform_foundry.output",
                text("Unlocks terminal preform compression.", "Unlocks terminal preform compression"));
        add("blueprint.ultratech.avaritia_preform_foundry.input",
                text("Singularity-safe preforms and terminal containment.", "Singularity-safe preforms and terminal containment"));
        add("gui.ultratech.research_terminal.hypernet.filter_available",
                text("Available now", "Available now"));
        add("gui.ultratech.research_terminal.hypernet.filter_all",
                text("All research", "All research"));
        add("gui.ultratech.research_terminal.hypernet.band.0", text("1-5", "1-5"));
        add("gui.ultratech.research_terminal.hypernet.band.1", text("6-10", "6-10"));
        add("gui.ultratech.research_terminal.hypernet.band.2", text("11-15", "11-15"));
        add("gui.ultratech.research_terminal.hypernet.band.3", text("16-20", "16-20"));
        add("gui.ultratech.research_terminal.hypernet.band.4", text("21-30", "21-30"));
        add("gui.ultratech.research_terminal.hypernet.research_name", text("Research: %s", "Research: %s"));
        add("gui.ultratech.research_terminal.hypernet.tech_level", text("Technology level: %s", "Technology level: %s"));
        add("gui.ultratech.research_terminal.hypernet.points", text("Research points: %s", "Research points: %s"));
        add("gui.ultratech.research_terminal.hypernet.initial", text("0 (initial unlock)", "0 (initial unlock)"));
        add("gui.ultratech.research_terminal.hypernet.compute", text("Minimum compute: %s", "Minimum compute: %s"));
        add("gui.ultratech.research_terminal.hypernet.compute_short", text("Min: %s", "Min: %s"));
        add("gui.ultratech.research_terminal.hypernet.prerequisite", text("Prerequisite: %s", "Prerequisite: %s"));
        add("gui.ultratech.research_terminal.hypernet.prerequisite_stage",
                text("Stage %s: %s", "Stage %s: %s"));
        add("gui.ultratech.research_terminal.hypernet.unlock", text("Unlocks: %s", "Unlocks: %s"));
        add("gui.ultratech.research_terminal.hypernet.state", text("State: %s", "Status: %s"));
        add("gui.ultratech.research_terminal.hypernet.none", text("None", "None"));
        add("gui.ultratech.research_terminal.hypernet.state_available", text("Available", "Available"));
        add("gui.ultratech.research_terminal.hypernet.state_blocked", text("Prerequisites incomplete", "Prerequisites incomplete"));
        add("gui.ultratech.research_terminal.hypernet.state_complete", text("Research complete", "Research complete"));
        add("gui.ultratech.research_terminal.hypernet.row_available", text("Research available", "Research available"));
        add("gui.ultratech.research_terminal.hypernet.row_running", text("Research progress: %s", "Research progress: %s"));
        add("gui.ultratech.research_terminal.hypernet.row_complete", text("Research unlocked", "Research unlocked"));
        add("gui.ultratech.research_terminal.hypernet.row_blocked", text("Research unavailable", "Research unavailable"));
        add("gui.ultratech.research_terminal.hypernet.blocked_detail",
                text("Research description unavailable. Complete every prerequisite research entry to continue.",
                        "Research description unavailable. Complete every prerequisite research entry to continue"));
        add("gui.ultratech.research_terminal.hypernet.decode_idle",
                text("STANDBY: WAITING FOR RESEARCH", "STANDBY: WAITING FOR RESEARCH"));
        add("gui.ultratech.research_terminal.hypernet.decode_error",
                text("ERROR: PROCESSOR REQUEST HEADROOM INSUFFICIENT", "ERROR: PROCESSOR REQUEST HEADROOM INSUFFICIENT"));
        add("gui.ultratech.research_terminal.hypernet.online", text("State: terminal online", "Status: terminal online"));
        add("gui.ultratech.research_terminal.hypernet.consume", text("Compute consumption: %s", "Compute consumption: %s"));
        add("gui.ultratech.research_terminal.hypernet.consume_label", text("Compute demand:", "Compute demand:"));
        add("gui.ultratech.research_terminal.hypernet.output", text("Compute output: %s", "Compute output: %s"));
        add("tooltip.ultratech.compute.cooling.basic", text("Cooling: Passive cooling", "Cooling: Passive cooling"));
        add("tooltip.ultratech.compute.cooling.advanced", text("Cooling: Air cooling", "Cooling: Air cooling"));
        add("tooltip.ultratech.compute.cooling.elite", text("Cooling: Reinforced air cooling", "Cooling: Reinforced air cooling"));
        add("tooltip.ultratech.compute.cooling.ultimate", text("Cooling: Water cooling", "Cooling: Water cooling"));
        add("tooltip.ultratech.compute.cooling.singularity", text("Cooling: Forced water cooling", "Cooling: Forced water cooling"));
        add("tooltip.ultratech.compute.cooling.spacetime", text("Cooling: Liquid-nitrogen phase change", "Cooling: Liquid-nitrogen phase change"));
        add("tooltip.ultratech.compute.cooling.cosmic", text("Cooling: Liquid-helium immersion", "Cooling: Liquid-helium immersion"));
        add("tooltip.ultratech.compute.cooling.nihility", text("Cooling: Vacuum insulation", "Cooling: Vacuum insulation"));
        add("gui.ultratech.research_terminal.hypernet.output_label", text("Compute output:", "Compute output:"));
        add("gui.ultratech.research_terminal.hypernet.devices", text("Online devices: %s", "Online devices: %s"));
        add("gui.ultratech.research_terminal.hypernet.authorized", text("Authorized", "Authorized"));
        add("gui.ultratech.research_terminal.hypernet.unauthorized", text("Unauthorized", "Unauthorized"));
        add("gui.ultratech.research_terminal.hypernet.archive_hint",
                text("Hold ALT to view the historical archive", "Hold ALT to view the historical archive"));
        add("gui.ultratech.research_terminal.hypernet.mode_research",
                text("Research Catalog", "Research Catalog"));
        add("gui.ultratech.research_terminal.hypernet.mode_archive",
                text("Industrial Archive", "Industrial Archive"));
        add("gui.ultratech.research_terminal.hypernet.archive_online",
                text("Archive online", "Archive online"));
        add("gui.ultratech.research_terminal.hypernet.archive_count_label",
                text("Entries", "Entries"));
        add("gui.ultratech.research_terminal.hypernet.archive_sync_label",
                text("Source", "Source"));
        add("gui.ultratech.research_terminal.hypernet.archive_sync_value",
                text("Pages sync", "Pages sync"));

        for (UltraResearchCatalog.MachineProfile profile : UltraResearchCatalog.machineProfiles()) {
            add(profile.descriptionKey(), text(
                    machineDescriptionEn(profile), machineDescriptionZh(profile)));
            add(profile.inputKey(), text("Input: " + machineInputEn(profile), "Input:" + machineInputZh(profile)));
            add(profile.outputKey(), text("Output: " + machineOutputEn(profile), "Output:" + machineOutputZh(profile)));
            add(profile.rateKey(), text("Rate: " + profile.rate(), "Rate:" + researchRateZh(profile)));
            add(profile.riskKey(), text("WARNING: " + machineRiskEn(profile), "WARNING:" + machineRiskZh(profile)));
            add(profile.quoteKey(), text("\"" + machineQuoteEn(profile) + "\"", "\"" + machineQuoteZh(profile) + "\""));
            add(profile.recommendationKey(), text(
                    "Recommendation: " + stars(profile.recommendation().stars()) + " " + recommendationReasonEn(profile),
                    "Level of recommendation: " + stars(profile.recommendation().stars()) + " " + recommendationReasonZh(profile)));
            add(profile.alternativeKey(), text(
                    "Alternative: " + alternativeEn(profile),
                    "Alternative:" + alternativeZh(profile)));
        }
        for (UltraResearchCatalog.ResearchEntry entry : UltraResearchCatalog.researchEntries()) {
            add(entry.titleKey(), text(entry.titleEn(), entry.titleZh()));
            TheoryResearchCatalog.Definition theory = TheoryResearchCatalog.byId(entry.id()).orElse(null);
            if (theory != null) {
                add(entry.introKey(), text(theoryIntroEn(theory), theoryIntroZh(theory)));
                add(entry.introDetailKey(), text(theoryIntroDetailEn(theory), theoryIntroDetailZh(theory)));
                add(entry.completionKey(), text(theoryCompletionEn(theory), theoryCompletionZh(theory)));
                add(entry.archiveKey(), text(theoryArchiveEn(theory), theoryArchiveZh(theory)));
                add(entry.quoteKey(), text(theory.quoteEn(), theory.quoteZh()));
                add(entry.unlockKey(), text(theoryUnlockEn(theory), theoryUnlockZh(theory)));
                continue;
            }
            UltraResearchCatalog.MachineProfile profile = UltraResearchCatalog.forItem(UltraTech.id(entry.previewItem())).orElse(null);
            if (profile == null) {
                continue;
            }
            add(entry.introKey(), text(
                    researchIntroEn(profile), researchIntroZh(profile)));
            add(entry.introDetailKey(), text(
                    researchIntroDetailEn(profile), researchIntroDetailZh(profile)));
            add(entry.completionKey(), text(
                    "Research complete: " + profile.enName() + " is now available.",
                    "is now available" + profile.zhName() + ". "));
            add(entry.archiveKey(), text(
                    researchArchiveEn(profile), researchArchiveZh(profile)));
            add(entry.quoteKey(), text(
                    "\"" + machineQuoteEn(profile) + "\"",
                    "\"" + machineQuoteZh(profile) + "\""));
            add(entry.unlockKey(), text(
                    "Unlocks recipe: " + profile.enName(),
                    "Unlocks recipe:" + profile.zhName()));
        }
    }

    private static String theoryIntroEn(TheoryResearchCatalog.Definition theory) {
        return theory.problemEn() + " " + theory.titleEn()
                + " turns that bottleneck into a researchable industrial capability.";
    }

    private static String theoryIntroZh(TheoryResearchCatalog.Definition theory) {
        return theory.problemZh() + theory.titleZh() + "turns that bottleneck into a researchable industrial capability";
    }

    private static String theoryIntroDetailEn(TheoryResearchCatalog.Definition theory) {
        return theory.titleEn() + " is not a recipe label. It is the operational model that tells the factory "
                + "which variables must be measured, which disturbances must be absorbed, and which boundary "
                + "conditions cannot be negotiated. " + theory.focusEn()
                + " Once the model is archived, later equipment can inherit a stable reference instead of "
                + "relearning the same failure through material loss and interrupted production.";
    }

    private static String theoryIntroDetailZh(TheoryResearchCatalog.Definition theory) {
        return theory.titleZh() + "relearning the same failure through material loss and interrupted production"
                + "Which disturbances must be absorbed before entering the line, And what border conditions cant be put to the bet of experience. "
                + theory.focusZh()
                + " After this study,, The equipment is a stable reference, Not at each material loss, Cut-off and re-learning after work is the same mistake. "
                + "The theory itself will not produce anything for you, But its decided that every ingredient is the same, Every joule energy and every waiting time to get into a replicable industrial beat. ";
    }

    private static String theoryCompletionEn(TheoryResearchCatalog.Definition theory) {
        return "Research complete: " + theory.titleEn()
                + " has been entered into the active industrial knowledge base.";
    }

    private static String theoryCompletionZh(TheoryResearchCatalog.Definition theory) {
        return "has been entered into the active industrial knowledge base" + theory.titleZh() + "Written in the Active Industrial Knowledge Bank. ";
    }

    private static String theoryArchiveEn(TheoryResearchCatalog.Definition theory) {
        return "Technical archive: " + theory.titleEn() + " records the constraint behind the capability. "
                + theory.focusEn() + " The archive defines the measurable state, the allowed operating envelope, "
                + "and the failure signature that must trigger intervention. It is intentionally placed between "
                + "the previous and next research stages so progress is carried by an understood principle rather "
                + "than by a disconnected collection of machines.";
    }

    private static String theoryArchiveZh(TheoryResearchCatalog.Definition theory) {
        return "than by a disconnected collection of machines" + theory.titleZh() + "Its a record of the constraints behind this ability. "
                + theory.focusZh()
                + " The file clearly indicates the amount of state to be measured, Allow Existing Rung, And the signs of failure that must be identified once across the border. "
                + "Its scheduled to be between the back and the back stages, Not to add an isolated entry, Its about making progress carry on with the understanding of the principles, Instead of being spelled out by a bunch of unconnected device names. "
                + "When this file is finished, The player does not get a box itself, Its about following up logistics, Heat, The ability of the field and materials to submit to the same industrial language together. ";
    }

    private static String theoryUnlockEn(TheoryResearchCatalog.Definition theory) {
        return "Capability archived: " + theory.titleEn();
    }

    private static String theoryUnlockZh(TheoryResearchCatalog.Definition theory) {
        return "Capability archived:" + theory.titleZh();
    }

    private static String machineDescriptionEn(UltraResearchCatalog.MachineProfile profile) {
        if (!profile.stageMachine()) {
            return profile.enName() + " is the representative controlled process node for its industrial chain.";
        }
        return switch (profile.id()) {
            case "animal_power_millstone" -> "The industrial starting point: turn animal labor into the first usable power.";
            case "steam_turbine" -> "Turns steam into continuous high-speed rotary power.";
            case "thermoelectric_generator" -> "Generates FE by holding a controlled temperature difference.";
            case "fission_reactor" -> "Splits atoms inside a monitored core to supply industrial-scale FE.";
            case "genesis_core" -> "A terminal lattice that turns controlled constants into creation-scale output.";
            default -> profile.enName() + " is the next controlled power step for the " + profile.domain() + " era.";
        };
    }

    private static String machineDescriptionZh(UltraResearchCatalog.MachineProfile profile) {
        if (!profile.stageMachine()) {
            return profile.zhName() + "era" + industrialDomainNameZh(profile.domain()) + "represent process nodes. ";
        }
        return switch (profile.id()) {
            case "animal_power_millstone" -> "The industrial starting point: turn animal labor into the first usable power";
            case "steam_turbine" -> "Turns steam into continuous high-speed rotary power";
            case "thermoelectric_generator" -> "Continuous output using controlled temperature differentials FE. ";
            case "fission_reactor" -> "Splits atoms inside a monitored core to supply industrial-scale FE";
            case "genesis_core" -> "Final Constant Crystal, Convert controlled physical conditions into creative output. ";
            default -> profile.zhName() + "era" + stageEraZh(profile.stage()) + "Next Controlled Dynamic Node. ";
        };
    }

    private static String machineInputEn(UltraResearchCatalog.MachineProfile profile) {
        return profile.stageMachine() ? profile.inputFamily() : "item/fluid bus";
    }

    private static String machineInputZh(UltraResearchCatalog.MachineProfile profile) {
        if (!profile.stageMachine()) return "item/fluid bus";
        return switch (profile.stage()) {
            case 1 -> "Wheat/Hay(Item)+ Animal power";
            case 2 -> "Mobile water sources";
            case 3 -> "Wind + Open sky";
            case 4 -> "Rotate SU";
            case 5 -> "Water + Solid fuels";
            case 6 -> "Pressurewater + Solid fuels";
            case 7 -> "Low-Pressure Steam / High-Pressure Steam(Fluid)";
            case 8 -> "Hot + Coldend";
            case 9, 10 -> "Refined fuel + air";
            case 11 -> "Gas + air";
            case 12 -> "Stabilizing temperature differential";
            case 13 -> "Direct current grid + Copper Master Line";
            case 14 -> "High-voltage communication grid";
            case 15 -> "Sunlight";
            case 16 -> "Solar energy + Thermal Fluorine";
            case 17 -> "Uranium Fuel Rod + Coolant";
            case 18 -> "Multiculture fuel + Coolant";
            case 19 -> "Melting salt fuel + Coolant";
            case 20 -> "Oxygen + Magnetic field";
            case 21 -> "Helium-3 Fuel + Magnetic field";
            case 22 -> "Proton Source + Superconducting Magnet";
            case 23 -> "DT Fuel + Magnetic Limit";
            case 24 -> "fusion target + Laser recharge";
            case 25 -> "High-energy particle raw materials";
            case 26 -> "Strange Matter Precursor + The Staple";
            case 27 -> "Compressed ecstasy";
            case 28 -> "Vacuum + Constraint Circle";
            case 29 -> "Singularity/Empty Constraint";
            default -> "Cosmos + Timefield";
        };
    }

    private static String machineOutputEn(UltraResearchCatalog.MachineProfile profile) {
        return profile.stageMachine() ? profile.outputFamily() : "processed material";
    }

    private static String machineOutputZh(UltraResearchCatalog.MachineProfile profile) {
        if (!profile.stageMachine()) return "processed material";
        return switch (profile.stage()) {
            case 1, 2, 3, 4 -> "Mechanical adaptation";
            case 5, 6 -> "- Im pressurizing steam";
            case 7, 8, 9, 10, 11 -> "Rotation Retroactivity";
            case 12, 13, 14, 15, 16 -> "Steady FE";
            case 17, 18, 19 -> "Nuclear energy FE";
            case 20, 21, 22, 23, 24 -> "fusion/Plasma FE";
            case 25, 26, 27 -> "Amazing energy/Materials";
            default -> "Final energy and time-space products";
        };
    }

    private static String machineRiskEn(UltraResearchCatalog.MachineProfile profile) {
        if ("high_pressure_boiler".equals(profile.id())) return "high-pressure steam can vent violently.";
        if (profile.stage() >= 25) return "exotic-field containment failure is catastrophic.";
        if (profile.stage() >= 20) return "plasma and field containment must remain stable.";
        return "radiation, heat, and coolant control are mandatory.";
    }

    private static String machineRiskZh(UltraResearchCatalog.MachineProfile profile) {
        if ("high_pressure_boiler".equals(profile.id())) return "High-pressure steam could have a severe depressure. ";
        if (profile.stage() >= 25) return "The consequences of the collapse of the alien restraint are catastrophic. ";
        if (profile.stage() >= 20) return "The plasma and field constraints must be stabilized. ";
        return "We must keep the radiation, Temperature and coolant control. ";
    }

    private static String machineQuoteEn(UltraResearchCatalog.MachineProfile profile) {
        return switch (profile.id()) {
            case "animal_power_millstone" -> "The industrial age begins with the first turn.";
            case "steam_turbine" -> "Steam commands, I turn.";
            case "thermoelectric_generator" -> "Between heat and cold, current chooses a direction.";
            case "fission_reactor" -> "The atom remembers how stars begin.";
            case "genesis_core" -> "Creation is not a miracle; it is a controlled condition.";
            default -> switch (profile.stage()) {
                case 1, 2, 3, 4 -> "Motion is the first language of industry.";
                case 5, 6, 7, 8 -> "Pressure becomes rhythm.";
                case 9, 10, 11, 12 -> "Fuel becomes a decision.";
                case 13, 14, 15, 16 -> "A grid is a promise shared at a distance.";
                case 17, 18, 19 -> "Power is safest when its limits are visible.";
                case 20, 21, 22, 23, 24 -> "A star is only a machine that refuses to blink.";
                default -> "Beyond the horizon, control is the final material.";
            };
        };
    }

    private static String machineQuoteZh(UltraResearchCatalog.MachineProfile profile) {
        ResearchNarrative narrative = researchNarrative(profile);
        if (narrative != null) {
            return narrative.quoteZh();
        }
        return switch (profile.id()) {
            case "animal_power_millstone" -> "Industrial age, Start with a cow. ";
            case "steam_turbine" -> "Steam command, Turn around. ";
            case "thermoelectric_generator" -> "Between heat and cold, The currents have chosen their direction. ";
            case "fission_reactor" -> "Atoms still remember how stars begin. ";
            case "genesis_core" -> "Genesis is not a miracle, Its a controlled condition. ";
            default -> switch (profile.stage()) {
                case 1, 2, 3, 4 -> "Sports, Its the first language of industry. ";
                case 5, 6, 7, 8 -> "Pressure, Finally, theres a rhythm. ";
                case 9, 10, 11, 12 -> "Fuel, To be a choice. ";
                case 13, 14, 15, 16 -> "Electricity grid, Its a promise of remote sharing. ";
                case 17, 18, 19 -> "When the limit is visible, Power is safer. ";
                case 20, 21, 22, 23, 24 -> "Star, Its just a machine that refuses to blink. ";
                default -> "After crossing the horizon,, Control is the final material. ";
            };
        };
    }

    private static String researchIntroEn(UltraResearchCatalog.MachineProfile profile) {
        return switch (profile.id()) {
            case "animal_power_millstone" ->
                    "You stand in an empty field with wood, stone, iron, and the first question of industry: how does effort become repeatable power?";
            case "steam_turbine" ->
                    "The boiler can already make steam, but steam escaping through a single nozzle is only heat and noise. A turbine gives that pressure a continuous rotary path.";
            case "thermoelectric_generator" ->
                    "Combustion has made heat abundant. The next bottleneck is turning temperature difference into electricity without another moving engine.";
            case "fission_reactor" ->
                    "The electrical grid has reached its material limit. To feed the new industry, the energy locked inside atomic nuclei must become a controlled process.";
            case "genesis_core" ->
                    "Every previous machine controlled matter, energy, or fields. This final research asks whether the constants beneath them can be engineered as well.";
            default ->
                    "The current production line has reached the limit of " + profile.domain() + ". This research explains why " + profile.enName() + " is the next stable step.";
        };
    }

    private static String researchIntroZh(UltraResearchCatalog.MachineProfile profile) {
        ResearchNarrative narrative = researchNarrative(profile);
        if (narrative != null) {
            return narrative.introZh();
        }
        return switch (profile.id()) {
            case "animal_power_millstone" ->
                    "Youre standing on an empty land. Wood, Stone, Iron, Youve got all this; But what you need is not a tool, Its power. Animals can pull cars, Arable land, Can you drive the machine??";
            case "steam_turbine" ->
                    "The boiler is already able to stabilize the output of high-pressure steam, But if the steam comes out of the vent,, Its just heat and noise. The steam should be the end, Or the starting point for the rotation power?";
            case "thermoelectric_generator" ->
                    "Burning makes the heat enough, And how new bottlenecks do not depend on more parts of the movement, The temperature is steadily converted to electricity. ";
            case "fission_reactor" ->
                    "The grid is nearing the limit of the material and fuel. If we want to continue to expand,, The energy stored in the atomic nucleus must be transformed into a controlled industrial process. ";
            case "genesis_core" ->
                    "The previous machine controlled the substance, Energy and Fields. The last research inquiry: The basic constant that sustains them, Is it possible to be engineering as well??";
            default ->
                    "You already have the last phase, Power and infrastructure, But once the line of production begins to expand,, The universal machine alone loses its rhythm. "
                            + profile.zhName() + "Not a new, isolated device; Its a input, Handle a specific node to lock in the same controlled window with the output. ";
        };
    }

    private static String researchIntroDetailEn(UltraResearchCatalog.MachineProfile profile) {
        return profile.enName() + " connects the existing material base to the next energy-density step. "
                + "Its research becomes available only after the prior stage has become a reliable part of the factory.";
    }

    private static String researchIntroDetailZh(UltraResearchCatalog.MachineProfile profile) {
        ResearchNarrative narrative = researchNarrative(profile);
        if (narrative != null) {
            return narrative.detailZh();
        }
        return "Its research becomes available only after the prior stage has become a reliable part of the factory"
                + profile.zhName() + "So that the manual switch-off and the waiting time can really be a continuous production. ";
    }

    private static String researchArchiveEn(UltraResearchCatalog.MachineProfile profile) {
        return "Archive entry: " + profile.enName() + " is available for " + profile.domain()
                + " work. Its operating card records the required input, rated output, and containment notes.";
    }

    private static String researchArchiveZh(UltraResearchCatalog.MachineProfile profile) {
        ResearchNarrative narrative = researchNarrative(profile);
        if (narrative != null) {
            return "work. Its operating card records the required input, rated output, and containment notes" + narrative.completionZh();
        }
        return "Study and finish the file: Unlock the formula: " + profile.zhName() + ". This device is now used as a"
                + stageEraZh(profile.stage()) + "Specialized process nodes are operational; The run card records the input interface, Rating output and necessary security constraints, "
                + "The next line of production can be directly integrated into the logistics. ";
    }

    private static ResearchNarrative researchNarrative(UltraResearchCatalog.MachineProfile profile) {
        if (profile.stageMachine()) {
            return STAGE_MACHINE_RESEARCH.get(profile.id());
        }
        return industrialRepresentativeNarrative(profile);
    }

    private static ResearchNarrative industrialRepresentativeNarrative(UltraResearchCatalog.MachineProfile profile) {
        String chain = industrialDomainNameZh(profile.domain());
        String focus = industrialFocusZh(profile.domain());
        return narrative(
                chain + "Its not supposed to be a bunch of isolated devices. And when the production began to expand,, The real drag factory is not the only one left, "
                        + "Its the raw material, Energy, Temperature and logistics cannot stabilize in the same beat. " + focus,
                profile.zhName() + "The technology thats chosen to represent this link: It brings the most vulnerable piece of the process into a replicable window, "
                        + "Let the accumulation of the previous paragraph be reliably handed over to the latter, Not in the can, Warehouse or waiting to be run out. ",
                "Unlocks recipe:" + profile.zhName() + ". The Ring Industrial Archives has been included in the list" + chain
                        + "Core process files; The rest of the equipment continues to pass the formula, JEI Provision of industrial archives, No more independent research positions. "
                        + "Now, This line has an anchor that can be scaled up and replicated. ",
                "A mature line of production, Not more machines, Its that every step is on time for the next step. ");
    }

    private static String industrialDomainNameZh(String domain) {
        return switch (domain) {
            case "primitive" -> "Primitive Industry";
            case "sorghum_bioplastic" -> "Sorghum Bioplastic Industry";
            case "rubber_tree" -> "Rubber Tree Industry";
            case "oil_palm" -> "Oil Palm Industry";
            case "pine_tree" -> "Pine Tree Industry";
            case "eucalyptus_tree" -> "Eucalyptus Industry";
            case "eucommia_tree" -> "Eucommia Industry";
            case "lacquer_tree" -> "Lacquer Tree Industry";
            case "castor" -> "Castor Industry";
            case "sisal" -> "Sisal Industry";
            case "jojoba" -> "Jojoba Industry";
            case "iron_metallurgy" -> "Iron Metallurgy Industry";
            case "copper_metallurgy" -> "Copper Metallurgy Industry";
            case "aluminum_metallurgy" -> "Aluminum Metallurgy Industry";
            case "chlor_alkali" -> "Chlor-Alkali Chemical Industry";
            case "electrochemistry" -> "Electrochemical Industry";
            case "nanomaterials" -> "Nanomaterials Industry";
            case "cryogenic_engineering" -> "Cryogenic Engineering";
            case "optics" -> "Optics";
            case "fluid_dynamics" -> "Fluid Dynamics Industry";
            case "standard_industry" -> "Standard industry";
            case "microwave" -> "Microwave Industry";
            case "quantum_industry" -> "Quantum industry";
            case "nuclear_fuel_cycle" -> "Nuclear Fuel Cycle";
            case "ceramics" -> "Ceramics Industry";
            case "textile_composites" -> "Textile and Composite Industry";
            case "surface_engineering" -> "Surface Engineering";
            case "powder_metallurgy" -> "Powder metallurgy";
            case "paper_packaging" -> "Paper and Packaging Industry";
            case "biochemistry" -> "Biochemical Industry";
            case "refrigeration" -> "Refrigeration and Heat Pump Industry";
            case "industrial_gases" -> "Industrial Gases";
            case "fusion_fuel" -> "Fusion fuel cycle";
            case "helium3_extraction" -> "Helium-3 Extraction";
            case "superalloys" -> "Superalloy Industry";
            case "industrial_water_treatment" -> "Industrial water treatment";
            case "industrial_catalysis" -> "Industrial catalysts";
            case "plastic_processing" -> "Plastic Processing Industry";
            case "rubber_processing" -> "Rubber Processing Industry";
            case "compressed_air_system" -> "Compressed Air System";
            case "silicon_industry" -> "Silicon Industry";
            case "precious_metal" -> "Precious Metal Recovery Industry";
            case "nonferrous_metallurgy" -> "Nonferrous Metallurgy Industry";
            case "refractory_metallurgy" -> "Rare and Refractory Metallurgy Industry";
            case "rare_earth_metallurgy" -> "Rare Earth Metallurgy Industry";
            case "dispersed_metal_recovery" -> "Dispersed Metal Recovery Industry";
            case "nonmetallic_minerals" -> "Nonmetallic Mineral Processing Industry";
            case "precision_manufacturing" -> "Precision Manufacturing Industry";
            case "petroleum" -> "Petroleum Industry";
            default -> "Industrial chain";
        };
    }

    private static String industrialFocusZh(String domain) {
        return switch (domain) {
            case "primitive" -> "Mud, Errors in wood and fire, We have to get it down to acceptable limits. ";
            case "sorghum_bioplastic", "oil_palm", "pine_tree", "eucalyptus_tree", "eucommia_tree",
                    "lacquer_tree", "castor", "sisal", "jojoba", "rubber_tree" ->
                    "Water content rate of seasonal raw materials, Fiber structure and fat composition fluctuated, Artificial experience no longer supports continuous production. ";
            case "iron_metallurgy", "copper_metallurgy", "aluminum_metallurgy", "nonferrous_metallurgy",
                    "refractory_metallurgy", "rare_earth_metallurgy", "dispersed_metal_recovery",
                    "precious_metal" ->
                    "Ores grade, The obscurity destination and the heat use must be managed simultaneously, Otherwise, every increase in production will magnify the loss. ";
            case "chlor_alkali", "electrochemistry", "petroleum", "biochemistry", "industrial_catalysis" ->
                    "Once the reaction has lost its purity,, Control of concentrations and time spent in stay, The entire chemical route will be degraded from the production line to the test table. ";
            case "nanomaterials", "silicon_industry", "quantum_industry", "optics" ->
                    "And the scale continues to shrink, Surface defects, Cleanliness and positioning errors will determine success or failure sooner than the raw material itself. ";
            case "cryogenic_engineering", "refrigeration", "industrial_gases", "helium3_extraction" ->
                    "Temperature, Pressure and phase-change windows no longer allow for sensory reconciliation; Even a small deviation can make expensive gas and cooling useless. ";
            case "fluid_dynamics", "industrial_water_treatment", "compressed_air_system" ->
                    "Fluid pressure, Cleanliness and supply rhythms began to become the basic conditions for plant-wide sharing, Any weak link slows down all machines. ";
            case "standard_industry", "precision_manufacturing", "surface_engineering", "powder_metallurgy",
                    "ceramics", "textile_composites", "plastic_processing", "rubber_processing" ->
                    "Dimensions, Strength and consistency begin to determine whether a mass assembly is possible; A single sample is far from a stable industrial component. ";
            case "microwave" ->
                    "The heat must be deposited in the material in a controlled manner, Otherwise, the speed increase will only be used to burn the equipment in an unequal manner. ";
            case "nuclear_fuel_cycle", "fusion_fuel", "superalloys" ->
                    "High energy density magnifies the error to the material boundary, Fuel purification, The temperature-retarding structure and the recycling ring must be completed before power growth. ";
            case "paper_packaging" ->
                    "Fibre orientation, The humidity and the pressure material determine that the packaging is not an accessory, Its the last standard for keeping industrial logistics really closed. ";
            case "nonmetallic_minerals" ->
                    "Particle, The purity and mineral phase determine whether the ordinary powder can be followed by electrons, Stable materials for durable materials and chemical plants. ";
            default ->
                    "As the amount of material and energy throughput continues to rise,, Manual switching and temporary stacking are no longer sustainable. ";
        };
    }

    private static String stageEraZh(int stage) {
        return switch (stage) {
            case 1, 2, 3, 4 -> "The mechanical age";
            case 5, 6, 7, 8 -> "The steam age";
            case 9, 10, 11, 12 -> "Fuel and electricity transition";
            case 13, 14, 15, 16 -> "The Electro-Technology Age";
            case 17, 18, 19 -> "The Nuclear Age";
            case 20, 21, 22, 23, 24 -> "fusion Age";
            default -> "Final industry";
        };
    }

    private static String stars(int value) {
        return "*".repeat(Math.max(1, Math.min(5, value)));
    }

    private static String recommendationReasonEn(UltraResearchCatalog.MachineProfile profile) {
        return profile.recommendation().stars() >= 4
                ? "It supports the main progression route."
                : "Use it when this production branch is active.";
    }

    private static String recommendationReasonZh(UltraResearchCatalog.MachineProfile profile) {
        return profile.recommendation().stars() >= 4
                ? "Use it when this production branch is active"
                : "Construction only when the counterpart line is activated. ";
    }

    private static String alternativeEn(UltraResearchCatalog.MachineProfile profile) {
        return profile.stage() <= 8 ? "Earlier mechanical equipment."
                : profile.stage() <= 16 ? "A lower-tier batch line."
                : "A dedicated late-game production branch.";
    }

    private static String alternativeZh(UltraResearchCatalog.MachineProfile profile) {
        return profile.stage() <= 8 ? "A dedicated late-game production branch"
                : profile.stage() <= 16 ? "Low-level batch line. "
                : "Specialized late production feeder. ";
    }

    private static String milestoneCapabilityZh(String id) {
        return switch (id) {
            case "mechanical_foundation" -> "Stable rotational power and basic processing";
            case "thermal_logistics" -> "Continuous steam, fuel and pressure logistics";
            case "electric_automation" -> "Expandable electrical grids and automated assembly";
            case "precision_materials" -> "High-purity materials, cold processing and parallel lines";
            case "field_infrastructure" -> "Fusion-scale fields, superconductivity and high-energy tooling";
            case "cosmic_industry" -> "Quantum computation, spacetime materials and terminal industry";
            default -> "Industrial capacity leaps";
        };
    }

    private static String milestoneThroughputZh(String id) {
        return switch (id) {
            case "mechanical_foundation" -> "From hand work to sustained 10-100 SU/t lines";
            case "thermal_logistics" -> "100-1,000 SU/t with batch fuel buffering";
            case "electric_automation" -> "1,000-10,000 FE/t across a regulated grid";
            case "precision_materials" -> "Parallel process cells with high-purity feed buffers";
            case "field_infrastructure" -> "10,000-1,000,000 FE/t with high-field infrastructure";
            case "cosmic_industry" -> "Rare batch outputs with controlled multi-billion FE projects";
            default -> "Increasing industrial throughput";
        };
    }

    private static String milestoneInfrastructureZh(String id) {
        return switch (id) {
            case "mechanical_foundation" -> "Shafts, gear ratios and safe low-pressure steam";
            case "thermal_logistics" -> "Pressure vessels, valves, steam buses and combustion support";
            case "electric_automation" -> "Gas turbines, DC conversion, AC distribution and circuits";
            case "precision_materials" -> "Low-temperature handling, precision machines and material buses";
            case "field_infrastructure" -> "Cryogenic loops, superconducting magnets and containment";
            case "cosmic_industry" -> "Exotic containment, megastructures and cosmic logistics";
            default -> "Industrial infrastructure";
        };
    }

    private static String milestoneRecoveryZh(String id) {
        return switch (id) {
            case "mechanical_foundation" -> "Wood residue and worn parts return through basic crushing";
            case "thermal_logistics" -> "Fuel residues become char, heat or controlled disposal";
            case "electric_automation" -> "Chemical streams gain recovery and routing outlets";
            case "precision_materials" -> "Catalyst, black liquor and metal scrap reuse loops";
            case "field_infrastructure" -> "Spent high-energy feed returns through dedicated recovery";
            case "cosmic_industry" -> "Endgame waste particle reclaim and explicit disposal endpoints";
            default -> "By-products have traceable movements";
        };
    }

    private static String spiralChinese(String value) {
        return switch (value) {
            case "mechanical_torque" -> "Mechanical twist";
            case "gearbox_torque" -> "Gear box twitching";
            case "steam_pressure" -> "Steam Pressure";
            case "high_pressure_preheat" -> "High pressure preheat";
            case "fuel_throughput" -> "Fuel ingestion";
            case "combustion_stability" -> "Burning stable";
            case "grid_instability" -> "The grid is unstable";
            case "regulated_power_grid" -> "The voltage grid";
            case "cryogenic_heat_leak" -> "Cold heat leak";
            case "coolant_recirculation" -> "Colding media backstream";
            case "terminal_energy_density" -> "Final energy density";
            case "singularity_retrofit" -> "Odds conversion";
            case "mechanical_legacy_upgrade" -> "The mechanical age line";
            case "steam_legacy_upgrade" -> "The steam age upgrade line";
            case "combustion_legacy_upgrade" -> "The Inner Fire Age Upgrading Line";
            case "grid_legacy_upgrade" -> "Power age upgrade line";
            case "cryogenic_legacy_upgrade" -> "The heat-time escalation line";
            case "singularity_legacy_upgrade" -> "The end of the magic";
            default -> value;
        };
    }

    private void integrationTranslation(String id, String englishTitle, String chineseTitle,
                                        String englishRecommendation, String chineseRecommendation,
                                        String englishSource, String chineseSource,
                                        String englishDestination, String chineseDestination) {
        String key = "integration.ultratech." + id;
        add(key + ".title", text(englishTitle, chineseTitle));
        add(key + ".recommendation", text(englishRecommendation, chineseRecommendation));
        add(key + ".source", text(englishSource, chineseSource));
        add(key + ".destination", text(englishDestination, chineseDestination));
    }

    private void loopTranslation(String id, String englishName, String chineseName,
                                 String englishDescription, String chineseDescription,
                                 String englishCondition, String chineseCondition) {
        String key = "recipe.ultratech.industrial_loop." + id;
        add(key + ".name", text(englishName, chineseName));
        add(key + ".description", text(englishDescription, chineseDescription));
        add(key + ".condition", text(englishCondition, chineseCondition));
    }

    private void ruinTranslations() {
        add("block.ultratech.weathered_metal_block", text("Weathered Metal Block", "Weathered Metal Block"));
        add("block.ultratech.weathered_glass", text("Weathered Glass", "Weathered Glass"));
        add("block.ultratech.ancient_steel", text("Ancient Steel", "Ancient Steel"));
        add("block.ultratech.ancient_circuitry", text("Ancient Circuitry", "Ancient Circuitry"));
        add("block.ultratech.ancient_core", text("Ancient Core", "Ancient Core"));
        add("block.ultratech.ancient_locked_door", text("Ancient Locked Door", "Ancient Locked Door"));
        add("block.ultratech.ruins_detector", text("Ruins Detector", "Ruins Detector"));
        add("block.ultratech.artifact_analysis_terminal", text("Artifact Analysis Terminal", "Artifact Analysis Terminal"));

        add("item.ultratech.ruins_key", text("Ruins Key", "Ruins Key"));
        add("item.ultratech.lunar_tech_fragment", text("Lunar Tech Fragment", "Lunar Tech Fragment"));
        add("item.ultratech.titanium_alloy_scrap", text("Titanium Alloy Scrap", "Titanium Alloy Scrap"));
        add("item.ultratech.research_data_fragment", text("Research Data Fragment", "Research Data Fragment"));
        add("item.ultratech.martian_tech_core", text("Martian Tech Core", "Martian Tech Core"));
        add("item.ultratech.rare_alloy_scrap", text("Rare Alloy Scrap", "Rare Alloy Scrap"));
        add("item.ultratech.geology_sample_container", text("Geology Sample Container", "Geology Sample Container"));
        add("item.ultratech.heat_resistant_alloy_component", text("Heat-Resistant Alloy Component", "Heat-Resistant Alloy Component"));
        add("item.ultratech.solar_array_fragment", text("Solar Array Fragment", "Solar Array Fragment"));
        add("item.ultratech.radiation_shielding_plate", text("Radiation Shielding Plate", "Radiation Shielding Plate"));
        add("item.ultratech.ice_drilling_core", text("Ice Drilling Core", "Ice Drilling Core"));
        add("item.ultratech.water_ice_sample_canister", text("Water-Ice Sample Canister", "Water-Ice Sample Canister"));
        add("item.ultratech.carbonaceous_chondrite_fragment", text("Carbonaceous Chondrite Fragment", "Carbonaceous Chondrite Fragment"));
        add("item.ultratech.corrosion_resistant_alloy", text("Corrosion-Resistant Alloy", "Corrosion-Resistant Alloy"));
        add("item.ultratech.sulfur_crystal_sample", text("Sulfur Crystal Sample", "Sulfur Crystal Sample"));
        add("item.ultratech.volcanic_activity_recorder", text("Volcanic Activity Recorder", "Volcanic Activity Recorder"));
        add("item.ultratech.deep_space_array_part", text("Deep Space Array Part", "Deep Space Array Part"));
        add("item.ultratech.cryogenic_sample_canister", text("Cryogenic Sample Canister", "Cryogenic Sample Canister"));
        add("item.ultratech.plutonian_crystal", text("Plutonian Crystal", "Plutonian Crystal"));
        add("item.ultratech.unanalysed_artifact", text("Unanalysed Artifact", "Unanalysed Artifact"));
        add("item.ultratech.refined_artifact_material", text("Refined Artifact Material", "Refined Artifact Material"));
        add("item.ultratech.ruins_excavator", text("Ruins Excavator", "Ruins Excavator"));
        for (int tier = 1; tier <= 5; tier++) {
            add("item.ultratech.archaeological_scanner_tier_" + tier,
                    text("Archaeological Scanner Mk." + tier, tier + "Archaeological Scanner Mk"));
        }

        add("container.ultratech.artifact_analysis_terminal", text("Artifact Analysis Terminal", "Artifact Analysis Terminal"));
        add("gui.ultratech.artifact_analysis.input", text("Artifact Input", "Artifact Input"));
        add("gui.ultratech.artifact_analysis.output", text("Decoded Output", "Decoded Output"));
        add("gui.ultratech.artifact_analysis.energy", text("Energy: %s / %s FE", "Energy: %s / %s FE"));
        add("gui.ultratech.artifact_analysis.status.0", text("Waiting for artifact", "Waiting for artifact"));
        add("gui.ultratech.artifact_analysis.status.1", text("Analyzing", "Analyzing"));
        add("gui.ultratech.artifact_analysis.status.2", text("Output blocked", "Output blocked"));
        add("gui.ultratech.artifact_analysis.status.3", text("Insufficient FE", "Insufficient FE"));
        add("gui.ultratech.artifact_analysis.status.4", text("Analysis complete", "Analysis complete"));

        add("tooltip.ultratech.archaeological_scanner.range", text("Scan range: %s blocks", "Scan range: %s blocks"));
        add("tooltip.ultratech.archaeological_scanner.cost", text("Cost: %s FE", "Cost: %s FE"));
        add("tooltip.ultratech.archaeological_scanner.target", text("Target: %s (%s, %s)", "Target: %s (%s, %s)"));
        add("message.ultratech.ruins.excavator_required", text("A ruins excavator is required.", "A ruins excavator is required"));
        add("message.ultratech.ruins.locked_door", text("The ancient lock requires a ruins key.", "The ancient lock requires a ruins key"));
        add("message.ultratech.ruins.door_unlocked", text("Ancient lock released.", "Ancient lock released"));
        add("message.ultratech.ruins.core_recovered", text("%s core recovered.", "%s core recovered"));
        add("message.ultratech.ruins.scanner_no_signal", text("No ruin signal in scan range.", "No ruin signal in scan range"));
        add("message.ultratech.ruins.scanner_need_energy", text("Scanner requires %s FE from a nearby high-capacity energy terminal.", "Scanner requires %s FE from a nearby high-capacity energy terminal"));
        add("message.ultratech.ruins.scanner_target", text("%s signal: %s, %s blocks, coordinates %s %s.",
                "%s signal: %s, %s blocks, coordinates %s %s"));
        add("message.ultratech.ruins.detector_none", text("No ruin signal", "No ruin signal"));
        add("message.ultratech.ruins.detector_status", text("Detector target: %s", "Detector target: %s"));
        add("gui.ultratech.spacecraft_console.monitor_ruins", text("Ruins: %s known / %s explored",
                "Ruins: %s known / %s explored"));
        add("gui.ultratech.spacecraft_console.ruin_coordinates", text("Known ruin: X %s, Z %s",
                "Known ruin: X %s, Z %s"));
        add("gui.ultratech.spacecraft_console.ruin_coordinates_unknown", text("Known ruin: unknown",
                "Known ruin: unknown"));

        add("ruin.ultratech.moon", text("Lunar", "Moon"));
        add("ruin.ultratech.mars", text("Martian", "Mars"));
        add("ruin.ultratech.mercury", text("Mercurian", "Mercury"));
        add("ruin.ultratech.ceres", text("Ceres", "Ceres"));
        add("ruin.ultratech.io", text("Ionian", "Io"));
        add("ruin.ultratech.pluto", text("Plutonian", "Pluto"));
    }

    private void superconductingFactoryTranslations() {
        for (SuperconductingFactoryKind kind : SuperconductingFactoryKind.values()) {
            add("block.ultratech." + kind.id(), text(kind.enName(), kind.zhName()));
            add("container.ultratech." + kind.id(), text(kind.enName(), kind.zhName()));
            add("item.ultratech." + kind.id(), text(kind.enName(), kind.zhName()));
        }
        for (SuperconductingLinkKind kind : SuperconductingLinkKind.values()) {
            add("block.ultratech." + kind.id(), text(kind.enName(), kind.zhName()));
        }
        add("gui.ultratech.superconducting_factory.research_locked",
                text("Research stage %s is required to form this superconducting facility.",
                        "Research stage %s is required to form this superconducting facility"));
        add("gui.ultratech.superconducting_factory.field",
                text("Magnetic field: %s T", "Magnetic field: %s T"));
        add("gui.ultratech.superconducting_factory.status.1", text("Structure incomplete", "Structure incomplete"));
        add("gui.ultratech.superconducting_factory.status.2", text("Running", "Running"));
        add("gui.ultratech.superconducting_factory.status.3", text("Insufficient FE", "Insufficient FE"));
        add("gui.ultratech.superconducting_factory.status.5", text("Research locked", "Research locked"));
        add("gui.ultratech.superconducting_factory.temperature",
                text("Process temperature: %s K", "Process temperature: %s K"));
        add("gui.ultratech.superconducting_factory.coil_temperature",
                text("Coil temperature: %s K", "Coil temperature: %s K"));
        add("gui.ultratech.superconducting_factory.fluid_temperature",
                text("Fluid temperature: %s K", "Fluid temperature: %s K"));
        add("gui.ultratech.superconducting_factory.cooling_reference",
                text("Superconducting reference: %s", "Superconducting reference: %s"));
        add("gui.ultratech.superconducting_factory.output_power",
                text("Output power: %s FE/t", "Output power: %s FE/t"));
    }

    private void scifiMegastructureTranslations() {
        for (SciFiMegastructureKind kind : SciFiMegastructureKind.values()) {
            add("block.ultratech." + kind.id(), text(kind.enName(), kind.zhName()));
            add("container.ultratech." + kind.id(), text(kind.enName(), kind.zhName()));
        }
        add("item.ultratech.compressed_iron_block", text("Compressed Iron Block", "Compressed Iron Block"));
        add("item.ultratech.compressed_alloy_block", text("Compressed Alloy Block", "Compressed Alloy Block"));
        add("item.ultratech.quantum_densified_matter", text("Quantum Densified Matter", "Quantum Densified Matter"));
        add("item.ultratech.strange_matter_precursor", text("Strange Matter Precursor", "Strange Matter Precursor"));
        add("item.ultratech.spacetime_anchor", text("Spacetime Anchor", "Spacetime Anchor"));
        add("item.ultratech.rift_stabilization_crystal", text("Rift Stabilization Crystal", "Rift Stabilization Crystal"));
        add("item.ultratech.spatial_distortion_lens", text("Spatial Distortion Lens", "Spatial Distortion Lens"));
        add("item.ultratech.reconstructed_matter", text("Reconstructed Matter", "Reconstructed Matter"));
        add("item.ultratech.waste_particle", text("Waste Particle", "Waste Particle"));
        add("item.ultratech.dimensional_crystal", text("Dimensional Crystal", "Dimensional Crystal"));
        add("item.ultratech.higher_dimensional_particle", text("Higher-Dimensional Particle", "Higher-Dimensional Particle"));
        add("item.ultratech.stargate_coordinate_data", text("Stargate Coordinate Data", "Stargate Coordinate Data"));
        add("item.ultratech.graviton_beam", text("Graviton Beam", "Graviton Beam"));
        add("item.ultratech.gravity_direction_matrix", text("Gravity Direction Matrix", "Gravity Direction Matrix"));
        add("item.ultratech.heavy_element_nucleus", text("Heavy Element Nucleus", "Heavy Element Nucleus"));
        add("item.ultratech.casimir_crystal", text("Casimir Crystal", "Casimir Crystal"));
        add("item.ultratech.time_crystal_ingot", text("Time Crystal Ingot", "Time Crystal Ingot"));
        add("item.ultratech.time_shift_field", text("Time Shift Field", "Time Shift Field"));
        add("item.ultratech.strange_matter_droplet", text("Strange Matter Droplet", "Strange Matter Droplet"));
        add("item.ultratech.anomalous_particle", text("Anomalous Particle", "Anomalous Particle"));
        add("item.ultratech.micro_singularity_core", text("Micro Singularity Core", "Micro Singularity Core"));
        add("item.ultratech.vacuum_shard", text("Vacuum Fracture Shard", "Vacuum Fracture Shard"));
        add("item.ultratech.cosmic_string_fragment", text("Cosmic String Fragment", "Cosmic String Fragment"));
        add("item.ultratech.magnetic_monopole", text("Magnetic Monopole", "Magnetic Monopole"));
        add("item.ultratech.ultimate_topological_composite", text("Ultimate Topological Composite", "Ultimate Topological Composite"));
        add("item.ultratech.causal_loop", text("Causal Loop", "Causal Loop"));
        add("item.ultratech.folded_membrane_fragment", text("Folded Membrane Fragment", "Folded Membrane Fragment"));
        add("item.ultratech.pure_state_matter", text("Pure-State Matter", "Pure-State Matter"));
        add("item.ultratech.parallel_universe_data", text("Parallel Universe Data", "Parallel Universe Data"));
        add("item.ultratech.closed_loop_space_node", text("Closed-Loop Space Node", "Closed-Loop Space Node"));
        add("item.ultratech.space_topology_crystal", text("Space Topology Crystal", "Space Topology Crystal"));
        add("item.ultratech.negative_mass_particle", text("Negative-Mass Particle", "Negative-Mass Particle"));
        addFluid("vacuum_energy_liquid", "Vacuum Energy Liquid", "Vacuum Energy Liquid");
        addFluid("dark_matter_energy", "Dark Matter Energy", "Dark Matter Energy");
        addFluid("negative_energy_beam", "Negative Energy Beam", "Negative Energy Beam");
        add("gui.ultratech.scifi_megastructure.research_locked",
                text("Research stage %s is required to form this megastructure.", "Research stage %s is required to form this megastructure"));
        add("gui.ultratech.scifi_megastructure.chain_locked",
                text("Complete the preceding megastructure production cycle first.", "Complete the preceding megastructure production cycle first"));
        add("gui.ultratech.scifi_megastructure.coolant",
                text("Liquid-helium reserve: %s%%", "Liquid-helium reserve: %s%%"));
        add("gui.ultratech.scifi_megastructure.stability",
                text("Field stability: %s%%", "Field stability: %s%%"));
        add("gui.ultratech.scifi_megastructure.output_power",
                text("Grid feedback: %s FE/t", "Grid feedback: %s FE/t"));
        add("gui.ultratech.scifi_megastructure.vacuum_energy",
                text("Vacuum energy reserve: %s mB", "Vacuum energy reserve: %s mB"));
        add("gui.ultratech.scifi_megastructure.vacuum_input",
                text("Vacuum-energy feed: %s mB", "Vacuum-energy feed: %s mB"));
        add("gui.ultratech.scifi_megastructure.negative_energy",
                text("Negative-energy reserve: %s mB", "Negative-energy reserve: %s mB"));
        add("gui.ultratech.scifi_megastructure.dimensions",
                text("Physical envelope: %s x %s x %s", "Physical envelope: %s x %s x %s"));
    }

    private void conceptMachineTranslations() {
        for (ConceptMachineKind kind : ConceptMachineKind.values()) {
            add("block.ultratech." + kind.id(), text(kind.enName(), kind.zhName()));
            add("container.ultratech." + kind.id(), text(kind.enName(), kind.zhName()));
        }
        add("item.ultratech.bose_einstein_condensate", text("Bose-Einstein Condensate", "Bose-Einstein Condensate"));
        add("item.ultratech.high_purity_single_crystal", text("High-Purity Single Crystal", "High-Purity Single Crystal"));
        add("item.ultratech.time_displaced_material", text("Time-Displaced Material", "Time-Displaced Material"));
        add("item.ultratech.shadow_matter_ingot", text("Shadow Matter Ingot", "Shadow Matter Ingot"));
        add("item.ultratech.bosonized_material", text("Bosonized Material", "Bosonized Material"));
        add("item.ultratech.magnetic_confinement_bottle", text("Magnetic Confinement Bottle", "Magnetic Confinement Bottle"));
        add("item.ultratech.superconducting_magnet", text("Superconducting Magnet", "Superconducting Magnet"));
        add("item.ultratech.superconducting_cable", text("Superconducting Cable", "Superconducting Cable"));

        add("gui.ultratech.concept_machine.fluid", text("Input fluid: %s mB", "Input fluid: %s mB"));
        add("gui.ultratech.concept_machine.output_fluid", text("Output fluid: %s mB", "Output fluid: %s mB"));
        add("gui.ultratech.concept_machine.metric", text("Field metric: %s", "Field metric: %s"));
        add("gui.ultratech.concept_machine.temperature", text("Temperature: %s mK", "Temperature: %s mK"));
        add("gui.ultratech.concept_machine.efficiency", text("Detection efficiency: %s%%", "Detection efficiency: %s%%"));
        add("gui.ultratech.concept_machine.phase", text("Cycle phase: %s", "Cycle phase: %s"));
        add("gui.ultratech.concept_machine.daily_uses", text("Daily remaining uses: %s", "Daily remaining uses: %s"));
        add("gui.ultratech.concept_machine.offset", text("Temporal offset: %s", "Temporal offset: %s"));
        add("gui.ultratech.concept_machine.stability", text("Planar stability: %s%%", "Planar stability: %s%%"));
        add("gui.ultratech.concept_machine.analysis", text("Bosonic analysis: %s%%", "Bosonic analysis: %s%%"));
        add("gui.ultratech.concept_machine.observation", text("Observation state: %s", "Observation state: %s"));
        add("gui.ultratech.concept_machine.cooldown", text("Cooldown: %s ticks", "Cooldown: %s ticks"));
        add("gui.ultratech.concept_machine.output_rate", text("Current output: %s /t", "Current output: %s /t"));
        add("gui.ultratech.concept_machine.structure_ready",
                text("Local %s x %s x %s casing is ready", "Local %s x %s x %s casing is ready"));
        add("gui.ultratech.concept_machine.structure_missing",
                text("Build a %s x %s x %s nihility-casing envelope from the controller's front-bottom corner",
                        "Build a %s x %s x %s nihility-casing envelope from the controllers front-bottom corner"));
        add("gui.ultratech.concept_machine.status.0", text("Online", "Running"));
        add("gui.ultratech.concept_machine.status.1", text("Structure incomplete", "Structure incomplete"));
        add("gui.ultratech.concept_machine.status.2", text("Insufficient FE", "Insufficient FE"));
        add("gui.ultratech.concept_machine.status.3", text("Fluid supply required", "Fluid supply required"));
        add("gui.ultratech.concept_machine.status.4", text("Input required", "Input required"));
        add("gui.ultratech.concept_machine.status.5", text("Output blocked", "Output blocked"));
        add("gui.ultratech.concept_machine.status.6", text("Altitude above Y=200 required", "Altitude above Y=200 required"));
        add("gui.ultratech.concept_machine.status.7", text("Cooling down", "Cooling down"));
        add("gui.ultratech.concept_machine.status.8", text("Daily causal limit reached", "Daily causal limit reached"));
        add("gui.ultratech.concept_machine.status.9", text("Observer interference", "Observer interference"));
        add("gui.ultratech.concept_machine.selection.delayed_choice_selector.0",
                text("Target: high-purity single crystal", "Target: high-purity single crystal"));
        add("gui.ultratech.concept_machine.selection.delayed_choice_selector.1",
                text("Target: shadow matter ingot", "Target: shadow matter ingot"));
        add("gui.ultratech.concept_machine.selection.delayed_choice_selector.2",
                text("Target: time-displaced material", "Target: time-displaced material"));
        add("gui.ultratech.concept_machine.selection.cosmic_benchmark_resetter.0",
                text("Constant: speed of light", "Constant: speed of light"));
        add("gui.ultratech.concept_machine.selection.cosmic_benchmark_resetter.1",
                text("Constant: gravitational constant", "Constant: gravitational constant"));
        add("gui.ultratech.concept_machine.selection.cosmic_benchmark_resetter.2",
                text("Constant: Planck constant", "Constant: Planck constant"));
    }

    private void cosmicMegamachineTranslations() {
        for (CosmicMegamachineKind kind : CosmicMegamachineKind.values()) {
            add("block.ultratech." + kind.id(), text(kind.enName(), kind.zhName()));
            add("container.ultratech." + kind.id(), text(kind.enName(), kind.zhName()));
        }
        add("item.ultratech.entanglement_link", text("Entanglement Link Pair", "Entanglement Link Pair"));
        add("item.ultratech.timelike_particle", text("Timelike Particle", "Timelike Particle"));
        add("item.ultratech.cosmic_string_wire", text("Cosmic String Wire", "Cosmic String Wire"));
        add("item.ultratech.black_hole_matter", text("Black Hole Matter", "Black Hole Matter"));
        add("item.ultratech.dimensional_stripping", text("Dimensional Stripping", "Dimensional Stripping"));
        add("item.ultratech.dimensional_fragment", text("Dimensional Fragment", "Dimensional Fragment"));
        add("item.ultratech.temporal_completion_capsule", text("Temporal Completion Capsule", "Temporal Completion Capsule"));
        add("item.ultratech.stable_wormhole", text("Stable Wormhole", "Stable Wormhole"));
        add("item.ultratech.warp_drive_core", text("Warp Drive Core", "Warp Drive Core"));
        add("item.ultratech.dimension_barrier_projector", text("Dimension Barrier Projector", "Dimension Barrier Projector"));
        add("item.ultratech.universe_reset_device", text("Universe Reset Device", "Universe Reset Device"));
        add("gui.ultratech.cosmic_gate.project.0", text("Project: grid synchronization", "Project: grid synchronization"));
        add("gui.ultratech.cosmic_gate.project.1", text("Project: stable wormhole", "Project: stable wormhole"));
        add("gui.ultratech.cosmic_gate.project.2", text("Project: warp drive", "Project: warp drive"));
        add("gui.ultratech.cosmic_gate.project.3", text("Project: dimension barrier", "Project: dimension barrier"));
        add("gui.ultratech.cosmic_gate.project.4", text("Project: universe reset", "Project: universe reset"));
        add("gui.ultratech.cosmic_megamachine.research_locked",
                text("Research stage %s is required to assemble this machine.", "Research stage %s is required to assemble this machine"));
        add("gui.ultratech.cosmic_megamachine.structure_ready",
                text("Standalone %s x %s x %s cosmic shell formed", "Standalone %s x %s x %s cosmic shell formed"));
        add("gui.ultratech.cosmic_megamachine.structure_missing",
                text("Build a full %s x %s x %s nihility shell with %s vents and %s circuitry blocks.",
                        "Build a full %s x %s x %s nihility shell with %s vents and %s circuitry blocks"));
        add("gui.ultratech.cosmic_megamachine.shell", text("Shell: %s / %s", "Shell: %s / %s"));
        add("gui.ultratech.cosmic_megamachine.vents", text("Required vents: %s", "Required vents: %s"));
        add("gui.ultratech.cosmic_megamachine.coherence", text("Entanglement coherence: %s%%", "Entanglement coherence: %s%%"));
        add("gui.ultratech.cosmic_megamachine.beam", text("Beam convergence: %s%%", "Beam convergence: %s%%"));
        add("gui.ultratech.cosmic_megamachine.tension", text("String tension: %s%%", "String tension: %s%%"));
        add("gui.ultratech.cosmic_megamachine.mass", text("Contained mass: %s", "Contained mass: %s"));
        add("gui.ultratech.cosmic_megamachine.rift", text("Rift phase: %s", "Rift phase: %s"));
        add("gui.ultratech.cosmic_megamachine.interval_metric",
                text("Simulated interval: %s minutes", "Simulated interval: %s minutes"));
        add("gui.ultratech.cosmic_megamachine.output", text("Hawking/grid output: %s FE/t", "Hawking/grid output: %s FE/t"));
        add("gui.ultratech.cosmic_megamachine.interval.0", text("Interval: 10 minutes", "Interval: 10 minutes"));
        add("gui.ultratech.cosmic_megamachine.interval.1", text("Interval: 30 minutes", "Interval: 30 minutes"));
        add("gui.ultratech.cosmic_megamachine.interval.2", text("Interval: 60 minutes", "Interval: 60 minutes"));
        add("gui.ultratech.cosmic_megamachine.status.0", text("Online", "Running"));
        add("gui.ultratech.cosmic_megamachine.status.1", text("Structure incomplete", "Structure incomplete"));
        add("gui.ultratech.cosmic_megamachine.status.2", text("Research locked", "Research locked"));
        add("gui.ultratech.cosmic_megamachine.status.3", text("Insufficient FE", "Insufficient FE"));
        add("gui.ultratech.cosmic_megamachine.status.4", text("Input batch required", "Input batch required"));
        add("gui.ultratech.cosmic_megamachine.status.5", text("Output blocked", "Output blocked"));
    }

    private void electrochemistryTranslations() {
        addProcessMachine("water_electrolyzer", "Water Electrolyzer", "Water Electrolyzer");
        addProcessMachine("electroplating_tank", "Electroplating Tank", "Electroplating Tank");
        addProcessMachine("anodizing_tank", "Anodizing Tank", "Anodizing Tank");
        addProcessMachine("electrodialyzer", "Electrodialyzer", "Electrodialyzer");
        addProcessMachine("organic_electrosynthesis_reactor", "Organic Electrosynthesis Reactor", "Organic Electrosynthesis Reactor");
        addProcessMachine("plating_thickness_tester", "Plating Thickness Tester", "Plating Thickness Tester");
        add("gui.ultratech.electrochemistry.insulated_structure",
                text("Elite insulated 3x3x3 structure required", "Elite insulated 3x3x3 structure required"));
        add("gui.ultratech.electrochemistry.temperature",
                text("Electrolysis temperature: >800 C", "Electrolysis temperature: >800 C"));
        add("gui.ultratech.electrochemistry.membrane",
                text("Membrane separation active", "Membrane separation active"));
        add("gui.ultratech.electrochemistry.plating",
                text("Plating electrolyte selected", "Plating electrolyte selected"));
        add("gui.ultratech.electrochemistry.quality_report",
                text("Quality report ready", "Quality report ready"));

        addProcessItem("electrochemical_catalyst", "Electrochemical Catalyst", "Electrochemical Catalyst");
        addProcessItem("copper_plated_component", "Copper-Plated Component", "Copper-Plated Component");
        addProcessItem("nickel_plated_component", "Nickel-Plated Component", "Nickel-Plated Component");
        addProcessItem("chromium_plated_component", "Chromium-Plated Component", "Chromium-Plated Component");
        addProcessItem("zinc_plated_component", "Zinc-Plated Component", "Zinc-Plated Component");
        addProcessItem("gold_plated_component", "Gold-Plated Component", "Gold-Plated Component");
        addProcessItem("silver_plated_component", "Silver-Plated Component", "Silver-Plated Component");
        addProcessItem("platinum_plated_component", "Platinum-Plated Component", "Platinum-Plated Component");
        addProcessItem("anodized_aluminum_natural", "Natural Anodized Aluminum Component", "Natural Anodized Aluminum Component");
        addProcessItem("anodized_aluminum_red", "Red Anodized Aluminum Component", "Red Anodized Aluminum Component");
        addProcessItem("anodized_aluminum_blue", "Blue Anodized Aluminum Component", "Blue Anodized Aluminum Component");
        addProcessItem("anodized_aluminum_gold", "Gold Anodized Aluminum Component", "Gold Anodized Aluminum Component");
        addProcessItem("anodized_aluminum_green", "Green Anodized Aluminum Component", "Green Anodized Aluminum Component");
        addProcessItem("anodized_aluminum_purple", "Purple Anodized Aluminum Component", "Purple Anodized Aluminum Component");
        addProcessItem("anodized_aluminum_black", "Black Anodized Aluminum Component", "Black Anodized Aluminum Component");
        addProcessItem("plating_quality_report", "Plating Quality Report", "Plating Quality Report");

        addFluid("electrochemical_oxygen", "Electrochemical Oxygen", "Electrochemical Oxygen");
        addFluid("copper_plating_electrolyte", "Copper Plating Electrolyte", "Copper Plating Electrolyte");
        addFluid("nickel_plating_electrolyte", "Nickel Plating Electrolyte", "Nickel Plating Electrolyte");
        addFluid("chromium_plating_electrolyte", "Chromium Plating Electrolyte", "Chromium Plating Electrolyte");
        addFluid("zinc_plating_electrolyte", "Zinc Plating Electrolyte", "Zinc Plating Electrolyte");
        addFluid("gold_plating_electrolyte", "Gold Plating Electrolyte", "Gold Plating Electrolyte");
        addFluid("silver_plating_electrolyte", "Silver Plating Electrolyte", "Silver Plating Electrolyte");
        addFluid("platinum_plating_electrolyte", "Platinum Plating Electrolyte", "Platinum Plating Electrolyte");
        addFluid("anodizing_electrolyte", "Sulfuric Anodizing Electrolyte", "Sulfuric Anodizing Electrolyte");
        addFluid("mixed_salt_solution", "Mixed Salt Solution", "Mixed Salt Solution");
        addFluid("purified_water", "Electrodialysis Purified Water", "Electrodialysis Purified Water");
        addFluid("concentrated_brine", "Concentrated Brine", "Concentrated Brine");
        addFluid("organic_electrosynthesis_precursor", "Organic Electrosynthesis Precursor", "Organic Electrosynthesis Precursor");
        addFluid("glyoxylic_acid_solution", "Glyoxylic Acid Solution", "Glyoxylic Acid Solution");
        addFluid("sorbic_acid_solution", "Sorbic Acid Solution", "Sorbic Acid Solution");
        addFluid("tetraethyl_lead_solution", "Tetraethyl Lead Additive", "Tetraethyl Lead Additive");
    }

    private void nanoCryogenicTranslations() {
        for (IndustrialProcessMachine machine : IndustrialProcessMachine.MACHINES) {
            if (machine.module() == IndustrialProcessModule.NANOMATERIALS
                    || machine.module() == IndustrialProcessModule.CRYOGENIC_ENGINEERING) {
                addProcessMachine(machine.id(), machine.enName(), machine.zhName());
            }
        }
        for (IndustrialProcessMaterial material : IndustrialProcessMaterial.MATERIALS) {
            if (material.module() == IndustrialProcessModule.NANOMATERIALS
                    || material.module() == IndustrialProcessModule.CRYOGENIC_ENGINEERING) {
                addProcessItem(material.id(), material.enName(), material.zhName());
            }
        }
        for (IndustrialFluid fluid : IndustrialFluid.FLUIDS) {
            if (fluid.family().equals("nanomaterials") || fluid.family().equals("cryogenic")) {
                addFluid(fluid.id(), fluid.enName(), fluid.zhName());
            }
        }
        add("gui.ultratech.cryogenic_multiblock.structure_required",
                text("Insulated cryogenic multiblock structure required", "Insulated cryogenic multiblock structure required"));
        add("gui.ultratech.cryogenic_multiblock.air_fractionation",
                text("3x3x6 Advanced fractionation column", "3x3x6 Advanced fractionation column"));
        add("gui.ultratech.cryogenic_multiblock.storage_tank",
                text("3x3x4 Elite insulated storage tank", "3x3x4 Elite insulated storage tank"));
        add("gui.ultratech.cryogenic_multiblock.dilution_refrigerator",
                text("3x3x5 Ultimate dilution refrigerator", "3x3x5 Ultimate dilution refrigerator"));
        add("gui.ultratech.nanomaterials.cryogenic_milling",
                text("Liquid nitrogen cooling prevents nano-powder oxidation",
                        "Liquid nitrogen cooling prevents nano-powder oxidation"));
        add("gui.ultratech.nanomaterials.millikelvin",
                text("mK environment enables quantum-material activation",
                        "mK environment enables quantum-material activation"));
        add("gui.ultratech.cryogenic.temperature_readout",
                text("T: %s mK", "Temperature: %s mK"));
        add("gui.ultratech.cryogenic.temperature_detail",
                text("Dilution stage: %s mK | %s", "Dilution stage: %s mK | %s"));
        add("gui.ultratech.cryogenic.evaporation_readout",
                text("Loss: %s mB / 10s", "Loss: %s mB / 10s"));
        add("gui.ultratech.cryogenic.evaporation_detail",
                text("Insulated tank loss: %s mB / 10 seconds | %s",
                        "Insulated tank loss: %s mB / 10 seconds | %s"));
        add("gui.ultratech.cryogenic.structure_readout",
                text("Structure: %s", "Structure: %s"));
        add("gui.ultratech.cryogenic.structure_ready",
                text("Ready", "Ready"));
        add("gui.ultratech.cryogenic.structure_incomplete",
                text("Incomplete", "Incomplete"));
    }

    private void opticsTranslations() {
        for (IndustrialProcessMachine machine : IndustrialProcessMachine.MACHINES) {
            if (machine.module() == IndustrialProcessModule.OPTICS) {
                addProcessMachine(machine.id(), machine.enName(), machine.zhName());
            }
        }
        for (IndustrialProcessMaterial material : IndustrialProcessMaterial.MATERIALS) {
            if (material.module() == IndustrialProcessModule.OPTICS) {
                addProcessItem(material.id(), material.enName(), material.zhName());
            }
        }
        for (IndustrialFluid fluid : IndustrialFluid.FLUIDS) {
            if (fluid.family().equals("optics")) {
                addFluid(fluid.id(), fluid.enName(), fluid.zhName());
            }
        }
        add("gui.ultratech.optics.multiblock_required",
                text("Optical multiblock structure required", "Optical multiblock structure required"));
        add("gui.ultratech.optics.melting_furnace",
                text("3x3x4 Elite refractory optical furnace", "3x3x4 Elite refractory optical furnace"));
        add("gui.ultratech.optics.drawing_tower",
                text("3x3x6 Ultimate optical fiber drawing tower", "3x3x6 Ultimate optical fiber drawing tower"));
    }

    private void advancedIndustryTranslations() {
        for (IndustrialProcessMachine machine : IndustrialProcessMachine.MACHINES) {
            if (machine.module() == IndustrialProcessModule.STANDARD_INDUSTRY
                    || machine.module() == IndustrialProcessModule.MICROWAVE
                    || machine.module() == IndustrialProcessModule.QUANTUM_INDUSTRY) {
                addProcessMachine(machine.id(), machine.enName(), machine.zhName());
            }
        }
        for (IndustrialProcessMaterial material : IndustrialProcessMaterial.MATERIALS) {
            if (material.module() == IndustrialProcessModule.STANDARD_INDUSTRY
                    || material.module() == IndustrialProcessModule.MICROWAVE
                    || material.module() == IndustrialProcessModule.QUANTUM_INDUSTRY) {
                addProcessItem(material.id(), material.enName(), material.zhName());
            }
        }
        for (IndustrialFluid fluid : IndustrialFluid.FLUIDS) {
            if (fluid.family().equals("standard_industry") || fluid.family().equals("microwave")
                    || fluid.family().equals("quantum_industry")) {
                addFluid(fluid.id(), fluid.enName(), fluid.zhName());
            }
        }
        add("gui.ultratech.microwave.shielding_readout", text("Shielding: %s%%", "Shielding: %s%%"));
        add("gui.ultratech.microwave.radiation_readout", text("Radiation: %s RU", "Radiation: %s RU"));
        add("gui.ultratech.microwave.shielding_detail",
                text("Shielding must keep radiation at or below 250 RU before operation.",
                        "Shielding must keep radiation at or below 250 RU before operation"));
        add("gui.ultratech.microwave.structure_incomplete",
                text("3x3x3 Elite shielded sintering chamber required",
                        "3x3x3 Elite shielded sintering chamber required"));
        add("gui.ultratech.quantum_mbe.multiblock_required",
                text("3x3x4 Singularity MBE chamber with an adjacent vacuum pump required",
                        "3x3x4 Singularity MBE chamber with an adjacent vacuum pump required"));
    }

    private void midgameIndustryTranslations() {
        addBlockIfAbsent("uranium_gas_centrifuge_head", "Uranium Gas Centrifuge", "Uranium Gas Centrifuge");
        for (IndustrialProcessMachine machine : IndustrialProcessMachine.MACHINES) {
            if (isMidgameIndustryModule(machine.module())) {
                addProcessMachine(machine.id(), machine.enName(), machine.zhName());
            }
        }
        for (IndustrialProcessMaterial material : IndustrialProcessMaterial.MATERIALS) {
            if (isMidgameIndustryModule(material.module())) {
                addProcessItem(material.id(), material.enName(), material.zhName());
            }
        }
        for (IndustrialFluid fluid : IndustrialFluid.FLUIDS) {
            if (switch (fluid.family()) {
                case "nuclear_fuel", "ceramics", "textile_composites", "paper_packaging", "biochemistry",
                        "refrigeration", "industrial_gases", "fusion_fuel", "helium3_extraction" -> true;
                default -> false;
            }) {
                addFluid(fluid.id(), fluid.enName(), fluid.zhName());
            }
        }
        add("gui.ultratech.nuclear_fuel.radiation", text("Radiation: %s RU (%s)", "Radiation: %s RU (%s)"));
        add("gui.ultratech.nuclear_fuel.containment", text("Containment: %s%%", "Containment: %s%%"));
        add("gui.ultratech.nuclear_fuel.radiation_detail",
                text("Simulated radiation dose: %s RU. Current state: %s.",
                        "Simulated radiation dose: %s RU. Current state: %s"));
        add("gui.ultratech.nuclear_fuel.status.safe", text("Safe", "Safe"));
        add("gui.ultratech.nuclear_fuel.status.warning", text("Warning", "Warning"));
        add("gui.ultratech.nuclear_fuel.status.danger", text("Danger", "Danger"));
        add("gui.ultratech.midgame_multiblock.required",
                text("Required industrial multiblock is incomplete", "Required industrial multiblock is incomplete"));
    }

    private void infrastructureIndustryTranslations() {
        for (IndustrialProcessMachine machine : IndustrialProcessMachine.MACHINES) {
            if (machine.module() == IndustrialProcessModule.INDUSTRIAL_WATER_TREATMENT
                    || machine.module() == IndustrialProcessModule.INDUSTRIAL_CATALYSIS) {
                addProcessMachine(machine.id(), machine.enName(), machine.zhName());
            }
        }
        for (IndustrialProcessMaterial material : IndustrialProcessMaterial.MATERIALS) {
            if (material.module() == IndustrialProcessModule.INDUSTRIAL_WATER_TREATMENT
                    || material.module() == IndustrialProcessModule.INDUSTRIAL_CATALYSIS) {
                addProcessItem(material.id(), material.enName(), material.zhName());
            }
        }
        for (IndustrialFluid fluid : IndustrialFluid.FLUIDS) {
            if (fluid.family().equals("industrial_water_treatment") || fluid.family().equals("industrial_catalysis")) {
                addFluid(fluid.id(), fluid.enName(), fluid.zhName());
            }
        }
        add("gui.ultratech.water_treatment.quality", text("Water grade: %s", "Water grade: %s"));
        add("gui.ultratech.water_treatment.compliance", text("Process compliance: %s%%", "Process compliance: %s%%"));
        add("gui.ultratech.water_treatment.monitoring", text("Monitoring: %s", "Monitoring: %s"));
        add("gui.ultratech.water_treatment.quality_detail",
                text("Water grade: %s | Process compliance: %s%%", "Water grade: %s | Process compliance: %s%%"));
        add("gui.ultratech.water_treatment.status.compliant", text("Compliant", "Compliant"));
        add("gui.ultratech.water_treatment.status.waiting", text("Awaiting sample", "Awaiting sample"));
        add("gui.ultratech.water_treatment.grade.industrial_raw", text("Industrial raw water", "Industrial raw water"));
        add("gui.ultratech.water_treatment.grade.cooling", text("Cooling water", "Cooling water"));
        add("gui.ultratech.water_treatment.grade.boiler_feed", text("Boiler feedwater", "Boiler feedwater"));
        add("gui.ultratech.water_treatment.grade.process_pure", text("Process pure water", "Process pure water"));
        add("gui.ultratech.water_treatment.grade.high_purity", text("High-purity water", "High-Purity Water"));
        add("gui.ultratech.water_treatment.grade.ultrapure", text("Ultrapure water", "Ultrapure Water"));

        add("gui.ultratech.catalysis.quality", text("Catalyst quality: %s%%", "Catalyst quality: %s%%"));
        add("gui.ultratech.catalysis.cycles", text("Regeneration cycles: %s", "Regeneration cycles: %s"));
        add("gui.ultratech.catalysis.quality_detail",
                text("Catalyst quality: %s%% | Regeneration cycles: %s",
                        "Catalyst quality: %s%% | Regeneration cycles: %s"));
    }

    private void materialProcessingTranslations() {
        for (IndustrialProcessMachine machine : IndustrialProcessMachine.MACHINES) {
            if (machine.module() == IndustrialProcessModule.PLASTIC_PROCESSING
                    || machine.module() == IndustrialProcessModule.RUBBER_PROCESSING
                    || machine.module() == IndustrialProcessModule.COMPRESSED_AIR_SYSTEM) {
                addProcessMachine(machine.id(), machine.enName(), machine.zhName());
            }
        }
        for (IndustrialProcessMaterial material : IndustrialProcessMaterial.MATERIALS) {
            if (material.module() == IndustrialProcessModule.PLASTIC_PROCESSING
                    || material.module() == IndustrialProcessModule.RUBBER_PROCESSING
                    || material.module() == IndustrialProcessModule.COMPRESSED_AIR_SYSTEM) {
                addProcessItem(material.id(), material.enName(), material.zhName());
            }
        }
        for (IndustrialFluid fluid : IndustrialFluid.FLUIDS) {
            if (fluid.family().equals("compressed_air")) {
                addFluid(fluid.id(), fluid.enName(), fluid.zhName());
            }
        }
        add("gui.ultratech.pneumatic.pressure", text("Pressure: %s kPa", "Pressure: %s kPa"));
        add("gui.ultratech.pneumatic.flow", text("Instant flow: %s mB/t", "Instant flow: %s mB/t"));
        add("gui.ultratech.pneumatic.dew_point", text("Dew point: %s C", "Dew point: %s C"));
        add("gui.ultratech.pneumatic.air_quality", text("Air quality: %s%%", "Air quality: %s%%"));
        add("gui.ultratech.pneumatic.redstone", text("Redstone output: %s / 15", "Redstone output: %s / 15"));
        add("gui.ultratech.pneumatic.normal", text("Normal", "Normal"));
        add("gui.ultratech.pneumatic.alarm", text("Dew-point alarm", "Dew-point alarm"));
        add("gui.ultratech.pneumatic.flow_detail",
                text("Instantaneous airflow: %s mB/t | Redstone: %s / 15",
                        "Instantaneous airflow: %s mB/t | Redstone: %s / 15"));
        add("gui.ultratech.pneumatic.dew_point_detail",
                text("Dew point: %s C | State: %s", "Dew point: %s C | State: %s"));
        add("tooltip.ultratech.pneumatic.auto_network",
                text("Automatically transports compressed-air fluids through connected pneumatic pipes",
                        "Automatically transports compressed-air fluids through connected pneumatic pipes"));
    }

    private static boolean isMidgameIndustryModule(IndustrialProcessModule module) {
        return switch (module) {
            case NUCLEAR_FUEL_CYCLE, CERAMICS, TEXTILE_COMPOSITES, SURFACE_ENGINEERING, POWDER_METALLURGY,
                    PAPER_PACKAGING, BIOCHEMISTRY, REFRIGERATION, INDUSTRIAL_GASES, FUSION_FUEL,
                    HELIUM3_EXTRACTION, SUPERALLOYS -> true;
            default -> false;
        };
    }

    private void fluidDynamicsTranslations() {
        for (HydraulicPipeSpec pipe : HydraulicPipeSpec.SPECS) {
            add("block.ultratech." + pipe.id(), text(pipe.enName(), pipe.zhName()));
        }
        for (HydraulicDeviceSpec device : HydraulicDeviceSpec.SPECS) {
            add("block.ultratech." + device.id(), text(device.enName(), device.zhName()));
        }
        for (PneumaticPipeSpec pipe : PneumaticPipeSpec.SPECS) {
            add("block.ultratech." + pipe.id(), text(pipe.enName(), pipe.zhName()));
        }
        for (HydraulicFitting fitting : HydraulicFitting.FITTINGS) {
            add("item.ultratech." + fitting.id(), text(fitting.enName(), fitting.zhName()));
        }
        add("tooltip.ultratech.hydraulics.auto_network",
                text("Automatically transfers compatible fluids through directional ports",
                        "Automatically transfers compatible fluids through directional ports"));
        add("tooltip.ultratech.hydraulics.redstone_control",
                text("Redstone signal opens the controlled flow path", "Redstone signal opens the controlled flow path"));
        add("tooltip.ultratech.hydraulics.measurement",
                text("Outputs a 0-15 redstone signal from the measured process state",
                        "Outputs a 0-15 redstone signal from the measured process state"));
    }

    /**
     * Industrial recipes may contain hundreds of support machines while the
     * research terminal deliberately exposes only a compact representative
     * set. Language coverage must not follow that smaller research list.
     */
    private void completeRegisteredBlockTranslations() {
        for (IndustrialProcessMachine machine : IndustrialProcessMachine.MACHINES) {
            addProcessMachine(machine.id(), machine.enName(), machine.zhName());
            addIndustrialMachineTooltip(machine);
        }
        for (StageMachine machine : StageMachine.MACHINES) {
            addBlockIfAbsent(machine.blockName(), machine.enName(), machine.zhName());
            addContainerIfAbsent(machine.blockName(), machine.enName(), machine.zhName());
        }
        addFluidBackedBlockTranslations();
        for (RegistryObject<Block> block : ModBlocks.BLOCKS.getEntries()) {
            String id = block.getId().getPath();
            String english = readableBlockEnglish(id);
            String chineseText = knownChineseName(id, readableBlockChinese(id));
            addBlockIfAbsent(id, english, chineseText);
            if (!looksLikeMachine(id)) {
                continue;
            }
            addContainerIfAbsent(id, english, chineseText);
            addIfAbsent("tooltip.ultratech.machine." + id + ".summary",
                    text("Industrial utility equipment: " + english + ".",
                            "Industrial support equipment: " + chineseText + ". "));
        }
    }

    /**
     * Registry coverage is intentionally independent from the condensed
     * research archive. Every item remains discoverable in inventories, JEI,
     * and tooltips even when it does not have a dedicated research dossier.
     */
    private void completeRegisteredItemTranslations() {
        for (IndustrialProcessMaterial material : IndustrialProcessMaterial.MATERIALS) {
            addProcessItem(material.id(), material.enName(), material.zhName());
        }
        for (IndustrialProcessMachine machine : IndustrialProcessMachine.MACHINES) {
            addItemIfAbsent(machine.id(), machine.enName(), machine.zhName());
        }
        for (StageMachine machine : StageMachine.MACHINES) {
            addItemIfAbsent(machine.blockName(), machine.enName(), machine.zhName());
        }
        for (IndustrialFluid fluid : IndustrialFluid.FLUIDS) {
            addFluid(fluid.id(), fluid.enName(), fluid.zhName());
        }
        addFluidContainerTranslations();
        for (RegistryObject<Item> item : ModItems.ITEMS.getEntries()) {
            String id = item.getId().getPath();
            addItemIfAbsent(id, readableBlockEnglish(id), knownChineseName(id, readableItemChinese(id)));
        }
    }

    private void addFluidBackedBlockTranslations() {
        for (IndustrialFluid fluid : IndustrialFluid.FLUIDS) {
            addFluid(fluid.id(), fluid.enName(), fluid.zhName());
            String tankId = "creative_infinite_" + fluid.id() + "_tank";
            addBlockIfAbsent(tankId, "Creative Infinite " + fluid.enName() + " Tank",
                    "Tank" + fluid.zhName() + "Tank");
            addContainerIfAbsent(tankId, "Creative Infinite " + fluid.enName() + " Tank",
                    "Tank" + fluid.zhName() + "Tank");
            addItemIfAbsent(tankId, "Creative Infinite " + fluid.enName() + " Tank",
                    "Tank" + fluid.zhName() + "Tank");
        }
    }

    private void addFluidContainerTranslations() {
        for (FluidContainerMaterial material : FluidContainerMaterial.MATERIALS) {
            addItemIfAbsent(material.emptyItemName(), material.enName() + " Empty Fluid Container",
                    material.zhName() + "Empty Fluid Container");
            for (IndustrialFluid fluid : IndustrialFluid.FLUIDS) {
                addItemIfAbsent(material.itemName(fluid),
                        material.enName() + " " + fluid.enName() + " Fluid Container",
                        material.zhName() + fluid.zhName() + "Fluid Container");
            }
        }
    }

    private void extendedAgricultureFusionTranslations() {
        addIfAbsent("creativetab.ultratech.extended_agriculture_fusion",
                text("Extended Agriculture Fusion", "Extended Agriculture Fusion"));
        addIfAbsent("container.ultratech.fusion_assembly_workbench",
                text("Fusion Assembly Workbench (%s)", "Fusion Assembly Workbench (%s)"));
        addIfAbsent("tooltip.ultratech.fusion_workbench.facility",
                text("Assembly structure: %s  /  research stage %s", "Assembly structure: %s / research stage %s"));
        addIfAbsent("tooltip.ultratech.fusion_workbench.structure",
                text("Use an Assembly Wrench after building the Extended Crafting frame deck.",
                        "Use an Assembly Wrench after building the Extended Crafting frame deck"));
        addIfAbsent("message.ultratech.fusion_workbench.stage_locked",
                text("Requires research stage %s (current: %s).", "Requires research stage %s (current: %s)"));
        addIfAbsent("gui.ultratech.fusion_workbench.not_formed",
                text("Frame deck not formed", "Frame deck not formed"));
        addIfAbsent("gui.ultratech.fusion_workbench.frame_missing",
                text("Missing Extended Crafting frame deck", "Missing Extended Crafting frame deck"));
        addIfAbsent("gui.ultratech.fusion_workbench.formed",
                text("Frame deck formed", "Frame deck formed"));
        addIfAbsent("gui.ultratech.fusion_workbench.owner_bound",
                text("Research owner bound to this controller", "Research owner bound to this controller"));
        addIfAbsent("gui.ultratech.fusion_workbench.owner_missing",
                text("Place this controller with a researched player before supplying it",
                        "Place this controller with a researched player before supplying it"));
        addIfAbsent("gui.ultratech.fusion_workbench.research_locked",
                text("Owner lacks this recipe's stage or research dossier",
                        "Owner lacks this recipes stage or research dossier"));
        addIfAbsent("gui.ultratech.fusion_workbench.no_recipe",
                text("No compatible fusion recipe", "No compatible fusion recipe"));
        addIfAbsent("gui.ultratech.fusion_workbench.output_blocked",
                text("Output bus is full", "Output bus is full"));
        addIfAbsent("gui.ultratech.fusion_workbench.assembling",
                text("Controlled assembly in progress", "Controlled assembly in progress"));
        addIfAbsent("gui.ultratech.fusion_workbench.complete",
                text("Fusion batch complete", "Fusion batch complete"));
        addIfAbsent("gui.ultratech.fusion_workbench.grid",
                text("Deck %sx%s  /  minimum research stage %s", "Deck %sx%s / minimum research stage %s"));
        for (FusionProductSpec spec : ExtendedAgricultureFusionCatalog.products()) {
            addItemIfAbsent(spec.id(), spec.englishName(), spec.chineseName());
            addIfAbsent("tooltip.ultratech.fusion." + spec.id() + ".purpose",
                    text(spec.purpose(), "Purpose: " + spec.purpose()));
            addIfAbsent("tooltip.ultratech.fusion." + spec.id() + ".facility",
                    text("Assembly facility: " + spec.facility().description(),
                            "Assembly facility:" + spec.facility().description()));
            addIfAbsent("tooltip.ultratech.fusion." + spec.id() + ".research",
                    text("Research lock: " + spec.researchId(),
                            "Research lock:" + spec.researchId()));
        }
    }

    private void addIndustrialMachineTooltip(IndustrialProcessMachine machine) {
        String key = "tooltip.ultratech.machine." + machine.id();
        addIfAbsent(key + ".summary", text(
                "A controlled " + machine.module().enName() + " process node.",
                "process node" + industrialDomainNameZh(machine.module().id()) + "Process. "));
        addIfAbsent(key + ".input", text("Input: item/fluid bus", "Input: item/fluid bus"));
        addIfAbsent(key + ".output", text("Output: processed material", "Output: processed material"));
        addIfAbsent(key + ".rate", text(
                "Process: " + machine.energyPerTick() + " FE/t | " + machine.processTicks() + " tick",
                "tick" + machine.energyPerTick() + " FE/t | " + machine.processTicks() + "FE/t |"));
        addIfAbsent(key + ".module", text("Industrial chain: " + machine.module().enName(),
                "Industrial chain:" + industrialDomainNameZh(machine.module().id())));
    }

    private void addProcessMachine(String id, String english, String chineseText) {
        addBlockIfAbsent(id, english, chineseText);
        addContainerIfAbsent(id, english, chineseText);
        addItemIfAbsent(id, english, chineseText);
    }

    private void addBlockIfAbsent(String id, String english, String chineseText) {
        addIfAbsent("block.ultratech." + id, text(english, chineseText));
    }

    private void addItemIfAbsent(String id, String english, String chineseText) {
        addIfAbsent("item.ultratech." + id, text(english, chineseText));
    }

    private void addContainerIfAbsent(String id, String english, String chineseText) {
        addIfAbsent("container.ultratech." + id, text(english, chineseText));
    }

    private void addIfAbsent(String key, String value) {
        if (!emittedKeys.contains(key)) {
            add(key, value);
        }
    }

    private String knownChineseName(String id, String fallback) {
        return GENERATED_CHINESE_NAME_OVERRIDES.getOrDefault(id, knownChineseNames.getOrDefault(id, fallback));
    }

    private static boolean looksLikeMachine(String id) {
        if (id.endsWith("_fluid") || id.endsWith("_bucket")) {
            return false;
        }
        return List.of("machine", "terminal", "reactor", "furnace", "tower", "compressor", "generator",
                        "collector", "extractor", "turbine", "mill", "crusher", "boiler", "wheel",
                        "gearbox", "station", "facility", "controller", "conveyor", "sensor", "monitor",
                        "buffer", "pipe", "aqueduct", "shaft", "outpost", "heater", "cooler", "tank",
                        "workbench", "press", "mixer", "separator", "filter", "dryer", "distiller")
                .stream()
                .anyMatch(id::contains);
    }

    private static String readableBlockEnglish(String id) {
        return String.join(" ", List.of(id.split("_")).stream()
                .map(ModLanguageProvider::englishToken)
                .toList());
    }

    private static String englishToken(String token) {
        return switch (token) {
            case "fe", "su", "mbe", "edi", "ro", "dt", "cpu" -> token.toUpperCase(java.util.Locale.ROOT);
            case "3" -> "3";
            default -> Character.toUpperCase(token.charAt(0)) + token.substring(1);
        };
    }

    private static String readableBlockChinese(String id) {
        return readableChinese(id, "Industrial Blocks");
    }

    private static String readableItemChinese(String id) {
        return readableChinese(id, "Industrial goods");
    }

    private static String readableChinese(String id, String fallbackPrefix) {
        List<String> tokens = List.of(id.split("_"));
        StringBuilder translated = new StringBuilder();
        for (String token : tokens) {
            String chinese = chineseMachineToken(token);
            translated.append(chinese == null ? readableTechnicalToken(token) : chinese);
        }
        return translated.isEmpty() ? fallbackPrefix + "  /  " + id : translated.toString();
    }

    private static String readableTechnicalToken(String token) {
        if (token.matches("[a-z]+\\d+")) {
            return token.toUpperCase(java.util.Locale.ROOT);
        }
        return englishToken(token);
    }

    private String researchRateZh(UltraResearchCatalog.MachineProfile profile) {
        return switch (profile.id()) {
            case "ae2_material_network" -> "4 Production contract";
            case "contract_pattern_automation" -> "16 Production contract";
            case "remote_logistics_leases" -> "8 A remote lease";
            default -> profile.rate();
        };
    }

    private static String chineseMachineToken(String token) {
        return switch (token) {
            case "advanced" -> "Advanced";
            case "acid" -> "Acid";
            case "activated" -> "Activate";
            case "activation" -> "Activate";
            case "adapter" -> "Adapter";
            case "abrasion" -> "Raul";
            case "abrasive" -> "Mills";
            case "absorption" -> "Absorption";
            case "ac" -> "Communications";
            case "acceleration", "accelerator" -> "Accelerator";
            case "acetic" -> "Acrylic acid";
            case "acetone" -> "Acetone";
            case "activator" -> "Activator";
            case "active" -> "Active";
            case "adaptive" -> "Self-adaptation";
            case "adhesive" -> "- Glucose";
            case "adsorption" -> "Sniff";
            case "aerogel" -> "Aerogel";
            case "aftercooler" -> "Back cooler";
            case "ald" -> "Atom deposits";
            case "alnico" -> "Alnico";
            case "alumina" -> "Alumina";
            case "ammonium" -> "Ammonium";
            case "amorphous" -> "Amorphous";
            case "analog" -> "Simulation";
            case "anchor" -> "anchor";
            case "anode" -> "Anode";
            case "anodizing" -> "Anode oxidation";
            case "antenna" -> "Antenna";
            case "antihydrogen" -> "Antihydrogen";
            case "antimatter" -> "Anti-matter";
            case "aqueduct" -> "Waterways";
            case "aramid" -> "Fan Zhen";
            case "arc" -> "Arc";
            case "argon" -> "Arsenic";
            case "arsenide" -> "Arsenic";
            case "artifact" -> "The relics";
            case "artificial" -> "Manual";
            case "ascent" -> "Up";
            case "asic" -> "Special chip";
            case "asphalt" -> "Asphalt";
            case "assembler" -> "Composer";
            case "assist", "assisted" -> "Support";
            case "atomic" -> "Atom";
            case "attitude" -> "Posture";
            case "autoclave" -> "Thermal pressure sheet";
            case "automatic", "automation" -> "Automation";
            case "auxiliary" -> "Support";
            case "axion" -> "Axis";
            case "axis" -> "Shaft";
            case "air" -> "air";
            case "analysis" -> "Analysis";
            case "alloy" -> "Totals";
            case "aluminum" -> "Aluminum";
            case "ammonia" -> "Ammonia";
            case "anorthosite" -> "Anorthosite";
            case "assembly" -> "Combination";
            case "atmospheric" -> "Atmosphere";
            case "axe" -> "Axe";
            case "ball" -> "Ball";
            case "bank" -> "Group";
            case "barite" -> "Heavy Crystal";
            case "bark" -> "Tree bark";
            case "base" -> "Base";
            case "basin" -> "Ji";
            case "batch" -> "Batch";
            case "battery" -> "Battery";
            case "bauxite" -> "Bauxite";
            case "beam" -> "Bong";
            case "bean" -> "Beans";
            case "beater" -> "Pulp Beater";
            case "bed" -> "The bed";
            case "bellows" -> "Bone tube";
            case "basic" -> "Basic";
            case "basalt" -> "The basalt";
            case "bearing" -> "Bearing";
            case "belt" -> "Belt";
            case "blank" -> "Space";
            case "block" -> "Block";
            case "blade" -> "Fabric";
            case "blast" -> "Blast";
            case "blasting" -> "Spraying";
            case "blastproof" -> "Fire protection";
            case "bleach", "bleaching" -> "Floating";
            case "blending" -> "Mixed";
            case "blow" -> "Blow the plastic";
            case "boiler" -> "The boiler";
            case "bolt" -> "Bolt";
            case "book" -> "Books";
            case "board" -> "Plate";
            case "boots" -> "Boots";
            case "borax" -> "Borax";
            case "boron" -> "Boal";
            case "boson" -> "Boco";
            case "bottle" -> "Bottles";
            case "box" -> "Box";
            case "brass" -> "Brass";
            case "breccia" -> "Carbage rock";
            case "breaker" -> "Breaker";
            case "breeder" -> "Multiculture";
            case "blueprint" -> "Blueprint";
            case "broadcast" -> "Radio";
            case "brine" -> "Salt water";
            case "broth" -> "fermentation";
            case "buffer" -> "Buffer";
            case "bright" -> "Bright";
            case "bucket" -> "Bucket";
            case "busbar" -> "Main";
            case "cable" -> "Cable";
            case "cactus" -> "Cactus";
            case "cadmium" -> "Cadmium";
            case "calcination" -> "Burn";
            case "calculator" -> "Calculator";
            case "calender" -> "The extension";
            case "capacitive" -> "Capacitor";
            case "capsule" -> "The capsule";
            case "carbide" -> "Carbon";
            case "carbon" -> "Carbon";
            case "carbonization" -> "Carbonization";
            case "carding" -> "Combination";
            case "card" -> "Cut";
            case "cargo" -> "Freight";
            case "carrier" -> "Carrier";
            case "casimir" -> "Kassymir";
            case "carbonaceous" -> "Carbon-rich";
            case "carbonate" -> "Carbonate";
            case "casing" -> "The shell";
            case "ceres" -> "Ceres";
            case "chamber" -> "Vault room";
            case "charger" -> "Charger";
            case "charging" -> "Capable";
            case "chemical" -> "Chemical";
            case "chiller" -> "Cold water machine";
            case "chipper" -> "Slicing machine";
            case "chlor" -> "Chlor-alkali";
            case "chloride" -> "Chloride";
            case "chlorination" -> "Chlorination";
            case "chlorine" -> "Chlorine";
            case "chip" -> "Chip";
            case "circlip" -> "Circlip";
            case "circuit" -> "Circuit";
            case "circuitry" -> "Circuit component";
            case "circulating" -> "Loop";
            case "clay" -> "- Pluct";
            case "cladding" -> "Melting";
            case "clarifier" -> "Clearer";
            case "cleaning" -> "Clean";
            case "clutch" -> "Clutch";
            case "cmp" -> "Chemical machine polishing";
            case "cnc" -> "Control";
            case "coal" -> "Coal";
            case "coarse" -> "Crude";
            case "coater" -> "A cloth machine";
            case "coating" -> "Painting";
            case "coaxial" -> "Axes";
            case "coke" -> "Coke";
            case "cold" -> "Temperature";
            case "column" -> "Tower";
            case "combustion" -> "Burning";
            case "comminutor" -> "Crusher";
            case "communication" -> "Communications";
            case "compaction" -> "Hold on";
            case "cluster" -> "Cluster";
            case "coil" -> "Loop";
            case "chondrite" -> "Ball-particle meteorite";
            case "chromite" -> "Chromium Iron Mine";
            case "chromium" -> "Chromium";
            case "cobalt" -> "Cobalt";
            case "collector" -> "Collector";
            case "compute" -> "Compute";
            case "component" -> "Component";
            case "composite" -> "Composite";
            case "compound" -> "Composite";
            case "compressed" -> "Compression";
            case "compression", "compressor" -> "Compressor";
            case "concentrate", "concentrated" -> "Enrichment";
            case "condensate" -> "Creature and condensation";
            case "condenser" -> "Condensers";
            case "conductive" -> "Power transmission";
            case "conductor" -> "Console";
            case "cone" -> "Cone";
            case "confinement" -> "Constraints";
            case "conduit" -> "A conduit";
            case "connector" -> "Connector";
            case "controller" -> "Controller";
            case "conversion", "converter" -> "Converter";
            case "conveyor" -> "Transmitters";
            case "cooler" -> "Refrigerator";
            case "cooling" -> "Cool";
            case "core" -> "Core";
            case "corrugated" -> "Wags";
            case "cosmic" -> "Cosmic";
            case "creative" -> "Create";
            case "copper" -> "Copper";
            case "coprecipitation" -> "Co-deposition";
            case "coupler", "coupling" -> "Coupling";
            case "cpu" -> "Central Processor";
            case "cracking", "cracker" -> "Fracking";
            case "crank" -> "Curve";
            case "crate" -> "Cargo";
            case "creosote" -> "Creosote Oil";
            case "crust" -> "Earth crust";
            case "crusher" -> "Crusher";
            case "data" -> "Data";
            case "dc" -> "Straight";
            case "deaerator" -> "Boiler Deaerator";
            case "debinding" -> "Decontaminating";
            case "decay" -> "Decay";
            case "dechlorinated" -> "Dechlorination";
            case "decomposition" -> "Disaggregation";
            case "deep" -> "Deep";
            case "deepslate" -> "Deepslate";
            case "degenerate" -> "Simplicity";
            case "degummed" -> "Degel";
            case "dehuller" -> "Shell-deckering machine";
            case "dehydration" -> "Dehydration";
            case "delayed" -> "Delay";
            case "density" -> "Density";
            case "deploy" -> "Deployment";
            case "dense" -> "Message";
            case "deployer", "deployment" -> "Deployment";
            case "detector" -> "Probe";
            case "deuterium" -> "Deuterium";
            case "device" -> "Equipment";
            case "dewatering" -> "Dehydration";
            case "dewpoint" -> "Show some";
            case "dialysis" -> "Dialysis";
            case "diamond" -> "Diamond";
            case "diaphragm" -> "diaphragm";
            case "dicing" -> "Cut";
            case "die" -> "Modular";
            case "dielectric" -> "Message";
            case "diesel" -> "Diesel";
            case "digested" -> "Indigestion";
            case "digester" -> "Steam Cooker";
            case "digestion" -> "Indigestion";
            case "dilution" -> "Dilution";
            case "dimensional" -> "Dimensions";
            case "dioxide" -> "Dioxide";
            case "direct" -> "Direct";
            case "dissipation" -> "Heat spread";
            case "dissolution", "dissolver" -> "Dissolve";
            case "distillation", "distiller" -> "Distillation";
            case "distilled" -> "Distillation";
            case "distribution", "distributor" -> "Allocation";
            case "dot" -> "Quantum point";
            case "drawing" -> "Lassy";
            case "drill" -> "Drilling";
            case "drilling" -> "Drilling";
            case "drive" -> "Pass";
            case "dust" -> "Flour";
            case "dry" -> "Dry";
            case "dryer" -> "Dryer";
            case "energy" -> "Energy";
            case "electrochemical" -> "Electrochemicals";
            case "electrolyte" -> "Elysium";
            case "electrolytic" -> "electrolyte";
            case "electrolyzer" -> "Cell";
            case "electromagnetic" -> "Magnetic";
            case "electron" -> "Electronic";
            case "electroplating" -> "Plating";
            case "electroslag" -> "Erosion";
            case "electrospinning" -> "Quiet wiring";
            case "electrosynthesis" -> "Electro-synthesis";
            case "elite" -> "Elite";
            case "enamel" -> "Porcelain";
            case "enriched" -> "Rich";
            case "empty" -> "Empty";
            case "endgame" -> "END";
            case "engine" -> "Engine";
            case "enhanced" -> "Reinforced";
            case "entropy" -> "Uranium";
            case "enzyme" -> "Enzymes";
            case "epoxy" -> "epoxy";
            case "essence" -> "Fine";
            case "esterification" -> "esterization";
            case "etched", "etcher", "etching" -> "Carbination";
            case "ethanol" -> "Ethanol";
            case "ethylene" -> "Ethylene";
            case "eucalyptus" -> "Elm trees";
            case "eucommia" -> "To-jung!";
            case "evaporator" -> "Vacuator";
            case "exchange", "exchanger" -> "Switch";
            case "exotic" -> "Strange";
            case "expansion" -> "Inflated";
            case "extract", "extraction" -> "Extract";
            case "extractant" -> "Excavator";
            case "extractor" -> "Ripper";
            case "extruder", "extrusion" -> "Squeeze out";
            case "facility" -> "Facilities";
            case "factory" -> "Plant";
            case "farm" -> "Farm";
            case "feed" -> "Feeds";
            case "feedstock" -> "RAW";
            case "fermentation", "fermenter" -> "Fermentation";
            case "ferrite" -> "Ferrite";
            case "fiber" -> "Fibres";
            case "field" -> "Field";
            case "filling" -> "Fill";
            case "film" -> "Thin film";
            case "filter" -> "Filter";
            case "filtered", "filtration" -> "Filter";
            case "firebox" -> "Burning room";
            case "fission" -> "Fragmentation";
            case "flotation" -> "Floating";
            case "flow" -> "Traffic";
            case "fluid" -> "Fluid";
            case "fluidized" -> "Fluid bed";
            case "fluoride" -> "Fluorinated";
            case "fluorine" -> "Fluorine";
            case "fluorite" -> "Glowstone";
            case "flux" -> "Accelerants";
            case "foil" -> "Plumb";
            case "folding" -> "Collapse";
            case "forge", "forging" -> "- The exercise";
            case "former", "forming" -> "Form";
            case "frame" -> "Frame";
            case "freeze" -> "Freeze";
            case "fuel" -> "Fuel";
            case "fractured" -> "Break";
            case "fragment" -> "Debris";
            case "form" -> "Type";
            case "furnace" -> "The stove";
            case "gas" -> "Gases";
            case "gear" -> "Gear";
            case "gearbox" -> "Mechanical Gearbox";
            case "generator" -> "Generator";
            case "gabbro" -> "Gabbro";
            case "glass" -> "Glass";
            case "group" -> "Group";
            case "hammer" -> "Hammer";
            case "helium3" -> "Helium-3";
            case "helmet" -> "Helmet";
            case "hematite" -> "Iron ore";
            case "high" -> "High Pressure";
            case "hydraulic" -> "Hydraulic";
            case "hydrated" -> "Hydraulic";
            case "hydrothermal" -> "Hydrothermal";
            case "ice" -> "Ice";
            case "igneous" -> "Fire!";
            case "ilmenite" -> "Titanium ore";
            case "impact" -> "Hit";
            case "inference" -> "Inference";
            case "industrial" -> "Industry";
            case "infinite" -> "Infinite";
            case "ingot" -> "Ingot";
            case "insulated" -> "Insulation";
            case "insulation" -> "Insulation";
            case "ionian" -> "Io";
            case "iridium" -> "Iridium";
            case "item" -> "Item";
            case "kinetic" -> "kinetic energy";
            case "knowledge" -> "Knowledge";
            case "kreep" -> "KREEP";
            case "launch" -> "Fire!";
            case "lava" -> "Melting rock";
            case "light" -> "Light";
            case "link" -> "Link";
            case "lunar" -> "Moon";
            case "machine" -> "Machines";
            case "magnesium" -> "Magnesium";
            case "material" -> "Materials";
            case "martian" -> "Mars";
            case "melt" -> "Melt";
            case "mercurian" -> "Mercury";
            case "methane" -> "Methane";
            case "mining" -> "Mining";
            case "mineral", "minerals" -> "Minerals";
            case "module" -> "Modules";
            case "monitor" -> "Monitor";
            case "multiblock" -> "Multiple Blocks";
            case "nugget" -> "Particle";
            case "neptunian" -> "Neptune";
            case "nickel" -> "Nickel";
            case "nitrogen" -> "Nitrogen";
            case "network" -> "Network";
            case "nihility" -> "Nihility";
            case "not" -> "Not available";
            case "notebook" -> "The notebook";
            case "oxygen" -> "Oxygen";
            case "oil" -> "Oil";
            case "olivine" -> "Olive stones";
            case "ore" -> "Ore";
            case "organic" -> "Organic";
            case "outpost" -> "Forward posts";
            case "package" -> "Package";
            case "part" -> "Parts";
            case "pellet" -> "Granule";
            case "pipe" -> "Pipe";
            case "planet", "planetary" -> "Planet";
            case "plate" -> "Plate";
            case "platinum" -> "Platinum";
            case "plutonian" -> "Pluto";
            case "processor" -> "Processor";
            case "purge" -> "Clear";
            case "pumice" -> "Float";
            case "power" -> "Power";
            case "precision" -> "Precision";
            case "probe" -> "Probe";
            case "process" -> "Process";
            case "protection" -> "Protection";
            case "pyroxenite" -> "Pyroxenite";
            case "quantum" -> "Quantum";
            case "raw" -> "Bold";
            case "research" -> "Research";
            case "regolith" -> "Lunar Regolith";
            case "relay" -> "Relays";
            case "robot" -> "Robots";
            case "rock" -> "Rock";
            case "rod" -> "Great";
            case "salt" -> "Salt";
            case "sand" -> "Sand";
            case "scanner" -> "Scan";
            case "seal" -> "Seals";
            case "sedimentary" -> "Sediment";
            case "segment" -> "Paragraph";
            case "shaft" -> "Shaft";
            case "signal" -> "Signal";
            case "silicate" -> "Silicate";
            case "silicon" -> "Silicon";
            case "slab" -> "Step";
            case "share" -> "Share";
            case "shovel" -> "Plum!";
            case "soil" -> "Soil";
            case "solar" -> "Sun";
            case "space" -> "Space";
            case "spacecraft" -> "Spacecraft";
            case "station" -> "Station";
            case "steam" -> "Steam";
            case "storage" -> "Storage";
            case "suit" -> "- Yeah";
            case "sword" -> "Sword";
            case "tank" -> "Tank";
            case "terminal" -> "Terminal";
            case "titanium" -> "Titanium";
            case "transfer" -> "Trans-shipment";
            case "turbine" -> "Wheels";
            case "tungsten" -> "Tungsten";
            case "tool" -> "Tools";
            case "uranian" -> "Uranus";
            case "uranium" -> "Uranium";
            case "upgrade" -> "Upgrade";
            case "virtual" -> "Virtual";
            case "venusian" -> "Venus";
            case "vesta" -> "Vesta";
            case "volcanic" -> "Volcanic";
            case "water" -> "Water";
            case "wheel" -> "Wheel";
            case "wireless" -> "Wireless";
            case "wind" -> "Wind";
            case "wire" -> "Line";
            case "wooden" -> "Wooden";
            case "wrench" -> "Wrench";
            case "container" -> "Containers";
            case "crystal" -> "Crystal";
            case "ceramic" -> "Ceramic";
            case "coolant" -> "Coolant";
            case "catalyst" -> "Catalyst";
            case "hatch" -> "The hatch";
            case "hydrogen" -> "Hydrogen";
            case "iron" -> "Iron";
            case "input" -> "Input";
            case "layer" -> "Layer";
            case "liquid" -> "Liquid";
            case "matter" -> "Matter";
            case "molten" -> "Melt";
            case "nano" -> "Nano";
            case "optical" -> "Optical";
            case "output" -> "Output";
            case "palm" -> "Palm";
            case "petroleum" -> "Oil";
            case "plutonium" -> "Plutonium";
            case "pneumatic" -> "- Oh, my God";
            case "powder" -> "Powder";
            case "pressure" -> "Pressure";
            case "pulp" -> "Slurry";
            case "pump" -> "Pump";
            case "reactor" -> "Reactive";
            case "refined" -> "Precision";
            case "refrigerant" -> "Refrigerants";
            case "resin" -> "Chew";
            case "rhenium" -> "Rhenium";
            case "ring" -> "Ring";
            case "screw" -> "Screw";
            case "semiconductor" -> "Semiconductor";
            case "shadow" -> "Shadow";
            case "singularity" -> "Singularity";
            case "slurry" -> "Slurry";
            case "solution" -> "Solvent";
            case "spacetime" -> "Spacetime";
            case "stage" -> "Stage";
            case "stainless" -> "Stainless Steel";
            case "steel" -> "Steel";
            case "sulfate" -> "Sulphates";
            case "system" -> "System";
            case "thermal" -> "Thermal";
            case "tin" -> "Tin";
            case "ultimate" -> "Ultimate";
            case "vacuum" -> "Vacuum";
            case "valve" -> "Valve";
            case "wafer" -> "Crystal Circle";
            case "winding" -> "Round";
            case "zirconium" -> "Zirconium";
            case "1" -> "One";
            case "2" -> "Two";
            case "3" -> "III";
            case "4" -> "Four";
            case "5" -> "Five";
            case "6" -> "Six";
            case "7" -> "VII";
            case "8" -> "VIII";
            case "9" -> "Nine";
            case "10" -> "Ten";
            default -> null;
        };
    }

    private void addProcessItem(String id, String english, String chineseText) {
        addItemIfAbsent(id, english, chineseText);
    }

    private void addFluid(String id, String english, String chineseText) {
        addIfAbsent("fluid_type.ultratech." + id, text(english, chineseText));
        addIfAbsent("block.ultratech." + id + "_fluid", text(english, chineseText));
        addItemIfAbsent(id + "_bucket", english + " Bucket", chineseText + "Bucket");
    }

    private String text(String english, String chineseText) {
        return chinese ? chineseText : english;
    }

    private String coreFacilityRoleEnglish(CoreFacilityProfile.CoreFacilityRole role) {
        return switch (role) {
            case DISTRIBUTION -> "Distribution";
            case THERMAL -> "Thermal";
            case FUEL -> "Fuel";
            case ELECTROCHEMICAL -> "Electrochemical";
            case ASSEMBLY -> "Assembly";
            case PURITY -> "Purity";
            case CRYOGENIC -> "Cryogenic";
            case FIELD -> "Field";
            case QUANTUM -> "Quantum";
            case COSMIC -> "Cosmic";
        };
    }

    private String coreFacilityRoleChinese(CoreFacilityProfile.CoreFacilityRole role) {
        return switch (role) {
            case DISTRIBUTION -> "Distribution";
            case THERMAL -> "Thermal";
            case FUEL -> "Fuel";
            case ELECTROCHEMICAL -> "Electrochemical";
            case ASSEMBLY -> "Assembly";
            case PURITY -> "Purity";
            case CRYOGENIC -> "Cryogenic";
            case FIELD -> "Field";
            case QUANTUM -> "Quantum";
            case COSMIC -> "Cosmic";
        };
    }

    private FacilityContractCopy coreFacilityContractCopy(String id) {
        return switch (id) {
            case "mechanical_transmission_hall" -> new FacilityContractCopy(
                    "single shaft torque", "aligned shaft feed and tailings bin",
                    "flow or wind input and loaded output shaft", "legacy mills provide auxiliary torque");
            case "steamworks" -> new FacilityContractCopy(
                    "disposable water and unstable pressure", "treated water valve group and return pipe",
                    "fuel water pressure and condensate loop", "low pressure boilers become preheaters");
            case "fuel_refinery_island" -> new FacilityContractCopy(
                    "batch fuel and uncontrolled exhaust", "fuel buffer process gas and scrubber connection",
                    "continuous fuel feed temperature and exhaust route", "biofuels remain resilient backup");
            case "electrochemical_grid_center" -> new FacilityContractCopy(
                    "single converter fe and unusable brine", "brine feed process gas buffer and output bus",
                    "process gas continuity corrosion service and scrubber", "dc converters become local regulators");
            case "precision_assembly_campus" -> new FacilityContractCopy(
                    "manual component bundles and unbuffered generation", "water cooling material buffer and grid bus",
                    "daylight sky exposure cooling and output storage", "photovoltaics supply distributed auxiliary power");
            case "high_purity_materials_plant" -> new FacilityContractCopy(
                    "mixed grade feed and contaminated catalysts", "classified feed clean water and reject buffer",
                    "stable power clean feed and recovery capacity", "prior chemical lines supply bulk precursors");
            case "isotope_cryogenic_complex" -> new FacilityContractCopy(
                    "one pass fuel and warm process gases", "fuel batch coolant loop and shielded waste port",
                    "continuous coolant fuel accounting and shielded output", "fission loops become isotope preheaters");
            case "superconducting_fusion_field" -> new FacilityContractCopy(
                    "field loss and single reactor throughput", "charged magnets cryogen loop and fuel manifold",
                    "continuous cryogen magnet service and blanket recovery", "older reactors become preheat and buffer service");
            case "quantum_matter_foundry" -> new FacilityContractCopy(
                    "serial exotic processing and compute starvation", "compute reservation field parts and reclaim line",
                    "stable compute allocation containment and output backpressure", "fusion fields supply high density preconditioning");
            case "cosmic_terminal_megastructure" -> new FacilityContractCopy(
                    "terminal material fragility and isolated final projects", "terminal preforms stability reserve and recovery port",
                    "stability budget controlled energy and terminal output route", "terminal feedback retrofits early factory infrastructure");
            default -> new FacilityContractCopy("Unknown industrial bottlenecks", "Controlled first filling",
                    "Maintenance of full industrial services", "Supporting capacity for higher-level plants");
        };
    }

    private String coreFacilityChinese(String id) {
        return switch (id) {
            case "mechanical_transmission_hall" -> "su distribution and mineral preparation";
            case "steamworks" -> "steam condensate and pressure logistics";
            case "fuel_refinery_island" -> "continuous fuel and combustion";
            case "electrochemical_grid_center" -> "fe grid chlor alkali and water treatment";
            case "precision_assembly_campus" -> "batch assembly and material network";
            case "high_purity_materials_plant" -> "polymer catalyst and clean materials";
            case "isotope_cryogenic_complex" -> "fuel cycle and cryogenic service";
            case "superconducting_fusion_field" -> "magnetic confinement and fusion";
            case "quantum_matter_foundry" -> "compute bound exotic materials";
            case "cosmic_terminal_megastructure" -> "terminal feedback and spacetime projects";
            default -> "Industrial capacity leaps";
        };
    }

    private String industrialRouteFallbackChinese(String id) {
        return switch (id) {
            case "mechanical_foundation" -> "vanilla smelting";
            case "mineral_to_metal" -> "direct smelting";
            case "standard_parts_backbone" -> "powder metallurgy parts";
            case "thermal_logistics" -> "stirling heat work";
            case "biobased_industry" -> "Palm Biodiesel";
            case "petrochemical_platform" -> "bio based chemical feed";
            case "electrochemical_polymer" -> "natural rubber line";
            case "gas_and_catalyst" -> "stored process gas";
            case "precision_campus" -> "powder precision parts";
            case "ae2_factory_fabric" -> "core logistics interface";
            case "three_domain_infusion" -> "core infused substrates";
            case "cryogenic_field_infrastructure" -> "helium3 fusion";
            case "nuclear_material_cycle" -> "fusion power";
            case "large_scale_infrastructure" -> "distributed machine cluster";
            case "cosmic_materials" -> "quantum acceleration";
            case "terminal_compression" -> "core terminal foundry";
            case "circular_reclamation" -> "explicit disposal";
            default -> "Known alternative processes";
        };
    }

    private String industrialRouteRecoveryChinese(String id) {
        return switch (id) {
            case "mechanical_foundation" -> "tailings to building";
            case "mineral_to_metal" -> "slag and tailings recovery";
            case "standard_parts_backbone" -> "scrap remelt";
            case "thermal_logistics" -> "condensate recovery";
            case "biobased_industry" -> "biomass and black liquor recovery";
            case "petrochemical_platform" -> "off gas scrubbing";
            case "electrochemical_polymer" -> "polymer regrind";
            case "gas_and_catalyst" -> "catalyst regeneration";
            case "precision_campus" -> "reject material recovery";
            case "ae2_factory_fabric" -> "contract recovery or backpressure";
            case "three_domain_infusion" -> "failure fragment recovery";
            case "cryogenic_field_infrastructure" -> "cryogen and coil recovery";
            case "nuclear_material_cycle" -> "mox and vitrified waste";
            case "large_scale_infrastructure" -> "maintenance recovery";
            case "cosmic_materials" -> "exotic-waste reclamation";
            case "terminal_compression" -> "terminal-fragment recovery";
            case "circular_reclamation" -> "lower efficiency reuse";
            default -> "Controlled recovery";
        };
    }

    private String coreFacilityEnglishTitle(String id) {
        return switch (id) {
            case "mechanical_transmission_hall" -> "Mechanical Transmission Hall";
            case "steamworks" -> "Steamworks";
            case "fuel_refinery_island" -> "Fuel Refinery Island";
            case "electrochemical_grid_center" -> "Electrochemical Grid Center";
            case "precision_assembly_campus" -> "Precision Assembly Campus";
            case "high_purity_materials_plant" -> "High-Purity Materials Plant";
            case "isotope_cryogenic_complex" -> "Isotope Cryogenic Complex";
            case "superconducting_fusion_field" -> "Superconducting Fusion Field";
            case "quantum_matter_foundry" -> "Quantum Matter Foundry";
            case "cosmic_terminal_megastructure" -> "Cosmic Terminal Megastructure";
            default -> "Core Industrial Facility";
        };
    }

    private String coreFacilityChineseTitle(String id) {
        return switch (id) {
            case "mechanical_transmission_hall" -> "Mechanical Transmission Hall";
            case "steamworks" -> "Steamworks";
            case "fuel_refinery_island" -> "Fuel Refinery Island";
            case "electrochemical_grid_center" -> "Electrochemical Grid Center";
            case "precision_assembly_campus" -> "Precision Assembly Campus";
            case "high_purity_materials_plant" -> "High-Purity Materials Plant";
            case "isotope_cryogenic_complex" -> "Isotope Cryogenic Complex";
            case "superconducting_fusion_field" -> "Superconducting Fusion Field";
            case "quantum_matter_foundry" -> "Quantum Matter Foundry";
            case "cosmic_terminal_megastructure" -> "Cosmic Terminal Megastructure";
            default -> "Core industrial facilities";
        };
    }

    private String coreFacilityRecoveryEnglish(String id) {
        return switch (id) {
            case "mechanical_transmission_hall" -> "tailings to building fill";
            case "steamworks" -> "condensate return";
            case "fuel_refinery_island" -> "char or off-gas recovery";
            case "electrochemical_grid_center" -> "neutralization and scrubbing";
            case "precision_assembly_campus" -> "scrap remelt";
            case "high_purity_materials_plant" -> "low-purity recovery";
            case "isotope_cryogenic_complex" -> "MOX recovery or waste vitrification";
            case "superconducting_fusion_field" -> "helium and coil recovery";
            case "quantum_matter_foundry" -> "exotic-waste reclamation";
            case "cosmic_terminal_megastructure" -> "terminal-fragment recovery";
            default -> "controlled industrial recovery";
        };
    }

    private String coreFacilityRecoveryChinese(String id) {
        return switch (id) {
            case "mechanical_transmission_hall" -> "tailings to building fill";
            case "steamworks" -> "condensate return";
            case "fuel_refinery_island" -> "char or off-gas recovery";
            case "electrochemical_grid_center" -> "neutralization and scrubbing";
            case "precision_assembly_campus" -> "scrap remelt";
            case "high_purity_materials_plant" -> "low-purity recovery";
            case "isotope_cryogenic_complex" -> "MOX recovery or waste vitrification";
            case "superconducting_fusion_field" -> "helium and coil recovery";
            case "quantum_matter_foundry" -> "exotic-waste reclamation";
            case "cosmic_terminal_megastructure" -> "terminal-fragment recovery";
            default -> "Controlled industrial recycling";
        };
    }

    private static Map.Entry<String, Translation> entry(String id, String enTitle, String zhTitle,
                                                         String enDescription, String zhDescription) {
        return Map.entry(id, new Translation(enTitle, zhTitle, enDescription, zhDescription));
    }

    private static ResearchNarrative narrative(String introZh, String detailZh, String completionZh, String quoteZh) {
        return new ResearchNarrative(introZh, detailZh, completionZh, quoteZh);
    }

    private record ResearchNarrative(String introZh, String detailZh, String completionZh, String quoteZh) {
    }

    private record FacilityContractCopy(String bottleneck, String startup, String operating,
                                        String secondaryBenefit) {
    }

    private record Translation(String enTitle, String zhTitle, String enDescription, String zhDescription) {
    }
}
