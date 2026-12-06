param(
    [string]$ProjectRoot = (Resolve-Path (Join-Path $PSScriptRoot ".."))
)

$ErrorActionPreference = "Stop"
$catalogPath = Join-Path $ProjectRoot "src\generated\resources\data\ultratech\fusion_audit\extended_agriculture_fusion_catalog.json"
$outputPath = Join-Path $ProjectRoot "docs\ULTRATECH_EXTENDED_AGRICULTURE_FUSION_CATALOG.md"
if (-not (Test-Path $catalogPath)) {
    throw "Generated fusion catalogue is missing. Run .\gradlew.bat runData --no-daemon first."
}

$catalog = Get-Content -Raw $catalogPath | ConvertFrom-Json
$sections = [ordered]@{
    essence_crop = "A. Fine/Crop integration materials(140)"
    singularity_terminal = "B. Singularity/Final Integration Materials(110)"
    worktable_component = "C. Large Worktable Component(100)"
    cross_mod_process = "D. Cross-mod Process Material(80)"
    machine_device = "E. Combining Machines/Device Module(50)"
    consumable_catalyst = "F. Integration of consumables/Catalyst(32)"
}

$builder = [System.Text.StringBuilder]::new()
[void]$builder.AppendLine("# UltraTech Extended Crafting x Mystical Agriculture Integration Directory")
[void]$builder.AppendLine()
[void]$builder.AppendLine("> By `ExtendedAgricultureFusionCatalog` and DataGen Auto Export; This directory is shared **$($catalog.total_products)** Item. ")
[void]$builder.AppendLine("> Each formulation by ``forge:mod_loaded`` Conditions protection; When an external module is missing, The formula will not be loaded, Its not gonna block UltraTech Mainline. ")
[void]$builder.AppendLine("> External items ID Compatible Level Reference, No, its not UltraTech Internal Dependencies; In development workspaces without loading the target integration environment, Actual items registration forms must remain subject to confirmation on a line-by-line basis at the time of the transfer. ")
[void]$builder.AppendLine()
[void]$builder.AppendLine("## Synthetic infrastructure")
[void]$builder.AppendLine()
[void]$builder.AppendLine("- L2-L5: 4x4, 5x5, 6x6, 7x7 Extended Crafting Framework platform + UltraTech Control core, Separate stages 4, 8, 12, 16 Unlock. ")
[void]$builder.AppendLine("- L6: 8x8 Extended Crafting Framework platform + UltraTech Control core, Stage 19. ")
[void]$builder.AppendLine("- L7: 9x9 Extended Crafting Framework platform + UltraTech Control core, Stage 23. ")
[void]$builder.AppendLine("- L8: 10x10 UltraTech Genesis assembly platform, Stage 27; Official Extended Crafting 1.20.1 Maximum original desktops as 9x9, L8 It is not assumed that its existence is unproven API. ")
[void]$builder.AppendLine("- Precision assembly line: 5x3x5, Stage 19; Industrial assembly machines: 7x5x7, Stage 25. Both Extended Crafting Framework and UltraTech Controls form structures, And consumes a blended formulation with matching facility fields. ")
[void]$builder.AppendLine("- Research files of the placer tied to each controller while it was in place; Validation of the formulation phase and the research nodes in the directory at the same time as execution, Automation of supplies cannot bypass the research threshold. ")

foreach ($section in $sections.GetEnumerator()) {
    [void]$builder.AppendLine()
    [void]$builder.AppendLine("## $($section.Value)")
    foreach ($product in @($catalog.products | Where-Object { $_.category -eq $section.Key })) {
        [void]$builder.AppendLine()
        [void]$builder.AppendLine("### $($product.id) - $($product.name_zh) / $($product.name_en)")
        [void]$builder.AppendLine("- **Involving in a module group**: $($product.required_mods -join ', ')")
        [void]$builder.AppendLine("- **Enter Structure**: $($product.inputs -join ' + ') -> $($product.item)")
        [void]$builder.AppendLine("- **Industrial uses**: $($product.industrial_use)")
        [void]$builder.AppendLine("- **Stage / Facilities**: Stage $($product.stage) / $($product.facility)")
        [void]$builder.AppendLine("- **Study Map**: $($product.research)")
    }
}

[System.IO.File]::WriteAllText($outputPath, $builder.ToString(), [System.Text.UTF8Encoding]::new($false))
Write-Output "Wrote $outputPath with $($catalog.products.Count) fusion entries."
