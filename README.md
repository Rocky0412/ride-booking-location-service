# 📍 Location Service – Spring Boot & Redis GEO

A Location Management Microservice built using **Spring Boot, Redis, and Redis GEO commands** for a Ride Booking Application.

This service manages real-time driver locations and efficiently identifies nearby available drivers using Redis Geospatial capabilities.

Instead of calculating the distance between every driver manually, this service leverages Redis GEO indexes to perform fast geographical searches.

---

## 🚀 1. Overview

In a ride-booking application, when a passenger requests a ride, the system needs to identify nearby drivers based on the passenger's current location.

Storing and searching driver coordinates in a traditional relational database for every ride request can introduce unnecessary overhead.

To solve this problem, this service uses **Redis GEO**.

Redis GEO stores geographical coordinates (longitude and latitude) and provides commands to:

- Add driver locations.
- Update existing driver locations.
- Remove driver locations.
- Search for nearby drivers within a specified radius.
- Calculate geographical distances.
- Sort nearby locations by distance.
- Retrieve geographical coordinates.
- Retrieve geospatial hashes.

### Key Features

- Real-time driver location management.
- Redis GEO-based geographical indexing.
- Nearby driver search within a configurable radius.
- Automatic location updates for existing drivers.
- Driver location removal.
- Efficient geographical searches without manually iterating over all drivers.
- REST API integration with other ride-booking microservices.

---

## 🏗️ 2. Architecture

```text
                 Passenger Application
                         |
                         |
                  Ride Booking Service
                         |
                         | Passenger Coordinates
                         |
                         v
                  Location Service
                    (Spring Boot)
                         |
                         |
                   Redis GEO Index
                  (drivers:locations)
                         |
             +-----------+-----------+
             |           |           |
             v           v           v
          Driver 1    Driver 2    Driver 3
          Location   Location   Location
             |           |           |
             +-----------+-----------+
                         |
                         v
                  Redis GEOSEARCH
                         |
                         v
                 Nearby Driver IDs
                         |
                         v
                  Booking Service
```

### Architecture Explanation

1. The driver application periodically sends its current geographical coordinates.
2. Location Service receives the driver's ID, latitude, and longitude.
3. Spring Boot communicates with Redis using `RedisTemplate`.
4. Redis stores the driver coordinates inside a GEO index.
5. When a passenger requests a ride, Booking Service sends the passenger's coordinates to Location Service.
6. Location Service executes a Redis GEO search with a 5 km radius.
7. Redis returns the matching driver IDs.
8. Booking Service can use these IDs to notify nearby drivers.

---

## 🧠 3. Understanding Redis GEO from First Principles

### What is Redis GEO?

Redis GEO is a Redis feature that allows us to store geographical coordinates and perform location-based queries.

A geographical location consists of:

- Latitude: Represents the north-south position.
- Longitude: Represents the east-west position.

Example:

```json
{
  "id": "DRIVER_101",
  "latitude": 12.9716,
  "longitude": 77.5946
}
```

Redis GEO internally represents geographical information using sorted-set functionality.

Each geographical member is associated with a geospatial score.

We don't need to manually calculate or maintain this score.

### Redis GEO Key Structure

We can maintain all driver locations under a single Redis GEO key:

```text
Key: drivers:locations

Members:
    DRIVER_101 -> Bangalore coordinates
    DRIVER_102 -> Bangalore coordinates
    DRIVER_103 -> Bangalore coordinates
```

Conceptually:

```text
Redis
 |
 +-- drivers:locations
       |
       +-- DRIVER_101
       +-- DRIVER_102
       +-- DRIVER_103
       +-- DRIVER_104
```

Each driver ID is a member of the same GEO index.

### Important Redis GEO Commands

| Command | Purpose |
|---|---|
| GEOADD | Add or update geographical coordinates |
| GEOPOS | Retrieve coordinates of members |
| GEODIST | Calculate distance between two members |
| GEOSEARCH | Search for locations within a radius or box |
| GEOHASH | Retrieve geohash representation |
| ZREM | Remove a member from the GEO index |
| ZRANGE | Retrieve members from the underlying sorted set |
| ZCARD | Get the total number of members |

**Note:** GEOSEARCH is the recommended command for modern Redis geographical searches. GEORADIUS is an older command and is deprecated in newer Redis versions.

---

## ⚙️ 4. Technology Stack

| Technology | Purpose |
|---|---|
| Java | Programming language |
| Spring Boot | REST API development |
| Spring Web | HTTP endpoints |
| Spring Data Redis | Redis integration |
| Redis | In-memory geographical data storage |
| Redis GEO | Location indexing and searching |
| Gradle | Dependency management |
| Postman | API testing |

---

## 📦 5. Project Dependencies

Add the following dependencies to your `build.gradle`:

```groovy
dependencies {
    implementation 'org.springframework.boot:spring-boot-starter-webmvc'

    implementation 'org.springframework.boot:spring-boot-starter-data-redis'

    testImplementation 'org.springframework.boot:spring-boot-starter-test'
}
```

Use dependency versions compatible with your Spring Boot version.

---

## 🔧 6. Redis Installation and Configuration

### Step 1: Install Redis on macOS

```bash
brew install redis
```

### Step 2: Start Redis Server

```bash
brew services start redis
```

Alternatively, run Redis directly:

```bash
redis-server
```

### Step 3: Verify Redis Connection

```bash
redis-cli ping
```

Expected response:

```text
PONG
```

### Step 4: Open Redis CLI

```bash
redis-cli
```

### Step 5: Configure Spring Boot

Add the following configuration to `application.properties`:

```properties
spring.application.name=LocationService

server.port=8081

spring.data.redis.host=localhost
spring.data.redis.port=6379
spring.data.redis.timeout=2000ms
```

---

## 🗂️ 7. Redis GEO Implementation

### Step 1: Create Location DTO

The DTO represents the geographical coordinates of a driver or passenger.

```java
public class LocationDto {

    private String id;

    private double latitude;

    private double longitude;

    // Getters and Setters
}
```

Example request:

```json
{
    "id": "DRIVER_101",
    "latitude": 12.9716,
    "longitude": 77.5946
}
```

### Step 2: Configure RedisTemplate

Spring Data Redis provides `RedisTemplate` to communicate with Redis.

Example:

```java
@Configuration
public class RedisConfig {

    @Bean
    public RedisTemplate<String, Object> redisTemplate(
            RedisConnectionFactory connectionFactory) {

        RedisTemplate<String, Object> template =
                new RedisTemplate<>();

        template.setConnectionFactory(connectionFactory);

        template.setKeySerializer(
                new StringRedisSerializer());

        template.setValueSerializer(
                new GenericJackson2JsonRedisSerializer());

        template.afterPropertiesSet();

        return template;
    }
}
```

The RedisTemplate provides access to Redis operations, including:

```java
redisTemplate.opsForGeo();
redisTemplate.opsForZSet();
redisTemplate.opsForValue();
redisTemplate.opsForHash();
```

For GEO operations, we primarily use:

```java
redisTemplate.opsForGeo();
```

### Step 3: Implement Redis GEO Operations

The following are the core operations used by the Location Service.

#### A. Add Driver Location – GEOADD

```java
redisTemplate.opsForGeo().add(
    "drivers:locations",
    new Point(longitude, latitude),
    driverId
);
```

Purpose:

- Adds a driver to the geographical index.
- Stores the driver's longitude and latitude.
- Updates the coordinates if the same driver ID already exists.

Important: Redis GEO expects longitude first and latitude second.

#### B. Find Nearby Drivers – GEOSEARCH

Conceptually, the search operation looks like:

```text
GEOSEARCH drivers:locations
FROMLONLAT 77.5946 12.9716
BYRADIUS 5 km
WITHDIST
ASC
```

Purpose:

- Searches drivers around a given geographical point.
- Restricts the search to a 5 km radius.
- Returns matching drivers.
- Sorts results by increasing distance.

Spring Data Redis implementation:

```java
Circle circle = new Circle(
    new Point(longitude, latitude),
    new Distance(5, Metrics.KILOMETERS)
);

GeoResults<RedisGeoCommands.GeoLocation<String>> results =
    redisTemplate.opsForGeo().radius(
        "drivers:locations",
        circle
    );
```

The exact query options depend on the Spring Data Redis API version. Use the appropriate GEO search options to request distance and ascending sorting.

#### C. Remove Driver Location – ZREM

```java
redisTemplate.opsForZSet().remove(
    "drivers:locations",
    driverId
);
```

Purpose:

- Removes a driver from the GEO index.
- Prevents removed drivers from appearing in nearby searches.

#### D. Get Driver Coordinates – GEOPOS

```text
GEOPOS drivers:locations DRIVER_101
```

Purpose:

Returns the stored longitude and latitude for a driver.

#### E. Calculate Distance – GEODIST

```text
GEODIST drivers:locations DRIVER_101 DRIVER_102 km
```

Purpose:

Calculates the geographical distance between two stored drivers.

#### F. Get Geohash – GEOHASH

```text
GEOHASH drivers:locations DRIVER_101
```

Purpose:

Returns the geohash representation of a driver's coordinates.

---

## 🌐 8. REST API Endpoints

Base URL:

```text
http://localhost:8081/api/v1/location
```

### 1. Test Redis Connection

**Endpoint**

```http
GET /api/v1/location/test
```

Purpose:

Verifies that the application can communicate with Redis.

Example response:

```text
Redis Connection Successful
```

The exact response depends on your `RedisTestService` implementation.

### 2. Add or Update Driver Location

**Endpoint**

```http
POST /api/v1/location/addDriver
```

Purpose:

Adds a driver to the Redis GEO index or updates their existing coordinates.

Request Body:

```json
{
    "id": "DRIVER_101",
    "latitude": 12.9716,
    "longitude": 77.5946
}
```

Response:

```text
Driver add : DRIVER_101
```

Internal operations:

1. Removes the existing driver location.
2. Adds the new geographical coordinates.
3. Stores the driver in the Redis GEO index.

**Important:** Your controller currently removes the driver before adding them. This works, but Redis GEOADD already updates an existing member's coordinates. You can simplify the operation to a single GEOADD.

### 3. Find Nearby Drivers

**Endpoint**

```http
POST /api/v1/location/nearBy
```

Purpose:

Finds drivers within a 5 km radius of the passenger's current location.

Request Body:

```json
{
    "id": "PASSENGER_101",
    "latitude": 12.9716,
    "longitude": 77.5946
}
```

Response:

```json
[
    "DRIVER_101",
    "DRIVER_102",
    "DRIVER_103"
]
```

Internal operations:

1. Receives passenger coordinates.
2. Creates a geographical search circle.
3. Executes a Redis GEO radius search.
4. Retrieves matching driver IDs.
5. Returns the list of nearby drivers.

The search radius is currently hardcoded to 5 km in the controller.

### 4. Remove Driver Location

**Endpoint**

```http
GET /api/v1/location/removeDriver/{driverId}
```

Purpose:

Removes a driver from the Redis GEO index.

Example:

```http
GET /api/v1/location/removeDriver/DRIVER_101
```

Response:

```text
Driver remove : DRIVER_101
```

Internal operation:

```text
ZREM drivers:locations DRIVER_101
```

**Recommendation:** For a production REST API, consider using `DELETE` instead of `GET` because removing a driver changes server state.

---

## 🧪 9. Testing APIs Using Postman

Start Redis:

```bash
brew services start redis
```

Start Location Service:

```bash
./gradlew bootRun
```

### Test 1: Redis Connection

```http
GET http://localhost:8081/api/v1/location/test
```

### Test 2: Add Driver 1

```http
POST http://localhost:8081/api/v1/location/addDriver
Content-Type: application/json
```

```json
{
    "id": "DRIVER_101",
    "latitude": 12.9716,
    "longitude": 77.5946
}
```

### Test 3: Add Driver 2

```http
POST http://localhost:8081/api/v1/location/addDriver
Content-Type: application/json
```

```json
{
    "id": "DRIVER_102",
    "latitude": 12.9750,
    "longitude": 77.6000
}
```

### Test 4: Search Nearby Drivers

```http
POST http://localhost:8081/api/v1/location/nearBy
Content-Type: application/json
```

```json
{
    "id": "PASSENGER_101",
    "latitude": 12.9716,
    "longitude": 77.5946
}
```

Expected output: IDs of drivers found within 5 km of the passenger.

### Test 5: Remove Driver

```http
GET http://localhost:8081/api/v1/location/removeDriver/DRIVER_101
```

Search again to verify that the removed driver is no longer returned.

---

## 🔍 10. Verify Redis GEO Data Using Redis CLI

Open Redis CLI:

```bash
redis-cli
```

### Check all drivers

```redis
ZRANGE drivers:locations 0 -1
```

### Check number of drivers

```redis
ZCARD drivers:locations
```

### Retrieve driver coordinates

```redis
GEOPOS drivers:locations DRIVER_101
```

### Calculate distance

```redis
GEODIST drivers:locations DRIVER_101 DRIVER_102 km
```

### Retrieve geohash

```redis
GEOHASH drivers:locations DRIVER_101
```

### Search drivers within 5 km

```redis
GEOSEARCH drivers:locations
FROMLONLAT 77.5946 12.9716
BYRADIUS 5 km
WITHDIST
ASC
```

### Remove a driver

```redis
ZREM drivers:locations DRIVER_101
```

### Delete the entire GEO index

```redis
DEL drivers:locations
```

**Warning:** `DEL` removes the entire index and all stored driver locations. Use it only for testing or administrative cleanup.

---

## ⚡ 11. How Redis GEO Improves Performance

Consider a ride-booking application with 10,000 active drivers.

### Traditional Approach

Without a geospatial index:

1. Fetch driver locations.
2. Iterate over all drivers.
3. Calculate geographical distance.
4. Filter drivers within 5 km.
5. Sort the matching drivers.

This creates unnecessary work when only a small geographical area is relevant.

### Redis GEO Approach

With Redis GEO:

1. Store driver locations in a GEO index.
2. Provide the passenger's coordinates.
3. Execute GEOSEARCH.
4. Redis finds the matching geographical members.

Redis performs the geographical search internally rather than requiring your Spring Boot application to iterate over every driver.

The actual performance depends on dataset size, geographic distribution, Redis infrastructure, and result count.

---

## 🔄 12. Integration with Ride Booking Service

The Location Service is designed to work with the Booking Service.

Example ride-booking workflow:

```text
Passenger requests ride
          |
          v
    Booking Service
          |
          v
    Location Service
          |
          v
       Redis GEO
          |
          v
   Find Drivers within 5 KM
          |
          v
  Return Nearby Driver IDs
          |
          v
    Booking Service
          |
          v
  WebSocket / STOMP Service
          |
          v
 Notify Nearby Drivers
          |
          v
    Driver Accepts Ride
```

### Why Separate Location Service?

Separation of responsibilities provides:

- Independent scaling.
- Dedicated location management.
- Reduced database load.
- Reusable location APIs.
- Better service isolation.
- Easier integration with booking and driver services.

---

## 🛠️ 13. Important Production Considerations

For a production-ready ride-booking platform, consider implementing the following improvements:

1. **Driver Availability:** Maintain a separate availability status so unavailable drivers are not offered rides.

2. **Location Updates:** Periodically update driver coordinates as drivers move.

3. **Stale Location Cleanup:** Remove inactive drivers whose location updates have expired.

4. **Redis Persistence:** Configure Redis persistence if location recovery is required.

5. **Configurable Search Radius:** Make the 5 km radius configurable instead of hardcoding it.

6. **Pagination and Limits:** Limit the number of nearby drivers returned to avoid unnecessary processing.

7. **Concurrency:** Handle simultaneous location updates from multiple drivers.

8. **Security:** Protect location APIs with authentication and authorization.

9. **Driver Lifecycle:** Remove or mark drivers unavailable when they log out or disconnect.

10. **Monitoring:** Monitor Redis latency, memory consumption, and GEO search performance.

11. **Redis Cluster:** Consider appropriate Redis Cluster design when scaling the application.

12. **Atomic Updates:** Use GEOADD directly for coordinate updates rather than removing and re-adding the same member.

---

## 📁 14. Suggested Project Structure

```text
LocationService/
│
├── src/
│   └── main/
│       ├── java/
│       │   └── org/example/locationservice/
│       │       │
│       │       ├── Controller/
│       │       │   └── RedisTestController.java
│       │       │
│       │       ├── DTOs/
│       │       │   └── LocationDto.java
│       │       │
│       │       ├── Services/
│       │       │   └── RedisTestService.java
│       │       │
│       │       ├── Config/
│       │       │   └── RedisConfig.java
│       │       │
│       │       └── LocationServiceApplication.java
│       │
│       └── resources/
│           └── application.properties
│
├── build.gradle
├── settings.gradle
└── README.md
```

---

## 🎯 15. Learning Outcomes

By implementing this service, you will understand:

- How Redis works as an in-memory data store.
- How Redis GEO internally represents geographical locations.
- How Spring Data Redis integrates with Spring Boot.
- How to use RedisTemplate.
- How to add and update geographical coordinates.
- How to perform radius-based geographical searches.
- How to retrieve geographical distances and hashes.
- How to integrate a location microservice into a ride-booking architecture.
- How to use Redis CLI for debugging and verification.

---

## 👨‍💻 Author

**Rocky Tapader**

Data Engineer | Backend Developer

Interested in Distributed Systems, Microservices, Java, Spring Boot, Redis, and Cloud Technologies.

---

## ⭐ Future Enhancements

- Integrate Redis GEO with Eureka Service Discovery.
- Integrate Location Service with Booking Service using Retrofit.
- Implement real-time driver tracking.
- Integrate WebSocket/STOMP for nearby driver notifications.
- Implement driver availability management.
- Add automatic cleanup of inactive driver locations.
- Introduce configurable search radius and driver ranking.
