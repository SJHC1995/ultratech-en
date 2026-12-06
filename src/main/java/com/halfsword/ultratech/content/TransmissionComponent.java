package com.halfsword.ultratech.content;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public record TransmissionComponent(
        String id,
        String enName,
        String zhName,
        TransmissionCategory category,
        int efficiency,
        int maxTorque,
        int lifespan,
        int colorA,
        int colorB
) {
    public static final List<TransmissionComponent> COMPONENTS = buildComponents();

    private static List<TransmissionComponent> buildComponents() {
        List<TransmissionComponent> components = new ArrayList<>();

        add(components, TransmissionCategory.SHAFT, "wood_shaft", "Wood Shaft", "Wood Shaft", 52, 24, 1200, 0x8B5A2B, 0xD6A15A);
        add(components, TransmissionCategory.SHAFT, "copper_shaft", "Copper Shaft", "Copper Shaft", 68, 72, 2600, 0xC8753D, 0xF3B06A);
        add(components, TransmissionCategory.SHAFT, "iron_shaft", "Iron Shaft", "Iron Shaft", 74, 140, 4200, 0xA8A8A8, 0xE0D6C8);
        add(components, TransmissionCategory.SHAFT, "steel_shaft", "Steel Shaft", "Steel Shaft", 82, 260, 6800, 0x6F7882, 0xC4CCD2);
        add(components, TransmissionCategory.SHAFT, "titanium_shaft", "Titanium Shaft", "Titanium Shaft", 87, 420, 9400, 0x9FB3C7, 0xE4F1FF);
        add(components, TransmissionCategory.SHAFT, "tungsten_shaft", "Tungsten Shaft", "Tungsten Shaft", 90, 720, 12600, 0x4E5664, 0xA7B1C2);
        add(components, TransmissionCategory.SHAFT, "shadow_shaft", "Shadow Shaft", "Shadow Shaft", 93, 1050, 18000, 0x15101F, 0x8756FF);
        add(components, TransmissionCategory.SHAFT, "quantum_shaft", "Quantum Shaft", "Quantum Shaft", 96, 1480, 24000, 0x2ED7FF, 0xD96AFF);
        add(components, TransmissionCategory.SHAFT, "spacetime_shaft", "Spacetime Shaft", "Spacetime Shaft", 98, 2200, 32000, 0x4656FF, 0xFF68D2);
        add(components, TransmissionCategory.SHAFT, "nihility_shaft", "Nihility Shaft", "Nihility Shaft", 99, 3600, 50000, 0x050507, 0xFFFFFF);

        add(components, TransmissionCategory.BEARING, "iron_bearing", "Iron Bearing", "Iron Bearing", 70, 110, 3800, 0xA8A8A8, 0xD7D7D7);
        add(components, TransmissionCategory.BEARING, "bronze_bearing", "Bronze Bearing", "Bronze Bearing", 78, 150, 5200, 0xB87333, 0xF0B35A);
        add(components, TransmissionCategory.BEARING, "steel_bearing", "Steel Bearing", "Steel Bearing", 84, 260, 7600, 0x6F7882, 0xC4CCD2);
        add(components, TransmissionCategory.BEARING, "ceramic_bearing", "Ceramic Bearing", "Ceramic Bearing", 88, 300, 9800, 0xDAD8C8, 0xFFFFFF);
        add(components, TransmissionCategory.BEARING, "carbon_fiber_bearing", "Carbon Fiber Bearing", "Carbon Fiber Bearing", 90, 360, 11600, 0x161A1D, 0x6A7884);
        add(components, TransmissionCategory.BEARING, "diamond_bearing", "Diamond Bearing", "Diamond Bearing", 93, 520, 15800, 0x7DF5FF, 0xFFFFFF);
        add(components, TransmissionCategory.BEARING, "silicon_nitride_bearing", "Silicon Nitride Bearing", "Silicon Nitride Bearing", 94, 690, 19000, 0xB8BBC8, 0xF2F4FF);
        add(components, TransmissionCategory.BEARING, "zirconia_bearing", "Zirconia Bearing", "Zirconia Bearing", 95, 820, 22000, 0xE5ECE8, 0xA6C1B8);
        add(components, TransmissionCategory.BEARING, "tungsten_carbide_bearing", "Tungsten Carbide Bearing", "Tungsten Carbide Bearing", 96, 1100, 28000, 0x3D424A, 0xB6C0CC);
        add(components, TransmissionCategory.BEARING, "cubic_boron_nitride_bearing", "Cubic Boron Nitride Bearing", "Cubic Boron Nitride Bearing", 98, 1450, 36000, 0xBBD7FF, 0xFFF4D6);

        add(components, TransmissionCategory.GEARBOX, "gearbox_1_to_1", "1:1 Gearbox", "1:1 Gearbox", 88, 220, 8000, 0x5F6670, 0xC9D0D8);
        add(components, TransmissionCategory.GEARBOX, "gearbox_2_to_1", "2:1 Gearbox", "2:1 Gearbox", 86, 360, 8600, 0x5F6670, 0xD1B45A);
        add(components, TransmissionCategory.GEARBOX, "gearbox_4_to_1", "4:1 Gearbox", "4:1 Gearbox", 84, 560, 9400, 0x5F6670, 0xF0A04A);
        add(components, TransmissionCategory.GEARBOX, "gearbox_8_to_1", "8:1 Gearbox", "8:1 Gearbox", 82, 820, 10600, 0x5F6670, 0xFF7A3A);
        add(components, TransmissionCategory.GEARBOX, "gearbox_16_to_1", "16:1 Gearbox", "16:1 Gearbox", 80, 1280, 12200, 0x5F6670, 0xFF5555);
        add(components, TransmissionCategory.GEARBOX, "gearbox_32_to_1", "32:1 Gearbox", "32:1 Gearbox", 78, 1900, 15000, 0x5F6670, 0xD65CFF);
        add(components, TransmissionCategory.GEARBOX, "gearbox_64_to_1", "64:1 Gearbox", "64:1 Gearbox", 75, 2800, 19000, 0x5F6670, 0x5C85FF);
        add(components, TransmissionCategory.GEARBOX, "gearbox_128_to_1", "128:1 Gearbox", "128:1 Gearbox", 72, 4200, 26000, 0x5F6670, 0x53E8FF);
        add(components, TransmissionCategory.GEARBOX, "gearbox_1_to_2", "1:2 Overdrive Gearbox", "1:2 Overdrive Gearbox", 85, 180, 9000, 0x5F6670, 0x78FF86);
        add(components, TransmissionCategory.GEARBOX, "gearbox_1_to_4", "1:4 Overdrive Gearbox", "1:4 Overdrive Gearbox", 82, 140, 10000, 0x5F6670, 0x36E6B8);

        add(components, TransmissionCategory.BELT, "leather_belt", "Leather Belt", "Leather Belt", 60, 38, 1800, 0x6B3F23, 0xB87543);
        add(components, TransmissionCategory.BELT, "rubber_belt", "Rubber Belt", "Rubber Belt", 72, 80, 3600, 0x111111, 0x4F4F4F);
        add(components, TransmissionCategory.BELT, "polymer_belt", "Polymer Belt", "Polymer Belt", 78, 130, 5200, 0x2A3A4D, 0x72A6FF);
        add(components, TransmissionCategory.BELT, "kevlar_belt", "Kevlar Belt", "Kevlar Belt", 84, 220, 7200, 0xC8A23A, 0xFFE56A);
        add(components, TransmissionCategory.BELT, "nanotube_belt", "Nanotube Belt", "Nanotube Belt", 89, 340, 9800, 0x101417, 0x53E8FF);
        add(components, TransmissionCategory.BELT, "graphene_belt", "Graphene Belt", "Graphene Belt", 92, 480, 13000, 0x151515, 0xD9D9D9);
        add(components, TransmissionCategory.BELT, "carbon_fiber_belt", "Carbon Fiber Belt", "Carbon Fiber Belt", 90, 410, 11600, 0x161A1D, 0x6A7884);
        add(components, TransmissionCategory.BELT, "aramid_belt", "Aramid Belt", "Aramid Belt", 88, 390, 10800, 0xB08D28, 0xFFF0A0);
        add(components, TransmissionCategory.BELT, "uhmwpe_belt", "UHMWPE Belt", "UHMWPE Belt", 91, 450, 14000, 0xE6F6FF, 0x88D8FF);
        add(components, TransmissionCategory.BELT, "polyimide_belt", "Polyimide Belt", "Polyimide Belt", 93, 520, 16800, 0xA65A21, 0xFFB64A);

        add(components, TransmissionCategory.CHAIN, "iron_chain", "Iron Chain", "Iron Chain", 70, 140, 4200, 0xA8A8A8, 0xE0D6C8);
        add(components, TransmissionCategory.CHAIN, "steel_chain", "Steel Chain", "Steel Chain", 80, 280, 7600, 0x6F7882, 0xC4CCD2);
        add(components, TransmissionCategory.CHAIN, "stainless_steel_chain", "Stainless Steel Chain", "Stainless Steel Chain", 84, 360, 9400, 0x88949A, 0xE4EEF2);
        add(components, TransmissionCategory.CHAIN, "titanium_chain", "Titanium Chain", "Titanium Chain", 88, 520, 12600, 0x9FB3C7, 0xE4F1FF);
        add(components, TransmissionCategory.CHAIN, "alloy_chain", "Alloy Chain", "Alloy Chain", 89, 650, 14800, 0x8FA2B5, 0xF0D88E);
        add(components, TransmissionCategory.CHAIN, "superalloy_chain", "Superalloy Chain", "Superalloy Chain", 92, 840, 19000, 0xA9A86D, 0xE0E6F4);
        add(components, TransmissionCategory.CHAIN, "nickel_based_chain", "Nickel-Based Chain", "Nickel-Based Chain", 93, 980, 22000, 0xA9A86D, 0xD9D6A2);
        add(components, TransmissionCategory.CHAIN, "cobalt_based_chain", "Cobalt-Based Chain", "Cobalt-Based Chain", 94, 1120, 25000, 0x476AA8, 0x94B8F0);
        add(components, TransmissionCategory.CHAIN, "molybdenum_based_chain", "Molybdenum-Based Chain", "Molybdenum-Based Chain", 95, 1280, 29000, 0x737F91, 0xD0D8E8);
        add(components, TransmissionCategory.CHAIN, "tungsten_based_chain", "Tungsten-Based Chain", "Tungsten-Based Chain", 96, 1600, 36000, 0x555E70, 0xBAC5D8);

        add(components, TransmissionCategory.COUPLING, "rigid_coupling", "Rigid Coupling", "Rigid Coupling", 78, 300, 8000, 0x717982, 0xCED6DE);
        add(components, TransmissionCategory.COUPLING, "elastic_coupling", "Elastic Coupling", "Elastic Coupling", 82, 260, 9000, 0x2A2A2A, 0xE6B35A);
        add(components, TransmissionCategory.COUPLING, "hydraulic_coupling", "Hydraulic Coupling", "Hydraulic Coupling", 86, 420, 12000, 0x315D8A, 0x6DE6FF);
        add(components, TransmissionCategory.COUPLING, "magnetic_coupling", "Magnetic Coupling", "Magnetic Coupling", 90, 380, 15000, 0xB845FF, 0x45D8FF);
        add(components, TransmissionCategory.COUPLING, "universal_coupling", "Universal Coupling", "Universal Coupling", 84, 360, 11000, 0x88949A, 0xF0D88E);
        add(components, TransmissionCategory.COUPLING, "flexible_coupling", "Flexible Coupling", "Flexible Coupling", 87, 330, 13000, 0x5B627A, 0x9FE3FF);
        add(components, TransmissionCategory.COUPLING, "diaphragm_coupling", "Diaphragm Coupling", "Diaphragm Coupling", 91, 520, 17000, 0xBFC8D2, 0xFFFFFF);
        add(components, TransmissionCategory.COUPLING, "bellows_coupling", "Bellows Coupling", "Bellows Coupling", 92, 560, 19000, 0x9AA3B2, 0xE0E6F4);
        add(components, TransmissionCategory.COUPLING, "jaw_coupling", "Jaw Coupling", "Jaw Coupling", 85, 440, 12500, 0xB87333, 0xF0B35A);
        add(components, TransmissionCategory.COUPLING, "gear_coupling", "Gear Coupling", "Gear Coupling", 89, 680, 18000, 0x6F7882, 0xC4CCD2);

        add(components, TransmissionCategory.CLUTCH, "mechanical_clutch", "Mechanical Clutch", "Mechanical Clutch", 76, 260, 7000, 0x717982, 0xCED6DE);
        add(components, TransmissionCategory.CLUTCH, "electromagnetic_clutch", "Electromagnetic Clutch", "Electromagnetic Clutch", 86, 360, 11000, 0x2ED7FF, 0xC264FF);
        add(components, TransmissionCategory.CLUTCH, "hydraulic_clutch", "Hydraulic Clutch", "Hydraulic Clutch", 84, 420, 10500, 0x315D8A, 0x6DE6FF);
        add(components, TransmissionCategory.CLUTCH, "pneumatic_clutch", "Pneumatic Clutch", "Pneumatic Clutch", 82, 300, 9000, 0xCFE8FF, 0x7CA6C8);
        add(components, TransmissionCategory.CLUTCH, "centrifugal_clutch", "Centrifugal Clutch", "Centrifugal Clutch", 80, 330, 8800, 0xD6A15A, 0xFFEF9A);
        add(components, TransmissionCategory.CLUTCH, "friction_clutch", "Friction Clutch", "Friction Clutch", 78, 390, 7600, 0x6B3F23, 0xB87543);
        add(components, TransmissionCategory.CLUTCH, "ratchet_clutch", "Ratchet Clutch", "Ratchet Clutch", 83, 460, 11200, 0x6F7882, 0xFFB342);
        add(components, TransmissionCategory.CLUTCH, "overrunning_clutch", "Overrunning Clutch", "Overrunning Clutch", 88, 520, 14500, 0x9FB3C7, 0xE4F1FF);
        add(components, TransmissionCategory.CLUTCH, "safety_clutch", "Safety Clutch", "Safety Clutch", 90, 480, 16000, 0xFF5555, 0xFFE56A);
        add(components, TransmissionCategory.CLUTCH, "torque_limiter_clutch", "Torque Limiter Clutch", "Torque Limiter Clutch", 92, 620, 20000, 0xFF7A3A, 0xFFFFFF);

        add(components, TransmissionCategory.TRANSMISSION, "manual_transmission", "Manual Transmission", "Manual Transmission", 78, 380, 9000, 0x5F6670, 0xC9D0D8);
        add(components, TransmissionCategory.TRANSMISSION, "automatic_transmission", "Automatic Transmission", "Automatic Transmission", 82, 420, 11000, 0x315D8A, 0x6DE6FF);
        add(components, TransmissionCategory.TRANSMISSION, "cvt_transmission", "CVT Transmission", "CVT Transmission", 86, 360, 13000, 0x2A3A4D, 0x72A6FF);
        add(components, TransmissionCategory.TRANSMISSION, "dual_clutch_transmission", "Dual-Clutch Transmission", "Dual-Clutch Transmission", 88, 560, 15000, 0xFF5F35, 0xFFB84A);
        add(components, TransmissionCategory.TRANSMISSION, "planetary_transmission", "Planetary Gear Transmission", "Planetary Gear Transmission", 90, 720, 18000, 0x6F7882, 0xF0D88E);
        add(components, TransmissionCategory.TRANSMISSION, "hydraulic_transmission", "Hydraulic Transmission", "Hydraulic Transmission", 84, 680, 14500, 0x315D8A, 0x6DE6FF);
        add(components, TransmissionCategory.TRANSMISSION, "electric_drive_transmission", "Electric Drive Transmission", "Electric Drive Transmission", 92, 820, 22000, 0x2ED7FF, 0xC264FF);
        add(components, TransmissionCategory.TRANSMISSION, "magnetic_drive_transmission", "Magnetic Drive Transmission", "Magnetic Drive Transmission", 94, 880, 26000, 0xB845FF, 0x45D8FF);
        add(components, TransmissionCategory.TRANSMISSION, "harmonic_transmission", "Harmonic Transmission", "Harmonic Transmission", 96, 1100, 32000, 0x6D7BFF, 0xFF68D2);
        add(components, TransmissionCategory.TRANSMISSION, "cycloidal_transmission", "Cycloidal Transmission", "Cycloidal Transmission", 95, 1280, 30000, 0x9AA3B2, 0xFFD36A);

        return Collections.unmodifiableList(components);
    }

    private static void add(List<TransmissionComponent> components, TransmissionCategory category, String id,
                            String enName, String zhName, int efficiency, int maxTorque, int lifespan,
                            int colorA, int colorB) {
        components.add(new TransmissionComponent(id, enName, zhName, category, efficiency, maxTorque, lifespan, colorA, colorB));
    }
}
