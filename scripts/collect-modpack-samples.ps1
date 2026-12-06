param(
    [string]$StudyRoot = "$env:USERPROFILE\.codex\modpack-study",
    [switch]$FetchPublicSources,
    [switch]$RetryIncomplete
)

$ErrorActionPreference = "Stop"
. (Join-Path $PSScriptRoot "modpack-study-catalog.ps1")

$prohibitedDirectoryNames = @("assets", "textures", "models", "sounds", "lang", "mods")
$prohibitedExtensions = @(".jar", ".zip", ".png", ".jpg", ".jpeg", ".webp", ".gif", ".ogg", ".mp3", ".wav", ".ttf", ".otf")

function Assert-ChildPath {
    param([Parameter(Mandatory = $true)][string]$Candidate, [Parameter(Mandatory = $true)][string]$Root)
    $resolvedCandidate = [IO.Path]::GetFullPath($Candidate)
    $resolvedRoot = [IO.Path]::GetFullPath($Root)
    if (-not $resolvedCandidate.StartsWith($resolvedRoot, [StringComparison]::OrdinalIgnoreCase)) {
        throw "Refusing to access a path outside the external study root: $resolvedCandidate"
    }
    return $resolvedCandidate
}

function Remove-ProhibitedArtifacts {
    param([Parameter(Mandatory = $true)][string]$Destination, [Parameter(Mandatory = $true)][string]$Root)
    $resolvedDestination = Assert-ChildPath -Candidate $Destination -Root $Root
    $removedDirectories = 0
    $removedFiles = 0
    Get-ChildItem -LiteralPath $resolvedDestination -Force -Directory -Recurse -ErrorAction SilentlyContinue |
        Where-Object { $prohibitedDirectoryNames -contains $_.Name.ToLowerInvariant() } |
        Sort-Object FullName -Descending | ForEach-Object {
            Remove-Item -LiteralPath $_.FullName -Force -Recurse
            $removedDirectories++
        }
    Get-ChildItem -LiteralPath $resolvedDestination -Force -File -Recurse -ErrorAction SilentlyContinue |
        Where-Object { $prohibitedExtensions -contains $_.Extension.ToLowerInvariant() } | ForEach-Object {
            Remove-Item -LiteralPath $_.FullName -Force
            $removedFiles++
        }
    return [ordered]@{ directories = $removedDirectories; files = $removedFiles }
}

function Get-StudyFiles {
    param([Parameter(Mandatory = $true)][string]$Destination)
    return @(
        Get-ChildItem -LiteralPath $Destination -Force -File -Recurse -ErrorAction SilentlyContinue |
            Where-Object { $_.FullName -notmatch '[\\/]\.git[\\/]' } |
            ForEach-Object { $_.FullName.Substring($Destination.Length + 1) }
    )
}

function Write-OriginalSummary {
    param([Parameter(Mandatory = $true)]$Record, [Parameter(Mandatory = $true)][string]$SummaryRoot)
    New-Item -ItemType Directory -Force -Path $SummaryRoot | Out-Null
    $summary = $Record.original_summary
    @"
# $($Record.name) - UltraTech Original Study Profile

Study status: $($Record.study_status)
Evidence grade: $($Record.evidence_grade)
Study lens: $($Record.study_lens)

This is an original UltraTech analysis profile. It records no third-party
recipe text, values, identifiers, assets, localization, or scripts.

## progression_pattern
$($summary.progression_pattern)

## recipe_pattern
$($summary.recipe_pattern)

## ux_pattern
$($summary.ux_pattern)

## failure_pattern
$($summary.failure_pattern)

## adopted_rule
$($summary.adopted_rule)

## rejected_rule
$($summary.rejected_rule)
"@ | Set-Content -LiteralPath (Join-Path $SummaryRoot "$($Record.id).md") -Encoding utf8
}

New-Item -ItemType Directory -Force -Path $StudyRoot | Out-Null
$samples = @(Get-UltraTechModpackStudyCatalog)
$records = @()
$summaryRoot = Assert-ChildPath -Candidate (Join-Path $StudyRoot "summaries") -Root $StudyRoot

foreach ($sample in $samples) {
    $record = [ordered]@{}
    foreach ($property in $sample.PSObject.Properties) {
        $record[$property.Name] = $property.Value
    }
    $record.collected_at_utc = (Get-Date).ToUniversalTime().ToString("o")
    $record.extracted_paths = @()
    $record.sanitized = [ordered]@{ directories = 0; files = 0 }

    if ($FetchPublicSources -and $sample.collection_mode -eq "github_sparse") {
        $destination = Assert-ChildPath -Candidate (Join-Path $StudyRoot $sample.id) -Root $StudyRoot
        $markerPath = Join-Path $destination ".ultratech-study-collected.json"
        $needsFetch = -not (Test-Path -LiteralPath (Join-Path $destination ".git"))
        if ($needsFetch) {
            & git clone --depth 1 --filter=blob:none --no-checkout $sample.source $destination 2>&1 | Out-Null
            if ($LASTEXITCODE -ne 0) {
                $record.collection_status = "sparse_fetch_failed"
            }
        }
        if ((Test-Path -LiteralPath $markerPath) -and $record.collection_status -ne "sparse_fetch_failed") {
            $marker = Get-Content -LiteralPath $markerPath -Raw | ConvertFrom-Json
            $record.source_revision = [string]$marker.source_revision
            $record.extracted_paths = Get-StudyFiles -Destination $destination
            $record.collection_status = "sparse_metadata_collected"
        } elseif ((Test-Path -LiteralPath (Join-Path $destination ".git")) -and $record.collection_status -ne "sparse_fetch_failed") {
            Push-Location $destination
            try {
                & git sparse-checkout init --no-cone 2>&1 | Out-Null
                & git sparse-checkout set --no-cone "/README*" "/CHANGELOG*" "/docs/**" "/config/**" "/configs/**" "/defaultconfigs/**" "/kubejs/**" "/scripts/**" "/overrides/**" "/quests/**" "/packmode/**" "/manifest.json" 2>&1 | Out-Null
                & git checkout 2>&1 | Out-Null
            } finally {
                Pop-Location
            }
            $record.sanitized = Remove-ProhibitedArtifacts -Destination $destination -Root $StudyRoot
            $record.extracted_paths = Get-StudyFiles -Destination $destination
            $record.source_revision = (& git -C $destination rev-parse HEAD).Trim()
            [pscustomobject][ordered]@{
                source = $sample.source
                source_revision = $record.source_revision
                collected_at_utc = (Get-Date).ToUniversalTime().ToString("o")
            } | ConvertTo-Json | Set-Content -LiteralPath $markerPath -Encoding utf8
            $record.collection_status = "sparse_metadata_collected"
        }
    } elseif (-not $record.Contains("collection_status")) {
        $record.collection_status = "public_metadata_profiled"
    }

    $recordObject = [pscustomobject]$record
    $records += $recordObject
    Write-OriginalSummary -Record $recordObject -SummaryRoot $summaryRoot
}

[pscustomobject][ordered]@{
    schema_version = 2
    generated_at_utc = (Get-Date).ToUniversalTime().ToString("o")
    study_root = [IO.Path]::GetFullPath($StudyRoot)
    policy = "External study artifacts only. Never copy third-party recipes, task text, assets, localization, jars, or scripts into UltraTech."
    samples = $records
} | ConvertTo-Json -Depth 9 | Set-Content -LiteralPath (Join-Path $StudyRoot "sample_registry.json") -Encoding utf8

Write-Host "External study registry written: $(Join-Path $StudyRoot 'sample_registry.json')"
Write-Host "Generated $($records.Count) original profiles under $summaryRoot."
