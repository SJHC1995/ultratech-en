package com.halfsword.ultratech.research;

import com.halfsword.ultratech.content.UltraResearchCatalog;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Immutable development-time view of the code-driven research catalogue.
 *
 * <p>UltraTech deliberately keeps research definitions in Java so terminal
 * presentation, generated dossiers and runtime validation share one source of
 * truth. This class is the loading boundary used by validators and reports;
 * it does not alter player progress or terminal rendering.</p>
 */
public final class ResearchData {
    private final Map<String, UltraResearchCatalog.ResearchEntry> entriesById;

    private ResearchData(Map<String, UltraResearchCatalog.ResearchEntry> entriesById) {
        this.entriesById = Map.copyOf(entriesById);
    }

    public static ResearchData load() {
        Map<String, UltraResearchCatalog.ResearchEntry> loaded = new LinkedHashMap<>();
        for (UltraResearchCatalog.ResearchEntry entry : UltraResearchCatalog.researchEntries()) {
            loaded.put(entry.id(), entry);
        }
        return new ResearchData(loaded);
    }

    public Collection<UltraResearchCatalog.ResearchEntry> entries() {
        return entriesById.values();
    }

    public List<UltraResearchCatalog.ResearchEntry> orderedEntries() {
        return entriesById.values().stream()
                .sorted(java.util.Comparator.comparingInt(UltraResearchCatalog.ResearchEntry::stage)
                        .thenComparing(UltraResearchCatalog.ResearchEntry::id))
                .toList();
    }

    public Optional<UltraResearchCatalog.ResearchEntry> entry(String id) {
        return Optional.ofNullable(entriesById.get(id));
    }

    public boolean contains(String id) {
        return entriesById.containsKey(id);
    }

    public boolean isStageMarker(String id) {
        if (id == null || !id.startsWith("stage:")) {
            return false;
        }
        try {
            int stage = Integer.parseInt(id.substring("stage:".length()));
            return stage >= 0 && stage <= 30;
        } catch (NumberFormatException ignored) {
            return false;
        }
    }

    public int stageMarker(String id) {
        if (!isStageMarker(id)) {
            return -1;
        }
        return Integer.parseInt(id.substring("stage:".length()));
    }
}
