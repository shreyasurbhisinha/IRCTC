# Database Schema

Database: **PostgreSQL**

---

## Entity Relationship Diagram

```
┌─────────────┐       ┌─────────────┐       ┌─────────────────┐
│    users    │       │   trains    │       │ train_schedule  │
├─────────────┤       ├─────────────┤       ├─────────────────┤
│ id (PK)     │       │ id (PK)     │◄──────│ train_id (FK)   │
│ name        │       │ train_number│       │ journey_date    │
│ email       │       │ train_name  │       │ available_seats │
│ password    │       │ source      │       │ version         │
│ role        │       │ destination │       └─────────────────┘
│ created_at  │       │ total_seats │
└──────┬──────┘       │ departure_  │
       │              │   time      │
       │              │ arrival_time│
       │              └──────┬──────┘
       │                     │
       │    ┌────────────────┴────────────────┐
       │    │           bookings              │
       └───►│ user_id (FK)                    │
            │ train_id (FK)                   │
            │ pnr, journey_date, seat_number  │
            │ passenger_name, passenger_age   │
            │ booking_status, created_at      │
            └─────────────────────────────────┘
```

---

## Tables

### users

| Column | Type | Constraints |
|--------|------|-------------|
| id | BIGSERIAL | PRIMARY KEY |
| name | VARCHAR(100) | NOT NULL |
| email | VARCHAR(150) | NOT NULL, UNIQUE |
| password | VARCHAR(255) | NOT NULL (BCrypt hash) |
| role | VARCHAR(20) | NOT NULL, DEFAULT `'USER'` (`USER` \| `ADMIN`) |
| created_at | TIMESTAMP | NOT NULL, DEFAULT NOW() |

---

### trains

| Column | Type | Constraints |
|--------|------|-------------|
| id | BIGSERIAL | PRIMARY KEY |
| train_number | VARCHAR(20) | NOT NULL, UNIQUE |
| train_name | VARCHAR(150) | NOT NULL |
| source | VARCHAR(100) | NOT NULL |
| destination | VARCHAR(100) | NOT NULL |
| total_seats | INTEGER | NOT NULL, CHECK (> 0) |
| departure_time | TIME | NOT NULL |
| arrival_time | TIME | NOT NULL |

---

### train_schedule

One row per train per journey date. Created lazily on first search or booking for that date.

| Column | Type | Constraints |
|--------|------|-------------|
| id | BIGSERIAL | PRIMARY KEY |
| train_id | BIGINT | NOT NULL, FK → trains(id) |
| journey_date | DATE | NOT NULL |
| available_seats | INTEGER | NOT NULL |
| version | BIGINT | NOT NULL, DEFAULT 0 (optimistic locking) |

**Unique constraint:** `(train_id, journey_date)`

**Initialization:** When created, `available_seats = trains.total_seats`.

---

### bookings

| Column | Type | Constraints |
|--------|------|-------------|
| id | BIGSERIAL | PRIMARY KEY |
| pnr | VARCHAR(20) | NOT NULL, UNIQUE |
| user_id | BIGINT | NOT NULL, FK → users(id) |
| train_id | BIGINT | NOT NULL, FK → trains(id) |
| journey_date | DATE | NOT NULL |
| seat_number | INTEGER | NOT NULL |
| passenger_name | VARCHAR(100) | NOT NULL |
| passenger_age | INTEGER | NOT NULL, CHECK (1–120) |
| booking_status | VARCHAR(20) | NOT NULL, DEFAULT `'CONFIRMED'` (`CONFIRMED` \| `CANCELLED`) |
| created_at | TIMESTAMP | NOT NULL, DEFAULT NOW() |

**Unique constraint (active bookings):** No two `CONFIRMED` bookings may share the same `(train_id, journey_date, seat_number)`.

Implement via:
- Application logic during seat allocation, and/or
- Partial unique index in PostgreSQL:

```sql
CREATE UNIQUE INDEX idx_unique_active_seat
ON bookings (train_id, journey_date, seat_number)
WHERE booking_status = 'CONFIRMED';
```

---

## Relationships

| From | To | Cardinality |
|------|----|-------------|
| User | Booking | One-to-Many |
| Train | Booking | One-to-Many |
| Train | TrainSchedule | One-to-Many |

---

## Seat Availability Logic

```
availableSeats = train_schedule.available_seats
```

Maintained incrementally:
- **On booking:** decrement `available_seats` (within locked transaction)
- **On cancel:** increment `available_seats` (within locked transaction)

Alternative verification (for debugging):
```
availableSeats = trains.total_seats - COUNT(bookings WHERE status = CONFIRMED)
```

---

## PNR Generation

- Format: 10-character alphanumeric (e.g. `PNR8X4K2M9`)
- Must be unique across all bookings
- Generated at booking time inside the transaction

---

## Seed Data

Loaded on application startup via `data.sql` or `CommandLineRunner`.

### Admin User

| Field | Value |
|-------|-------|
| name | Admin |
| email | admin@irctc.com |
| password | admin123 (BCrypt hashed) |
| role | ADMIN |

### Sample Trains

| train_number | train_name | source | destination | total_seats | departure | arrival |
|--------------|------------|--------|-------------|-------------|-----------|---------|
| 12301 | Rajdhani Express | Patna | Delhi | 100 | 10:00 | 18:00 |
| 12302 | Shatabdi Express | Delhi | Patna | 80 | 06:00 | 14:00 |
| 12303 | Duronto Express | Mumbai | Bangalore | 120 | 22:00 | 10:00 |

---

## JPA Entity Mapping Notes

- Use `@ManyToOne` on `Booking` → `User` and `Booking` → `Train`
- Use `@OneToMany` on `Train` → `TrainSchedule` and `Train` → `Booking`
- Use `@Version` on `TrainSchedule.version` for optimistic locking backup
- Use `@Enumerated(EnumType.STRING)` for `role` and `booking_status`
- Use `LocalDate` for `journey_date`, `LocalTime` for departure/arrival, `LocalDateTime` for `created_at`

---

## Example DDL (PostgreSQL)

```sql
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'USER',
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE trains (
    id BIGSERIAL PRIMARY KEY,
    train_number VARCHAR(20) NOT NULL UNIQUE,
    train_name VARCHAR(150) NOT NULL,
    source VARCHAR(100) NOT NULL,
    destination VARCHAR(100) NOT NULL,
    total_seats INTEGER NOT NULL CHECK (total_seats > 0),
    departure_time TIME NOT NULL,
    arrival_time TIME NOT NULL
);

CREATE TABLE train_schedule (
    id BIGSERIAL PRIMARY KEY,
    train_id BIGINT NOT NULL REFERENCES trains(id),
    journey_date DATE NOT NULL,
    available_seats INTEGER NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    UNIQUE (train_id, journey_date)
);

CREATE TABLE bookings (
    id BIGSERIAL PRIMARY KEY,
    pnr VARCHAR(20) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL REFERENCES users(id),
    train_id BIGINT NOT NULL REFERENCES trains(id),
    journey_date DATE NOT NULL,
    seat_number INTEGER NOT NULL,
    passenger_name VARCHAR(100) NOT NULL,
    passenger_age INTEGER NOT NULL CHECK (passenger_age BETWEEN 1 AND 120),
    booking_status VARCHAR(20) NOT NULL DEFAULT 'CONFIRMED',
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE UNIQUE INDEX idx_unique_active_seat
ON bookings (train_id, journey_date, seat_number)
WHERE booking_status = 'CONFIRMED';
```
