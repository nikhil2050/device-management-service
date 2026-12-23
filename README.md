# Device Management Service

Spring Boot REST API for managing devices, with PostgreSQL DB & OpenAPI documentation

## Tech Stack used

- Java 21
- Maven 3.9+
- Spring Boot 3.4.1
- Lombok
- PostgreSQL
- Flyway (database migrations)


## Configuration

The application can also be configured using environment variables in application.yml:

| Variable | Default | Description |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/oneinternational` | PostgreSQL JDBC URL |
| `DB_USERNAME` | `oneinternational` | Database username |
| `DB_PASSWORD` | `oneinternational` | Database password |
| `PORT` | `8080` | HTTP server port |

Create the database before starting the app:

```sql
CREATE DATABASE oneinternational;
```

## Build & Run

```bash
# Build
mvn clean package
```
```bash
# Run
mvn spring-boot:run
```


## API Endpoints

Base path: `/v1/api/devices`

| Method | Path | Description | Success |
|---|---|---|---|
| `POST` | `/v1/api/devices` | Create a new device | `201 Created` |
| `GET` | `/v1/api/devices/{id}` | Fetch a device by ID | `200 OK` / `404 Not Found` |
| `GET` | `/v1/api/devices?brand={brand}&state={state}` | Fetch devices by brand and/or state | `200 OK` |
| `DELETE` | `/v1/api/devices/{id}` | Delete a device | `204 No Content` / `404 Not Found` |

### Device states

AVAILABLE, IN_USE, INACTIVE`

### Example: Create a device

```bash
curl -X POST http://localhost:8080/v1/api/devices \
  -H "Content-Type: application/json" \
  -d '{"name": "Pixel 9", "brand": "Google", "state": "AVAILABLE"}'
```

Response (201 Created):

```json
{
  "id": "9f1c2b7e-5b3a-4f1e-9d6c-2a7b8c9d0e1f",
  "name": "Pixel 9",
  "brand": "Google",
  "state": "AVAILABLE",
  "creationTime": "2026-12-23T10:15:30Z"
}
```

### Example: Fetch a device

```bash
curl http://localhost:8080/v1/api/devices/9f1c2b7e-5b3a-4f1e-9d6c-2a7b8c9d0e1f
```

Error responses 404:

```json
{
  "type": "https://example.com/problems/device-not-found",
  "title": "Device not found",
  "status": 404,
  "detail": "Device of ID :: 9f1c2b7e-5b3a-4f1e-9d6c-2a7b8c9d0e1f not found!!"
}
```
