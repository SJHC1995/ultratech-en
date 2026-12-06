package com.halfsword.ultratech.integration;

import net.minecraftforge.fml.ModList;

import java.util.List;

/**
 * Keeps optional integrations out of the common class path. Full mode is a
 * runtime capability, not a second artifact: a Core world remains playable
 * when one or more optional mods are absent.
 */
public enum IntegrationMode {
    FULL_INTEGRATION,
    CORE_COMPATIBILITY;

    public static final List<String> FULL_MODS = List.of(
            "ae2", "botania", "bloodmagic", "draconicevolution", "brandonscore", "avaritia");

    public static IntegrationMode current() {
        return missingMods().isEmpty() ? FULL_INTEGRATION : CORE_COMPATIBILITY;
    }

    public static boolean isFullIntegration() {
        return current() == FULL_INTEGRATION;
    }

    public static List<String> missingMods() {
        return FULL_MODS.stream().filter(modId -> !ModList.get().isLoaded(modId)).toList();
    }

    public static boolean has(String modId) {
        return ModList.get().isLoaded(modId);
    }
}
