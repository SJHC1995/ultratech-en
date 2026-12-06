param(
    [string]$Root = (Resolve-Path (Join-Path $PSScriptRoot ".."))
)

$ErrorActionPreference = "Stop"

$localeFiles = @{
    "zh_cn" = @(
        (Join-Path $Root "src/main/resources/assets/ultratech/lang/zh_cn.json"),
        (Join-Path $Root "src/generated/resources/assets/ultratech/lang/zh_cn.json")
    )
    "en_us" = @(
        (Join-Path $Root "src/main/resources/assets/ultratech/lang/en_us.json"),
        (Join-Path $Root "src/generated/resources/assets/ultratech/lang/en_us.json")
    )
}

$localeKeys = @{}
foreach ($locale in $localeFiles.Keys) {
    $keys = [System.Collections.Generic.HashSet[string]]::new()
    foreach ($file in $localeFiles[$locale]) {
        if (-not (Test-Path $file)) {
            continue
        }

        $json = Get-Content $file -Raw | ConvertFrom-Json
        foreach ($property in @($json.PSObject.Properties)) {
            [void]$keys.Add($property.Name)
        }
    }
    $localeKeys[$locale] = $keys
}

$prefixes = "block|item|container|gui|tooltip|message|command|commands|jei|top|book|creativetab|dimension|biome|effect|entity|key|state|side_mode|direction|research|blueprint|fluid|fluid_type|compute_unit|conduit_kind|conduit_tier|chemical_form|endgame_rarity|multiblock|structure|integration|progression|recipe|power_system|power_metric"
$pattern = '"((?:' + $prefixes + ')\.ultratech\.[^"+]+)"'
$sourceRoots = @(
    (Join-Path $Root "src/main/java"),
    (Join-Path $Root "src/main/resources")
)

$referencedKeys = Get-ChildItem $sourceRoots -Recurse -File |
    Select-String -Pattern $pattern -AllMatches |
    ForEach-Object { $_.Matches | ForEach-Object { $_.Groups[1].Value } } |
    Where-Object {
        $_ -notmatch '\.$' -and
        $_ -ne "item.ultratech.archaeological_scanner_tier_"
    } |
    Sort-Object -Unique

$missingByLocale = @{}
foreach ($locale in $localeKeys.Keys) {
    $missingByLocale[$locale] = @($referencedKeys | Where-Object { -not $localeKeys[$locale].Contains($_) })
}

Write-Host "Literal source keys: $($referencedKeys.Count)"
foreach ($locale in $localeKeys.Keys) {
    Write-Host "$locale language keys: $($localeKeys[$locale].Count)"
    Write-Host "$locale missing keys: $($missingByLocale[$locale].Count)"
}

if (@($missingByLocale.Values | ForEach-Object { $_.Count } | Where-Object { $_ -gt 0 }).Count -gt 0) {
    foreach ($locale in $missingByLocale.Keys) {
        $missingByLocale[$locale] | ForEach-Object { Write-Host "Missing $locale language key: $_" -ForegroundColor Red }
    }
    exit 1
}
