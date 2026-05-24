# IRCTC Ticket Booking System

A Level 1 MVP railway ticket booking system inspired by IRCTC. Users can register, search trains, check seat availability, book tickets with PNR generation, view booking history, and cancel bookings.

## Tech Stack

| Layer    | Technology                          |
|----------|-------------------------------------|
| Backend  | Java 17, Spring Boot, Spring Security, JWT, Spring Data JPA |
| Frontend | React, Vite, React Router, Axios    |
| Database | PostgreSQL                          |
| Build    | Maven (backend), npm (frontend)     |
| Tools    | Postman, IntelliJ / VS Code           |

## Core User Journey

```
Register / Login → Search Trains → Check Availability → Book Ticket → View History → Cancel Booking
```

## Project Structure

```
Ticket/
├── backend/                 # Spring Boot API
│   └── src/main/java/com/irctc/booking/
│       ├── config/          # Security, CORS, JWT
│       ├── controller/
│       ├── dto/
│       ├── entity/
│       ├── repository/
│       ├── service/
│       ├── security/
│       └── exception/
├── frontend/                # React SPA
│   └── src/
│       ├── pages/
│       ├── components/
│       ├── context/         # AuthContext
│       └── api/             # Axios setup
├── docs/                    # Project documentation
│   ├── MVP-SPECIFICATION.md
│   ├── API-REFERENCE.md
│   ├── DATABASE-SCHEMA.md
│   └── ARCHITECTURE.md
└── README.md
```

## Documentation

| Document | Description |
|----------|-------------|
| [MVP Specification](docs/MVP-SPECIFICATION.md) | Full scope, modules, phases, and locked-in decisions |
| [API Reference](docs/API-REFERENCE.md) | Endpoints, request/response shapes, error format |
| [Database Schema](docs/DATABASE-SCHEMA.md) | Tables, constraints, relationships, seed data |
| [Architecture](docs/ARCHITECTURE.md) | System design, flows, concurrency, security |

## MVP Features

- User authentication (register, login, JWT)
- Train CRUD (admin)
- Train search by source, destination, and date
- Seat availability check
- Ticket booking with PNR and seat allocation
- Booking history (`GET /api/bookings/me`)
- Ticket cancellation with seat release
- Concurrency-safe booking (pessimistic locking + `@Transactional`)
- Global exception handling and input validation
- CORS for React dev server
- Seed data for demo

## Out of Scope (Phase 2+)

Payment gateway, waitlist/RAC, Tatkal, coach/class selection, seat preference, live tracking, notifications, microservices.

## Development Phases

| Phase | Focus |
|-------|-------|
| 0 | Project setup, entities, PostgreSQL, CORS, seed data |
| 1 | Authentication + JWT |
| 2 | Train CRUD |
| 3 | Search + availability |
| 4 | Booking (PNR, locking) |
| 5 | History + cancellation |
| 6 | Polish (exceptions, frontend errors, loading states) |

See [MVP Specification](docs/MVP-SPECIFICATION.md) for full details.

## Ports

| Service  | URL |
|----------|-----|
| Backend  | `http://localhost:8080` |
| Frontend | `http://localhost:5173` |
| Database | PostgreSQL default `5432` |

## Quick Start

### Prerequisites
- **JDK 17+** (JDK 22 at `C:\Program Files\Java\jdk-22` on this machine)
- **Node.js** 18+
- **PostgreSQL** (optional — H2 in-memory DB is used by default for local dev)

### Backend

```bash
cd backend

# Set JAVA_HOME to JDK 17+ if needed (Windows PowerShell)
$env:JAVA_HOME = "C:\Program Files\Java\jdk-22"

# Run with H2 (default, no PostgreSQL needed)
.\mvnw.cmd spring-boot:run

# Or run with PostgreSQL
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=postgres
```

### Frontend

```bash
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173` in your browser.

## Demo Credentials (seed data)

| Role  | Email              | Password  |
|-------|--------------------|-----------|
| Admin | admin@irctc.com    | admin123  |

Register a regular user via `/register` or `POST /api/auth/register`.

## License

Educational / portfolio project.
