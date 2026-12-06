param(
    [string]$Root = (Resolve-Path (Join-Path $PSScriptRoot "..")),
    [switch]$FailOnWarnings
)

$ErrorActionPreference = "Stop"

$coveragePath = Join-Path $Root "src/generated/resources/data/ultratech/progression_audit/recipe_archetype_coverage.json"
if (-not (Test-Path -LiteralPath $coveragePath)) {
    Write-Host "Missing recipe archetype coverage: $coveragePath" -ForegroundColor Red
    Write-Host "Run .\gradlew.bat runData before this validation."
    exit 1
}

$coverage = Get-Content -LiteralPath $coveragePath -Raw | ConvertFrom-Json
$archetypes = @($coverage.archetypes)
$findings = @($coverage.findings)
$uncovered = @($archetypes | Where-Object { $_.classified_recipe_count -eq 0 -and $_.id -ne "general_fabrication" })
$variants = @($coverage.route_variants)
$variantGaps = @($variants | Where-Object {
    $_.covered_recipe_count -ne @($_.representative_recipes).Count
})

Write-Host "Recipe archetypes: $($archetypes.Count), classified recipes: $($coverage.recipe_count), findings: $($findings.Count)."
foreach ($route in $coverage.route_recipe_counts.PSObject.Properties) {
    Write-Host ("  {0}: {1}" -f $route.Name, $route.Value)
}

if ($uncovered.Count -gt 0) {
    $uncovered | ForEach-Object { Write-Host "Uncovered archetype: $($_.id)" -ForegroundColor Red }
    exit 1
}

if ($variants.Count -ne 12) {
    Write-Host "Expected 12 route variants, found $($variants.Count)." -ForegroundColor Red
    exit 1
}

if ($variantGaps.Count -gt 0) {
    $variantGaps | ForEach-Object {
        Write-Host ("Uncovered route variant: {0} ({1}/{2} recipes)" -f $_.id, $_.covered_recipe_count, @($_.representative_recipes).Count) -ForegroundColor Red
    }
    exit 1
}

foreach ($variant in $variants) {
    $qualified = [string]$variant.output_tag
    $parts = $qualified.Split(":", 2)
    $namespace = if ($parts.Count -eq 2) { $parts[0] } else { "ultratech" }
    $tagPath = if ($parts.Count -eq 2) { $parts[1] } else { $parts[0] }
    $folder = if ($variant.output_kind -eq "fluid") { "fluids" } else { "items" }
    $tagFile = Join-Path $Root ("src/generated/resources/data/{0}/tags/{1}/{2}.json" -f $namespace, $folder, $tagPath)
    if (-not (Test-Path -LiteralPath $tagFile)) {
        Write-Host "Missing route output tag: $tagFile" -ForegroundColor Red
        exit 1
    }
    $tag = Get-Content -LiteralPath $tagFile -Raw | ConvertFrom-Json
    foreach ($endpoint in @($variant.produced_endpoints)) {
        if (@($tag.values) -notcontains $endpoint) {
            Write-Host "Route output tag $qualified is missing declared endpoint $endpoint." -ForegroundColor Red
            exit 1
        }
    }
    if ($variant.output_kind -eq "item" -and -not $variant.runtime_substitution) {
        Write-Host "Solid route output tag $qualified must be marked runtime-substitutable." -ForegroundColor Red
        exit 1
    }
    if ($variant.output_kind -eq "fluid" -and $variant.runtime_substitution) {
        Write-Host "Fluid route output tag $qualified cannot be marked runtime-substitutable." -ForegroundColor Red
        exit 1
    }
    if ($variant.output_kind -eq "item" -and $variant.mainline_consumer_recipe_count -le 0) {
        Write-Host "Shared route item tag $qualified has no consuming mainline recipe." -ForegroundColor Red
        exit 1
    }
}

if ($FailOnWarnings -and $findings.Count -gt 0) {
    $findings | ForEach-Object { Write-Host "[$($_.risk)] $($_.recipe): $($_.message)" -ForegroundColor Yellow }
    exit 1
}

Write-Host "Recipe archetype validation passed: $($variants.Count) route variants have real recipe and tag coverage." -ForegroundColor Green
