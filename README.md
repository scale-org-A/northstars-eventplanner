# NorthStars Event Planner

Microservices-based event planning and booking platform built with Spring Boot and Spring Cloud.

## Architecture

- **Eureka Server** (8761): Service discovery
- **Config Server** (8888): Centralized configuration
- **API Gateway** (8080): Single entry point with routing
- **User Service**: User management and authentication (PostgreSQL)
- **Event Catalog Service**: Event catalog management (MongoDB)
- **Booking Service**: Booking management with capacity control (PostgreSQL + Redis)
- **Payment Service**: Payment processing (stub for integration)

## Prerequisites

- Java 21+
- Maven 3.9+
- Docker & Docker Compose

## Quick Start (Local Development)

### 1. Start Infrastructure

```bash
docker compose up -d
```

This starts:
- PostgreSQL (port 5432) with `userdb` and `bookingdb`
- MongoDB (port 27017) with `northstars` database
- Redis (port 6379)

### 2. Build All Modules

```bash
./mvnw clean package -DskipTests
```

### 3. Start Services (in separate terminals)

```bash
# Terminal 1 - Eureka Server
java -jar eureka-server/target/*.jar

# Terminal 2 - Config Server
java -jar config-server/target/*.jar

# Terminal 3 - API Gateway (wait for Eureka to be ready)
java -jar gateway/target/*.jar

# Terminal 4 - User Service
java -jar services/user-service/target/*.jar

# Terminal 5 - Event Catalog Service
java -jar services/event-catalog-service/target/*.jar

# Terminal 6 - Booking Service
java -jar services/booking-service/target/*.jar

# Terminal 7 - Payment Service
java -jar services/payment-service/target/*.jar
```

### 4. Verify Services

```bash
# Check Eureka Dashboard
http://localhost:8761

# Ping endpoints via Gateway
curl http://localhost:8080/users/ping
curl http://localhost:8080/events/ping
curl http://localhost:8080/bookings/ping
curl http://localhost:8080/payments/ping
```

## Project Structure

```
northstars-eventplanner/
├── config-repo/              # Config Server backing files
├── docker/                   # Docker init scripts
│   └── initdb/
│       ├── postgres-init.sql
│       ├── mongo-init.js
│       └── events.json
├── eureka-server/            # Service Discovery
├── config-server/            # Configuration Server
├── gateway/                  # API Gateway
├── services/
│   ├── user-service/
│   ├── event-catalog-service/
│   ├── booking-service/
│   └── payment-service/
├── scripts/                  # Helper scripts
├── docker-compose.yml
├── .env
└── render-*.yaml            # Render deployment configs
```

## Render Deployment

Each service has a dedicated `render-*.yaml` file:
- `render-eureka.yaml`
- `render-config.yaml`
- `render-gateway.yaml`
- `render-user.yaml`
- `render-event.yaml`
- `render-booking.yaml`
- `render-payment.yaml`

Deploy each service separately on Render using the respective YAML file.

## Environment Variables

See `.env` file for local development defaults.

For production (Render), set:
- `SPRING_PROFILES_ACTIVE=prod`
- Database connection strings (DATABASE_URL, MONGODB_URI)
- Redis connection (REDIS_HOST, REDIS_PORT)
- Eureka server URLs

## API Endpoints (via Gateway)

All requests go through the API Gateway at `http://localhost:8080`:

### User Service
- `GET /users/ping` - Health check
- (More endpoints to be implemented)

### Event Catalog Service
- `GET /events/ping` - Health check
- (More endpoints to be implemented)

### Booking Service
- `GET /bookings/ping` - Health check
- (More endpoints to be implemented)

### Payment Service
- `GET /payments/ping` - Health check
- (More endpoints to be implemented)

## Technology Stack

- **Spring Boot** 3.3.4
- **Spring Cloud** 2024.0.3
- **Java** 21
- **PostgreSQL** 16
- **MongoDB** 7
- **Redis** 7.2
- **Netflix Eureka** (Service Discovery)
- **Spring Cloud Gateway** (API Gateway)
- **Spring Cloud Config** (Configuration Management)

## Next Steps

1. ✅ Basic infrastructure setup
2. ⬜ Implement User authentication (JWT)
3. ⬜ Implement Event CRUD operations (title, category, date, location, capacity)
4. ⬜ Implement Booking flow with capacity management and seat availability
5. ✅ Add Payment Service (stub) and prepare for transaction history storage
6. ⬜ Add comprehensive tests
7. ⬜ Deploy to Render

## Team

**North Stars** - COMP301 Software Architectures and Tools (Fall 2025)
