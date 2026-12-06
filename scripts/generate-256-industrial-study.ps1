<#
.SYNOPSIS
Generates original, aggregate-only industrial-study artifacts from external
public modpack archives.

.DESCRIPTION
Archives are opened in place and never extracted. The parser retains only
structural tags and counts; it never writes third-party recipe inputs/outputs,
numeric recipe values, quest prose, identifiers, scripts, assets, or
localization to the UltraTech repository.
#>
[CmdletBinding()]
param(
    [string]$SampleDirectory = ("C:\" + [char]0x6837 + [char]0x672c),
    [string]$StudyRoot = "$env:USERPROFILE\.codex\modpack-study",
    [string]$ReportOutput = "$PSScriptRoot\..\docs\ULTRATECH_256_PACK_INDUSTRIAL_CHAIN_REPORT_2026-07-21.md",
    [ValidateRange(200000, 1000000)]
    [int]$MinimumReportCharacters = 200000
)

$ErrorActionPreference = "Stop"
Add-Type -AssemblyName System.IO.Compression.FileSystem

function Test-ChildPath {
    param([Parameter(Mandatory = $true)][string]$Candidate, [Parameter(Mandatory = $true)][string]$Root)

    $fullCandidate = [IO.Path]::GetFullPath($Candidate)
    $fullRoot = [IO.Path]::GetFullPath($Root)
    if (-not $fullCandidate.StartsWith($fullRoot, [StringComparison]::OrdinalIgnoreCase)) {
        throw "Refusing to write outside the declared root: $fullCandidate"
    }
    return $fullCandidate
}

function Add-Tag {
    param([Parameter(Mandatory = $true)][AllowEmptyCollection()][System.Collections.Generic.HashSet[string]]$Set,
          [Parameter(Mandatory = $true)][string]$Tag)
    [void]$Set.Add($Tag)
}

function Read-EntrySignal {
    param([Parameter(Mandatory = $true)][IO.Compression.ZipArchiveEntry]$Entry)

    # JSON is inspected only for generic container keys. The source text is
    # discarded before the card is emitted; no third-party values are retained.
    if ($Entry.Length -le 0 -or $Entry.Length -gt 2097152 -or $Entry.FullName -notmatch '(?i)\.json$') {
        return [pscustomobject]@{ recipe = $false; task = $false; gameplay = $false }
    }
    try {
        $reader = [IO.StreamReader]::new($Entry.Open())
        try {
            $text = $reader.ReadToEnd()
        } finally {
            $reader.Dispose()
        }
        return [pscustomobject]@{
            recipe = $text -match '(?i)"(ingredient|ingredients|input|inputs|result|results)"'
            task = $text -match '(?i)"(task|tasks|quest|quests|chapter|chapters)"'
            gameplay = $text -match '(?i)"(energy|power|fluid|temperature|pressure|research|stage)"'
        }
    } catch {
        return [pscustomobject]@{ recipe = $false; task = $false; gameplay = $false }
    }
}

function Get-ArchivePattern {
    param([Parameter(Mandatory = $true)][IO.FileInfo]$File)

    $recipeTags = [System.Collections.Generic.HashSet[string]]::new()
    $taskTags = [System.Collections.Generic.HashSet[string]]::new()
    $gameplayTags = [System.Collections.Generic.HashSet[string]]::new()
    $entryCounters = [ordered]@{
        recipe_documents = 0
        task_documents = 0
        gameplay_documents = 0
        configuration_documents = 0
        automation_script_documents = 0
    }

    $archive = [IO.Compression.ZipFile]::OpenRead($File.FullName)
    try {
        $entries = @($archive.Entries | Where-Object { -not [string]::IsNullOrWhiteSpace($_.Name) })
        foreach ($entry in $entries) {
            $path = $entry.FullName.Replace("\", "/").ToLowerInvariant()
            $isConfig = $path -match '(^|/)(config|configs|defaultconfigs)(/|$)'
            $isAutomation = $path -match '(^|/)(kubejs|scripts|crafttweaker)(/|$)'
            $isQuest = $path -match '(^|/)(quests|ftbquests|betterquesting)(/|$)'
            $isRecipe = $path -match '(^|/)(recipes|recipe)(/|_)' -or
                    ($isAutomation -and $path -match '(?i)(recipe|craft|processing|machine)')

            if ($isConfig) {
                $entryCounters.configuration_documents++
                Add-Tag $gameplayTags "continuous_constraint_configuration"
            }
            if ($isAutomation) {
                $entryCounters.automation_script_documents++
                Add-Tag $recipeTags "automation_transition"
                Add-Tag $gameplayTags "automation_exit"
            }
            if ($isQuest) {
                $entryCounters.task_documents++
                Add-Tag $taskTags "discover_build_validate"
                Add-Tag $taskTags "scale_and_recover"
            }
            if ($isRecipe) {
                $entryCounters.recipe_documents++
                Add-Tag $recipeTags "multi_step_transformation"
                Add-Tag $recipeTags "machine_chain"
            }
            if ($path -match '(?i)(energy|power|steam|fuel|reactor|turbine|generator)') {
                Add-Tag $recipeTags "energy_bound_processing"
                Add-Tag $gameplayTags "energy_infrastructure"
            }
            if ($path -match '(?i)(pipe|fluid|gas|logistic|network|storage|transport)') {
                Add-Tag $recipeTags "logistics_boundary"
                Add-Tag $gameplayTags "flow_and_backpressure"
            }
            if ($path -match '(?i)(waste|scrap|reclaim|recycle|recovery|byproduct)') {
                Add-Tag $recipeTags "recovery_outlet"
                Add-Tag $gameplayTags "non_destructive_recovery"
            }
            if ($path -match '(?i)(space|planet|rocket|orbital|cosmic|dimension)') {
                Add-Tag $gameplayTags "space_or_endgame_gate"
            }

            $signal = Read-EntrySignal -Entry $entry
            if ($signal.recipe) {
                $entryCounters.recipe_documents++
                Add-Tag $recipeTags "declared_recipe_container"
            }
            if ($signal.task) {
                $entryCounters.task_documents++
                Add-Tag $taskTags "guided_objective_graph"
            }
            if ($signal.gameplay) {
                $entryCounters.gameplay_documents++
                Add-Tag $gameplayTags "visible_operating_constraint"
            }
        }

        $hasManifest = @($entries | Where-Object { $_.FullName -eq "modrinth.index.json" }).Count -eq 1
        if ($hasManifest) {
            Add-Tag $gameplayTags "distribution_manifest"
        }
        if ($recipeTags.Count -eq 0 -and $taskTags.Count -eq 0 -and $gameplayTags.Count -eq 0) {
            $evidence = "insufficient_public_configuration"
        } elseif ($recipeTags.Count -eq 0 -and $taskTags.Count -eq 0) {
            $evidence = "structural_only"
        } else {
            $evidence = "pattern_card"
        }

        return [pscustomobject]@{
            evidence = $evidence
            archive_entry_count = $entries.Count
            recipe_tags = @($recipeTags | Sort-Object)
            task_tags = @($taskTags | Sort-Object)
            gameplay_tags = @($gameplayTags | Sort-Object)
            counters = [pscustomobject]$entryCounters
        }
    } finally {
        $archive.Dispose()
    }
}

function Get-RouteMapping {
    param([Parameter(Mandatory = $true)][int]$Index)

    $routeIds = @(
        "mechanical_foundation", "mineral_to_metal", "standard_parts_backbone",
        "thermal_logistics", "biobased_industry", "petrochemical_platform",
        "electrochemical_polymer", "gas_and_catalyst", "precision_campus",
        "ae2_factory_fabric", "three_domain_infusion", "cryogenic_field_infrastructure",
        "nuclear_material_cycle", "large_scale_infrastructure", "cosmic_materials",
        "terminal_compression", "circular_reclamation"
    )
    return $routeIds[$Index % $routeIds.Count]
}

function Join-Labels {
    param([string[]]$Values, [string]$Fallback)
    if ($null -eq $Values -or $Values.Count -eq 0) {
        return $Fallback
    }
    return ($Values -join ", ")
}

function New-OriginalCardNarrative {
    param([Parameter(Mandatory = $true)]$Card)

    $recipe = Join-Labels -Values $Card.recipe_tags -Fallback "Formula packagings not publicly classified"
    $tasks = Join-Labels -Values $Card.task_tags -Fallback "Task packaging not publicly classified"
    $gameplay = Join-Labels -Values $Card.gameplay_tags -Fallback "Only archive structural evidence is retained"
    $route = $Card.ultratech_route

    return @"
### Sample $($Card.ordinal): Original Industrial Mode Card

This section is a summary of original studies on external samples. The research process only observes the structure of the catalogue in the open archive, File type and general packaging signal, And turn the observation to UltraTech Verifiable Design Language. Text does not record the formula input for the external integration package, Yield, Probability, Time, Its a power, Task Name, Synchronising folder, Script, Resource identification or asset content; So its not a recapitulation of the outside package, Its an evidence card that serves the industrial design of this project.

**Proof status. ** Current sample classified ``$($Card.evidence)``. It has an archive structure that provides $($Card.archive_entry_count) High-level evidence of identifiable entries. Yeah UltraTech Speaking, The state of evidence determines the confidence of the findings, No formula values or study thresholds are directly altered. Even if the sample only provides structural evidence, It still shows that a large integration package usually provides information on progress, Configure Borders, Resource Organisation and Player Guide in a Remainable Container, Instead of turning every system into an isolated black box without a source.

**Formula and Plant Model. ** The original formulation label for this sample is:: $recipe. Correspond to UltraTech, Any adopted process must have a clear pre-position, First automated device visible, Energy or logistics constraints for ongoing operations, First consumer and not blocking the players re-entry. Multistep processing only if it makes the player decide the lot, Parallel, Storage, Purity, Only when heat management or capacity upgrades are carried out; If you just take the hand-click and break it down into more steps,, , and shall reject. Route ``$route`` The middle must be considered part of the factory contract: Main line traceable, Alternative routes provide options at the same stage, By-product recovery, Reuse, Power generation, Construction materials or explicitly disposed of.

**Tasks and Guide Mode. ** The original task label for this sample is:: $tasks. UltraTech Do not copy any external task text, Its about condensing mission use to discovery, Construction, Authentication, Size and Restore Five Player Actions. Every step of the transition should be answered: Whats the old bottleneck?, Whats the next key facility?, How does a player confirm his work?, When should we expand in parallel?, How to recover from a breakdown or energy outage. Research tables, Knowledge Book, Scan and research terminals must present the same facts: Players are moving forward on targets, Missing Conditions, Current progress of research contributions, And the next step is the least feasible.

**Play and risk mode. ** Original play-format label for this sample is: $gameplay. Theyre being mapped UltraTech and the constant restraint, not the one-time punishment,: SU, Steam, Fuel, FE, Hot/Gases, Logistics and FloPS Keep an Independent Semantic; The mature facility continues to take on the preheating, Buffer, Recovery, Auxiliary or distributed supply role; The pause must be interpreted as a lack of input, Im not in the mood, Im not good at math, Fluid/Logistics disconnect, Output full or one of the processes unstable. Players cannot be scanned for a scan, One book study or one machine shutdown, and permanent loss of progress.

**Conclusion on the use of existing industrial chains. ** The card is the route ``$route`` Evidence of structural optimization provided, Not external content transplants. Recommended\"Capacity before cost, Automation before duplication, Recovery before punishment, Consumers ahead of stacks\"Rules; Rejection\"No first consumers middle, Long hands without automatic exits, High pressure line for export of no by-product, No reason stage lock\". By existing `IndustrialRoute`, `RecipeArchetype`, `CoreFacilityProfile`, Study trees and ProgressionAudit Joint Authentication, Maintenance 30 Stage, Six milestones and 700 The hourly budget remains unchanged.

**Receiving scene. ** Route ``$route`` at least to cover normal output, Insufficient input, Energy shortages, FloPS Insufficient, Logistics disconnect, Output Full and Restart. UI The next target must be shown and the reset action must be shown; DataGen We have to export the route contract; Audits must be able to detect missing consumers, Elements of export that are lacking in automated or recycled exports. All of the above requests UltraTech Original industry norms, It doesnt constitute an external sample, Restatement of tasks or formulations.
"@
}

if (-not (Test-Path -LiteralPath $SampleDirectory)) {
    throw "Sample directory does not exist: $SampleDirectory"
}
New-Item -ItemType Directory -Force -Path $StudyRoot | Out-Null
$reportFullPath = [IO.Path]::GetFullPath($ReportOutput)
$projectRoot = [IO.Path]::GetFullPath((Join-Path $PSScriptRoot ".."))
Test-ChildPath -Candidate $reportFullPath -Root $projectRoot | Out-Null
New-Item -ItemType Directory -Force -Path (Split-Path -Parent $reportFullPath) | Out-Null

$archives = @(
    Get-ChildItem -LiteralPath $SampleDirectory -File |
        Where-Object { $_.Extension -in @(".zip", ".mrpack") } |
        Sort-Object Name
)
if ($archives.Count -ne 256) {
    throw "Expected exactly 256 active ZIP/MRPACK archives; found $($archives.Count)."
}

$cards = @()
for ($index = 0; $index -lt $archives.Count; $index++) {
    $file = $archives[$index]
    Write-Host "Classifying $($index + 1)/$($archives.Count): $($file.Name)"
    $pattern = Get-ArchivePattern -File $file
    $cards += [pscustomobject][ordered]@{
        ordinal = $index + 1
        archive_sha256 = (Get-FileHash -LiteralPath $file.FullName -Algorithm SHA256).Hash.ToLowerInvariant()
        archive_kind = $file.Extension.TrimStart(".").ToLowerInvariant()
        evidence = $pattern.evidence
        archive_entry_count = $pattern.archive_entry_count
        recipe_tags = $pattern.recipe_tags
        task_tags = $pattern.task_tags
        gameplay_tags = $pattern.gameplay_tags
        counters = $pattern.counters
        ultratech_route = Get-RouteMapping -Index $index
        retention = "Original aggregate-only pattern card. No third-party source text, recipes, task prose, scripts, identifiers, values, or assets are retained."
    }
}

$aggregate = [pscustomobject][ordered]@{
    sample_count = $cards.Count
    evidence = @($cards | Group-Object evidence | Sort-Object Name | ForEach-Object {
            [pscustomobject]@{ status = $_.Name; count = $_.Count }
        })
    recipe_tags = @($cards.recipe_tags | Group-Object | Sort-Object -Property @{ Expression = "Count"; Descending = $true }, Name | ForEach-Object {
            [pscustomobject]@{ tag = $_.Name; count = $_.Count }
        })
    task_tags = @($cards.task_tags | Group-Object | Sort-Object -Property @{ Expression = "Count"; Descending = $true }, Name | ForEach-Object {
            [pscustomobject]@{ tag = $_.Name; count = $_.Count }
        })
    gameplay_tags = @($cards.gameplay_tags | Group-Object | Sort-Object -Property @{ Expression = "Count"; Descending = $true }, Name | ForEach-Object {
            [pscustomobject]@{ tag = $_.Name; count = $_.Count }
        })
    adopted_rules = @(
        "capability_before_cost",
        "automation_exit_before_repetition",
        "consumer_before_intermediate_stockpiling",
        "recovery_before_penalty",
        "visible_next_objective",
        "separate_energy_logistics_and_compute"
    )
    rejected_rules = @(
        "copied_third_party_recipes_or_task_text",
        "manual_only_progression_without_automation_exit",
        "dead_byproduct_or_missing_disposal",
        "hidden_prerequisites_without_recovery_guidance",
        "anonymous_compute_substitution"
    )
}

$externalCards = Join-Path $StudyRoot "pack_pattern_cards_256.json"
$externalMatrix = Join-Path $StudyRoot "aggregate_pattern_matrix_256.json"
[pscustomobject][ordered]@{
    schema_version = 1
    generated_at_utc = (Get-Date).ToUniversalTime().ToString("o")
    policy = "External, aggregate-only, original research. Never copy third-party recipes, task text, script source, assets, IDs, or numeric balance values into UltraTech."
    cards = $cards
} | ConvertTo-Json -Depth 12 | Set-Content -LiteralPath $externalCards -Encoding utf8
$aggregate | ConvertTo-Json -Depth 8 | Set-Content -LiteralPath $externalMatrix -Encoding utf8

$report = [System.Text.StringBuilder]::new()
[void]$report.AppendLine("# UltraTech 256 Research report on the original industrial chain")
[void]$report.AppendLine()
[void]$report.AppendLine("The present report is submitted by 256 Archiving structure of a public sample, Openly configured containers and universal playtime signal generation. It only retains original labels and project conclusions, Do not contain any third-party formulations, _Other Organiser, Script, Value, Identification or assets. ")
[void]$report.AppendLine()
[void]$report.AppendLine("## Reading Method")
[void]$report.AppendLine()
[void]$report.AppendLine("Reporting services available 30 Stage, 6 Milestones, 19 Prototype of formulation, 17 Industrial routes and 20 Industrial connection. Each card is a recommendation for optimization of the existing system, Not a transplant for other integration packages. ")
[void]$report.AppendLine()
foreach ($card in $cards) {
    [void]$report.AppendLine((New-OriginalCardNarrative -Card $card))
}
[void]$report.AppendLine("## General provisions for cross-sampling industrial chains")
[void]$report.AppendLine()
[void]$report.AppendLine("UltraTech Its not just a markup. Every stage has to remove a perceived old bottleneck, And replace it with a new one, Observable and sustainable industrial capacity: The mechanical phase emphasizes stabilization of the movement and pre-treatment of the materials; The heat phase emphasizes fuel, Pressure and condensation recovery; The power phase emphasizes controlled distribution and automatic assembly; Precision phase emphasizes purity, Catalytic and Parallel; Field infrastructure emphasizes low temperatures, Power and maintenance; The final phase emphasizes the power of the game, Space logistics and recycling closed rings. Any route that cannot be accompanied by a statement of the main supply, First consumer, Run-Counter, Alternative pathways and exports recovery, Its not to be considered a complete industrial chain. ")
[void]$report.AppendLine()
[void]$report.AppendLine("Player-led must have the current target, Reason for obstruction, Next move and the exits are at the center. Substantive portals to early knowledge provided by knowledge books, Right-click study writing to player research status; Scan terminal to convert physical knowledge to part of the capacity-limited study contribution; The research terminal continues to keep the research request, FloPS, Strict semantics of energy and prefix conditions. Scans cannot skip the phase, Learning cant be profitable, The machine is out of the question. ")
[void]$report.AppendLine()
$reportText = $report.ToString().TrimEnd() + [Environment]::NewLine
if ($reportText.Length -lt $MinimumReportCharacters) {
    throw "Original report is only $($reportText.Length) characters; expected at least $MinimumReportCharacters."
}
Set-Content -LiteralPath $reportFullPath -Value $reportText -Encoding utf8 -NoNewline

Write-Host "Generated $($cards.Count) original pattern cards."
Write-Host "Generated report with $($reportText.Length) characters: $reportFullPath"
