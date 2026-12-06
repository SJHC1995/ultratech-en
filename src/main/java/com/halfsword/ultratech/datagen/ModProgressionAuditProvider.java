package com.halfsword.ultratech.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.content.ProgressionAudit;
import com.halfsword.ultratech.content.ProgressionMilestone;
import com.halfsword.ultratech.content.MilestoneAcceptanceScenario;
import com.halfsword.ultratech.content.StageBalanceProfile;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Exports the progression quality contract for CI, the handbook pipeline and
 * external documentation. It intentionally records advisory risks instead of
 * failing DataGen for legacy content that still needs follow-up work.
 */
public final class ModProgressionAuditProvider implements DataProvider {
    private final PackOutput.PathProvider pathProvider;

    public ModProgressionAuditProvider(PackOutput output) {
        pathProvider = output.createPathProvider(PackOutput.Target.DATA_PACK, "progression_audit");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        ProgressionAudit.Report report = ProgressionAudit.run();
        CompletableFuture<?> reportWrite = DataProvider.saveStable(output, serializeReport(report),
                pathProvider.json(UltraTech.id("report")));
        CompletableFuture<?>[] milestoneWrites = ProgressionMilestone.MILESTONES.stream()
                .map(milestone -> DataProvider.saveStable(output, serializeMilestone(milestone),
                        pathProvider.json(UltraTech.id("milestones/" + milestone.id()))))
                .toArray(CompletableFuture[]::new);
        CompletableFuture<?>[] scenarioWrites = MilestoneAcceptanceScenario.SCENARIOS.stream()
                .map(scenario -> DataProvider.saveStable(output, serializeScenario(scenario),
                        pathProvider.json(UltraTech.id("milestone_scenarios/" + scenario.id()))))
                .toArray(CompletableFuture[]::new);
        CompletableFuture<?>[] allWrites = new CompletableFuture<?>[milestoneWrites.length + scenarioWrites.length + 1];
        allWrites[0] = reportWrite;
        System.arraycopy(milestoneWrites, 0, allWrites, 1, milestoneWrites.length);
        System.arraycopy(scenarioWrites, 0, allWrites, milestoneWrites.length + 1, scenarioWrites.length);
        return CompletableFuture.allOf(allWrites);
    }

    @Override
    public String getName() {
        return "UltraTech progression audit";
    }

    private static JsonObject serializeReport(ProgressionAudit.Report report) {
        JsonObject json = new JsonObject();
        json.addProperty("schema_version", 1);
        json.addProperty("research_count", report.researchCount());
        json.addProperty("industrial_link_count", report.linkCount());
        json.addProperty("milestone_count", report.milestoneCount());
        json.addProperty("target_hours", StageBalanceProfile.PROFILES.stream()
                .mapToInt(StageBalanceProfile::targetHours).sum());
        json.addProperty("hard_failure", report.hasHardFailures());

        JsonObject riskCounts = new JsonObject();
        for (Map.Entry<ProgressionAudit.RiskTag, Long> entry : report.countByRisk().entrySet()) {
            riskCounts.addProperty(entry.getKey().id(), entry.getValue());
        }
        json.add("risk_counts", riskCounts);

        JsonArray findings = new JsonArray();
        for (ProgressionAudit.Finding finding : report.findings()) {
            JsonObject value = new JsonObject();
            value.addProperty("severity", finding.severity().name().toLowerCase(java.util.Locale.ROOT));
            value.addProperty("risk", finding.riskTag().id());
            value.addProperty("subject", finding.subject());
            value.addProperty("message", finding.message());
            value.addProperty("remediation", finding.remediation());
            findings.add(value);
        }
        json.add("findings", findings);
        return json;
    }

    private static JsonObject serializeMilestone(ProgressionMilestone milestone) {
        JsonObject json = new JsonObject();
        json.addProperty("id", milestone.id());
        json.addProperty("first_stage", milestone.firstStage());
        json.addProperty("last_stage", milestone.lastStage());
        json.addProperty("capability", milestone.capability());
        json.addProperty("throughput", milestone.throughput());
        json.addProperty("infrastructure", milestone.infrastructure());
        json.addProperty("recovery", milestone.recovery());
        json.addProperty("pain_point_removed", milestone.painPointRemoved());
        json.addProperty("target_hours", StageBalanceProfile.forStage(milestone.firstStage()).targetHours());
        JsonArray requiredResearch = new JsonArray();
        milestone.requiredResearch().forEach(requiredResearch::add);
        json.add("required_research", requiredResearch);
        return json;
    }

    private static JsonObject serializeScenario(MilestoneAcceptanceScenario scenario) {
        JsonObject json = new JsonObject();
        json.addProperty("id", scenario.id());
        json.addProperty("milestone", scenario.milestoneId());
        json.addProperty("route", scenario.routeId());
        json.addProperty("kind", scenario.scenarioKind());
        json.addProperty("success_condition", scenario.successCondition());
        json.addProperty("failure_state", scenario.failureState());
        json.addProperty("recovery_action", scenario.recoveryAction());
        return json;
    }
}
