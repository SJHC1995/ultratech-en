package com.halfsword.ultratech.content;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.ArrayList;
import java.util.stream.Collectors;

/**
 * Competing industrial routes use shared tags for source tracing. Solid
 * materials are runtime-substitutable; fluid routes remain physically distinct
 * and are presented as parallel supply choices instead of mixed ingredients.
 * Their signature byproducts become optional late-game efficiency bonuses.
 */
public record RouteVariant(
        String id,
        String routeId,
        VariantKind kind,
        int firstStage,
        int lastStage,
        String sourceSummary,
        String consumerSummary,
        String primaryOutputTag,
        String signatureByproduct,
        String recoveryOutlet,
        String disposalOutlet,
        int processingTimeMultiplierPermille,
        int energyMultiplierPermille,
        int complementBonusPercent,
        String researchId,
        EndpointKind outputKind,
        List<String> representativeRecipeIds,
        List<String> producedEndpointIds
) {
    public enum VariantKind {
        CAPITAL_PURITY,
        RESOURCE_CIRCULAR
    }

    public enum EndpointKind {
        ITEM,
        FLUID
    }

    public static final List<RouteVariant> VARIANTS = variants();

    private static final Map<String, List<RouteVariant>> BY_ROUTE = VARIANTS.stream()
            .collect(Collectors.groupingBy(RouteVariant::routeId));

    public RouteVariant {
        if (id.isBlank() || routeId.isBlank() || firstStage < 1 || lastStage > 30 || firstStage > lastStage
                || sourceSummary.isBlank() || consumerSummary.isBlank() || primaryOutputTag.isBlank()
                || signatureByproduct.isBlank() || recoveryOutlet.isBlank() || disposalOutlet.isBlank()
                || processingTimeMultiplierPermille <= 0 || energyMultiplierPermille <= 0
                || complementBonusPercent != 20 || researchId.isBlank() || outputKind == null
                || representativeRecipeIds == null || representativeRecipeIds.isEmpty()
                || producedEndpointIds == null || producedEndpointIds.isEmpty()) {
            throw new IllegalArgumentException("Invalid route variant: " + id);
        }
        representativeRecipeIds = List.copyOf(representativeRecipeIds);
        producedEndpointIds = List.copyOf(producedEndpointIds);
    }

    public static List<RouteVariant> forRoute(String routeId) {
        return BY_ROUTE.getOrDefault(routeId, List.of());
    }

    public static Optional<RouteVariant> byId(String id) {
        return VARIANTS.stream().filter(variant -> variant.id().equals(id)).findFirst();
    }

    public boolean supportsRuntimeSubstitution() {
        return outputKind == EndpointKind.ITEM;
    }

    public static List<String> validateCatalog() {
        List<String> issues = new ArrayList<>();
        for (Map.Entry<String, List<RouteVariant>> entry : BY_ROUTE.entrySet()) {
            List<RouteVariant> variants = entry.getValue();
            if (variants.size() != 2
                    || variants.stream().map(RouteVariant::kind).distinct().count() != 2
                    || variants.stream().map(RouteVariant::primaryOutputTag).distinct().count() != 1
                    || variants.stream().map(RouteVariant::outputKind).distinct().count() != 1) {
                issues.add("Route variants must contain one shared-output capital route and one resource route: "
                        + entry.getKey());
                continue;
            }
            for (RouteVariant variant : variants) {
                if (variant.representativeRecipeIds().stream().anyMatch(String::isBlank)
                        || variant.producedEndpointIds().stream().anyMatch(String::isBlank)) {
                    issues.add("Route variant declares a blank recipe or endpoint: " + variant.id());
                }
            }
        }
        return List.copyOf(issues);
    }

    private static List<RouteVariant> pair(String id, String routeId, int firstStage, int lastStage,
                                           String source, String consumer, String outputTag, String byproduct,
                                           String recovery, String disposal, String researchId, EndpointKind outputKind,
                                           List<String> capitalRecipes, List<String> capitalOutputs,
                                           List<String> resourceRecipes, List<String> resourceOutputs) {
        return List.of(
                new RouteVariant(id + "_capital", routeId, VariantKind.CAPITAL_PURITY, firstStage, lastStage,
                        source, consumer, outputTag, byproduct, recovery, disposal, 850, 1_150, 20, researchId,
                        outputKind, capitalRecipes, capitalOutputs),
                new RouteVariant(id + "_resource", routeId, VariantKind.RESOURCE_CIRCULAR, firstStage, lastStage,
                        source, consumer, outputTag, byproduct, recovery, disposal, 1_150, 850, 20, researchId,
                        outputKind, resourceRecipes, resourceOutputs)
        );
    }

    private static List<RouteVariant> variants() {
        List<RouteVariant> values = new ArrayList<>();
        values.addAll(pair("mineral", "mineral_to_metal", 3, 10, "ore concentrate", "metal and standard parts",
                "ultratech:route_materials/mineral_feed", "slag", "tailings_to_ceramic_or_recovery",
                "inert_tailings_storage", "high_pressure_boiler", EndpointKind.ITEM,
                List.of("iron_ingot_from_smelting_raw_iron"), List.of("minecraft:iron_ingot"),
                List.of("industrial_loops/metal_recovery/iron_remelt"), List.of("minecraft:iron_ingot")));
        values.addAll(pair("fuel", "biobased_industry", 7, 12, "biomass or petroleum feed", "combustion and chemical heat",
                "ultratech:route_materials/fuel_feed", "glycerol_or_off_gas", "generation_or_scrubbing",
                "controlled_flare_stack", "piston_combustion_engine", EndpointKind.FLUID,
                List.of("industrial_process/petroleum/atmospheric_diesel"), List.of("ultratech:petroleum_diesel"),
                List.of("industrial_process/oil_palm/biodiesel"), List.of("ultratech:palm_biodiesel")));
        values.addAll(pair("polymer", "electrochemical_polymer", 12, 18, "bio-resin or chlor-alkali olefin", "seals, cable and casing polymer",
                "ultratech:route_materials/polymer_feed", "reclaim_pellet", "polymer_regrind",
                "polymer_disposal", "thermoelectric_generator", EndpointKind.ITEM,
                List.of("industrial_process/petroleum/polyethylene"), List.of("ultratech:polyethylene_pellet_petro"),
                List.of("industrial_process/sorghum/polyethylene_pellet"), List.of("ultratech:polyethylene_pellet")));
        values.addAll(pair("process_gas", "gas_and_catalyst", 14, 20, "air separation or recovered off-gas", "ammonia, inert gas and catalyst service",
                "ultratech:route_materials/process_gas_feed", "spent_catalyst", "catalyst_regeneration",
                "gas_scrubbing", "ac_substation_tower", EndpointKind.FLUID,
                List.of("industrial_process/midgame/industrial_gases/industrial_air_compressor"),
                List.of("ultratech:dry_compressed_air"),
                List.of("industrial_process/midgame/industrial_gases/carbon_dioxide_reclaimer"),
                List.of("ultratech:high_purity_carbon_dioxide")));
        values.addAll(pair("high_purity", "precision_campus", 16, 22, "wet chemistry or vacuum thermal feed", "semiconductor and precision component",
                "ultratech:route_materials/high_purity_feed", "low_purity_reject", "reject_material_recovery",
                "shielded_storage", "solar_thermal_collector", EndpointKind.ITEM,
                List.of("industrial_process/nonmetallic/high_purity_graphite"), List.of("ultratech:high_purity_graphite"),
                List.of("industrial_process/route_variants/high_purity/nano_carbon_recovery"),
                List.of("ultratech:high_purity_graphite")));
        values.addAll(pair("terminal", "cosmic_materials", 26, 30, "high-energy reaction or reclaimed exotic waste", "terminal material and feedback retrofit",
                "ultratech:route_materials/terminal_feed", "exotic_fragment", "exotic_waste_reclaim",
                "terminal_sealing", "strange_matter_compressor", EndpointKind.ITEM,
                List.of("industrial_process/integration_v/core/terminal_preform"), List.of("ultratech:terminal_preform"),
                List.of("industrial_process/route_variants/terminal/reclaimed_preform"),
                List.of("ultratech:terminal_preform")));
        return List.copyOf(values);
    }
}
