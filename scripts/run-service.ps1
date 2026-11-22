# Runs ONE PayFlow piece in the current terminal, after waiting for what it depends on.
# Used by the IntelliJ run configurations in .run/ (one terminal tab per service).
#
#   -Module       infra | config-server | discovery-server | auth-service | ... | api-gateway
#   -WaitForHttp  ports whose /actuator/health must answer first, comma-separated: "8888,8761"
#   -WaitForTcp   ports that must accept connections first (Docker infra): "5433,6379,9094"
#   -Port         optional: run this instance on another port (e.g. 8092 for a 2nd wallet-service)

param(
    [Parameter(Mandatory = $true)][string]$Module,
    [string]$WaitForHttp = "",
    [string]$WaitForTcp = "",
    [int]$Port = 0,
    [int]$TimeoutSeconds = 300
)

$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot

function Split-Ports([string]$s) {
    if (-not $s) { return @() }
    return $s.Split(",") | ForEach-Object { [int]$_.Trim() }
}

function Wait-Http([int]$p) {
    $url = "http://localhost:$p/actuator/health"
    $deadline = (Get-Date).AddSeconds($TimeoutSeconds)
    Write-Host "waiting for $url ..." -ForegroundColor Gray
    while ((Get-Date) -lt $deadline) {
        try { Invoke-WebRequest -Uri $url -UseBasicParsing -TimeoutSec 3 | Out-Null; return }
        catch { if ($_.Exception.Response) { return } }   # any HTTP answer = app has started
        Start-Sleep -Seconds 2
    }
    throw "Nothing answered on port $p within $TimeoutSeconds s."
}

function Wait-Tcp([int]$p) {
    $deadline = (Get-Date).AddSeconds($TimeoutSeconds)
    Write-Host "waiting for localhost:$p ..." -ForegroundColor Gray
    while ((Get-Date) -lt $deadline) {
        $c = New-Object System.Net.Sockets.TcpClient
        try { $c.Connect("localhost", $p); return } catch { Start-Sleep -Seconds 2 } finally { $c.Dispose() }
    }
    throw "Port $p not open within $TimeoutSeconds s. Is the Docker infra running?"
}

if ($Module -eq "infra") {
    Write-Host "Starting Docker infra (Postgres, Redis, Kafka, Zipkin)..." -ForegroundColor Cyan
    docker compose -f (Join-Path $root "infra\docker-compose.yml") up -d --wait
    if ($LASTEXITCODE -ne 0) { throw "docker compose failed. Is Docker Desktop running (Engine running)?" }
    docker compose -f (Join-Path $root "infra\docker-compose.yml") ps
    exit 0
}

foreach ($p in (Split-Ports $WaitForTcp))  { Wait-Tcp $p }
foreach ($p in (Split-Ports $WaitForHttp)) { Wait-Http $p }

$dir = Join-Path $root $Module
if (-not (Test-Path $dir)) { throw "Module folder not found: $dir" }
Set-Location $dir

$mvnArgs = @("spring-boot:run")
if ($Port -gt 0) { $mvnArgs += "-Dspring-boot.run.arguments=--server.port=$Port" }

Write-Host "Starting $Module ..." -ForegroundColor Cyan
& (Join-Path $root "mvnw.cmd") @mvnArgs
