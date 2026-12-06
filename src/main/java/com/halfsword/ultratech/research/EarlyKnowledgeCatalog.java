package com.halfsword.ultratech.research;

import com.halfsword.ultratech.content.StageMachine;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The physical, pre-compute knowledge that can be recovered from the early
 * research wooden table. Keeping the catalogue separate makes the table,
 * portable book and scanner agree on the same stable knowledge IDs.
 */
public final class EarlyKnowledgeCatalog {
    private EarlyKnowledgeCatalog() {
    }

    public static List<KnowledgeEntry> entriesForStage(int stage) {
        int normalizedStage = Math.max(1, Math.min(4, stage));
        List<KnowledgeEntry> entries = new ArrayList<>();
        for (StageMachine machine : StageMachine.MACHINES) {
            if (machine.stage() == normalizedStage) {
                entries.add(new KnowledgeEntry(
                        "stage_" + normalizedStage + ":machine:" + machine.id(),
                        normalizedStage,
                        "block.ultratech." + machine.blockName()));
            }
        }
        entries.add(new KnowledgeEntry("stage_" + normalizedStage + ":tech:materials", normalizedStage,
                "knowledge.ultratech.stage_" + normalizedStage + ".materials"));
        entries.add(new KnowledgeEntry("stage_" + normalizedStage + ":tech:mechanics", normalizedStage,
                "knowledge.ultratech.stage_" + normalizedStage + ".mechanics"));
        entries.add(new KnowledgeEntry("stage_" + normalizedStage + ":tech:logistics", normalizedStage,
                "knowledge.ultratech.stage_" + normalizedStage + ".logistics"));
        entries.add(new KnowledgeEntry("stage_" + normalizedStage + ":tech:safety", normalizedStage,
                "knowledge.ultratech.stage_" + normalizedStage + ".safety"));
        return List.copyOf(entries);
    }

    public static Optional<KnowledgeEntry> byId(String id) {
        if (id == null || !id.startsWith("stage_")) {
            return Optional.empty();
        }
        for (int stage = 1; stage <= 4; stage++) {
            Optional<KnowledgeEntry> entry = entriesForStage(stage).stream()
                    .filter(candidate -> candidate.id().equals(id))
                    .findFirst();
            if (entry.isPresent()) {
                return entry;
            }
        }
        return Optional.empty();
    }

    public static List<String> keyBranchIdsForStage(int stage) {
        int normalizedStage = Math.max(1, Math.min(4, stage));
        return List.of(
                "stage_" + normalizedStage + ":tech:materials",
                "stage_" + normalizedStage + ":tech:mechanics"
        );
    }

    public record KnowledgeEntry(String id, int stage, String translationKey) {
    }
}
