# MVP Specification — IRCTC Ticket Booking System

## Goal

> User can search trains → check seat availability → book ticket → view/cancel booking.

This is a **Level 1 MVP** focused on the core railway reservation workflow, not a full IRCTC clone.

---

## Modules

### 1. Authentication Module

**Endpoints:** `POST /api/auth/register`, `POST /api/auth/login`

**Functionalities:**
- User signup with secure password storage (BCrypt)
- Token-based login (JWT)
- Return JWT on both register and login

**Protected routes:** All endpoints except `/api/auth/**` require a valid JWT.

---

### 2. Train Management Module

**Endpoints:** Full CRUD on `/api/trains`

**Functionalities:**
- Admin adds, updates, deletes, and views trains
- Includes departure and arrival times for search results

**Access:** CRUD write operations require `ADMIN` role.

---

### 3. Train Search Module

**Endpoint:** `GET /api/trains/search?source=&destination=&date=`

**Functionalities:**
- Search trains between source and destination
- Filter by journey date
- Lazy-create `train_schedule` row if none exists for that date
- Return full search response including `trainId`, times, and availability

---

### 4. Seat Availability Module

**Endpoint:** `GET /api/trains/{trainId}/availability?date=`

**Logic:**
```
availableSeats = totalSeats - confirmedBookedSeats
```
(Also tracked on `train_schedule.available_seats` for fast reads and locking.)

---

### 5. Ticket Booking Module (Core)

**Endpoint:** `POST /api/bookings`

**Functionalities:**
- Book ticket for authenticated user (user from JWT, not request body)
- Allocate lowest available seat number
- Generate unique PNR
- Prevent overbooking via pessimistic lock + transaction
- Store passenger name and age

---

### 6. Booking History Module

**Endpoint:** `GET /api/bookings/me`

**Functionalities:**
- View all bookings for the logged-in user
- Safer than `/bookings/user/{userId}` — prevents accessing other users' data

---

### 7. Cancellation Module

**Endpoint:** `DELETE /api/bookings/{bookingId}`

**Functionalities:**
- Cancel ticket (soft delete: `booking_status = CANCELLED`)
- Free seat by incrementing `train_schedule.available_seats`
- Only booking owner can cancel

---

## Gap Fixes Included in Phase 1

These were identified during planning and are part of the MVP scope:

| # | Item | Implementation |
|---|------|----------------|
| 1 | Train times | `departure_time`, `arrival_time` on `trains` |
| 2 | Passenger details | `passenger_name`, `passenger_age` on `bookings` |
| 3 | Safe booking history | `GET /api/bookings/me` (user from JWT) |
| 4 | Cancel status | `booking_status`: `CONFIRMED` \| `CANCELLED` |
| 5 | Input validation | `@Valid` on all request DTOs |
| 6 | CORS | Allow `http://localhost:5173` |
| 7 | Seed data | Admin user + sample trains on startup |
| 8 | Full search response | Include `trainId`, `trainNumber`, `totalSeats` |
| 9 | Admin bootstrap | Default ADMIN via seed / `CommandLineRunner` |
| 10 | Timestamps | `created_at` on `users` and `bookings` |

---

## Entity Relationships

```
User 1 ──* Booking
Train 1 ──* Booking
Train 1 ──* TrainSchedule
```

---

## Locked-In Decisions

| Decision | Choice |
|----------|--------|
| Database | PostgreSQL |
| Schedule creation | Lazy (on search or book) |
| Seat allocation | Lowest free seat number (1 to total_seats) |
| PNR format | 10-character unique alphanumeric |
| Cancel behavior | Soft delete via `CANCELLED` status |
| Booking owner | Always derived from JWT |
| Concurrency | Pessimistic lock on `train_schedule` + `@Transactional` |
| Backend port | 8080 |
| Frontend port | 5173 |

---

## Security Matrix

| Endpoint | Public | USER | ADMIN |
|----------|--------|------|-------|
| `POST /api/auth/*` | ✅ | | |
| `GET /api/trains/search` | | ✅ | ✅ |
| `GET /api/trains/**` | | ✅ | ✅ |
| `POST /api/trains` | | | ✅ |
| `PUT /api/trains/{id}` | | | ✅ |
| `DELETE /api/trains/{id}` | | | ✅ |
| `POST /api/bookings` | | ✅ | |
| `GET /api/bookings/me` | | ✅ | |
| `DELETE /api/bookings/{id}` | | ✅ (own only) | |

---

## Validation Rules

| Field | Rule |
|-------|------|
| email | Valid format, unique |
| password | Minimum 6 characters |
| name | Not blank |
| passengerName | Not blank |
| passengerAge | Integer between 1 and 120 |
| journeyDate | Valid ISO date; not in the past for booking |
| trainId | Must reference an existing train |

---

## Frontend Pages

| Page | Route | Primary API |
|------|-------|-------------|
| Login | `/login` | `POST /api/auth/login` |
| Register | `/register` | `POST /api/auth/register` |
| Search | `/search` | `GET /api/trains/search` |
| Book ticket | `/book/:trainId` | `POST /api/bookings` |
| Confirmation | `/booking-success` | — |
| My bookings | `/bookings` | `GET /api/bookings/me`, `DELETE /api/bookings/{id}` |
| Admin trains | `/admin/trains` | Train CRUD (optional; Postman acceptable for MVP) |

**Frontend requirements:**
- Axios interceptor adds `Authorization: Bearer <token>`
- Protected routes redirect to `/login` when unauthenticated
- Error toasts / messages from API error responses

---

## Development Phases

### Phase 0 — Setup
- Scaffold Spring Boot + React (Vite)
- Define JPA entities and repositories
- Configure PostgreSQL connection
- Configure CORS
- Add seed data (admin + sample trains)

**Done when:** Both apps start; DB connects; seed data visible.

### Phase 1 — Authentication
- Register and login endpoints
- BCrypt password encoding
- JWT generation and validation filter
- React login and register pages
- AuthContext + protected routes

**Done when:** Token issued on login/register; protected API calls work.

### Phase 2 — Train CRUD
- Train entity with departure/arrival times
- Admin-only create/update/delete
- List and get-by-id for all authenticated users

**Done when:** Trains manageable via Postman or admin UI.

### Phase 3 — Search + Availability
- Search by source, destination, date
- Lazy schedule creation
- Availability endpoint

**Done when:** Search returns trains with seat counts; React search page works.

### Phase 4 — Booking
- Booking service with pessimistic lock
- PNR generation
- Seat allocation
- Book form + confirmation page

**Done when:** User can book and receive PNR + seat number.

### Phase 5 — History + Cancel
- `GET /api/bookings/me`
- `DELETE /api/bookings/{id}` with seat release
- My bookings page with cancel action

**Done when:** Full user journey works end-to-end.

### Phase 6 — Polish
- `GlobalExceptionHandler`
- Consistent error DTOs
- Frontend loading and error states
- README run instructions verified

**Done when:** Demo-ready with graceful error handling.

---

## Demo Script

1. Register as `user@example.com`
2. Search: Patna → Delhi, today's date
3. See Rajdhani Express with available seats
4. Book for "Shreya", age 22
5. Receive PNR and seat number
6. Open My Bookings — ticket listed
7. Cancel booking — seat freed
8. Search again — available seats increased by 1

---

## Resume Description

> Developed a railway ticket booking system inspired by IRCTC using Spring Boot, JWT Authentication, JPA, and PostgreSQL with features including train search, seat availability, ticket booking, cancellation, and PNR generation. Implemented concurrency-safe seat allocation using pessimistic locking and transactional booking flow.

---

## Optional Bonus (if time permits)

**Waiting list:** If seats are full, set `booking_status = WAITING`. Auto-confirm when a seat is freed after cancellation. Not required for Phase 1.
