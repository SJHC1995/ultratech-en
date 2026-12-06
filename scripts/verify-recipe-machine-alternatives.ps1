param(
    [string]$ProjectRoot = (Split-Path -Parent $PSScriptRoot),
    [double]$TargetPercent = 30.0,
    [switch]$FailOnTarget
)

$ErrorActionPreference = 'Stop'

$manifestPath = Join-Path $ProjectRoot 'src\generated\resources\data\ultratech\progression_audit\recipe_manifest.json'
if (-not (Test-Path -LiteralPath $manifestPath)) {
    throw "Missing recipe manifest: $manifestPath. Run .\gradlew.bat runData first."
}

$manifest = Get-Content -Raw -LiteralPath $manifestPath | ConvertFrom-Json
$entries = foreach ($property in $manifest.recipes.PSObject.Properties) {
    $value = $property.Value
    if ($value.source_category -ne 'industrial_process' -or [string]::IsNullOrWhiteSpace([string]$value.machine)) {
        continue
    }
    [pscustomobject]@{
        Id = $property.Name
        Machine = [string]$value.machine
        PrimaryOutput = [string]$value.primary_result
        PrimaryFluidOutput = [string]$value.primary_fluid_result
        FluidOutputs = @($value.fluid_results)
        Route = [string]$value.industrial_route
        Stage = [int]$value.stage
    }
}

$specialRuntimeMachines = @('palm_biomass_power_furnace')
$recipeDrivenMachineGroups = @($entries | Group-Object Machine)
if ($recipeDrivenMachineGroups.Count -ne 555) {
    throw "Recipe-driven industrial machine count is $($recipeDrivenMachineGroups.Count), expected 555."
}

$sameOutputGroups = @(
    $entries |
        ForEach-Object {
            # Process machines frequently produce fluids rather than item stacks.
            # A strict alternative is still a strict alternative when two recipes
            # on the same machine create the same primary fluid. Keep the type
            # prefix so a coincident item/path name cannot be grouped with a
            # fluid result.
            $outputKey = if (-not [string]::IsNullOrWhiteSpace($_.PrimaryOutput)) {
                "item:$($_.PrimaryOutput)"
            } elseif (-not [string]::IsNullOrWhiteSpace($_.PrimaryFluidOutput)) {
                "fluid:$($_.PrimaryFluidOutput)"
            } else {
                ''
            }
            if (-not [string]::IsNullOrWhiteSpace($outputKey)) {
                [pscustomobject]@{
                    Id = $_.Id
                    Machine = $_.Machine
                    OutputKey = $outputKey
                    Route = $_.Route
                    Stage = $_.Stage
                }
            }
        } |
        Group-Object { "$($_.Machine)|$($_.OutputKey)" } |
        Where-Object { $_.Count -ge 2 }
)
$alternativeMachines = @(
    $sameOutputGroups |
        ForEach-Object { $_.Group[0].Machine } |
        Sort-Object -Unique
)
$multiPurposeMachines = @(
    $recipeDrivenMachineGroups |
        Where-Object { $_.Count -ge 2 } |
        ForEach-Object Name
)

# A route can have a genuine recovery feed even when the same output is made
# by different machines. Keep this separate from strict per-machine coverage:
# it proves the network-level recovery path without inflating the 30% target.
$crossMachineSourceGroups = @(
    $entries |
        ForEach-Object {
            $sources = [System.Collections.Generic.List[string]]::new()
            if (-not [string]::IsNullOrWhiteSpace($_.PrimaryOutput)) {
                $sources.Add("item:$($_.PrimaryOutput)")
            }
            foreach ($fluid in $_.FluidOutputs) {
                if (-not [string]::IsNullOrWhiteSpace([string]$fluid)) {
                    $sources.Add("fluid:$fluid")
                }
            }
            foreach ($source in ($sources | Sort-Object -Unique)) {
                if (-not [string]::IsNullOrWhiteSpace($_.Route)) {
                    [pscustomobject]@{
                        Id = $_.Id
                        Machine = $_.Machine
                        Route = $_.Route
                        Source = $source
                    }
                }
            }
        } |
        Group-Object { "$($_.Route)|$($_.Source)" } |
        Where-Object { (@($_.Group.Machine | Sort-Object -Unique)).Count -ge 2 }
)

$machineCount = $recipeDrivenMachineGroups.Count + $specialRuntimeMachines.Count
$alternativePercent = [math]::Round(($alternativeMachines.Count / $recipeDrivenMachineGroups.Count) * 100.0, 2)
$targetMachineCount = [math]::Ceiling($recipeDrivenMachineGroups.Count * ($TargetPercent / 100.0))
$targetGap = [math]::Max(0, $targetMachineCount - $alternativeMachines.Count)
$failures = [System.Collections.Generic.List[string]]::new()
if ($machineCount -ne 556) {
    $failures.Add("Industrial machine count is $machineCount, expected 556.")
}
if ($sameOutputGroups.Count -lt 47 -or $alternativeMachines.Count -lt 44) {
    $failures.Add("Same-output alternative baseline regressed: $($sameOutputGroups.Count) groups / $($alternativeMachines.Count) machines, expected at least 47 / 44.")
}
$nuclearRecoveryGroups = @(
    $crossMachineSourceGroups | Where-Object {
        $_.Group[0].Route -eq 'nuclear_material_cycle' -and
        $_.Group[0].Source -eq 'fluid:ultratech:purified_uranium_solution'
    }
)
if ($nuclearRecoveryGroups.Count -ne 1) {
    $failures.Add("Nuclear route must retain the cross-machine recovered purified feed source.")
} else {
    $machines = @($nuclearRecoveryGroups[0].Group.Machine | Sort-Object -Unique)
    $requiredMachines = @('plutonium_extraction_tower', 'uranium_solvent_extraction_tower')
    foreach ($machine in $requiredMachines) {
        if ($machines -notcontains $machine) {
            $failures.Add("Nuclear recovered purified feed is missing source machine $machine.")
        }
    }
}

Write-Host "Industrial-machine alternative audit: $machineCount total ($($recipeDrivenMachineGroups.Count) recipe-driven + $($specialRuntimeMachines.Count) specialized)."
Write-Host "Same-output alternatives: $($sameOutputGroups.Count) recipe groups across $($alternativeMachines.Count) machines ($alternativePercent%)."
Write-Host "Multi-purpose machines: $($multiPurposeMachines.Count) ($([math]::Round(($multiPurposeMachines.Count / $recipeDrivenMachineGroups.Count) * 100.0, 2))%); this is not counted as alternate production."
Write-Host "Cross-machine route source alternatives: $($crossMachineSourceGroups.Count); reported separately and excluded from strict per-machine coverage."
Write-Host "Sample structural target: $TargetPercent% => $targetMachineCount machines; remaining same-output alternative gap: $targetGap."

$routeRows = foreach ($routeGroup in ($entries | Group-Object Route | Sort-Object Name)) {
    $routeMachines = @($routeGroup.Group.Machine | Sort-Object -Unique)
    $routeAlternatives = @(
        $sameOutputGroups |
            Where-Object { $_.Group.Route -contains $routeGroup.Name } |
            ForEach-Object { $_.Group[0].Machine } |
            Sort-Object -Unique
    )
    [pscustomobject]@{
        Route = $routeGroup.Name
        Machines = $routeMachines.Count
        SameOutputAlternativeMachines = $routeAlternatives.Count
        CoveragePercent = if ($routeMachines.Count -eq 0) { 0.0 } else {
            [math]::Round(($routeAlternatives.Count / $routeMachines.Count) * 100.0, 2)
        }
    }
}

foreach ($route in $routeRows) {
    Write-Host ("  {0}: {1}/{2} machine(s) ({3}%)" -f $route.Route,
            $route.SameOutputAlternativeMachines, $route.Machines, $route.CoveragePercent)
}

foreach ($sourceGroup in ($crossMachineSourceGroups | Sort-Object { $_.Group[0].Route }, { $_.Group[0].Source })) {
    $first = $sourceGroup.Group[0]
    $machines = @($sourceGroup.Group.Machine | Sort-Object -Unique) -join ', '
    Write-Host ("  recovery-source {0}: {1} <= {2}" -f $first.Route, $first.Source, $machines)
}

if ($failures.Count -gt 0) {
    $failures | ForEach-Object { Write-Error $_ }
    exit 1
}
if ($FailOnTarget -and $alternativeMachines.Count -lt $targetMachineCount) {
    Write-Error "Same-output alternative coverage is $alternativePercent%, below target $TargetPercent% ($targetGap additional machines required)."
    exit 1
}
if ($alternativeMachines.Count -lt $targetMachineCount) {
    Write-Warning "Same-output alternative coverage remains below the $TargetPercent% sample target; use this audit to prioritize existing route contracts."
}

Write-Host 'PASS: industrial-machine alternative baseline is internally consistent.'
