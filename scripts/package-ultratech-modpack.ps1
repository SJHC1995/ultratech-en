<#
.SYNOPSIS
    Packages UltraTech plus its required and recommended client dependencies into
    a Minecraft 1.20.1 / Forge 47.4.4 modpack that PCL2 can import.

.DESCRIPTION
    Produces three artifacts under dist/:
      * <name>-PCL2 Integration package.zip   CurseForge layout (manifest.json + overrides/) - drag into PCL2.
      * <name>-Simple bag.zip       Plain layout (mods/ at the archive root) for manual installs.
      * <name>-Verify.txt         SHA-512 checksums of every shipped jar.

    Every source jar is verified before packaging, so a missing dependency fails
    loudly instead of silently producing an unplayable pack.

.PARAMETER UltraTechJar
    Explicit UltraTech jar. Defaults to the newest ultratech-*.jar in build/libs.

.PARAMETER OutputRoot
    Directory that receives the staged pack and the archives. Default: dist.
#>
[CmdletBinding()]
param(
    [string]$UltraTechJar,
    [string]$OutputRoot,
    [string]$PackName
)

$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.IO.Compression.FileSystem

$projectRoot = Split-Path -Parent $PSScriptRoot
if (-not $OutputRoot) { $OutputRoot = Join-Path $projectRoot 'dist' }

$modVersion = 'unknown'
$propertiesPath = Join-Path $projectRoot 'gradle.properties'
if (Test-Path $propertiesPath) {
    $match = Select-String -Path $propertiesPath -Pattern '^mod_version=(.+)$' | Select-Object -First 1
    if ($match) { $modVersion = $match.Matches[0].Groups[1].Value.Trim() }
}
if (-not $PackName) { $PackName = "UltraTech-$modVersion-1.20.1-Forge47.4.4" }

$gradleModules = Join-Path $env:USERPROFILE '.gradle\caches\modules-2\files-2.1'

function Find-CachedJar {
    param([string]$Group, [string]$Artifact, [string]$Version, [string]$FileName)
    $root = Join-Path $gradleModules (Join-Path $Group $Artifact)
    if (-not (Test-Path $root)) { return $null }
    $candidates = Get-ChildItem -Path $root -Recurse -File -Filter $FileName -ErrorAction SilentlyContinue
    if (-not $candidates) { return $null }
    return ($candidates | Sort-Object LastWriteTime -Descending | Select-Object -First 1).FullName
}

if (-not $UltraTechJar) {
    $libs = Join-Path $projectRoot 'build\libs'
    $candidate = Get-ChildItem -Path $libs -File -Filter 'ultratech-*.jar' -ErrorAction SilentlyContinue |
        Where-Object { $_.Name -notlike '*-all.jar' -and $_.Name -notlike '*-sources.jar' } |
        Sort-Object LastWriteTime -Descending |
        Select-Object -First 1
    if (-not $candidate) { throw "No UltraTech jar found in $libs. Run 'gradlew build' first." }
    $UltraTechJar = $candidate.FullName
}
if (-not (Test-Path $UltraTechJar)) { throw "UltraTech jar not found: $UltraTechJar" }

$aiImageAuditJar = Get-ChildItem -Path (Join-Path $projectRoot 'AiImageAudit\build\libs') -File `
        -Filter 'aiimageaudit-*-all.jar' -ErrorAction SilentlyContinue |
    Sort-Object LastWriteTime -Descending | Select-Object -First 1
if (-not $aiImageAuditJar) {
    $plain = Get-ChildItem -Path (Join-Path $projectRoot 'AiImageAudit\build\libs') -File `
            -Filter 'aiimageaudit-*.jar' -ErrorAction SilentlyContinue |
        Where-Object { $_.Name -notlike '*-sources.jar' } |
        Sort-Object LastWriteTime -Descending | Select-Object -First 1
    if ($plain) { $aiImageAuditJar = $plain }
}

$sources = [System.Collections.Generic.List[object]]::new()
function Add-Source {
    param([string]$Path, [string]$DisplayName, [string]$Role)
    if (-not $Path -or -not (Test-Path $Path)) {
        throw "Missing $Role jar: $Path"
    }
    $sources.Add([pscustomobject]@{
            Path        = (Resolve-Path $Path).Path
            FileName    = $DisplayName
            Role        = $Role
            Length      = (Get-Item $Path).Length
        })
}

Add-Source -Path $UltraTechJar -DisplayName (Split-Path -Leaf $UltraTechJar) -Role 'UltraTech (main mod)'
Add-Source -DisplayName 'geckolib-forge-1.20.1-4.8.4.jar' -Role 'GeckoLib (required dependency)' -Path (
    Find-CachedJar -Group 'software.bernie.geckolib' -Artifact 'geckolib-forge-1.20.1' -Version '4.8.4' `
        -FileName 'geckolib-forge-1.20.1-4.8.4.jar')
Add-Source -DisplayName 'jei-1.20.1-forge-15.20.0.132.jar' -Role 'JEI (recipe viewer)' -Path (
    Find-CachedJar -Group 'mezz.jei' -Artifact 'jei-1.20.1-forge' -Version '15.20.0.132' `
        -FileName 'jei-1.20.1-forge-15.20.0.132.jar')
Add-Source -DisplayName 'theoneprobe-1.20.1-10.0.1-3.jar' -Role 'The One Probe (block info overlay)' -Path (
    Find-CachedJar -Group 'mcjty.theoneprobe' -Artifact 'theoneprobe' -Version '1.20.1-10.0.1-3' `
        -FileName 'theoneprobe-1.20.1-10.0.1-3.jar')
Add-Source -DisplayName 'Patchouli-1.20.1-85-FORGE.jar' -Role 'Patchouli (in-game guide books)' -Path (
    Join-Path $projectRoot 'libs\Patchouli-1.20.1-85-FORGE.jar')
if ($aiImageAuditJar) {
    Add-Source -Path $aiImageAuditJar.FullName -DisplayName $aiImageAuditJar.Name `
        -Role 'AiImageAudit (client texture audit tool)'
}

$stage = Join-Path $OutputRoot $PackName
$modsDir = Join-Path $stage 'mods'
$overridesMods = Join-Path $stage 'overrides\mods'
foreach ($dir in @($OutputRoot, $stage, $modsDir, $overridesMods)) {
    New-Item -ItemType Directory -Force -Path $dir | Out-Null
}

$checksumLines = [System.Collections.Generic.List[string]]::new()
$checksumLines.Add("# $PackName - SHA-512")
$modList = [System.Collections.Generic.List[string]]::new()

foreach ($source in $sources) {
    Copy-Item -Path $source.Path -Destination (Join-Path $modsDir $source.FileName) -Force
    Copy-Item -Path $source.Path -Destination (Join-Path $overridesMods $source.FileName) -Force
    $hash = (Get-FileHash -Path $source.Path -Algorithm SHA512).Hash.ToLowerInvariant()
    $checksumLines.Add("$hash  $($source.FileName)")
    $modList.Add("<li><strong>$($source.FileName)</strong> - $($source.Role)</li>")
    Write-Host ("  {0,-44} {1,10:N0} bytes  {2}" -f $source.FileName, $source.Length, $source.Role)
}

$readme = @"
UltraTech Integration package(Minecraft 1.20.1 / Forge 47.4.4)
====================================================

Install(PCL2)
------------
1. Open PCL2.
2. Compress the folder where this directory is located(*PCL2 Integration package.zip)Straight in PCL2 Window, Or
   \"Version Settings -> Import Integration Package\"of which to choose zip.
3. PCL2 Auto-installation Forge 47.4.4 And put mods Copy New Instance, Start when youre done.

Contained Modules
------------
$(($sources | ForEach-Object { "  * $($_.FileName)  -  $($_.Role)" }) -join "`r`n")

Keys in Game(AiImageAudit Paste approval tool, Yes\"Control\"Remix)
--------------------------------------------------------
  K  Verify the creation bar icon for which the mouse is meant(Open Full Audit Window)
  H  Scan the current creation page and automatically record the anomaly icon
  J  Open Queue of Posters to Rework
Command: /texture_regen list|stats|open|sweep|hand|export|mark_done|ignore|issue|note
Export: /texture_regen export Yes <Game Directory>\texture_audit\exports\ Bottom Generate
      ultratech_texture_inbox_<Time>.zip(Thumbnail, Panelshot, JSON/CSV & Redraw Phrasing),
      Its directly available UltraTexture Studio.

Paste and review curriculum
------------
  The auditors will have to see the package[Reviewer s curriculum]: Markdown Version(Reviewer s curriculum.md)Its easy to change,
  Word Version(Reviewer s curriculum.docx)Easy to print and distribute; Criteria for determination, Remarks, Export and return processes are in there.
  Available after document update scripts/md-to-docx.py Regenerated Word Version.

Run Requirements
--------
  * Minecraft 1.20.1 + Forge 47.4.4(Dont replace it NeoForge or Fabric)
  * Java 17
  * Recommended allocation 4 GB Above Memory(UltraTech Its a big resource, Its a slow first time into the world)

Attention
--------
  * UltraTech For now 2.0.0-demo Development, Content is still in a fast iterative fashion, There may be unloaded formulations or place-holders.
  * Please do not follow this package directly after joining other technology modules; UltraTech Its 30 Phase progress and formulation system as it is + This bag depends on the alignment.
"@
$readmePath = Join-Path $stage 'README-Installation description.txt'
Set-Content -Path $readmePath -Value $readme -Encoding UTF8
Copy-Item -Path $readmePath -Destination (Join-Path $stage 'overrides\README-Description of the integration package.txt') -Force

# The reviewer guide ships with the pack so an auditor needs nothing else.
$tutorialSource = Join-Path $projectRoot 'AiImageAudit\docs\Reviewer s curriculum.md'
$tutorialDocxSource = Join-Path $projectRoot 'AiImageAudit\docs\Reviewer s curriculum.docx'
$tutorialShipped = $false
if (Test-Path $tutorialSource) {
    Copy-Item -Path $tutorialSource -Destination (Join-Path $stage 'Reviewer s curriculum.md') -Force
    Copy-Item -Path $tutorialSource -Destination (Join-Path $stage 'overrides\Reviewer s curriculum.md') -Force
    $tutorialShipped = $true
} else {
    Write-Warning "Reviewer guide not found, skipping: $tutorialSource"
}
if (Test-Path $tutorialDocxSource) {
    Copy-Item -Path $tutorialDocxSource -Destination (Join-Path $stage 'Reviewer s curriculum.docx') -Force
    Copy-Item -Path $tutorialDocxSource -Destination (Join-Path $stage 'overrides\Reviewer s curriculum.docx') -Force
} else {
    Write-Warning "Word reviewer guide not found; run scripts/md-to-docx.py first: $tutorialDocxSource"
}

$manifest = [ordered]@{
    manifestType    = 'minecraftModpack'
    manifestVersion = 1
    name            = $PackName
    version         = '2.0.0'
    author          = 'Halfsword (UltraTech) / SJHC1995 (AiImageAudit)'
    description     = 'UltraTech 2.0.0-demo with every required client dependency for Minecraft 1.20.1 Forge 47.4.4.'
    files           = @()
    overrides       = 'overrides'
    minecraft       = [ordered]@{
        version     = '1.20.1'
        modLoaders  = @([ordered]@{ id = 'forge-47.4.4'; primary = $true })
    }
}
$manifestPath = Join-Path $stage 'manifest.json'
$manifest | ConvertTo-Json -Depth 8 | Set-Content -Path $manifestPath -Encoding UTF8

$modListHtml = @"
<!DOCTYPE html>
<html lang="zh-CN"><head><meta charset="UTF-8"><title>$PackName</title></head>
<body><h1>$PackName</h1>
<p>Minecraft 1.20.1 / Forge 47.4.4</p>
<ul>
$($modList -join "`r`n")
</ul></body></html>
"@
Set-Content -Path (Join-Path $stage 'modlist.html') -Value $modListHtml -Encoding UTF8

# CurseForge-layout archive: manifest.json + overrides/ at the archive root.
$cfZip = Join-Path $OutputRoot "$PackName-PCL2 Integration package.zip"
if (Test-Path $cfZip) { Remove-Item $cfZip -Force }
$cfStage = Join-Path $OutputRoot '_cf-stage'
if (Test-Path $cfStage) { Remove-Item $cfStage -Recurse -Force }
New-Item -ItemType Directory -Force -Path $cfStage | Out-Null
Copy-Item -Path $manifestPath -Destination $cfStage
Copy-Item -Path (Join-Path $stage 'modlist.html') -Destination $cfStage
Copy-Item -Path (Join-Path $stage 'overrides') -Destination $cfStage -Recurse
[System.IO.Compression.ZipFile]::CreateFromDirectory($cfStage, $cfZip, [System.IO.Compression.CompressionLevel]::Optimal, $false)
Remove-Item $cfStage -Recurse -Force

# Plain archive: mods/ plus the install note at the archive root, for manual copying.
$plainZip = Join-Path $OutputRoot "$PackName-Simple bag.zip"
if (Test-Path $plainZip) { Remove-Item $plainZip -Force }
$plainStage = Join-Path $OutputRoot '_plain-stage'
if (Test-Path $plainStage) { Remove-Item $plainStage -Recurse -Force }
New-Item -ItemType Directory -Force -Path (Join-Path $plainStage 'mods') | Out-Null
Copy-Item -Path (Join-Path $modsDir '*') -Destination (Join-Path $plainStage 'mods') -Force
Copy-Item -Path $readmePath -Destination (Join-Path $plainStage 'README-Installation description.txt')
if ($tutorialShipped) {
    Copy-Item -Path $tutorialSource -Destination (Join-Path $plainStage 'Reviewer s curriculum.md')
}
if (Test-Path $tutorialDocxSource) {
    Copy-Item -Path $tutorialDocxSource -Destination (Join-Path $plainStage 'Reviewer s curriculum.docx')
}
[System.IO.Compression.ZipFile]::CreateFromDirectory($plainStage, $plainZip, [System.IO.Compression.CompressionLevel]::Optimal, $false)
Remove-Item $plainStage -Recurse -Force

Set-Content -Path (Join-Path $OutputRoot "$PackName-Verify.txt") -Value ($checksumLines -join "`r`n") -Encoding UTF8

Write-Host ''
Write-Host 'Packaged:'
Get-ChildItem $OutputRoot -File | Where-Object { $_.Name -like "$PackName*" } |
    ForEach-Object { Write-Host ("  {0,-56} {1,12:N0} bytes" -f $_.Name, $_.Length) }
Write-Host "  staged folder: $stage"
