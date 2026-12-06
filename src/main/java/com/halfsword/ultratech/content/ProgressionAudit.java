package com.halfsword.ultratech.content;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.research.PlayerResearchSavedData;
import com.halfsword.ultratech.research.PlayerBlueprintData;
import com.halfsword.ultratech.research.ResearchData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * Development-time regression audit for progression contracts.
 *
 * <p>The audit intentionally reports advisory risks instead of changing
 * recipes at runtime. Hard structural errors (missing research prerequisites,
 * dependency cycles and invalid milestone definitions) make validation fail;
 * content risks are kept visible in the generated report and server log until
 * the associated content can be corrected.</p>
 */
public final class ProgressionAudit {
    public enum RiskTag {
        MISSING_SOURCE("missing_source"),
        DEAD_BYPRODUCT("dead_byproduct"),
        RATIO_OUTLIER("ratio_outlier"),
        QUEST_TEXT_MISMATCH("quest_text_mismatch"),
        JEI_HIDDEN("jei_hidden"),
        RESTART_STATE_RISK("restart_state_risk"),
        EXPLOIT_LOOP("exploit_loop"),
        RUNTIME_RECIPE_MISSING("runtime_recipe_missing"),
        JEI_COVERAGE_GAP("jei_coverage_gap"),
        MIGRATION_RISK("migration_risk"),
        STAGE_BUDGET_OUTLIER("stage_budget_outlier"),
        MANUAL_ROUTE_BLOCKER("manual_route_blocker"),
        RECIPE_ARCHETYPE_GAP("recipe_archetype_gap"),
        ENERGY_BALANCE_GAP("energy_balance_gap"),
        ROUTE_VARIANT_GAP("route_variant_gap"),
        FACILITY_CONTRACT_GAP("facility_contract_gap"),
        ROUTE_CONTRACT_GAP("route_contract_gap"),
        MILESTONE_ACCEPTANCE_GAP("milestone_acceptance_gap");

        private final String id;

        RiskTag(String id) {
            this.id = id;
        }

        public String id() {
            return id;
        }
    }

    public enum Severity {
        ERROR,
        WARNING,
        INFO
    }

    private ProgressionAudit() {
    }

    public static Report run() {
        return run(null);
    }

    public static Report run(@org.jetbrains.annotations.Nullable net.minecraft.server.MinecraftServer server) {
        ResearchData researchData = ResearchData.load();
        List<Finding> findings = new ArrayList<>();
        validateResearch(researchData, findings);
        validateMilestones(researchData, findings);
        validateBalanceProfiles(findings);
        validateIntegrationLinks(findings);
        validateRecipeArchetypes(findings);
        validateStageBudgets(researchData, findings);
        validateEnergyLedger(findings);
        validateRuntimeEnergyProfiles(findings);
        validateRouteVariants(researchData, findings);
        validateRouteContracts(findings);
        validateMilestoneAcceptanceScenarios(findings);
        validateCoreFacilities(findings);
        validateResearchPersistence(findings);
        validateBlueprintPersistence(findings);
        if (server != null) {
            RuntimeRecipeVerifier.Verification runtime = RuntimeRecipeVerifier.verify(server);
            findings.addAll(runtime.findings());
        }

        findings.sort(Comparator.comparing(Finding::severity).thenComparing(Finding::subject));
        return new Report(researchData.orderedEntries().size(), IndustrialIntegrationLink.LINKS.size(),
                ProgressionMilestone.MILESTONES.size(), List.copyOf(findings));
    }

    private static void validateResearch(ResearchData data, List<Finding> findings) {
        ResearchTree.Validation tree = ResearchTree.validate(data);
        for (ResearchTree.Issue issue : tree.issues()) {
            findings.add(new Finding(
                    issue.error() ? Severity.ERROR : Severity.WARNING,
                    RiskTag.QUEST_TEXT_MISMATCH,
                    "research:" + issue.researchId(),
                    issue.message() + " Prerequisite: " + issue.prerequisite(),
                    "Correct the prerequisite ID, stage ordering, or research dependency cycle."
            ));
        }

        Set<String> ids = new HashSet<>();
        for (UltraResearchCatalog.ResearchEntry entry : data.orderedEntries()) {
            if (!ids.add(entry.id())) {
                findings.add(error(RiskTag.QUEST_TEXT_MISMATCH, "research:" + entry.id(),
                        "Duplicate research ID.", "Assign a unique research ID."));
            }
            if (entry.titleKey().isBlank() || entry.introKey().isBlank()
                    || entry.completionKey().isBlank() || entry.unlockKey().isBlank()) {
                findings.add(error(RiskTag.QUEST_TEXT_MISMATCH, "research:" + entry.id(),
                        "Research dossier localization keys are incomplete.",
                        "Provide title, introduction, completion and unlock keys."));
            }
            ResourceLocation previewId = UltraTech.id(entry.previewItem());
            if (!isRegisteredItem(previewId)) {
                findings.add(warning(RiskTag.MISSING_SOURCE, "research:" + entry.id(),
                        "Preview item is not registered: " + previewId,
                        "Register the preview item or change the preview reference."));
            }
        }
    }

    private static void validateMilestones(ResearchData data, List<Finding> findings) {
        boolean[] stagesCovered = new boolean[31];
        for (ProgressionMilestone milestone : ProgressionMilestone.MILESTONES) {
            for (int stage = milestone.firstStage(); stage <= milestone.lastStage(); stage++) {
                if (stagesCovered[stage]) {
                    findings.add(error(RiskTag.QUEST_TEXT_MISMATCH, "milestone:" + milestone.id(),
                            "Stage " + stage + " is assigned to more than one milestone.",
                            "Keep milestone stage bands disjoint."));
                }
                stagesCovered[stage] = true;
            }
            for (String requiredResearch : milestone.requiredResearch()) {
                if (!data.contains(requiredResearch)) {
                    findings.add(error(RiskTag.QUEST_TEXT_MISMATCH, "milestone:" + milestone.id(),
                            "Required research does not exist: " + requiredResearch,
                            "Use a registered research ID in the milestone contract."));
                    continue;
                }
                int stage = data.entry(requiredResearch).orElseThrow().stage();
                if (!milestone.containsStage(stage)) {
                    findings.add(error(RiskTag.QUEST_TEXT_MISMATCH, "milestone:" + milestone.id(),
                            "Required research is outside the milestone stage band: " + requiredResearch,
                            "Use a research entry inside the milestone stage range."));
                }
            }
            if (milestone.capability().isBlank() || milestone.throughput().isBlank()
                    || milestone.infrastructure().isBlank() || milestone.recovery().isBlank()) {
                findings.add(error(RiskTag.QUEST_TEXT_MISMATCH, "milestone:" + milestone.id(),
                        "Milestone is missing a player-facing capability, throughput, infrastructure or recovery target.",
                        "Complete all four milestone targets."));
            }
        }

        for (int stage = 1; stage <= 30; stage++) {
            final int currentStage = stage;
            if (!stagesCovered[stage]) {
                findings.add(error(RiskTag.QUEST_TEXT_MISMATCH, "milestone:stage_" + stage,
                        "Stage is not covered by a progression milestone.",
                        "Assign every stage to exactly one milestone."));
            }
            boolean hasStageMachine = data.orderedEntries().stream()
                    .anyMatch(entry -> entry.stageMachine() && entry.stage() == currentStage);
            if (!hasStageMachine) {
                findings.add(error(RiskTag.MISSING_SOURCE, "stage:" + stage,
                        "No stage-machine research exists for this stage.",
                        "Register a stage machine research entry before allowing this stage."));
            }
        }
    }

    private static void validateIntegrationLinks(List<Finding> findings) {
        Set<String> ids = new HashSet<>();
        for (IndustrialIntegrationLink.Link link : IndustrialIntegrationLink.LINKS) {
            String subject = "link:" + link.id();
            if (!ids.add(link.id())) {
                findings.add(error(RiskTag.QUEST_TEXT_MISMATCH, subject, "Duplicate industrial link ID.",
                        "Assign a unique industrial link ID."));
            }
            if (link.unlockStage() < link.sourceStage() || link.unlockStage() < link.destinationStage()) {
                findings.add(error(RiskTag.QUEST_TEXT_MISMATCH, subject,
                        "Link unlock stage is earlier than one of its dependent systems.",
                        "Set unlock stage to the highest dependent stage."));
            }
            if (link.processingTime() <= 0 || link.energyPerTick() < 0) {
                findings.add(error(RiskTag.RATIO_OUTLIER, subject,
                        "Link has invalid processing time or energy demand.",
                        "Use a positive processing time and non-negative energy demand."));
            }
            if (link.inputs().isEmpty() || link.outputs().isEmpty()) {
                findings.add(error(RiskTag.MISSING_SOURCE, subject,
                        "Link has no declared input or output endpoint.",
                        "Declare all route inputs and primary outputs."));
            }
            if (link.byproductPercent() < 0 || link.byproductPercent() > 100) {
                findings.add(error(RiskTag.RATIO_OUTLIER, subject,
                        "Byproduct percentage is outside 0-100.",
                        "Use a percentage in the inclusive 0-100 range."));
            }
            if (link.byproductPercent() > 0 && IndustrialIntegrationLink.recoveryRouteFor(link).isEmpty()) {
                findings.add(warning(RiskTag.DEAD_BYPRODUCT, subject,
                        "A byproduct is declared without a recovery or disposal route.",
                        "Add a lower-efficiency recovery loop or an explicit disposal endpoint."));
            }
            if (link.machineIds().isEmpty()) {
                findings.add(warning(RiskTag.JEI_HIDDEN, subject,
                        "No route catalyst machine is declared.",
                        "Declare the processing machine so JEI can identify the route catalyst."));
            }
            if (link.spiral().legacyComponents().size() < 2) {
                findings.add(error(RiskTag.QUEST_TEXT_MISMATCH, subject,
                        "Spiral contract has fewer than two legacy components.",
                        "Require two earlier-stage components in the retrofit contract."));
            }

            validateEndpoints(link, findings);
            validateRatio(link, findings);
        }
    }

    private static void validateRecipeArchetypes(List<Finding> findings) {
        for (String issue : RecipeArchetype.validateCatalog()) {
            findings.add(error(RiskTag.RECIPE_ARCHETYPE_GAP, "recipe_archetype_catalog", issue,
                    "Correct the recipe archetype definition before generating recipe coverage data."));
        }
        for (String issue : IndustrialRoute.validateCatalog()) {
            findings.add(error(RiskTag.RECIPE_ARCHETYPE_GAP, "industrial_route_catalog", issue,
                    "Assign every integration link to a compatible original UltraTech industrial route."));
        }
    }

    private static void validateEnergyLedger(List<Finding> findings) {
        BigInteger previousSupply = BigInteger.ZERO;
        boolean[] covered = new boolean[31];
        for (StageEnergyBudget budget : StageEnergyBudget.BUDGETS) {
            for (int stage = budget.firstStage(); stage <= budget.lastStage(); stage++) {
                if (covered[stage]) {
                    findings.add(error(RiskTag.ENERGY_BALANCE_GAP, "energy:" + budget.id(),
                            "Stage " + stage + " is covered by more than one energy budget.",
                            "Keep energy budget ranges disjoint."));
                }
                covered[stage] = true;
            }
            if (budget.recommendedSupplyIeu().multiply(BigInteger.valueOf(2L))
                    .compareTo(budget.peakLoadIeu().multiply(BigInteger.valueOf(5L))) < 0) {
                findings.add(error(RiskTag.ENERGY_BALANCE_GAP, "energy:" + budget.id(),
                        "Recommended supply is below the required 2.5x peak industrial load.",
                        "Increase the stage supply target or reduce the standard-unit load."));
            }
            if (previousSupply.signum() > 0 && budget.recommendedSupplyIeu()
                    .compareTo(previousSupply.multiply(BigInteger.TEN)) < 0) {
                findings.add(error(RiskTag.ENERGY_BALANCE_GAP, "energy:" + budget.id(),
                        "New energy generation target is below the required 10x step.",
                        "Increase the next stage's rated continuous energy target."));
            }
            previousSupply = budget.recommendedSupplyIeu();
        }
        for (int stage = 1; stage <= 30; stage++) {
            if (!covered[stage]) {
                findings.add(error(RiskTag.ENERGY_BALANCE_GAP, "energy:stage_" + stage,
                        "Stage has no standard industrial-unit energy budget.",
                        "Cover all stages with exactly one energy budget."));
            }
        }
        for (EnergyConversionProfile profile : EnergyConversionProfile.PROFILES) {
            if (profile.efficiencyPermille() >= 1_000) {
                findings.add(error(RiskTag.EXPLOIT_LOOP, "conversion:" + profile.id(),
                        "Energy conversion efficiency must remain below 100%.",
                        "Reduce the conversion efficiency and preserve a heat-loss outlet."));
            }
        }
        for (FuelProfile fuel : FuelProfile.PROFILES) {
            if (fuel.residueOutlet().isBlank()) {
                findings.add(error(RiskTag.DEAD_BYPRODUCT, "fuel:" + fuel.id(),
                        "Fuel profile has no residue outlet.", "Declare recovery, reuse, or disposal for fuel residue."));
            }
            if (fuel.id().contains("uranium") && fuel.carrier() != EnergyCarrier.NUCLEAR_FUEL) {
                findings.add(error(RiskTag.ENERGY_BALANCE_GAP, "fuel:" + fuel.id(),
                        "Nuclear fuel must use the nuclear-fuel carrier in the energy ledger.",
                        "Assign EnergyCarrier.NUCLEAR_FUEL to this fuel profile."));
            }
            if (fuel.id().contains("fusion") && fuel.carrier() != EnergyCarrier.FUSION_FUEL) {
                findings.add(error(RiskTag.ENERGY_BALANCE_GAP, "fuel:" + fuel.id(),
                        "Fusion fuel must use the fusion-fuel carrier in the energy ledger.",
                        "Assign EnergyCarrier.FUSION_FUEL to this fuel profile."));
            }
        }
    }

    private static void validateRouteVariants(ResearchData researchData, List<Finding> findings) {
        for (String issue : RouteVariant.validateCatalog()) {
            findings.add(error(RiskTag.ROUTE_VARIANT_GAP, "route_variant_catalog", issue,
                    "Define exactly two complementary variants with a shared output tag."));
        }
        for (RouteVariant variant : RouteVariant.VARIANTS) {
            IndustrialRoute route = IndustrialRoute.byId(variant.routeId()).orElse(null);
            if (route == null) {
                findings.add(error(RiskTag.ROUTE_VARIANT_GAP, "route_variant:" + variant.id(),
                        "Route variant references an unknown industrial route.",
                        "Use a registered IndustrialRoute ID."));
                continue;
            }
            if (variant.firstStage() < route.firstStage() || variant.lastStage() > route.lastStage()) {
                findings.add(error(RiskTag.ROUTE_VARIANT_GAP, "route_variant:" + variant.id(),
                        "Route variant stage range exceeds its industrial route.",
                        "Keep route-variant stages within the parent route."));
            }
            if (!researchData.contains(variant.researchId())) {
                findings.add(error(RiskTag.ROUTE_VARIANT_GAP, "route_variant:" + variant.id(),
                        "Route variant references missing research: " + variant.researchId(),
                        "Use an existing research ID as the route discovery gate."));
            }
        }
    }

    private static void validateRouteContracts(List<Finding> findings) {
        for (String issue : IndustrialRouteContract.validateCatalog()) {
            findings.add(error(RiskTag.ROUTE_CONTRACT_GAP, "industrial_route_contract", issue,
                    "Declare a matching consumer, operating, automation, recovery, and next-objective contract."));
        }
        for (IndustrialRoute route : IndustrialRoute.ROUTES) {
            IndustrialRouteContract contract = IndustrialRouteContract.forRoute(route.id()).orElse(null);
            if (contract == null) {
                continue;
            }
            if (contract.automationExit().equals(contract.batchBoundary())) {
                findings.add(error(RiskTag.ROUTE_CONTRACT_GAP, "industrial_route:" + route.id(),
                        "Automation exit duplicates the batch boundary.",
                        "Describe the machine or facility transition that ends manual repetition."));
            }
            if (contract.failureState().equals(contract.nextObjective())) {
                findings.add(error(RiskTag.ROUTE_CONTRACT_GAP, "industrial_route:" + route.id(),
                        "Failure state duplicates the next objective.",
                        "Keep recovery guidance distinct from the player-facing progression target."));
            }
        }
    }

    private static void validateMilestoneAcceptanceScenarios(List<Finding> findings) {
        for (String issue : MilestoneAcceptanceScenario.validateCatalog()) {
            findings.add(error(RiskTag.MILESTONE_ACCEPTANCE_GAP, "milestone_acceptance", issue,
                    "Define one route-backed success, failure, and recovery scenario for every milestone."));
        }
    }

    private static void validateRuntimeEnergyProfiles(List<Finding> findings) {
        boolean[] covered = new boolean[31];
        for (RuntimeEnergyProfile profile : RuntimeEnergyProfile.PROFILES) {
            for (int stage = profile.firstStage(); stage <= profile.lastStage(); stage++) {
                if (covered[stage]) {
                    findings.add(error(RiskTag.ENERGY_BALANCE_GAP, "runtime_energy:" + profile.id(),
                            "Stage " + stage + " is covered by more than one runtime generation profile.",
                            "Keep generation-profile stage bands disjoint."));
                }
                covered[stage] = true;
            }
            if (!isRegisteredItem(UltraTech.id(profile.machineId()))) {
                findings.add(error(RiskTag.ENERGY_BALANCE_GAP, "runtime_energy:" + profile.id(),
                        "Runtime generation profile references an unregistered machine: " + profile.machineId(),
                        "Use a registered machine item so the output claim remains JEI-traceable."));
            }
            if (profile.continuousOutputIeu().signum() <= 0
                    || profile.machinesFor(StageEnergyBudget.forStage(profile.firstStage())).signum() <= 0) {
                findings.add(error(RiskTag.ENERGY_BALANCE_GAP, "runtime_energy:" + profile.id(),
                        "Runtime generation profile cannot cover a positive industrial target.",
                        "Declare a positive native output and a valid player-facing energy carrier."));
            }
        }
        for (int stage = 1; stage <= 30; stage++) {
            if (!covered[stage]) {
                findings.add(error(RiskTag.ENERGY_BALANCE_GAP, "runtime_energy:stage_" + stage,
                        "Stage has no runtime generation profile.",
                        "Register one native generator or conversion-array profile for every stage band."));
            }
        }
    }

    private static void validateCoreFacilities(List<Finding> findings) {
        boolean[] covered = new boolean[31];
        for (CoreFacilityProfile facility : CoreFacilityProfile.FACILITIES) {
            for (int stage = facility.firstStage(); stage <= facility.lastStage(); stage++) {
                if (covered[stage]) {
                    findings.add(error(RiskTag.MANUAL_ROUTE_BLOCKER, "facility:" + facility.id(),
                            "Stage " + stage + " has more than one core-facility construction peak.",
                            "Keep the three-stage facility cadence disjoint."));
                }
                covered[stage] = true;
            }
            if (facility.legacyComponentA().equals(facility.legacyComponentB())) {
                findings.add(error(RiskTag.MANUAL_ROUTE_BLOCKER, "facility:" + facility.id(),
                        "Core facility requires the same legacy component twice.",
                        "Require two distinct prior-era components."));
            }
            if (facility.legacyComponentAStage() >= facility.firstStage()
                    || facility.legacyComponentBStage() >= facility.firstStage()) {
                findings.add(error(RiskTag.FACILITY_CONTRACT_GAP, "facility:" + facility.id(),
                        "Core facility declares a legacy component from its own or a later stage.",
                        "Keep both reused components in an earlier stage so the upgrade rewards prior infrastructure."));
            }
            if (facility.primaryRole() == null || facility.bottleneckRemoved().isBlank()
                    || facility.startupContract().isBlank() || facility.operatingConstraint().isBlank()
                    || facility.secondaryBenefit().isBlank()) {
                findings.add(error(RiskTag.FACILITY_CONTRACT_GAP, "facility:" + facility.id(),
                        "Core facility is missing its player-facing role, bottleneck, startup, operating, or benefit contract.",
                        "Declare the full facility packet so research, JEI and Tooltip guidance cannot drift."));
            }
            if (!hasKnownRecoveryOutlet(facility.recoveryOutlet())) {
                findings.add(error(RiskTag.FACILITY_CONTRACT_GAP, "facility:" + facility.id(),
                        "Core facility recovery outlet is not declared by a route, conversion, fuel, or variant: "
                                + facility.recoveryOutlet(),
                        "Connect the facility to a real recovery or controlled-disposal contract."));
            }
            validateFacilityItem(facility, "controller", facility.representativeController(), findings);
            validateFacilityItem(facility, "legacy_component_a", facility.legacyComponentA(), findings);
            validateFacilityItem(facility, "legacy_component_b", facility.legacyComponentB(), findings);
            try {
                EnergyCarrier.valueOf(facility.startupEnergyCarrier());
            } catch (IllegalArgumentException exception) {
                findings.add(error(RiskTag.ENERGY_BALANCE_GAP, "facility:" + facility.id(),
                        "Core facility references an unknown startup energy carrier: "
                                + facility.startupEnergyCarrier(),
                        "Use an EnergyCarrier enum ID so player-facing energy guidance can be generated."));
            }
        }
        for (int stage = 1; stage <= 30; stage++) {
            if (!covered[stage]) {
                findings.add(error(RiskTag.MANUAL_ROUTE_BLOCKER, "facility:stage_" + stage,
                        "Stage has no three-stage core facility assignment.",
                        "Assign every stage to one core facility."));
            }
        }
    }

    private static boolean hasKnownRecoveryOutlet(String outlet) {
        return IndustrialRoute.ROUTES.stream().anyMatch(route -> route.recoveryRoute().equals(outlet))
                || EnergyConversionProfile.PROFILES.stream()
                .anyMatch(profile -> profile.byproductOutlet().equals(outlet))
                || FuelProfile.PROFILES.stream().anyMatch(profile -> profile.residueOutlet().equals(outlet))
                || RouteVariant.VARIANTS.stream().anyMatch(variant -> variant.recoveryOutlet().equals(outlet)
                || variant.disposalOutlet().equals(outlet));
    }

    private static void validateFacilityItem(CoreFacilityProfile facility, String role, String itemId,
                                             List<Finding> findings) {
        ResourceLocation id = UltraTech.id(itemId);
        if (!isRegisteredItem(id)) {
            findings.add(error(RiskTag.MANUAL_ROUTE_BLOCKER, "facility:" + facility.id(),
                    "Core facility " + role + " is not a registered item: " + id,
                    "Use a real controller or legacy component so the factory roadmap stays JEI-traceable."));
        }
    }

    private static void validateBalanceProfiles(List<Finding> findings) {
        boolean[] covered = new boolean[31];
        int totalHours = 0;
        for (StageBalanceProfile profile : StageBalanceProfile.PROFILES) {
            totalHours += profile.targetHours();
            for (int stage = profile.firstStage(); stage <= profile.lastStage(); stage++) {
                if (covered[stage]) {
                    findings.add(error(RiskTag.STAGE_BUDGET_OUTLIER, "balance:" + profile.firstStage() + "-" + profile.lastStage(),
                            "Stage " + stage + " is covered by multiple stage balance profiles.",
                            "Keep stage balance ranges disjoint."));
                }
                covered[stage] = true;
            }
            if (profile.minimumFloPs() > profile.maximumFloPs()
                    || profile.minimumEnergyPerTick() > profile.maximumEnergyPerTick()) {
                findings.add(error(RiskTag.STAGE_BUDGET_OUTLIER, "balance:" + profile.firstStage() + "-" + profile.lastStage(),
                        "Balance profile has an inverted compute or energy range.",
                        "Keep profile minimums less than or equal to maximums."));
            }
        }
        for (int stage = 1; stage <= 30; stage++) {
            if (!covered[stage]) {
                findings.add(error(RiskTag.STAGE_BUDGET_OUTLIER, "balance:stage_" + stage,
                        "Stage has no balance profile.", "Cover every stage exactly once."));
            }
        }
        if (totalHours != 700) {
            findings.add(error(RiskTag.STAGE_BUDGET_OUTLIER, "balance:target_hours",
                    "Stage balance profiles total " + totalHours + " hours instead of 700.",
                    "Keep the six milestone targets aligned with the 700-hour progression plan."));
        }
    }

    private static void validateEndpoints(IndustrialIntegrationLink.Link link, List<Finding> findings) {
        for (IndustrialIntegrationLink.Endpoint endpoint : allEndpoints(link)) {
            if (isRegistered(endpoint)) {
                continue;
            }
            findings.add(warning(RiskTag.MISSING_SOURCE, "link:" + link.id(),
                    "Unregistered " + (endpoint.fluid() ? "fluid" : "item") + " endpoint: " + endpoint.id(),
                    endpoint.fluid()
                            ? "Register source, flowing fluid, liquid block, bucket and fluid capability support."
                            : "Register a stackable item, model, localization and item capability support."));
        }
    }

    private static void validateRatio(IndustrialIntegrationLink.Link link, List<Finding> findings) {
        int itemInput = link.inputs().stream().filter(endpoint -> !endpoint.fluid())
                .mapToInt(IndustrialIntegrationLink.Endpoint::amount).sum();
        int itemOutput = link.outputs().stream().filter(endpoint -> !endpoint.fluid())
                .mapToInt(IndustrialIntegrationLink.Endpoint::amount).sum();
        int fluidInput = link.inputs().stream().filter(IndustrialIntegrationLink.Endpoint::fluid)
                .mapToInt(IndustrialIntegrationLink.Endpoint::amount).sum();
        int fluidOutput = link.outputs().stream().filter(IndustrialIntegrationLink.Endpoint::fluid)
                .mapToInt(IndustrialIntegrationLink.Endpoint::amount).sum();

        checkRatio(link, "item", itemInput, itemOutput, findings);
        checkRatio(link, "fluid", fluidInput, fluidOutput, findings);
    }

    private static void checkRatio(IndustrialIntegrationLink.Link link, String kind, int input, int output,
                                   List<Finding> findings) {
        if (input == 0 || output == 0) {
            return;
        }
        double ratio = (double) output / input;
        if (ratio > 5.0D || ratio < 0.1D) {
            findings.add(warning(RiskTag.RATIO_OUTLIER, "link:" + link.id(),
                    kind + " output/input ratio is " + String.format(java.util.Locale.ROOT, "%.2f", ratio) + ".",
                    "Confirm the batch explanation and encode any intended loss or compression in the route description."));
        }
    }

    private static void validateStageBudgets(ResearchData data, List<Finding> findings) {
        for (int stage = 5; stage <= 30; stage++) {
            int currentStage = stage;
            String mainlineId = UltraResearchCatalog.forStage(stage).id();
            StageResearchPlan.ComputeAllocation allocation = StageResearchPlan.computeAllocationFor(stage);
            BigInteger expected = allocation.mainline().add(allocation.branchOne()).add(allocation.branchTwo());
            List<UltraResearchCatalog.ResearchEntry> mandatory = data.orderedEntries().stream()
                    .filter(entry -> entry.stage() == currentStage
                            && (entry.id().equals(mainlineId) || entry.branchSlot() > 0))
                    .toList();
            BigInteger actual = mandatory.stream().map(UltraResearchCatalog.ResearchEntry::computeCost)
                    .reduce(BigInteger.ZERO, BigInteger::add);
            if (mandatory.size() != 3 || !actual.equals(expected)
                    || !UltraResearchCatalog.forStage(stage).computeCost().equals(allocation.mainline())) {
                findings.add(error(RiskTag.STAGE_BUDGET_OUTLIER, "stage:" + stage,
                        "Runtime mandatory research costs do not match the shared 50/25/25 stage budget.",
                        "Use ResearchEntry.computeCost for both terminal execution and generated research data."));
            }
        }
        Map<Integer, BigInteger> computeByStage = new LinkedHashMap<>();
        Map<Integer, Integer> pointsByStage = new LinkedHashMap<>();
        for (UltraResearchCatalog.ResearchEntry entry : data.orderedEntries()) {
            computeByStage.merge(entry.stage(), entry.minimumComputePerTick(),
                    (left, right) -> left.compareTo(right) >= 0 ? left : right);
            pointsByStage.merge(entry.stage(), entry.researchPoints(), Math::max);
        }

        BigInteger previousCompute = BigInteger.valueOf(-1L);
        int previousPoints = -1;
        for (int stage = 1; stage <= 30; stage++) {
            BigInteger compute = computeByStage.getOrDefault(stage, BigInteger.ZERO);
            int points = pointsByStage.getOrDefault(stage, 0);
            BigInteger expectedCompute = StageBalanceProfile.researchMinimumFloPsFor(stage);
            if (compute.compareTo(previousCompute) < 0) {
                findings.add(error(RiskTag.STAGE_BUDGET_OUTLIER, "stage:" + stage,
                        "Minimum FloPS decreases relative to the preceding stage.",
                        "Keep stage compute budgets monotonic."));
            }
            if (points < previousPoints) {
                findings.add(error(RiskTag.STAGE_BUDGET_OUTLIER, "stage:" + stage,
                        "Research point budget decreases relative to the preceding stage.",
                        "Keep stage research budgets monotonic."));
            }
            if (!compute.equals(expectedCompute)) {
                findings.add(error(RiskTag.STAGE_BUDGET_OUTLIER, "stage:" + stage,
                        "Research minimum-FloPS requirement differs from the stage gate.",
                        "Generate research compute requirements from StageBalanceProfile.researchMinimumFloPsFor."));
            }
            previousCompute = compute;
            previousPoints = points;
        }
    }

    private static void validateResearchPersistence(List<Finding> findings) {
        UUID auditPlayer = UUID.fromString("00000000-0000-0000-0000-000000000001");
        PlayerResearchSavedData before = new PlayerResearchSavedData();
        PlayerResearchSavedData.PlayerResearch original = before.getOrCreate(auditPlayer);
        original.setUnlockedStage(17);
        original.unlockKnowledge("stage_17:progression_audit");
        original.unlockBlueprint("theory_neutron_33");

        CompoundTag serialized = before.save(new CompoundTag());
        PlayerResearchSavedData after = PlayerResearchSavedData.load(serialized);
        PlayerResearchSavedData.PlayerResearch restored = after.getOrCreate(auditPlayer);
        boolean retained = restored.unlockedStage() == 17
                && restored.knows("stage_17:progression_audit")
                && restored.hasResearchedBlueprint("theory_neutron_33");
        if (!retained) {
            findings.add(error(RiskTag.RESTART_STATE_RISK, "player_research_saved_data",
                    "Stage, knowledge, or blueprint progress failed the SavedData round-trip check.",
                    "Persist all player research fields in save() and restore them in load()."));
        }

        CompoundTag legacy = new CompoundTag();
        ListTag players = new ListTag();
        CompoundTag player = new CompoundTag();
        player.putUUID("uuid", auditPlayer);
        player.putInt("unlockedStage", 17);
        player.putString("computeStored", "64");
        player.putString("computeCapacity", "128");
        ListTag legacyKnowledge = new ListTag();
        legacyKnowledge.add(net.minecraft.nbt.StringTag.valueOf("stage_17:progression_audit"));
        player.put("knowledge", legacyKnowledge);
        players.add(player);
        legacy.put("players", players);
        PlayerResearchSavedData.PlayerResearch migrated = PlayerResearchSavedData.load(legacy).getOrCreate(auditPlayer);
        if (migrated.unlockedStage() != 17 || !migrated.knows("stage_17:progression_audit")
                || migrated.computeStored().longValue() != 64L) {
            findings.add(error(RiskTag.MIGRATION_RISK, "player_research_saved_data",
                    "Legacy player research fields did not migrate to the current schema.",
                    "Keep legacy field aliases until the next major save-format version."));
        }
    }

    private static void validateBlueprintPersistence(List<Finding> findings) {
        UUID auditPlayer = UUID.fromString("00000000-0000-0000-0000-000000000002");
        PlayerBlueprintData before = new PlayerBlueprintData();
        before.getOrCreate(auditPlayer).start("large_blast_furnace", 200, "iron_plate:8", "water:500");
        CompoundTag serialized = before.save(new CompoundTag());
        PlayerBlueprintData.BlueprintProgress restored = PlayerBlueprintData.load(serialized).getOrCreate(auditPlayer);
        if (!"large_blast_furnace".equals(restored.activeBlueprintId()) || restored.remainingTicks() != 200) {
            findings.add(error(RiskTag.RESTART_STATE_RISK, "player_blueprint_saved_data",
                    "Active blueprint progress failed the SavedData round-trip check.",
                    "Persist blueprint IDs, remaining ticks and cached inputs in save() and load()."));
        }

        CompoundTag legacy = new CompoundTag();
        ListTag players = new ListTag();
        CompoundTag player = new CompoundTag();
        player.putUUID("uuid", auditPlayer);
        player.putString("activeBlueprint", "large_blast_furnace");
        player.putInt("researchProgress", 25);
        player.putInt("remainingTicks", 150);
        player.putString("cachedItems", "iron_plate:8");
        player.putString("cachedFluids", "water:500");
        players.add(player);
        legacy.put("players", players);
        PlayerBlueprintData.BlueprintProgress migrated = PlayerBlueprintData.load(legacy).getOrCreate(auditPlayer);
        if (!"large_blast_furnace".equals(migrated.activeBlueprintId()) || migrated.remainingTicks() != 150) {
            findings.add(error(RiskTag.MIGRATION_RISK, "player_blueprint_saved_data",
                    "Legacy blueprint progress did not migrate to the current schema.",
                    "Keep legacy blueprint field aliases until the next major save-format version."));
        }
    }

    private static List<IndustrialIntegrationLink.Endpoint> allEndpoints(IndustrialIntegrationLink.Link link) {
        List<IndustrialIntegrationLink.Endpoint> endpoints = new ArrayList<>(link.inputs());
        endpoints.addAll(link.outputs());
        return endpoints;
    }

    private static boolean isRegistered(IndustrialIntegrationLink.Endpoint endpoint) {
        return endpoint.fluid()
                ? ForgeRegistries.FLUIDS.containsKey(endpoint.id())
                : ForgeRegistries.ITEMS.containsKey(endpoint.id());
    }

    private static boolean isRegisteredItem(ResourceLocation id) {
        return ForgeRegistries.ITEMS.containsKey(id);
    }

    private static Finding error(RiskTag tag, String subject, String message, String remediation) {
        return new Finding(Severity.ERROR, tag, subject, message, remediation);
    }

    private static Finding warning(RiskTag tag, String subject, String message, String remediation) {
        return new Finding(Severity.WARNING, tag, subject, message, remediation);
    }

    public record Finding(Severity severity, RiskTag riskTag, String subject, String message, String remediation) {
        public Finding {
            Objects.requireNonNull(severity, "severity");
            Objects.requireNonNull(riskTag, "riskTag");
            Objects.requireNonNull(subject, "subject");
            Objects.requireNonNull(message, "message");
            Objects.requireNonNull(remediation, "remediation");
        }
    }

    public record Report(int researchCount, int linkCount, int milestoneCount, List<Finding> findings) {
        public Report {
            findings = List.copyOf(findings);
        }

        public boolean hasHardFailures() {
            return findings.stream().anyMatch(finding -> finding.severity() == Severity.ERROR);
        }

        public Map<RiskTag, Long> countByRisk() {
            Map<RiskTag, Long> counts = new EnumMap<>(RiskTag.class);
            for (RiskTag tag : RiskTag.values()) {
                counts.put(tag, findings.stream().filter(finding -> finding.riskTag() == tag).count());
            }
            return counts;
        }

        public void log(Logger logger) {
            Map<RiskTag, Long> counts = countByRisk();
            logger.info("UltraTech progression audit: {} research entries, {} integration links, {} milestones, {} findings.",
                    researchCount, linkCount, milestoneCount, findings.size());
            for (RiskTag tag : RiskTag.values()) {
                long count = counts.getOrDefault(tag, 0L);
                if (count > 0L) {
                    logger.warn("UltraTech progression audit risk {}: {} finding(s).", tag.id(), count);
                }
            }
            findings.stream()
                    .filter(finding -> finding.severity() == Severity.ERROR)
                    .forEach(finding -> logger.error("[{}] {}: {}",
                            finding.riskTag().id(), finding.subject(), finding.message()));
        }
    }
}
