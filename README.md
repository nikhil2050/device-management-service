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

## Run with Docker

Build & start the API together with PostgreSQL:
```bash
docker compose up --build -d
```

Check logs and health:
```bash
docker compose logs -f app
curl http://localhost:8080/swagger-ui.html
```


## API Endpoints

Swagger UI URL: http://localhost:8080/swagger-ui.html
Raw spec URL: http://localhost:8080/v3/api-docs

Base path: `/v1/api/devices`

| Method | Path | Description | Success |
|---|---|---|---|
| `POST` | `/v1/api/devices` | Create a new device | `201 Created` |
| `GET` | `/v1/api/devices/{id}` | Fetch a device by ID | `200 OK` / `404 Not Found` |
| `GET` | `/v1/api/devices?brand={brand}&state={state}` | Fetch devices by brand and/or state | `200 OK` |
| `DELETE` | `/v1/api/devices/{id}` | Delete a device | `204 No Content` / `404 Not Found` |

### Device states

AVAILABLE, IN_USE, INACTIVE`


## CONSIDERATIONS:
1. If multiple fields for a device is updated along with state change from "IN_USE" to "AVAILABLE" or "INACTIVE", then ONLY the device status will be updated initially.
2. On executing this same cUrl request again, device status in DB is "AVAILABLE" or "INACTIVE". Now, the other fields will be updated.

FUTURESCOPE:
1. Currently DeviceRequest has not much validation - like maximum length, device brand should be from a list of brands (Apple, Samsung, Google, etc.)
2. Combined brand + state filtering is unimplemented and returns error. This can be implemented in future.
3. Update behavior works differently based on the device state. This can be updated after clear undersatnding the requirement to have a more consistent behavior.
4. Detailed exception handling and error messages can be improved for better user experience.
5. Pagination and sorting can be added while fetching devices endpoint.
6. 

### Example: 1. Create a device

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

Incorrect example:

```bash
curl -X POST http://localhost:8080/v1/api/devices \
  -H "Content-Type: application/json" \
  -d '{"xname": "Pixel 9", "xbrand": "Google", "xstate": "AVAILABLE"}'
```

Response (400 Bad Request):

```json
{
  "timestamp": "2026-12-23T11:19:26.551+00:00",
  "status": 400,
  "error": "Bad Request",
  "path": "/v1/api/devices"
}
```
### Example: 2. Create a device with invalid state

```bash
curl -X POST http://localhost:8080/v1/api/devices 
  -H "Content-Type: application/json" 
  -d '{"name": "Pixel 9", "brand": "Google", "state": "AVAILABLE"}'
```

Response (200 OK):

```json
{
  "id": "6d5086c5-38f7-4282-893a-c901ca93d63d",
  "name": "iPhone 11",
  "brand": "Nokia1",
  "state": "INACTIVE",
  "creationTime": "2026-12-24T00:08:45.584396Z"
}
```


### Example: 3. Fetch a device

```bash
curl http://localhost:8080/v1/api/devices/9f1c2b7e-5b3a-4f1e-9d6c-2a7b8c9d0e1f
```

Responses 200 OK:

```json
{
  "id": "64ecd141-4e35-4d0a-a343-945ff70dd6e9",
  "name": "Pixel 9",
  "brand": "Google",
  "state": "AVAILABLE",
  "creationTime": "2026-12-23T10:26:20.204237Z"
}
```

Incorrect example:

```bash
curl http://localhost:8080/v1/api/devices/9f1c2b7e-5b3a-4f1e-9d6c-abcdefghijkl
```

Error responses 404 Not Found:

```json
{
  "type": "about:blank",
  "title": "Device not found",
  "status": 404,
  "detail": "Device of ID :: 64ecd141-4e35-4d0a-a343-945ff70dd6e0 not found!!",
  "instance": "/v1/api/devices/64ecd141-4e35-4d0a-a343-945ff70dd6e0"
}

```

### Example: 4. Fetch ALL device

```bash
curl http://localhost:8080/v1/api/devices
```

Responses 200 OK:

```json
[
  {
    "id": "b948d1fa-e1a5-4bd8-a281-6f9e5415bc13",
    "name": "Pixel 9",
    "brand": "Google",
    "state": "AVAILABLE",
    "creationTime": "2026-12-23T10:30:40.927215Z"
  },
  {
    "id": "5a9ce114-e3e0-414a-88a3-a67b0055bbc6",
    "name": "iPhone 16",
    "brand": "Apple",
    "state": "IN_USE",
    "creationTime": "2026-12-23T11:26:47.270072Z"
  },
  {
    "id": "f0c41890-400c-4f6b-86f1-ae206a19ac8d",
    "name": "iPhone 15",
    "brand": "Apple",
    "state": "IN_USE",
    "creationTime": "2026-12-23T11:27:09.568702Z"
  }
]
```


### Example: 5. Fetch a device by brand

```bash
curl http://localhost:8080/v1/api/devices?brand=Google
```

Responses 200 OK:

```json
[
  {
    "id": "5a9ce114-e3e0-414a-88a3-a67b0055bbc6",
    "name": "iPhone 16",
    "brand": "Apple",
    "state": "IN_USE",
    "creationTime": "2026-12-23T11:26:47.270072Z"
  },
  {
    "id": "f0c41890-400c-4f6b-86f1-ae206a19ac8d",
    "name": "iPhone 15",
    "brand": "Apple",
    "state": "IN_USE",
    "creationTime": "2026-12-23T11:27:09.568702Z"
  }
]
```

### Example: 6. Fetch a device by state

```bash
curl http://localhost:8080/v1/api/devices?state=AVAILABLE
```

Responses 200 OK:

```json
[
  {
    "id": "b948d1fa-e1a5-4bd8-a281-6f9e5415bc13",
    "name": "Pixel 9",
    "brand": "Google",
    "state": "AVAILABLE",
    "creationTime": "2026-12-23T10:30:40.927215Z"
  }
]
```


### Example: 7. Delet a device 

```bash
curl -X POST http://localhost:8080/v1/api/devices 
  -H "Content-Type: application/json" 
  -d '{"name": "Pixel 9", "brand": "Google", "state": "AVAILABLE"}'
```

Responses 204 No Content:

```json
```



