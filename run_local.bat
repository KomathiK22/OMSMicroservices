@echo off
echo ========================================
echo    RUNNING OMS MICROSERVICES LOCALLY
echo ========================================
echo.

echo Prerequisites Check:
echo - PostgreSQL should be running on localhost:5432
echo - MongoDB should be running on localhost:27017
echo - Redis should be running on localhost:6379 (optional)
echo.

echo [STEP 1] Building Services...
echo.

echo Building Product Service...
cd ProductMicroservices
call mvn clean compile -q
if errorlevel 1 (
    echo ERROR: Product Service build failed
    pause
    exit /b 1
)
echo Product Service build: OK
cd ..

echo Building Inventory Service...
cd InventoryMicroservices
call mvn clean compile -q
if errorlevel 1 (
    echo ERROR: Inventory Service build failed
    pause
    exit /b 1
)
echo Inventory Service build: OK
cd ..

echo Building Order Service...
cd OrderMicroservices
call mvn clean compile -q
if errorlevel 1 (
    echo ERROR: Order Service build failed
    pause
    exit /b 1
)
echo Order Service build: OK
cd ..

echo.
echo [STEP 2] Starting Services...
echo.

echo Starting Product Service on port 8080...
start "Product Service" cmd /c "cd ProductMicroservices && mvn spring-boot:run"

echo Starting Inventory Service on port 8081...
start "Inventory Service" cmd /c "cd InventoryMicroservices && mvn spring-boot:run"

echo Starting Order Service on port 8082...
start "Order Service" cmd /c "cd OrderMicroservices && mvn spring-boot:run"

echo.
echo Waiting for services to start...
timeout /t 30 /nobreak >nul

echo.
echo [STEP 3] Testing Services...
echo.

echo Testing Product Service...
curl -s http://localhost:8080/actuator/health >nul 2>&1
if errorlevel 1 (
    echo Product Service: Not Ready (may need more time)
) else (
    echo Product Service: OK
)

echo Testing Inventory Service...
curl -s http://localhost:8081/actuator/health >nul 2>&1
if errorlevel 1 (
    echo Inventory Service: Not Ready (may need more time)
) else (
    echo Inventory Service: OK
)

echo Testing Order Service...
curl -s http://localhost:8082/actuator/health >nul 2>&1
if errorlevel 1 (
    echo Order Service: Not Ready (may need more time)
) else (
    echo Order Service: OK
)

echo.
echo [SERVICES RUNNING]
echo.
echo Services are running on:
echo - Product Service:   http://localhost:8080
echo - Inventory Service: http://localhost:8081
echo - Order Service:     http://localhost:8082
echo.
echo API Documentation:
echo - Product API:       http://localhost:8080/swagger-ui.html
echo - Inventory API:     http://localhost:8081/swagger-ui.html
echo - Order API:         http://localhost:8082/swagger-ui.html
echo.
echo Health Checks:
echo - Product:           http://localhost:8080/actuator/health
echo - Inventory:         http://localhost:8081/actuator/health
echo - Order:             http://localhost:8082/actuator/health
echo.
echo Press any key to exit...
pause >nul



