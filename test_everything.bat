@echo off
echo ========================================
echo    COMPLETE PLATFORM TESTING SCRIPT
echo ========================================
echo.

:: Phase 1: Infrastructure Setup
echo [PHASE 1] Starting Infrastructure...
echo Starting Docker containers...

docker run -d --name mongodb-product -p 27017:27017 mongo:latest 2>nul
if errorlevel 1 (
    echo MongoDB already running or failed to start
) else (
    echo MongoDB started successfully
)

docker run -d --name postgres-oms -e POSTGRES_DB=omsdb -e POSTGRES_USER=omsuser -e POSTGRES_PASSWORD=omspassword -p 5432:5432 postgres:latest 2>nul
if errorlevel 1 (
    echo PostgreSQL already running or failed to start
) else (
    echo PostgreSQL started successfully
)

docker run -d --name redis-cache -p 6379:6379 redis:latest 2>nul
if errorlevel 1 (
    echo Redis already running or failed to start
) else (
    echo Redis started successfully
)

echo Waiting for databases to initialize...
timeout /t 10 /nobreak >nul

echo.
echo [PHASE 2] Testing Database Connections...
docker exec mongodb-product mongosh --eval "db.adminCommand('ismaster')" 2>nul
if errorlevel 1 (
    echo ERROR: MongoDB connection failed
) else (
    echo MongoDB connection: OK
)

docker exec postgres-oms psql -U omsuser -d omsdb -c "SELECT 1;" 2>nul
if errorlevel 1 (
    echo ERROR: PostgreSQL connection failed
) else (
    echo PostgreSQL connection: OK
)

docker exec redis-cache redis-cli ping 2>nul
if errorlevel 1 (
    echo ERROR: Redis connection failed
) else (
    echo Redis connection: OK
)

echo.
echo [PHASE 3] Building Spring Boot Services...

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
echo [PHASE 4] Starting Services...
echo.
echo Starting Product Service on port 8080...
start "Product Service" cmd /c "cd ProductMicroservices && mvn spring-boot:run"

echo Starting Inventory Service on port 8081...
start "Inventory Service" cmd /c "cd InventoryMicroservices && mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8081"

echo Starting Order Service on port 8082...
start "Order Service" cmd /c "cd OrderMicroservices && mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8082"

echo Waiting for services to start...
timeout /t 30 /nobreak >nul

echo.
echo [PHASE 5] Testing Spring Boot Services...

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
echo [PHASE 6] AI Platform Setup (Manual)...
echo.
echo Please manually start the AI Platform:
echo 1. Open new command prompt
echo 2. Navigate to: C:\Users\1029030\PycharmProjects\AiPractice\enhanced_oms_ai_automation
echo 3. Activate virtual environment: venv\Scripts\activate
echo 4. Install dependencies: pip install -r requirements_core.txt
echo 5. Start platform: python main_platform.py
echo.

echo [TESTING COMPLETE]
echo.
echo Services should be running on:
echo - Product Service:   http://localhost:8080
echo - Inventory Service: http://localhost:8081
echo - Order Service:     http://localhost:8082
echo - AI Platform:       http://localhost:8000 (when started manually)
echo.
echo API Documentation:
echo - Product API:       http://localhost:8080/swagger-ui.html
echo - Inventory API:     http://localhost:8081/swagger-ui.html
echo - Order API:         http://localhost:8082/swagger-ui.html
echo - AI Platform API:   http://localhost:8000/docs
echo.
echo Web Interfaces:
echo - AI Platform UI:    http://localhost:8000/ui
echo.
pause
