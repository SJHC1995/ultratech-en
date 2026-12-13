# Opt-in model baking inside Forge DataGen, without a game client or window.
param()
$ErrorActionPreference = 'Stop'
$root = [System.IO.Path]::GetFullPath((Join-Path $PSScriptRoot '..'))
$nativeDir = [System.IO.Path]::GetFullPath((Join-Path $root 'tmp/conduit-visual-batch/natives'))
if (-not $nativeDir.StartsWith($root + [System.IO.Path]::DirectorySeparatorChar, [StringComparison]::OrdinalIgnoreCase)) {
    throw 'Native extraction path escaped the project.'
}
$javaVersion = (& java -version 2>&1 | Out-String)
if ($javaVersion -notmatch 'version "17\.') { throw 'Use Java 17 before running the conduit model audit.' }
$gradleHome = if ($env:GRADLE_USER_HOME) { $env:GRADLE_USER_HOME } else { Join-Path $env:USERPROFILE '.gradle' }
# Minecraft 1.20.1 uses the already-cached LWJGL 3.3.1 core native, not a new dependency.
$cached = Join-Path $gradleHome 'caches/modules-2/files-2.1/org.lwjgl/lwjgl/3.3.1'
$jar = Get-ChildItem -LiteralPath $cached -Recurse -File -Filter 'lwjgl-3.3.1-natives-windows.jar' | Select-Object -First 1
if (-not $jar) { throw 'Cached Minecraft 1.20.1 LWJGL core native is missing; no download was attempted.' }
New-Item -ItemType Directory -Path $nativeDir -Force | Out-Null
$zip = [System.IO.Compression.ZipFile]::OpenRead($jar.FullName)
try {
    $entry = $zip.Entries | Where-Object { $_.Name -eq 'lwjgl.dll' } | Select-Object -First 1
    if (-not $entry) { throw 'The cached native jar has no lwjgl.dll.' }
    $inputStream = $entry.Open()
    try {
        $outputStream = [System.IO.File]::Create((Join-Path $nativeDir 'lwjgl.dll'))
        try { $inputStream.CopyTo($outputStream) } finally { $outputStream.Dispose() }
    } finally { $inputStream.Dispose() }
} finally { $zip.Dispose() }
$oldOptions = $env:JAVA_TOOL_OPTIONS
Push-Location $root
try {
    $env:JAVA_TOOL_OPTIONS = "$oldOptions -Dultratech.conduitModelAudit=true `"-Dorg.lwjgl.librarypath=$nativeDir`""
    & .\gradlew.bat runData --offline --daemon --console=plain -x downloadAssets '-Dultratech.textureSmokeClient=true' '-Dnet.minecraftforge.gradle.check.certs=false' | Tee-Object -Variable auditOutput
    $code = $LASTEXITCODE
    if ($code -eq 0 -and -not ($auditOutput -match 'CONDUIT_MODEL_AUDIT_PASS cases=385 ')) {
        throw 'DataGen exited successfully but the requested model audit did not report all 385 cases.'
    }
} finally {
    $env:JAVA_TOOL_OPTIONS = $oldOptions
    Pop-Location
}
exit $code
