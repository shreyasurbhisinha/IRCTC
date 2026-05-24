# API Reference

Base URL: `http://localhost:8080/api`

All protected endpoints require:

```http
Authorization: Bearer <jwt_token>
Content-Type: application/json
```

---

## Authentication

### Register

```http
POST /auth/register
```

**Request:**
```json
{
  "name": "Shreya Sinha",
  "email": "user@example.com",
  "password": "password123"
}
```

**Response `200 OK`:**
```json
{
  "id": 2,
  "name": "Shreya Sinha",
  "email": "user@example.com",
  "role": "USER",
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

**Validation:**
- `name` — required, not blank
- `email` — required, valid email format, unique
- `password` — required, minimum 6 characters

---

### Login

```http
POST /auth/login
```

**Request:**
```json
{
  "email": "user@example.com",
  "password": "password123"
}
```

**Response `200 OK`:**
```json
{
  "id": 2,
  "name": "Shreya Sinha",
  "email": "user@example.com",
  "role": "USER",
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

---

## Trains

### Create Train (Admin only)

```http
POST /trains
```

**Request:**
```json
{
  "trainNumber": "12301",
  "trainName": "Rajdhani Express",
  "source": "Patna",
  "destination": "Delhi",
  "totalSeats": 100,
  "departureTime": "10:00",
  "arrivalTime": "18:00"
}
```

**Response `201 Created`:** Train object with `id`.

---

### List All Trains

```http
GET /trains
```

**Response `200 OK`:**
```json
[
  {
    "id": 1,
    "trainNumber": "12301",
    "trainName": "Rajdhani Express",
    "source": "Patna",
    "destination": "Delhi",
    "totalSeats": 100,
    "departureTime": "10:00",
    "arrivalTime": "18:00"
  }
]
```

---

### Get Train by ID

```http
GET /trains/{id}
```

**Response `200 OK`:** Single train object.

**Response `404 Not Found`:** Train does not exist.

---

### Update Train (Admin only)

```http
PUT /trains/{id}
```

**Request:** Same shape as create.

**Response `200 OK`:** Updated train object.

---

### Delete Train (Admin only)

```http
DELETE /trains/{id}
```

**Response `204 No Content`**

---

### Search Trains

```http
GET /trains/search?source=Patna&destination=Delhi&date=2026-05-24
```

**Query parameters:**

| Param | Required | Example |
|-------|----------|---------|
| source | Yes | Patna |
| destination | Yes | Delhi |
| date | Yes | 2026-05-24 (ISO date) |

**Response `200 OK`:**
```json
[
  {
    "trainId": 1,
    "trainNumber": "12301",
    "trainName": "Rajdhani Express",
    "source": "Patna",
    "destination": "Delhi",
    "departure": "10:00",
    "arrival": "18:00",
    "availableSeats": 45,
    "totalSeats": 100
  }
]
```

**Notes:**
- Creates `train_schedule` for the date if it does not exist (lazy initialization).
- Returns empty array if no trains match the route.

---

### Check Seat Availability

```http
GET /trains/{trainId}/availability?date=2026-05-24
```

**Response `200 OK`:**
```json
{
  "trainId": 1,
  "trainName": "Rajdhani Express",
  "journeyDate": "2026-05-24",
  "availableSeats": 45,
  "totalSeats": 100
}
```

---

## Bookings

### Create Booking

```http
POST /bookings
```

**Request:**
```json
{
  "trainId": 1,
  "journeyDate": "2026-05-24",
  "passengerName": "Shreya",
  "passengerAge": 22
}
```

**Response `201 Created`:**
```json
{
  "id": 10,
  "pnr": "PNR8X4K2M9",
  "seatNumber": 21,
  "status": "CONFIRMED",
  "trainName": "Rajdhani Express",
  "trainNumber": "12301",
  "source": "Patna",
  "destination": "Delhi",
  "journeyDate": "2026-05-24",
  "passengerName": "Shreya",
  "passengerAge": 22
}
```

**Validation:**
- `trainId` — required, must exist
- `journeyDate` — required, valid date, not in the past
- `passengerName` — required, not blank
- `passengerAge` — required, 1–120

**Errors:**
- `404` — Train not found
- `409` — No seats available

**Notes:**
- User ID is taken from JWT; do not send `userId` in the body.
- Booking runs inside a transaction with pessimistic lock on `train_schedule`.

---

### Get My Bookings

```http
GET /bookings/me
```

**Response `200 OK`:**
```json
[
  {
    "id": 10,
    "pnr": "PNR8X4K2M9",
    "seatNumber": 21,
    "status": "CONFIRMED",
    "trainName": "Rajdhani Express",
    "trainNumber": "12301",
    "source": "Patna",
    "destination": "Delhi",
    "journeyDate": "2026-05-24",
    "passengerName": "Shreya",
    "passengerAge": 22,
    "createdAt": "2026-05-24T09:30:00"
  }
]
```

---

### Cancel Booking

```http
DELETE /bookings/{id}
```

**Response `200 OK`:**
```json
{
  "message": "Booking cancelled successfully",
  "pnr": "PNR8X4K2M9",
  "status": "CANCELLED"
}
```

**Errors:**
- `404` — Booking not found
- `403` — Booking belongs to another user
- `400` — Booking already cancelled

**Notes:**
- Sets `booking_status` to `CANCELLED`.
- Increments `available_seats` on the corresponding schedule.

---

## Error Response Format

All errors follow this structure:

```json
{
  "timestamp": "2026-05-24T10:00:00",
  "status": 409,
  "error": "No seats available",
  "path": "/api/bookings"
}
```

### Common HTTP Status Codes

| Status | Meaning |
|--------|---------|
| 200 | Success |
| 201 | Created |
| 204 | Deleted (no body) |
| 400 | Validation error / bad request |
| 401 | Missing or invalid JWT |
| 403 | Forbidden (wrong role or not owner) |
| 404 | Resource not found |
| 409 | Conflict (e.g. no seats) |
| 500 | Internal server error |

---

## Endpoint Summary

```http
POST   /api/auth/register
POST   /api/auth/login

POST   /api/trains                    # ADMIN
GET    /api/trains
GET    /api/trains/{id}
PUT    /api/trains/{id}               # ADMIN
DELETE /api/trains/{id}               # ADMIN
GET    /api/trains/search
GET    /api/trains/{id}/availability

POST   /api/bookings
GET    /api/bookings/me
DELETE /api/bookings/{id}
```
