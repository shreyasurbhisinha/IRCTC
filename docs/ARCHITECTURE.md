# Architecture

## System Overview

```mermaid
flowchart TB
    subgraph Frontend["React SPA (port 5173)"]
        AuthPages[Login / Register]
        Search[Train Search]
        Book[Booking Flow]
        History[My Bookings]
    end

    subgraph Backend["Spring Boot API (port 8080)"]
        CORS[CORS Config]
        JWT[JWT Filter]
        Sec[Spring Security]
        Ctrl[Controllers]
        Svc[Services]
        Repo[Repositories]
        Ex[GlobalExceptionHandler]
    end

    subgraph DB["PostgreSQL"]
        Users[(users)]
        Trains[(trains)]
        Schedules[(train_schedule)]
        Bookings[(bookings)]
    end

    Frontend -->|REST + JWT| CORS --> JWT --> Sec --> Ctrl
    Ctrl --> Svc --> Repo --> DB
    Ctrl --> Ex
```

---

## Backend Package Structure

```
com.irctc.booking/
├── IrctcBookingApplication.java
├── config/
│   ├── SecurityConfig.java
│   ├── CorsConfig.java
│   └── JwtProperties.java
├── controller/
│   ├── AuthController.java
│   ├── TrainController.java
│   └── BookingController.java
├── dto/
│   ├── request/
│   │   ├── RegisterRequest.java
│   │   ├── LoginRequest.java
│   │   ├── TrainRequest.java
│   │   └── BookingRequest.java
│   └── response/
│       ├── AuthResponse.java
│       ├── TrainResponse.java
│       ├── TrainSearchResponse.java
│       ├── AvailabilityResponse.java
│       └── BookingResponse.java
├── entity/
│   ├── User.java
│   ├── Train.java
│   ├── TrainSchedule.java
│   └── Booking.java
├── repository/
│   ├── UserRepository.java
│   ├── TrainRepository.java
│   ├── TrainScheduleRepository.java
│   └── BookingRepository.java
├── service/
│   ├── AuthService.java
│   ├── TrainService.java
│   └── BookingService.java
├── security/
│   ├── JwtUtil.java
│   ├── JwtAuthFilter.java
│   └── CustomUserDetailsService.java
└── exception/
    ├── GlobalExceptionHandler.java
    ├── ResourceNotFoundException.java
    ├── NoSeatsAvailableException.java
    └── ErrorResponse.java
```

---

## Frontend Structure

```
frontend/src/
├── main.jsx
├── App.jsx
├── api/
│   └── axios.js              # Base URL + JWT interceptor
├── context/
│   └── AuthContext.jsx       # Token + user state
├── components/
│   ├── Navbar.jsx
│   ├── ProtectedRoute.jsx
│   └── TrainCard.jsx
└── pages/
    ├── Login.jsx
    ├── Register.jsx
    ├── Search.jsx
    ├── BookTicket.jsx
    ├── BookingSuccess.jsx
    ├── MyBookings.jsx
    └── AdminTrains.jsx       # Optional
```

---

## Request Flow: Authentication

```mermaid
sequenceDiagram
    participant U as User
    participant F as React
    participant B as Backend
    participant DB as PostgreSQL

    U->>F: Submit login form
    F->>B: POST /api/auth/login
    B->>DB: Find user by email
    B->>B: Verify BCrypt password
    B->>B: Generate JWT
    B-->>F: { id, name, email, role, token }
    F->>F: Store token in localStorage
    F->>F: Set AuthContext
    F-->>U: Redirect to /search
```

Every subsequent request:

```http
Authorization: Bearer <token>
```

The `JwtAuthFilter` validates the token before the request reaches controllers.

---

## Request Flow: Train Search

```mermaid
sequenceDiagram
    participant F as React
    participant B as TrainService
    participant DB as PostgreSQL

    F->>B: GET /trains/search?source =Patna&destination=0&date=2026-05-24
    B->>DB: SELECT trains WHERE source AND destination match
    loop For each train
        B->>DB: Find train_schedule for train_id + date
        alt Schedule missing
            B->>DB: INSERT schedule (available_seats = total_seats)
        end
    end
    B-->>F: TrainSearchResponse[]
```

---

## Request Flow: Booking (Concurrency-Safe)

This is the most critical flow. Two users booking the last seat must not both succeed.

```mermaid
sequenceDiagram
    participant U1 as User A
    participant U2 as User B
    participant B as BookingService
    participant DB as PostgreSQL

    par Concurrent requests
        U1->>B: POST /bookings
        U2->>B: POST /bookings
    end

    B->>DB: BEGIN TRANSACTION
    B->>DB: SELECT train_schedule FOR UPDATE (pessimistic lock)

    Note over B,DB: Second request waits until first commits

    alt Seats available
        B->>DB: Find booked seat numbers (CONFIRMED)
        B->>DB: Pick lowest free seat
        B->>DB: INSERT booking
        B->>DB: UPDATE available_seats -= 1
        B->>DB: COMMIT
        B-->>U1: PNR + seat CONFIRMED
    else No seats
        B->>DB: ROLLBACK
        B-->>U2: 409 No seats available
    end
```

### Booking Algorithm

```java
@Transactional
public BookingResponse book(BookingRequest request, Long userId) {

    // 1. Validate train exists
    // 2. Get or create train_schedule for journey_date
    // 3. Lock schedule row (PESSIMISTIC_WRITE)
    // 4. If available_seats <= 0 → throw NoSeatsAvailableException

    // 5. Find all CONFIRMED seat_numbers for train + date
    // 6. Allocate lowest unassigned seat (1 .. total_seats)

    // 7. Generate unique PNR
    // 8. Save booking (status = CONFIRMED)
    // 9. Decrement available_seats
    // 10. Return BookingResponse
}
```

### Concurrency Strategies

| Strategy | Role in MVP |
|----------|-------------|
| **Pessimistic lock** (`PESSIMISTIC_WRITE` on `train_schedule`) | Primary — prevents double booking |
| **`@Transactional`** | Ensures all-or-nothing; rollback on failure |
| **Optimistic lock** (`@Version` on schedule) | Backup / documentation value |
| **`synchronized`** on service method | Insufficient alone for multi-instance deploy |

---

## Request Flow: Cancellation

```mermaid
sequenceDiagram
    participant F as React
    participant B as BookingService
    participant DB as PostgreSQL

    F->>B: DELETE /bookings/{id}
    B->>DB: Find booking by id
    B->>B: Verify booking.user_id == JWT user
    B->>B: Verify status != CANCELLED
    B->>DB: BEGIN TRANSACTION
    B->>DB: UPDATE booking SET status = CANCELLED
    B->>DB: Lock train_schedule FOR UPDATE
    B->>DB: UPDATE available_seats += 1
    B->>DB: COMMIT
    B-->>F: 200 Cancelled
```

---

## Security Architecture

```mermaid
flowchart LR
    Request[HTTP Request] --> CorsFilter
    CorsFilter --> JwtFilter
    JwtFilter --> SecurityChain
    SecurityChain --> Controller

    JwtFilter -->|Invalid/missing token| Reject401[401 Unauthorized]
    SecurityChain -->|Wrong role| Reject403[403 Forbidden]
```

### Role-Based Access

- **Public:** `/api/auth/**`
- **Authenticated (USER or ADMIN):** search, availability, bookings
- **Admin only:** train create/update/delete

### Booking Ownership

- `POST /bookings` — user ID from JWT claims
- `DELETE /bookings/{id}` — verify `booking.userId == authenticatedUserId`
- `GET /bookings/me` — filter by JWT user ID

---

## Exception Handling

`GlobalExceptionHandler` maps exceptions to consistent `ErrorResponse`:

| Exception | HTTP Status |
|-----------|-------------|
| Validation errors (`MethodArgumentNotValidException`) | 400 |
| `ResourceNotFoundException` | 404 |
| `NoSeatsAvailableException` | 409 |
| `AccessDeniedException` | 403 |
| Unauthenticated | 401 |
| Unhandled | 500 |

---

## CORS Configuration

Allow frontend origin during development:

```java
// Allowed origin: http://localhost:5173
// Allowed methods: GET, POST, PUT, DELETE, OPTIONS
// Allowed headers: Authorization, Content-Type
```

---

## Frontend Navigation Flow

```mermaid
flowchart LR
    Login[/login] --> Search[/search]
    Register[/register] --> Search
    Search --> Book[/book/:trainId]
    Book --> Success[/booking-success]
    Success --> History[/bookings]
    Search --> History
    History -->|Cancel| History
```

### Protected Routes

Routes requiring authentication:
- `/search`
- `/book/:trainId`
- `/booking-success`
- `/bookings`
- `/admin/trains` (additionally requires ADMIN role)

Unauthenticated users are redirected to `/login`.

---

## Data Consistency Rules

1. **No overbooking:** Pessimistic lock + seat uniqueness for CONFIRMED bookings.
2. **Schedule sync:** `available_seats` updated atomically with booking/cancel.
3. **Soft cancel:** Cancelled bookings remain in DB; seat becomes available again.
4. **Lazy schedules:** Created on first search/book; initialized to `total_seats`.

---

## Interview Talking Points

1. **Concurrency:** Pessimistic locking on `train_schedule` prevents two users from booking the same seat.
2. **Transactions:** `@Transactional` ensures booking and seat decrement succeed or fail together.
3. **Security:** JWT stateless auth; user identity never trusted from request body for bookings.
4. **Denormalization:** `available_seats` on schedule for fast reads; kept in sync via transactions.
5. **Soft delete:** Cancellation preserves audit trail while freeing the seat.
