param(
    [string]$Root = (Resolve-Path (Join-Path $PSScriptRoot ".."))
)

$ErrorActionPreference = "Stop"

$targets = @(
    (Join-Path $Root "src/main/java"),
    (Join-Path $Root "src/main/resources/assets/ultratech/lang"),
    (Join-Path $Root "src/generated/resources/assets/ultratech/lang")
)

$matches = foreach ($target in $targets) {
    if (-not (Test-Path -LiteralPath $target)) {
        continue
    }
    Get-ChildItem -LiteralPath $target -Recurse -File -Include *.java,*.json |
        Select-String -Pattern '\b(?:FLOPS|FLOF5)\b' -CaseSensitive
}

if ($matches) {
    $matches | ForEach-Object {
        Write-Host ("Non-standard compute unit at {0}:{1}: {2}" -f
                $_.Path, $_.LineNumber, $_.Line.Trim()) -ForegroundColor Red
    }
    exit 1
}

Write-Host "Compute unit format validation passed: player-facing labels use FloPS." -ForegroundColor Green
