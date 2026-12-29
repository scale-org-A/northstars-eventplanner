@echo off
setlocal enabledelayedexpansion

echo ============================================================
echo   NorthStars Event Planner - Stopping Services
echo ============================================================
echo.

cd /d "%~dp0"

REM Stop all Java processes with our service names
echo [STEP] Stopping Java services...

taskkill /FI "WINDOWTITLE eq Eureka Server*" /F >nul 2>&1
if not errorlevel 1 echo [OK] Stopped Eureka Server

taskkill /FI "WINDOWTITLE eq Config Server*" /F >nul 2>&1
if not errorlevel 1 echo [OK] Stopped Config Server

taskkill /FI "WINDOWTITLE eq API Gateway*" /F >nul 2>&1
if not errorlevel 1 echo [OK] Stopped API Gateway

taskkill /FI "WINDOWTITLE eq User Service*" /F >nul 2>&1
if not errorlevel 1 echo [OK] Stopped User Service

taskkill /FI "WINDOWTITLE eq Event Catalog*" /F >nul 2>&1
if not errorlevel 1 echo [OK] Stopped Event Catalog Service

taskkill /FI "WINDOWTITLE eq Booking Service*" /F >nul 2>&1
if not errorlevel 1 echo [OK] Stopped Booking Service

taskkill /FI "WINDOWTITLE eq Payment Service*" /F >nul 2>&1
if not errorlevel 1 echo [OK] Stopped Payment Service

taskkill /FI "WINDOWTITLE eq Frontend Server*" /F >nul 2>&1
if not errorlevel 1 echo [OK] Stopped Frontend Server

echo.
echo [STEP] Stopping Docker containers...
docker compose down

echo.
echo ============================================================
echo   All services stopped successfully!
echo ============================================================
echo.

pause
