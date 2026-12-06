package com.halfsword.ultratech.content;

import java.util.List;

public record SpaceComputeAssemblyComponent(String id, String enName, String zhName, int colorA, int colorB) {
    public static final List<SpaceComputeAssemblyComponent> COMPONENTS = List.of(
            component("installation_base", "Installation Base", "Installation Base", 0xFF2A343B, 0xFFB8C6D4),
            component("deploying_mechanism", "Deploying Mechanism", "Deploying Mechanism", 0xFF2A343B, 0xFF57D36A),
            component("sun_shield", "Sun Shield", "Sun Shield", 0xFF3A3224, 0xFFFFD36A),
            component("micrometeorite_shield", "Micrometeorite Shield", "Micrometeorite Shield", 0xFF303038, 0xFFD8E0E8),
            component("solar_wing", "Solar Wing", "Solar Wing", 0xFF07111B, 0xFF38D7FF),
            component("focused_solar_array", "Focused Solar Array", "Focused Solar Array", 0xFF07111B, 0xFFFFD36A),
            component("thermal_solar_wing", "Thermal Solar Wing", "Thermal Solar Wing", 0xFF28180E, 0xFFFF8A4A),
            component("radiation_hardened_solar_wing", "Radiation-Hardened Solar Wing", "Radiation-Hardened Solar Wing", 0xFF211F2E, 0xFFB865FF),
            component("superconducting_solar_wing", "Superconducting Solar Wing", "Superconducting Solar Wing", 0xFF07111B, 0xFF72F7FF),
            component("quantum_solar_wing", "Quantum Solar Wing", "Quantum Solar Wing", 0xFF17122A, 0xFFC264FF),
            component("void_solar_wing", "Void Solar Wing", "Void Solar Wing", 0xFF07070C, 0xFFFFFFFF),
            component("battery_bank", "Battery Bank", "Battery Bank", 0xFF232B34, 0xFF57D36A),
            component("power_management_unit", "Power Management Unit", "Power Management Unit", 0xFF1B2430, 0xFF4AA3FF),
            component("radioisotope_auxiliary_power", "Radioisotope Auxiliary Power", "Radioisotope Auxiliary Power", 0xFF2C1A12, 0xFFFF8A4A),
            component("self_sustaining_power_core", "Self-Sustaining Power Core", "Self-Sustaining Power Core", 0xFF130D1A, 0xFFFFD36A),
            component("omnidirectional_antenna", "Omnidirectional Antenna", "Omnidirectional Antenna", 0xFF232B34, 0xFFEAF2FF),
            component("directional_antenna", "Directional Antenna", "Directional Antenna", 0xFF232B34, 0xFF38D7FF),
            component("transceiver_module", "Transceiver Module", "Transceiver Module", 0xFF101820, 0xFF57D36A),
            component("interstellar_comm_array", "Interstellar Communication Array", "Interstellar Communication Array", 0xFF07111B, 0xFF72F7FF),
            component("deep_space_comm_array", "Deep-Space Communication Array", "Deep-Space Communication Array", 0xFF07070C, 0xFFFFFFFF),
            component("thermal_radiator", "Thermal Radiator", "Thermal Radiator", 0xFF203038, 0xFFBEEFFF),
            component("deep_space_radiator", "Deep-Space Radiator", "Deep-Space Radiator", 0xFF0B1218, 0xFFEAF2FF),
            component("low_temperature_radiator", "Low-Temperature Radiator", "Low-Temperature Radiator", 0xFF162434, 0xFF72F7FF),
            component("insulation_layer", "Insulation Layer", "Insulation Layer", 0xFF332914, 0xFFFFD36A),
            component("active_cooling_system", "Active Cooling System", "Active Cooling System", 0xFF16334A, 0xFF72F7FF),
            component("low_temperature_maintenance_module", "Low-Temperature Maintenance Module", "Low-Temperature Maintenance Module", 0xFF162434, 0xFF72F7FF),
            component("ultra_low_temperature_maintenance_module", "Ultra-Low Temperature Maintenance Module", "Ultra-Low Temperature Maintenance Module", 0xFF111827, 0xFFEAF2FF),
            component("power_harness", "Power Harness", "Power Harness", 0xFF2A1E16, 0xFFFF8A4A),
            component("signal_harness", "Signal Harness", "Signal Harness", 0xFF16263A, 0xFF4AA3FF),
            component("copper_cable_harness", "Copper Cable Harness", "Copper Cable Harness", 0xFF2A1E16, 0xFFF0A15A),
            component("silver_plated_cable_harness", "Silver-Plated Cable Harness", "Silver-Plated Cable Harness", 0xFF1D2630, 0xFFEAF2FF),
            component("radiation_hardened_cable_harness", "Radiation-Hardened Cable Harness", "Radiation-Hardened Cable Harness", 0xFF211F2E, 0xFFB865FF),
            component("superconducting_cable_harness", "Superconducting Cable Harness", "Superconducting Cable Harness", 0xFF07111B, 0xFF72F7FF),
            component("quantum_cable_harness", "Quantum Cable Harness", "Quantum Cable Harness", 0xFF17122A, 0xFFC264FF),
            component("void_cable_harness", "Void Cable Harness", "Void Cable Harness", 0xFF07070C, 0xFFFFFFFF),
            component("waveguide", "Waveguide", "Waveguide", 0xFF2B2218, 0xFFFFD36A),
            component("attitude_thruster", "Attitude Thruster", "Attitude Thruster", 0xFF283038, 0xFFEAF2FF),
            component("propellant_tank", "Propellant Tank", "Propellant Tank", 0xFF27313C, 0xFF57D36A),
            component("radiation_shield_layer", "Radiation Shield Layer", "Radiation Shield Layer", 0xFF2E2A34, 0xFFB865FF),
            component("ceramic_seal_ring", "Ceramic Seal Ring", "Ceramic Seal Ring", 0xFFE9E8DE, 0xFFB8C8D8),
            component("metal_seal_ring", "Metal Seal Ring", "Metal Seal Ring", 0xFF202025, 0xFF9A9388),
            component("cryogenic_seal", "Cryogenic Seal", "Cryogenic Seal", 0xFF162434, 0xFF72F7FF),
            component("cosmic_seal", "Cosmic Seal", "Cosmic Seal", 0xFF18245E, 0xFFFFD36A),
            component("cluster_synchronizer", "Cluster Synchronizer", "Cluster Synchronizer", 0xFF101820, 0xFFFFD36A),
            component("deep_space_navigation_array", "Deep-Space Navigation Array", "Deep-Space Navigation Array", 0xFF07111B, 0xFF38D7FF),
            component("self_diagnostic_module", "Self-Diagnostic Module", "Self-Diagnostic Module", 0xFF101820, 0xFF57D36A)
    );

    public static SpaceComputeAssemblyComponent byId(String id) {
        return COMPONENTS.stream().filter(component -> component.id().equals(id)).findFirst().orElse(COMPONENTS.get(0));
    }

    private static SpaceComputeAssemblyComponent component(String id, String enName, String zhName, int colorA, int colorB) {
        return new SpaceComputeAssemblyComponent(id, enName, zhName, colorA, colorB);
    }
}
