#!/bin/bash

# Quick Start Script - Windows Git Bash Compatible
# This starts all services in background

set -e

LOG_DIR="logs"
mkdir -p "$LOG_DIR"
PID_FILE="$LOG_DIR/pids.txt"
> "$PID_FILE"

echo "🚀 Starting NorthStars Event Planner..."
echo ""

# Start Eureka
echo "📡 Starting Eureka Server (port 8761)..."
nohup java -jar eureka-server/target/eureka-server-0.1.0-SNAPSHOT.jar > "$LOG_DIR/eureka.log" 2>&1 &
echo $! >> "$PID_FILE"
echo "   Waiting 25 seconds for Eureka to start..."
sleep 25

# Start Config Server
echo "⚙️  Starting Config Server (port 8888)..."
nohup java -jar config-server/target/config-server-0.1.0-SNAPSHOT.jar > "$LOG_DIR/config.log" 2>&1 &
echo $! >> "$PID_FILE"
sleep 10

# Start Gateway
echo "🌐 Starting API Gateway (port 8080)..."
nohup java -jar gateway/target/gateway-0.1.0-SNAPSHOT.jar > "$LOG_DIR/gateway.log" 2>&1 &
echo $! >> "$PID_FILE"
echo "   Waiting 20 seconds for Gateway..."
sleep 20

# Start User Service
echo "👤 Starting User Service..."
nohup java -jar services/user-service/target/user-service-0.1.0-SNAPSHOT.jar > "$LOG_DIR/user-service.log" 2>&1 &
echo $! >> "$PID_FILE"
sleep 5

# Start Event Catalog
echo "🎉 Starting Event Catalog Service..."
nohup java -jar services/event-catalog-service/target/event-catalog-service-0.1.0-SNAPSHOT.jar > "$LOG_DIR/event-catalog.log" 2>&1 &
echo $! >> "$PID_FILE"
sleep 5

# Start Booking Service
echo "📅 Starting Booking Service..."
nohup java -jar services/booking-service/target/booking-service-0.1.0-SNAPSHOT.jar > "$LOG_DIR/booking-service.log" 2>&1 &
echo $! >> "$PID_FILE"
sleep 5

# Start Payment Service
echo "💳 Starting Payment Service..."
nohup java -jar services/payment-service/target/payment-service-0.1.0-SNAPSHOT.jar > "$LOG_DIR/payment-service.log" 2>&1 &
echo $! >> "$PID_FILE"

echo ""
echo "⏳ Waiting 20 seconds for services to register with Eureka..."
sleep 20

# Test services
echo ""
echo "🔍 Testing services..."
echo ""

if curl -s http://localhost:8080/users/ping | grep -q "user-ok"; then
    echo "✅ User Service: OK"
else
    echo "❌ User Service: FAILED"
fi

if curl -s http://localhost:8080/events/ping | grep -q "event-catalog-ok"; then
    echo "✅ Event Catalog Service: OK"
else
    echo "❌ Event Catalog Service: FAILED"
fi

if curl -s http://localhost:8080/bookings/ping | grep -q "booking-ok"; then
    echo "✅ Booking Service: OK"
else
    echo "❌ Booking Service: FAILED"
fi

if curl -s http://localhost:8080/payments/ping | grep -q "payment-ok"; then
    echo "✅ Payment Service: OK"
else
    echo "❌ Payment Service: FAILED"
fi

echo ""
echo "✨ All services started!"
echo ""
echo "🌐 Frontend:  http://localhost:3000"
echo "🔧 Gateway:   http://localhost:8080"
echo "📊 Eureka:    http://localhost:8761"
echo ""
echo "📝 Logs saved to: $LOG_DIR/"
echo "🛑 To stop: ./stop-app.sh"
echo ""
