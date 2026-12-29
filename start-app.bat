@echo off
setlocal enabledelayedexpansion

echo ============================================================
echo   NorthStars Event Planner - Starting Application
echo ============================================================
echo.

cd /d "%~dp0"

REM Check Docker
docker --version >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Docker is not installed or not in PATH
    pause
    exit /b 1
)
echo [OK] Docker found

REM Check Java
java -version >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Java is not installed or not in PATH
    pause
    exit /b 1
)
echo [OK] Java found

REM Check if JAR files exist, if not build
if not exist "eureka-server\target\eureka-server-0.1.0-SNAPSHOT.jar" (
    echo [INFO] JAR files not found. Building project...
    call mvnw.cmd clean package -DskipTests -q
    if errorlevel 1 (
        echo [ERROR] Build failed
        pause
        exit /b 1
    )
    echo [OK] Build completed
)

echo.
echo ============================================================
echo   Starting Infrastructure (Docker)
echo ============================================================
echo.

echo [STEP] Starting PostgreSQL, MongoDB, and Redis...
docker compose up -d

echo [INFO] Waiting for databases to initialize...
timeout /t 10 /nobreak >nul

echo.
echo ============================================================
echo   Starting Eureka Server (Service Discovery)
echo ============================================================
echo.

echo [STEP] Starting Eureka Server on port 8761...
start "Eureka Server" cmd /c "java -jar eureka-server\target\eureka-server-0.1.0-SNAPSHOT.jar"

echo [INFO] Waiting for Eureka to start...
timeout /t 20 /nobreak >nul

echo.
echo ============================================================
echo   Starting Config Server
echo ============================================================
echo.

echo [STEP] Starting Config Server on port 8888...
start "Config Server" cmd /c "java -jar config-server\target\config-server-0.1.0-SNAPSHOT.jar"

timeout /t 10 /nobreak >nul

echo.
echo ============================================================
echo   Starting API Gateway
echo ============================================================
echo.

echo [STEP] Starting API Gateway on port 8080...
start "API Gateway" cmd /c "java -jar gateway\target\gateway-0.1.0-SNAPSHOT.jar"

timeout /t 15 /nobreak >nul

echo.
echo ============================================================
echo   Starting Business Services
echo ============================================================
echo.

echo [STEP] Starting User Service...
start "User Service" cmd /c "java -jar services\user-service\target\user-service-0.1.0-SNAPSHOT.jar"

echo [STEP] Starting Event Catalog Service...
start "Event Catalog" cmd /c "java -jar services\event-catalog-service\target\event-catalog-service-0.1.0-SNAPSHOT.jar"

echo [STEP] Starting Booking Service...
start "Booking Service" cmd /c "java -jar services\booking-service\target\booking-service-0.1.0-SNAPSHOT.jar"

echo [STEP] Starting Payment Service...
start "Payment Service" cmd /c "java -jar services\payment-service\target\payment-service-0.1.0-SNAPSHOT.jar"

echo.
echo [INFO] Waiting for services to register with Eureka...
timeout /t 25 /nobreak >nul

echo.
echo ============================================================
echo   Starting Frontend HTTP Server
echo ============================================================
echo.

REM Check for Python or Node.js to run frontend server
python --version >nul 2>&1
if not errorlevel 1 (
    echo [STEP] Starting frontend server with Python on port 3000...
    cd frontend
    start "Frontend Server" cmd /c "python -m http.server 3000"
    cd ..
    timeout /t 3 /nobreak >nul
    echo [OK] Frontend server started at http://localhost:3000
    start "" "http://localhost:3000"
    goto frontend_started
)

python3 --version >nul 2>&1
if not errorlevel 1 (
    echo [STEP] Starting frontend server with Python3 on port 3000...
    cd frontend
    start "Frontend Server" cmd /c "python3 -m http.server 3000"
    cd ..
    timeout /t 3 /nobreak >nul
    echo [OK] Frontend server started at http://localhost:3000
    start "" "http://localhost:3000"
    goto frontend_started
)

npx --version >nul 2>&1
if not errorlevel 1 (
    echo [STEP] Starting frontend server with npx http-server on port 3000...
    cd frontend
    start "Frontend Server" cmd /c "npx http-server -p 3000"
    cd ..
    timeout /t 3 /nobreak >nul
    echo [OK] Frontend server started at http://localhost:3000
    start "" "http://localhost:3000"
    goto frontend_started
)

REM Fallback: open file directly
echo [WARN] No HTTP server found (Python/Node). Opening file directly...
if exist "frontend\index.html" (
    start "" "frontend\index.html"
    echo [INFO] Frontend opened in browser (file:// protocol)
    echo [INFO] Install Python or Node.js for better frontend experience
)

:frontend_started

echo.
echo ============================================================
echo   NorthStars Event Planner is Running!
echo ============================================================
echo.
echo   Frontend UI:      http://localhost:3000
echo   API Gateway:      http://localhost:8080
echo   Eureka Dashboard: http://localhost:8761
echo.
echo   Quick Test Commands:
echo   curl http://localhost:8080/users/ping
echo   curl http://localhost:8080/events/ping
echo.
echo   To stop services:
echo   - Close all command windows
echo   - Run: docker compose down
echo.
echo   Logs are saved in: logs\
echo.
echo ============================================================
pause
