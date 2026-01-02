# Courier Tracking System

A RESTful Spring Boot application that tracks courier geolocations, detects store entrances, and calculates total travel distance.

## Features

- **Location Ingestion**: Accept streaming courier location events (single or batch)
- **Store Entrance Detection**: Log when a courier enters within 100 meters of any Migros store
- **Cooldown Rule**: Prevent duplicate entrances within 60 seconds to the same store
- **Travel Distance Tracking**: Accumulate and query total travel distance per courier

## Design Patterns Used

### 1. Strategy Pattern

The `DistanceCalculator` interface defines a strategy for calculating distance between coordinates:

- **Interface**: `DistanceCalculator`
- **Implementation**: `HaversineDistanceCalculator` - Uses the Haversine formula to calculate great-circle distance

This allows easy swapping of distance calculation algorithms (e.g., Vincenty formula for more precision).

### 2. Observer Pattern (Event-Driven)

Using Spring's `ApplicationEventPublisher` for decoupled event handling:

- **Event**: `LocationReceivedEvent` - Published when a new location is received
- **Publisher**: `LocationEventPublisher` - Publishes location events
- **Listener**: `LocationEventListener` - Subscribes to and processes location events

This enables easy extension for analytics, notifications, or external integrations.

## Tech Stack

- Java 21
- Spring Boot 4.0.1
- Spring Data JPA
- H2 Database (in-memory)
- Lombok
- JUnit 5 + AssertJ + Mockito

## Project Structure

```
src/main/java/com/sametakbal/courirertrackingsystem/
├── config/
│   └── StoreConfig.java              # Loads stores.json at startup
├── controller/
│   ├── LocationController.java       # POST /api/v1/locations
│   ├── CourierQueryController.java   # GET /api/v1/couriers/{id}/...
│   └── StoreController.java          # GET /api/v1/stores
├── service/
│   ├── LocationIngestService.java    # Main orchestrator
│   ├── LocationEventPublisher.java   # Event publisher
│   ├── distance/
│   │   ├── DistanceCalculator.java   # Strategy interface
│   │   └── HaversineDistanceCalculator.java
│   ├── entrance/
│   │   └── EntranceDetectorService.java
│   └── listener/
│       └── LocationEventListener.java
├── domain/
│   ├── model/
│   │   ├── Store.java
│   │   ├── CourierLocation.java
│   │   ├── StoreEntranceLog.java
│   │   └── CourierTravelStats.java
│   └── event/
│       └── LocationReceivedEvent.java
├── dto/
│   ├── LocationIngestRequest.java
│   ├── LocationIngestResponse.java
│   ├── CourierDistanceResponse.java
│   ├── EntranceResponse.java
│   └── StoreResponse.java
├── repository/
│   ├── CourierLocationRepository.java
│   ├── StoreEntranceLogRepository.java
│   └── CourierTravelStatsRepository.java
└── exception/
    ├── GlobalExceptionHandler.java
    └── ErrorResponse.java
```

## Prerequisites

- Java 21 or higher
- Gradle (wrapper included)

## Running the Application

```bash
# Using Gradle wrapper
./gradlew bootRun

# On Windows
gradlew.bat bootRun
```

The application will start on `http://localhost:8080`.

## Running Tests

```bash
# Run all tests
./gradlew test

# On Windows
gradlew.bat test
```

## API Endpoints

### 1. Ingest Location Event

```bash
POST /api/v1/locations
Content-Type: application/json

{
  "courierId": "courier-123",
  "lat": 40.9923307,
  "lng": 29.1244229,
  "timestamp": "2026-01-02T08:00:00Z"
}
```

**Response:**

```json
{
  "accepted": true,
  "serverTime": "2026-01-02T08:00:01Z",
  "distanceAddedMeters": 12.4,
  "totalDistanceMeters": 1540.2,
  "entrancesCreated": [
    {
      "storeName": "Ataşehir MMM Migros",
      "entranceTimestamp": "2026-01-02T08:00:00Z"
    }
  ]
}
```

### 2. Batch Ingest Location Events

```bash
POST /api/v1/locations/batch
Content-Type: application/json

[
  {
    "courierId": "courier-123",
    "lat": 40.9923307,
    "lng": 29.1244229,
    "timestamp": "2026-01-02T08:00:00Z"
  },
  {
    "courierId": "courier-123",
    "lat": 40.9933,
    "lng": 29.1254,
    "timestamp": "2026-01-02T08:01:00Z"
  }
]
```

### 3. Get Total Travel Distance

```bash
GET /api/v1/couriers/{courierId}/distance
```

**Response:**

```json
{
  "courierId": "courier-123",
  "totalDistanceMeters": 1540.2,
  "totalDistanceKm": 1.54
}
```

### 4. Get Courier Entrances

```bash
GET /api/v1/couriers/{courierId}/entrances
```

**Response:**

```json
[
  {
    "storeName": "Ataşehir MMM Migros",
    "entranceTimestamp": "2026-01-02T08:00:00Z"
  }
]
```

### 5. Get All Stores

```bash
GET /api/v1/stores
```

**Response:**

```json
[
  {
    "name": "Ataşehir MMM Migros",
    "lat": 40.9923307,
    "lng": 29.1244229
  },
  ...
]
```

## API Test Guide

### Quick Start Test

```bash
# 1. Get all available stores first
curl http://localhost:8080/api/v1/stores

# 2. Send a location near Ataşehir MMM Migros
curl -X POST http://localhost:8080/api/v1/locations \
  -H "Content-Type: application/json" \
  -d '{"courierId":"courier-123","lat":40.9923307,"lng":29.1244229,"timestamp":"2026-01-02T08:00:00Z"}'

# 3. Check total distance
curl http://localhost:8080/api/v1/couriers/courier-123/distance

# 4. Check entrances
curl http://localhost:8080/api/v1/couriers/courier-123/entrances
```

### Complete Test Scenarios

#### Test Scenario 1: Single Courier Journey with Store Entrances

```bash
# Step 1: First location (at Ataşehir MMM Migros)
curl -X POST http://localhost:8080/api/v1/locations \
  -H "Content-Type: application/json" \
  -d '{
    "courierId": "courier-001",
    "lat": 40.9923307,
    "lng": 29.1244229,
    "timestamp": "2026-01-02T08:00:00Z"
  }'

# Expected: entrancesCreated array contains "Ataşehir MMM Migros"

# Step 2: Move to Novada MMM Migros (about 1.2 km away)
curl -X POST http://localhost:8080/api/v1/locations \
  -H "Content-Type: application/json" \
  -d '{
    "courierId": "courier-001",
    "lat": 40.986106,
    "lng": 29.1161293,
    "timestamp": "2026-01-02T08:10:00Z"
  }'

# Expected: distanceAddedMeters ≈ 1200, entrancesCreated contains "Novada MMM Migros"

# Step 3: Check total distance
curl http://localhost:8080/api/v1/couriers/courier-001/distance

# Expected: totalDistanceMeters ≈ 1200

# Step 4: Check all entrances
curl http://localhost:8080/api/v1/couriers/courier-001/entrances

# Expected: 2 entrances (Ataşehir and Novada)
```

#### Test Scenario 2: Cooldown Rule Test (60 seconds)

```bash
# Step 1: Enter Ortaköy MMM Migros
curl -X POST http://localhost:8080/api/v1/locations \
  -H "Content-Type: application/json" \
  -d '{
    "courierId": "courier-002",
    "lat": 41.055783,
    "lng": 29.0210292,
    "timestamp": "2026-01-02T09:00:00Z"
  }'

# Expected: entrancesCreated contains "Ortaköy MMM Migros"

# Step 2: Same location 30 seconds later (within cooldown)
curl -X POST http://localhost:8080/api/v1/locations \
  -H "Content-Type: application/json" \
  -d '{
    "courierId": "courier-002",
    "lat": 41.055783,
    "lng": 29.0210292,
    "timestamp": "2026-01-02T09:00:30Z"
  }'

# Expected: entrancesCreated is EMPTY (cooldown active)

# Step 3: Same location 61 seconds after first entry (cooldown expired)
curl -X POST http://localhost:8080/api/v1/locations \
  -H "Content-Type: application/json" \
  -d '{
    "courierId": "courier-002",
    "lat": 41.055783,
    "lng": 29.0210292,
    "timestamp": "2026-01-02T09:01:01Z"
  }'

# Expected: entrancesCreated contains "Ortaköy MMM Migros" again

# Step 4: Verify total entrances
curl http://localhost:8080/api/v1/couriers/courier-002/entrances

# Expected: 2 entrances (both to Ortaköy)
```

#### Test Scenario 3: Batch Location Ingestion

```bash
# Send multiple locations at once
curl -X POST http://localhost:8080/api/v1/locations/batch \
  -H "Content-Type: application/json" \
  -d '[
    {
      "courierId": "courier-003",
      "lat": 41.0066851,
      "lng": 28.6552262,
      "timestamp": "2026-01-02T10:00:00Z"
    },
    {
      "courierId": "courier-003",
      "lat": 41.007,
      "lng": 28.656,
      "timestamp": "2026-01-02T10:01:00Z"
    },
    {
      "courierId": "courier-003",
      "lat": 41.008,
      "lng": 28.657,
      "timestamp": "2026-01-02T10:02:00Z"
    }
  ]'

# Expected: Array of 3 responses, first one with entrance to "Beylikdüzü 5M Migros"
```

#### Test Scenario 4: Multiple Couriers

```bash
# Courier A at Caddebostan
curl -X POST http://localhost:8080/api/v1/locations \
  -H "Content-Type: application/json" \
  -d '{
    "courierId": "courier-A",
    "lat": 40.9632463,
    "lng": 29.0630908,
    "timestamp": "2026-01-02T11:00:00Z"
  }'

# Courier B at same location
curl -X POST http://localhost:8080/api/v1/locations \
  -H "Content-Type: application/json" \
  -d '{
    "courierId": "courier-B",
    "lat": 40.9632463,
    "lng": 29.0630908,
    "timestamp": "2026-01-02T11:00:00Z"
  }'

# Both should have separate entrance logs
curl http://localhost:8080/api/v1/couriers/courier-A/entrances
curl http://localhost:8080/api/v1/couriers/courier-B/entrances
```

#### Test Scenario 5: Distance Calculation Test

```bash
# Starting point
curl -X POST http://localhost:8080/api/v1/locations \
  -H "Content-Type: application/json" \
  -d '{
    "courierId": "courier-004",
    "lat": 40.990,
    "lng": 29.120,
    "timestamp": "2026-01-02T12:00:00Z"
  }'

# Move north ~111 meters (0.001 degrees latitude ≈ 111 meters)
curl -X POST http://localhost:8080/api/v1/locations \
  -H "Content-Type: application/json" \
  -d '{
    "courierId": "courier-004",
    "lat": 40.991,
    "lng": 29.120,
    "timestamp": "2026-01-02T12:01:00Z"
  }'

# Expected: distanceAddedMeters ≈ 111

# Move east ~85 meters (0.001 degrees longitude ≈ 85 meters at this latitude)
curl -X POST http://localhost:8080/api/v1/locations \
  -H "Content-Type: application/json" \
  -d '{
    "courierId": "courier-004",
    "lat": 40.991,
    "lng": 29.121,
    "timestamp": "2026-01-02T12:02:00Z"
  }'

# Expected: distanceAddedMeters ≈ 85, totalDistanceMeters ≈ 196

# Check final distance
curl http://localhost:8080/api/v1/couriers/courier-004/distance
```

### Testing with PowerShell (Windows)

If you're using PowerShell, use this format:

```powershell
# Single location
Invoke-RestMethod -Method Post -Uri "http://localhost:8080/api/v1/locations" `
  -ContentType "application/json" `
  -Body '{"courierId":"courier-123","lat":40.9923307,"lng":29.1244229,"timestamp":"2026-01-02T08:00:00Z"}'

# Get distance
Invoke-RestMethod -Uri "http://localhost:8080/api/v1/couriers/courier-123/distance"

# Get entrances
Invoke-RestMethod -Uri "http://localhost:8080/api/v1/couriers/courier-123/entrances"

# Get stores
Invoke-RestMethod -Uri "http://localhost:8080/api/v1/stores"
```

### Expected Response Examples

#### Successful Location Ingest with Entrance

```json
{
  "accepted": true,
  "serverTime": "2026-01-02T08:00:01.234Z",
  "distanceAddedMeters": 123.45,
  "totalDistanceMeters": 1540.2,
  "entrancesCreated": [
    {
      "storeName": "Ataşehir MMM Migros",
      "entranceTimestamp": "2026-01-02T08:00:00Z"
    }
  ]
}
```

#### Courier Distance Response

```json
{
  "courierId": "courier-123",
  "totalDistanceMeters": 1540.2,
  "totalDistanceKm": 1.54
}
```

#### Entrances Response

```json
[
  {
    "storeName": "Ataşehir MMM Migros",
    "entranceTimestamp": "2026-01-02T08:00:00Z"
  },
  {
    "storeName": "Novada MMM Migros",
    "entranceTimestamp": "2026-01-02T08:10:00Z"
  }
]
```

## H2 Database Console

The H2 database console is available at `http://localhost:8080/h2-console` with:

- JDBC URL: `jdbc:h2:mem:courierdb`
- Username: `sa`
- Password: (empty)

## Stores

The following Migros stores are tracked (loaded from `stores.json`):

| Store Name | Latitude | Longitude |
|------------|----------|-----------|
| Ataşehir MMM Migros | 40.9923307 | 29.1244229 |
| Novada MMM Migros | 40.986106 | 29.1161293 |
| Beylikdüzü 5M Migros | 41.0066851 | 28.6552262 |
| Ortaköy MMM Migros | 41.055783 | 29.0210292 |
| Caddebostan MMM Migros | 40.9632463 | 29.0630908 |

## Business Rules

1. **Store Entrance Detection**: A courier is considered to have entered a store when they come within **100 meters** of the store coordinates.

2. **Cooldown Rule**: If a courier enters the same store radius again within **60 seconds**, it is NOT logged as a new entrance. This prevents spam from couriers staying near a store.

3. **Distance Calculation**:
   - First location for a courier adds 0 distance
   - Subsequent locations add the Haversine distance from the previous location
   - Same point repeated adds 0 distance

## Algorithms

### Haversine Formula

Used to calculate the great-circle distance between two points on Earth:

```
a = sin²(Δlat/2) + cos(lat1) × cos(lat2) × sin²(Δlng/2)
c = 2 × atan2(√a, √(1-a))
d = R × c
```

Where R = 6,371,000 meters (Earth's radius)
