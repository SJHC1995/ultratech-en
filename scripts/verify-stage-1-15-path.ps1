param(
    [string]$Root = (Resolve-Path (Join-Path $PSScriptRoot ".."))
)

$ErrorActionPreference = "Stop"
$errors = [System.Collections.Generic.List[string]]::new()

$recipeRoot = Join-Path $Root "src\generated\resources\data\ultratech\recipes"
$sourceRoot = Join-Path $Root "src\main\java\com\halfsword\ultratech"

$stages = @(
    [pscustomobject]@{ Stage = 1; Id = "animal_power_millstone"; Runtime = "blockentity\AnimalMillBlockEntity.java"; Markers = @("ensureFeed", "countBoundAnimals", "RealtimeStrainOutputHelper.push"); Output = "SU"; Constraint = "Cattle, Grass, Maintenance; But the powder" },
    [pscustomobject]@{ Stage = 2; Id = "water_wheel"; Runtime = "blockentity\WaterWheelBlockEntity.java"; Markers = @("calculateFlow", "hasFluidContact", "pushToAxleOutputShafts"); Output = "SU"; Constraint = "Real current, Output Axis, Maintenance" },
    [pscustomobject]@{ Stage = 3; Id = "windmill_tower"; Runtime = "blockentity\StageMachineBlockEntity.java"; Markers = @("tickWindmill", "canSeeSky", "pushFrom"); Output = "SU"; Constraint = "Height, The sky is wide, Weather, Maintenance" },
    [pscustomobject]@{ Stage = 4; Id = "mechanical_gearbox"; Runtime = "blockentity\MechanicalGearboxBlockEntity.java"; Markers = @("hasUsableGearGroup", "pushOutput", "damageGearGroupIfWorking"); Output = "SU"; Constraint = "Gear Group, Pass Ratio, Port Mode, Maintenance" },
    [pscustomobject]@{ Stage = 5; Id = "low_pressure_boiler"; Runtime = "blockentity\LowPressureSteamBoilerBlockEntity.java"; Markers = @("consumeFuel", "pullWater", "lowPressureSteam"); Output = "Low-Pressure Steam"; Constraint = "Fuel, Water, Preheat, Pressure, Vapour Output Space" },
    [pscustomobject]@{ Stage = 6; Id = "high_pressure_boiler"; Runtime = "blockentity\HighPressureSteamBoilerBlockEntity.java"; Markers = @("consumeFuel", "pullWater", "highPressureSteam"); Output = "High-Pressure Steam"; Constraint = "Fuel, Water, Preheat, Pressure, Maintenance" },
    [pscustomobject]@{ Stage = 7; Id = "steam_turbine"; Runtime = "blockentity\SteamTurbineBlockEntity.java"; Markers = @("steamTank", "isRequiredSteam", "RealtimeStrainOutputHelper.push"); Output = "SU"; Constraint = "Matching Vapour Levels, Foliage temperature, Maintenance, Loadend" },
    [pscustomobject]@{ Stage = 8; Id = "stirling_engine"; Runtime = "blockentity\StirlingEngineBlockEntity.java"; Markers = @("heatTemperature", "coldTemperature", "BASE_OUTPUT_SU"); Output = "SU"; Constraint = "Cold and hot temperature differential" },
    [pscustomobject]@{ Stage = 9; Id = "piston_combustion_engine"; Runtime = "blockentity\PistonCombustionEngineBlockEntity.java"; Markers = @("fuel_ethanol", "palm_biodiesel", "consumeFluid"); Output = "SU"; Constraint = "ethanol or biodiesel, Flying wheel cycle" },
    [pscustomobject]@{ Stage = 10; Id = "turbo_combustion_engine"; Runtime = "blockentity\TurboCombustionEngineBlockEntity.java"; Markers = @("petroleum_diesel", "compressedAirPressure", "compressed_air"); Output = "SU"; Constraint = "Diesel/Biodiesel, Compressed Air" },
    [pscustomobject]@{ Stage = 11; Id = "gas_turbine"; Runtime = "blockentity\GasTurbineBlockEntity.java"; Markers = @("petroleum_gas", "alloyQualified", "bladeTemperature"); Output = "SU"; Constraint = "Petroleum gas/Fragmentation gas, Totals, Overheating maintenance of leaves" },
    [pscustomobject]@{ Stage = 12; Id = "thermoelectric_generator"; Runtime = "blockentity\ThermoelectricGeneratorBlockEntity.java"; Markers = @("heatTemperature", "coldTemperature", "BASE_OUTPUT_SU"); Output = "SU"; Constraint = "Cold and hot temperature differential" },
    [pscustomobject]@{ Stage = 13; Id = "dc_converter_station"; Runtime = "blockentity\DcConverterStationBlockEntity.java"; Markers = @("pullStrain", "REQUIRED_MILLI_SU", "OUTPUT_FE"); Output = "FE"; Constraint = "Next to each other SU Input, parent platoon/Colding and wearout" },
    [pscustomobject]@{ Stage = 14; Id = "ac_substation_tower"; Runtime = "blockentity\AcSubstationTowerBlockEntity.java"; Markers = @("pullEnergy", "transformerOnline", "DELIVERED_FE"); Output = "FE"; Constraint = "External FE, Transformer State, Transfer losses" },
    [pscustomobject]@{ Stage = 15; Id = "photovoltaic_matrix"; Runtime = "blockentity\PhotovoltaicMatrixBlockEntity.java"; Markers = @("canSeeSky", "isDay", "MAX_OUTPUT_FE"); Output = "FE"; Constraint = "Light, Sky Visibility, Outputend" }
)

function Get-Recipe([string]$id) {
    $path = Join-Path $recipeRoot "$id.json"
    if (-not (Test-Path -LiteralPath $path)) {
        $errors.Add("Stage formulation missing: $path")
        return $null
    }
    return Get-Content -LiteralPath $path -Raw | ConvertFrom-Json
}

function Get-RecipeItems($recipe) {
    $items = [System.Collections.Generic.List[string]]::new()
    if ($null -eq $recipe -or $null -eq $recipe.key) {
        return $items
    }
    foreach ($entry in $recipe.key.PSObject.Properties) {
        if ($null -ne $entry.Value.item) {
            $items.Add([string]$entry.Value.item)
        }
    }
    return $items
}

$recipes = @{}
foreach ($machine in $stages) {
    $recipe = Get-Recipe $machine.Id
    $recipes[$machine.Id] = $recipe
    if ($null -eq $recipe) {
        continue
    }

    if ($recipe.result.item -ne "ultratech:$($machine.Id)") {
        $errors.Add("Stage $($machine.Stage) The product doesnt match: Expectations ultratech:$($machine.Id), Actual $($recipe.result.item)")
    }

    $items = Get-RecipeItems $recipe
    $researchData = "ultratech:research_data_stage_$($machine.Stage)"
    if ($items -notcontains $researchData) {
        $errors.Add("Stage $($machine.Stage) The formula does not contain the research door: $researchData")
    }

    if ($machine.Stage -gt 1) {
        $previous = $stages[$machine.Stage - 2]
        if ($items -notcontains "ultratech:$($previous.Id)") {
            $errors.Add("Stage $($machine.Stage) The formulation did not consume the previous stage machine: ultratech:$($previous.Id)")
        }
    }

    $runtimePath = Join-Path $sourceRoot $machine.Runtime
    if (-not (Test-Path -LiteralPath $runtimePath)) {
        $errors.Add("Stage $($machine.Stage) Run entity missing: $runtimePath")
        continue
    }
    $runtimeSource = Get-Content -LiteralPath $runtimePath -Raw
    foreach ($marker in $machine.Markers) {
        if ($runtimeSource -notmatch [regex]::Escape($marker)) {
            $errors.Add("Stage $($machine.Stage) Lack of running binding evidence '$marker': $runtimePath")
        }
    }
}

for ($index = 0; $index -lt $stages.Count - 1; $index++) {
    $machine = $stages[$index]
    $next = $stages[$index + 1]
    $nextItems = Get-RecipeItems $recipes[$next.Id]
    if ($nextItems -notcontains "ultratech:$($machine.Id)") {
        $errors.Add("Stage $($machine.Stage) No next-stage consumers: $($next.Id) Unexpendable ultratech:$($machine.Id)")
    }
}

$woodenTablePath = Join-Path $sourceRoot "blockentity\ResearchWoodenTableBlockEntity.java"
$terminalPath = Join-Path $sourceRoot "blockentity\ResearchTerminalBlockEntity.java"
$woodenTable = Get-Content -LiteralPath $woodenTablePath -Raw
$terminal = Get-Content -LiteralPath $terminalPath -Raw
if ($woodenTable -notmatch "ResearchDataItem\.grantTo\(player, stage\)") {
    $errors.Add("No stage provided for wood research table 1-4 Research data for export recovery. ")
}
if ($terminal -notmatch "research\.setUnlockedStage\(entry\.stage\(\)\)" -or
        $terminal -notmatch "ResearchDataItem\.grantTo\(player, entry\.stage\(\)\)") {
    $errors.Add("Research terminals were not unlocked and research data released simultaneously when the study phase was completed. ")
}

$upgradeExpectations = @(
    [pscustomobject]@{ Id = "advanced"; RequiredStage = 5; PreviousTerminal = "research_terminal" },
    [pscustomobject]@{ Id = "elite"; RequiredStage = 9; PreviousTerminal = "advanced_research_terminal" },
    [pscustomobject]@{ Id = "ultimate"; RequiredStage = 13; PreviousTerminal = "elite_research_terminal" }
)
foreach ($upgrade in $upgradeExpectations) {
    $recipe = Get-Recipe "$($upgrade.Id)_research_terminal_upgrade_module"
    if ($null -eq $recipe) {
        continue
    }
    $items = Get-RecipeItems $recipe
    $expectedResearch = "ultratech:research_data_stage_$($upgrade.RequiredStage)"
    if ($items -notcontains $expectedResearch) {
        $errors.Add("$($upgrade.Id) Research data available for research terminal upgrade module not using the previous calculator: Expectations $expectedResearch")
    }
    if ($items -notcontains "ultratech:$($upgrade.PreviousTerminal)") {
        $errors.Add("$($upgrade.Id) The research terminal upgrade module did not consume the previous terminal: ultratech:$($upgrade.PreviousTerminal)")
    }
}

Write-Host "UltraTech Stage 1-15 Player Path Audit" -ForegroundColor Cyan
foreach ($machine in $stages) {
    $recipe = $recipes[$machine.Id]
    $items = Get-RecipeItems $recipe
    $recipeStatus = if ($null -ne $recipe) { "PASS" } else { "FAIL" }
    $previous = if ($machine.Stage -eq 1) { "Original/Early materials" } else { "Stage $($machine.Stage - 1): $($stages[$machine.Stage - 2].Id)" }
    $consumer = if ($machine.Stage -eq 15) { "Stage 15 Power supply at end" } else { "Stage $($machine.Stage + 1): $($stages[$machine.Stage].Id)" }
    Write-Host ("[{0}] S{1,2} {2,-29} | Construction Inputs: {3,-38} | Downstream: {4,-38} | Run Output: {5,-8} | {6}" -f
            $recipeStatus, $machine.Stage, $machine.Id, $previous, $consumer, $machine.Output, $machine.Constraint)
}

if ($errors.Count -gt 0) {
    Write-Host "`n Audit failure: " -ForegroundColor Red
    $errors | ForEach-Object { Write-Host "- $_" -ForegroundColor Red }
    exit 1
}

Write-Host "`nPASS: 15 Its all in the stage DataGen Formula, The research portal at the same stage, Pre-construction input, Next stage consumers, Run binding and research terminal upgrade path. " -ForegroundColor Green
