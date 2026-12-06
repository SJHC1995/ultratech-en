<#
.SYNOPSIS
Performs aggregate-only structural analysis of public ZIP/MRPACK study inputs.

.DESCRIPTION
The script opens archives without extracting them. It records only archive-level
counts, integrity, hashes, and broad directory/manifest signals in the external
Codex study directory. It never copies third-party recipes, quest text, scripts,
assets, localization, identifiers, or numeric content into UltraTech.
#>
[CmdletBinding()]
param(
    [string]$SampleDirectory = ("C:\" + [char]0x6837 + [char]0x672c),
    [string]$StudyRoot = "$env:USERPROFILE\.codex\modpack-study",
    [ValidateRange(1, 1000)]
    [int]$MinimumValidCount = 256
)

$ErrorActionPreference = "Stop"
Add-Type -AssemblyName System.IO.Compression.FileSystem

function Get-ArchiveStructure {
    param([Parameter(Mandatory = $true)][IO.FileInfo]$File)

    $archive = [IO.Compression.ZipFile]::OpenRead($File.FullName)
    try {
        $entries = @($archive.Entries)
        if ($entries.Count -eq 0) {
            throw "Archive contains no entries."
        }

        $names = @($entries | ForEach-Object { $_.FullName })
        $manifest = @($entries | Where-Object { $_.FullName -eq "modrinth.index.json" }) | Select-Object -First 1
        $mrpackFileCount = 0
        if ($null -ne $manifest) {
            $reader = [IO.StreamReader]::new($manifest.Open())
            try {
                $index = $reader.ReadToEnd() | ConvertFrom-Json
                $mrpackFileCount = @($index.files).Count
            } finally {
                $reader.Dispose()
            }
        }

        $extensionCounts = @(
            $entries |
                Where-Object { -not [string]::IsNullOrWhiteSpace($_.Name) } |
                Group-Object { [IO.Path]::GetExtension($_.Name).ToLowerInvariant() } |
                Sort-Object Count -Descending |
                Select-Object -First 12 |
                ForEach-Object {
                    [pscustomobject]@{
                        extension = if ([string]::IsNullOrWhiteSpace($_.Name)) { "[none]" } else { $_.Name }
                        entry_count = $_.Count
                    }
                }
        )

        return [pscustomobject]@{
            valid = $true
            reason = ""
            entry_count = $entries.Count
            compressed_bytes = [int64](($entries | Measure-Object -Property CompressedLength -Sum).Sum)
            uncompressed_bytes = [int64](($entries | Measure-Object -Property Length -Sum).Sum)
            extension_counts = $extensionCounts
            contains_modrinth_index = ($null -ne $manifest)
            modrinth_manifest_file_count = $mrpackFileCount
            contains_mod_jars = @($names | Where-Object { $_ -match "(?i)\.jar$" }).Count -gt 0
            contains_configs = @($names | Where-Object { $_ -match "(?i)(^|/)(config|configs|defaultconfigs)(/|$)" }).Count -gt 0
            contains_automation_scripts = @($names | Where-Object { $_ -match "(?i)(^|/)(kubejs|scripts)(/|$)" }).Count -gt 0
            contains_quest_data = @($names | Where-Object { $_ -match "(?i)(^|/)(quests|ftbquests)(/|$)" }).Count -gt 0
            contains_overrides = @($names | Where-Object { $_ -match "(?i)(^|/)(overrides|resourcepacks)(/|$)" }).Count -gt 0
            contains_documentation = @($names | Where-Object { $_ -match "(?i)(^|/)(docs|documentation)(/|$)|(^|/)readme(\.|$)" }).Count -gt 0
        }
    } finally {
        $archive.Dispose()
    }
}

function Get-FeatureCount {
    param([Parameter(Mandatory = $true)]$Records, [Parameter(Mandatory = $true)][string]$Property)
    return @($Records | Where-Object { $_.structure.$Property }).Count
}

if (-not (Test-Path -LiteralPath $SampleDirectory)) {
    throw "Sample directory does not exist: $SampleDirectory"
}
New-Item -ItemType Directory -Force -Path $StudyRoot | Out-Null

$registryPath = Join-Path $StudyRoot "public-256-archive-registry.json"
$sourceByArchive = @{}
if (Test-Path -LiteralPath $registryPath) {
    try {
        $registry = Get-Content -LiteralPath $registryPath -Raw | ConvertFrom-Json
        foreach ($record in @($registry.records)) {
            if (-not [string]::IsNullOrWhiteSpace($record.archive)) {
                $sourceByArchive[[IO.Path]::GetFullPath($record.archive)] = [pscustomobject]@{
                    source_kind = $record.source_kind
                    selection = $record.selection
                    relevance_score = $record.relevance_score
                    categories = @($record.categories)
                    status = $record.status
                }
            }
        }
    } catch {
        Write-Warning "Archive registry is unavailable for source annotations: $($_.Exception.Message)"
    }
}

$files = @(
    Get-ChildItem -LiteralPath $SampleDirectory -File |
        Where-Object { $_.Extension -in @(".zip", ".mrpack") } |
        Sort-Object Name
)
if ($files.Count -lt $MinimumValidCount) {
    throw "Found only $($files.Count) candidate archives. Minimum required is $MinimumValidCount."
}

$records = @()
foreach ($file in $files) {
    Write-Host "Analyzing $($file.Name)"
    $structure = $null
    try {
        $structure = Get-ArchiveStructure -File $file
    } catch {
        $structure = [pscustomobject]@{
            valid = $false
            reason = $_.Exception.Message
            entry_count = 0
            compressed_bytes = 0
            uncompressed_bytes = 0
            extension_counts = @()
            contains_modrinth_index = $false
            modrinth_manifest_file_count = 0
            contains_mod_jars = $false
            contains_configs = $false
            contains_automation_scripts = $false
            contains_quest_data = $false
            contains_overrides = $false
            contains_documentation = $false
        }
    }

    $fullPath = [IO.Path]::GetFullPath($file.FullName)
    $source = if ($sourceByArchive.ContainsKey($fullPath)) { $sourceByArchive[$fullPath] } else {
        [pscustomobject]@{
            source_kind = "legacy_or_user_import"
            selection = "preexisting_external_sample"
            relevance_score = $null
            categories = @()
            status = ""
        }
    }
    $records += [pscustomobject][ordered]@{
        archive = $fullPath
        archive_name = $file.Name
        archive_kind = $file.Extension.TrimStart(".").ToLowerInvariant()
        bytes = $file.Length
        sha256 = (Get-FileHash -LiteralPath $file.FullName -Algorithm SHA256).Hash.ToLowerInvariant()
        source = $source
        structure = $structure
    }
}

$valid = @($records | Where-Object { $_.structure.valid })
$invalid = @($records | Where-Object { -not $_.structure.valid })
$outputPath = Join-Path $StudyRoot "public-archive-structure-analysis-$(Get-Date -Format 'yyyy-MM-dd').json"
$summary = [pscustomobject][ordered]@{
    archive_count = $records.Count
    valid_archive_count = $valid.Count
    invalid_archive_count = $invalid.Count
    archive_kinds = @(
        $valid | Group-Object archive_kind | Sort-Object Name |
            ForEach-Object { [pscustomobject]@{ kind = $_.Name; count = $_.Count } }
    )
    total_archive_bytes = [int64](($valid | Measure-Object -Property bytes -Sum).Sum)
    total_zip_entries = [int64](($valid | ForEach-Object { $_.structure.entry_count } | Measure-Object -Sum).Sum)
    total_modrinth_manifest_files = [int64](($valid | ForEach-Object { $_.structure.modrinth_manifest_file_count } | Measure-Object -Sum).Sum)
    feature_prevalence = [pscustomobject]@{
        modrinth_index = Get-FeatureCount -Records $valid -Property "contains_modrinth_index"
        embedded_mod_jars = Get-FeatureCount -Records $valid -Property "contains_mod_jars"
        configs = Get-FeatureCount -Records $valid -Property "contains_configs"
        automation_scripts = Get-FeatureCount -Records $valid -Property "contains_automation_scripts"
        quest_data = Get-FeatureCount -Records $valid -Property "contains_quest_data"
        overrides = Get-FeatureCount -Records $valid -Property "contains_overrides"
        documentation = Get-FeatureCount -Records $valid -Property "contains_documentation"
    }
}

[pscustomobject][ordered]@{
    schema_version = 1
    generated_at_utc = (Get-Date).ToUniversalTime().ToString("o")
    policy = "Aggregate-only analysis of user-authorized, public, external study inputs. No third-party archive content is extracted into UltraTech or reproduced by this report."
    sample_directory = [IO.Path]::GetFullPath($SampleDirectory)
    summary = $summary
    archives = $records
} | ConvertTo-Json -Depth 12 | Set-Content -LiteralPath $outputPath -Encoding utf8

$summary | ConvertTo-Json -Depth 6
Write-Host "Wrote aggregate-only analysis: $outputPath"
if ($valid.Count -lt $MinimumValidCount -or $invalid.Count -gt 0) {
    exit 1
}
