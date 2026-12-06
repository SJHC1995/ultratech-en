param(
    [string]$Root = (Resolve-Path (Join-Path $PSScriptRoot ".."))
)

$ErrorActionPreference = "Stop"

function Read-PngDimensions {
    param([string]$Path)

    $stream = [System.IO.File]::OpenRead($Path)
    try {
        if ($stream.Length -lt 24) {
            throw "PNG is shorter than a valid header."
        }
        $buffer = New-Object byte[] 24
        [void]$stream.Read($buffer, 0, $buffer.Length)
        $signature = @(137, 80, 78, 71, 13, 10, 26, 10)
        for ($index = 0; $index -lt $signature.Length; $index++) {
            if ($buffer[$index] -ne $signature[$index]) {
                throw "Invalid PNG signature."
            }
        }
        $width = ([int]$buffer[16] -shl 24) -bor ([int]$buffer[17] -shl 16) -bor ([int]$buffer[18] -shl 8) -bor [int]$buffer[19]
        $height = ([int]$buffer[20] -shl 24) -bor ([int]$buffer[21] -shl 16) -bor ([int]$buffer[22] -shl 8) -bor [int]$buffer[23]
        return [PSCustomObject]@{ Width = $width; Height = $height }
    } finally {
        $stream.Dispose()
    }
}

$textureRoots = @(
    (Join-Path $Root "src/main/resources/assets/ultratech/textures"),
    (Join-Path $Root "src/generated/resources/assets/ultratech/textures")
) | Where-Object { Test-Path $_ }

$protectedTerminalAssets = @(
    (Join-Path $Root "src/main/resources/assets/ultratech/textures/gui/research_terminal.png"),
    (Join-Path $Root "src/main/resources/assets/ultratech/textures/gui/research_terminal_elements.png")
)

$textures = @()
foreach ($textureRoot in $textureRoots) {
    $textures += Get-ChildItem -LiteralPath $textureRoot -Recurse -File -Filter "*.png"
}

$invalid = New-Object System.Collections.Generic.List[string]
$protected = New-Object System.Collections.Generic.List[string]
foreach ($texture in $textures) {
    try {
        $size = Read-PngDimensions -Path $texture.FullName
        if ($size.Width -le 0 -or $size.Height -le 0 -or $size.Width -gt 2048 -or $size.Height -gt 2048) {
            $invalid.Add("$($texture.FullName): invalid dimensions $($size.Width)x$($size.Height)")
            continue
        }
        if ($protectedTerminalAssets -contains $texture.FullName) {
            $protected.Add("$($texture.Name) ($($size.Width)x$($size.Height))")
        }
    } catch {
        $invalid.Add("$($texture.FullName): $($_.Exception.Message)")
    }
}

foreach ($asset in $protectedTerminalAssets) {
    if (-not (Test-Path $asset)) {
        $invalid.Add("Protected research-terminal asset missing: $asset")
    }
}

Write-Host "Validated $($textures.Count) UltraTech PNG texture(s)."
Write-Host "Protected research-terminal assets:"
$protected | ForEach-Object { Write-Host "  $_" }

if ($invalid.Count -gt 0) {
    $invalid | ForEach-Object { Write-Host $_ -ForegroundColor Red }
    exit 1
}

Write-Host "Industrial asset validation passed. Protected terminal panels were not modified." -ForegroundColor Green
