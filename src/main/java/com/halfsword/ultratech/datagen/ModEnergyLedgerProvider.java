package com.halfsword.ultratech.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.content.CoreFacilityProfile;
import com.halfsword.ultratech.content.EnergyCarrier;
import com.halfsword.ultratech.content.EnergyConversionProfile;
import com.halfsword.ultratech.content.FuelProfile;
import com.halfsword.ultratech.content.RouteVariant;
import com.halfsword.ultratech.content.RuntimeEnergyProfile;
import com.halfsword.ultratech.content.StageEnergyBudget;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;

import java.util.concurrent.CompletableFuture;

/** Exports the authoritative internal energy and route-variant ledger. */
public final class ModEnergyLedgerProvider implements DataProvider {
    private final PackOutput.PathProvider pathProvider;

    public ModEnergyLedgerProvider(PackOutput output) {
        pathProvider = output.createPathProvider(PackOutput.Target.DATA_PACK, "progression_audit");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        return DataProvider.saveStable(output, serialize(), pathProvider.json(UltraTech.id("energy_ledger")));
    }

    @Override
    public String getName() {
        return "UltraTech energy and route ledger";
    }

    private static JsonObject serialize() {
        JsonObject root = new JsonObject();
        root.addProperty("schema_version", 3);
        root.addProperty("internal_unit", "IEU");
        root.addProperty("player_visible_unit_policy", "preserve_native_units");
        root.addProperty("supply_margin", "2.5x_peak");
        root.addProperty("normal_load_percent", StageEnergyBudget.NORMAL_LOAD_PERCENT);
        root.addProperty("minimum_buffer_ticks", StageEnergyBudget.BUFFER_TICKS);

        JsonArray carriers = new JsonArray();
        for (EnergyCarrier carrier : EnergyCarrier.VALUES) {
            JsonObject value = new JsonObject();
            value.addProperty("id", carrier.id());
            value.addProperty("display_unit", carrier.displayUnit());
            value.addProperty("ieu_per_unit", carrier.ieuPerUnit());
            carriers.add(value);
        }
        root.add("carriers", carriers);

        JsonArray conversions = new JsonArray();
        for (EnergyConversionProfile profile : EnergyConversionProfile.PROFILES) {
            JsonObject value = new JsonObject();
            value.addProperty("id", profile.id());
            value.addProperty("first_stage", profile.firstStage());
            value.addProperty("input", profile.input().id());
            value.addProperty("output", profile.output().id());
            value.addProperty("efficiency_permille", profile.efficiencyPermille());
            value.addProperty("cooling_requirement", profile.coolingRequirement());
            value.addProperty("byproduct_outlet", profile.byproductOutlet());
            conversions.add(value);
        }
        root.add("conversions", conversions);

        JsonArray fuels = new JsonArray();
        for (FuelProfile profile : FuelProfile.PROFILES) {
            JsonObject value = new JsonObject();
            value.addProperty("id", profile.id());
            value.addProperty("first_stage", profile.firstStage());
            value.addProperty("carrier", profile.carrier().id());
            value.addProperty("ieu_per_unit", profile.ieuPerUnit());
            value.addProperty("source_route", profile.sourceRoute());
            value.addProperty("residue_outlet", profile.residueOutlet());
            fuels.add(value);
        }
        root.add("fuel_profiles", fuels);

        JsonArray budgets = new JsonArray();
        for (StageEnergyBudget budget : StageEnergyBudget.BUDGETS) {
            JsonObject value = new JsonObject();
            value.addProperty("id", budget.id());
            value.addProperty("first_stage", budget.firstStage());
            value.addProperty("last_stage", budget.lastStage());
            value.addProperty("process_load_ieu", budget.processLoadIeu());
            value.addProperty("logistics_load_ieu", budget.logisticsLoadIeu());
            value.addProperty("recovery_load_ieu", budget.recoveryLoadIeu());
            value.addProperty("utility_load_ieu", budget.utilityLoadIeu());
            value.addProperty("peak_load_ieu", budget.peakLoadIeu());
            value.addProperty("recommended_supply_ieu", budget.recommendedSupplyIeu());
            value.addProperty("nominal_supply_ieu", budget.nominalSupplyIeu());
            value.addProperty("minimum_buffer_ieu", budget.minimumBufferIeu());
            budgets.add(value);
        }
        root.add("stage_budgets", budgets);

        JsonArray runtimeProfiles = new JsonArray();
        for (RuntimeEnergyProfile profile : RuntimeEnergyProfile.PROFILES) {
            StageEnergyBudget budget = StageEnergyBudget.forStage(profile.firstStage());
            JsonObject value = new JsonObject();
            value.addProperty("id", profile.id());
            value.addProperty("first_stage", profile.firstStage());
            value.addProperty("last_stage", profile.lastStage());
            value.addProperty("machine", profile.machineId());
            value.addProperty("output_carrier", profile.outputCarrier().id());
            value.addProperty("rated_output_per_machine", profile.ratedOutputPerMachine());
            value.addProperty("rated_output_ieu_per_machine", profile.ratedOutputIeu());
            value.addProperty("availability_permille", profile.availabilityPermille());
            value.addProperty("continuous_equivalent_output_per_machine",
                    profile.continuousEquivalentOutputPerMachine());
            value.addProperty("continuous_output_ieu_per_machine", profile.continuousOutputIeu());
            value.addProperty("machines_for_recommended_supply", profile.machinesFor(budget));
            value.addProperty("runtime_source", profile.runtimeSource());
            value.addProperty("operating_contract", profile.operatingContract());
            runtimeProfiles.add(value);
        }
        root.add("runtime_generation_profiles", runtimeProfiles);

        JsonArray variants = new JsonArray();
        for (RouteVariant variant : RouteVariant.VARIANTS) {
            JsonObject value = new JsonObject();
            value.addProperty("id", variant.id());
            value.addProperty("route", variant.routeId());
            value.addProperty("kind", variant.kind().name().toLowerCase(java.util.Locale.ROOT));
            value.addProperty("first_stage", variant.firstStage());
            value.addProperty("last_stage", variant.lastStage());
            value.addProperty("source", variant.sourceSummary());
            value.addProperty("consumer", variant.consumerSummary());
            value.addProperty("primary_output_tag", variant.primaryOutputTag());
            value.addProperty("signature_byproduct", variant.signatureByproduct());
            value.addProperty("recovery_outlet", variant.recoveryOutlet());
            value.addProperty("disposal_outlet", variant.disposalOutlet());
            value.addProperty("processing_time_multiplier_permille", variant.processingTimeMultiplierPermille());
            value.addProperty("energy_multiplier_permille", variant.energyMultiplierPermille());
            value.addProperty("complement_bonus_percent", variant.complementBonusPercent());
            value.addProperty("research", variant.researchId());
            value.addProperty("output_kind", variant.outputKind().name().toLowerCase(java.util.Locale.ROOT));
            value.addProperty("runtime_substitution", variant.supportsRuntimeSubstitution());
            JsonArray recipes = new JsonArray();
            variant.representativeRecipeIds().forEach(recipes::add);
            value.add("representative_recipes", recipes);
            JsonArray endpoints = new JsonArray();
            variant.producedEndpointIds().forEach(endpoints::add);
            value.add("produced_endpoints", endpoints);
            variants.add(value);
        }
        root.add("route_variants", variants);

        JsonArray facilities = new JsonArray();
        for (CoreFacilityProfile facility : CoreFacilityProfile.FACILITIES) {
            JsonObject value = new JsonObject();
            value.addProperty("id", facility.id());
            value.addProperty("first_stage", facility.firstStage());
            value.addProperty("last_stage", facility.lastStage());
            value.addProperty("representative_controller", facility.representativeController());
            value.addProperty("capability", facility.capability());
            value.addProperty("legacy_component_a", facility.legacyComponentA());
            value.addProperty("legacy_component_a_stage", facility.legacyComponentAStage());
            value.addProperty("legacy_component_b", facility.legacyComponentB());
            value.addProperty("legacy_component_b_stage", facility.legacyComponentBStage());
            value.addProperty("startup_energy_carrier", facility.startupEnergyCarrier());
            value.addProperty("recovery_outlet", facility.recoveryOutlet());
            value.addProperty("primary_role", facility.primaryRole().id());
            value.addProperty("bottleneck_removed", facility.bottleneckRemoved());
            value.addProperty("startup_contract", facility.startupContract());
            value.addProperty("operating_constraint", facility.operatingConstraint());
            value.addProperty("secondary_benefit", facility.secondaryBenefit());
            facilities.add(value);
        }
        root.add("core_facilities", facilities);
        return root;
    }
}
