package com.halfsword.ultratech.research;

import com.halfsword.ultratech.item.ResearchDataItem;
import net.minecraft.server.level.ServerPlayer;

/**
 * Converts the two mandatory early knowledge subjects into the first four
 * unlocked stages. This is deliberately idempotent so old saves that already
 * learned their books can be repaired when their research terminal is opened.
 */
public final class EarlyResearchProgression {
    private EarlyResearchProgression() {
    }

    /**
     * Unlocks every consecutive early stage for which the player already knows
     * both required subjects. Returns the number of newly opened stages.
     */
    public static int unlockEligibleStages(ServerPlayer player,
                                           PlayerResearchSavedData.PlayerResearch research) {
        int before = research.unlockedStage();
        while (research.unlockedStage() < 4) {
            int nextStage = research.unlockedStage() + 1;
            boolean hasRequiredKnowledge = EarlyKnowledgeCatalog.keyBranchIdsForStage(nextStage).stream()
                    .allMatch(research::knows);
            if (!hasRequiredKnowledge) {
                break;
            }
            research.setUnlockedStage(nextStage);
            ResearchDataItem.grantTo(player, nextStage);
        }
        return research.unlockedStage() - before;
    }
}
