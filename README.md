# Car Rental

A small Spring Boot service for reserving a limited inventory of cars by type and rental period.

## Requirements

- Java 21
- Docker and Docker Compose (for PostgreSQL and the integration tests)
- Maven, or use the included Maven Wrapper

## Run locally

Start PostgreSQL and the application:

```shell
docker compose up -d


# With Maven
mvn spring-boot:run

# Or, with the included wrapper:
# Windows
.\mvnw.cmd spring-boot:run

# macOS/Linux
./mvnw spring-boot:run
```

The API is available at `http://localhost:8080`. The local database uses the development credentials in `compose.yml` and `application.yml`; do not use these defaults outside local development.

## API

### Reserve a car

`POST /reservations`

```shell
curl -X POST http://localhost:8080/reservations \
  -H 'Content-Type: application/json' \
  -d '{"type":"SUV","start":"2030-05-01T10:00:00Z","days":3}'
```

`type` must be `SEDAN`, `SUV`, or `VAN`. `start` is an ISO-8601 instant (UTC, typically expressed with `Z`). `days` must be between 1 and 365. A successful request returns `201 Created` with the reservation ID, type, and period. Invalid input or a past start returns `400 Bad Request`; unavailable inventory returns `409 Conflict`.

### Cancel a reservation

`DELETE /reservations/{id}` returns `204 No Content` when the reservation is cancelled, or `404 Not Found` when the ID does not exist.

## Design decisions

- Capacity is counted per car type. The service reserves capacity from a shared pool rather than tracking individual vehicles; physical assignment is outside this simulation and is assumed to happen at pickup. This avoids fragmented availability calendars.
- Availability is determined by the peak number of simultaneous bookings in the requested period, rather than the total number of bookings that overlap it.
- Rental periods are half-open: they include the start and exclude the end, so one rental can begin exactly when another ends. Each rental day is exactly 24 hours; times are represented as instants, not local calendar times.
- A pessimistic lock on the inventory row serializes reservations of the same type and prevents overbooking across application instances. The tradeoff is that same-type booking requests wait for one another.
- `RentalPeriod` owns period validation and overlap semantics; `AvailabilityPolicy` calculates peak simultaneous usage.

## Known limitations

- No authentication or customer data.
- No cleaning time between rentals, late returns, locations, or pricing.
- No idempotency key: retrying a successful reservation request can create another reservation.
- Daylight-saving transitions and local-calendar-day rental durations are not modeled.
- Inventory is initialized by `schema.sql` (3 Sedans, 2 SUVs, and 1 Van), not a migration tool such as Flyway. The seed statement only inserts missing inventory rows; change existing capacities directly in the database.
- The service does not track or assign individual vehicles, reservation updates, or payments.

## Tests

Run the full test suite. Docker must be running for the PostgreSQL Testcontainers tests.

```shell
# With Maven
mvn test

# Or, with the included wrapper:
# Windows
.\mvnw.cmd test

# macOS/Linux
./mvnw test
```

The suite covers rental-period boundaries and validation, peak concurrent usage, reservations and cancellations against PostgreSQL, simultaneous booking of the last available car, and API responses.
