#  Smart Campus API

A RESTful API for the University of Westminster's Smart Campus initiative, built with **JAX-RS (Jersey 2.41)** and **Grizzly HTTP Server**. This API manages Rooms and Sensors across a university campus.

**Module:** 5COSC022W Client-Server Architectures (2025/26)  
**University:** University of Westminster

---

##  Table of Contents

- [Overview](#overview)
- [Technology Stack](#technology-stack)
- [Project Structure](#project-structure)
- [How to Build and Run](#how-to-build-and-run)
- [API Endpoints](#api-endpoints)
- [Sample curl Commands](#sample-curl-commands)
- [Report: Answers to Questions](#report-answers-to-questions)

---

## Overview

This system provides a RESTful API for campus facilities managers to:
- Manage **Rooms** across the university campus
- Register and monitor **Sensors** (Temperature, CO2, Occupancy, etc.)
- Record and retrieve **Sensor Readings** with historical logging
- Handle errors gracefully with custom exception mappers

---

## Technology Stack

| Technology | Version | Purpose |
|------------|---------|---------|
| Java | 11+ | Programming language |
| JAX-RS (Jersey) | 2.41 | REST framework |
| Grizzly HTTP Server | 2.4.4 | Embedded server |
| Jackson | 2.15.2 | JSON serialization |
| Maven | 3.9+ | Build tool |

>  No database used — data is stored in-memory using `ConcurrentHashMap`

---

## Project Structure

```
src/main/java/com/smartcampus/
│
├── Main.java                          ← Starts the server
├── AppConfig.java                     ← JAX-RS application config
│
├── model/
│   ├── Room.java                      ← Room POJO
│   ├── Sensor.java                    ← Sensor POJO
│   └── SensorReading.java             ← SensorReading POJO
│
├── store/
│   └── DataStore.java                 ← In-memory data store (Singleton)
│
├── resource/
│   ├── DiscoveryResource.java         ← GET /api/v1/discovery
│   ├── RoomResource.java              ← /api/v1/rooms
│   ├── SensorResource.java            ← /api/v1/sensors
│   └── SensorReadingResource.java     ← /api/v1/sensors/{id}/readings
│
├── exception/
│   ├── RoomNotEmptyException.java
│   ├── LinkedResourceNotFoundException.java
│   ├── SensorUnavailableException.java
│   └── mappers/
│       ├── RoomNotEmptyMapper.java        ← 409 Conflict
│       ├── LinkedResourceNotFoundMapper.java ← 422 Unprocessable
│       ├── SensorUnavailableMapper.java   ← 403 Forbidden
│       └── GlobalExceptionMapper.java     ← 500 Internal Server Error
│
└── filter/
    └── LoggingFilter.java             ← Request/Response logging
```

---

## How to Build and Run

### Prerequisites

- Java JDK 11 or higher
- Maven 3.6 or higher

### Step 1: Clone the repository

```bash
git clone https://github.com/YOUR_USERNAME/SmartCampusAPI.git
cd SmartCampusAPI
```

### Step 2: Build the project

```bash
mvn clean install
```

### Step 3: Run the server

```bash
java -jar target/SmartCampusAPI-1.0-SNAPSHOT.jar
```

### Step 4: Verify server is running

Open your browser or Postman and go to:
```
http://localhost:8080/api/v1/rooms
```

You should see a JSON response with the pre-loaded room data.

---

## API Endpoints

### Base URL: `http://localhost:8080/api/v1`

---

###  Discovery

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/discovery` | Get API metadata and available resources |

---

###  Rooms

| Method | Endpoint | Description | Status |
|--------|----------|-------------|--------|
| GET | `/rooms` | Get all rooms | 200 |
| POST | `/rooms` | Create a new room | 201 |
| GET | `/rooms/{roomId}` | Get a specific room | 200 |
| DELETE | `/rooms/{roomId}` | Delete a room (fails if sensors exist) | 204 |

---

### 📡 Sensors

| Method | Endpoint | Description | Status |
|--------|----------|-------------|--------|
| GET | `/sensors` | Get all sensors | 200 |
| GET | `/sensors?type=CO2` | Filter sensors by type | 200 |
| POST | `/sensors` | Register a new sensor | 201 |
| GET | `/sensors/{sensorId}` | Get a specific sensor | 200 |

---

###  Sensor Readings (Sub-Resource)

| Method | Endpoint | Description | Status |
|--------|----------|-------------|--------|
| GET | `/sensors/{sensorId}/readings` | Get all readings for a sensor | 200 |
| POST | `/sensors/{sensorId}/readings` | Add a new reading | 201 |

---

###  Error Responses

| Status Code | Scenario |
|-------------|----------|
| 400 | Missing required fields |
| 403 | Posting reading to MAINTENANCE sensor |
| 404 | Resource not found |
| 409 | Deleting room that still has sensors |
| 422 | Sensor references a non-existent room |
| 500 | Unexpected server error |

---

## Sample curl Commands

### 1. Get all rooms
```bash
curl http://localhost:8080/api/v1/rooms
```

### 2. Create a new room
```bash
curl -X POST http://localhost:8080/api/v1/rooms \
  -H "Content-Type: application/json" \
  -d '{"id":"LAB-101","name":"Computer Lab","capacity":30}'
```

### 3. Create a sensor
```bash
curl -X POST http://localhost:8080/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{"id":"CO2-001","type":"CO2","status":"ACTIVE","currentValue":400.0,"roomId":"LAB-101"}'
```

### 4. Filter sensors by type
```bash
curl "http://localhost:8080/api/v1/sensors?type=Temperature"
```

### 5. Add a sensor reading
```bash
curl -X POST http://localhost:8080/api/v1/sensors/TEMP-001/readings \
  -H "Content-Type: application/json" \
  -d '{"value":25.5}'
```

### 6. Get sensor readings
```bash
curl http://localhost:8080/api/v1/sensors/TEMP-001/readings
```

### 7. Delete a room (fails if sensors exist)
```bash
curl -X DELETE http://localhost:8080/api/v1/rooms/LIB-301
```

### 8. Try creating sensor with invalid room (422 error)
```bash
curl -X POST http://localhost:8080/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{"id":"BAD-001","type":"CO2","status":"ACTIVE","currentValue":0.0,"roomId":"FAKE-ROOM"}'
```

---

## Report: Answers to Questions

### Part 1 — Q1: JAX-RS Resource Class Lifecycle

By default, JAX-RS creates a **new instance** of each resource class for every incoming HTTP request (per-request scope). This means instance variables are not shared between requests. To safely share in-memory data across all requests, we use a **Singleton DataStore** class backed by `ConcurrentHashMap`, which is thread-safe and prevents race conditions when multiple requests read or write simultaneously. Without this approach, each request would see a fresh empty data store and all data would be lost between requests.

---

### Part 1 — Q2: HATEOAS

HATEOAS (Hypermedia as the Engine of Application State) means the API response includes links to related resources, allowing clients to navigate the API without hardcoding URLs. Our Discovery endpoint returns links to `/api/v1/rooms` and `/api/v1/sensors`, so clients can discover all available resources dynamically. This benefits developers because the API becomes self-documenting — clients do not need to memorise or hardcode endpoint paths, and the API can evolve without breaking existing clients as long as the link relationships remain consistent.

---

### Part 2 — Q1: Returning IDs vs Full Objects

Returning only IDs is bandwidth-efficient but forces the client to make additional requests to fetch details for each room, causing the N+1 problem where one list request leads to N individual requests. Returning full objects increases payload size but reduces round trips and client-side processing. For small collections like rooms, returning full objects is preferable for simplicity and performance. For very large collections, pagination with full objects or a hybrid approach is recommended.

---

### Part 2 — Q2: DELETE Idempotency

Yes, DELETE is idempotent in this implementation. The first DELETE request removes the room and returns 204 No Content. Any subsequent DELETE request for the same room returns 404 Not Found because the room no longer exists. The server state remains identical after the first deletion — the room is gone regardless of how many times the request is repeated. This satisfies the REST idempotency requirement: multiple identical requests produce the same server state as a single request.

---

### Part 3 — Q1: @Consumes Mismatch

If a client sends data as `text/plain` or `application/xml` but the endpoint declares `@Consumes(MediaType.APPLICATION_JSON)`, JAX-RS automatically returns **415 Unsupported Media Type**. The request never reaches the resource method — Jersey rejects it at the framework level before any business logic executes. This protects the API from malformed or unexpected input formats and ensures data integrity.

---

### Part 3 — Q2: @QueryParam vs Path Parameter for Filtering

Query parameters (`?type=CO2`) are better for filtering because they are optional — the base endpoint `/sensors` still works without them, returning all sensors. Path parameters (`/sensors/type/CO2`) imply the type is a required resource identifier, not an optional filter. Query parameters are the established REST convention for searching and filtering collections, while path parameters are used to identify specific unique resources. Using query parameters also allows multiple filters to be combined easily, such as `?type=CO2&status=ACTIVE`.

---

### Part 4 — Q1: Sub-Resource Locator Benefits

The Sub-Resource Locator pattern delegates nested path handling to dedicated classes. `SensorResource` handles sensors while `SensorReadingResource` handles readings independently. This separation of concerns avoids a single massive controller class that would be difficult to maintain and test. Each class has a single responsibility, making the code easier to understand, modify and extend. It also mirrors the physical hierarchy of the domain model — readings belong to sensors, just as sensors belong to rooms.

---

### Part 5 — Q2: 422 vs 404

HTTP 404 means the requested URL or resource was not found on the server. HTTP 422 Unprocessable Entity means the request was syntactically valid JSON and the endpoint URL was found, but the content was semantically wrong — the referenced `roomId` inside the payload does not correspond to any existing room. Using 422 is more semantically accurate because the problem is not with the URL but with the data inside the request body. It gives the client a clearer signal that they need to fix the data in their request, not the URL they are calling.

---

### Part 5 — Q4: Stack Trace Security Risks

Exposing Java stack traces to external API consumers reveals sensitive internal information including package names and class structure (helps attackers map the codebase), library names and versions (enables targeting of known CVEs and vulnerabilities), internal logic flow and method call chains (reveals business logic), file system paths on the server, and database query details if present. An attacker can use this information to craft targeted exploits against specific known vulnerabilities in the exposed libraries. Our GlobalExceptionMapper prevents this by intercepting all unexpected exceptions and returning only a generic error message, keeping internal implementation details hidden from external consumers.

---

### Part 5 — Q5: Filters vs Manual Logging

JAX-RS filters implement cross-cutting concerns in one centralised place. If logging were added manually inside every resource method, it would violate the DRY (Don't Repeat Yourself) principle, be easy to forget when adding new endpoints, be inconsistent across different methods, and require changes in many places if the logging format needs updating. Filters are automatically applied to every single request and response without touching any business logic code, making the codebase cleaner, more maintainable, and ensuring complete observability with no endpoints missed.

---

*Smart Campus API — University of Westminster — 5COSC022W 2025/26*
