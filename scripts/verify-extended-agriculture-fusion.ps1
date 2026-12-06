param(
    [string]$ProjectRoot = (Resolve-Path (Join-Path $PSScriptRoot ".."))
)

$ErrorActionPreference = "Stop"
$catalogPath = Join-Path $ProjectRoot "src\generated\resources\data\ultratech\fusion_audit\extended_agriculture_fusion_catalog.json"
$recipeRoot = Join-Path $ProjectRoot "src\generated\resources\data\ultratech\recipes\fusion\extended_agriculture"

if (-not (Test-Path $catalogPath)) {
    throw "Fusion catalogue is missing. Run .\gradlew.bat runData --no-daemon first."
}
if (-not (Test-Path $recipeRoot)) {
    throw "Fusion recipe directory is missing. Run .\gradlew.bat runData --no-daemon first."
}

$catalog = Get-Content -Raw $catalogPath | ConvertFrom-Json
$expected = @{
    essence_crop = 140
    singularity_terminal = 110
    worktable_component = 100
    cross_mod_process = 80
    machine_device = 50
    consumable_catalyst = 32
}

$failures = [System.Collections.Generic.List[string]]::new()
if ($catalog.total_products -ne 512) {
    $failures.Add("Expected total_products=512, got $($catalog.total_products).")
}
if ($catalog.products.Count -ne 512) {
    $failures.Add("Expected 512 product records, got $($catalog.products.Count).")
}

$seen = [System.Collections.Generic.HashSet[string]]::new()
foreach ($product in $catalog.products) {
    if (-not $seen.Add([string]$product.id)) {
        $failures.Add("Duplicate product id: $($product.id)")
    }
    if ($product.required_mods.Count -lt 2) {
        $failures.Add("$($product.id) declares fewer than two required mods.")
    }
    if ([string]$product.item -notmatch '^ultratech:') {
        $failures.Add("$($product.id) does not output an UltraTech item.")
    }
    if ([string]$product.item -match 'magic_fusion|tech_fusion') {
        $failures.Add("$($product.id) violates isolation naming.")
    }
    $recipePath = Join-Path $recipeRoot "$($product.id).json"
    if (-not (Test-Path $recipePath)) {
        $failures.Add("Missing generated recipe: $($product.id)")
        continue
    }
    $recipe = Get-Content -Raw $recipePath | ConvertFrom-Json
    if ($recipe.type -ne "ultratech:fusion_assembly") {
        $failures.Add("$($product.id) has unexpected recipe type $($recipe.type)")
    }
    if ($recipe.conditions.Count -lt 2) {
        $failures.Add("$($product.id) lacks mod_loaded recipe conditions.")
    }
    if ([int]$recipe.unlock_stage -lt 1 -or [int]$recipe.unlock_stage -gt 30) {
        $failures.Add("$($product.id) declares an invalid unlock stage $($recipe.unlock_stage).")
    }
    if ([string]::IsNullOrWhiteSpace($recipe.research)) {
        $failures.Add("$($product.id) has no research mapping.")
    }
}

foreach ($entry in $expected.GetEnumerator()) {
    $actual = @($catalog.products | Where-Object { $_.category -eq $entry.Key }).Count
    if ($actual -ne $entry.Value) {
        $failures.Add("Category $($entry.Key): expected $($entry.Value), got $actual.")
    }
}

$workbenchBlocks = @(
    "fusion_assembly_l2_4x4",
    "fusion_assembly_l3_5x5",
    "fusion_assembly_l4_6x6",
    "fusion_assembly_l5_7x7",
    "fusion_assembly_l6_8x8",
    "fusion_assembly_l7_9x9",
    "fusion_assembly_l8_10x10",
    "fusion_assembly_precision_assembly_line",
    "fusion_assembly_industrial_assembler"
)
foreach ($block in $workbenchBlocks) {
    $blockState = Join-Path $ProjectRoot "src\generated\resources\assets\ultratech\blockstates\$block.json"
    $loot = Join-Path $ProjectRoot "src\generated\resources\data\ultratech\loot_tables\blocks\$block.json"
    if (-not (Test-Path $blockState)) { $failures.Add("Missing workbench blockstate: $block") }
    if (-not (Test-Path $loot)) { $failures.Add("Missing workbench loot table: $block") }
}

if ($failures.Count -gt 0) {
    $failures | ForEach-Object { Write-Error $_ }
    throw "Extended Agriculture fusion validation failed with $($failures.Count) issue(s)."
}

Write-Output "PASS: 512 isolated Extended Crafting / Mystical Agriculture fusion products."
Write-Output "Categories: essence=140, singularity=110, worktable=100, cross_mod=80, devices=50, consumables=32."
Write-Output "Facilities: L2-L8, precision line, industrial assembler, conditional recipes, and audit catalogue present."
