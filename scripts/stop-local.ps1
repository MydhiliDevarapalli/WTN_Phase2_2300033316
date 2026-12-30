$projectRoot = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$statePath = Join-Path $projectRoot 'logs\local\processes.json'
if (-not (Test-Path $statePath)) { Write-Host 'No local NEXORA process list was found.'; exit 0 }
$processes = @(Get-Content $statePath -Raw | ConvertFrom-Json)
foreach ($entry in $processes) {
    & taskkill.exe /PID ([int]$entry.Id) /T /F 2>$null | Out-Null
    Write-Host "Stopped $($entry.Name)."
}
Remove-Item -LiteralPath $statePath -Force
