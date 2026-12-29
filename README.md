# Ride-Sharing Backend API

A Spring Boot REST and WebSocket backend for a local ride-sharing application (`com.akash.rideshare`), supporting JWT authentication, email and phone OTP verification, ride publishing, seat booking with concurrency safety, paginated search, live notifications, driver location tracking, and post-ride reviews.

## Tech Stack

- **Language & Framework:** Java 21, Spring Boot 3.5.16
- **Security:** Spring Security, JWT (`jjwt` 0.12.6), Refresh Tokens
- **Database & Migrations:** PostgreSQL, Spring Data JPA / Hibernate, Flyway (`V1__init.sql` baseline)
- **Real-Time & Docs:** Spring WebSocket (STOMP), SpringDoc OpenAPI / Swagger UI
- **Rate Limiting & Mail:** Bucket4j + Caffeine, Spring Boot Mail
- **Testing:** JUnit 5, Mockito

## Key Features

- **Authentication & Verification:** JWT-based auth with refresh tokens, email verification tokens, password reset tokens, and rate-limited phone OTP verification required before publishing or booking rides.
- **Ride Lifecycle Management:** Drivers can create, start, complete, and cancel rides; passengers can request, track, and cancel bookings.
- **Seat Concurrency Safety:** Optimistic locking via JPA `@Version` on `Ride` to prevent overbooking under concurrent requests.
- **Paginated & Filterable Search:** Public `GET /api/v1/rides/search` supporting `from`, `to`, `date`, `seats`, optional `maxPrice`, dynamic sorting (`sortBy`, `sortDir`), and `Pageable` pagination.
- **Reviews & Ratings:** Accepted passengers can submit a rating and review once a ride reaches `COMPLETED`.
- **Real-Time Updates:** STOMP WebSocket broker for ride notifications and live driver location updates.

## Getting Started

### Prerequisites

- Java 21
- Maven
- PostgreSQL (local database named `ride_sharing_db`)

### Environment Variables

Set these before running the application:

| Variable | Description |
| :--- | :--- |
| `MAIL_USERNAME` | SMTP / email account username |
| `MAIL_PASSWORD` | SMTP / email account password or app password |

Configure your database connection in `src/main/resources/application.properties` if your PostgreSQL host, port, username, or password differs from your local defaults.

### Run the Application

```bash
mvn spring-boot:run
```

On startup:
1. Flyway validates and baselines the database schema using `src/main/resources/db/migration/V1__init.sql`.
2. Hibernate runs `ddl-auto=validate` to verify JPA entities match the PostgreSQL schema.
3. The server starts on `http://localhost:8080`.

### API Documentation (Swagger UI)

Once running, open:

```text
http://localhost:8080/swagger-ui/index.html
```

## Key API Endpoints

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/v1/rides/search` | Paginated, filterable (`maxPrice`), and sortable ride search |
| `POST` | `/api/v1/rides` | Create a new ride (requires verified phone & active vehicle) |
| `POST` | `/api/v1/rides/{rideId}/book` | Request seats on a scheduled ride |
| `POST` | `/api/v1/rides/bookings/{bookingId}/accept` | Accept a pending booking (driver) |
| `POST` | `/api/v1/rides/bookings/{bookingId}/reject` | Reject a pending booking (driver) |
| `POST` | `/api/v1/rides/bookings/{bookingId}/cancel` | Cancel a booking (passenger) |
| `POST` | `/api/v1/rides/{rideId}/start` | Start a scheduled ride |
| `POST` | `/api/v1/rides/{rideId}/complete` | Complete an in-progress ride |
| `POST` | `/api/v1/rides/{rideId}/cancel` | Cancel a scheduled ride |
| `GET` | `/api/v1/rides/my-created` | Fetch rides created by the current driver |
| `GET` | `/api/v1/rides/my-bookings` | Fetch bookings for the current passenger |
| `GET` | `/api/v1/rides/{rideId}/bookings` | Fetch bookings for a specific ride (driver) |
| `GET` | `/api/v1/rides/{rideId}/driver-location` | Track driver location (accepted passengers) |

### Example Search Request

```http
GET http://localhost:8080/api/v1/rides/search?from=Pune&to=Mumbai&date=2026-12-29&seats=1&maxPrice=500&sortBy=pricePerSeat&sortDir=asc&page=0&size=5
```

## Database Migrations (Flyway)

- Migrations live in `src/main/resources/db/migration/`.
- `V1__init.sql` captures the baseline PostgreSQL schema (`users`, `rides`, `ride_bookings`, `reviews`, `vehicles`, `notifications`, `chat_message`, `complaints`, `driver_locations`, and auth/verification token tables).
- For any future schema change, add a new versioned script (e.g., `V2__add_ride_index.sql`). Flyway applies it automatically on startup.

## Running Tests

Run all unit and context-load tests (15 total: `PhoneVerificationServiceImplTest`, `RideServiceImplTest`, `ReviewServiceImplTest`, and `RideSharingBackendApplicationTests`):

```bash
mvn test
```
