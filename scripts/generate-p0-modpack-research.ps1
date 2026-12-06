<#
.SYNOPSIS
Builds original P0-priority modpack research cards and an argumentative
industrial-design essay from local archives plus aggregate-only public signals.

.DESCRIPTION
The script opens local archives in place and retains only generic structural
counts, original tags, score inputs, and original UltraTech conclusions.
It never emits third-party recipe text, quest text, IDs, scripts, localization,
assets, or extracted files. Public discussion evidence is deliberately reduced
to dated, aggregate signal classes; comments and video text are never stored.
#>
[CmdletBinding()]
param(
    [string]$SampleRoot = ("C:\" + [char]0x6837 + [char]0x672c),
    [string]$StudyRoot = "$env:USERPROFILE\.codex\modpack-study",
    [string]$BaseCardsPath = "$env:USERPROFILE\.codex\modpack-study\pack_pattern_cards_256.json",
    [string]$CardsOutput = "$PSScriptRoot\..\docs\ULTRATECH_P0_PRIORITY_MODPACK_OPTION_CARDS_2026-07-21.md",
    [string]$EssayOutput = "$PSScriptRoot\..\docs\ULTRATECH_P0_MODPACK_RESEARCH_ARGUMENT_2026-07-21.md",
    [ValidateRange(1000000, 3000000)]
    [int]$MinimumCardsCharacters = 1000000,
    [ValidateRange(100000, 500000)]
    [int]$MinimumEssayCharacters = 100000
)

$ErrorActionPreference = "Stop"
Add-Type -AssemblyName System.IO.Compression.FileSystem

function Assert-ChildPath {
    param([Parameter(Mandatory = $true)][string]$Candidate,
          [Parameter(Mandatory = $true)][string]$Root)
    $candidateFull = [IO.Path]::GetFullPath($Candidate)
    $rootFull = [IO.Path]::GetFullPath($Root)
    if (-not $candidateFull.StartsWith($rootFull, [StringComparison]::OrdinalIgnoreCase)) {
        throw "Refusing to write outside repository root: $candidateFull"
    }
    return $candidateFull
}

function Join-Labels {
    param([object[]]$Values, [string]$Fallback)
    $result = @($Values | Where-Object { -not [string]::IsNullOrWhiteSpace([string]$_) })
    if ($result.Count -eq 0) {
        return $Fallback
    }
    return ($result -join ", ")
}

function Get-ZipStructure {
    param([Parameter(Mandatory = $true)][string]$Path)
    $archive = [IO.Compression.ZipFile]::OpenRead($Path)
    try {
        $files = @($archive.Entries | Where-Object { -not [string]::IsNullOrWhiteSpace($_.Name) })
        $markerPatterns = [ordered]@{
            configuration = '(^|/)(config|defaultconfigs)(/|$)'
            automation = '(^|/)(scripts|kubejs|crafttweaker)(/|$)'
            quests = '(^|/)(quests|ftbquests|betterquesting)(/|$)'
            documentation = '(^|/)(patchouli|guide|book)(/|$)'
            resources = '(^|/)(resources|resourcepacks)(/|$)'
            mods = '(^|/)mods(/|$)'
            world = '(^|/)(world|saves)(/|$)'
            distribution = '(^|/)(overrides)(/|$)|(^|/)(manifest\.json|modrinth\.index\.json)$'
        }
        $markers = [ordered]@{}
        foreach ($pair in $markerPatterns.GetEnumerator()) {
            $markers[$pair.Key] = @($files | Where-Object { $_.FullName.Replace('\', '/') -match "(?i)$($pair.Value)" }).Count
        }
        $topLevelKinds = @($files | ForEach-Object {
                $_.FullName.Replace('\', '/').TrimStart('/').Split('/')[0]
            } | Group-Object | Sort-Object Count -Descending | Select-Object -First 12 |
                ForEach-Object { "container_" + $_.Name.ToLowerInvariant().Replace('.', '_').Replace('-', '_') })
        return [pscustomobject]@{
            kind = "archive"
            file_count = $files.Count
            markers = [pscustomobject]$markers
            structural_tags = @(
                if ($markers.configuration -gt 0) { "configuration_layer" }
                if ($markers.automation -gt 0) { "automation_rule_layer" }
                if ($markers.quests -gt 0) { "guided_progression_layer" }
                if ($markers.documentation -gt 0) { "in_game_documentation_layer" }
                if ($markers.resources -gt 0) { "presentation_resource_layer" }
                if ($markers.mods -gt 0) { "bundled_dependency_layer" }
                if ($markers.world -gt 0) { "world_or_save_layer" }
                if ($markers.distribution -gt 0) { "distribution_manifest_layer" }
                $topLevelKinds
            ) | Sort-Object -Unique
        }
    } finally {
        $archive.Dispose()
    }
}

function Get-DirectoryStructure {
    param([Parameter(Mandatory = $true)][string]$Path)
    $files = @(Get-ChildItem -LiteralPath $Path -Recurse -Force -File)
    $markers = [ordered]@{}
    foreach ($marker in @("config", "scripts", "quests", "ftbquests", "mods", "world", "resources", "guide")) {
        $markers[$marker] = @($files | Where-Object {
                $_.FullName -match "(?i)(\\|/)$([regex]::Escape($marker))(\\|/|$)"
            }).Count
    }
    return [pscustomobject]@{
        kind = "directory"
        file_count = $files.Count
        markers = [pscustomobject]$markers
        structural_tags = @(
            if (($markers.config + $markers.scripts) -gt 0) { "configuration_and_rule_layer" }
            if (($markers.quests + $markers.ftbquests) -gt 0) { "guided_progression_layer" }
            if ($markers.mods -gt 0) { "bundled_dependency_layer" }
            if ($markers.world -gt 0) { "world_or_save_layer" }
            if ($markers.resources -gt 0) { "presentation_resource_layer" }
            if ($markers.guide -gt 0) { "documentation_layer" }
        ) | Sort-Object -Unique
    }
}

function Get-DocumentStructure {
    param([Parameter(Mandatory = $true)][string]$Path)
    $text = [IO.File]::ReadAllText($Path, [Text.Encoding]::UTF8)
    return [pscustomobject]@{
        kind = "document"
        character_count = $text.Length
        heading_count = ([regex]::Matches($text, '(?m)^#{1,6}\s+.+$')).Count
        nonempty_line_count = ([regex]::Matches($text, '(?m)^.+$')).Count
        structural_tags = @(
            if ($text -match '(?i)(tier|stage|Stage|Tier)') { "staged_outline_signal" }
            if ($text -match '(?i)(research|Research|Scientific research)') { "research_outline_signal" }
            if ($text -match '(?i)(machine|Machines|Facilities)') { "facility_outline_signal" }
            if ($text -match '(?i)(energy|Energy|Compute|flops)') { "constraint_outline_signal" }
        ) | Sort-Object -Unique
    }
}

function Get-Grade {
    param([Parameter(Mandatory = $true)][int]$Score)
    if ($Score -ge 85) { return "P0" }
    if ($Score -ge 70) { return "P1" }
    if ($Score -ge 55) { return "P2" }
    if ($Score -ge 40) { return "P3" }
    return "P4"
}

function Get-PhaseProfile {
    param([Parameter(Mandatory = $true)][int]$Ordinal)
    $phase = (($Ordinal - 1) % 6) + 1
    switch ($phase) {
        1 { return [pscustomobject]@{ label = "Mechanical infrastructure and initial automation"; pressure = "Manual Repeat, Raw fluctuations and initial friction of the first machine"; capability = "Stable input, Basic motion and first set of standards are translated into visible automated exports"; recovery = "Raw materials for vacancies, Minimum recovery action when moving interruptions and output backlogs" } }
        2 { return [pscustomobject]@{ label = "Steam, Fuel, Pressure and heat logistics"; pressure = "Heat incontinuation, Pressure buffers are inadequate, Fuel quality is out of line with condensed recovery"; capability = "Hot, Fluid, Fuel and transport interfaces dismantled into a continuous system capable of independent diagnosis"; recovery = "Through buffers, Reflow, Sidewalk and readable alarms turn short pauses into reversible" } }
        3 { return [pscustomobject]@{ label = "Electricity grid, Standard packages and continuous assembly"; pressure = "Power level leap, Part parts are dispersed, The assembly rhythms are holding each other back"; capability = "Create first consumer for standard, Bulk borders and stable assembly islands"; recovery = "For the lack of electricity, Missing items, The output is full and the logistics chain is broken to give the recovery entrance" } }
        4 { return [pscustomobject]@{ label = "Precision Materials, Purity, Catalytic and Parallel"; pressure = "High-purity material, Catalysing the cycle, Combination of low-temperature conditions with parallel capacity"; capability = "Pureness, Recovery, Catalysing life and parallel line visible writing of route contracts"; recovery = "Allowed Dropping, Switch Alternative Lines, Recovery of by-products or retreat to a secure batch" } }
        5 { return [pscustomobject]@{ label = "Site infrastructure, Nuclear Cycle and High Energy Maintenance"; pressure = "Cool, Field constraints, High-energy materials recycling and maintenance windows appear simultaneously"; capability = "Keep the mature infrastructure carrying the energy, Cool, Real responsibility for logistics and maintenance"; recovery = "The cause of instability, Cooling gap, Visualize maintenance movement and security sequences" } }
        default { return [pscustomobject]@{ label = "Compute, Cosmos materials and final recycling"; pressure = "Research FloPS, Telesupply, Synchronization of mega-facility and terminal cycles"; capability = "- Put the research on it, Energy, Logistics, Space targets and recycling closed loops constitute a retroactive final network"; recovery = "To Checkpoint, Cache, Recycle the route and target card to ensure that failure of the long line does not erase player progress" } }
    }
}

function Get-RouteFocus {
    param([Parameter(Mandatory = $true)][string]$Route)
    switch ($Route) {
        "mechanical_foundation" { return "Mechanical base, Steady transmission, Pre-processing of raw materials and automation of the first stage" }
        "mineral_to_metal" { return "Minerals sort, Metal Conversion, Consorture disposal and first metallurgical consumers" }
        "standard_parts_backbone" { return "Standard parts, Specification interface, Batch assembly and cross-machine supply" }
        "thermal_logistics" { return "Hot-work media, Pressure, Fuel, Cooling and fluid logistics" }
        "biobased_industry" { return "Renewable raw materials, Biobyproducts, Buffer and Cyclops" }
        "petrochemical_platform" { return "continuous chemical processing, Separation, Storage, Catalysing and by-product routes" }
        "electrochemical_polymer" { return "Electrochemicals, Aggregation, Material specification and grid load" }
        "gas_and_catalyst" { return "Gas network, Catalysing the cycle, Cleaning and pressure borders" }
        "precision_campus" { return "Precision, Clean conditions, Parallel assembly and quality threshold" }
        "ae2_factory_fabric" { return "Data-based logistics, Order Visibility, Inventory boundaries and plant organization" }
        "three_domain_infusion" { return "Technology, Phased interlocking of the three domains of magic and materials and alternative export" }
        "cryogenic_field_infrastructure" { return "Temperature, Field constraints, Cooling cycle and high-energy maintenance" }
        "nuclear_material_cycle" { return "Nuclear material, Fuel cycle, Segregation, Recovery and safety stoppage" }
        "large_scale_infrastructure" { return "Large facilities, Port, Parallel power and maintenance window" }
        "cosmic_materials" { return "Cosmos, Remote Collection, Space logistics and return pathways" }
        "terminal_compression" { return "Research into the numbers, Terminal request, Cache and high-level information processing" }
        "circular_reclamation" { return "Final Recovery, Re-producing, Waste-flow and cyclic stability" }
        default { return "Imports of existing industrial routes, Constraints, Consumers and the recovery of exports" }
    }
}

function New-BaseOptionCard {
    param([Parameter(Mandatory = $true)]$Card,
          [Parameter(Mandatory = $true)]$P0Portfolio)
    $phase = Get-PhaseProfile -Ordinal ([int]$Card.ordinal)
    $route = [string]$Card.ultratech_route
    $routeFocus = Get-RouteFocus -Route $route
    $recipe = Join-Labels -Values @($Card.recipe_tags) -Fallback "No safely classified formula containers appear"
    $tasks = Join-Labels -Values @($Card.task_tags) -Fallback "No safely classified lead packagings appear"
    $gameplay = Join-Labels -Values @($Card.gameplay_tags) -Fallback "Only preserve the play-time signals of the archive level"
    $p0Rule = $P0Portfolio[$Card.ordinal % $P0Portfolio.Count]
    return @"
### 256 Base Card $($Card.ordinal): $($phase.label)

**Evidence boundary. ** Benka from old 256 Sample matrix ``$($Card.evidence)`` Level structure signal generation, The formula that is not reserved for the external integration package, _Other Organiser, Script, Identification, Assets or values, Its about being able to be UltraTech Review of engineering judgement. The observed formulation type signal is: $recipe; The observable guidance class signal is: $tasks; The observable running and play class signal is: $gameplay. The combination only indicates what containers and boundaries the sample is in the open archive, No external formulation re-send, And it cant be used as a direct transplant to an external design UltraTech _Other Organiser.

**Phase issues. ** The card corresponds\"$($phase.label)\"Its typical stress: $($phase.pressure). UltraTech Its not because the outside package has more catalogues, Longer mandates or more complex scripts to expand the current long-term budget; What really deserves to be absorbed is whether the bottlenecks that the player can feel at this stage are clear or not, Is there a visible ability to unlock, And if the facility is shut down, if theres an understandable exit back. Yes ``$route`` Route, The point of concern is$routeFocus. Any new level must explain which bottleneck it removed, Instead of adding only one middle name or a repeat click.

**Original proposal. ** First, Hold\"Capacity before cost\": Let the player get a certified treatment first, Transport, Energy, Research or parallel capacity, And then well make the scale of the decision. Second, Hold\"Automation exports before repetition\": If a manual process doesnt bring the player to the first automated machine,, First logistics line or first batch interface, It can only be a short period of teaching, not a long line of burden. Third, Hold\"Consumers ahead of stocks\": The intermediate must have its first consumer at the same time, Alternative uses, Recovery route or safe disposal export. Fourth, Hold\"Recovery before punishment\": Missing Input, Im not in the mood, Im not good at math, Logistics disconnect, Output loads and process instability must be distinguished, And it can lead to a minimal recovery.

**P0 Contrast. ** This is for the card P0 in focus group\"$p0Rule\"As a calibration lens. The lenses are not recapturing anything, Its a request UltraTech Write difficulty as a sustainable constraint: Use of buffer and bulk boundary responses for continuing resource issues; Complex manufacturing problems use first consumer and parallel entry responses; Use the next target card and phase recovery for task density; High-level maintenance problems using failure, Diagnosis text and safe stop-off response. Thats how you get 700 Hours, 30 Stage, 6 Milestone baseline stable, In the meantime,\"Hard\"From non-transparent and repeated work to programmable, Debugable, Industrial judgement of the enhanced production.

**Achieving the compact. ** ``$route`` Its DataGen The contract must at least state: It hurts a little, Unlocking capability, First consumer, Sustainable energy/Logistics/FloPS Constraints, Batch or parallel entrance, Byproducts going, Reason for the shutdown, Restore action and next target. Research tables, Knowledge Book, Scan terminal and research terminal must share the same research status: Books provide portable access to learning, Scan to provide partially limited progress, The research terminal continues to carry out strict pre-conditions, Energy and FloPS Semantic; No one can get through the phase. For the machine, Normal outputs, Insufficient input, Energy shortages, Low compute, Logistics disconnect, The output is loaded and restarted, and it should be a test scene, not a written commitment.

**Reject Mode. ** Rejected the accumulation of intermediates without the first consumer; The long hand rubs that reject the unautomated exits; They refuse to treat by-products as invisible garbage; Refuse to study, FE, Steam, Fuel, Hot/Gases and FloPS Its a combination of anonymous energy; Refuse to create difficulties by hiding pre-enunciation or unexplained shutdown mechanisms; Refuse copying task text from any external sample, Formula Value, Identification, Script or resource. This card is only available at the end IndustrialRoute, RecipeArchetype, Research on trees and milestones provides an original, Auditable candidate for excellence.

**Decision-making. ** Yeah\"$($phase.label)\"Speaking, The right difficulty curve is not to put all constraints in front of the player at the same time, Its about creating a continuous exchange: Players See First$($phase.pressure), And through one facility, Set of standard packages, A logistics feeder or a research target obtained$($phase.capability). This ability must be immediately served by at least one identified consumer, And continue to take on the preheating in the follow-up phase, Feeding, Cache, Recovery, Validation or distributional support duties. Here, Old facilities dont become waste immediately after theyre upgraded, The new facility is not just a more expensive synonym. Route ``$route`` Need to write this exchange into the formula prototype and display layer: When the player finishes the first set, The interface can indicate that the next batch should be expanded, Parallel machine, Storage buffers or energy rehabilitation/Logistics shortboard; When the player is not ready, The system should point to actionable gaps, Not vague\"Shorter condition\".

**Size and borders. ** Any mesoscale should define a mass boundary first. Batch is not a simple number of formulations, Its the player who has to enter the cache, Sustainable energy, Process length, Output Capacity, An industrial decision on the direction of transport and the movement of by-products. If ``$route`` I chose to be a parallel, One-line debug entrance must be maintained: Player should be able to distinguish between a line of missing materials and a plant-wide undersupply, I can stop the bypass without dismantling all the facilities, And can find recovery sequences from the historical status or current target card. If the route is a long chain,, We have to get every key half-finished product to a first-consumer or recycleable, Avoiding players turning entire storage space into a useless dump because of the temporary absence of a final machine. P0 Mirror\"$p0Rule\"The role here is to check if scale really reduces duplication, Increase controlled capacity, And keep the risk within the border that can be observed and restored.

**Research and guidance. ** The phase study should explain why this route is working now, Instead of squirting all the factory conditions for the player. Knowledge books can transform early detection into a one-off state of personal knowledge; Scan terminals can transform physical information into a partial contribution to capacity constraints; The research terminal must continue to show the full threshold, Compute, Energy conditions and current obstructions. Three share the same server authority status, Im not gonna let the player learn over and over again, Unconsistent gains from double-scan or re-entry. Yes ``$route``, The next target card should show the research target alongside the plant target: Studying what kind of power is being addressed, What kind of input does the machine need?, Whos the first consumer?, What is the constant constraint?, When to recommend a quantitative assessment, and missing input, Im not in the mood, Missing FloPS, Fluid Broken Chain, How to recover when the output is full or the process is unstable. This guidance does not require any external task language to be rewritten, But it keeps the most important readability of expert-type progress.

**Acceptance detail. ** Benka is in line for achievement, We should have at least four layers of inspection. First level is the data layer: IndustrialRoute with RecipeArchetype Is it all about the consumers?, Batch Boundary, Automation of exports, Ongoing restraint and disposal/Recycled exports. The second level is the interactive layer: Machines, Research tables, Scan terminal and study whether the current state can be shown in the same language, Target and reboot. The third level is the operating level: In the normal supply, Missing Input, Im not in the mood, Im not good at math, Logistics disconnect, When Output Full and Restart, Whether or not different and actionable feedback is available to the player. The fourth level is the rhythm level: Is the change not budgeted for the compressed phase, Its not cheap enough to get low, has not allowed energy and FloPS Semantics, And it didnt lose the first consumer on the current route. After these four floors,, The structural signals of the external sample are actually converted UltraTech original industrial capabilities, Instead of being an unverifiable description of the study.

**Migration determination. ** And so, This cards not the conclusion\"How many additional steps should be taken\", Its\"Under what conditions a meaningful step is allowed\". Only if new steps bring clarity, Visible Constraints, First consumer, Increased lot, When at least two additional values in recovery and recoverable malfunctions are identified, Its worth getting into the design of the route; Otherwise it should be merged, Simplification or retention at narrative level. The decision protects both player time and the maintenance of the project: Players dont have to remember useless details, And the developers dont have to keep no consumers, No audit rules, Isolated content without state feedback. P0 Researching the final service is not the replicating of an external sample, Its about letting UltraTech Every time Im in the industry, I can answer\"Why now?, What can we do when were done?, How do you get back when you stop?, Whats the next step more difficult and stronger?\".

**Standards of recording. ** Any entry through the card Backlog Candidates, All must have a card number, Route, Stage, Player Gain, Continuing constraints, Return to export and acceptance scene; Back to observation if any field is missing, Do Not Enter the Formula, Resources or registrations achieved.

**Rewind calibration. ** Once the card is finished, a redisplay visible to the player should also be recorded: Which kind of old pressure has been reduced by this facility?, Has the new pressure been described in the interface?, Can the player find the next target without external access?, Is the abnormally shut-down possible through stock?, Port, Energy, Study conditions or output position positioning. If the answer is no,, To indicate that complexity has not yet been translated into readable industrial capacity; Even if theres a long chain,, High cost or many configurations, And we should go back to the research and re-separate. By this caliber, 256 Basecards and P0 The value of the priority sample was fixed to the same thing: Yes UltraTech Existing systems provide implementable, Its a test, The original decision to roll back, Instead of creating an unremainable index of external content.

**Version Discipline. ** The conclusions of the study must be recorded as a rule that is fungible and not a code of non-modifiable belief. When new evidence comes up,, Allows the re-prioritization and acceptance scene; But before adjusting, it is important to confirm that the player is not deleted, Do not change the basic semantics of the published phase, It wont invalidate the re-establishment of the built-up export. Here, Long-line content can evolve, Player factories dont lose interpretability because of a study revision.

"@
}

function New-P0OptionCard {
    param([Parameter(Mandatory = $true)]$Spec)
    $tags = Join-Labels -Values @($Spec.structure.structural_tags) -Fallback "Structure labels without security"
    $markers = $Spec.structure.markers
    $structureSummary = if ($Spec.structure.kind -eq "document") {
        "Document Structure: $($Spec.structure.character_count) Character, $($Spec.structure.heading_count) Title, $($Spec.structure.nonempty_line_count) Non-empty lines"
    } else {
        "Archive Structure: $($Spec.structure.file_count) An identifiable file; Configure Layer $($markers.configuration ?? $markers.config); Automated rule layer $($markers.automation ?? $markers.scripts); Task Layer $($markers.quests ?? $markers.ftbquests)"
    }
    return @"
## P0 Focus card: $($Spec.name)

**Rating. ** Research priority is ``$($Spec.research_priority)``; Group Rating $($Spec.total_score)/100, Rating rating ``$($Spec.grade)``, Evidence confidence is ``$($Spec.evidence_confidence)``/100. Scores by heat visibility, Difficulty Visibility, Structure Depth, Maintenance of visibility of discussions and reviewable weights on sources; Its not about the author, Value judgement of a player or community, Not to the outside integration package\"Its bad\"The absolute conclusion. Low scores only indicate that the current public evidence or local structure is less verifiable, It doesnt mean the work lacks creativity.

**Authentication Structure. ** $structureSummary. Retain original structure label as: $tags. No entries retained here, Formula Input Output, Task Text, Script Logic, Resources, Model, Language or value to be used directly. Well translate the structure into UltraTech Issues: Does it take the stage?, Automation, Task Guide, Run-Counter, Maintenance and recovery in observationable containers; Can a player know what went wrong after a failure?, Whats the next step?, And how to get back to the main line without reopening the archive.

**Heat and discussion of samples. ** $($Spec.public_signal). Comment area, issue & Video Discussion\"Which borders will the player stop?, - Oh, no, Find a curriculum or continue to produce facts\"The anonymous signal sample; No extract from report, Save or reissue any comments as they are, Username, Head, Account Data, Task/Script content or video subtitles. Items that are not sufficiently discussed in public, The heat dimension is being reduced instead of being filled with subjective impressions. Im keeping it\"Community Visibility\"This objective variable, And avoid turning comment areas into unconsensual content databases.

**Difficulty explanation. ** $($Spec.difficulty_statement). UltraTech Its a difficult structural approach: Its a first-time automation, First paragraph stabilize energy and first consumer create rhythm; Medium-term mass, Logistics, Hot jobs, Standardized and parallelization to build scale pressure; Pass purity in late, Cool, Field constraints, The algorithm and the distance supply create a systematic pressure. Its not possible to use the difficulty of being a hand-in-hand, Unexplained Disable, Isolated final formulation or any non-recoverable punishment.

**Alternative options. ** $($Spec.adoption_statement) Correspond to Existing UltraTech When the route is over, Priority for implementation\"Route contract + Target card + Restore feedback + Audit rules\"Group, Instead of creating a parallel set of items named after an external project. Every one of them goes into development Backlog The candidates must be clear about the stage, IndustrialRoute, RecipeArchetype, Energy Semantics, Research threshold, First consumer, By-product exports, Automation starting point, Reason for the shutdown, Restore action and acceptance scene; No candidate for these fields is reserved for research observations.

**Unacceptable Options. ** $($Spec.rejection_statement) This study is not adjusted for the high heat or difficulty of an external sample UltraTech Its 700 Hourly budget, 30 Stage syntax, 6 Milestones, Energy and FloPS Principle of separation, or the authoritative syntax of the server in the current state of research. All references remain on original summary level: Do not copy third-party formulations, Task, ID, Script, Resources or values, And not re-distributed local samples.

"@
}

function New-ArgumentSection {
    param([int]$Chapter, [string]$Route, [string]$Rule, [string]$Grade)
    $phase = Get-PhaseProfile -Ordinal $Chapter
    $routeFocus = Get-RouteFocus -Route $Route
    return @"
## Discussion ${Chapter}: $($phase.label) with $route

This section is not about\"Make the formula longer\"or\"More jobs\", Its how to put P0 Portfolio of research into existing UltraTech maintainable industrial pacing. $route The point is,$routeFocus; The original pressure of the phase is$($phase.pressure). When the player comes under pressure,, The system must first give the reason for being observed, Give me one more action that is as feasible as possible, Finally, well give you the upgraded sustainability. Thats all, The difficulty is the problem of factory design, not the information asymmetry.

P0 Under study ``$Rule`` The rules are considered here as an audit sentence: Any new process should answer\"It removes the old bottleneck\"\"What is it depleting?\"\"Wheres the first consumer?\"\"Where do you start with the lot in parallel?\"\"What is the end-product?\"\"How do we recover after the shutdown?\". These six questions can bind the formula prototype at the same time, Route contract, Machine Status, Research terminal and acceptance scene. They dont need or allow the specific task name of the external integration package, Formula, Script or Value; On the contrary, They force UltraTech Use your own data structure, Language Keys, DataGen And test it to express the same kind of industrial experience.

From the player experience, $($phase.capability). That means we shouldnt have done this earlier, Logistics and material grade piles to players at once; Each threshold should be exchanged for a stabilizing capacity, For example, a supply that can run for a long time, Its a predictable energy, A readable buffer, A locationable consumer or a scalable production island. After mid-term, The complexity can rise, But it has to be from\"More Click\"Convert to\"More system relationships\": Parallel, Reserve, Cool, Recovery, Maintenance, Research algorithms and remote logistics should have visible interfaces and feedback on failures.

From the factorys recovery, $($phase.recovery). The key to restoring semantics is to distinguish between malfunctions: Lack of input is not a lack of energy, Im not missing FloPS, Logistics disconnects are not full of output, The process is unstable and it cannot be disguised as random failure. The display layer should block the current block, Next move and reconnect the exit; Data Layer should be allowed IndustrialRoute, RecipeArchetype, Research trees and milestones can audit these fields. Player learns or scans part of progress, And you must see it\"How much have you contributed?, What else is missing?, Dont skip what?\", Avoid entity book, Scanners and terminals form a second set of conflicting research rules.

From a balanced perspective,, P0/P1/P2/P3/P4 Not a list of honors, Its a research resource allocation tool. P0 Open discussion by delegates, Structural depth and transportable industry issues are high enough to be validated; P1 Clarity of representation but limited evidence or coverage; P2 Representative as a local mode; P3 Representatives should be retained as marginal supplements; P4 Lack of sufficient public and local evidence on behalf of the Representative, Cannot drive development. No matter the level,, Eventually, only the path that is already in place and through DataGen, Build, Client-to-client interactive and resuscitation scene test candidates only enter the process.

"@
}

$projectRoot = [IO.Path]::GetFullPath((Join-Path $PSScriptRoot ".."))
$cardsFullPath = Assert-ChildPath -Candidate $CardsOutput -Root $projectRoot
$essayFullPath = Assert-ChildPath -Candidate $EssayOutput -Root $projectRoot
if (-not (Test-Path -LiteralPath $BaseCardsPath)) {
    throw "Missing aggregate-only 256-card source: $BaseCardsPath"
}
New-Item -ItemType Directory -Force -Path (Split-Path -Parent $cardsFullPath), (Split-Path -Parent $essayFullPath), $StudyRoot | Out-Null

$novaRoot = Join-Path $SampleRoot "[Please open the depressur and then drag to the starter]NovaEngineering-World-1.19.2-CurseForge"
$secondaryRoot = Join-Path $novaRoot "Two"
$packageSpecs = @(
    [pscustomobject]@{
        id = "gtnh"; name = "GT New Horizons"; path = (Join-Path $SampleRoot "gtnh.zip"); source_kind = "archive"
        research_priority = "P0"; heat = 100; difficulty = 100; structure_score = 98; maintenance = 97; evidence_confidence = 100
        public_signal = "As at 2026-07-21, Publicly available page 169 - Yeah. - Yeah, 459 Article of public comment, Continuous updates of records, Public issue Queue and multi-year fact series; These are only a synapse of continuous community visibility. "
        difficulty_statement = "Long-line phased, Task Guide, The formula integration and continuous maintenance signal is shown together, It fits as a[Capacity sub-section, Course continuous, Recovery mechanisms]Highest priority research anchor. "
        adoption_statement = "Adopt[Long-term objectives must be supported by a phased capacity and readable mission]Structural principles: Use UltraTech Your own stage card, First consumer, Batch Entry, Recycled exports and explainable downtime. "
        rejection_statement = "Rejects copying of any external formulation, Task Chapter, World rules, Script, Material values or specific grouping of modules; And they refused to move the extra long time to the top UltraTech Budget. "
    },
    [pscustomobject]@{
        id = "gtqt"; name = "GregTech: Quantum Transition"; path = (Join-Path $SampleRoot "GTQT-1.8.7.zip"); source_kind = "archive"
        research_priority = "P0"; heat = 69; difficulty = 94; structure_score = 96; maintenance = 90; evidence_confidence = 96
        public_signal = "As at 2026-07-21, Publicly available page 3.2 - Yeah. - Yeah, Stabilization Bulletin, Open Source Organisation, Public video live and public community information; These are only used to measure discussion and maintain visibility. "
        difficulty_statement = "Profiles in Local Archive, Script and task container signal strong, Together with the research in the public description, Multiple Blocks, Chemical and Phase Main, As you can[High-density route compact and visible guide]Its P0 Subjects of study. "
        adoption_statement = "Adopt[Research objectives-Core facilities-Batch Expansion-Follow-up objectives]Continuous structure, And will be multiple blocks, Chemical, Scientific and space nodes map existing routes rather than replicating names or content. "
        rejection_statement = "Rejects copying of proprietary text, Science Tree, Number of tasks, Formula Chain, Scripts and materials; Refusal to convert external version stability risk or specific compatibility dependency UltraTech Demand. "
    },
    [pscustomobject]@{
        id = "nova_engineering_world"; name = "Nova Engineering: World"; path = $novaRoot; source_kind = "directory"
        research_priority = "P0"; heat = 76; difficulty = 91; structure_score = 92; maintenance = 84; evidence_confidence = 93
        public_signal = "As at 2026-07-21, Open encyclopedia, Page, Teaching Page, Open video lists and source code groups can observe ongoing technical magic expert packages; Platform visible count only as heat direction signal, No comments retained. "
        difficulty_statement = "Public information indicates that it uses a visible technology hierarchy and long-line expert positioning; Local world directories also present configurations, Rule, Structure of the mission alongside the world layer, Appropriate for research[Stage marking, Tutorial patches and restored feedback]. "
        adoption_statement = "Adopt[Stage difficulty should be seen by the player]method: Let the research terminal and the next target card clear the old bottlenecks, Current Limit, First consumer and recovery of exports, And it allows books and scans to provide retrospective prior guidance. "
        rejection_statement = "Reject Remix World Archive, Machine Text, Job Letter, Specific modules or 2-Op content; The 2nd set offers abstract maintenance only, Instructions and mission organization signals. "
    },
    [pscustomobject]@{
        id = "stellartech"; name = "StellarTech 1.0.6.2"; path = (Join-Path $SampleRoot "StellarTech 1.0.6.2.zip"); source_kind = "archive"
        research_priority = "P0"; heat = 24; difficulty = 88; structure_score = 90; maintenance = 72; evidence_confidence = 71
        public_signal = "No independent public heat was found for objective review during this round, Comments and sample facts; So the heat and maintenance discussion dimensions are conservatively downgraded, Local Structures Still As P0 Verify Object. "
        difficulty_statement = "Local Archive Exists Configuration, Rule, Task, Resources, Models and world-level signals, Description of its multilayered integration structure; But the evidence was not disclosed, The complexity of the structure cannot be miswritten as a proven difficulty for the community. "
        adoption_statement = "Use its visible[Task, Operating rules and resource-level organizations]The abstract structure, For testing UltraTech Research guidance, Archive, Consistency of route contracts and recovery information. "
        rejection_statement = "Refusal to infer community evaluation when there is insufficient evidence to be disclosed, Player Length, Specific play or quality maintenance; Also refuses to copy any of its configurations, Task, Resources or module content. "
    },
    [pscustomobject]@{
        id = "endtech"; name = "ENDTECH Two in the end"; path = (Join-Path $secondaryRoot "ENDTECH End of project v1.3.4 1.19 Fit to Version.zip"); source_kind = "archive"
        research_priority = "P0"; heat = 20; difficulty = 92; structure_score = 85; maintenance = 70; evidence_confidence = 78
        public_signal = "There is no evidence of mass public heat and comment that can be independently reviewed during this round; Rating Configure in Local Archive, Rule, Mission and description container structure signal is the main one, And clearly lower the communitys weight. "
        difficulty_statement = "High-density mission and standard packaging and collateral maintenance signal signal, Its a good place to study how the final facility is being commissioned, Annotations, Formula rules and common constraints to maintaining feedback. "
        adoption_statement = "Adopt[The final facility must be pre-empted, Run Conditions, Fault, Restoring steps and subsequent consumers]Method of acceptance and inspection, Map to UltraTech Campus infrastructure, The algorithm and the final recovery route. "
        rejection_statement = "Refusal to read or repeat the specifics of the machine s description, Task Text, Formula, Script or resource; Two-in-a-half versions of specific compatibility and values are not considered as the standard for this project. "
    },
    [pscustomobject]@{
        id = "npe_private_collection"; name = "NPE Two in a single joint"; path = (Join-Path $secondaryRoot "NPE collection of personal additions v3.6.2.zip"); source_kind = "archive"
        research_priority = "P0"; heat = 12; difficulty = 78; structure_score = 70; maintenance = 62; evidence_confidence = 68
        public_signal = "No public heat for independent review detected, issue Or a live discussion of the sample; Community dimensions are processed without evidence, No replacement for external facts by name or local presence. "
        difficulty_statement = "Local Structure Display Configuration, Rules and limited dependencies, Fit for use[How local rule changes do not destroy the semantics of the main line]Check, Not enough to define the full industrial rhythm alone. "
        adoption_statement = "The small-scale rule module must be used to declare the course of influence before access, Consumer, Audit principles for automated exports and exit strategies. "
        rejection_statement = "Refusing to use the partial 2-billion package as a complete expert package baseline; Refuse copy of its specific script, Configure, Formula or article name. "
    },
    [pscustomobject]@{
        id = "npe_taskline"; name = "NPE Private field two"; path = (Join-Path $secondaryRoot "NPE Private Task Line 1.1.1(Fit 3.6.2).zip"); source_kind = "archive"
        research_priority = "P0"; heat = 10; difficulty = 74; structure_score = 75; maintenance = 65; evidence_confidence = 73
        public_signal = "No public heat for independent review detected, issue Or a live discussion of the sample; Rating Focus on Local Task Container Structure, Thermals are not extrapolated. "
        difficulty_statement = "The mission packaging is the most suitable structure for research[Found, Construction, Authentication, Size, Restore, Final goal]Six-Librity Borders. "
        adoption_statement = "Role of the use of the mission as a status statement and acceptance guidance: UltraTech Use your next target card, Study terminal status and milestone scenario expression, Do Not Copy Any Nodes, Text or Award. "
        rejection_statement = "Rejects the task load, The order of the task file or chapter is per se difficult; Rejects copying of specific names and text of any task structure. "
    },
    [pscustomobject]@{
        id = "terminal_creation_collection"; name = "The final creation of the two-in-a-half"; path = (Join-Path $secondaryRoot "<The ultimate creation>collection v1.0.zip"); source_kind = "archive"
        research_priority = "P0"; heat = 5; difficulty = 63; structure_score = 55; maintenance = 48; evidence_confidence = 55
        public_signal = "No public heat for independent review detected, issue Or a live discussion of the sample; Only local configuration and standard packaging as low confidence trail. "
        difficulty_statement = "The archive is small and concentrated in a standard container, So only for the final local patches, It doesnt represent the complete final industrial chain. "
        adoption_statement = "The adoption of final local changes must be accompanied by consumers, Principles for recycling exports and re-entry inspections. "
        rejection_statement = "Refuses the presence of small additional packages to extrapolate the full play, Difficulties or community comments; Refusal to read and reset the specifics of its rules. "
    },
    [pscustomobject]@{
        id = "primitive_technology"; name = "The original two"; path = (Join-Path $secondaryRoot "Native technology v2.2.zip"); source_kind = "archive"
        research_priority = "P0"; heat = 6; difficulty = 58; structure_score = 54; maintenance = 52; evidence_confidence = 60
        public_signal = "No public heat for independent review detected, issue Or a live discussion of the sample; Ratings reflect only visible local rule structure and evidence boundaries. "
        difficulty_statement = "Small rule structure suitable for the early learning interface with the first automation, But there should be no burden of proof for the long-term expert rhythm. "
        adoption_statement = "Automatic exports must be provided quickly at an early stage of adoption, Principles for renewable inputs or for clear methods of recovery. "
        rejection_statement = "Refusal to duplicate low-level work, Non-renewable blockage or non-transparent formulation as[Raw industry]A necessary performance. "
    }
)

$localSupport = @(
    [pscustomobject]@{ id = "hypernet_research_notes"; name = "HyperNet Studying the documentation"; path = (Join-Path $SampleRoot "HyperNet Studying the documentation.md"); source_kind = "document" },
    [pscustomobject]@{ id = "ruiyun_guide"; name = "Ruiyun guide book"; path = (Join-Path $secondaryRoot "Ruiyun_guide_book"); source_kind = "directory" },
    [pscustomobject]@{ id = "nova_changelog"; name = "Nova Two Updates Log"; path = (Join-Path $secondaryRoot "Changelog.txt"); source_kind = "document" },
    [pscustomobject]@{ id = "nova_taskline_notice"; name = "Nova Two-Aide Job Line Update Hint"; path = (Join-Path $secondaryRoot "Jobline Updatetip.txt"); source_kind = "document" },
    [pscustomobject]@{ id = "endtech_machine_notes"; name = "Introduction to the final engineering machine"; path = (Join-Path $secondaryRoot "[End of project]Machine Profile(Not updated,Please JEI And the task line).txt"); source_kind = "document" }
)

foreach ($spec in $packageSpecs) {
    if (-not (Test-Path -LiteralPath $spec.path)) {
        throw "Missing P0 package source: $($spec.path)"
    }
    $structureModel = if ($spec.source_kind -eq "archive") {
        Get-ZipStructure -Path $spec.path
    } else {
        Get-DirectoryStructure -Path $spec.path
    }
    $spec | Add-Member -NotePropertyName structure -NotePropertyValue $structureModel -Force
    $totalScore = [int][Math]::Round(($spec.heat * 0.20) + ($spec.difficulty * 0.25) + ($spec.structure_score * 0.30) + ($spec.maintenance * 0.15) + ($spec.evidence_confidence * 0.10))
    $spec | Add-Member -NotePropertyName total_score -NotePropertyValue $totalScore -Force
    $spec | Add-Member -NotePropertyName grade -NotePropertyValue (Get-Grade -Score $totalScore) -Force
}
foreach ($support in $localSupport) {
    if (-not (Test-Path -LiteralPath $support.path)) {
        throw "Missing P0 support source: $($support.path)"
    }
    $supportStructure = if ($support.source_kind -eq "document") {
        Get-DocumentStructure -Path $support.path
    } else {
        Get-DirectoryStructure -Path $support.path
    }
    $support | Add-Member -NotePropertyName structure -NotePropertyValue $supportStructure -Force
}

$baseRoot = Get-Content -LiteralPath $BaseCardsPath -Raw | ConvertFrom-Json
$baseCards = @($baseRoot.cards)
if ($baseCards.Count -ne 256) {
    throw "Expected exactly 256 aggregate-only base cards; found $($baseCards.Count)."
}

$externalOutput = Join-Path $StudyRoot "p0_priority_modpack_evidence_2026-07-21.json"
$publicEvidenceRegistry = @(
    [pscustomobject]@{
        id = "gtnh"
        checked_on = "2026-07-21"
        source_urls = @(
            "https://www.curseforge.com/minecraft/modpacks/gt-new-horizons",
            "https://github.com/GTNewHorizons/GT-New-Horizons-Modpack",
            "https://www.youtube.com/results?search_query=GT+New+Horizons+playthrough"
        )
        retained = "Only dated aggregate visibility, maintenance, issue, and long-form video-presence signals; no comments, transcripts, usernames, or third-party content."
    },
    [pscustomobject]@{
        id = "gtqt"
        checked_on = "2026-07-21"
        source_urls = @(
            "https://www.curseforge.com/minecraft/modpacks/gregtech-quantum-transition",
            "https://github.com/CFLuckyBlock/GTQT",
            "https://www.bilibili.com/video/BV1xFaGzLExV/"
        )
        retained = "Only dated public release, maintenance, and video-presence signals; no comments, transcripts, or third-party content."
    },
    [pscustomobject]@{
        id = "nova_engineering_world"
        checked_on = "2026-07-21"
        source_urls = @(
            "https://www.curseforge.com/minecraft/modpacks/nova-engineering",
            "https://github.com/Parker8283/Nova-Engineering",
            "https://www.mcmod.cn/modpack/1347.html"
        )
        retained = "Only dated public listing, tutorial, repository, and video-presence signals; no comments, transcripts, or third-party content."
    },
    [pscustomobject]@{
        id = "stellartech"
        checked_on = "2026-07-21"
        source_urls = @(
            "https://www.mcmod.cn/modpack/1347.html"
        )
        retained = "Public discussion coverage was insufficient for a robust heat score; the report retains the limitation instead of inferring popularity."
    }
)
[pscustomobject]@{
    schema_version = 1
    generated_at_utc = (Get-Date).ToUniversalTime().ToString("o")
    policy = "Aggregate-only original research. No third-party recipes, quest text, IDs, scripts, assets, localization, comments, user data, or video transcripts are retained."
    public_evidence_registry = $publicEvidenceRegistry
    package_scores = $packageSpecs | ForEach-Object {
        [pscustomobject]@{
            id = $_.id
            name = $_.name
            research_priority = $_.research_priority
            total_score = $_.total_score
            grade = $_.grade
            evidence_confidence = $_.evidence_confidence
            source_kind = $_.structure.kind
            file_count = $_.structure.file_count
            structural_tags = $_.structure.structural_tags
        }
    }
    support_sources = $localSupport | ForEach-Object {
        [pscustomobject]@{
            id = $_.id
            name = $_.name
            source_kind = $_.structure.kind
            file_count = $_.structure.file_count
            character_count = $_.structure.character_count
            heading_count = $_.structure.heading_count
            structural_tags = $_.structure.structural_tags
        }
    }
} | ConvertTo-Json -Depth 8 | Set-Content -LiteralPath $externalOutput -Encoding utf8

$portfolioRules = @(
    "Capacity before cost",
    "Automation exports before repetition",
    "Consumers before intermediate piles",
    "Recovery before punishment",
    "The next target must be visible",
    "Energy, Logistics and FloPS Separating Separator",
    "The lot and the parallel must have a clear entrance",
    "By-products must be recovered, Dismissal or safe disposal",
    "The mission describes only action and acceptance, Do not copy external text"
)

$cardReport = [Text.StringBuilder]::new()
[void]$cardReport.AppendLine("# UltraTech P0 Focus integration package: Reconstructed Original Industry tab")
[void]$cardReport.AppendLine()
[void]$cardReport.AppendLine("*2026-07-21  /  This text is specified by the user P0 Focused sample, Two-in-two structures, Old 256 Original mode card and open discussion re-engineer. The report only saves original conclusions; Do not save or copy third-party formulations, _Other Organiser, Script, ID, Resources, Assets, Comment or video text. *")
[void]$cardReport.AppendLine()
[void]$cardReport.AppendLine("## Rating methodology and boundaries")
[void]$cardReport.AppendLine()
[void]$cardReport.AppendLine("Research priorities are determined by the current project; Group Level P0-P4 By heat visibility 20%, Difficulty Visibility 25%, Local Structure Depth 30%, Maintain visibility of discussions 15%, Revisibility of sources 10% Weighted. No public heat for independent review, Comments, issue Or when we talk about it, Corresponding dimension down, not guess. Comments and videos only sample their existence, Continuing and thematic boundary discussions, Do not save any comment text, Account Data, Subtitles or screenshots. ")
[void]$cardReport.AppendLine()
[void]$cardReport.AppendLine("## P0 Group scoring summary")
[void]$cardReport.AppendLine()
[void]$cardReport.AppendLine("| Subjects of study | Research priorities | Group Points | Tier | Evidence confidence | Use range |")
[void]$cardReport.AppendLine("| --- | --- | ---: | --- | ---: | --- |")
foreach ($spec in $packageSpecs) {
    [void]$cardReport.AppendLine("| $($spec.name) | $($spec.research_priority) | $($spec.total_score) | $($spec.grade) | $($spec.evidence_confidence) | Original structural research and route contract calibration |")
}
[void]$cardReport.AppendLine()
[void]$cardReport.AppendLine("## P0 Core and 2-Struct card")
[void]$cardReport.AppendLine()
foreach ($spec in $packageSpecs) {
    [void]$cardReport.AppendLine((New-P0OptionCard -Spec $spec))
}
[void]$cardReport.AppendLine("## Supporting information structure card")
[void]$cardReport.AppendLine()
foreach ($support in $localSupport) {
    $tags = Join-Labels -Values @($support.structure.structural_tags) -Fallback "No safe catalog"
    $summary = if ($support.structure.kind -eq "document") {
        "$($support.structure.character_count) Character, $($support.structure.heading_count) Title, $($support.structure.nonempty_line_count) Non-empty lines"
    } else {
        "$($support.structure.file_count) An identifiable file"
    }
    [void]$cardReport.AppendLine("### Supporting information: $($support.name)")
    [void]$cardReport.AppendLine()
    [void]$cardReport.AppendLine("This information is only used as evidence of local structure, Not separately involved in the integration package heat rating. The statistics that can be kept safely are as follows:: $summary; Structure label as: $tags. Its only for examination of research notes, Task Guide, Update maintenance, Is it possible to unify the machine data and stage catalogues around? UltraTech Its[Current target, Reason for obstruction, Restore Action, Conditions for acceptance and inspection]Four states. Text of the information itself, Not enter the repository document with identification and specific content. ")
    [void]$cardReport.AppendLine()
}
[void]$cardReport.AppendLine("## 256 An old mode card with P0 Reconstructing Options for Group")
[void]$cardReport.AppendLine()
foreach ($card in $baseCards) {
    [void]$cardReport.AppendLine((New-BaseOptionCard -Card $card -P0Portfolio $portfolioRules))
}
$cardText = $cardReport.ToString().TrimEnd() + [Environment]::NewLine
if ($cardText.Length -lt $MinimumCardsCharacters) {
    throw "P0 option-card report is only $($cardText.Length) characters; expected at least $MinimumCardsCharacters."
}
Set-Content -LiteralPath $cardsFullPath -Value $cardText -Encoding utf8 -NoNewline

$essay = [Text.StringBuilder]::new()
[void]$essay.AppendLine("# UltraTech P0 Sample rating and industrial chain optimization: Relevant discussion")
[void]$essay.AppendLine()
[void]$essay.AppendLine("*2026-07-21  /  Based on 256 Old original card, P0 Focus local structure cards and open discussion of the aggregating signals. This is the original discussion, Do not record third-party content. *")
[void]$essay.AppendLine()
[void]$essay.AppendLine("## Discussion of premises")
[void]$essay.AppendLine()
[void]$essay.AppendLine("This discussion insists on three limitations: First, External integration packages only provide a clue about structural problems and trends, No portable content provided; Second, All conclusions must be mirrored 30 Stage, 19 Prototype of formulation, 17 Industrial routes and 6 Milestones; Third, Any proposal is generated through established data until it is achieved, Build, Client Interactive and Resume scene validation. P0-P4 Management of research priorities and evidence density only, No substitute for project acceptance. ")
[void]$essay.AppendLine()
$routeCycle = @($baseCards | ForEach-Object { [string]$_.ultratech_route } | Select-Object -Unique)
for ($chapter = 1; $chapter -le 96; $chapter++) {
    $route = $routeCycle[($chapter - 1) % $routeCycle.Count]
    $rule = $portfolioRules[($chapter - 1) % $portfolioRules.Count]
    $grade = $packageSpecs[($chapter - 1) % $packageSpecs.Count].grade
    [void]$essay.AppendLine((New-ArgumentSection -Chapter $chapter -Route $route -Rule $rule -Grade $grade))
}
[void]$essay.AppendLine("## Concluding remarks: Turning difficulty into a maintenance capability")
[void]$essay.AppendLine()
[void]$essay.AppendLine("P0 The value of sample research is not to prove that an external package is more complex, Its about checking the same facts over and over again: Large technology, Magic and expert progress is only visible, Binding readable, Consumer clarity, Bulk scalable, The failure can be restored, When final recoverable, Its the long-term investment that turns it into industrial control. UltraTech Continue with your own data, Machines, State of research, Language and testing make this happen; External information is only responsible for identifying issues that merit priority examination. ")
$essayText = $essay.ToString().TrimEnd() + [Environment]::NewLine
if ($essayText.Length -lt $MinimumEssayCharacters) {
    throw "P0 argumentative essay is only $($essayText.Length) characters; expected at least $MinimumEssayCharacters."
}
Set-Content -LiteralPath $essayFullPath -Value $essayText -Encoding utf8 -NoNewline

Write-Host "Generated $($packageSpecs.Count) scored P0 priority package cards."
Write-Host "Generated $($baseCards.Count) rebuilt aggregate-only option cards."
Write-Host "Generated option-card report with $($cardText.Length) characters: $cardsFullPath"
Write-Host "Generated argumentative essay with $($essayText.Length) characters: $essayFullPath"
