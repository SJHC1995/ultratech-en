param(
    [string]$Root = (Resolve-Path (Join-Path $PSScriptRoot "..")),
    [string]$RequiredJavaHome = "C:\Java17"
)

$ErrorActionPreference = "Stop"
$errors = [System.Collections.Generic.List[string]]::new()

if (-not (Test-Path -LiteralPath (Join-Path $RequiredJavaHome "bin\java.exe"))) {
    $errors.Add("Required JDK executable was not found: $RequiredJavaHome\bin\java.exe")
}
if ($env:JAVA_HOME -ne $RequiredJavaHome) {
    $errors.Add("JAVA_HOME must be $RequiredJavaHome, found '$env:JAVA_HOME'.")
}

& (Join-Path $env:USERPROFILE ".codex\skills\ultratech-forge-1-20-1\scripts\check-forge-env.ps1") -ProjectRoot $Root
if ($LASTEXITCODE -ne 0) {
    $errors.Add("Forge environment verification failed.")
}

$sparse = @(git -C $Root sparse-checkout list 2>$null)
if ($LASTEXITCODE -ne 0 -or $sparse.Count -eq 0) {
    $errors.Add("Sparse checkout state could not be read.")
}

$requiredClientFontResources = @(
    "src/main/resources/assets/minecraft/font/default.json",
    "src/main/resources/assets/minecraft/font/uniform.json",
    "src/main/resources/assets/ultratech/font/ultratech_terminal_fallback.ttf"
)
foreach ($relativePath in $requiredClientFontResources) {
    if (-not (Test-Path -LiteralPath (Join-Path $Root $relativePath))) {
        $errors.Add("Required client font resource is not materialized: $relativePath. Add its sparse-checkout path before running the client.")
    }
}

$gitDirectory = (& git -C $Root rev-parse --absolute-git-dir).Trim()
if ([string]::IsNullOrWhiteSpace($gitDirectory)) {
    $errors.Add("Git directory could not be resolved.")
}
$excludePath = Join-Path $gitDirectory "info\exclude"
if (-not (Test-Path -LiteralPath $excludePath)) {
    $errors.Add("Missing local Git exclude file: $excludePath")
} else {
    $excludeContent = Get-Content -LiteralPath $excludePath -Raw
    foreach ($requiredPattern in @("/AGENTS.md", "/.codex/", "/runclient-*.stdout.log", "/runclient-*.stderr.log")) {
        if ($excludeContent -notmatch [regex]::Escape($requiredPattern)) {
            $errors.Add("Local Git excludes do not contain $requiredPattern.")
        }
    }
}

if ($errors.Count -gt 0) {
    $errors | ForEach-Object { Write-Host $_ -ForegroundColor Red }
    exit 1
}
Write-Host "UltraTech workstation verification passed: Java 17, Forge baseline, sparse checkout, and local-only clutter rules are ready." -ForegroundColor Green
