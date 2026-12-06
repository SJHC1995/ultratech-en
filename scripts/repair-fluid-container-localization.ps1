Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent $PSScriptRoot
$zhPath = Join-Path $root 'src/main/resources/assets/ultratech/lang/zh_cn.json'
$enPath = Join-Path $root 'src/main/resources/assets/ultratech/lang/en_us.json'
$fluidPath = Join-Path $root 'src/main/java/com/halfsword/ultratech/content/IndustrialFluid.java'

function Read-RecoverableLanguageFile {
    param([string]$Path)

    $entries = [ordered]@{}
    foreach ($line in [System.IO.File]::ReadAllLines($Path)) {
        if ($line -match '^\s*$|^\s*\{\s*$|^\s*\}\s*$') {
            continue
        }

        if ($line -notmatch '^\s*"(?<key>(?:\\.|[^"])*)":\s*"(?<value>(?:\\.|[^"])*)"?\s*,?\s*$') {
            throw "Cannot recover language entry: $line"
        }

        $rawValue = $Matches.value
        try {
            $entries[$Matches.key] = ConvertFrom-Json ('"' + $rawValue + '"')
        } catch {
            $entries[$Matches.key] = $rawValue
        }
    }
    return $entries
}

function Write-LanguageFile {
    param(
        [string]$Path,
        [System.Collections.Specialized.OrderedDictionary]$Entries
    )

    $json = $Entries | ConvertTo-Json -Depth 4
    [System.IO.File]::WriteAllText($Path, $json + [Environment]::NewLine, [System.Text.UTF8Encoding]::new($false))
}

function To-JavaUnicode {
    param([string]$Text)

    return [string]::Concat(($Text.ToCharArray() | ForEach-Object {
        $code = [int][char]$_
        if ($code -gt 0x7F) {
            '\u{0:X4}' -f $code
        } else {
            $_
        }
    }))
}

$zh = Read-RecoverableLanguageFile $zhPath
$en = Read-RecoverableLanguageFile $enPath

$fluidSource = Get-Content -Raw $fluidPath
$fluidMatches = [regex]::Matches($fluidSource, 'fluid\("(?<id>[^"]+)",\s*"(?<en>[^"]+)"')
if ($fluidMatches.Count -eq 0) {
    throw 'No IndustrialFluid entries found.'
}
$linePattern = '^(?<prefix>\s*fluid\("(?<id>[^"]+)",\s*"(?<en>[^"]+)",\s*)"(?<old>.*?)(?<suffix>",\s*"[^"]+",\s*\d+.*)$'
$sourceFluidNames = @{}
foreach ($line in [System.IO.File]::ReadAllLines($fluidPath)) {
    if ($line -match $linePattern) {
        $sourceFluidNames[$Matches.id] = $Matches.old
    }
}

$materials = @(
    [pscustomobject]@{ Id = 'copper'; En = 'Copper'; Zh = [string][char]0x94DC },
    [pscustomobject]@{ Id = 'steel'; En = 'Steel'; Zh = [string][char]0x94A2 },
    [pscustomobject]@{ Id = 'titanium'; En = 'Titanium'; Zh = [string][char]0x949B },
    [pscustomobject]@{ Id = 'tungsten'; En = 'Tungsten'; Zh = [string][char]0x94A8 },
    [pscustomobject]@{ Id = 'shadow'; En = 'Shadow'; Zh = ([string][char]0x6697) + ([string][char]0x5F71) },
    [pscustomobject]@{ Id = 'quantum'; En = 'Quantum'; Zh = ([string][char]0x91CF) + ([string][char]0x5B50) },
    [pscustomobject]@{ Id = 'spacetime'; En = 'Spacetime'; Zh = ([string][char]0x65F6) + ([string][char]0x7A7A) },
    [pscustomobject]@{ Id = 'cosmic'; En = 'Cosmic'; Zh = ([string][char]0x5BF0) + ([string][char]0x5B87) }
)

$fluids = @()
foreach ($match in $fluidMatches) {
    $id = $match.Groups['id'].Value
    $zhKey = "block.ultratech.${id}_fluid"
    if ($zh.Contains($zhKey)) {
        $zhName = [string]$zh[$zhKey]
    } elseif ($sourceFluidNames.ContainsKey($id)) {
        $rawZhName = $sourceFluidNames[$id]
        if ($rawZhName -match '\\u[0-9A-Fa-f]{4}') {
            try {
                $zhName = ConvertFrom-Json ('"' + $rawZhName + '"')
            } catch {
                $zhName = $rawZhName
            }
        } else {
            $gbk = [System.Text.Encoding]::GetEncoding(936)
            $zhName = [System.Text.Encoding]::UTF8.GetString($gbk.GetBytes($rawZhName)).TrimEnd('?')
        }
    } else {
        throw "Missing fluid localization source: $zhKey"
    }
    $fluids += [pscustomobject]@{
        Id = $id
        En = $match.Groups['en'].Value
        Zh = $zhName
    }
}

$knownFluidNames = @{
    nitric_acid = ([string][char]0x785D) + ([string][char]0x9178)
    phosphoric_acid = ([string][char]0x78F7) + ([string][char]0x9178)
}
foreach ($fluid in $fluids) {
    if ($knownFluidNames.ContainsKey($fluid.Id)) {
        $fluid.Zh = $knownFluidNames[$fluid.Id]
    }
}

$emptyContainerSuffix = ([string][char]0x5236) + ([string][char]0x7A7A) + ([string][char]0x6D41) + ([string][char]0x4F53) + ([string][char]0x5BB9) + ([string][char]0x5668)
$filledContainerPrefixSuffix = [string][char]0x5236
$filledContainerSuffix = ([string][char]0x6D41) + ([string][char]0x4F53) + ([string][char]0x5BB9) + ([string][char]0x5668)
$creativePrefix = ([string][char]0x521B) + ([string][char]0x9020) + ([string][char]0x65E0) + ([string][char]0x9650)
$tankSuffix = [string][char]0x7F50

foreach ($material in $materials) {
    $emptyKey = "item.ultratech.$($material.Id)_empty_fluid_container"
    $zh[$emptyKey] = "$($material.Zh)$emptyContainerSuffix"
    $en[$emptyKey] = "Empty $($material.En) Fluid Container"

    foreach ($fluid in $fluids) {
        $itemKey = "item.ultratech.$($material.Id)_$($fluid.Id)_fluid_container"
        $zh[$itemKey] = "$($material.Zh)$filledContainerPrefixSuffix$($fluid.Zh)$filledContainerSuffix"
        $en[$itemKey] = "$($material.En) $($fluid.En) Fluid Container"
    }
}

$creativeFluids = @(
    [pscustomobject]@{ Id = 'water'; En = 'Water'; Zh = [string][char]0x6C34 },
    [pscustomobject]@{ Id = 'lava'; En = 'Lava'; Zh = ([string][char]0x5CA9) + ([string][char]0x6D46) }
) + $fluids
foreach ($fluid in $creativeFluids) {
    $blockKey = "block.ultratech.creative_infinite_$($fluid.Id)_tank"
    $zh[$blockKey] = "$creativePrefix$($fluid.Zh)$tankSuffix"
    $en[$blockKey] = "Creative Infinite $($fluid.En) Tank"
}

Write-LanguageFile $zhPath $zh
Write-LanguageFile $enPath $en

$repairedSource = foreach ($line in [System.IO.File]::ReadAllLines($fluidPath)) {
    if ($line -match $linePattern) {
        $id = $Matches.id
        $fluid = $fluids | Where-Object Id -eq $id
        if ($null -eq $fluid) {
            throw "No localized fluid metadata for $id"
        }
        $Matches.prefix + '"' + (To-JavaUnicode $fluid.Zh) + $Matches.suffix
    } else {
        $line
    }
}
[System.IO.File]::WriteAllLines($fluidPath, $repairedSource, [System.Text.UTF8Encoding]::new($false))

Write-Host "Repaired $($fluids.Count) fluid definitions and $($materials.Count * ($fluids.Count + 1) + $creativeFluids.Count) container/tank language keys."
