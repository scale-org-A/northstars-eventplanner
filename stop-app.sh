#!/bin/bash

# ============================================================
#   NorthStars Event Planner - Stop Script
#   This script stops all running services
# ============================================================

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

LOG_DIR="logs"
PID_FILE="$LOG_DIR/pids.txt"

echo -e "${BLUE}============================================================${NC}"
echo -e "${BLUE}   NorthStars Event Planner - Stopping Services${NC}"
echo -e "${BLUE}============================================================${NC}"
echo ""

# Stop processes from PID file
if [ -f "$PID_FILE" ]; then
    echo -e "${YELLOW}[INFO]${NC} Stopping Java services..."

    while read pid; do
        if [ -n "$pid" ] && kill -0 "$pid" 2>/dev/null; then
            echo -e "${GREEN}[STOP]${NC} Stopping process $pid"
            kill "$pid" 2>/dev/null || kill -9 "$pid" 2>/dev/null
        fi
    done < "$PID_FILE"

    rm -f "$PID_FILE"
    echo -e "${GREEN}[OK]${NC} All Java services stopped"
else
    echo -e "${YELLOW}[INFO]${NC} No PID file found. Services may not be running."
fi

# Stop Docker containers
echo ""
echo -e "${YELLOW}[INFO]${NC} Stopping Docker containers..."
docker compose down

echo ""
echo -e "${GREEN}============================================================${NC}"
echo -e "${GREEN}   All services stopped successfully!${NC}"
echo -e "${GREEN}============================================================${NC}"
echo ""
