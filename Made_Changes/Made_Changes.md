# Made Changes - Service Dependencies and Configurations

**Date**: 2025-12-06
**Project**: NorthStars Event Planner
**Based on**: EventPlanner_System_Design_Draft.md

---

## Overview

This document describes the changes made to configure the four microservices (booking-service, event-catalog-service, payment-service, and user-service) according to the system design draft. Each service has been configured with appropriate dependencies, environment variables, and inter-service communication capabilities.

---

## 1. Booking Service

### 1.1 Dependencies Added (`pom.xml`)

Added Spring Cloud OpenFeign for inter-service communication:

```xml
<dependency>
  <groupId>org.springframework.cloud</groupId>
  <artifactId>spring-cloud-starter-openfeign</artifactId>
</dependency>
```

**Existing Dependencies**:
- `spring-boot-starter-web` - REST API endpoints
- `spring-boot-starter-data-jpa` - PostgreSQL integration
- `postgresql` - PostgreSQL driver
- `spring-boot-starter-data-redis` - Redis for seat holds
- `spring-cloud-starter-netflix-eureka-client` - Service discovery

### 1.2 Configuration (`application.yml`)

**Database Configuration**:
- PostgreSQL: `bookingdb`
- Redis: Seat hold management with configurable TTL
- Environment-aware with fallback to localhost defaults

**Feign Client Configuration**:
- `event-catalog-service`: Validate event status and capacity
- `payment-service`: Verify payment status before confirming bookings
- Timeout: 5000ms for both connect and read

**Environment Variables**:
| Variable | Default | Purpose |
|----------|---------|---------|
| `DB_HOST` | localhost | PostgreSQL host |
| `DB_PORT` | 5432 | PostgreSQL port |
| `DB_NAME` | bookingdb | Database name |
| `DB_USER` | user | Database username |
| `DB_PASSWORD` | password | Database password |
| `REDIS_HOST` | localhost | Redis host |
| `REDIS_PORT` | 6379 | Redis port |
| `EVENT_CATALOG_URL` | (empty) | Event Catalog Service URL override |
| `PAYMENT_SERVICE_URL` | (empty) | Payment Service URL override |
| `EUREKA_URI` | http://localhost:8761/eureka/ | Eureka server URL |
| `PORT` | 0 | Server port (0 = random) |

**Custom Configurations**:
```yaml
booking:
  seat-hold-ttl-minutes: 10          # Seat reservation timeout
  capacity-check-enabled: true        # Enable capacity validation
```

### 1.3 Inter-Service Communication

**Outbound**:
- **Event Catalog Service**: Synchronous HTTP calls via Feign to validate event existence, status (PUBLISHED), and available capacity
- **Payment Service**: Synchronous HTTP calls via Feign to verify payment status during booking confirmation

**Inbound**:
- **Payment Service**: Receives webhook callbacks for async payment result notifications (to be implemented)

**Flow Example** (from System Design §14.2):
1. User creates booking → Booking validates event with Event Catalog
2. User pays → Payment processes
3. User confirms booking → Booking verifies payment status with Payment Service
4. Booking confirms → Updates status to CONFIRMED, decrements capacity, releases Redis hold

---

## 2. Event Catalog Service

### 2.1 Dependencies

**Existing Dependencies** (no changes needed):
- `spring-boot-starter-web` - REST API endpoints
- `spring-boot-starter-data-mongodb` - MongoDB integration
- `spring-cloud-starter-netflix-eureka-client` - Service discovery

### 2.2 Configuration (`application.yml`)

**Database Configuration**:
- MongoDB: `northstars` database
- Auto-index creation enabled for performance

**Environment Variables**:
| Variable | Default | Purpose |
|----------|---------|---------|
| `MONGODB_URI` | mongodb://localhost:27017/northstars | MongoDB connection string |
| `EUREKA_URI` | http://localhost:8761/eureka/ | Eureka server URL |
| `PORT` | 0 | Server port (0 = random) |

**Custom Configurations**:
```yaml
event:
  pagination:
    default-page-size: 20
    max-page-size: 100
  cache:
    ttl-minutes: 5                    # Cache duration for event listings
```

### 2.3 Inter-Service Communication

**Outbound**: None (passive service)

**Inbound**:
- **Booking Service**: Receives requests to validate event status and capacity
- **API Gateway**: Handles public event browsing and organizer event management

**API Endpoints** (from System Design §6.2):
- `GET /events` - List events with filtering (category, date range)
- `GET /events/{id}` - Get event details
- `POST /events` - Create event (ORGANIZER role)
- `PATCH /events/{id}` - Update event
- `POST /events/{id}/publish` - Publish event

---

## 3. Payment Service

### 3.1 Dependencies Added (`pom.xml`)

Added database support and Feign client:

```xml
<dependency>
  <groupId>org.springframework.boot</groupId>
  <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>
<dependency>
  <groupId>org.postgresql</groupId>
  <artifactId>postgresql</artifactId>
  <scope>runtime</scope>
</dependency>
<dependency>
  <groupId>org.springframework.cloud</groupId>
  <artifactId>spring-cloud-starter-openfeign</artifactId>
</dependency>
```

**Existing Dependencies**:
- `spring-boot-starter-web` - REST API endpoints
- `spring-cloud-starter-netflix-eureka-client` - Service discovery

### 3.2 Configuration (`application.yml`)

**Database Configuration**:
- PostgreSQL: `paymentdb` (for transaction history)

**Feign Client Configuration**:
- `booking-service`: Send webhook callbacks for payment results
- Timeout: 5000ms for both connect and read

**Environment Variables**:
| Variable | Default | Purpose |
|----------|---------|---------|
| `DB_HOST` | localhost | PostgreSQL host |
| `DB_PORT` | 5432 | PostgreSQL port |
| `DB_NAME` | paymentdb | Database name |
| `DB_USER` | user | Database username |
| `DB_PASSWORD` | password | Database password |
| `BOOKING_SERVICE_URL` | (empty) | Booking Service URL override |
| `WEBHOOK_BASE_URL` | http://localhost:8080 | Base URL for webhooks |
| `EUREKA_URI` | http://localhost:8761/eureka/ | Eureka server URL |
| `PORT` | 0 | Server port (0 = random) |

**Custom Configurations**:
```yaml
payment:
  provider:
    type: stub                        # Stub implementation for Phase 1
    callback-retry-max-attempts: 3    # Retry webhook on failure
    callback-retry-delay-ms: 1000     # Delay between retries
  webhook:
    base-url: ${WEBHOOK_BASE_URL}
  default-currency: TRY               # Turkish Lira
```

### 3.3 Inter-Service Communication

**Outbound**:
- **Booking Service**: Asynchronous webhook callbacks to notify payment results (recommended pattern from System Design §15.3)
  - Endpoint: `POST /internal/bookings/{id}/payment-callback`
  - Payload: `{ "paymentId": "...", "status": "SUCCEEDED|FAILED" }`
  - Retry mechanism with exponential backoff

**Inbound**:
- **Booking Service**: Receives synchronous payment status queries (Phase 1 fallback)
- **API Gateway**: Handles payment creation requests from users

**API Endpoints** (from System Design §6.4):
- `POST /payments` - Create payment (returns SUCCEEDED in stub)
- `GET /payments/{id}` - Get payment status

**Data Model** (from System Design §5.4):
```sql
Payment:
  - id: UUID
  - booking_id: UUID
  - amount: decimal
  - currency: string (default TRY)
  - status: PENDING | SUCCEEDED | FAILED | REFUNDED
  - provider_ref: string (future)
  - created_at: timestamp
```

---

## 4. User Service

### 4.1 Dependencies

**Existing Dependencies** (no changes needed):
- `spring-boot-starter-web` - REST API endpoints
- `spring-boot-starter-validation` - Input validation
- `spring-boot-starter-data-jpa` - PostgreSQL integration
- `postgresql` - PostgreSQL driver
- `spring-cloud-starter-netflix-eureka-client` - Service discovery

### 4.2 Configuration (`application.yml`)

**Database Configuration**:
- PostgreSQL: `userdb`

**Environment Variables**:
| Variable | Default | Purpose |
|----------|---------|---------|
| `DB_HOST` | localhost | PostgreSQL host |
| `DB_PORT` | 5432 | PostgreSQL port |
| `DB_NAME` | userdb | Database name |
| `DB_USER` | user | Database username |
| `DB_PASSWORD` | password | Database password |
| `JWT_SECRET` | northstars-event-planner-secret-key... | JWT signing secret (MUST change in production) |
| `JWT_EXPIRATION_MS` | 3600000 | JWT expiration (1 hour) |
| `EUREKA_URI` | http://localhost:8761/eureka/ | Eureka server URL |
| `PORT` | 0 | Server port (0 = random) |

**Custom Configurations**:
```yaml
jwt:
  secret: ${JWT_SECRET}
  expiration-ms: 3600000              # 1 hour

user:
  password:
    bcrypt-strength: 10               # BCrypt hashing rounds
  validation:
    username-min-length: 3
    username-max-length: 50
    password-min-length: 8
```

### 4.3 Inter-Service Communication

**Outbound**: None (passive service)

**Inbound**:
- **API Gateway**: Handles user registration, login, and profile requests
- **All Services**: JWT validation (tokens propagated via Gateway)

**API Endpoints** (from System Design §6.1):
- `POST /users/register` - User registration
- `POST /users/login` - Authentication (returns JWT)
- `GET /users/me` - Get current user profile (Auth: Bearer)
- `GET /users/{id}` - Get user by ID (Auth: ADMIN or self)

**Data Model** (from System Design §5.1):
```sql
User:
  - id: UUID
  - username: string (unique)
  - email: string (unique)
  - password_hash: string
  - roles: string (comma-separated: USER, ORGANIZER, ADMIN)
  - created_at: timestamp
```

---

## 5. Inter-Service Communication Summary

### 5.1 Communication Matrix

| Source Service | Target Service | Method | Purpose | Type |
|----------------|----------------|--------|---------|------|
| Booking | Event Catalog | Feign HTTP | Validate event & capacity | Sync |
| Booking | Payment | Feign HTTP | Verify payment status | Sync |
| Payment | Booking | Webhook HTTP | Notify payment result | Async |
| All Services | Eureka | HTTP | Service registration | Sync |
| Gateway | All Services | Load-balanced HTTP | Route requests | Sync |

### 5.2 Service Discovery

All services register with Eureka using:
```yaml
eureka:
  client:
    service-url:
      defaultZone: ${EUREKA_URI}
    fetch-registry: true
    register-with-eureka: true
  instance:
    prefer-ip-address: true
    lease-renewal-interval-in-seconds: 30
```

Feign clients resolve service URLs automatically via Eureka (e.g., `lb://booking-service`).

### 5.3 Gateway Routing (Existing)

From `gateway/src/main/resources/application.yml`:
- `/users/**` → `lb://user-service`
- `/events/**` → `lb://event-catalog-service`
- `/bookings/**` → `lb://booking-service`
- `/payments/**` → `lb://payment-service`

---

## 6. Database Setup

### 6.1 PostgreSQL Databases

Three databases required (from `docker-compose.yml`):
1. **userdb** - User accounts and authentication
2. **bookingdb** - Bookings and capacity management
3. **paymentdb** - Payment transactions (newly added)

### 6.2 MongoDB Database

- **northstars** - Event catalog with collections:
  - `events` - Event documents

### 6.3 Redis

- **Purpose**: Temporary seat holds for PENDING bookings
- **TTL**: 10 minutes (configurable via `booking.seat-hold-ttl-minutes`)
- **Key Pattern**: `hold:evt-{eventId}:{userId}`

---

## 7. Deployment Considerations

### 7.1 Local Development

All services use environment variable defaults suitable for local Docker Compose setup:
- PostgreSQL: `localhost:5432`
- MongoDB: `localhost:27017`
- Redis: `localhost:6379`
- Eureka: `localhost:8761`

### 7.2 Production (Render)

Set environment variables in Render dashboard:
- `SPRING_PROFILES_ACTIVE=prod`
- Database URLs from Render-provisioned services
- `EUREKA_URI` pointing to deployed Eureka instance
- `JWT_SECRET` with strong random value
- `WEBHOOK_BASE_URL` with public Gateway URL

### 7.3 Security Notes

**IMPORTANT**: Change these defaults in production:
- `JWT_SECRET` - Use strong random 256-bit key
- Database passwords - Use Render's generated secrets
- API Gateway should validate JWT and enforce authorization

---

## 8. Next Steps

Based on System Design §12 (Open Items):

1. ✅ Configure service dependencies and environment variables
2. ⬜ Implement JWT authentication in User Service
3. ⬜ Implement Feign clients in Booking Service
4. ⬜ Implement Event CRUD in Event Catalog Service
5. ⬜ Implement Booking domain logic with Redis holds
6. ⬜ Implement Payment stub endpoints
7. ⬜ Implement webhook callback from Payment to Booking
8. ⬜ Add DTOs, mappers, and validation
9. ⬜ Add comprehensive tests
10. ⬜ Deploy to Render

---

## 9. Testing the Configuration

### 9.1 Verify Service Registration

```bash
# Start all services
docker-compose up -d
java -jar eureka-server/target/*.jar
java -jar config-server/target/*.jar
java -jar gateway/target/*.jar
java -jar services/user-service/target/*.jar
java -jar services/event-catalog-service/target/*.jar
java -jar services/booking-service/target/*.jar
java -jar services/payment-service/target/*.jar

# Check Eureka Dashboard
http://localhost:8761
```

### 9.2 Verify Gateway Routing

```bash
curl http://localhost:8080/users/ping
curl http://localhost:8080/events/ping
curl http://localhost:8080/bookings/ping
curl http://localhost:8080/payments/ping
```

### 9.3 Verify Database Connections

Check service logs for successful database connections:
- User Service → `userdb`
- Booking Service → `bookingdb` and Redis
- Payment Service → `paymentdb`
- Event Catalog Service → MongoDB `northstars`

---

## 10. Configuration Files Summary

| Service | Configuration File | Key Changes |
|---------|-------------------|-------------|
| Booking | `services/booking-service/src/main/resources/application.yml` | Added Feign clients, Redis config, environment variables |
| Booking | `services/booking-service/pom.xml` | Added OpenFeign dependency |
| Event Catalog | `services/event-catalog-service/src/main/resources/application.yml` | Added pagination, cache config, environment variables |
| Payment | `services/payment-service/src/main/resources/application.yml` | Added database, Feign client, webhook config, environment variables |
| Payment | `services/payment-service/pom.xml` | Added JPA, PostgreSQL, OpenFeign dependencies |
| User | `services/user-service/src/main/resources/application.yml` | Added JWT config, validation rules, environment variables |

---

## Appendix A: Environment Variables Reference

### Complete List for All Services

```bash
# Common
EUREKA_URI=http://localhost:8761/eureka/
PORT=0

# User Service
DB_HOST=localhost
DB_PORT=5432
DB_NAME=userdb
DB_USER=user
DB_PASSWORD=password
JWT_SECRET=your-secret-key-here
JWT_EXPIRATION_MS=3600000

# Event Catalog Service
MONGODB_URI=mongodb://localhost:27017/northstars

# Booking Service
DB_HOST=localhost
DB_PORT=5432
DB_NAME=bookingdb
DB_USER=user
DB_PASSWORD=password
REDIS_HOST=localhost
REDIS_PORT=6379
EVENT_CATALOG_URL=
PAYMENT_SERVICE_URL=

# Payment Service
DB_HOST=localhost
DB_PORT=5432
DB_NAME=paymentdb
DB_USER=user
DB_PASSWORD=password
BOOKING_SERVICE_URL=
WEBHOOK_BASE_URL=http://localhost:8080
```

---

## Appendix B: Data Flow Example

**Scenario**: User books an event and pays

1. **Browse Events**
   - User → Gateway → Event Catalog: `GET /events`
   - Response: List of published events

2. **Create Booking**
   - User → Gateway → Booking: `POST /bookings { eventId }`
   - Booking → Event Catalog: Validate event (Feign)
   - Booking → Redis: Create seat hold (TTL 10 min)
   - Response: Booking with status `PENDING`

3. **Process Payment**
   - User → Gateway → Payment: `POST /payments { bookingId, amount }`
   - Payment → Database: Store payment record
   - Response: Payment with status `SUCCEEDED` (stub)

4. **Confirm Booking**
   - User → Gateway → Booking: `POST /bookings/{id}/confirm`
   - Booking → Payment: Verify payment status (Feign)
   - Booking → Redis: Delete seat hold
   - Booking → Database: Update status to `CONFIRMED`, decrement capacity
   - Response: Confirmed booking

**Alternative (Async)**: Payment calls webhook on Booking automatically after processing (future enhancement).

---

**End of Document**
