# PayFlow: stop every service started by start-all.ps1, then stop (not remove) Docker infra.
# Data in Postgres/Redis/Kafka is kept. Usage:
#   powershell -ExecutionPolicy Bypass -File scripts\stop-all.ps1
#   powershell -ExecutionPolicy Bypass -File scripts\stop-all.ps1 -KeepDocker

param([switch]$KeepDocker)

$root = Split-Path -Parent $PSScriptRoot
$servicePorts = 8080, 8081, 8082, 8083, 8084, 8085, 8092, 8761, 8888

Write-Host "Stopping services..." -ForegroundColor Cyan
foreach ($port in $servicePorts) {
    $conns = Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue
    foreach ($c in $conns) {
        $proc = Get-Process -Id $c.OwningProcess -ErrorAction SilentlyContinue
        if ($proc -and $proc.ProcessName -like "java*") {
            Stop-Process -Id $proc.Id -Force
            Write-Host "  stopped port $port (java pid $($proc.Id))" -ForegroundColor Gray
        }
    }
}

if (-not $KeepDocker) {
    Write-Host "Stopping Docker infra (data kept)..." -ForegroundColor Cyan
    docker compose -f (Join-Path $root "infra\docker-compose.yml") stop
}
Write-Host "Done. You can close the leftover service windows." -ForegroundColor Green
