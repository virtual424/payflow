# PayFlow: stop every service started from the IntelliJ run configurations (.run/),
# then stop (not remove) the Docker infra. Data in Postgres/Redis/Kafka is kept.
#   powershell -ExecutionPolicy Bypass -File scripts\stop-all.ps1
#   powershell -ExecutionPolicy Bypass -File scripts\stop-all.ps1 -KeepDocker

param([switch]$KeepDocker)

$root = Split-Path -Parent $PSScriptRoot
$pattern = [regex]::Escape($root)

# 1. Any java.exe whose command line mentions this project folder:
#    the Maven JVMs (mvnw spring-boot:run) and the forked application JVMs (classpath = ...\target\classes).
# 2. Any run-service.ps1 still waiting for a dependency, so its tab exits too.
$targets = Get-CimInstance Win32_Process |
    Where-Object {
        ($_.Name -ieq "java.exe" -and $_.CommandLine -match $pattern) -or
        ($_.Name -match "^(powershell|pwsh)\.exe$" -and $_.CommandLine -match "run-service\.ps1")
    }

if (-not $targets) {
    Write-Host "No PayFlow processes found." -ForegroundColor Gray
} else {
    Write-Host "Stopping PayFlow processes..." -ForegroundColor Cyan
    foreach ($p in $targets) {
        $what = if ($p.CommandLine -match "-Module\s+(\S+)") { $Matches[1] }
                elseif ($p.CommandLine -match "\\([\w-]+)\\target\\classes") { $Matches[1] }
                else { $p.Name }
        # /T kills the child processes too (Maven -> forked app JVM)
        taskkill /PID $p.ProcessId /T /F 2>$null | Out-Null
        Write-Host "  stopped $what (pid $($p.ProcessId))" -ForegroundColor Gray
    }
}

# Safety net: anything java still listening on a PayFlow port
foreach ($port in 8080, 8081, 8082, 8083, 8084, 8085, 8092, 8761, 8888) {
    foreach ($c in (Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue)) {
        $proc = Get-Process -Id $c.OwningProcess -ErrorAction SilentlyContinue
        if ($proc -and $proc.ProcessName -like "java*") {
            taskkill /PID $proc.Id /T /F 2>$null | Out-Null
            Write-Host "  stopped java on port $port (pid $($proc.Id))" -ForegroundColor Gray
        }
    }
}

if (-not $KeepDocker) {
    Write-Host "Stopping Docker infra (data kept)..." -ForegroundColor Cyan
    docker compose -f (Join-Path $root "infra\docker-compose.yml") stop
}
Write-Host "Done." -ForegroundColor Green
