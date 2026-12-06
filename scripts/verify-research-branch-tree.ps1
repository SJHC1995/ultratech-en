param(
    [string]$Root = (Resolve-Path (Join-Path $PSScriptRoot ".."))
)

$ErrorActionPreference = "Stop"
$errors = [System.Collections.Generic.List[string]]::new()
$researchRoot = Join-Path $Root "src\generated\resources\data\ultratech\research"
$entries = @(Get-ChildItem -LiteralPath $researchRoot -Filter "*.json" | ForEach-Object {
    Get-Content -LiteralPath $_.FullName -Raw | ConvertFrom-Json
})

if ($entries.Count -lt 180 -or $entries.Count -gt 200) {
    $errors.Add("The catalogue must be kept in 180-200 Article, Actual $($entries.Count) Article. ")
}

for ($stage = 1; $stage -le 30; $stage++) {
    $branches = @($entries | Where-Object {
        $_.stage -eq $stage -and $_.branch_slot -gt 0 -and
        ($_.kind -eq "key_branch" -or $_.kind -eq "magic_integration")
    })
    if ($branches.Count -ne 2) {
        $errors.Add("Stage $stage Im sure I do 2 A key feeder, Actual $($branches.Count) Article. ")
    }
}

for ($stage = 6; $stage -le 30; $stage++) {
    $mainline = @($entries | Where-Object { $_.stage -eq $stage -and $_.kind -eq "mainline" } | Select-Object -First 1)
    $previousBranches = @($entries | Where-Object {
        $_.stage -eq ($stage - 1) -and $_.branch_slot -gt 0 -and
        ($_.kind -eq "key_branch" -or $_.kind -eq "magic_integration")
    } | Select-Object -ExpandProperty research_id)
    if ($mainline.Count -ne 1) {
        $errors.Add("Stage $stage Lack of main line research. ")
        continue
    }
    $prerequisites = @($mainline[0].prerequisites)
    foreach ($branchId in $previousBranches) {
        if ($prerequisites -notcontains $branchId) {
            $errors.Add("Stage $stage The main line does not require a previous stage feeder $branchId. ")
        }
    }
}

for ($stage = 5; $stage -le 30; $stage++) {
    $mainlines = @($entries | Where-Object { $_.stage -eq $stage -and $_.kind -eq "mainline" })
    $branches = @($entries | Where-Object { $_.stage -eq $stage -and $_.branch_slot -gt 0 } |
        Sort-Object branch_slot)
    if ($mainlines.Count -eq 0 -or $branches.Count -ne 2) { continue }
    if ($null -eq $mainlines[0].compute_cost -or $null -eq $branches[0].compute_cost -or
        $null -eq $branches[1].compute_cost) {
        $errors.Add("Stage $stage Lack of running power costs, Please rerun runData. ")
        continue
    }
    $mainCost = [System.Numerics.BigInteger]::Parse([string]$mainlines[0].compute_cost)
    $branchA = [System.Numerics.BigInteger]::Parse([string]$branches[0].compute_cost)
    $branchB = [System.Numerics.BigInteger]::Parse([string]$branches[1].compute_cost)
    $remainder = $mainCost - 2 * $branchA
    if ($branchA -ne $branchB -or $remainder -lt 0 -or $remainder -gt 3) {
        $errors.Add("Stage $stage The running time research costs were not maintained 50% / 25% / 25% Allocation. ")
    }
    foreach ($mainline in $mainlines) {
        if ([System.Numerics.BigInteger]::Parse([string]$mainline.compute_cost) -ne $mainCost) {
            $errors.Add("Stage $stage The cost of alternative main line studies is inconsistent. ")
        }
    }
}

$magicExpectations = @{
    16 = @("botania", "botanic_mana_regulation", "botanic_energy_infusion")
    17 = @("bloodmagic", "hematic_essence_containment", "hematic_entropy_infusion")
    19 = @("draconicevolution", "draconic_field_stabilization", "draconic_mineral_imprinting")
    26 = @("avaritia", "avaritia_singularity_preform", "terminal_material_compression")
}
foreach ($stage in $magicExpectations.Keys) {
    $expected = $magicExpectations[$stage]
    $nodes = @($entries | Where-Object { $_.research_id -in $expected[1..2] })
    if ($nodes.Count -ne 2) {
        $errors.Add("Stage $stage Missing full magic mainline node. ")
        continue
    }
    foreach ($node in $nodes) {
        if ($node.kind -ne "magic_integration" -or @($node.required_mods) -notcontains $expected[0]) {
            $errors.Add("$($node.research_id) Magical Model Group Metadata Error. ")
        }
    }
}

$genesisSource = Get-Content -LiteralPath (Join-Path $Root "src\main\java\com\halfsword\ultratech\blockentity\GenesisCoreBlockEntity.java") -Raw
if ($genesisSource -notmatch "StageResearchPlan\.finalBranchesComplete") {
    $errors.Add("Genesis Core Not validated 30 Two feeder lines. ")
}

$blueprintSource = Get-Content -LiteralPath (Join-Path $Root "src\main\java\com\halfsword\ultratech\blueprint\ModBlueprintRecipes.java") -Raw
if ($blueprintSource -notmatch "IntegrationMode\.has") {
    $errors.Add("Magic blueprints do not provide for missing model compatible exits. ")
}

if ($errors.Count -gt 0) {
    Write-Host "Research tree audit failed: " -ForegroundColor Red
    $errors | ForEach-Object { Write-Host "- $_" -ForegroundColor Red }
    exit 1
}

Write-Host "Research tree audit passed: $($entries.Count) entries; 30 stages with two mandatory branches; four magic mainline integrations; Genesis completion gate verified." -ForegroundColor Green
