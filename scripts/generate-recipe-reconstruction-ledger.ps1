param(
    [string]$ProjectRoot = (Split-Path -Parent $PSScriptRoot),
    [switch]$VerifyOnly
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
        throw "Missing expected source block: $SourcePath"
    }

    $openIndex = $SourceText.IndexOf($OpeningCharacter, $signature.Index)
    if ($openIndex -lt 0) {
        throw "Missing opening delimiter for source block: $SourcePath"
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

    throw "Unbalanced source block: $SourcePath"
}

function Get-PropertyText {
    param(
        [Parameter(Mandatory = $true)]
        $Value,
        [Parameter(Mandatory = $true)]
        [string]$Name,
        [string]$Fallback = ''
    )

    $property = $Value.PSObject.Properties[$Name]
    if ($null -eq $property -or $null -eq $property.Value) {
        return $Fallback
    }
    return [string]$property.Value
}

function ConvertTo-MarkdownCell {
    param([string]$Value)
    if ([string]::IsNullOrWhiteSpace($Value)) {
        return '-'
    }
    return $Value.Replace('|', '\|').Replace("`r", ' ').Replace("`n", '<br>')
}

function Get-RecipePathFromId {
    param(
        [Parameter(Mandatory = $true)]
        [string]$RecipeId,
        [Parameter(Mandatory = $true)]
        [string]$RecipeRoot
    )

    $separator = $RecipeId.IndexOf(':')
    if ($separator -lt 0) {
        throw "Invalid UltraTech recipe id: $RecipeId"
    }
    return Join-Path $RecipeRoot (($RecipeId.Substring($separator + 1).Replace('/', '\')) + '.json')
}

function Get-FunctionalConstructionComponent {
    param([Parameter(Mandatory = $true)]$Recipe)

    if ($null -eq $Recipe.key -or $null -eq $Recipe.key.F) {
        return 'missing_F_component'
    }
    $functional = $Recipe.key.F
    $item = Get-PropertyText -Value $functional -Name 'item'
    if (-not [string]::IsNullOrWhiteSpace($item)) {
        return $item
    }
    $tag = Get-PropertyText -Value $functional -Name 'tag'
    if (-not [string]::IsNullOrWhiteSpace($tag)) {
        return "#$tag"
    }
    return 'invalid_F_component'
}

function Get-StageConstructionAnchor {
    param([Parameter(Mandatory = $true)]$Recipe)

    if ($null -eq $Recipe.key) {
        return 'missing_construction_key'
    }
    foreach ($slot in @('H', 'C', 'G', 'P', 'V', 'W', 'S', 'F')) {
        $entry = $Recipe.key.PSObject.Properties[$slot]
        if ($null -eq $entry -or $null -eq $entry.Value) {
            continue
        }
        $item = Get-PropertyText -Value $entry.Value -Name 'item'
        if (-not [string]::IsNullOrWhiteSpace($item)) {
            return "$slot=$item"
        }
        $tag = Get-PropertyText -Value $entry.Value -Name 'tag'
        if (-not [string]::IsNullOrWhiteSpace($tag)) {
            return "$slot=#$tag"
        }
    }
    return 'missing_capability_anchor'
}

function Get-RecipeOutputSummary {
    param([Parameter(Mandatory = $true)]$Recipe)

    $outputs = [System.Collections.Generic.List[string]]::new()
    foreach ($result in @($Recipe.results)) {
        if ($null -eq $result) {
            continue
        }
        $item = Get-PropertyText -Value $result -Name 'item'
        if (-not [string]::IsNullOrWhiteSpace($item)) {
            $count = Get-PropertyText -Value $result -Name 'count'
            $outputs.Add(('{0}{1}' -f $item, $(if ([string]::IsNullOrWhiteSpace($count)) { '' } else { " x$count" })))
        }
    }
    foreach ($result in @($Recipe.fluid_results)) {
        if ($null -eq $result) {
            continue
        }
        $fluid = Get-PropertyText -Value $result -Name 'fluid'
        if (-not [string]::IsNullOrWhiteSpace($fluid)) {
            $amount = Get-PropertyText -Value $result -Name 'amount'
            $outputs.Add(('{0}{1}' -f $fluid, $(if ([string]::IsNullOrWhiteSpace($amount)) { '' } else { " $amount mB" })))
        }
    }

    if ($outputs.Count -gt 0) {
        return $outputs -join ', '
    }
    return 'Status Conversion(When mature, it is exclusively interactive)'
}

$contentRoot = Join-Path $ProjectRoot 'src\main\java\com\halfsword\ultratech\content'
$industrialSourceFiles = @(
    'IndustrialProcessMachine.java',
    'MidgameIndustryContent.java',
    'InfrastructureIndustryContent.java',
    'MaterialProcessingContent.java'
) | ForEach-Object { Join-Path $contentRoot $_ }
$missingSources = @($industrialSourceFiles | Where-Object { -not (Test-Path -LiteralPath $_) })
if ($missingSources.Count -gt 0) {
    throw "Missing industrial machine source file(s): $($missingSources -join ', ')"
}

$sourceTexts = @{}
$helperModulesBySource = @{}
$helperPattern = [regex]::new(
    'private\s+static\s+IndustrialProcessMachine\s+(\w+)\s*\([^)]*\)\s*\{\s*return\s+new\s+IndustrialProcessMachine\s*\([^;]*?IndustrialProcessModule\.([A-Z0-9_]+)',
    [System.Text.RegularExpressions.RegexOptions]::Singleline
)
foreach ($sourceFile in $industrialSourceFiles) {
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
foreach ($sourceFile in $industrialSourceFiles) {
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
        if ($helperModulesBySource[$sourceFile].ContainsKey($helper)) {
            $machines[$match.Groups[2].Value] = $helperModulesBySource[$sourceFile][$helper]
        }
    }
}
if ($machines.Count -ne 556) {
    throw "Industrial machine count is $($machines.Count), expected 556."
}

$stageMachineSource = Join-Path $contentRoot 'StageMachine.java'
if (-not (Test-Path -LiteralPath $stageMachineSource)) {
    throw "Missing stage-machine source: $stageMachineSource"
}
$stageMachines = @{}
$stagePattern = [regex]::new('\bmachine\s*\(\s*(\d+)\s*,\s*"([a-z0-9_]+)"')
foreach ($match in $stagePattern.Matches((Get-Content -Raw -LiteralPath $stageMachineSource))) {
    $stageMachines[$match.Groups[2].Value] = [int]$match.Groups[1].Value
}
if ($stageMachines.Count -ne 34) {
    throw "Stage machine count is $($stageMachines.Count), expected 34."
}

$recipeRoot = Join-Path $ProjectRoot 'src\generated\resources\data\ultratech\recipes'
$manifestPath = Join-Path $ProjectRoot 'src\generated\resources\data\ultratech\progression_audit\recipe_manifest.json'
$routeRoot = Join-Path $ProjectRoot 'src\generated\resources\data\ultratech\industrial_routes'
if (-not (Test-Path -LiteralPath $manifestPath) -or -not (Test-Path -LiteralPath $routeRoot)) {
    throw 'Missing generated recipe manifest or route data. Run .\gradlew.bat runData before generating the ledger.'
}

$manifest = Get-Content -Raw -LiteralPath $manifestPath | ConvertFrom-Json
$manifestEntries = foreach ($property in $manifest.recipes.PSObject.Properties) {
    [pscustomobject]@{
        Id = $property.Name
        Data = $property.Value
    }
}
$industrialEntriesByMachine = @{}
foreach ($entry in $manifestEntries | Where-Object {
        (Get-PropertyText -Value $_.Data -Name 'source_category') -eq 'industrial_process' -and
        -not [string]::IsNullOrWhiteSpace((Get-PropertyText -Value $_.Data -Name 'machine'))
    }) {
    $machineId = Get-PropertyText -Value $entry.Data -Name 'machine'
    if (-not $industrialEntriesByMachine.ContainsKey($machineId)) {
        $industrialEntriesByMachine[$machineId] = [System.Collections.Generic.List[object]]::new()
    }
    $industrialEntriesByMachine[$machineId].Add($entry)
}

$routes = @{}
foreach ($routePath in Get-ChildItem -LiteralPath $routeRoot -Filter '*.json') {
    $route = Get-Content -Raw -LiteralPath $routePath.FullName | ConvertFrom-Json
    $routes[$route.id] = $route
}
if ($routes.Count -ne 17) {
    throw "Industrial route count is $($routes.Count), expected 17."
}

$recipeJsonCache = @{}
function Get-RecipeJson {
    param([Parameter(Mandatory = $true)][string]$Id)

    if (-not $recipeJsonCache.ContainsKey($Id)) {
        $path = Get-RecipePathFromId -RecipeId $Id -RecipeRoot $recipeRoot
        if (-not (Test-Path -LiteralPath $path)) {
            throw "Generated recipe referenced by manifest is missing: $Id"
        }
        $recipeJsonCache[$Id] = Get-Content -Raw -LiteralPath $path | ConvertFrom-Json
    }
    return $recipeJsonCache[$Id]
}

$lines = [System.Collections.Generic.List[string]]::new()
$lines.Add('# UltraTech Full Formula Reconstruct: - On a plane-by-worker basis')
$lines.Add('')
$lines.Add('> **Source: ** `scripts/generate-recipe-reconstruction-ledger.ps1`. This account is from the current Java List of contents, DataGen Construct a formula, Direct generation of the formula list and industrial route contracts; No change. ')
$lines.Add('>')
$lines.Add('> **Studying the boundary: ** 257 The package research is only available `ULTRATECH_FULL_RECIPE_RECONSTRUCTION_PLAN.md` Center with original structure label, The route contract and the mode of origin are presented. This account does not copy any third-party formula, Script, Task Text, Value or assets. ')
$lines.Add('')
$lines.Add('## One, Complete baseline')
$lines.Add('')
$lines.Add("| Item | Current value [p] | Method of proof |")
$lines.Add("|---|---:|---|")
$lines.Add("| Stage machine | $($stageMachines.Count) | `StageMachine.java` + Visible DataGen Construct a formula |")
$lines.Add("| Industrial machines | $($machines.Count) | Four `IndustrialProcessMachine` Content Sources + Visible DataGen Construct a formula |")
$lines.Add("| Industrial routes | $($routes.Count) | DataGen Route contract |")
$lines.Add("| Runtime Entry | 554 Material process + 1 State-of-the-art plantations + 1 Specialized fuel aircraft | List of formulations, Status machine and `IndustrialProcessMachineBlockEntity` |")
$lines.Add('')
$lines.Add('Industrial lines give a construction feature(Formula `F` Slots); Stage Line gives priority capability anchors. All lines give the run-off ID, Stage, Industrial routes, Road evidence tag and re-export. `Status Type`The output is indicated to be completed by a mature and dedicated interactive tool; `Specialized fuel aircraft`Indicates that the output is as follows: FE, Not a normal formulation. ')
$lines.Add('')
$lines.Add('## Two, 34 Stage')
$lines.Add('')
$lines.Add('| Stage | Machines | Construct capability anchor | Formula ID | Research/Run Authentication |')
$lines.Add('|---:|---|---|---|---|')
foreach ($entry in $stageMachines.GetEnumerator() | Sort-Object Value, Key) {
    $machineId = $entry.Key
    $stage = $entry.Value
    $recipePath = Join-Path $recipeRoot "$machineId.json"
    if (-not (Test-Path -LiteralPath $recipePath)) {
        throw "Stage machine is missing construction recipe: $machineId"
    }
    $construction = Get-Content -Raw -LiteralPath $recipePath | ConvertFrom-Json
    $anchor = Get-StageConstructionAnchor -Recipe $construction
    $lines.Add("| $stage | ``$machineId`` | ``$anchor`` | ``ultratech:$machineId`` | Front-Sequent Device Construct + Current phase of the study + Operation capability validation |")
}

$lines.Add('')
$lines.Add('## III, 556 Industrial machines')
$lines.Add('')
$lines.Add('### Read rules')
$lines.Add('')
$lines.Add('- **Mode evidence: ** `evidence_tags` And restore the original origin of the export from the bank UltraTech Route contract; Sample mapping and adoption/The rule of rejection is in full replicatation 1, 7.9 with 7.11 Section. ')
$lines.Add('- **Steady but slow / Expensive but fast: ** From the route `alternative_route` with `route_variants` Definitions; A single machine doesnt make a cost-free double formula for forgery. ')
$lines.Add('- **Direct basis of enforcement: ** Before changing a line, Must maintain its construction function, Keep the listed running entrances, and retain the same route for resumed exports or for more explicit equivalent exports. ')

$industrialRows = 0
foreach ($module in ($machines.Values | Sort-Object -Unique)) {
    $moduleMachines = @($machines.GetEnumerator() | Where-Object { $_.Value -eq $module } | Sort-Object Key)
    $lines.Add('')
    $lines.Add("### $module($($moduleMachines.Count) Station)")
    $lines.Add('')
    $lines.Add('| Machines | Construct function(F) | Operational processes and outputs | Stage | Route / Evidence Tag | Restoring exports |')
    $lines.Add('|---|---|---|---|---|---|')

    foreach ($machineEntry in $moduleMachines) {
        $machineId = $machineEntry.Key
        $constructionPath = Join-Path $recipeRoot "$machineId.json"
        if (-not (Test-Path -LiteralPath $constructionPath)) {
            throw "Industrial machine is missing construction recipe: $machineId"
        }
        $construction = Get-Content -Raw -LiteralPath $constructionPath | ConvertFrom-Json
        $functional = Get-FunctionalConstructionComponent -Recipe $construction
        if ($functional -in @('missing_F_component', 'invalid_F_component')) {
            throw "Industrial machine construction has no explicit functional component: $machineId"
        }

        $runtimeEntries = if ($industrialEntriesByMachine.ContainsKey($machineId)) {
            @($industrialEntriesByMachine[$machineId])
        } else {
            @()
        }
        $runtimeText = ''
        $stages = [System.Collections.Generic.List[string]]::new()
        $routeIds = [System.Collections.Generic.List[string]]::new()
        if ($runtimeEntries.Count -eq 0) {
            if ($machineId -ne 'palm_biomass_power_furnace') {
                throw "Industrial machine has no manifest runtime entry: $machineId"
            }
            $runtimeText = 'Specialized fuel-status machines: Oily brown -> FE(`tickPalmBiomassFurnace`)'
            $stages.Add('8')
            $routeIds.Add('biobased_industry')
        } else {
            $runtimeParts = [System.Collections.Generic.List[string]]::new()
            foreach ($runtimeEntry in $runtimeEntries | Sort-Object Id) {
                $recipe = Get-RecipeJson -Id $runtimeEntry.Id
                $shortId = $runtimeEntry.Id.Replace('ultratech:industrial_process/', '')
                $runtimeParts.Add("``$shortId`` -> $(Get-RecipeOutputSummary -Recipe $recipe)")
                $stage = Get-PropertyText -Value $runtimeEntry.Data -Name 'stage'
                if (-not [string]::IsNullOrWhiteSpace($stage)) {
                    $stages.Add($stage)
                }
                $routeId = Get-PropertyText -Value $runtimeEntry.Data -Name 'industrial_route'
                if (-not [string]::IsNullOrWhiteSpace($routeId)) {
                    $routeIds.Add($routeId)
                }
            }
            $runtimeText = $runtimeParts -join '<br>'
        }

        $uniqueRoutes = @($routeIds | Sort-Object -Unique)
        if ($uniqueRoutes.Count -eq 0) {
            throw "Industrial machine has no route contract: $machineId"
        }
        $routeSummary = [System.Collections.Generic.List[string]]::new()
        $recoverySummary = [System.Collections.Generic.List[string]]::new()
        foreach ($routeId in $uniqueRoutes) {
            if (-not $routes.ContainsKey($routeId)) {
                throw "Industrial machine references an unknown route '$routeId': $machineId"
            }
            $route = $routes[$routeId]
            $tags = @($route.evidence_tags) -join ', '
            $routeSummary.Add("``$routeId`` ($tags)")
            $recoverySummary.Add((Get-PropertyText -Value $route -Name 'recovery_route'))
        }

        $lines.Add((
                '| ``{0}`` | ``{1}`` | {2} | {3} | {4} | {5} |' -f
                $machineId,
                $functional,
                (ConvertTo-MarkdownCell $runtimeText),
                (($stages | Sort-Object -Unique) -join ', '),
                (ConvertTo-MarkdownCell ($routeSummary -join '<br>')),
                (ConvertTo-MarkdownCell (($recoverySummary | Sort-Object -Unique) -join '<br>'))
            ))
        $industrialRows++
    }
}

if ($industrialRows -ne $machines.Count) {
    throw "Ledger rendered $industrialRows industrial rows, expected $($machines.Count)."
}

$lines.Add('')
$lines.Add('## Four, Acceptance and acceptance mode of use')
$lines.Add('')
$lines.Add('1. Before changing a machine, Well locate the machine on the desk ID; Construct function, Run Entry, The route contract and the resumption of exports constitute the minimum set of reservations. ')
$lines.Add('2. If add a slow line, Fast or recovery lines, Must update the corresponding DataGen Source, Run the account again, And also by the formulation prototype, Progress, Inventory and re-engineering inventory audits. ')
$lines.Add('3. This account is with `ULTRATECH_FULL_RECIPE_RECONSTRUCTION_PLAN.md` Together, it constitutes the execution of evidence by machine: Programme explanation for change; The billing system proves where the changes are and they can still be restored. ')
$lines.Add('')
$lines.Add('## Five, Generate Authentication')
$lines.Add('')
$lines.Add('```powershell')
$lines.Add('.\scripts\generate-recipe-reconstruction-ledger.ps1')
$lines.Add('.\scripts\generate-recipe-reconstruction-ledger.ps1 -VerifyOnly')
$lines.Add('.\scripts\verify-recipe-reconstruction-inventory.ps1')
$lines.Add('.\scripts\verify-recipe-machine-alternatives.ps1')
$lines.Add('```')

$rendered = ($lines -join "`r`n") + "`r`n"
$outputPath = Join-Path $ProjectRoot 'docs\ULTRATECH_RECIPE_RECONSTRUCTION_MACHINE_LEDGER_2026-07-24.md'
if ($VerifyOnly) {
    if (-not (Test-Path -LiteralPath $outputPath)) {
        throw "Missing generated ledger: $outputPath"
    }
    $existing = Get-Content -Raw -LiteralPath $outputPath
    $normalize = {
        param([string]$Text)
        return $Text.Replace("`r`n", "`n").Replace("`r", "`n")
    }
    if ((& $normalize $existing) -ne (& $normalize $rendered)) {
        throw "Recipe reconstruction machine ledger is stale. Run .\scripts\generate-recipe-reconstruction-ledger.ps1"
    }
    Write-Host "PASS: machine ledger is synchronized ($($stageMachines.Count) stage machines, $industrialRows industrial machines)."
    return
}

[System.IO.File]::WriteAllText($outputPath, $rendered, [System.Text.UTF8Encoding]::new($false))
Write-Host "Wrote $outputPath ($($stageMachines.Count) stage machines, $industrialRows industrial machines)."
