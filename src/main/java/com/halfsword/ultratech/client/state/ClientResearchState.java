package com.halfsword.ultratech.client.state;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.Set;

/** Client cache for the server-authoritative per-machine research state. */
@OnlyIn(Dist.CLIENT)
public final class ClientResearchState {
    private static Set<String> researchedBlueprints = Set.of();
    private static String activeResearchId = "";

    private ClientResearchState() {
    }

    public static void apply(String activeId, Set<String> researched) {
        activeResearchId = activeId == null ? "" : activeId;
        researchedBlueprints = researched == null ? Set.of() : Set.copyOf(researched);
    }

    public static boolean hasResearched(String researchId) {
        return researchedBlueprints.contains(researchId);
    }

    public static String activeResearchId() {
        return activeResearchId;
    }
}
