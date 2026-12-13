param(
    [string]$Root = (Resolve-Path (Join-Path $PSScriptRoot ".."))
)
$ErrorActionPreference = "Stop"
# Historical filename retained: this now verifies English compatibility aliases.
$pairs = @(
    "src/generated/resources/assets/ultratech/lang",
    "src/main/resources/assets/ultratech/lang"
)
$issues = [System.Collections.Generic.List[string]]::new()

function Test-LocalePair([string]$Label, [string]$EnglishText, [string]$AliasText) {
    $english = $EnglishText | ConvertFrom-Json
    $alias = $AliasText | ConvertFrom-Json
    $expected = [System.Collections.Generic.Dictionary[string, string]]::new([System.StringComparer]::Ordinal)
    foreach ($property in $english.PSObject.Properties) {
        $expected[$property.Name] = [string]$property.Value
        if ([string]$property.Value -match '[^\x00-\x7F]') {
            $issues.Add("Non-ASCII English display value: $Label/$($property.Name)")
        }
    }
    foreach ($property in $alias.PSObject.Properties) {
        if (-not $expected.ContainsKey($property.Name)) {
            $issues.Add("Unexpected locale-alias key: $Label/$($property.Name)")
        } elseif ([string]$property.Value -cne $expected[$property.Name]) {
            $issues.Add("English locale-alias mismatch: $Label/$($property.Name)")
        } else {
            [void]$expected.Remove($property.Name)
        }
    }
    foreach ($key in $expected.Keys) { $issues.Add("Missing locale-alias key: $Label/$key") }
    Write-Host "$Label : $(@($english.PSObject.Properties).Count) English keys"
}

function Test-LocaleDirectory([string]$relative) {
    $directory = Join-Path $Root $relative
    $englishPath = Join-Path $directory "en_us.json"
    $aliasPath = Join-Path $directory "zh_cn.json"
    if (-not (Test-Path -LiteralPath $englishPath) -or -not (Test-Path -LiteralPath $aliasPath)) {
        throw "Missing English resource or compatibility alias: $directory"
    }
    Test-LocalePair $relative (Get-Content -Raw -Encoding UTF8 -LiteralPath $englishPath) `
        (Get-Content -Raw -Encoding UTF8 -LiteralPath $aliasPath)
}

foreach ($relative in $pairs) {
    Test-LocaleDirectory $relative
}

# This repository intentionally excludes companion source trees. Inspect the
# exact tracked runtime artifact instead; do not skip its locale verification.
$companionSource = "AiImageAudit/src/main/resources/assets/aiimageaudit/lang"
$hasSource = Test-Path -LiteralPath (Join-Path $Root $companionSource)
if ($hasSource) { Test-LocaleDirectory $companionSource }
$companionJar = Join-Path $Root "libs/AiImageAudit-1.1.0.jar"
if (Test-Path -LiteralPath $companionJar) {
    Add-Type -AssemblyName System.IO.Compression.FileSystem
    $archive = [System.IO.Compression.ZipFile]::OpenRead($companionJar)
    try {
        $texts = @{}
        foreach ($locale in @("en_us", "zh_cn")) {
            $entry = $archive.GetEntry("assets/aiimageaudit/lang/$locale.json")
            if ($null -eq $entry) { throw "Missing $locale locale in $companionJar" }
            $reader = [System.IO.StreamReader]::new($entry.Open(), [System.Text.Encoding]::UTF8)
            try { $texts[$locale] = $reader.ReadToEnd() } finally { $reader.Dispose() }
        }
        Test-LocalePair "libs/AiImageAudit-1.1.0.jar" $texts["en_us"] $texts["zh_cn"]
    } finally {
        $archive.Dispose()
    }
} elseif (-not $hasSource) {
    throw "AiImageAudit locale evidence missing: provide its source tree or libs/AiImageAudit-1.1.0.jar."
}
if ($issues.Count -gt 0) {
    $issues | Select-Object -First 40 | ForEach-Object { Write-Host $_ -ForegroundColor Red }
    throw "English locale-alias audit failed: $($issues.Count) issue(s)."
}
Write-Host "English locale-alias parity and ASCII validation passed." -ForegroundColor Green
