param(
    [string]$ProjectRoot = (Split-Path -Parent $PSScriptRoot),
    [switch]$FailOnWarnings
)

$ErrorActionPreference = 'Stop'

function Get-DelimitedSourceBody {
    param(
        [Parameter(Mandatory = $true)]
        [string]$SourceText,
        [Parameter(Mandatory = $true)]
        [string]$SourcePath,
        [Parameter(Mandatory = $true)]
        [string]$SignaturePattern,
        [Parameter(Mandatory = $true)]
        [char]$OpeningCharacter,
        [Parameter(Mandatory = $true)]
        [char]$ClosingCharacter
    )

    $signature = [regex]::Match($SourceText, $SignaturePattern)
    if (-not $signature.Success) {
        throw "Missing expected IndustrialProcessMachine source block: $SourcePath"
    }

    $openIndex = $SourceText.IndexOf($OpeningCharacter, $signature.Index)
    if ($openIndex -lt 0) {
        throw "Missing opening delimiter for IndustrialProcessMachine source block: $SourcePath"
    }

    $depth = 0
    for ($index = $openIndex; $index -lt $SourceText.Length; $index++) {
        if ($SourceText[$index] -eq $OpeningCharacter) {
            $depth++
        } elseif ($SourceText[$index] -eq $ClosingCharacter) {
            $depth--
            if ($depth -eq 0) {
                return $SourceText.Substring($openIndex + 1, $index - $openIndex - 1)
            }
        }
    }

    throw "Unbalanced IndustrialProcessMachine source block: $SourcePath"
}

$contentRoot = Join-Path $ProjectRoot 'src\main\java\com\halfsword\ultratech\content'
$sourceFiles = @(
    'IndustrialProcessMachine.java',
    'MidgameIndustryContent.java',
    'InfrastructureIndustryContent.java',
    'MaterialProcessingContent.java'
) | ForEach-Object { Join-Path $contentRoot $_ }

$missingSources = @($sourceFiles | Where-Object { -not (Test-Path -LiteralPath $_) })
if ($missingSources.Count -gt 0) {
    throw "Missing source file(s): $($missingSources -join ', ')"
}

$sourceTexts = @{}
$helperModulesBySource = @{}
$helperPattern = [regex]::new(
    'private\s+static\s+IndustrialProcessMachine\s+(\w+)\s*\([^)]*\)\s*\{\s*return\s+new\s+IndustrialProcessMachine\s*\([^;]*?IndustrialProcessModule\.([A-Z0-9_]+)',
    [System.Text.RegularExpressions.RegexOptions]::Singleline
)

foreach ($sourceFile in $sourceFiles) {
    $sourceText = Get-Content -Raw -LiteralPath $sourceFile
    $sourceTexts[$sourceFile] = $sourceText
    $sourceHelperModules = @{}
    foreach ($match in $helperPattern.Matches($sourceText)) {
        $sourceHelperModules[$match.Groups[1].Value] = $match.Groups[2].Value
    }
    $helperModulesBySource[$sourceFile] = $sourceHelperModules
}

$machines = @{}
$directMachinePattern = [regex]::new(
    '\bmachine\s*\(\s*"([a-z0-9_]+)"\s*,\s*"[^"]*"\s*,\s*"[^"]*"\s*,\s*IndustrialProcessModule\.([A-Z0-9_]+)',
    [System.Text.RegularExpressions.RegexOptions]::Singleline
)
$helperMachinePattern = [regex]::new(
    '\b(\w+)\s*\(\s*"([a-z0-9_]+)"\s*,\s*"[^"]*"\s*,\s*"[^"]*"\s*,\s*\d+',
    [System.Text.RegularExpressions.RegexOptions]::Singleline
)

foreach ($sourceFile in $sourceFiles) {
    $body = if ([IO.Path]::GetFileName($sourceFile) -eq 'IndustrialProcessMachine.java') {
        Get-DelimitedSourceBody `
            -SourceText $sourceTexts[$sourceFile] `
            -SourcePath $sourceFile `
            -SignaturePattern 'private\s+static\s+final\s+List<IndustrialProcessMachine>\s+BASE_MACHINES\s*=\s*List\.of' `
            -OpeningCharacter '(' `
            -ClosingCharacter ')'
    } else {
        Get-DelimitedSourceBody `
            -SourceText $sourceTexts[$sourceFile] `
            -SourcePath $sourceFile `
            -SignaturePattern 'public\s+static\s+List<IndustrialProcessMachine>\s+machines\s*\(\s*\)' `
            -OpeningCharacter '{' `
            -ClosingCharacter '}'
    }

    foreach ($match in $directMachinePattern.Matches($body)) {
        $machines[$match.Groups[1].Value] = $match.Groups[2].Value
    }

    foreach ($match in $helperMachinePattern.Matches($body)) {
        $helper = $match.Groups[1].Value
        $sourceHelperModules = $helperModulesBySource[$sourceFile]
        if ($sourceHelperModules.ContainsKey($helper)) {
            $machines[$match.Groups[2].Value] = $sourceHelperModules[$helper]
        }
    }
}

$expectedModules = [ordered]@{
    PRIMITIVE = 5
    INDUSTRIAL_WATER_TREATMENT = 22
    COMPRESSED_AIR_SYSTEM = 14
    SORGHUM_BIOPLASTIC = 19
    RUBBER_TREE = 6
    RUBBER_PROCESSING = 12
    OIL_PALM = 15
    PINE_TREE = 10
    EUCALYPTUS_TREE = 8
    EUCOMMIA_TREE = 6
    LACQUER_TREE = 5
    CASTOR = 7
    SISAL = 8
    JOJOBA = 6
    PAPER_PACKAGING = 13
    IRON_METALLURGY = 11
    COPPER_METALLURGY = 11
    ALUMINUM_METALLURGY = 9
    NONFERROUS_METALLURGY = 16
    REFRACTORY_METALLURGY = 10
    RARE_EARTH_METALLURGY = 5
    DISPERSED_METAL_RECOVERY = 6
    NONMETALLIC_MINERALS = 14
    CHLOR_ALKALI = 5
    ELECTROCHEMISTRY = 6
    INDUSTRIAL_CATALYSIS = 16
    PETROLEUM = 19
    OPTICS = 14
    PLASTIC_PROCESSING = 14
    CERAMICS = 9
    TEXTILE_COMPOSITES = 14
    SURFACE_ENGINEERING = 10
    POWDER_METALLURGY = 6
    PRECIOUS_METAL = 4
    SILICON_INDUSTRY = 20
    PRECISION_MANUFACTURING = 45
    STANDARD_INDUSTRY = 12
    NANOMATERIALS = 12
    MICROWAVE = 11
    QUANTUM_INDUSTRY = 12
    CRYOGENIC_ENGINEERING = 11
    REFRIGERATION = 9
    INDUSTRIAL_GASES = 11
    NUCLEAR_FUEL_CYCLE = 18
    FUSION_FUEL = 6
    HELIUM3_EXTRACTION = 6
    SUPERALLOYS = 8
    BIOCHEMISTRY = 10
    INTEGRATION_FABRIC = 10
}

$actualModules = @{}
foreach ($module in $machines.Values) {
    if (-not $actualModules.ContainsKey($module)) {
        $actualModules[$module] = 0
    }
    $actualModules[$module]++
}

$failures = @()
if ($machines.Count -ne 556) {
    $failures += "Industrial process machine count is $($machines.Count), expected 556."
}
if ($actualModules.Count -ne $expectedModules.Count) {
    $failures += "Industrial process module count is $($actualModules.Count), expected $($expectedModules.Count)."
}
foreach ($module in $expectedModules.Keys) {
    $actual = if ($actualModules.ContainsKey($module)) { $actualModules[$module] } else { 0 }
    if ($actual -ne $expectedModules[$module]) {
        $failures += "$module count is $actual, expected $($expectedModules[$module])."
    }
}
foreach ($module in $actualModules.Keys) {
    if (-not $expectedModules.Contains($module)) {
        $failures += "Unexpected industrial process module: $module."
    }
}

$planPath = Join-Path $ProjectRoot 'docs\ULTRATECH_FULL_RECIPE_RECONSTRUCTION_PLAN.md'
if (-not (Test-Path -LiteralPath $planPath)) {
    $failures += "Missing reconstruction plan: $planPath"
} else {
    $planText = Get-Content -Raw -LiteralPath $planPath
    if ($planText -notmatch '556 Current industrial machine') {
        $failures += 'Reconstruction plan does not declare the current 556-machine baseline.'
    }
    if ($planText -match '346 Current industrial machine') {
        $failures += 'Reconstruction plan still contains the superseded 346-machine baseline.'
    }
}

$ledgerGeneratorPath = Join-Path $ProjectRoot 'scripts\generate-recipe-reconstruction-ledger.ps1'
if (-not (Test-Path -LiteralPath $ledgerGeneratorPath)) {
    $failures += "Missing machine reconstruction ledger generator: $ledgerGeneratorPath"
} else {
    try {
        & $ledgerGeneratorPath -ProjectRoot $ProjectRoot -VerifyOnly
        if ($null -ne $LASTEXITCODE -and $LASTEXITCODE -ne 0) {
            $failures += "Machine reconstruction ledger verification exited with code $LASTEXITCODE."
        }
    } catch {
        $failures += "Machine reconstruction ledger verification failed: $($_.Exception.Message)"
    }
}

$recipeRoot = Join-Path $ProjectRoot 'src\generated\resources\data\ultratech\recipes'
$explicitConstructionCount = 0
foreach ($id in $machines.Keys) {
    $recipePath = Join-Path $recipeRoot "$id.json"
    if (-not (Test-Path -LiteralPath $recipePath)) {
        $failures += "${id}: missing generated industrial-machine recipe."
        continue
    }
    $recipeText = Get-Content -Raw -LiteralPath $recipePath
    if ($recipeText -match 'ultratech:future/') {
        $failures += "${id}: industrial-machine construction still uses a generic future-tag ingredient."
        continue
    }
    try {
        $recipe = $recipeText | ConvertFrom-Json
    } catch {
        $failures += "${id}: generated recipe JSON is invalid."
        continue
    }
    if ($recipe.result.item -ne "ultratech:$id") {
        $failures += "${id}: generated recipe result is '$($recipe.result.item)'."
        continue
    }
    if (-not $recipe.key -or @($recipe.key.psobject.Properties).Count -lt 4) {
        $failures += "${id}: generated recipe exposes fewer than four explicit construction ingredient keys."
        continue
    }
    if ($recipeText -notmatch '"F"\s*:') {
        $failures += "${id}: generated recipe is missing its semantic functional component slot."
        continue
    }
    $explicitConstructionCount++
}

if ($explicitConstructionCount -ne $machines.Count) {
    $failures += "Explicit industrial-machine construction coverage is $explicitConstructionCount, expected $($machines.Count)."
}

$processRecipeRoot = Join-Path $ProjectRoot 'src\generated\resources\data\ultratech\recipes\industrial_process'
$runtimeRecipesByMachine = @{}
$stateRuntimeRecipesByMachine = @{}
$stateOnlyRuntimeRecipes = @{
    'lacquer_tree/plantation_maturity' = @{
        Machine = 'lacquer_tree_plantation'
        RuntimeMethod = 'completeTreePlantation'
        RuntimeState = 'treeMature = true'
        InteractionClass = 'TreeTappingKnifeItem'
        InteractionRegistry = 'LACQUER_TAPPING_KNIFE'
    }
}
if (-not (Test-Path -LiteralPath $processRecipeRoot)) {
    $failures += "Missing generated industrial-process recipe directory: $processRecipeRoot"
} else {
    foreach ($processRecipePath in Get-ChildItem -LiteralPath $processRecipeRoot -Recurse -Filter '*.json') {
        $relativeRecipeId = $processRecipePath.FullName.Substring($processRecipeRoot.Length + 1)
        $relativeRecipeId = $relativeRecipeId.Replace('\', '/').Replace('.json', '')
        try {
            $processRecipe = Get-Content -Raw -LiteralPath $processRecipePath.FullName | ConvertFrom-Json
        } catch {
            $failures += "Invalid generated industrial-process JSON: $($processRecipePath.FullName)"
            continue
        }
        if ($processRecipe.type -ne 'ultratech:industrial_process' -or [string]::IsNullOrWhiteSpace($processRecipe.machine)) {
            $failures += "Invalid industrial-process recipe metadata: $($processRecipePath.FullName)"
            continue
        }
        $hasItemResult = $processRecipe.results -and @($processRecipe.results).Count -gt 0
        $hasFluidResult = $processRecipe.fluid_results -and @($processRecipe.fluid_results).Count -gt 0
        if (-not $hasItemResult -and -not $hasFluidResult) {
            if ($stateOnlyRuntimeRecipes.ContainsKey($relativeRecipeId)) {
                $stateRuntime = $stateOnlyRuntimeRecipes[$relativeRecipeId]
                if ($processRecipe.machine -ne $stateRuntime.Machine) {
                    $failures += "State-only industrial-process recipe '$relativeRecipeId' targets '$($processRecipe.machine)', expected '$($stateRuntime.Machine)'."
                    continue
                }
                if ($stateRuntimeRecipesByMachine.ContainsKey($processRecipe.machine)) {
                    $failures += "Multiple state-only industrial-process recipes target '$($processRecipe.machine)'."
                    continue
                }
                $stateRuntimeRecipesByMachine[$processRecipe.machine] = $stateRuntime
                continue
            }
            $failures += "Industrial-process recipe has no material output: $($processRecipePath.FullName)"
            continue
        }
        if (-not $runtimeRecipesByMachine.ContainsKey($processRecipe.machine)) {
            $runtimeRecipesByMachine[$processRecipe.machine] = 0
        }
        $runtimeRecipesByMachine[$processRecipe.machine]++
    }
}

$specialRuntimeMachines = @{
    palm_biomass_power_furnace = 'tickPalmBiomassFurnace'
}
$runtimeCoverageCount = 0
$runtimeSourcePath = Join-Path $ProjectRoot 'src\main\java\com\halfsword\ultratech\blockentity\IndustrialProcessMachineBlockEntity.java'
$runtimeSource = if (Test-Path -LiteralPath $runtimeSourcePath) {
    Get-Content -Raw -LiteralPath $runtimeSourcePath
} else {
    $failures += "Missing industrial runtime source: $runtimeSourcePath"
    ''
}
$stateInteractionSourcePath = Join-Path $ProjectRoot 'src\main\java\com\halfsword\ultratech\item\TreeTappingKnifeItem.java'
$stateInteractionSource = if (Test-Path -LiteralPath $stateInteractionSourcePath) {
    Get-Content -Raw -LiteralPath $stateInteractionSourcePath
} else {
    $failures += "Missing tree plantation interaction source: $stateInteractionSourcePath"
    ''
}
$stateInteractionRegistryPath = Join-Path $ProjectRoot 'src\main\java\com\halfsword\ultratech\registry\ModItems.java'
$stateInteractionRegistrySource = if (Test-Path -LiteralPath $stateInteractionRegistryPath) {
    Get-Content -Raw -LiteralPath $stateInteractionRegistryPath
} else {
    $failures += "Missing tree plantation interaction registry: $stateInteractionRegistryPath"
    ''
}
foreach ($id in $machines.Keys) {
    if ($runtimeRecipesByMachine.ContainsKey($id)) {
        $runtimeCoverageCount++
        continue
    }
    if ($stateRuntimeRecipesByMachine.ContainsKey($id)) {
        $stateRuntime = $stateRuntimeRecipesByMachine[$id]
        if ($runtimeSource -notmatch [regex]::Escape($stateRuntime.RuntimeMethod)) {
            $failures += "${id}: state runtime path '$($stateRuntime.RuntimeMethod)' is missing."
            continue
        }
        if ($runtimeSource -notmatch [regex]::Escape($stateRuntime.RuntimeState)) {
            $failures += "${id}: state runtime does not record '$($stateRuntime.RuntimeState)'."
            continue
        }
        $hasStateInteractionClass = $stateInteractionSource -match [regex]::Escape($stateRuntime.InteractionClass)
        $hasStateInteractionRegistry = $stateInteractionRegistrySource -match [regex]::Escape($stateRuntime.InteractionRegistry)
        $hasStateInteractionId = $stateInteractionRegistrySource -match [regex]::Escape($id)
        if (-not $hasStateInteractionClass -or -not $hasStateInteractionRegistry -or -not $hasStateInteractionId) {
            $failures += "${id}: state runtime has no verified player harvest interaction."
            continue
        }
        $runtimeCoverageCount++
        continue
    }
    if ($specialRuntimeMachines.ContainsKey($id)) {
        $runtimeMethod = $specialRuntimeMachines[$id]
        if ($runtimeSource -match [regex]::Escape($runtimeMethod)) {
            $runtimeCoverageCount++
            continue
        }
        $failures += "${id}: special runtime path '$runtimeMethod' is missing."
        continue
    }
    $failures += "${id}: missing generated industrial-process runtime recipe."
}

Write-Host "Industrial process machines: $($machines.Count)"
Write-Host "Industrial process modules: $($actualModules.Count)"
Write-Host "Explicit industrial-machine construction recipes: $explicitConstructionCount"
Write-Host "Industrial-machine runtime coverage: $runtimeCoverageCount / $($machines.Count) ($($runtimeRecipesByMachine.Keys.Count) material-process, $($stateRuntimeRecipesByMachine.Keys.Count) stateful, $($specialRuntimeMachines.Count) specialized)"
foreach ($module in $expectedModules.Keys) {
    Write-Host ("  {0}={1}" -f $module, $actualModules[$module])
}

if ($failures.Count -gt 0) {
    $failures | ForEach-Object { Write-Error $_ }
    exit 1
}

Write-Host 'PASS: construction, runtime coverage and published reconstruction baseline are synchronized.'
