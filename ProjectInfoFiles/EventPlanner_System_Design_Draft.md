# NorthStars Event Planner — System Design Draft

Version: 0.1 (draft)

Date: 2025-12-06

Authors: North Stars (COMP301, Fall 2025)

## 1. Executive Summary

NorthStars Event Planner is a microservices-based platform that enables users to browse events, make bookings, and complete payments. The system is built with Spring Boot and Spring Cloud, leveraging Netflix Eureka for service discovery, Spring Cloud Gateway for a single entry point, and Spring Cloud Config for configuration management. Data storage is service-specific: PostgreSQL for transactional data (users, bookings) and MongoDB for catalog data (events). Redis is planned for seat availability and capacity control in the booking flow.

This document provides a practical design draft based on the current codebase and course materials. It includes example usage scenarios, inter-service contract definitions (REST APIs), and data models that align with the existing modules and initialization scripts. The draft is intended to guide incremental implementation and can be extended into the full System Design document.

## 2. Architecture Overview

Core components:
- API Gateway (`api-gateway`, port 8080): Single entry point, routes by path prefix.
- Eureka Server (`eureka-server`, port 8761): Service discovery.
- Config Server (`config-server`, port 8888): Centralized configuration (backed by `config-repo/`).
- User Service (`user-service`): User accounts and authentication (PostgreSQL `userdb`).
- Event Catalog Service (`event-catalog-service`): Event listing and details (MongoDB `northstars`).
- Booking Service (`booking-service`): Bookings, seat availability, capacity (PostgreSQL `bookingdb` + Redis cache planned).
- Payment Service (`payment-service`): Payment processing (currently a stub, later integration to provider).

Gateway routing (current, from `gateway/src/main/resources/application.yml`):
- `/users/**` → `lb://user-service`
- `/events/**` → `lb://event-catalog-service`
- `/bookings/**` → `lb://booking-service`
- `/payments/**` → `lb://payment-service`

## 3. Goals and NFRs (initial)

- Availability: target 99.5% during class demos; graceful degradation when Payment is down (bookings can remain PENDING).
- Performance: median API latency < 300 ms for read endpoints; booking confirm path < 1 s (excluding external payment latency).
- Scalability: horizontal scale for Gateway, Event Catalog, and stateless parts of services; DBs sized for class workloads (≤ 1,000 concurrent users).
- Security: JWT-based authentication for user-facing endpoints via Gateway; service-to-service calls propagate JWT or use service credentials.
- Observability: basic health checks exposed (`/ping` today); evolve to actuator endpoints, centralized logs.

## 4. Example Usage Scenarios

Scenario A — Browse and Book an Event with Payment:
1. User browses events (filter by category/date) via `/events`.
2. User views event `evt-001` details.
3. User creates a booking for `evt-001` via `/bookings` (status PENDING, seat tentatively held in Redis).
4. User proceeds to payment via `/payments` with booking reference.
5. On successful payment, Booking Service confirms the booking (status CONFIRMED) and decrements capacity.

Scenario B — Cancel a Booking:
1. User requests cancel on `/bookings/{id}/cancel`.
2. Booking moves to CANCELED; capacity is released. If already paid, Payment Service records a REFUND (future scope or manual).

Scenario C — Organizer Publishes a New Event:
1. Organizer creates an event via `/events` (role ORGANIZER).
2. Event status becomes DRAFT, then PUBLISHED via `/events/{id}/publish` (optional workflow).

## 5. Data Model (grounded in current init scripts)

5.1 User (PostgreSQL: `userdb.users`)
- `id: UUID` — PK (generated)
- `username: string` — unique
- `email: string` — unique
- `password_hash: string`
- `roles: string` — comma-separated (e.g., `USER`, `ORGANIZER`, `ADMIN`)
- `created_at: timestamp`

Sample seed (from `docker/initdb/postgres-init.sql`):
```sql
INSERT INTO users (username, email, password_hash)
VALUES ('demo', 'demo@northstars.dev', '$2a$10$demoHash');
```

5.2 Event (MongoDB: `northstars.events`)
- `_id: string` — event id (e.g., `evt-001`)
- `title: string`
- `category: string` — e.g., `meetup`, `workshop`
- `date: ISODate`
- `location: string`
- `capacity: number`
- `organizerId: string` — could link to a user/org entity
- `status: string` — e.g., `DRAFT`, `PUBLISHED`, `CANCELED`

Sample seed (from `docker/initdb/events.json`):
```json
{
  "_id": "evt-001",
  "title": "North Stars Kickoff",
  "category": "meetup",
  "date": "2025-11-10T18:00:00Z",
  "location": "Yeditepe A1",
  "capacity": 80,
  "organizerId": "org-001",
  "status": "PUBLISHED"
}
```

Indexes (recommended):
- `{ date: 1 }`, `{ category: 1, date: 1 }` for listing/filtering

5.3 Booking (PostgreSQL: `bookingdb.bookings`)
- `id: UUID` — PK (generated)
- `user_id: UUID` — FK to users.id (logical FK)
- `event_id: string` — FK to events._id (logical FK)
- `status: string` — `PENDING | CONFIRMED | CANCELED | EXPIRED`
- `created_at: timestamp`

5.4 Payment (PostgreSQL recommended)
- `id: UUID`
- `booking_id: UUID`
- `amount: decimal`
- `currency: string` (default `TRY` or `USD`)
- `status: string` — `PENDING | SUCCEEDED | FAILED | REFUNDED`
- `provider_ref: string` — external reference (future)
- `created_at: timestamp`

## 6. API Contracts (via Gateway)

All endpoints are accessible via the API Gateway at `http://localhost:8080`. Services also expose `GET /<prefix>/ping` for health checks today.

6.1 User Service (`/users`)

- `POST /users/register`
  - Request:
    ```json
    { "username": "demo", "email": "demo@northstars.dev", "password": "P@ssw0rd" }
    ```
  - Response 201:
    ```json
    { "id": "a2f8...", "username": "demo", "email": "demo@northstars.dev", "roles": ["USER"], "createdAt": "2025-12-06T17:00:00Z" }
    ```

- `POST /users/login`
  - Request:
    ```json
    { "username": "demo", "password": "P@ssw0rd" }
    ```
  - Response 200:
    ```json
    { "token": "<jwt>", "expiresIn": 3600 }
    ```

- `GET /users/me` (Auth: Bearer)
  - Response 200: current user profile

- `GET /users/{id}` (Auth: Bearer, scope: ADMIN or self)

6.2 Event Catalog Service (`/events`)

- `GET /events`
  - Query params: `q`, `category`, `fromDate`, `toDate`, `page`, `size`
  - Response 200:
    ```json
    { "items": [ { "id": "evt-001", "title": "...", "date": "..." } ], "page": 0, "size": 20, "total": 2 }
    ```

- `GET /events/{id}` — returns full event details

- `POST /events` (Auth: ORGANIZER)
  - Request:
    ```json
    { "title": "Java & Spring Night", "category": "workshop", "date": "2025-11-15T17:00:00Z", "location": "Yeditepe Lab-3", "capacity": 40 }
    ```
  - Response 201: created event (status `DRAFT` or `PUBLISHED`)

- `PATCH /events/{id}` (Auth: ORGANIZER/ADMIN)
- `POST /events/{id}/publish` (optional) — set status to `PUBLISHED`

6.3 Booking Service (`/bookings`)

- `POST /bookings` (Auth: USER)
  - Request:
    ```json
    { "eventId": "evt-001" }
    ```
  - Behavior: validates event exists and is `PUBLISHED`, checks capacity; creates PENDING booking; tentatively reserve 1 seat in Redis with TTL (e.g., 10 minutes).
  - Response 201:
    ```json
    { "id": "b4f1...", "eventId": "evt-001", "userId": "a2f8...", "status": "PENDING", "createdAt": "..." }
    ```

- `GET /bookings/{id}` (Auth: owner or ADMIN)
- `GET /bookings?userId=...` (Auth: ADMIN or owner-only without param)
- `POST /bookings/{id}/confirm` (Auth: USER)
  - Behavior: only allowed after `SUCCEEDED` payment (see below); on confirm, persist `CONFIRMED` and decrement capacity.
- `POST /bookings/{id}/cancel` (Auth: USER/ADMIN)
  - Behavior: sets `CANCELED`; release hold in Redis and capacity.

6.4 Payment Service (`/payments`) — initial stub

- `POST /payments`
  - Request:
    ```json
    { "bookingId": "b4f1...", "amount": 100.00, "currency": "TRY" }
    ```
  - Response 201:
    ```json
    { "id": "p9c2...", "bookingId": "b4f1...", "status": "SUCCEEDED" }
    ```
  - Notes: In later phases, integrate a provider; provide a webhook or polling to update status.

- `GET /payments/{id}` — returns payment status

6.5 Error Model (uniform)

All services return a consistent error structure with appropriate HTTP status codes:
```json
{ "error": "Bad Request", "message": "Capacity exceeded", "code": "BOOKING_CAPACITY_EXCEEDED", "timestamp": "...", "traceId": "..." }
```

## 7. Inter-Service Sequence (textual)

Booking with Payment (happy path):
1. UI → Gateway → Event Catalog: `GET /events/evt-001` (ensure status `PUBLISHED`, fetch `capacity`).
2. UI → Gateway → Booking: `POST /bookings { eventId }` (creates PENDING, hold seat in Redis).
3. UI → Gateway → Payment: `POST /payments { bookingId, amount }` (creates payment record, returns `SUCCEEDED` in stub).
4. UI → Gateway → Booking: `POST /bookings/{id}/confirm` (verifies payment status via Payment Service; set `CONFIRMED`; decrement capacity atomically; remove hold).

Failure paths:
- If Payment fails: Booking remains `PENDING` or becomes `EXPIRED` after TTL; seat hold is released.
- If capacity is exhausted: `POST /bookings` returns 409 with error code `BOOKING_CAPACITY_EXCEEDED`.

## 8. Security & AuthZ

- JWT issued on `POST /users/login`.
- Gateway validates JWT and forwards `Authorization: Bearer <token>` header downstream.
- Services perform role checks (`USER`, `ORGANIZER`, `ADMIN`) and owner checks where applicable.
- Service-to-service calls (e.g., Booking → Payment) either propagate the user JWT or use a service credential with limited scope.

## 9. State, Transactions, and Capacity Control

- Capacity tracking is eventually consistent across Event Catalog (read model) and Booking (write model). Booking Service is the source of truth for seat allocation.
- Use Redis to hold temporary reservations for PENDING bookings with TTL (e.g., 10 minutes). Confirmations convert holds into permanent allocations.
- Idempotency keys for `POST /bookings` and `POST /payments` to avoid duplicates on retries (future improvement).

## 10. Configuration & Environment

- Local dev uses Docker Compose: PostgreSQL (`userdb`, `bookingdb`), MongoDB (`northstars`), Redis; services run on ephemeral ports (`server.port: 0`).
- Eureka default zone: `http://localhost:8761/eureka/`.
- Gateway base URL: `http://localhost:8080`.
- Profiles: `dev` (default), `prod` (Render); set `SPRING_PROFILES_ACTIVE=prod` in production.

## 11. Observability

- Health checks: `/users/ping`, `/events/ping`, `/bookings/ping`, `/payments/ping` (present today).
- Next: enable Spring Boot Actuator for `/actuator/health`, `/actuator/info` and metrics; add correlation IDs (`traceId`) in logs.

## 12. Open Items / Next Steps

- Implement authentication (JWT) in User Service and Gateway filter.
- Implement Event CRUD and indexing in MongoDB.
- Implement Booking domain logic including Redis-based holds and capacity decrements.
- Implement Payment stub endpoints and interfaces for future provider integration.
- Define DTOs and mappers; add validation and consistent error handling.
- Add tests: unit, integration, contract tests per service; end-to-end smoke through Gateway.

## 13. Appendix — Current Health Endpoints

From the codebase today:
- `GET /users/ping` → `user-ok`
- `GET /events/ping` → `event-catalog-ok`
- `GET /bookings/ping` → `booking-ok`
- `GET /payments/ping` → `payment-ok`

These confirm service registration and routing through the Gateway.

## 14. Inter-Service Communication Diagrams

The following diagrams illustrate inter-service communication, based on the repository's README, current gateway routing, and this draft.

### 14.1 Component-Level Communication

```mermaid
flowchart LR
  U[User (Web/Mobile Client)] -->|HTTP| GW[API Gateway (Spring Cloud Gateway) :8080]

  subgraph Control Plane
    EUREKA[Eureka Server\nService Discovery :8761]
    CONFIG[Config Server :8888]
    REPO[(config-repo/)]
    CONFIG --> REPO
  end

  GW <--> EUREKA

  subgraph Services
    USR[User Service]
    EVT[Event Catalog Service]
    BKG[Booking Service]
    PAY[Payment Service (stub)]
  end

  USR <--> EUREKA
  EVT <--> EUREKA
  BKG <--> EUREKA
  PAY <--> EUREKA

  USR --> CONFIG
  EVT --> CONFIG
  BKG --> CONFIG
  PAY --> CONFIG

  GW <--> |/users/** (lb://user-service)| USR
  GW <--> |/events/** (lb://event-catalog-service)| EVT
  GW <--> |/bookings/** (lb://booking-service)| BKG
  GW <--> |/payments/** (lb://payment-service)| PAY

  subgraph Data Stores
    PG_USER[(PostgreSQL userdb)]
    PG_BOOK[(PostgreSQL bookingdb)]
    MONGO[(MongoDB northstars)]
    REDIS[(Redis seat holds)]
  end

  USR --> PG_USER
  BKG --> PG_BOOK
  EVT --> MONGO
  BKG <--> REDIS

  BKG -->|Validate event (status & capacity)| EVT
  BKG -->|Verify payment status| PAY
```

Key points:
- All client traffic goes through the API Gateway; routes are resolved via Eureka service IDs.
- Services register with Eureka and fetch configuration from the Config Server (backed by `config-repo/`).
- Service-to-service communication typically uses HTTP with discovery (logical `lb://`) rather than the Gateway.
- Booking Service uses Redis for temporary seat holds; final capacity and bookings are in `bookingdb`.

### 14.2 Sequence — Browse, Book, Pay, Confirm

```mermaid
sequenceDiagram
  actor User as User
  participant GW as API Gateway
  participant EVT as Event Catalog
  participant BKG as Booking Service
  participant PAY as Payment Service
  participant REDIS as Redis

  User->>GW: GET /events/evt-001
  GW->>EVT: GET /events/evt-001
  EVT-->>GW: 200 Event {status=PUBLISHED, capacity}
  GW-->>User: 200 OK

  User->>GW: POST /bookings {eventId}
  GW->>BKG: POST /bookings {eventId, userId}
  BKG->>EVT: GET /events/{id} (validate & capacity)
  EVT-->>BKG: 200 Event
  BKG->>REDIS: SET hold:evt-001:user TTL=10m
  BKG-->>GW: 201 Booking {status=PENDING}
  GW-->>User: 201 Created

  User->>GW: POST /payments {bookingId, amount}
  GW->>PAY: POST /payments
  PAY-->>GW: 201 Payment {status=SUCCEEDED}
  GW-->>User: 201 Created

  User->>GW: POST /bookings/{id}/confirm
  GW->>BKG: POST /bookings/{id}/confirm
  BKG->>PAY: GET /payments/{paymentId}
  PAY-->>BKG: 200 {status=SUCCEEDED}
  BKG->>REDIS: DEL hold
  BKG->>BKG: Decrement capacity (atomic)
  BKG-->>GW: 200 Booking {status=CONFIRMED}
  GW-->>User: 200 OK
```

Failure considerations:
- If payment fails, booking remains `PENDING` and the seat hold expires (TTL) → booking becomes `EXPIRED` and capacity is released.
- If capacity is exhausted, `POST /bookings` returns `409` with code `BOOKING_CAPACITY_EXCEEDED`.

## 15. Communication Styles — Synchronous vs Asynchronous

This section clarifies which interactions in the system should be synchronous (request/response over HTTP) and which are better modeled as asynchronous (webhooks or events). The choices below are tailored to be practical for the course: start simple with synchronous calls, then add one or two asynchronous flows to demonstrate real-world patterns.

### 15.1 Quick definitions

- Synchronous (Sync): Caller blocks and waits for a response. Typically HTTP REST using Eureka service discovery (logical `lb://...`).
- Asynchronous (Async): Caller does not wait for the callee to finish work. Realized via webhook callbacks or message events (pub/sub). Retries and idempotency are important.

### 15.2 Decision matrix for our services

- Client → API Gateway: Sync HTTP
  - Rationale: Browser/mobile UX requires immediate responses; Gateway is the single entry point.

- API Gateway → User/Event/Booking/Payment services: Sync HTTP
  - Rationale: Simple routing and aggregation; aligns with current Spring Cloud Gateway setup.

- Booking → Event Catalog (validate event exists, status, capacity metadata): Sync HTTP
  - Rationale: Booking creation must verify the event is `PUBLISHED` and capacity is available. A direct read is simplest and keeps behavior deterministic.

- Booking ↔ Redis (hold seat, release hold): Sync
  - Rationale: Holds are part of the immediate booking flow and must happen inline to protect capacity.

- Booking ↔ Booking DB (persist booking, decrement capacity): Sync
  - Rationale: Part of the transactional path when confirming or canceling bookings.

- Booking → Payment — initiate payment (`POST /payments`): Sync HTTP (Phase 1)
  - Rationale: Users expect immediate acknowledgement that a payment attempt was created. In the stub, this returns `SUCCEEDED` for simplicity.

- Payment → Booking — propagate payment result: Async (Recommended) | Sync fallback (Phase 1)
  - Recommended (Async): Payment service invokes a webhook on Booking (e.g., `POST /internal/bookings/{id}/payment-callback`) or emits a `PaymentSucceeded` event. Booking then confirms the booking and clears the Redis hold.
  - Phase 1 (Sync fallback, already shown in §14.2): Booking synchronously queries Payment (`GET /payments/{id}`) during `POST /bookings/{id}/confirm`.

- Booking → Event Catalog — update projected capacity: Async (Optional, for course enrichment)
  - Rationale: Keep Booking as source of truth. Optionally publish `BookingConfirmed`/`BookingCanceled` events to update a read model or invalidate caches in the catalog. This demonstrates eventual consistency without coupling the write path.

- Notifications (email/SMS/push): Async (Future scope)
  - Rationale: Non-critical to the main transaction; resilient to downstream outages and spikes.

- Control plane (Services ↔ Eureka/Config Server): Sync
  - Rationale: Bootstrap/configuration path; not part of business flows.

### 15.3 Minimal async pattern to add in this project

To keep the codebase lightweight (no broker required), use a webhook-style async callback for payments:

1) User initiates payment (Sync): `POST /payments { bookingId, amount }` → returns 201 with `status=PENDING` (or `SUCCEEDED` in stub).
2) Payment service processes in background and calls back Booking (Async):
   - Booking exposes: `POST /internal/bookings/{id}/payment-callback`
   - Body: `{ "paymentId": "...", "status": "SUCCEEDED|FAILED" }`
   - Booking validates idempotency and updates state; on `SUCCEEDED`, confirms booking and decrements capacity; on `FAILED`, leaves as `PENDING` or marks `EXPIRED` when hold TTL passes.
3) Retries: Payment retries the callback on failure (e.g., exponential backoff). Booking endpoint must be idempotent.

This pattern demonstrates asynchronous coordination without introducing Kafka/RabbitMQ. Later, a proper event bus can replace the webhook while keeping the same domain events.

### 15.4 Diagram legend and async variant

- Diagrams legend (applies conceptually):
  - Solid arrows = Sync HTTP calls (request/response via Eureka discovery)
  - Dashed arrows = Async webhook/event notifications (fire-and-forget with retries)

Additional async variant for payment result propagation:

```mermaid
sequenceDiagram
  actor User
  participant GW as API Gateway
  participant BKG as Booking Service
  participant PAY as Payment Service
  participant REDIS as Redis

  User->>GW: POST /payments {bookingId, amount}
  GW->>PAY: POST /payments
  PAY-->>GW: 201 Payment {status=PENDING}
  GW-->>User: 201 Created

  BKG->>REDIS: SET hold:evt-001:user TTL=10m
  note over BKG,REDIS: Hold created earlier during POST /bookings

  PAY-.->>BKG: POST /internal/bookings/{id}/payment-callback {status=SUCCEEDED}
  note over PAY,BKG: Asynchronous webhook with retries

  BKG->>REDIS: DEL hold
  BKG->>BKG: Decrement capacity (atomic)
  BKG-->>User: Booking status becomes CONFIRMED (observable on next GET)
```

This clarifies which paths are synchronous today and which asynchronous additions are most beneficial for the course, keeping the implementation effort reasonable while showcasing important distributed systems concepts (webhooks, idempotency, retries, and eventual consistency).
