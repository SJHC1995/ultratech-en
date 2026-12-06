param(
    [string]$Root = (Resolve-Path (Join-Path $PSScriptRoot "..")),
    [switch]$FailOnWarnings
)

$ErrorActionPreference = "Stop"

$reportPath = Join-Path $Root "src/generated/resources/data/ultratech/progression_audit/report.json"
if (-not (Test-Path $reportPath)) {
    Write-Host "Missing progression audit report: $reportPath" -ForegroundColor Red
    Write-Host "Run .\gradlew.bat runData before this validation."
    exit 1
}

$report = Get-Content -LiteralPath $reportPath -Raw | ConvertFrom-Json
$hardFailure = [bool]$report.hard_failure
$findings = @($report.findings)
$warningCount = @($findings | Where-Object { $_.severity -eq "warning" }).Count
$errorCount = @($findings | Where-Object { $_.severity -eq "error" }).Count

Write-Host "Progression audit: $($report.research_count) research entries, $($report.industrial_link_count) industrial links, $($report.milestone_count) milestones."
if ($null -ne $report.target_hours) {
    Write-Host "Target progression budget: $($report.target_hours) hours."
    if ([int]$report.target_hours -ne 700) {
        Write-Host "Progression audit failed because the target budget is not 700 hours." -ForegroundColor Red
        exit 1
    }
}
Write-Host "Findings: $errorCount error(s), $warningCount warning(s)."

foreach ($property in @($report.risk_counts.PSObject.Properties)) {
    Write-Host ("  {0}: {1}" -f $property.Name, $property.Value)
}

foreach ($finding in $findings) {
    $color = if ($finding.severity -eq "error") { "Red" } elseif ($finding.severity -eq "warning") { "Yellow" } else { "Gray" }
    Write-Host ("[{0}] {1} {2}: {3}" -f $finding.risk, $finding.severity, $finding.subject, $finding.message) -ForegroundColor $color
}

if ($hardFailure -or $errorCount -gt 0) {
    Write-Host "Progression audit failed because structural issues remain." -ForegroundColor Red
    exit 1
}

if ($FailOnWarnings -and $warningCount -gt 0) {
    Write-Host "Progression audit failed because -FailOnWarnings was specified." -ForegroundColor Yellow
    exit 1
}

Write-Host "Progression audit passed: no structural blockers." -ForegroundColor Green
