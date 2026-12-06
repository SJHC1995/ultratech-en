param(
    [string]$StudyRoot = "$env:USERPROFILE\.codex\modpack-study",
    [string]$LocalSampleRoot = ('C:\ultratech\personDrawModel\' + (-join ([char[]]@(0x539f,0x7406,0x56fe))) + '\' + (-join ([char[]]@(0x9ad8,0x7aef,0x79d1,0x6280,0x9b54,0x6539,0x6837,0x672c)))),
    [switch]$ArchiveLocalSamples,
    [switch]$ArchivePublicSources
)

$ErrorActionPreference = "Stop"

function Assert-ChildPath {
    param(
        [Parameter(Mandatory = $true)][string]$Candidate,
        [Parameter(Mandatory = $true)][string]$Root
    )

    $resolvedCandidate = [IO.Path]::GetFullPath($Candidate)
    $resolvedRoot = [IO.Path]::GetFullPath($Root)
    if (-not $resolvedCandidate.StartsWith($resolvedRoot, [StringComparison]::OrdinalIgnoreCase)) {
        throw "Refusing to write outside the external study root: $resolvedCandidate"
    }
    return $resolvedCandidate
}

function Get-ArchiveInspection {
    param([Parameter(Mandatory = $true)][string]$Path)

    Add-Type -AssemblyName System.IO.Compression.FileSystem
    $archive = [IO.Compression.ZipFile]::OpenRead($Path)
    try {
        $entries = @($archive.Entries)
        $metadataEntries = @(
            $entries | Where-Object {
                $_.FullName -match '(?i)(^|/)(config|configs|defaultconfigs|kubejs|scripts|quests|ftbquests|docs)(/|$)' -or
                $_.Name -match '(?i)^(readme|changelog|manifest|license).*\.(md|txt|json)$'
            }
        )
        return [ordered]@{
            entry_count = $entries.Count
            metadata_entry_count = $metadataEntries.Count
            contains_mod_jars = @($entries | Where-Object { $_.Name -match '(?i)\.jar$' }).Count -gt 0
            contains_assets = @($entries | Where-Object { $_.FullName -match '(?i)(^|/)(assets|textures|models|sounds|lang)(/|$)' }).Count -gt 0
        }
    } finally {
        $archive.Dispose()
    }
}

function Add-ArchiveRecord {
    param(
        [Parameter(Mandatory = $true)][AllowEmptyCollection()][System.Collections.Generic.List[object]]$Records,
        [Parameter(Mandatory = $true)][string]$Id,
        [Parameter(Mandatory = $true)][string]$Kind,
        [Parameter(Mandatory = $true)][string]$ArchivePath,
        [Parameter(Mandatory = $true)][string]$Source,
        [Parameter(Mandatory = $true)][string]$LicenseStatus
    )

    $file = Get-Item -LiteralPath $ArchivePath
    $hash = (Get-FileHash -LiteralPath $file.FullName -Algorithm SHA256).Hash.ToLowerInvariant()
    $existing = $Records | Where-Object { $_.id -eq $Id } | Select-Object -First 1
    if ($null -ne $existing) {
        $Records.Remove($existing)
    }

    $Records.Add([pscustomobject][ordered]@{
        id = $Id
        kind = $Kind
        source = $Source
        archive = $file.FullName
        sha256 = $hash
        bytes = $file.Length
        collected_at_utc = (Get-Date).ToUniversalTime().ToString("o")
        license_status = $LicenseStatus
        retention = "External study archive only. Never copy its contents to the UltraTech repository, generated resources, or release jar."
        extraction_policy = "Inspect only config, script, quest, documentation, changelog, and manifest metadata. Do not extract or reuse jars, textures, models, sounds, localization, task prose, or recipe values."
        inspection = Get-ArchiveInspection -Path $file.FullName
    })
}

New-Item -ItemType Directory -Force -Path $StudyRoot | Out-Null
$archiveRoot = Assert-ChildPath -Candidate (Join-Path $StudyRoot "archives") -Root $StudyRoot
New-Item -ItemType Directory -Force -Path $archiveRoot | Out-Null
$registryPath = Join-Path $StudyRoot "archive_registry.json"
$records = [System.Collections.Generic.List[object]]::new()
if (Test-Path -LiteralPath $registryPath) {
    $existing = Get-Content -Raw -LiteralPath $registryPath | ConvertFrom-Json
    foreach ($record in @($existing.archives)) {
        $records.Add($record)
    }
}

if ($ArchiveLocalSamples) {
    if (-not (Test-Path -LiteralPath $LocalSampleRoot)) {
        throw "The local high-tech sample folder was not found: $LocalSampleRoot"
    }
    $localArchiveRoot = Assert-ChildPath -Candidate (Join-Path $archiveRoot "local-high-tech") -Root $StudyRoot
    New-Item -ItemType Directory -Force -Path $localArchiveRoot | Out-Null

    $localSamples = @(
        [ordered]@{ id = "local_endtech_1_3_4"; file = "ENDTECH End of project v1.3.4 1.19 Fit to Version.zip" },
        [ordered]@{ id = "local_npe_private_collection_3_6_2"; file = "NPE collection of personal additions v3.6.2.zip" },
        [ordered]@{ id = "local_npe_private_questline_1_1_1"; file = "NPE Private Task Line 1.1.1(Fit 3.6.2).zip" },
        [ordered]@{ id = "local_end_creation_collection_1_0"; file = "<The ultimate creation>collection v1.0.zip" },
        [ordered]@{ id = "local_primitive_technology_2_2"; file = "Native technology v2.2.zip" }
    )

    foreach ($sample in $localSamples) {
        $source = Join-Path $LocalSampleRoot $sample.file
        if (-not (Test-Path -LiteralPath $source)) {
            Write-Warning "Skipped missing local sample: $source"
            continue
        }
        $destination = Assert-ChildPath -Candidate (Join-Path $localArchiveRoot "$($sample.id).zip") -Root $StudyRoot
        Copy-Item -LiteralPath $source -Destination $destination -Force
        Add-ArchiveRecord -Records $records -Id $sample.id -Kind "local_user_supplied_modpack" -ArchivePath $destination -Source $source -LicenseStatus "User-supplied local sample; source license and redistribution status are not asserted."
    }
}

if ($ArchivePublicSources) {
    $publicArchiveRoot = Assert-ChildPath -Candidate (Join-Path $archiveRoot "public-source") -Root $StudyRoot
    New-Item -ItemType Directory -Force -Path $publicArchiveRoot | Out-Null
    $publicSources = @(
        [ordered]@{ id = "public_gtnh"; repository = "GTNewHorizons/GT-New-Horizons-Modpack"; branch = "master" },
        [ordered]@{ id = "public_nomifactory_ceu"; repository = "Nomifactory/Nomifactory"; branch = "master" },
        [ordered]@{ id = "public_monifactory"; repository = "ThePansmith/Monifactory"; branch = "main" },
        [ordered]@{ id = "public_gtcp_modern"; repository = "GregTechCEu/GregTech-Modern-Community-Pack"; branch = "main" },
        [ordered]@{ id = "public_star_technology"; repository = "StarT-Dev-Team/Star-Technology"; branch = "main" },
        [ordered]@{ id = "public_terrafirmagreg_modern"; repository = "TerraFirmaGreg-Team/Modpack-Modern"; branch = "main" },
        [ordered]@{ id = "public_sky_of_grind"; repository = "MaGeBZz/Sky-Of-Grind"; branch = "main" },
        [ordered]@{ id = "public_divine_journey_2"; repository = "Divine-Journey-2/Divine-Journey-2"; branch = "master" },
        [ordered]@{ id = "public_enigmatica_2_expert"; repository = "EnigmaticaModpacks/Enigmatica2Expert"; branch = "master" },
        [ordered]@{ id = "public_create_arcane_engineering"; repository = "CoolerGangster/Create-Arcane-Engineering"; branch = "dev" },
        [ordered]@{ id = "public_feed_the_factory"; repository = "vinni57/feed-the-factory"; branch = "master" },
        [ordered]@{ id = "public_statech_industry"; repository = "TheStaticVoid/StaTech-Industry"; branch = "main" },
        [ordered]@{ id = "public_create_advanced_industries"; repository = "omgimanerd/create-advanced-industries"; branch = "master" },
        [ordered]@{ id = "public_elerion_blood_n_steel"; repository = "DenisMasterHerobrine/ElerionBloodNSteel"; branch = "master" },
        [ordered]@{ id = "public_enigmatica_9"; repository = "EnigmaticaModpacks/Enigmatica9"; branch = "master" }
    )

    foreach ($sample in $publicSources) {
        $destination = Assert-ChildPath -Candidate (Join-Path $publicArchiveRoot "$($sample.id).zip") -Root $StudyRoot
        $uri = "https://github.com/$($sample.repository)/archive/refs/heads/$($sample.branch).zip"
        try {
            Invoke-WebRequest -Uri $uri -OutFile $destination -UseBasicParsing
            Add-ArchiveRecord -Records $records -Id $sample.id -Kind "public_repository_source" -ArchivePath $destination -Source $uri -LicenseStatus "Public repository archive; consult its license before any redistribution. Retained only for private external study."
        } catch {
            Write-Warning "Failed to archive $($sample.repository): $($_.Exception.Message)"
            if (Test-Path -LiteralPath $destination) {
                Remove-Item -LiteralPath $destination -Force
            }
        }
    }
}

[pscustomobject][ordered]@{
    schema_version = 1
    generated_at_utc = (Get-Date).ToUniversalTime().ToString("o")
    study_root = $StudyRoot
    archives = @($records | Sort-Object id)
} | ConvertTo-Json -Depth 8 | Set-Content -LiteralPath $registryPath -Encoding utf8

Write-Host "External archive registry written: $registryPath"
Write-Host "All sample archives remain outside C:\ultratech and are never release inputs."
