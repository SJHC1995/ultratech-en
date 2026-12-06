<#
.SYNOPSIS
Collects a resumable external-only sample set of public Modrinth modpack archives.

.DESCRIPTION
This collector only uses the official Modrinth API and CDN. It never follows
cloud-disk, CurseForge, mirror, or gated download links. Downloaded third-party
archives remain in C:\Sample and aggregate-only metadata remains outside the Git
repository under the Codex study root.
#>
[CmdletBinding()]
param(
    [string]$SampleDirectory = ("C:\" + [char]0x6837 + [char]0x672c),
    [string]$StudyRoot = "$env:USERPROFILE\.codex\modpack-study",
    [int]$TargetCount = 256,
    [ValidateRange(1, 100)]
    [int]$BatchSize = 25,
    [ValidateRange(1, 500)]
    [int]$MinimumFreeGiB = 20,
    [ValidateRange(16, 1024)]
    [int]$MaximumArchiveMiB = 128
)

$ErrorActionPreference = "Stop"
Add-Type -AssemblyName System.IO.Compression.FileSystem

$registryPath = Join-Path $StudyRoot "public-256-archive-registry.json"
$candidateCachePath = Join-Path $StudyRoot "public-256-modrinth-candidates-cache.json"
$partialDirectory = Join-Path $SampleDirectory "_partial"
$invalidDirectory = Join-Path $SampleDirectory "_invalid"
$headers = @{ "User-Agent" = "UltraTech-Modpack-Study/1.0 (public metadata research)" }

function Get-SafeFileStem {
    param([Parameter(Mandatory = $true)][string]$Value)

    $stem = $Value.ToLowerInvariant() -replace "[^a-z0-9]+", "_"
    $stem = $stem.Trim("_")
    if ([string]::IsNullOrWhiteSpace($stem)) {
        return "modpack"
    }
    return $stem.Substring(0, [Math]::Min($stem.Length, 72))
}

function Get-NormalizedStem {
    param([Parameter(Mandatory = $true)][string]$Value)
    return (($Value -replace "[^A-Za-z0-9]", "").ToLowerInvariant())
}

function Test-ModpackArchive {
    param([Parameter(Mandatory = $true)][string]$Path)

    try {
        $archive = [IO.Compression.ZipFile]::OpenRead($Path)
        try {
            $entries = @($archive.Entries)
            if ($entries.Count -eq 0) {
                return [pscustomobject]@{ valid = $false; entry_count = 0; reason = "Archive has no entries." }
            }

            $isMrpack = [IO.Path]::GetExtension($Path).Equals(".mrpack", [StringComparison]::OrdinalIgnoreCase)
            $hasModrinthIndex = @($entries | Where-Object { $_.FullName -eq "modrinth.index.json" }).Count -eq 1
            if ($isMrpack -and -not $hasModrinthIndex) {
                return [pscustomobject]@{ valid = $false; entry_count = $entries.Count; reason = "MRPACK is missing modrinth.index.json." }
            }

            return [pscustomobject]@{
                valid = $true
                entry_count = $entries.Count
                reason = ""
                contains_modrinth_index = $hasModrinthIndex
            }
        } finally {
            $archive.Dispose()
        }
    } catch {
        return [pscustomobject]@{ valid = $false; entry_count = 0; reason = $_.Exception.Message }
    }
}

function Get-Registry {
    if (-not (Test-Path -LiteralPath $registryPath)) {
        return [pscustomobject]@{
            schema_version = 1
            policy = "External public study inputs only. Only Modrinth API/CDN archives are downloaded. Never commit, redistribute, extract into UltraTech, or copy third-party recipes, scripts, task text, assets, localization, IDs, or numeric values."
            records = @()
            failures = @()
        }
    }

    $registry = Get-Content -LiteralPath $registryPath -Raw | ConvertFrom-Json
    if ($null -eq $registry.records) {
        $registry | Add-Member -NotePropertyName records -NotePropertyValue @()
    }
    if ($null -eq $registry.failures) {
        $registry | Add-Member -NotePropertyName failures -NotePropertyValue @()
    }
    return $registry
}

function Save-Registry {
    param([Parameter(Mandatory = $true)]$Registry)

    $Registry | Add-Member -Force -NotePropertyName generated_at_utc -NotePropertyValue (Get-Date).ToUniversalTime().ToString("o")
    $Registry | ConvertTo-Json -Depth 10 | Set-Content -LiteralPath $registryPath -Encoding utf8
}

function Get-RelevanceScore {
    param([Parameter(Mandatory = $true)]$Hit)

    $text = "$($Hit.title) $($Hit.slug) $($Hit.description) $([string]::Join(' ', @($Hit.categories)))".ToLowerInvariant()
    $positiveWeights = [ordered]@{
        "gregtech" = 100
        "expert" = 70
        "hardcore" = 45
        "industrial" = 35
        "automation" = 32
        "factory" = 30
        "engineering" = 30
        "technology" = 28
        "tech" = 20
        "mekanism" = 20
        "immersive" = 20
        "pneumatic" = 20
        "applied energistics" = 20
        "ae2" = 18
        "logistics" = 18
        "processing" = 18
        "production" = 18
        "seablock" = 25
        "skyfactory" = 18
        "thermal" = 12
        "refined storage" = 12
        "computercraft" = 12
        "nuclear" = 25
        "chemical" = 25
        "science" = 20
        "space" = 20
        "progression" = 20
        "machine" = 18
        "mechanical" = 15
        "energy" = 15
        "create" = 14
        "magic" = 14
        "arcane" = 12
        "alchemy" = 12
        "skyblock" = 10
    }
    $negativeWeights = [ordered]@{
        "optimization" = 100
        "performance" = 90
        "client" = 70
        "shader" = 70
        "resource pack" = 80
        "cobblemon" = 100
        "pixelmon" = 100
        "pokemon" = 100
        "kitchen sink" = 45
        "vanilla" = 50
        "pvp" = 60
        "horror" = 50
        "zombie" = 50
        "rpg" = 35
        "adventure only" = 80
        "survival only" = 65
        "lite" = 25
        "lightweight" = 30
    }

    $score = 0
    foreach ($word in $positiveWeights.Keys) {
        if ($text -match [regex]::Escape($word)) {
            $score += $positiveWeights[$word]
        }
    }
    foreach ($word in $negativeWeights.Keys) {
        if ($text -match [regex]::Escape($word)) {
            $score -= $negativeWeights[$word]
        }
    }
    if (@($Hit.categories | Where-Object { $_ -eq "challenging" }).Count -gt 0) { $score += 20 }
    if (@($Hit.categories | Where-Object { $_ -eq "technology" }).Count -gt 0) { $score += 20 }
    if (@($Hit.categories | Where-Object { $_ -eq "magic" }).Count -gt 0) { $score += 12 }
    if (@($Hit.categories | Where-Object { $_ -eq "quests" }).Count -gt 0) { $score += 8 }
    return $score
}

function Test-TechnologyMagicExpertScope {
    param([Parameter(Mandatory = $true)]$Candidate)

    $metadata = "$($Candidate.title) $($Candidate.slug) $($Candidate.description)".ToLowerInvariant()
    $requiredIntent = @(
        "gregtech", "expert", "industrial", "automation", "factory", "engineering",
        "nuclear", "chemical", "mekanism", "immersive", "pneumatic", "applied energistics",
        "ae2", "logistics", "processing", "production", "seablock", "skyfactory",
        "space", "science", "technology", "technological", "tech", "create",
        "mechanical", "machine", "energy", "magic", "arcane", "alchemy", "computercraft"
    )
    $disallowedIntent = @(
        "optimization", "performance", "client", "shader", "resource pack",
        "cobblemon", "pixelmon", "pokemon", "pvp", "horror", "zombie"
    )

    foreach ($term in $disallowedIntent) {
        if ($metadata -match [regex]::Escape($term)) {
            return $false
        }
    }
    foreach ($term in $requiredIntent) {
        if ($metadata -match [regex]::Escape($term)) {
            return $true
        }
    }
    return $false
}

function Get-ModrinthCandidates {
    if (Test-Path -LiteralPath $candidateCachePath) {
        try {
            $cached = Get-Content -LiteralPath $candidateCachePath -Raw | ConvertFrom-Json
            $cachedAt = [DateTime]::Parse($cached.generated_at_utc).ToUniversalTime()
            if ($cached.cache_schema_version -eq 2 -and
                ((Get-Date).ToUniversalTime() - $cachedAt).TotalHours -lt 12 -and
                @($cached.candidates).Count -gt 0) {
                Write-Host "Using cached public Modrinth candidate set from $($cached.generated_at_utc)."
                return @($cached.candidates)
            }
        } catch {
            Write-Warning "Ignoring unreadable candidate cache: $($_.Exception.Message)"
        }
    }

    $queries = @(
        "gregtech",
        "expert",
        "expert technology",
        "expert magic technology",
        "industrial automation",
        "factory automation",
        "technology progression",
        "technical progression",
        "space technology",
        "science engineering",
        "create automation",
        "create expert",
        "hardcore technology",
        "hardcore automation",
        "nuclear technology",
        "chemical engineering",
        "modern industrial",
        "industrial magic",
        "engineering progression",
        "expert skyblock",
        "technical skyblock",
        "automation magic",
        "factorio minecraft",
        "mekanism automation",
        "immersive engineering",
        "pneumaticcraft",
        "applied energistics automation",
        "industrial processing",
        "technology logistics",
        "factory production",
        "ore processing",
        "resource automation",
        "seablock technology",
        "skyfactory technology",
        "technical questing"
    )
    $searches = @()
    foreach ($query in $queries) {
        $searches += [pscustomobject]@{
            query = $query
            facets = '[["project_type:modpack"]]'
            offsets = @(0)
            minimum_score = 45
        }
    }
    $searches += @(
        [pscustomobject]@{
            query = ""
            facets = '[["project_type:modpack"],["categories:technology"]]'
            offsets = @(0, 100, 200, 300, 400, 500, 600, 700, 800, 900, 1000, 1100, 1200, 1300, 1400, 1500, 1600, 1700, 1800, 1900)
            minimum_score = 35
        },
        [pscustomobject]@{
            query = ""
            facets = '[["project_type:modpack"],["categories:technology"],["categories:challenging"]]'
            offsets = @(0, 100, 200, 300, 400, 500, 600, 700, 800, 900)
            minimum_score = 32
        },
        [pscustomobject]@{
            query = ""
            facets = '[["project_type:modpack"],["categories:technology"],["categories:magic"]]'
            offsets = @(0, 100, 200, 300, 400, 500, 600, 700, 800, 900)
            minimum_score = 32
        },
        [pscustomobject]@{
            query = ""
            facets = '[["project_type:modpack"],["categories:magic"],["categories:challenging"]]'
            offsets = @(0, 100, 200, 300, 400, 500, 600, 700, 800, 900)
            minimum_score = 34
        }
    )
    $unique = @{}

    foreach ($search in $searches) {
        $facets = [uri]::EscapeDataString($search.facets)
        foreach ($offset in $search.offsets) {
            $queryPart = ""
            if (-not [string]::IsNullOrWhiteSpace($search.query)) {
                $queryPart = "query=$([uri]::EscapeDataString($search.query))&"
            }
            $uri = "https://api.modrinth.com/v2/search?$queryPart" +
                "facets=$facets&limit=100&offset=$offset&index=relevance"
            try {
                $response = Invoke-RestMethod -Uri $uri -Headers $headers -TimeoutSec 60
            } catch {
                Write-Warning "Candidate query '$($search.query)' at offset $offset failed: $($_.Exception.Message)"
                continue
            }

            foreach ($hit in @($response.hits)) {
                if ([string]::IsNullOrWhiteSpace($hit.project_id) -or $unique.ContainsKey($hit.project_id)) {
                    continue
                }
                $score = Get-RelevanceScore -Hit $hit
                if ($score -lt $search.minimum_score -or -not (Test-TechnologyMagicExpertScope -Candidate $hit)) {
                    continue
                }
                $unique[$hit.project_id] = [pscustomobject]@{
                    project_id = $hit.project_id
                    slug = $hit.slug
                    title = $hit.title
                    description = $hit.description
                    categories = @($hit.categories)
                    downloads = [int64]$hit.downloads
                    date_modified = $hit.date_modified
                    relevance_score = $score
                }
            }
        }
    }

    $candidates = @($unique.Values | Sort-Object -Property @{ Expression = "relevance_score"; Descending = $true }, @{ Expression = "downloads"; Descending = $true }, slug)
    [pscustomobject]@{
        cache_schema_version = 2
        generated_at_utc = (Get-Date).ToUniversalTime().ToString("o")
        source = "https://api.modrinth.com/v2/search"
        policy = "Public Modrinth metadata cache only. It does not contain or reproduce third-party archive contents."
        candidates = $candidates
    } | ConvertTo-Json -Depth 7 | Set-Content -LiteralPath $candidateCachePath -Encoding utf8
    return $candidates
}

function Get-DownloadableRelease {
    param([Parameter(Mandatory = $true)][string]$ProjectId)

    $versions = @(Invoke-RestMethod -Uri "https://api.modrinth.com/v2/project/$ProjectId/version" -Headers $headers -TimeoutSec 60)
    $ordered = @($versions | Sort-Object -Property @{ Expression = "date_published"; Descending = $true })
    $releaseFirst = @($ordered | Where-Object { $_.version_type -eq "release" }) + @($ordered | Where-Object { $_.version_type -ne "release" })
    foreach ($version in $releaseFirst) {
        $files = @($version.files | Where-Object { $_.filename -match "(?i)\.(mrpack|zip)$" })
        $file = @($files | Where-Object { $_.primary }) | Select-Object -First 1
        if ($null -eq $file) {
            $file = $files | Select-Object -First 1
        }
        if ($null -ne $file) {
            return [pscustomobject]@{
                version_name = $version.name
                version_number = $version.version_number
                version_type = $version.version_type
                published_at = $version.date_published
                game_versions = @($version.game_versions)
                file_name = $file.filename
                url = $file.url
                sha1 = $file.hashes.sha1
                sha512 = $file.hashes.sha512
                bytes = [int64]$file.size
            }
        }
    }
    return $null
}

New-Item -ItemType Directory -Force -Path $SampleDirectory, $StudyRoot, $partialDirectory, $invalidDirectory | Out-Null
$drive = Get-PSDrive -Name "C"
if (($drive.Free / 1GB) -lt $MinimumFreeGiB) {
    throw "Only $([math]::Round($drive.Free / 1GB, 2)) GiB is free on C:. Required minimum is $MinimumFreeGiB GiB."
}

$registry = Get-Registry
$validFiles = @()
$existingStems = @{}
foreach ($file in @(Get-ChildItem -LiteralPath $SampleDirectory -File -ErrorAction SilentlyContinue | Where-Object { $_.Extension -in @(".zip", ".mrpack") })) {
    $integrity = Test-ModpackArchive -Path $file.FullName
    if ($integrity.valid) {
        $validFiles += $file
        $existingStems[(Get-NormalizedStem -Value $file.BaseName)] = $true
    } else {
        Write-Warning "Ignoring invalid existing archive '$($file.Name)': $($integrity.reason)"
    }
}

$alreadyRecordedProjectIds = @{}
foreach ($record in @($registry.records)) {
    if (-not [string]::IsNullOrWhiteSpace($record.project_id)) {
        $alreadyRecordedProjectIds[$record.project_id] = $true
    }
}
foreach ($failure in @($registry.failures)) {
    if (-not [string]::IsNullOrWhiteSpace($failure.project_id) -and
        $failure.reason -like "Archive exceeds configured maximum*") {
        $alreadyRecordedProjectIds[$failure.project_id] = $true
    }
}

$legacyCatalogPath = Join-Path $StudyRoot "sample_registry.json"
if (Test-Path -LiteralPath $legacyCatalogPath) {
    try {
        $legacyCatalog = (Get-Content -LiteralPath $legacyCatalogPath -Raw | ConvertFrom-Json).samples
        $legacySlugCache = @{}
        foreach ($file in $validFiles) {
            $legacyStem = Get-NormalizedStem -Value (($file.BaseName -split "--")[0])
            $legacySample = @($legacyCatalog | Where-Object {
                    (Get-NormalizedStem -Value $_.id) -eq $legacyStem -and
                    ([uri]$_.source).Host -eq "modrinth.com"
                }) | Select-Object -First 1
            if ($null -eq $legacySample) {
                continue
            }
            $slug = ([uri]$legacySample.source).AbsolutePath.Trim("/").Split("/")[1]
            if ([string]::IsNullOrWhiteSpace($slug) -or $legacySlugCache.ContainsKey($slug)) {
                continue
            }
            try {
                $legacyProject = Invoke-RestMethod -Uri "https://api.modrinth.com/v2/project/$slug" -Headers $headers -TimeoutSec 60
                $alreadyRecordedProjectIds[$legacyProject.id] = $true
                $legacySlugCache[$slug] = $true
            } catch {
                Write-Warning "Could not resolve legacy Modrinth sample '$slug': $($_.Exception.Message)"
            }
        }
    } catch {
        Write-Warning "Could not read legacy sample registry for duplicate prevention: $($_.Exception.Message)"
    }
}

Write-Host "Valid archives before this batch: $($validFiles.Count) / $TargetCount."
if ($validFiles.Count -ge $TargetCount) {
    Save-Registry -Registry $registry
    Write-Host "Target already met. No download performed."
    exit 0
}

$candidates = Get-ModrinthCandidates
Write-Host "Qualified public Modrinth candidates: $($candidates.Count)."

$completedThisBatch = 0
foreach ($candidate in $candidates) {
    if ($validFiles.Count -ge $TargetCount -or $completedThisBatch -ge $BatchSize) {
        break
    }
    if ($alreadyRecordedProjectIds.ContainsKey($candidate.project_id)) {
        continue
    }

    $safeStem = Get-SafeFileStem -Value $candidate.slug
    if ($existingStems.ContainsKey((Get-NormalizedStem -Value $safeStem))) {
        continue
    }

    try {
        $release = Get-DownloadableRelease -ProjectId $candidate.project_id
        if ($null -eq $release) {
            $registry.failures += [pscustomobject]@{
                project_id = $candidate.project_id
                slug = $candidate.slug
                at_utc = (Get-Date).ToUniversalTime().ToString("o")
                reason = "No public .mrpack or .zip release was exposed by Modrinth."
            }
            $alreadyRecordedProjectIds[$candidate.project_id] = $true
            Save-Registry -Registry $registry
            continue
        }
        if ($release.bytes -gt ($MaximumArchiveMiB * 1MB)) {
            $registry.failures += [pscustomobject]@{
                project_id = $candidate.project_id
                slug = $candidate.slug
                at_utc = (Get-Date).ToUniversalTime().ToString("o")
                reason = "Archive exceeds configured maximum of $MaximumArchiveMiB MiB ($($release.bytes) bytes)."
            }
            $alreadyRecordedProjectIds[$candidate.project_id] = $true
            Save-Registry -Registry $registry
            continue
        }

        $extension = [IO.Path]::GetExtension($release.file_name).ToLowerInvariant()
        $baseName = "$safeStem--$($candidate.project_id)"
        $destination = Join-Path $SampleDirectory "$baseName$extension"
        $partial = Join-Path $partialDirectory "$baseName.partial$extension"
        if (Test-Path -LiteralPath $destination) {
            $integrity = Test-ModpackArchive -Path $destination
            if ($integrity.valid) {
                $existingStems[(Get-NormalizedStem -Value $safeStem)] = $true
                continue
            }
        }

        Write-Host "[$($validFiles.Count + 1)/$TargetCount] $($candidate.title) ($($release.bytes) bytes)"
        Invoke-WebRequest -Uri $release.url -OutFile $partial -Headers $headers -TimeoutSec 600
        $integrity = Test-ModpackArchive -Path $partial
        if (-not $integrity.valid) {
            $invalidName = "$baseName--$(Get-Date -Format 'yyyyMMddHHmmss')$extension"
            Move-Item -LiteralPath $partial -Destination (Join-Path $invalidDirectory $invalidName) -Force
            $registry.failures += [pscustomobject]@{
                project_id = $candidate.project_id
                slug = $candidate.slug
                at_utc = (Get-Date).ToUniversalTime().ToString("o")
                reason = "Downloaded archive failed ZIP/MRPACK validation: $($integrity.reason)"
            }
            $alreadyRecordedProjectIds[$candidate.project_id] = $true
            Save-Registry -Registry $registry
            continue
        }

        Move-Item -LiteralPath $partial -Destination $destination -Force
        $hash = (Get-FileHash -LiteralPath $destination -Algorithm SHA256).Hash.ToLowerInvariant()
        $record = [pscustomobject][ordered]@{
            project_id = $candidate.project_id
            slug = $candidate.slug
            name = $candidate.title
            description = $candidate.description
            source = "https://modrinth.com/modpack/$($candidate.slug)"
            source_kind = "modrinth_public_distribution"
            selection = "large_technology_magic_overhaul_or_expert_metadata_filter"
            relevance_score = $candidate.relevance_score
            categories = @($candidate.categories)
            archive = $destination
            archive_kind = $extension.TrimStart(".")
            bytes = (Get-Item -LiteralPath $destination).Length
            sha256 = $hash
            collected_at_utc = (Get-Date).ToUniversalTime().ToString("o")
            release = $release
            aggregate_validation = [pscustomobject]@{
                valid = $integrity.valid
                entry_count = $integrity.entry_count
                contains_modrinth_index = $integrity.contains_modrinth_index
            }
            retention = "User-authorized external study archive only. Never commit, publish, redistribute, extract into UltraTech, or copy third-party content into the project."
        }
        $registry.records += $record
        $alreadyRecordedProjectIds[$candidate.project_id] = $true
        $existingStems[(Get-NormalizedStem -Value $safeStem)] = $true
        $validFiles += Get-Item -LiteralPath $destination
        $completedThisBatch++
        Save-Registry -Registry $registry
    } catch {
        if (Test-Path -LiteralPath $partial) {
            $invalidName = "$safeStem--$($candidate.project_id)--$(Get-Date -Format 'yyyyMMddHHmmss')$extension"
            Move-Item -LiteralPath $partial -Destination (Join-Path $invalidDirectory $invalidName) -Force
        }
        $registry.failures += [pscustomobject]@{
            project_id = $candidate.project_id
            slug = $candidate.slug
            at_utc = (Get-Date).ToUniversalTime().ToString("o")
            reason = $_.Exception.Message
        }
        $alreadyRecordedProjectIds[$candidate.project_id] = $true
        Save-Registry -Registry $registry
        Write-Warning "Skipped '$($candidate.slug)': $($_.Exception.Message)"
    }
}

$finalValid = @(
    Get-ChildItem -LiteralPath $SampleDirectory -File -ErrorAction SilentlyContinue |
        Where-Object { $_.Extension -in @(".zip", ".mrpack") } |
        Where-Object { (Test-ModpackArchive -Path $_.FullName).valid }
)

[pscustomobject][ordered]@{
    target_count = $TargetCount
    valid_archive_count = $finalValid.Count
    downloaded_this_batch = $completedThisBatch
    remaining = [Math]::Max(0, $TargetCount - $finalValid.Count)
    registered_modrinth_archives = @($registry.records).Count
    recorded_failures = @($registry.failures).Count
    sample_directory = $SampleDirectory
    registry_path = $registryPath
} | ConvertTo-Json -Depth 4
