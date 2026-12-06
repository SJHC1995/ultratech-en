param(
    [string]$StudyRoot = "$env:USERPROFILE\.codex\modpack-study",
    [string]$ImportDirectory = "",
    [int]$MinimumFreeGiB = 50,
    [switch]$FailOnUnresolved
)

$ErrorActionPreference = "Stop"
. (Join-Path $PSScriptRoot "modpack-study-catalog.ps1")
Add-Type -AssemblyName System.IO.Compression.FileSystem

function Assert-ChildPath {
    param([Parameter(Mandatory = $true)][string]$Candidate, [Parameter(Mandatory = $true)][string]$Root)
    $resolvedCandidate = [IO.Path]::GetFullPath($Candidate)
    $resolvedRoot = [IO.Path]::GetFullPath($Root)
    if (-not $resolvedCandidate.StartsWith($resolvedRoot, [StringComparison]::OrdinalIgnoreCase)) {
        throw "Refusing to access a path outside the external study root: $resolvedCandidate"
    }
    return $resolvedCandidate
}

function Get-ImportedArchive {
    param([Parameter(Mandatory = $true)]$Sample, [string]$SourceDirectory)
    if ([string]::IsNullOrWhiteSpace($SourceDirectory) -or -not (Test-Path -LiteralPath $SourceDirectory)) {
        return $null
    }
    $candidate = Get-ChildItem -LiteralPath $SourceDirectory -File -ErrorAction SilentlyContinue |
        Where-Object { $_.BaseName -eq $Sample.id -and $_.Extension -in @(".zip", ".mrpack") } |
        Select-Object -First 1
    return $candidate
}

function Get-ArchiveAnalysis {
    param([Parameter(Mandatory = $true)][string]$Path)
    $archive = [IO.Compression.ZipFile]::OpenRead($Path)
    try {
        $entries = @($archive.Entries)
        $extensions = $entries | Where-Object { -not [string]::IsNullOrWhiteSpace($_.Name) } |
            Group-Object { [IO.Path]::GetExtension($_.Name).ToLowerInvariant() } |
            Sort-Object Count -Descending | Select-Object -First 20 |
            ForEach-Object { [ordered]@{ extension = if ([string]::IsNullOrWhiteSpace($_.Name)) { "[none]" } else { $_.Name }; count = $_.Count } }
        $entryNames = @($entries | ForEach-Object FullName)
        $manifest = $entries | Where-Object { $_.FullName -eq "modrinth.index.json" } | Select-Object -First 1
        $modrinthIndex = $null
        if ($null -ne $manifest) {
            $reader = [IO.StreamReader]::new($manifest.Open())
            try {
                $modrinthIndex = $reader.ReadToEnd() | ConvertFrom-Json
            } finally {
                $reader.Dispose()
            }
        }
        return [ordered]@{
            entry_count = $entries.Count
            compressed_bytes = [int64](($entries | Measure-Object -Property CompressedLength -Sum).Sum)
            uncompressed_bytes = [int64](($entries | Measure-Object -Property Length -Sum).Sum)
            extension_counts = @($extensions)
            contains_mod_jars = @($entryNames | Where-Object { $_ -match '(?i)\.jar$' }).Count -gt 0
            contains_assets = @($entryNames | Where-Object { $_ -match '(?i)(^|/)(assets|textures|models|sounds|lang)(/|$)' }).Count -gt 0
            metadata_entries = @($entryNames | Where-Object { $_ -match '(?i)(^|/)(config|configs|defaultconfigs|kubejs|scripts|quests|ftbquests|docs|overrides)(/|$)' -or $_ -match '(?i)(^|/)(manifest|modrinth\.index|pack)\.json$' }).Count
            modrinth_file_count = if ($null -ne $modrinthIndex) { @($modrinthIndex.files).Count } else { 0 }
            modrinth_dependencies = if ($null -ne $modrinthIndex) { $modrinthIndex.dependencies } else { $null }
        }
    } finally {
        $archive.Dispose()
    }
}

function Save-ArchiveRecord {
    param(
        [Parameter(Mandatory = $true)]$Sample,
        [Parameter(Mandatory = $true)][string]$Path,
        [Parameter(Mandatory = $true)][string]$Kind,
        [Parameter(Mandatory = $true)][string]$Status,
        $ReleaseMetadata = $null
    )
    $item = Get-Item -LiteralPath $Path
    [pscustomobject][ordered]@{
        id = $Sample.id
        name = $Sample.name
        category = $Sample.category
        source = $Sample.source
        kind = $Kind
        status = $Status
        archive = $item.FullName
        bytes = $item.Length
        sha256 = (Get-FileHash -LiteralPath $item.FullName -Algorithm SHA256).Hash.ToLowerInvariant()
        collected_at_utc = (Get-Date).ToUniversalTime().ToString("o")
        retention = "User-authorized external study archive only. Never commit, publish, redistribute, extract into UltraTech, or copy third-party content into the project."
        analysis_policy = "Read archive structure and original aggregate metadata only. Do not reproduce third-party recipes, scripts, task text, assets, localization, IDs, or numeric values."
        release = $ReleaseMetadata
        analysis = Get-ArchiveAnalysis -Path $item.FullName
    }
}

$drive = Get-PSDrive -Name ([IO.Path]::GetPathRoot([IO.Path]::GetFullPath($StudyRoot)).TrimEnd('\', ':')) -ErrorAction Stop
if (($drive.Free / 1GB) -lt $MinimumFreeGiB) {
    throw "Only $([math]::Round($drive.Free / 1GB, 2)) GiB is free; at least $MinimumFreeGiB GiB is required before collecting full archives."
}

New-Item -ItemType Directory -Force -Path $StudyRoot | Out-Null
$archiveRoot = Assert-ChildPath -Candidate (Join-Path $StudyRoot "full-pack-archives") -Root $StudyRoot
$analysisRoot = Assert-ChildPath -Candidate (Join-Path $StudyRoot "full-pack-analysis") -Root $StudyRoot
New-Item -ItemType Directory -Force -Path $archiveRoot, $analysisRoot | Out-Null

$records = @()
$unresolved = @()
foreach ($sample in @(Get-UltraTechModpackStudyCatalog)) {
    $imported = Get-ImportedArchive -Sample $sample -SourceDirectory $ImportDirectory
    if ($null -ne $imported) {
        $destination = Assert-ChildPath -Candidate (Join-Path $archiveRoot "$($sample.id)$($imported.Extension.ToLowerInvariant())") -Root $StudyRoot
        Copy-Item -LiteralPath $imported.FullName -Destination $destination -Force
        $record = Save-ArchiveRecord -Sample $sample -Path $destination -Kind "official_user_import" -Status "archive_collected"
    } else {
        $sourceHost = ([uri]$sample.source).Host.ToLowerInvariant()
        if ($sourceHost -eq "modrinth.com") {
            $slug = ([uri]$sample.source).AbsolutePath.Trim('/').Split('/')[1]
            $versions = @(Invoke-RestMethod -Uri "https://api.modrinth.com/v2/project/$slug/version" -Headers @{ "User-Agent" = "UltraTech-Modpack-Study/1.0" } -TimeoutSec 60 | ForEach-Object { $_ })
            $release = $versions | Where-Object { $_.version_type -eq "release" } | Sort-Object -Property date_published -Descending | Select-Object -First 1
            if ($null -eq $release) {
                $release = $versions | Sort-Object -Property date_published -Descending | Select-Object -First 1
            }
            if ($null -eq $release) {
                $unresolved += [pscustomobject]@{ id = $sample.id; reason = "Modrinth returned no published versions." }
                continue
            }
            $file = @($release.files | Where-Object primary)[0]
            if ($null -eq $file) {
                $file = @($release.files)[0]
            }
            if ($null -eq $file -or $file.filename -notmatch '(?i)\.(mrpack|zip)$') {
                $unresolved += [pscustomobject]@{ id = $sample.id; reason = "Modrinth does not expose a downloadable .mrpack or .zip release." }
                continue
            }
            $extension = [IO.Path]::GetExtension($file.filename).ToLowerInvariant()
            $destination = Assert-ChildPath -Candidate (Join-Path $archiveRoot "$($sample.id)$extension") -Root $StudyRoot
            if (-not (Test-Path -LiteralPath $destination)) {
                Invoke-WebRequest -Uri $file.url -OutFile $destination -Headers @{ "User-Agent" = "UltraTech-Modpack-Study/1.0" } -TimeoutSec 300
            }
            $record = Save-ArchiveRecord -Sample $sample -Path $destination -Kind "modrinth_distribution_archive" -Status "archive_collected" -ReleaseMetadata ([ordered]@{
                version_name = $release.name
                version_number = $release.version_number
                published_at = $release.date_published
                game_versions = @($release.game_versions)
                primary_file = $file.filename
                upstream_sha1 = $file.hashes.sha1
            })
        } elseif ($sourceHost -eq "github.com") {
            $sourceClone = Join-Path $StudyRoot $sample.id
            $destination = Assert-ChildPath -Candidate (Join-Path $archiveRoot "$($sample.id).zip") -Root $StudyRoot
            if (-not (Test-Path -LiteralPath (Join-Path $sourceClone ".git"))) {
                $unresolved += [pscustomobject]@{ id = $sample.id; reason = "Public source clone is absent; run collect-modpack-samples.ps1 -FetchPublicSources first." }
                continue
            }
            if (-not (Test-Path -LiteralPath $destination)) {
                & git -C $sourceClone archive --format=zip --output=$destination HEAD
                if ($LASTEXITCODE -ne 0) {
                    throw "git archive failed for $($sample.id)."
                }
            }
            $record = Save-ArchiveRecord -Sample $sample -Path $destination -Kind "public_configuration_source_archive" -Status "source_archive_collected" -ReleaseMetadata ([ordered]@{
                source_revision = (& git -C $sourceClone rev-parse HEAD).Trim()
            })
        } elseif ($sourceHost -eq "www.mcmod.cn") {
            $unresolved += [pscustomobject]@{
                id = $sample.id
                reason = "MCMod is a discovery record. Resolve only a visible GitHub or Modrinth release link; do not use third-party cloud-disk or CurseForge links."
            }
            continue
        } else {
            throw "Unsupported source host for $($sample.id): $sourceHost"
        }
    }

    $records += $record
    $record | ConvertTo-Json -Depth 8 | Set-Content -LiteralPath (Join-Path $analysisRoot "$($sample.id).json") -Encoding utf8
}

[pscustomobject][ordered]@{
    schema_version = 1
    generated_at_utc = (Get-Date).ToUniversalTime().ToString("o")
    study_root = [IO.Path]::GetFullPath($StudyRoot)
    policy = "Full archives are external, user-authorized, non-release study inputs. Analysis is aggregate-only and never copied into UltraTech resources."
    collected = $records
    unresolved = $unresolved
} | ConvertTo-Json -Depth 10 | Set-Content -LiteralPath (Join-Path $StudyRoot "full_archive_registry.json") -Encoding utf8

Write-Host "Collected $($records.Count) external archives under $archiveRoot."
Write-Host "Wrote $($records.Count) aggregate archive analyses under $analysisRoot."
Write-Host "Unresolved official exports: $($unresolved.Count)."
if ($FailOnUnresolved -and $unresolved.Count -gt 0) {
    exit 1
}
