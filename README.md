# Ride Booking – Location Service

A Spring Boot microservice responsible for managing real-time geographical locations of drivers in a ride-booking application using **Redis Geospatial**.

The service stores driver coordinates (latitude and longitude), updates their locations, removes location records, and searches for nearby drivers within a specified geographical radius.

It is designed to integrate with a distributed ride-booking microservices architecture, where the Booking Service can request nearby available drivers when a passenger books a ride.

## 🚀 Features

- **Redis Geospatial Integration:** Uses Redis GEO commands to efficiently store and manage geographical coordinates.
- **Add Driver Location:** Stores a driver's geographical coordinates in Redis.
- **Update Driver Location:** Updates existing driver coordinates using the same Redis Geo member.
- **Find Nearby Drivers:** Searches for drivers within a specified radius.
- **Remove Driver Location:** Removes driver location records from Redis.
- **Distance-Based Search:** Supports geographical radius-based searching in kilometres.
- **RESTful APIs:** Exposes location management functionality through Spring Boot REST endpoints.

## 🛠️ Technology Stack

| Technology | Purpose |
|---|---|
| Java | Programming Language |
| Spring Boot | Backend Framework |
| Spring Web | REST API Development |
| Spring Data Redis | Redis Integration |
| Redis | Geospatial Data Storage |
| Gradle | Build Automation |
| Postman | API Testing |

## 🏗️ Architecture

```text
             Driver Application
                     |
                     | Driver Coordinates
                     v
          +-----------------------+
          |    LocationService   |
          |      Spring Boot     |
          +-----------------------+
                     |
                     v
          +-----------------------+
          |   RedisTestService    |
          |  Business Logic Layer |
          +-----------------------+
                     |
                     v
          +-----------------------+
          |     Redis Geo         |
          |   drivers:locations   |
          +-----------------------+
                     |
          +----------+-----------+
          |                      |
          v                      v
     Add/Update             GEOSEARCH
     Coordinates            Nearby Drivers
          |                      |
          +----------+-----------+
                     |
                     v
              Driver IDs
                     |
                     v
                BookingService
```

## 📍 Redis Geospatial

Redis Geospatial provides functionality for storing geographical coordinates and performing location-based queries.

This project uses the Redis Geo key:

```redis
drivers:locations
```

Each driver is stored as a member with its geographical coordinates.

### Add Driver Location

```redis
GEOADD drivers:locations 77.5946 12.9716 driver:101
```

**Syntax:**

```redis
GEOADD key longitude latitude member
```

### Find Nearby Drivers

```redis
GEOSEARCH drivers:locations
FROMLONLAT 77.5946 12.9716
BYRADIUS 5 km
ASC
WITHDIST
```

This searches for drivers within a 5 km radius and sorts the results by distance in ascending order.

### Get Driver Coordinates

```redis
GEOPOS drivers:locations driver:101
```

### Calculate Distance Between Drivers

```redis
GEODIST drivers:locations driver:101 driver:102 km
```

### Remove Driver Location

```redis
ZREM drivers:locations driver:101
```

## ⚙️ Installation and Setup

### Prerequisites

- Java 25
- Redis Server
- Gradle
- IntelliJ IDEA (optional)
- Postman (optional)

### 1. Clone the Repository

```bash
git clone https://github.com/Rocky0412/ride-booking-location-service.git

cd ride-booking-location-service
```

### 2. Start Redis

If Redis is installed using Homebrew on macOS:

```bash
brew services start redis
```

Verify the Redis connection:

```bash
redis-cli ping
```

Expected output:

```text
PONG
```

### 3. Configure Redis

Add the following configuration to `application.properties`:

```properties
spring.application.name=LocationService

spring.data.redis.host=localhost
spring.data.redis.port=6379

server.port=8081
```

### 4. Run the Application

```bash
./gradlew bootRun
```

The application will start on:

```text
http://localhost:8081
```

## 🔗 REST API Endpoints

Base URL:

```text
http://localhost:8081/api/v1/location
```

| HTTP Method | Endpoint | Description |
|---|---|---|
| GET | `/test` | Test Redis connection |
| POST | `/addDriver` | Add or update driver location |
| POST | `/nearBy` | Find nearby drivers |
| DELETE | `/removeDriver/{driverId}` | Remove driver location |

### 1. Test Redis Connection

```http
GET /api/v1/location/test
```

### 2. Add Driver Location

```http
POST /api/v1/location/addDriver
Content-Type: application/json
```

Request Body:

```json
{
    "id": "driver:101",
    "latitude": 12.9716,
    "longitude": 77.5946
}
```

### 3. Find Nearby Drivers

```http
POST /api/v1/location/nearBy
Content-Type: application/json
```

Request Body:

```json
{
    "id": "passenger:101",
    "latitude": 12.9716,
    "longitude": 77.5946
}
```

The service searches for drivers within a default radius of 5 km.

Example Response:

```json
[
    "driver:101",
    "driver:102",
    "driver:104"
]
```

### 4. Remove Driver Location

```http
DELETE /api/v1/location/removeDriver/driver:101
```

## 📂 Project Structure

```text
LocationService/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── org/example/locationservice/
│   │   │       │
│   │   │       ├── Controller/
│   │   │       │   └── RedisTestController.java
│   │   │       │
│   │   │       ├── DTOs/
│   │   │       │   └── LocationDto.java
│   │   │       │
│   │   │       ├── Services/
│   │   │       │   └── RedisTestService.java
│   │   │       │
│   │   │       └── LocationServiceApplication.java
│   │   │
│   │   └── resources/
│   │       └── application.properties
│   │
│   └── test/
│
├── build.gradle
├── settings.gradle
└── README.md
```

## 🚕 Integration with Ride Booking Architecture

This Location Service is intended to work as part of a distributed ride-booking application.

Typical workflow:

1. Drivers periodically send their current geographical coordinates.
2. LocationService updates driver locations in Redis.
3. A passenger requests a ride.
4. BookingService sends the passenger's coordinates to LocationService.
5. LocationService searches Redis Geo for nearby drivers.
6. Nearby driver IDs are returned to BookingService.
7. BookingService can filter available drivers and notify them using WebSocket/STOMP.
8. A driver accepts the ride request.

## 🔮 Future Enhancements

- Driver availability management.
- Real-time driver location updates.
- Automatic removal of stale driver locations.
- Distance-based driver ranking.
- Integration with Eureka Service Discovery.
- Inter-service communication with BookingService.
- WebSocket/STOMP-based driver notifications.
- Docker containerization.
- Unit and integration testing.

## 👨‍💻 Author

**Rocky Tapader**

Data Engineer | Backend Developer

- GitHub: [Rocky0412](https://github.com/Rocky0412)

## 📄 License

This project is intended for learning, experimentation, and development of a ride-booking microservices architecture.
