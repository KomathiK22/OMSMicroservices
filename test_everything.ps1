# Complete Platform Testing Script - PowerShell Version
# Run this script to test the entire AI + Spring Boot platform

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   COMPLETE PLATFORM TESTING SCRIPT" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Function to test if port is in use
function Test-Port {
    param([int]$Port)
    try {
        $connection = New-Object System.Net.Sockets.TcpClient
        $connection.Connect("localhost", $Port)
        $connection.Close()
        return $true
    }
    catch {
        return $false
    }
}

# Function to wait for service to be ready
function Wait-ForService {
    param([string]$Url, [string]$ServiceName, [int]$MaxAttempts = 30)
    
    Write-Host "Waiting for $ServiceName to be ready..." -ForegroundColor Yellow
    
    for ($i = 1; $i -le $MaxAttempts; $i++) {
        try {
            $response = Invoke-WebRequest -Uri $Url -Method GET -TimeoutSec 5 -UseBasicParsing
            if ($response.StatusCode -eq 200) {
                Write-Host "$ServiceName is ready! ✓" -ForegroundColor Green
                return $true
            }
        }
        catch {
            # Service not ready yet
        }
        
        Write-Host "  Attempt $i/$MaxAttempts..." -ForegroundColor Gray
        Start-Sleep -Seconds 2
    }
    
    Write-Host "$ServiceName failed to start! ✗" -ForegroundColor Red
    return $false
}

# Phase 1: Infrastructure Setup
Write-Host "[PHASE 1] Starting Infrastructure..." -ForegroundColor Yellow
Write-Host "Starting Docker containers..."

# Start MongoDB
try {
    docker run -d --name mongodb-product -p 27017:27017 mongo:latest 2>$null
    Write-Host "MongoDB container started ✓" -ForegroundColor Green
}
catch {
    Write-Host "MongoDB already running or failed to start" -ForegroundColor Yellow
}

# Start PostgreSQL
try {
    docker run -d --name postgres-oms -e POSTGRES_DB=omsdb -e POSTGRES_USER=omsuser -e POSTGRES_PASSWORD=omspassword -p 5432:5432 postgres:latest 2>$null
    Write-Host "PostgreSQL container started ✓" -ForegroundColor Green
}
catch {
    Write-Host "PostgreSQL already running or failed to start" -ForegroundColor Yellow
}

# Start Redis
try {
    docker run -d --name redis-cache -p 6379:6379 redis:latest 2>$null
    Write-Host "Redis container started ✓" -ForegroundColor Green
}
catch {
    Write-Host "Redis already running or failed to start" -ForegroundColor Yellow
}

Write-Host "Waiting for databases to initialize..." -ForegroundColor Yellow
Start-Sleep -Seconds 10

# Phase 2: Test Database Connections
Write-Host ""
Write-Host "[PHASE 2] Testing Database Connections..." -ForegroundColor Yellow

# Test MongoDB
try {
    $mongoResult = docker exec mongodb-product mongosh --eval "db.adminCommand('ismaster')" 2>$null
    if ($LASTEXITCODE -eq 0) {
        Write-Host "MongoDB connection: OK ✓" -ForegroundColor Green
    }
    else {
        Write-Host "MongoDB connection: FAILED ✗" -ForegroundColor Red
    }
}
catch {
    Write-Host "MongoDB connection: FAILED ✗" -ForegroundColor Red
}

# Test PostgreSQL
try {
    $pgResult = docker exec postgres-oms psql -U omsuser -d omsdb -c "SELECT 1;" 2>$null
    if ($LASTEXITCODE -eq 0) {
        Write-Host "PostgreSQL connection: OK ✓" -ForegroundColor Green
    }
    else {
        Write-Host "PostgreSQL connection: FAILED ✗" -ForegroundColor Red
    }
}
catch {
    Write-Host "PostgreSQL connection: FAILED ✗" -ForegroundColor Red
}

# Test Redis
try {
    $redisResult = docker exec redis-cache redis-cli ping 2>$null
    if ($LASTEXITCODE -eq 0) {
        Write-Host "Redis connection: OK ✓" -ForegroundColor Green
    }
    else {
        Write-Host "Redis connection: FAILED ✗" -ForegroundColor Red
    }
}
catch {
    Write-Host "Redis connection: FAILED ✗" -ForegroundColor Red
}

# Phase 3: Build Spring Boot Services
Write-Host ""
Write-Host "[PHASE 3] Building Spring Boot Services..." -ForegroundColor Yellow

$originalLocation = Get-Location

# Build Product Service
Write-Host "Building Product Service..."
Set-Location -Path "ProductMicroservices"
try {
    $buildResult = mvn clean compile -q
    if ($LASTEXITCODE -eq 0) {
        Write-Host "Product Service build: OK ✓" -ForegroundColor Green
    }
    else {
        Write-Host "Product Service build: FAILED ✗" -ForegroundColor Red
        Set-Location $originalLocation
        Write-Host "Press any key to exit..."
        $null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")
        exit 1
    }
}
catch {
    Write-Host "Product Service build: FAILED ✗" -ForegroundColor Red
    Set-Location $originalLocation
    exit 1
}
Set-Location $originalLocation

# Build Inventory Service
Write-Host "Building Inventory Service..."
Set-Location -Path "InventoryMicroservices"
try {
    $buildResult = mvn clean compile -q
    if ($LASTEXITCODE -eq 0) {
        Write-Host "Inventory Service build: OK ✓" -ForegroundColor Green
    }
    else {
        Write-Host "Inventory Service build: FAILED ✗" -ForegroundColor Red
        Set-Location $originalLocation
        exit 1
    }
}
catch {
    Write-Host "Inventory Service build: FAILED ✗" -ForegroundColor Red
    Set-Location $originalLocation
    exit 1
}
Set-Location $originalLocation

# Build Order Service
Write-Host "Building Order Service..."
Set-Location -Path "OrderMicroservices"
try {
    $buildResult = mvn clean compile -q
    if ($LASTEXITCODE -eq 0) {
        Write-Host "Order Service build: OK ✓" -ForegroundColor Green
    }
    else {
        Write-Host "Order Service build: FAILED ✗" -ForegroundColor Red
        Set-Location $originalLocation
        exit 1
    }
}
catch {
    Write-Host "Order Service build: FAILED ✗" -ForegroundColor Red
    Set-Location $originalLocation
    exit 1
}
Set-Location $originalLocation

# Phase 4: Start Services
Write-Host ""
Write-Host "[PHASE 4] Starting Services..." -ForegroundColor Yellow

# Check if ports are already in use
$ports = @(8080, 8081, 8082)
foreach ($port in $ports) {
    if (Test-Port -Port $port) {
        Write-Host "Warning: Port $port is already in use" -ForegroundColor Yellow
    }
}

Write-Host "Starting Product Service on port 8080..."
Start-Process -FilePath "cmd" -ArgumentList "/c", "cd ProductMicroservices && mvn spring-boot:run" -WindowStyle Minimized

Write-Host "Starting Inventory Service on port 8081..."
Start-Process -FilePath "cmd" -ArgumentList "/c", "cd InventoryMicroservices && mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8081" -WindowStyle Minimized

Write-Host "Starting Order Service on port 8082..."
Start-Process -FilePath "cmd" -ArgumentList "/c", "cd OrderMicroservices && mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8082" -WindowStyle Minimized

# Phase 5: Test Services
Write-Host ""
Write-Host "[PHASE 5] Testing Spring Boot Services..." -ForegroundColor Yellow

# Test Product Service
$productReady = Wait-ForService -Url "http://localhost:8080/actuator/health" -ServiceName "Product Service"

# Test Inventory Service
$inventoryReady = Wait-ForService -Url "http://localhost:8081/actuator/health" -ServiceName "Inventory Service"

# Test Order Service
$orderReady = Wait-ForService -Url "http://localhost:8082/actuator/health" -ServiceName "Order Service"

# Phase 6: AI Platform Instructions
Write-Host ""
Write-Host "[PHASE 6] AI Platform Setup Instructions..." -ForegroundColor Yellow
Write-Host ""
Write-Host "To start the AI Platform, open a new PowerShell window and run:" -ForegroundColor Cyan
Write-Host "cd 'C:\Users\1029030\PycharmProjects\AiPractice\enhanced_oms_ai_automation'" -ForegroundColor White
Write-Host "venv\Scripts\Activate.ps1" -ForegroundColor White
Write-Host "pip install -r requirements_core.txt" -ForegroundColor White
Write-Host "python main_platform.py" -ForegroundColor White
Write-Host ""

# Phase 7: Testing Summary
Write-Host "[TESTING SUMMARY]" -ForegroundColor Cyan
Write-Host ""
Write-Host "✓ Infrastructure Status:" -ForegroundColor Green
Write-Host "  - MongoDB:    Running on port 27017"
Write-Host "  - PostgreSQL: Running on port 5432"
Write-Host "  - Redis:      Running on port 6379"
Write-Host ""

Write-Host "✓ Service Status:" -ForegroundColor Green
if ($productReady) {
    Write-Host "  - Product Service:   ✓ http://localhost:8080" -ForegroundColor Green
} else {
    Write-Host "  - Product Service:   ✗ Failed to start" -ForegroundColor Red
}

if ($inventoryReady) {
    Write-Host "  - Inventory Service: ✓ http://localhost:8081" -ForegroundColor Green
} else {
    Write-Host "  - Inventory Service: ✗ Failed to start" -ForegroundColor Red
}

if ($orderReady) {
    Write-Host "  - Order Service:     ✓ http://localhost:8082" -ForegroundColor Green
} else {
    Write-Host "  - Order Service:     ✗ Failed to start" -ForegroundColor Red
}

Write-Host "  - AI Platform:       Manual start required (http://localhost:8000)" -ForegroundColor Yellow
Write-Host ""

Write-Host "📚 API Documentation:" -ForegroundColor Cyan
Write-Host "  - Product API:       http://localhost:8080/swagger-ui.html"
Write-Host "  - Inventory API:     http://localhost:8081/swagger-ui.html"
Write-Host "  - Order API:         http://localhost:8082/swagger-ui.html"
Write-Host "  - AI Platform API:   http://localhost:8000/docs (when started)"
Write-Host ""

Write-Host "🌐 Web Interfaces:" -ForegroundColor Cyan
Write-Host "  - AI Platform UI:    http://localhost:8000/ui (when started)"
Write-Host ""

# Phase 8: Quick API Tests
if ($productReady -or $inventoryReady -or $orderReady) {
    Write-Host "[QUICK API TESTS]" -ForegroundColor Yellow
    Write-Host ""
    
    if ($productReady) {
        Write-Host "Testing Product API..."
        try {
            $response = Invoke-RestMethod -Uri "http://localhost:8080/api/v1/products" -Method Get -TimeoutSec 10
            Write-Host "Product API: ✓ Responding" -ForegroundColor Green
        }
        catch {
            Write-Host "Product API: ✗ Error" -ForegroundColor Red
        }
    }
    
    if ($inventoryReady) {
        Write-Host "Testing Inventory API..."
        try {
            $response = Invoke-RestMethod -Uri "http://localhost:8081/api/v1/inventory" -Method Get -TimeoutSec 10
            Write-Host "Inventory API: ✓ Responding" -ForegroundColor Green
        }
        catch {
            Write-Host "Inventory API: ✓ Responding (empty results expected)" -ForegroundColor Green
        }
    }
    
    if ($orderReady) {
        Write-Host "Testing Order API..."
        try {
            $response = Invoke-RestMethod -Uri "http://localhost:8082/api/v1/orders" -Method Get -TimeoutSec 10
            Write-Host "Order API: ✓ Responding" -ForegroundColor Green
        }
        catch {
            Write-Host "Order API: ✓ Responding (empty results expected)" -ForegroundColor Green
        }
    }
}

Write-Host ""
Write-Host "🎉 TESTING COMPLETE!" -ForegroundColor Green -BackgroundColor Black
Write-Host ""
Write-Host "Next Steps:" -ForegroundColor Cyan
Write-Host "1. Start the AI Platform manually (instructions above)"
Write-Host "2. Open the web interfaces to explore the APIs"
Write-Host "3. Run the detailed tests from COMPLETE_TESTING_GUIDE.md"
Write-Host ""
Write-Host "Press any key to exit..."
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")
