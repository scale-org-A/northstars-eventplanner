#!/bin/bash

# ============================================================
#   NorthStars Event Planner - Complete Startup Script
#   This script starts all services including frontend
# ============================================================

set -e  # Exit on error

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Log file
LOG_DIR="logs"
mkdir -p "$LOG_DIR"

# PID file to track all processes
PID_FILE="$LOG_DIR/pids.txt"
> "$PID_FILE"  # Clear existing PIDs

echo -e "${BLUE}============================================================${NC}"
echo -e "${BLUE}   NorthStars Event Planner - Starting Application${NC}"
echo -e "${BLUE}============================================================${NC}"
echo ""

# Function to print colored messages
print_step() {
    echo -e "${GREEN}[STEP]${NC} $1"
}

print_info() {
    echo -e "${YELLOW}[INFO]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

print_success() {
    echo -e "${GREEN}[OK]${NC} $1"
}

# Function to check if command exists
command_exists() {
    command -v "$1" >/dev/null 2>&1
}

# Function to check if port is in use
port_in_use() {
    lsof -i :"$1" >/dev/null 2>&1 || netstat -an | grep ":$1 " | grep LISTEN >/dev/null 2>&1
}

# Function to wait for service to be ready
wait_for_service() {
    local url=$1
    local name=$2
    local max_attempts=30
    local attempt=1

    print_info "Waiting for $name to be ready..."

    while [ $attempt -le $max_attempts ]; do
        if curl -s -f "$url" >/dev/null 2>&1; then
            print_success "$name is ready!"
            return 0
        fi
        echo -n "."
        sleep 2
        attempt=$((attempt + 1))
    done

    print_error "$name failed to start after $max_attempts attempts"
    return 1
}

# Cleanup function
cleanup() {
    echo ""
    print_info "Cleaning up..."

    if [ -f "$PID_FILE" ]; then
        while read pid; do
            if kill -0 "$pid" 2>/dev/null; then
                print_info "Stopping process $pid"
                kill "$pid" 2>/dev/null || true
            fi
        done < "$PID_FILE"
    fi

    print_info "Stopping Docker containers..."
    docker compose down >/dev/null 2>&1 || true

    print_success "Cleanup complete"
    exit 0
}

# Set up trap for Ctrl+C
trap cleanup SIGINT SIGTERM

# ============================================================
# Step 1: Check Prerequisites
# ============================================================

echo ""
echo -e "${BLUE}============================================================${NC}"
echo -e "${BLUE}   Checking Prerequisites${NC}"
echo -e "${BLUE}============================================================${NC}"
echo ""

# Check Docker
if ! command_exists docker; then
    print_error "Docker is not installed. Please install Docker first."
    exit 1
fi
print_success "Docker found: $(docker --version | head -n1)"

# Check Docker Compose
if ! command_exists docker-compose && ! docker compose version >/dev/null 2>&1; then
    print_error "Docker Compose is not installed. Please install Docker Compose first."
    exit 1
fi
print_success "Docker Compose found"

# Check Java
if ! command_exists java; then
    print_error "Java is not installed. Please install Java 21 or higher."
    exit 1
fi
print_success "Java found: $(java -version 2>&1 | head -n1)"

# Check Maven wrapper
if [ ! -f "./mvnw" ]; then
    print_error "Maven wrapper (mvnw) not found. Are you in the project root?"
    exit 1
fi
print_success "Maven wrapper found"

# Check for Python (for frontend server)
FRONTEND_CMD=""
if command_exists python3; then
    FRONTEND_CMD="python3 -m http.server 3000"
    print_success "Python 3 found for frontend server"
elif command_exists python; then
    FRONTEND_CMD="python -m http.server 3000"
    print_success "Python found for frontend server"
elif command_exists npx; then
    FRONTEND_CMD="npx http-server -p 3000"
    print_success "npx found for frontend server"
else
    print_error "No suitable HTTP server found (Python or npx). Frontend won't start automatically."
fi

# ============================================================
# Step 2: Build Project (if needed)
# ============================================================

echo ""
echo -e "${BLUE}============================================================${NC}"
echo -e "${BLUE}   Building Project${NC}"
echo -e "${BLUE}============================================================${NC}"
echo ""

if [ ! -f "eureka-server/target/eureka-server-0.1.0-SNAPSHOT.jar" ]; then
    print_step "JAR files not found. Building project..."
    ./mvnw clean package -DskipTests
    print_success "Build completed"
else
    print_info "JAR files found. Skipping build. (Use './mvnw clean package' to rebuild)"
fi

# ============================================================
# Step 3: Start Infrastructure (Docker)
# ============================================================

echo ""
echo -e "${BLUE}============================================================${NC}"
echo -e "${BLUE}   Starting Infrastructure (Docker)${NC}"
echo -e "${BLUE}============================================================${NC}"
echo ""

print_step "Starting PostgreSQL, MongoDB, and Redis..."
docker compose up -d

print_info "Waiting for databases to initialize (10 seconds)..."
sleep 10

# Verify Docker services
if docker compose ps | grep -q "Up"; then
    print_success "Docker services started successfully"
else
    print_error "Docker services failed to start"
    exit 1
fi

# ============================================================
# Step 4: Start Eureka Server
# ============================================================

echo ""
echo -e "${BLUE}============================================================${NC}"
echo -e "${BLUE}   Starting Eureka Server (Service Discovery)${NC}"
echo -e "${BLUE}============================================================${NC}"
echo ""

if port_in_use 8761; then
    print_info "Port 8761 is already in use. Eureka may already be running."
else
    print_step "Starting Eureka Server on port 8761..."
    nohup java -jar eureka-server/target/eureka-server-0.1.0-SNAPSHOT.jar \
        > "$LOG_DIR/eureka.log" 2>&1 &
    echo $! >> "$PID_FILE"

    wait_for_service "http://localhost:8761/actuator/health" "Eureka Server"
fi

# ============================================================
# Step 5: Start Config Server
# ============================================================

echo ""
echo -e "${BLUE}============================================================${NC}"
echo -e "${BLUE}   Starting Config Server${NC}"
echo -e "${BLUE}============================================================${NC}"
echo ""

if port_in_use 8888; then
    print_info "Port 8888 is already in use. Config Server may already be running."
else
    print_step "Starting Config Server on port 8888..."
    nohup java -jar config-server/target/config-server-0.1.0-SNAPSHOT.jar \
        > "$LOG_DIR/config.log" 2>&1 &
    echo $! >> "$PID_FILE"

    sleep 5
    print_success "Config Server started"
fi

# ============================================================
# Step 6: Start API Gateway
# ============================================================

echo ""
echo -e "${BLUE}============================================================${NC}"
echo -e "${BLUE}   Starting API Gateway${NC}"
echo -e "${BLUE}============================================================${NC}"
echo ""

if port_in_use 8080; then
    print_info "Port 8080 is already in use. Gateway may already be running."
else
    print_step "Starting API Gateway on port 8080..."
    nohup java -jar gateway/target/gateway-0.1.0-SNAPSHOT.jar \
        > "$LOG_DIR/gateway.log" 2>&1 &
    echo $! >> "$PID_FILE"

    wait_for_service "http://localhost:8080/actuator/health" "API Gateway"
fi

# ============================================================
# Step 7: Start Business Services
# ============================================================

echo ""
echo -e "${BLUE}============================================================${NC}"
echo -e "${BLUE}   Starting Business Services${NC}"
echo -e "${BLUE}============================================================${NC}"
echo ""

print_step "Starting User Service..."
nohup java -jar services/user-service/target/user-service-0.1.0-SNAPSHOT.jar \
    > "$LOG_DIR/user-service.log" 2>&1 &
echo $! >> "$PID_FILE"

print_step "Starting Event Catalog Service..."
nohup java -jar services/event-catalog-service/target/event-catalog-service-0.1.0-SNAPSHOT.jar \
    > "$LOG_DIR/event-catalog.log" 2>&1 &
echo $! >> "$PID_FILE"

print_step "Starting Booking Service..."
nohup java -jar services/booking-service/target/booking-service-0.1.0-SNAPSHOT.jar \
    > "$LOG_DIR/booking-service.log" 2>&1 &
echo $! >> "$PID_FILE"

print_step "Starting Payment Service..."
nohup java -jar services/payment-service/target/payment-service-0.1.0-SNAPSHOT.jar \
    > "$LOG_DIR/payment-service.log" 2>&1 &
echo $! >> "$PID_FILE"

print_info "Waiting for services to register with Eureka (20 seconds)..."
sleep 20

# Verify services are responding
print_info "Verifying services..."
if wait_for_service "http://localhost:8080/users/ping" "User Service" && \
   wait_for_service "http://localhost:8080/events/ping" "Event Catalog Service" && \
   wait_for_service "http://localhost:8080/bookings/ping" "Booking Service" && \
   wait_for_service "http://localhost:8080/payments/ping" "Payment Service"; then
    print_success "All services are running!"
else
    print_error "Some services failed to start. Check logs in $LOG_DIR/"
fi

# ============================================================
# Step 8: Start Frontend
# ============================================================

echo ""
echo -e "${BLUE}============================================================${NC}"
echo -e "${BLUE}   Starting Frontend${NC}"
echo -e "${BLUE}============================================================${NC}"
echo ""

if [ -n "$FRONTEND_CMD" ]; then
    if port_in_use 3000; then
        print_info "Port 3000 is already in use. Frontend may already be running."
    else
        print_step "Starting frontend HTTP server on port 3000..."
        cd frontend
        nohup $FRONTEND_CMD > "../$LOG_DIR/frontend.log" 2>&1 &
        echo $! >> "../$PID_FILE"
        cd ..

        sleep 3
        print_success "Frontend server started"
    fi
fi

# ============================================================
# Final Summary
# ============================================================

echo ""
echo -e "${GREEN}============================================================${NC}"
echo -e "${GREEN}   🎉 NorthStars Event Planner is Running!${NC}"
echo -e "${GREEN}============================================================${NC}"
echo ""
echo -e "  ${BLUE}Frontend UI:${NC}       http://localhost:3000"
echo -e "  ${BLUE}API Gateway:${NC}       http://localhost:8080"
echo -e "  ${BLUE}Eureka Dashboard:${NC}  http://localhost:8761"
echo ""
echo -e "  ${YELLOW}Quick Test:${NC}"
echo -e "  curl http://localhost:8080/users/ping"
echo -e "  curl http://localhost:8080/events/ping"
echo ""
echo -e "  ${YELLOW}Logs Location:${NC} $LOG_DIR/"
echo -e "  ${YELLOW}Process IDs:${NC}   $PID_FILE"
echo ""
echo -e "  ${RED}To stop all services:${NC} Press Ctrl+C or run './stop-app.sh'"
echo ""
echo -e "${GREEN}============================================================${NC}"
echo ""

# Open browser automatically (optional)
if command_exists xdg-open; then
    print_info "Opening browser..."
    xdg-open http://localhost:3000 >/dev/null 2>&1 &
elif command_exists open; then
    print_info "Opening browser..."
    open http://localhost:3000 >/dev/null 2>&1 &
fi

# Keep script running and wait for Ctrl+C
print_info "Press Ctrl+C to stop all services..."
while true; do
    sleep 1
done
