package com.halfsword.ultratech.content;

import com.halfsword.ultratech.research.ResearchData;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Validates research prerequisites without coupling the terminal UI to a
 * separate task system.
 */
public final class ResearchTree {
    private ResearchTree() {
    }

    public static Validation validate(ResearchData data) {
        List<Issue> issues = new ArrayList<>();
        Map<String, VisitState> visitStates = new HashMap<>();
        Set<String> reportedCycles = new HashSet<>();

        for (UltraResearchCatalog.ResearchEntry entry : data.orderedEntries()) {
            for (String prerequisite : entry.prerequisites()) {
                if (data.isStageMarker(prerequisite)) {
                    int requiredStage = data.stageMarker(prerequisite);
                    if (requiredStage > entry.stage()) {
                        issues.add(Issue.error(entry.id(), prerequisite,
                                "Stage prerequisite is later than its dependent research."));
                    }
                    continue;
                }

                UltraResearchCatalog.ResearchEntry required = data.entry(prerequisite).orElse(null);
                if (required == null) {
                    issues.add(Issue.error(entry.id(), prerequisite,
                            "Prerequisite research does not exist."));
                    continue;
                }
                if (required.stage() > entry.stage()) {
                    issues.add(Issue.error(entry.id(), prerequisite,
                            "Prerequisite research is assigned to a later stage."));
                }
            }
        }

        ArrayDeque<String> path = new ArrayDeque<>();
        for (UltraResearchCatalog.ResearchEntry entry : data.orderedEntries()) {
            visit(entry.id(), data, visitStates, path, issues, reportedCycles);
        }
        return new Validation(List.copyOf(issues));
    }

    private static void visit(String id, ResearchData data, Map<String, VisitState> states,
                              ArrayDeque<String> path, List<Issue> issues, Set<String> reportedCycles) {
        VisitState state = states.getOrDefault(id, VisitState.UNVISITED);
        if (state == VisitState.DONE) {
            return;
        }
        if (state == VisitState.VISITING) {
            String cycle = String.join(" -> ", path) + " -> " + id;
            if (reportedCycles.add(cycle)) {
                issues.add(Issue.error(id, id, "Research dependency cycle: " + cycle));
            }
            return;
        }

        states.put(id, VisitState.VISITING);
        path.addLast(id);
        UltraResearchCatalog.ResearchEntry entry = data.entry(id).orElse(null);
        if (entry != null) {
            for (String prerequisite : entry.prerequisites()) {
                if (!data.isStageMarker(prerequisite) && data.contains(prerequisite)) {
                    visit(prerequisite, data, states, path, issues, reportedCycles);
                }
            }
        }
        path.removeLast();
        states.put(id, VisitState.DONE);
    }

    public record Validation(List<Issue> issues) {
        public boolean hasErrors() {
            return issues.stream().anyMatch(Issue::error);
        }
    }

    public record Issue(String researchId, String prerequisite, String message, boolean error) {
        private static Issue error(String researchId, String prerequisite, String message) {
            return new Issue(researchId, prerequisite, message, true);
        }
    }

    private enum VisitState {
        UNVISITED,
        VISITING,
        DONE
    }
}
