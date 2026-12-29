# 🚀 NorthStars Event Planner - Startup Guide

**Quick Start:** Run `start-app.sh` (Linux/Mac) or `start-app.bat` (Windows) to start everything!

---

## 📋 Prerequisites

Before running the application, ensure you have:

- ✅ **Docker Desktop** installed and running
- ✅ **Java 21** or higher installed
- ✅ **Python 3** or **Node.js** (for frontend HTTP server)
- ✅ **Maven** (included as mvnw/mvnw.cmd)

---

## 🚀 Quick Start

### Linux / Mac

```bash
# Start everything
./start-app.sh

# Stop everything
./stop-app.sh
```

### Windows

```cmd
# Start everything
start-app.bat

# Stop everything
stop-app.bat
```

---

## 📝 What the Scripts Do

### Start Script (`start-app.sh` / `start-app.bat`)

1. **Checks Prerequisites**
   - Docker installed and running
   - Java installed
   - Maven wrapper available

2. **Builds Project** (if needed)
   - Skips if JAR files already exist
   - Compiles all services with `./mvnw clean package -DskipTests`

3. **Starts Infrastructure** (Docker)
   - PostgreSQL (port 5432)
   - MongoDB (port 27017)
   - Redis (port 6379)
   - Waits 10 seconds for initialization

4. **Starts Eureka Server** (port 8761)
   - Service discovery
   - Waits 20 seconds for startup

5. **Starts Config Server** (port 8888)
   - Centralized configuration
   - Waits 10 seconds

6. **Starts API Gateway** (port 8080)
   - Single entry point for all services
   - Waits 15 seconds and verifies health

7. **Starts Business Services**
   - User Service
   - Event Catalog Service
   - Booking Service
   - Payment Service
   - Waits 25 seconds for Eureka registration

8. **Starts Frontend Server** (port 3000)
   - Uses Python HTTP server (preferred)
   - Falls back to npx http-server
   - Opens browser automatically

9. **Opens Browser**
   - Frontend: http://localhost:3000
   - Eureka Dashboard: http://localhost:8761

### Stop Script (`stop-app.sh` / `stop-app.bat`)

- Stops all Java services (reads from `logs/pids.txt`)
- Stops Docker containers (`docker compose down`)
- Cleans up processes

---

## 🔍 Verification

After starting, verify all services are running:

### Check Eureka Dashboard
```
http://localhost:8761
```
You should see all 4 services registered:
- USER-SERVICE
- EVENT-CATALOG-SERVICE
- BOOKING-SERVICE
- PAYMENT-SERVICE

### Test API Endpoints
```bash
# User Service
curl http://localhost:8080/users/ping
# Expected: user-ok

# Event Catalog Service
curl http://localhost:8080/events/ping
# Expected: event-catalog-ok

# Booking Service
curl http://localhost:8080/bookings/ping
# Expected: booking-ok

# Payment Service
curl http://localhost:8080/payments/ping
# Expected: payment-ok
```

### Check Frontend
```
http://localhost:3000
```
You should see the NorthStars Event Planner homepage.

---

## 📊 Service Ports

| Service | Port | URL |
|---------|------|-----|
| **Frontend** | 3000 | http://localhost:3000 |
| **API Gateway** | 8080 | http://localhost:8080 |
| **Eureka Server** | 8761 | http://localhost:8761 |
| **Config Server** | 8888 | http://localhost:8888 |
| **User Service** | Random | Via Gateway |
| **Event Catalog** | Random | Via Gateway |
| **Booking Service** | Random | Via Gateway |
| **Payment Service** | Random | Via Gateway |
| **PostgreSQL** | 5432 | localhost:5432 |
| **MongoDB** | 27017 | localhost:27017 |
| **Redis** | 6379 | localhost:6379 |

> **Note:** Business services use random ports and register with Eureka. Access them via the Gateway at port 8080.

---

## 📁 Log Files

All service logs are saved in the `logs/` directory:

```
logs/
├── eureka.log              # Eureka Server logs
├── config.log              # Config Server logs
├── gateway.log             # API Gateway logs
├── user-service.log        # User Service logs
├── event-catalog.log       # Event Catalog Service logs
├── booking-service.log     # Booking Service logs
├── payment-service.log     # Payment Service logs
├── frontend.log            # Frontend server logs (bash only)
└── pids.txt                # Process IDs (bash only)
```

### View Logs in Real-Time

**Linux/Mac:**
```bash
# View all logs
tail -f logs/*.log

# View specific service
tail -f logs/user-service.log
```

**Windows:**
```cmd
# View in separate command windows
# Each service has its own window showing live logs
```

---

## 🛠️ Manual Start (if scripts don't work)

### 1. Start Docker
```bash
docker compose up -d
```

### 2. Build Project
```bash
./mvnw clean package -DskipTests
```

### 3. Start Services (separate terminals)

**Terminal 1: Eureka**
```bash
java -jar eureka-server/target/eureka-server-0.1.0-SNAPSHOT.jar
```

**Terminal 2: Config Server**
```bash
java -jar config-server/target/config-server-0.1.0-SNAPSHOT.jar
```

**Terminal 3: Gateway** (wait for Eureka)
```bash
java -jar gateway/target/gateway-0.1.0-SNAPSHOT.jar
```

**Terminal 4: User Service**
```bash
java -jar services/user-service/target/user-service-0.1.0-SNAPSHOT.jar
```

**Terminal 5: Event Catalog**
```bash
java -jar services/event-catalog-service/target/event-catalog-service-0.1.0-SNAPSHOT.jar
```

**Terminal 6: Booking Service**
```bash
java -jar services/booking-service/target/booking-service-0.1.0-SNAPSHOT.jar
```

**Terminal 7: Payment Service**
```bash
java -jar services/payment-service/target/payment-service-0.1.0-SNAPSHOT.jar
```

**Terminal 8: Frontend**
```bash
cd frontend
python3 -m http.server 3000
# or
npx http-server -p 3000
```

---

## ❌ Troubleshooting

### Port Already in Use

If you see "port already in use" errors:

1. **Find process using port:**
   ```bash
   # Linux/Mac
   lsof -i :8080

   # Windows
   netstat -ano | findstr :8080
   ```

2. **Kill process:**
   ```bash
   # Linux/Mac
   kill -9 <PID>

   # Windows
   taskkill /PID <PID> /F
   ```

3. **Or use stop script:**
   ```bash
   ./stop-app.sh  # Linux/Mac
   stop-app.bat   # Windows
   ```

### Docker Not Starting

1. Ensure Docker Desktop is running
2. Check Docker status:
   ```bash
   docker ps
   docker compose ps
   ```

3. Restart Docker containers:
   ```bash
   docker compose down
   docker compose up -d
   ```

### Services Not Registering with Eureka

1. Check Eureka is running: http://localhost:8761
2. Wait 30 seconds after starting services
3. Check service logs in `logs/` directory
4. Verify network connectivity

### Build Errors

1. Clean and rebuild:
   ```bash
   ./mvnw clean install -DskipTests
   ```

2. Check Java version:
   ```bash
   java -version  # Should be 21+
   ```

3. Delete target directories:
   ```bash
   find . -name "target" -type d -exec rm -rf {} +
   ./mvnw clean package -DskipTests
   ```

### Frontend Not Loading

1. Check if frontend server started:
   - Look for "Frontend Server" window (Windows)
   - Check `logs/frontend.log` (Linux/Mac)

2. Try accessing directly:
   ```
   http://localhost:3000
   ```

3. Start frontend manually:
   ```bash
   cd frontend
   python3 -m http.server 3000
   ```

### Database Connection Errors

1. Check Docker containers:
   ```bash
   docker compose ps
   ```

2. Restart containers:
   ```bash
   docker compose restart
   ```

3. Check logs:
   ```bash
   docker compose logs
   ```

---

## 🧪 Testing the Application

### 1. Create Test User

```bash
curl -X POST http://localhost:8080/users/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "password123"
  }'
```

### 2. Login

```bash
curl -X POST http://localhost:8080/users/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "password123"
  }'
```

Save the returned JWT token.

### 3. Create Event (with token)

```bash
curl -X POST http://localhost:8080/api/events \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <YOUR_TOKEN>" \
  -d '{
    "title": "Test Event",
    "description": "This is a test event",
    "category": "workshop",
    "location": "Istanbul",
    "date": "2025-12-31T18:00:00",
    "capacity": 100,
    "price": 50.0
  }'
```

### 4. Browse Events

```bash
curl http://localhost:8080/api/events
```

---

## 🎯 Quick Commands Cheat Sheet

```bash
# Start everything
./start-app.sh  # Linux/Mac
start-app.bat   # Windows

# Stop everything
./stop-app.sh   # Linux/Mac
stop-app.bat    # Windows

# Rebuild project
./mvnw clean package -DskipTests

# View logs
tail -f logs/*.log  # Linux/Mac

# Check services
curl http://localhost:8080/users/ping
curl http://localhost:8080/events/ping
curl http://localhost:8080/bookings/ping
curl http://localhost:8080/payments/ping

# Access Eureka
http://localhost:8761

# Access Frontend
http://localhost:3000

# Stop Docker only
docker compose down

# View Docker logs
docker compose logs -f
```

---

## 📚 Additional Resources

- **Main README:** `README.md` - Project overview
- **Implementation Summary:** `IMPLEMENTATION_COMPLETE_SUMMARY.md`
- **Frontend Guide:** `FRONTEND_COMPLETE.md`
- **Next Steps:** `WHATS_NEXT.md`
- **CLAUDE Instructions:** `CLAUDE.md`

---

## ✅ Success Checklist

Before your demo, verify:

- [ ] All services start without errors
- [ ] Eureka shows 4 services registered
- [ ] All health checks return OK
- [ ] Frontend loads in browser
- [ ] Can register new user
- [ ] Can login and get JWT token
- [ ] Can browse events
- [ ] Can create booking
- [ ] Can process payment
- [ ] Admin dashboard works (if admin user)
- [ ] Profile page works

---

**You're all set!** 🚀

If you encounter issues, check the logs in `logs/` directory or refer to the troubleshooting section above.

**Good luck with your demo!** 🎉
