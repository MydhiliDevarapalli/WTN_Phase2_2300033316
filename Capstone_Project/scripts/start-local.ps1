$ErrorActionPreference = 'Stop'
$projectRoot = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$driveName = (Split-Path $projectRoot -Qualifier).TrimEnd(':')
$freeBytes = (Get-PSDrive -Name $driveName).Free
if ($freeBytes -lt 100MB) { throw "Free at least 100 MB on drive $driveName`: before starting the local stack. Current free space: $([math]::Round($freeBytes / 1MB, 1)) MB." }
$envFile = Join-Path $projectRoot '.env.local'
if (-not (Test-Path $envFile)) {
    throw 'Create .env.local in the project root first. See SETUP_GUIDE.md for the required local values.'
}

foreach ($line in Get-Content $envFile) {
    $trimmed = $line.Trim()
    if ($trimmed -and -not $trimmed.StartsWith('#')) {
        $pair = $trimmed -split '=', 2
        if ($pair.Length -eq 2) { [Environment]::SetEnvironmentVariable($pair[0].Trim(), $pair[1].Trim(), 'Process') }
    }
}
if (-not $env:NEXORA_DB_USER -or -not $env:NEXORA_DB_PASSWORD) {
    throw '.env.local must define NEXORA_DB_USER and NEXORA_DB_PASSWORD for your local MySQL account.'
}

$mavenCommand = Get-Command mvn.cmd -ErrorAction SilentlyContinue
if ($mavenCommand) { $maven = $mavenCommand.Source }
else {
    $cachedMaven = Get-ChildItem "$env:USERPROFILE\.m2\wrapper\dists\apache-maven-*\*\bin\mvn.cmd" -File -ErrorAction SilentlyContinue |
        Sort-Object FullName | Select-Object -Last 1
    if (-not $cachedMaven) { throw 'Maven was not found. Install Maven 3.9+ and add mvn.cmd to PATH.' }
    $maven = $cachedMaven.FullName
}

$env:PRODUCT_DB_USER = $env:NEXORA_DB_USER
$env:PRODUCT_DB_PASSWORD = $env:NEXORA_DB_PASSWORD
$env:AUTH_DB_USER = $env:NEXORA_DB_USER
$env:AUTH_DB_PASSWORD = $env:NEXORA_DB_PASSWORD
$env:CART_DB_USER = $env:NEXORA_DB_USER
$env:CART_DB_PASSWORD = $env:NEXORA_DB_PASSWORD
$env:INVENTORY_DB_USER = $env:NEXORA_DB_USER
$env:INVENTORY_DB_PASSWORD = $env:NEXORA_DB_PASSWORD
$env:ORDER_DB_USER = $env:NEXORA_DB_USER
$env:ORDER_DB_PASSWORD = $env:NEXORA_DB_PASSWORD
$env:PAYMENT_DB_USER = $env:NEXORA_DB_USER
$env:PAYMENT_DB_PASSWORD = $env:NEXORA_DB_PASSWORD
$env:JWT_SECRET = if ($env:JWT_SECRET) { $env:JWT_SECRET } else { 'local-only-nexora-jwt-secret-at-least-32-bytes' }
$env:INVENTORY_INTERNAL_API_KEY = if ($env:INVENTORY_INTERNAL_API_KEY) { $env:INVENTORY_INTERNAL_API_KEY } else { 'local-only-inventory-service-key-at-least-32-bytes' }
$env:ORDER_INTERNAL_API_KEY = if ($env:ORDER_INTERNAL_API_KEY) { $env:ORDER_INTERNAL_API_KEY } else { 'local-only-order-service-key-at-least-32-bytes-long' }
$env:EUREKA_URL = 'http://localhost:8761/eureka/'
$env:PRODUCT_SERVICE_URL = 'http://localhost:8082'
$env:AUTH_SERVICE_URL = 'http://localhost:8081'
$env:CART_SERVICE_URL = 'http://localhost:8083'
$env:INVENTORY_SERVICE_URL = 'http://localhost:8086'
$env:ORDER_SERVICE_URL = 'http://localhost:8084'
$env:FRONTEND_URL = 'http://localhost:5173'

$services = @(
    @{ Name = 'service-discovery'; Port = 8761 },
    @{ Name = 'auth-service'; Port = 8081 },
    @{ Name = 'product-service'; Port = 8082 },
    @{ Name = 'cart-service'; Port = 8083 },
    @{ Name = 'inventory-service'; Port = 8086 },
    @{ Name = 'order-service'; Port = 8084 },
    @{ Name = 'payment-service'; Port = 8085 },
    @{ Name = 'api-gateway'; Port = 8080 }
)
$logRoot = Join-Path $projectRoot 'logs\local'
New-Item -ItemType Directory -Force -Path $logRoot | Out-Null
$started = [System.Collections.Generic.List[object]]::new()
try {
    foreach ($service in $services) {
        $pom = Join-Path $projectRoot "backend\$($service.Name)\pom.xml"
        if (-not (Test-Path $pom)) { throw "Missing service POM: $pom" }
        $stdout = Join-Path $logRoot "$($service.Name).out.log"
        $stderr = Join-Path $logRoot "$($service.Name).err.log"
        $process = Start-Process -FilePath $maven -ArgumentList @('-B', '-f', $pom, 'spring-boot:run') -WorkingDirectory $projectRoot -RedirectStandardOutput $stdout -RedirectStandardError $stderr -WindowStyle Hidden -PassThru
        $started.Add([pscustomobject]@{ Name = $service.Name; Id = $process.Id })
        $ready = $false
        for ($attempt = 0; $attempt -lt 60; $attempt++) {
            Start-Sleep -Seconds 1
            if ($process.HasExited) { throw "$($service.Name) exited. Check $stderr and $stdout." }
            try {
                $probe = Test-NetConnection -ComputerName localhost -Port $service.Port -WarningAction SilentlyContinue
                if ($probe.TcpTestSucceeded) { $ready = $true; break }
            } catch { }
        }
        if (-not $ready) { throw "$($service.Name) did not open port $($service.Port). Check $stderr and $stdout." }
        Write-Host "$($service.Name) is ready on port $($service.Port)."
    }

    $vite = Join-Path $projectRoot 'frontend\node_modules\vite\bin\vite.js'
    if (-not (Test-Path $vite)) { throw 'Frontend dependencies are missing. Run npm install from frontend/ first.' }
    $frontOut = Join-Path $logRoot 'frontend.out.log'
    $frontErr = Join-Path $logRoot 'frontend.err.log'
    $front = Start-Process -FilePath 'node' -ArgumentList @($vite, '--host', '127.0.0.1') -WorkingDirectory (Join-Path $projectRoot 'frontend') -RedirectStandardOutput $frontOut -RedirectStandardError $frontErr -WindowStyle Hidden -PassThru
    $started.Add([pscustomobject]@{ Name = 'frontend'; Id = $front.Id })
    $statePath = Join-Path $logRoot 'processes.json'
    $started | ConvertTo-Json | Set-Content -Path $statePath -Encoding utf8
    Write-Host 'NEXORA is running at http://localhost:5173 (API: http://localhost:8080/api).'
    Write-Host "Logs: $logRoot. Stop the app with .\scripts\stop-local.ps1."
}
catch {
    foreach ($entry in $started) { & taskkill.exe /PID $entry.Id /T /F 2>$null | Out-Null }
    throw
}
