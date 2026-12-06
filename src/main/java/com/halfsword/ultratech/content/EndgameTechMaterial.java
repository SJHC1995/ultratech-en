package com.halfsword.ultratech.content;

import java.util.List;

public record EndgameTechMaterial(
        String id,
        String enName,
        String zhName,
        String series,
        String stageRange,
        int energyDensity,
        float hardness,
        String rarity,
        String rarityZh,
        int colorA,
        int colorB
) {
    public static final List<EndgameTechMaterial> MATERIALS = List.of(
            material("endgame_shadow_ingot", "Shadow Ingot", "Shadow Ingot", "shadow", "28-30", 980000, 18.00F, "Mythic", "Mythic", 0x160C22, 0x7C52D6),
            material("endgame_shadow_plate", "Shadow Plate", "Shadow Plate", "shadow", "28-30", 1012000, 18.15F, "Mythic", "Mythic", 0x160C22, 0x7C52D6),
            material("endgame_shadow_casing", "Shadow Casing", "Shadow Casing", "shadow", "28-30", 1044000, 18.30F, "Mythic", "Mythic", 0x160C22, 0x7C52D6),
            material("endgame_shadow_gear", "Shadow Gear", "Shadow Gear", "shadow", "28-30", 1076000, 18.45F, "Mythic", "Mythic", 0x160C22, 0x7C52D6),
            material("endgame_shadow_cable", "Shadow Cable", "Shadow Cable", "shadow", "28-30", 1108000, 18.60F, "Mythic", "Mythic", 0x160C22, 0x7C52D6),
            material("endgame_shadow_coil", "Shadow Coil", "Shadow Coil", "shadow", "28-30", 1140000, 18.75F, "Mythic", "Mythic", 0x160C22, 0x7C52D6),
            material("endgame_shadow_frame", "Shadow Frame", "Shadow Frame", "shadow", "28-30", 1172000, 18.90F, "Mythic", "Mythic", 0x160C22, 0x7C52D6),
            material("endgame_shadow_screw", "Shadow Screw", "Shadow Screw", "shadow", "28-30", 1204000, 19.05F, "Mythic", "Mythic", 0x160C22, 0x7C52D6),
            material("endgame_shadow_ring", "Shadow Ring", "Shadow Ring", "shadow", "28-30", 1236000, 19.20F, "Mythic", "Mythic", 0x160C22, 0x7C52D6),
            material("endgame_quantum_shard", "Quantum Shard", "Quantum Shard", "quantum", "29-30", 1680000, 22.00F, "Transcendent", "Transcendent", 0x2ED7FF, 0xC264FF),
            material("endgame_quantum_alloy", "Quantum Alloy", "Quantum Alloy", "quantum", "29-30", 1712000, 22.15F, "Transcendent", "Transcendent", 0x2ED7FF, 0xC264FF),
            material("endgame_quantum_circuit_board", "Quantum Circuit Board", "Quantum Circuit Board", "quantum", "29-30", 1744000, 22.30F, "Transcendent", "Transcendent", 0x2ED7FF, 0xC264FF),
            material("endgame_quantum_casing", "Quantum Casing", "Quantum Casing", "quantum", "29-30", 1776000, 22.45F, "Transcendent", "Transcendent", 0x2ED7FF, 0xC264FF),
            material("endgame_quantum_coil", "Quantum Coil", "Quantum Coil", "quantum", "29-30", 1808000, 22.60F, "Transcendent", "Transcendent", 0x2ED7FF, 0xC264FF),
            material("endgame_quantum_frame", "Quantum Frame", "Quantum Frame", "quantum", "29-30", 1840000, 22.75F, "Transcendent", "Transcendent", 0x2ED7FF, 0xC264FF),
            material("endgame_quantum_screw", "Quantum Screw", "Quantum Screw", "quantum", "29-30", 1872000, 22.90F, "Transcendent", "Transcendent", 0x2ED7FF, 0xC264FF),
            material("endgame_quantum_ring", "Quantum Ring", "Quantum Ring", "quantum", "29-30", 1904000, 23.05F, "Transcendent", "Transcendent", 0x2ED7FF, 0xC264FF),
            material("endgame_quantum_cable", "Quantum Cable", "Quantum Cable", "quantum", "29-30", 1936000, 23.20F, "Transcendent", "Transcendent", 0x2ED7FF, 0xC264FF),
            material("endgame_spacetime_crystal", "Spacetime Crystal", "Spacetime Crystal", "spacetime", "29-30", 2400000, 25.00F, "Temporal", "Temporal", 0x4656FF, 0xFF68D2),
            material("endgame_spacetime_alloy", "Spacetime Alloy", "Spacetime Alloy", "spacetime", "29-30", 2432000, 25.15F, "Temporal", "Temporal", 0x4656FF, 0xFF68D2),
            material("endgame_spacetime_circuit_board", "Spacetime Circuit Board", "Spacetime Circuit Board", "spacetime", "29-30", 2464000, 25.30F, "Temporal", "Temporal", 0x4656FF, 0xFF68D2),
            material("endgame_spacetime_casing", "Spacetime Casing", "Spacetime Casing", "spacetime", "29-30", 2496000, 25.45F, "Temporal", "Temporal", 0x4656FF, 0xFF68D2),
            material("endgame_spacetime_coil", "Spacetime Coil", "Spacetime Coil", "spacetime", "29-30", 2528000, 25.60F, "Temporal", "Temporal", 0x4656FF, 0xFF68D2),
            material("endgame_spacetime_frame", "Spacetime Frame", "Spacetime Frame", "spacetime", "29-30", 2560000, 25.75F, "Temporal", "Temporal", 0x4656FF, 0xFF68D2),
            material("endgame_spacetime_screw", "Spacetime Screw", "Spacetime Screw", "spacetime", "29-30", 2592000, 25.90F, "Temporal", "Temporal", 0x4656FF, 0xFF68D2),
            material("endgame_spacetime_ring", "Spacetime Ring", "Spacetime Ring", "spacetime", "29-30", 2624000, 26.05F, "Temporal", "Temporal", 0x4656FF, 0xFF68D2),
            material("endgame_spacetime_cable", "Spacetime Cable", "Spacetime Cable", "spacetime", "29-30", 2656000, 26.20F, "Temporal", "Temporal", 0x4656FF, 0xFF68D2),
            material("endgame_cosmic_shard", "Cosmic Shard", "Cosmic Shard", "cosmic", "30", 3600000, 31.00F, "Cosmic", "Cosmic", 0x18245E, 0xFFD36A),
            material("endgame_cosmic_alloy", "Cosmic Alloy Matrix", "Cosmic Alloy", "cosmic", "30", 3632000, 31.15F, "Cosmic", "Cosmic", 0x18245E, 0xFFD36A),
            material("endgame_cosmic_circuit_board", "Cosmic Circuit Board", "Cosmic Circuit Board", "cosmic", "30", 3664000, 31.30F, "Cosmic", "Cosmic", 0x18245E, 0xFFD36A),
            material("endgame_cosmic_casing", "Cosmic Casing", "Cosmic Casing", "cosmic", "30", 3696000, 31.45F, "Cosmic", "Cosmic", 0x18245E, 0xFFD36A),
            material("endgame_cosmic_coil", "Cosmic Coil", "Cosmic Coil", "cosmic", "30", 3728000, 31.60F, "Cosmic", "Cosmic", 0x18245E, 0xFFD36A),
            material("endgame_cosmic_frame", "Cosmic Frame", "Cosmic Frame", "cosmic", "30", 3760000, 31.75F, "Cosmic", "Cosmic", 0x18245E, 0xFFD36A),
            material("endgame_cosmic_screw", "Cosmic Screw", "Cosmic Screw", "cosmic", "30", 3792000, 31.90F, "Cosmic", "Cosmic", 0x18245E, 0xFFD36A),
            material("endgame_cosmic_ring", "Cosmic Ring", "Cosmic Ring", "cosmic", "30", 3824000, 32.05F, "Cosmic", "Cosmic", 0x18245E, 0xFFD36A),
            material("endgame_cosmic_cable", "Cosmic Cable", "Cosmic Cable", "cosmic", "30", 3856000, 32.20F, "Cosmic", "Cosmic", 0x18245E, 0xFFD36A),
            material("endgame_nihility_quintessence", "Nihility Quintessence", "Nihility Quintessence", "nihility", "30", 5200000, 40.00F, "Absolute", "Absolute", 0x020203, 0xFFFFFF),
            material("endgame_nihility_alloy", "Nihility Alloy", "Nihility Alloy", "nihility", "30", 5232000, 40.15F, "Absolute", "Absolute", 0x020203, 0xFFFFFF),
            material("endgame_nihility_circuit_board", "Nihility Circuit Board", "Nihility Circuit Board", "nihility", "30", 5264000, 40.30F, "Absolute", "Absolute", 0x020203, 0xFFFFFF),
            material("endgame_nihility_casing", "Nihility Casing", "Nihility Casing", "nihility", "30", 5296000, 40.45F, "Absolute", "Absolute", 0x020203, 0xFFFFFF),
            material("endgame_nihility_coil", "Nihility Coil", "Nihility Coil", "nihility", "30", 5328000, 40.60F, "Absolute", "Absolute", 0x020203, 0xFFFFFF),
            material("endgame_nihility_frame", "Nihility Frame", "Nihility Frame", "nihility", "30", 5360000, 40.75F, "Absolute", "Absolute", 0x020203, 0xFFFFFF),
            material("endgame_nihility_screw", "Nihility Screw", "Nihility Screw", "nihility", "30", 5392000, 40.90F, "Absolute", "Absolute", 0x020203, 0xFFFFFF),
            material("endgame_nihility_ring", "Nihility Ring", "Nihility Ring", "nihility", "30", 5424000, 41.05F, "Absolute", "Absolute", 0x020203, 0xFFFFFF),
            material("endgame_nihility_cable", "Nihility Cable", "Nihility Cable", "nihility", "30", 5456000, 41.20F, "Absolute", "Absolute", 0x020203, 0xFFFFFF)
    );

    private static EndgameTechMaterial material(String id, String enName, String zhName, String series,
                                                String stageRange, int energyDensity, float hardness,
                                                String rarity, String rarityZh, int colorA, int colorB) {
        return new EndgameTechMaterial(id, enName, zhName, series, stageRange, energyDensity, hardness, rarity, rarityZh, colorA, colorB);
    }
}
