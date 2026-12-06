param(
    [string]$Root = (Resolve-Path (Join-Path $PSScriptRoot ".."))
)

$ErrorActionPreference = "Stop"

$manifestPath = Join-Path $Root "src/generated/resources/data/ultratech/progression_audit/recipe_manifest.json"
if (-not (Test-Path -LiteralPath $manifestPath)) {
    Write-Host "Missing recipe manifest: $manifestPath" -ForegroundColor Red
    Write-Host "Run .\gradlew.bat runData before this validation."
    exit 1
}

$manifest = Get-Content -LiteralPath $manifestPath -Raw | ConvertFrom-Json
$recipes = @($manifest.recipes.PSObject.Properties)
$missing = New-Object System.Collections.Generic.List[string]
foreach ($entry in $recipes) {
    $id = $entry.Name
    if ($id -notmatch '^ultratech:(.+)$') {
        $missing.Add("Invalid manifest recipe ID: $id")
        continue
    }
    $path = $Matches[1].Replace('/', [System.IO.Path]::DirectorySeparatorChar) + ".json"
    $generated = Join-Path $Root "src/generated/resources/data/ultratech/recipes/$path"
    $authored = Join-Path $Root "src/main/resources/data/ultratech/recipes/$path"
    if (-not (Test-Path -LiteralPath $generated) -and -not (Test-Path -LiteralPath $authored)) {
        $missing.Add("Manifest recipe file missing: $id")
    }
}

Write-Host "Recipe manifest: $($manifest.recipe_count) expected runtime recipes, $($recipes.Count) entries."
if ([int]$manifest.recipe_count -ne $recipes.Count) {
    $missing.Add("Manifest count does not match recipe entry count.")
}
if ($missing.Count -gt 0) {
    $missing | ForEach-Object { Write-Host $_ -ForegroundColor Red }
    exit 1
}

Write-Host "Recipe manifest validation passed." -ForegroundColor Green
