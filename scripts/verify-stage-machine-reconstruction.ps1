$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $PSScriptRoot
$stageMachineSource = Join-Path $projectRoot "src\main\java\com\halfsword\ultratech\content\StageMachine.java"
$recipeRoot = Join-Path $projectRoot "src\generated\resources\data\ultratech\recipes"

if (!(Test-Path -LiteralPath $stageMachineSource)) {
    throw "Missing stage machine source: $stageMachineSource"
}

$matches = [regex]::Matches(
    (Get-Content -LiteralPath $stageMachineSource -Raw),
    'machine\((\d+), "([^"]+)"'
)

if ($matches.Count -ne 34) {
    throw "Expected 34 StageMachine entries, found $($matches.Count)."
}

$findings = @()
$verified = @()
foreach ($match in $matches) {
    $stage = [int]$match.Groups[1].Value
    $id = $match.Groups[2].Value
    $recipePath = Join-Path $recipeRoot "$id.json"

    if (!(Test-Path -LiteralPath $recipePath)) {
        $findings += "${id}: missing generated recipe."
        continue
    }

    $raw = Get-Content -LiteralPath $recipePath -Raw
    $recipe = $raw | ConvertFrom-Json
    if ($recipe.result.item -ne "ultratech:$id") {
        $findings += "${id}: result is '$($recipe.result.item)', expected 'ultratech:$id'."
    }
    if ($raw -match 'ultratech:future/') {
        $findings += "${id}: still depends on a generic future-tag ingredient."
    }
    if (!$recipe.key -or @($recipe.key.psobject.Properties).Count -lt 3) {
        $findings += "${id}: does not expose a sufficiently explicit construction ingredient set."
    }
    if ($stage -ge 5 -and $raw -notmatch "research_data_stage_$stage") {
        $findings += "${id}: is missing its stage-$stage research-data construction gate."
    }

    $verified += [PSCustomObject]@{
        Stage = $stage
        Id = $id
        IngredientKeys = @($recipe.key.psobject.Properties).Count
    }
}

if ($findings.Count -gt 0) {
    $findings | ForEach-Object { Write-Error $_ }
    exit 1
}

$byRange = $verified | Group-Object {
    if ($_.Stage -le 6) { "1-6" }
    elseif ($_.Stage -le 12) { "7-12" }
    elseif ($_.Stage -le 18) { "13-18" }
    elseif ($_.Stage -le 24) { "19-24" }
    else { "25-30" }
}

Write-Host "Stage-machine reconstruction audit passed: $($verified.Count) / 34 recipes are explicit and contain no future-tag ingredient."
$byRange | Sort-Object Name | ForEach-Object {
    $keys = ($_.Group | Measure-Object -Property IngredientKeys -Average).Average
    Write-Host ("  stages {0}: {1} machine(s), average explicit ingredient keys {2:N1}" -f $_.Name, $_.Count, $keys)
}
