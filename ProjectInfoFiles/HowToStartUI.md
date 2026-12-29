# How to Start NorthStars Event Planner UI

This document explains how to start the frontend UI and connect it with the backend microservices.

## Prerequisites

Before starting the UI, ensure you have:
- Docker Desktop installed and running
- Java 21 JDK installed
- Maven installed (or use the included `mvnw` wrapper)
- A modern web browser (Chrome, Firefox, Edge, Safari)

## Step 1: Start Infrastructure Services

First, start the required databases and Redis using Docker Compose:

```bash
# Navigate to project root directory
cd NorthStars_EventPlanner

# Start PostgreSQL, MongoDB, and Redis
docker compose up -d
```

This starts:
- **PostgreSQL** on port `5432` (userdb, bookingdb, paymentdb)
- **MongoDB** on port `27017` (northstars database)
- **Redis** on port `6379` (for seat holds)

Verify containers are running:
```bash
docker compose ps
```

## Step 2: Build the Project

Build all microservices:

```bash
# From project root
./mvnw clean package -DskipTests
```

On Windows:
```cmd
mvnw.cmd clean package -DskipTests
```

## Step 3: Start Backend Services

Start the services in the following order. **Each service should be started in a separate terminal.**

### 3.1 Start Eureka Server (Service Discovery)
```bash
java -jar eureka-server/target/eureka-server-0.1.0-SNAPSHOT.jar
```
- Wait until you see "Started EurekaServerApplication"
- Eureka Dashboard: http://localhost:8761

### 3.2 Start Config Server
```bash
java -jar config-server/target/config-server-0.1.0-SNAPSHOT.jar
```
- Wait until you see "Started ConfigServerApplication"
- Port: 8888

### 3.3 Start API Gateway
```bash
java -jar gateway/target/gateway-0.1.0-SNAPSHOT.jar
```
- Wait until you see "Started GatewayApplication"
- Gateway URL: http://localhost:8080

### 3.4 Start User Service
```bash
java -jar services/user-service/target/user-service-0.1.0-SNAPSHOT.jar
```
- Port: 9090
- Registers with Eureka as `user-service`

### 3.5 Start Event Catalog Service
```bash
java -jar services/event-catalog-service/target/event-catalog-service-0.1.0-SNAPSHOT.jar
```
- Port: 8082
- Registers with Eureka as `event-catalog-service`

### 3.6 Start Booking Service
```bash
java -jar services/booking-service/target/booking-service-0.1.0-SNAPSHOT.jar
```
- Port: Random (dynamic)
- Registers with Eureka as `booking-service`

### 3.7 Start Payment Service
```bash
java -jar services/payment-service/target/payment-service-0.1.0-SNAPSHOT.jar
```
- Port: Random (dynamic)
- Registers with Eureka as `payment-service`

## Step 4: Verify Services are Running

### Check Eureka Dashboard
Open http://localhost:8761 in your browser. You should see all 4 services registered:
- USER-SERVICE
- EVENT-CATALOG-SERVICE
- BOOKING-SERVICE
- PAYMENT-SERVICE

### Check Health Endpoints
Test each service through the Gateway:

```bash
curl http://localhost:8080/users/ping
# Expected: user-ok

curl http://localhost:8080/events/ping
# Expected: event-catalog-ok

curl http://localhost:8080/bookings/ping
# Expected: booking-ok

curl http://localhost:8080/payments/ping
# Expected: payment-ok
```

## Step 5: Start the Frontend UI

The frontend is a static HTML/CSS/JavaScript application that doesn't require a build step.

### Option A: Open Directly in Browser (Recommended)

Simply open the `index.html` file in your browser:

**Windows:**
```cmd
start frontend/index.html
```

**macOS:**
```bash
open frontend/index.html
```

**Linux:**
```bash
xdg-open frontend/index.html
```

Or navigate to `frontend/index.html` in your file explorer and double-click it.

### Option B: Use a Local HTTP Server (for CORS-free testing)

If you experience CORS issues, use a local HTTP server:

**Using Python 3:**
```bash
cd frontend
python -m http.server 3000
```
Then open http://localhost:3000

**Using Node.js (if installed):**
```bash
cd frontend
npx serve -p 3000
```
Then open http://localhost:3000

**Using VS Code:**
- Install the "Live Server" extension
- Right-click on `index.html` and select "Open with Live Server"

## Step 6: Using the Application

### Register a New Account
1. Click "Sign Up" in the navigation bar
2. Fill in username, email, and password
3. Click "Register"
4. You'll be automatically logged in

### Browse Events
1. The Events page shows all available events
2. Use the search bar to find events
3. Click category filters to filter by type
4. Click on an event card to see details

### Book an Event
1. Click on an event to view details
2. Click "Book Now"
3. If the event has a price, complete the payment form
4. Your booking will be confirmed

### View Your Bookings
1. Click "My Bookings" in the navigation
2. See all your bookings with their status
3. Cancel pending or confirmed bookings if needed

## Troubleshooting

### "Unable to load events" error
- Ensure all backend services are running
- Check the Eureka dashboard at http://localhost:8761
- Verify the Gateway is running on port 8080

### CORS errors in browser console
- Use a local HTTP server instead of opening the file directly
- Ensure the Gateway's CORS settings are configured

### Services not appearing in Eureka
- Wait 30 seconds for registration to complete
- Check service logs for errors
- Ensure PostgreSQL/MongoDB/Redis are running

### Login/Register not working
- Check if user-service is running and registered
- Verify PostgreSQL is running with userdb database
- Check user-service logs for errors

### Booking fails
- Ensure all 4 business services are running
- Check booking-service logs
- Verify Redis is running for seat holds

## Quick Start Script (All-in-One)

Create a script to start everything:

**Windows (start-all.bat):**
```batch
@echo off
echo Starting NorthStars Event Planner...

echo Starting Docker containers...
docker compose up -d

echo Waiting for databases...
timeout /t 10

echo Starting Eureka Server...
start "Eureka" java -jar eureka-server/target/eureka-server-0.1.0-SNAPSHOT.jar

echo Waiting for Eureka...
timeout /t 15

echo Starting Config Server...
start "Config" java -jar config-server/target/config-server-0.1.0-SNAPSHOT.jar

timeout /t 10

echo Starting Gateway...
start "Gateway" java -jar gateway/target/gateway-0.1.0-SNAPSHOT.jar

timeout /t 10

echo Starting User Service...
start "User" java -jar services/user-service/target/user-service-0.1.0-SNAPSHOT.jar

echo Starting Event Catalog Service...
start "Events" java -jar services/event-catalog-service/target/event-catalog-service-0.1.0-SNAPSHOT.jar

echo Starting Booking Service...
start "Booking" java -jar services/booking-service/target/booking-service-0.1.0-SNAPSHOT.jar

echo Starting Payment Service...
start "Payment" java -jar services/payment-service/target/payment-service-0.1.0-SNAPSHOT.jar

echo.
echo All services starting...
echo Eureka Dashboard: http://localhost:8761
echo Gateway: http://localhost:8080
echo.
echo Opening frontend...
timeout /t 20
start frontend/index.html
```

## Architecture Overview

```
                    +------------------+
                    |     Browser      |
                    |  (Frontend UI)   |
                    +--------+---------+
                             |
                             | HTTP (localhost:8080)
                             v
                    +--------+---------+
                    |   API Gateway    |
                    |   (Port 8080)    |
                    +--------+---------+
                             |
        +--------------------+--------------------+
        |                    |                    |
        v                    v                    v
+-------+-------+   +--------+-------+   +-------+-------+
| User Service  |   | Event Catalog  |   |Booking Service|
| (Port 9090)   |   | (Port 8082)    |   | (Dynamic Port)|
+-------+-------+   +--------+-------+   +-------+-------+
        |                    |                    |
        v                    v                    v
   PostgreSQL           MongoDB              PostgreSQL
    (userdb)          (northstars)          (bookingdb)
                                                 +
                                              Redis
                                         (seat holds)

                    +--------+-------+
                    |Payment Service |
                    | (Dynamic Port) |
                    +--------+-------+
                             |
                             v
                        PostgreSQL
                       (paymentdb)
```

## API Endpoints Reference

| Service | Endpoint | Method | Description |
|---------|----------|--------|-------------|
| User | /users/register | POST | Register new user |
| User | /users/login | POST | User login |
| User | /users/{id} | GET | Get user by ID |
| Events | /events | GET | List all events |
| Events | /events/{id} | GET | Get event details |
| Events | /events | POST | Create event |
| Bookings | /bookings | POST | Create booking |
| Bookings | /bookings?userId= | GET | Get user's bookings |
| Bookings | /bookings/{id}/confirm | POST | Confirm booking |
| Bookings | /bookings/{id}/cancel | POST | Cancel booking |
| Payments | /payments | POST | Create payment |
| Payments | /payments/{id} | GET | Get payment status |

---

**NorthStars Event Planner** - COMP301 Software Architecture Project, Fall 2025
