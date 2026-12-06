param(
    [string]$Root = (Resolve-Path (Join-Path $PSScriptRoot "..")),
    [string]$StudyRoot = "$env:USERPROFILE\.codex\modpack-study",
    [switch]$RequireExternalRegistry
)

$ErrorActionPreference = "Stop"
. (Join-Path $Root "scripts\modpack-study-catalog.ps1")

$expectedCounts = [ordered]@{
    gregtech_longform = 35
    factory_automation = 20
    expert_crossmod = 15
    hard_survival = 10
    sky_resource_constrained = 10
    space_endgame = 10
}
$validArchetypes = @(
    "raw_material_preparation", "mineral_beneficiation", "metal_smelting", "standard_components",
    "steam_cycle", "biofuel_biorefinery", "petrochemical_cracking", "chlor_alkali_polymer",
    "industrial_gas_synthesis", "precision_materials", "cryogenic_superconducting", "nuclear_fuel_cycle",
    "multiblock_startup", "endgame_materials", "ae2_factory_network", "domain_infusion",
    "avaritia_terminal_synthesis", "circular_recovery"
)
$validRoutes = @(
    "ae2_factory_fabric", "biobased_industry", "circular_reclamation", "cosmic_materials",
    "cryogenic_field_infrastructure", "electrochemical_polymer", "gas_and_catalyst",
    "large_scale_infrastructure", "mechanical_foundation", "mineral_to_metal", "nuclear_material_cycle",
    "petrochemical_platform", "precision_campus", "standard_parts_backbone", "terminal_compression",
    "thermal_logistics", "three_domain_infusion"
)
$allowedSourceHosts = @("github.com", "modrinth.com", "www.mcmod.cn")

$samples = @(Get-UltraTechModpackStudyCatalog)
$errors = [System.Collections.Generic.List[string]]::new()
if ($samples.Count -ne 100) {
    $errors.Add("Expected exactly 100 samples, found $($samples.Count).")
}
foreach ($category in $expectedCounts.Keys) {
    $actual = @($samples | Where-Object category -eq $category).Count
    if ($actual -ne $expectedCounts[$category]) {
        $errors.Add("Category $category expected $($expectedCounts[$category]), found $actual.")
    }
}
foreach ($duplicate in @($samples | Group-Object id | Where-Object Count -gt 1)) {
    $errors.Add("Duplicate sample ID: $($duplicate.Name)")
}
foreach ($sample in $samples) {
    foreach ($property in @("id", "name", "source", "source_kind", "collection_mode", "evidence_grade", "study_status", "study_lens")) {
        if ([string]::IsNullOrWhiteSpace([string]$sample.$property)) {
            $errors.Add("$($sample.id): missing $property.")
        }
    }
    if ($sample.source -notmatch '^https://') {
        $errors.Add("$($sample.id): source must use HTTPS.")
    }
    if ($allowedSourceHosts -notcontains ([uri]$sample.source).Host.ToLowerInvariant()) {
        $errors.Add("$($sample.id): source host is outside the approved MCMod/GitHub/Modrinth set.")
    }
    if ($sample.study_status -match 'pending') {
        $errors.Add("$($sample.id): pending study statuses are not allowed.")
    }
    foreach ($field in @("progression_pattern", "recipe_pattern", "ux_pattern", "failure_pattern", "adopted_rule", "rejected_rule")) {
        if ([string]::IsNullOrWhiteSpace([string]$sample.original_summary.$field)) {
            $errors.Add("$($sample.id): missing original_summary.$field.")
        }
    }
    if (@($sample.ultratech_mapping.stage_band).Count -ne 2) {
        $errors.Add("$($sample.id): stage_band must contain a start and end stage.")
    }
    foreach ($stage in @($sample.ultratech_mapping.stage_band)) {
        if ([int]$stage -lt 1 -or [int]$stage -gt 30) {
            $errors.Add("$($sample.id): stage $stage is outside UltraTech stages 1-30.")
        }
    }
    foreach ($archetype in @($sample.ultratech_mapping.recipe_archetypes)) {
        if ($validArchetypes -notcontains $archetype) {
            $errors.Add("$($sample.id): invalid recipe archetype $archetype.")
        }
    }
    foreach ($route in @($sample.ultratech_mapping.industrial_routes)) {
        if ($validRoutes -notcontains $route) {
            $errors.Add("$($sample.id): invalid industrial route $route.")
        }
    }
    if (@($sample.ultratech_mapping.acceptance_milestones).Count -eq 0) {
        $errors.Add("$($sample.id): no acceptance milestone mapping.")
    }
}

if ($RequireExternalRegistry) {
    $registryPath = Join-Path $StudyRoot "sample_registry.json"
    if (-not (Test-Path -LiteralPath $registryPath)) {
        $errors.Add("Missing external study registry: $registryPath")
    } else {
        $registry = Get-Content -LiteralPath $registryPath -Raw | ConvertFrom-Json
        $registrySamples = @($registry.samples)
        if ($registrySamples.Count -ne 100) {
            $errors.Add("External registry expected 100 samples, found $($registrySamples.Count).")
        }
        if (@($registrySamples | Where-Object { $_.study_status -match 'pending' }).Count -gt 0) {
            $errors.Add("External registry contains pending samples.")
        }
        foreach ($sample in @($registrySamples | Where-Object { $_.collection_status -eq "sparse_metadata_collected" })) {
            if ([string]::IsNullOrWhiteSpace([string]$sample.source_revision) -or $sample.source_revision -notmatch '^[0-9a-f]{40}$') {
                $errors.Add("$($sample.id): sparse metadata collection is missing a pinned Git revision.")
            }
        }
    }
}

Write-Host "Modpack study catalog: $($samples.Count) samples."
foreach ($category in $expectedCounts.Keys) {
    Write-Host ("  {0}: {1}" -f $category, @($samples | Where-Object category -eq $category).Count)
}
if ($errors.Count -gt 0) {
    $errors | ForEach-Object { Write-Host $_ -ForegroundColor Red }
    exit 1
}
Write-Host "Modpack study catalog validation passed: 100 profiled samples, exact category quotas, and valid UltraTech mappings." -ForegroundColor Green
