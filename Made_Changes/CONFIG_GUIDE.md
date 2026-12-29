# Configuration Guide - NorthStars Event Planner

## Overview

This project uses a **centralized configuration approach** with Spring Cloud Config Server. All microservices can fetch their configuration from a central repository.

## Configuration Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                    Config Server (8888)                      │
│  ┌─────────────────────────────────────────────────────┐   │
│  │            config-repo/ (file-based)                 │   │
│  │  ├── application.yml     (common config)            │   │
│  │  ├── user-service.yml                               │   │
│  │  ├── event-catalog-service.yml                      │   │
│  │  ├── booking-service.yml                            │   │
│  │  ├── payment-service.yml                            │   │
│  │  └── api-gateway.yml                                │   │
│  └─────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
                            ↓
        ┌───────────────────┼───────────────────┐
        ↓                   ↓                   ↓
   ┌─────────┐        ┌──────────┐       ┌──────────┐
   │ User    │        │ Event    │       │ Booking  │
   │ Service │        │ Catalog  │       │ Service  │
   └─────────┘        └──────────┘       └──────────┘
```

## Configuration Files

### 1. config-repo/application.yml
**Purpose**: Shared configuration for all microservices
**Contains**:
- Common Eureka client settings
- Common actuator endpoints
- Shared logging patterns
- JWT secret configuration
- CORS settings

### 2. Service-Specific Configurations

#### config-repo/user-service.yml
- PostgreSQL database connection (`userdb`)
- User validation rules
- Password encryption settings
- Account lockout configuration

#### config-repo/event-catalog-service.yml
- MongoDB connection
- Pagination settings
- Event capacity limits
- Cache configuration

#### config-repo/booking-service.yml
- PostgreSQL database connection (`bookingdb`)
- Redis connection (for seat holds)
- OpenFeign clients (Event Catalog, Payment)
- Seat hold TTL settings

#### config-repo/payment-service.yml
- PostgreSQL database connection (`paymentdb`)
- OpenFeign client (Booking Service)
- Payment provider settings
- Async callback retry configuration

#### config-repo/api-gateway.yml
- Gateway routes to all services
- Circuit breaker configuration
- Retry policies
- CORS settings

### 3. Infrastructure Services

#### eureka-server/src/main/resources/application.yml
- Service registry configuration
- Self-preservation settings
- Response cache configuration

#### config-server/src/main/resources/application.yml
- Config repository location
- Native vs Git profile selection
- Eureka integration (optional)

#### gateway/src/main/resources/application.yml
- Local gateway configuration
- Minimal routing rules
- Config server client settings

## Configuration Hierarchy

Spring Cloud Config follows this property resolution order (highest priority first):

1. **Environment variables** (OS level)
2. **Service-specific config** (e.g., `user-service.yml`)
3. **Common config** (`application.yml` in config-repo)
4. **Local application.yml** (in service's resources folder)
5. **Default values** (hardcoded in code)

## Environment Variables

All services support environment variable overrides. See `.env.example` for a complete list.

### Critical Environment Variables

```bash
# Database
DB_HOST=localhost
DB_PORT=5432
DB_USER=user
DB_PASSWORD=password

# MongoDB
MONGODB_URI=mongodb://localhost:27017/northstars

# Redis
REDIS_HOST=localhost
REDIS_PORT=6379

# Eureka
EUREKA_URI=http://localhost:8761/eureka/

# JWT Secret (CHANGE IN PRODUCTION!)
JWT_SECRET=your-secret-key-must-be-at-least-256-bits

# CORS
CORS_ALLOWED_ORIGINS=http://localhost:3000,http://localhost:8080
```

## Usage Patterns

### Pattern 1: Local Development (without Config Server)

Each service uses its local `application.yml`:

```bash
# Start infrastructure
docker compose up -d

# Start services (each in separate terminal)
cd eureka-server && mvn spring-boot:run
cd gateway && mvn spring-boot:run
cd services/user-service && mvn spring-boot:run
# etc...
```

**Config flow**: Service → Local application.yml → Environment variables

### Pattern 2: With Config Server (recommended)

```bash
# 1. Start infrastructure
docker compose up -d

# 2. Start Config Server
cd config-server && mvn spring-boot:run

# 3. Start Eureka Server
cd eureka-server && mvn spring-boot:run

# 4. Start services with config server enabled
cd services/user-service
CONFIG_SERVER_ENABLED=true mvn spring-boot:run
```

**Config flow**: Service → Config Server → config-repo/{service}.yml → application.yml → Environment variables

### Pattern 3: Production (Render)

Each service deployed independently with environment variables:

```yaml
# render-user.yaml
services:
  - type: web
    name: user-service
    env: java
    buildCommand: ./mvnw clean package -pl services/user-service -DskipTests
    startCommand: java -jar services/user-service/target/*.jar
    envVars:
      - key: SPRING_PROFILES_ACTIVE
        value: prod
      - key: DB_HOST
        value: your-db-host
      - key: EUREKA_URI
        value: https://eureka.onrender.com/eureka/
```

## Config Server Profiles

### Native Profile (default)
Reads configuration from local filesystem (`config-repo/` directory).

```yaml
spring:
  profiles:
    active: native
  cloud:
    config:
      server:
        native:
          search-locations: file:../config-repo
```

### Git Profile (alternative)
Reads configuration from Git repository:

```yaml
spring:
  profiles:
    active: git
  cloud:
    config:
      server:
        git:
          uri: https://github.com/your-org/config-repo.git
          default-label: main
```

To use Git profile:
```bash
CONFIG_PROFILE=git \
CONFIG_GIT_URI=https://github.com/your-org/config-repo.git \
mvn spring-boot:run -pl config-server
```

## Dynamic Configuration Refresh

Config Server supports dynamic refresh without service restart:

1. Update configuration in `config-repo/`
2. Call refresh endpoint:

```bash
curl -X POST http://localhost:8080/actuator/refresh
```

**Note**: Only `@RefreshScope` annotated beans will be refreshed.

## Configuration Best Practices

### 1. Security
- ❌ Never commit secrets to Git
- ✅ Use environment variables for sensitive data
- ✅ Rotate JWT secrets regularly
- ✅ Use different secrets for dev/prod

### 2. Database Connections
- Use connection pooling (HikariCP)
- Set appropriate pool sizes based on load
- Configure timeouts to prevent hanging connections

### 3. Eureka Settings
- Set `lease-renewal-interval-in-seconds: 30` for faster detection
- Enable `prefer-ip-address: true` for Docker/Kubernetes
- Adjust `renewal-percent-threshold` based on cluster size

### 4. Circuit Breakers
- Configure timeouts shorter than HTTP client timeouts
- Set failure thresholds based on expected error rates
- Test fallback mechanisms

### 5. Logging
- Use DEBUG level only in development
- Set INFO or WARN in production
- Aggregate logs to centralized system (ELK, Splunk)

## Troubleshooting

### Service can't connect to Config Server

**Symptoms**: Service fails to start with "Could not resolve placeholder"

**Solutions**:
1. Check Config Server is running: `curl http://localhost:8888/actuator/health`
2. Verify config file exists: `ls config-repo/{service-name}.yml`
3. Check Config Server logs for errors
4. Try disabling Config Server: `CONFIG_SERVER_ENABLED=false mvn spring-boot:run`

### Service can't register with Eureka

**Symptoms**: Service starts but not visible in Eureka dashboard

**Solutions**:
1. Check Eureka is running: `http://localhost:8761`
2. Verify `eureka.client.register-with-eureka=true`
3. Check network connectivity
4. Review Eureka logs for registration errors

### Gateway can't route to services

**Symptoms**: 503 Service Unavailable or 404 Not Found

**Solutions**:
1. Check service is registered in Eureka
2. Verify route configuration in `api-gateway.yml`
3. Check service `spring.application.name` matches route URI
4. Review Gateway actuator routes: `http://localhost:8080/actuator/gateway/routes`

## Configuration Reference

For complete configuration options, see:
- [Spring Cloud Config Documentation](https://docs.spring.io/spring-cloud-config/docs/current/reference/html/)
- [Eureka Configuration](https://cloud.spring.io/spring-cloud-netflix/reference/html/#service-discovery-eureka-clients)
- [Spring Cloud Gateway](https://docs.spring.io/spring-cloud-gateway/docs/current/reference/html/)

## Configuration Checklist

Before deployment:

- [ ] Copy `.env.example` to `.env` and fill in values
- [ ] Update JWT secret to a strong random value
- [ ] Configure production database URLs
- [ ] Set `SPRING_PROFILES_ACTIVE=prod`
- [ ] Verify all services can reach Eureka
- [ ] Test Config Server endpoints
- [ ] Validate Gateway routes
- [ ] Enable HTTPS in production
- [ ] Configure monitoring and alerting
- [ ] Set up log aggregation
