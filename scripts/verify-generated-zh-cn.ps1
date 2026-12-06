param(
    [string]$Root = (Resolve-Path (Join-Path $PSScriptRoot ".."))
)
$ErrorActionPreference = "Stop"
# Historical filename retained: this now verifies English compatibility aliases.
$pairs = @(
    "src/generated/resources/assets/ultratech/lang",
    "src/main/resources/assets/ultratech/lang",
    "AiImageAudit/src/main/resources/assets/aiimageaudit/lang"
)
$issues = [System.Collections.Generic.List[string]]::new()
foreach ($relative in $pairs) {
    $directory = Join-Path $Root $relative
    $englishPath = Join-Path $directory "en_us.json"
    $aliasPath = Join-Path $directory "zh_cn.json"
    if (-not (Test-Path -LiteralPath $englishPath) -or -not (Test-Path -LiteralPath $aliasPath)) {
        throw "Missing English resource or compatibility alias: $directory"
    }
    $english = Get-Content -Raw -Encoding UTF8 -LiteralPath $englishPath | ConvertFrom-Json
    $alias = Get-Content -Raw -Encoding UTF8 -LiteralPath $aliasPath | ConvertFrom-Json
    $expected = @{}
    foreach ($property in $english.PSObject.Properties) {
        $expected[$property.Name] = [string]$property.Value
        if ([string]$property.Value -match '[^\x00-\x7F]') {
            $issues.Add("Non-ASCII English display value: $relative/$($property.Name)")
        }
    }
    foreach ($property in $alias.PSObject.Properties) {
        if (-not $expected.ContainsKey($property.Name)) {
            $issues.Add("Unexpected locale-alias key: $relative/$($property.Name)")
        } elseif ([string]$property.Value -cne $expected[$property.Name]) {
            $issues.Add("English locale-alias mismatch: $relative/$($property.Name)")
        } else {
            $expected.Remove($property.Name)
        }
    }
    foreach ($key in $expected.Keys) { $issues.Add("Missing locale-alias key: $relative/$key") }
    Write-Host "$relative : $(@($english.PSObject.Properties).Count) English keys"
}
if ($issues.Count -gt 0) {
    $issues | Select-Object -First 40 | ForEach-Object { Write-Host $_ -ForegroundColor Red }
    throw "English locale-alias audit failed: $($issues.Count) issue(s)."
}
Write-Host "English locale-alias parity and ASCII validation passed." -ForegroundColor Green
