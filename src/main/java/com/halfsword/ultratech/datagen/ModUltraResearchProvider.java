package com.halfsword.ultratech.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.content.UltraResearchCatalog;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Generates display-only UltraTech research dossiers. */
public final class ModUltraResearchProvider implements DataProvider {
    private final PackOutput.PathProvider paths;

    public ModUltraResearchProvider(PackOutput output) {
        paths = output.createPathProvider(PackOutput.Target.DATA_PACK, "research");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        Set<Path> expected = UltraResearchCatalog.researchEntries().stream()
                .map(entry -> paths.json(UltraTech.id(entry.id())).toAbsolutePath().normalize())
                .collect(Collectors.toSet());
        removeStaleDossiers(expected);
        return CompletableFuture.allOf(UltraResearchCatalog.researchEntries().stream()
                .map(entry -> DataProvider.saveStable(output, serialize(entry), paths.json(UltraTech.id(entry.id()))))
                .toArray(CompletableFuture[]::new));
    }

    /**
     * A research dossier is generated data, not hand-authored content. Keeping
     * old files here would make retired machine entries continue to look like
     * active research definitions after the catalog has been condensed.
     */
    private void removeStaleDossiers(Set<Path> expected) {
        Path directory = paths.json(UltraTech.id("__research_cleanup__")).getParent();
        if (directory == null || !Files.isDirectory(directory)) {
            return;
        }
        try (Stream<Path> files = Files.list(directory)) {
            for (Path file : files.filter(path -> path.getFileName().toString().endsWith(".json")).toList()) {
                if (!expected.contains(file.toAbsolutePath().normalize())) {
                    Files.deleteIfExists(file);
                }
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to remove stale UltraTech research dossiers", exception);
        }
    }

    private static JsonObject serialize(UltraResearchCatalog.ResearchEntry entry) {
        JsonObject json = new JsonObject();
        json.addProperty("research_id", entry.id());
        json.addProperty("preview_item", UltraTech.id(entry.previewItem()).toString());
        json.addProperty("stage", entry.stage());
        json.addProperty("title_key", entry.titleKey());
        json.addProperty("theory", entry.theory());
        json.addProperty("kind", entry.kind().name().toLowerCase(java.util.Locale.ROOT));
        json.addProperty("branch_slot", entry.branchSlot());
        json.addProperty("researchable", entry.researchable());
        json.addProperty("technology_level", entry.technologyLevel());
        json.addProperty("tier", entry.tier());
        json.addProperty("stage_machine", entry.stageMachine());
        JsonObject points = new JsonObject();
        points.addProperty("base", entry.pointBase());
        points.addProperty("factor", entry.pointFactor());
        points.addProperty("total", entry.researchPoints());
        json.add("research_points", points);
        json.addProperty("research_points_formula", entry.pointBase() + " * " + entry.pointFactor());
        json.addProperty("minimum_compute_per_tick", entry.minimumComputePerTick());
        json.addProperty("compute_cost", entry.computeCost());
        JsonArray prerequisites = new JsonArray();
        entry.prerequisites().forEach(prerequisites::add);
        json.add("prerequisites", prerequisites);
        JsonArray requiredMods = new JsonArray();
        entry.requiredMods().forEach(requiredMods::add);
        json.add("required_mods", requiredMods);
        json.addProperty("intro_key", entry.introKey());
        JsonArray introduction = new JsonArray();
        introduction.add(entry.introKey());
        introduction.add(entry.introDetailKey());
        json.add("introduction", introduction);
        json.addProperty("completion_key", entry.completionKey());
        JsonArray completionArchive = new JsonArray();
        completionArchive.add(entry.completionKey());
        completionArchive.add(entry.archiveKey());
        json.add("completion_archive", completionArchive);
        json.addProperty("quote_key", entry.quoteKey());
        JsonArray unlocks = new JsonArray();
        entry.unlockTargets().forEach(unlock -> unlocks.add(UltraTech.id(unlock).toString()));
        json.add("unlock_recipes", unlocks);
        return json;
    }

    @Override
    public String getName() {
        return "UltraTech research dossiers";
    }
}
