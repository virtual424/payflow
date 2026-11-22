# PayFlow: start everything in the order File 02 requires.
#   Docker infra -> config-server -> discovery-server -> business services -> api-gateway
#
# Usage (from the Payflow folder):
#   powershell -ExecutionPolicy Bypass -File scripts\start-all.ps1
#   powershell -ExecutionPolicy Bypass -File scripts\start-all.ps1 -TwoWallets   # adds wallet-service on 8092
#   powershell -ExecutionPolicy Bypass -File scripts\start-all.ps1 -Only auth-service,wallet-service   # start only some business services
#
# Each service opens in its own PowerShell window so you can read its log.
# Stop everything with scripts\stop-all.ps1.

param(
    [switch]$TwoWallets,
    [string[]]$Only = @("auth-service", "wallet-service", "order-service", "payment-service", "notification-service"),
    [int]$TimeoutSeconds = 180
)

$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot

# module folder -> port
$ports = @{
    "config-server"    = 8888
    "discovery-server" = 8761
    "auth-service"     = 8081
    "wallet-service"   = 8082
    "order-service"    = 8083
    "payment-service"  = 8084
    "notification-service" = 8085
    "api-gateway"      = 8080
}

function Start-Module([string]$module, [string]$extraArgs = "") {
    $dir = Join-Path $root $module
    $title = if ($extraArgs) { "$module $extraArgs" } else { $module }
    $cmd = "`$Host.UI.RawUI.WindowTitle = '$title'; Set-Location '$dir'; mvn spring-boot:run $extraArgs"
    Start-Process powershell -ArgumentList "-NoExit", "-Command", $cmd | Out-Null
    Write-Host "  started $title" -ForegroundColor Gray
}

# Any HTTP answer from /actuator/health means the app finished starting
# (it may still report DOWN if, say, Redis is unreachable; that is shown, not hidden).
function Wait-Up([string]$name, [int]$port) {
    $url = "http://localhost:$port/actuator/health"
    $deadline = (Get-Date).AddSeconds($TimeoutSeconds)
    while ((Get-Date) -lt $deadline) {
        try {
            $r = Invoke-WebRequest -Uri $url -UseBasicParsing -TimeoutSec 3
            Write-Host "  $name is up on $port ($($r.StatusCode))" -ForegroundColor Green
            return
        } catch {
            if ($_.Exception.Response) {
                $code = [int]$_.Exception.Response.StatusCode
                Write-Host "  $name is up on $port but health returned $code; check its window" -ForegroundColor Yellow
                return
            }
        }
        Start-Sleep -Seconds 2
    }
    throw "$name did not start on port $port within $TimeoutSeconds s. Check its window for the error."
}

Write-Host "1/5 Docker infra (Postgres, Redis, Kafka, Zipkin)..." -ForegroundColor Cyan
docker compose -f (Join-Path $root "infra\docker-compose.yml") up -d --wait
if ($LASTEXITCODE -ne 0) { throw "docker compose failed. Is Docker Desktop running (Engine running)?" }

Write-Host "2/5 config-server..." -ForegroundColor Cyan
Start-Module "config-server"
Wait-Up "config-server" $ports["config-server"]

Write-Host "3/5 discovery-server..." -ForegroundColor Cyan
Start-Module "discovery-server"
Wait-Up "discovery-server" $ports["discovery-server"]

Write-Host "4/5 business services: $($Only -join ', ')..." -ForegroundColor Cyan
foreach ($m in $Only) { Start-Module $m }
if ($TwoWallets -and ($Only -contains "wallet-service")) {
    Start-Module "wallet-service" "-Dspring-boot.run.arguments=--server.port=8092"
}
foreach ($m in $Only) { Wait-Up $m $ports[$m] }
if ($TwoWallets -and ($Only -contains "wallet-service")) { Wait-Up "wallet-service (2nd)" 8092 }

Write-Host "5/5 api-gateway..." -ForegroundColor Cyan
Start-Module "api-gateway"
Wait-Up "api-gateway" $ports["api-gateway"]

Write-Host ""
Write-Host "All up. Eureka: http://localhost:8761   Zipkin: http://localhost:9411   Kafka UI: http://localhost:8090" -ForegroundColor Green
Write-Host "Give Eureka ~5 s before calling the gateway, or the first call may return 503." -ForegroundColor Gray
