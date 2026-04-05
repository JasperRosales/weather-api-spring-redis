# Weather API with Redis Caching

A Spring Boot REST API that fetches weather data from Visual Crossing Weather API and implements Redis caching to improve performance and reduce external API calls.
https://roadmap.sh/projects/weather-api-wrapper-service


## Features

- ✅ RESTful API endpoint for weather data retrieval
- ✅ Redis caching with configurable TTL (30 minutes default)
- ✅ Reactive programming with Spring WebFlux
- ✅ Comprehensive error handling
- ✅ Input validation and sanitization
- ✅ Unit tests with Mockito
- ✅ Automatic retry logic for failed API calls

## Tech Stack

- **Java 17**
- **Spring Boot 3.5.13**
- **Spring WebFlux** (Reactive programming)
- **Spring Data Redis** (Reactive Redis support)
- **Maven** (Build tool)
- **JUnit 5 & Mockito** (Testing)

## Prerequisites

- Java 17 or higher
- Maven 3.x
- Redis server running on `localhost:6379` (or configure in `application.properties`)

## Getting Started

### 1. Clone the repository

```bash
git clone <repository-url>
cd weather-api-spring-redis
```

### 2. Start Redis

Make sure Redis is running locally:

```bash
# Using Docker
docker run -d -p 6379:6379 redis:latest

# Or install Redis locally
# macOS: brew install redis && brew services start redis
# Linux: sudo apt-get install redis-server && sudo service redis-server start
```

### 3. Configure API Key

The Visual Crossing API key is already configured in `application.properties`. For production, consider using environment variables:

```properties
weather.api.key=${WEATHER_API_KEY:LDNQ9S878PJ5RDLVLSH9FWGDN}
```

### 4. Build and Run

```bash
# Build the project
./mvnw clean package

# Run the application
./mvnw spring-boot:run
```

The API will start on `http://localhost:8080`.

## API Usage

### Get Weather by Location

**Endpoint:** `GET /api/weather/{location}`

**Parameters:**
- `location` (path parameter): City name or location query (e.g., "Manila", "New York", "London")

**Example Request:**

```bash
curl http://localhost:8080/api/weather/Manila
```

**Example Response:**

```json
{
  "queryCost": "1",
  "latitude": 14.6,
  "longitude": 120.98,
  "resolvedAddress": "Manila, National Capital Region, Philippines",
  "address": "Manila",
  "timezone": "Asia/Manila",
  "tzoffset": 8.0,
  "description": "...",
  "currentConditions": {
    "datetime": "10:00:00",
    "temp": 86.5,
    "feelslike": 95.2,
    "humidity": 70.0,
    "conditions": "Partly cloudy",
    ...
  },
  "days": [...]
}
```

### Error Responses

**400 Bad Request** - Invalid or empty location parameter
```json
{
  "timestamp": "2026-04-05T02:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Location parameter cannot be empty",
  "path": "/api/weather/"
}
```

**404 Not Found** - Location not found
```json
{
  "timestamp": "2026-04-05T02:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Location not found",
  "path": "/api/weather/InvalidLocation123"
}
```

**500 Internal Server Error** - API or cache errors
```json
{
  "timestamp": "2026-04-05T02:00:00",
  "status": 500,
  "error": "Internal Server Error",
  "message": "An unexpected error occurred",
  "path": "/api/weather/Manila"
}
```

## Configuration

Edit `src/main/resources/application.properties`:

```properties
# Application name
spring.application.name=weather-api

# Redis Configuration
spring.data.redis.host=localhost
spring.data.redis.port=6379
spring.data.redis.timeout=60000

# Visual Crossing Weather API
weather.api.base-url=https://weather.visualcrossing.com/VisualCrossingWebServices/rest/services/timeline
weather.api.key=YOUR_API_KEY
weather.api.unit-group=us
weather.api.content-type=json

# Cache TTL in seconds (default: 1800 = 30 minutes)
weather.cache.ttl=1800
```

## How Caching Works

1. **Cache Key Format:** `weather:{location}` (lowercase)
2. **Cache Hit:** Returns data immediately from Redis
3. **Cache Miss:** 
   - Fetches data from Visual Crossing API
   - Stores result in Redis with TTL
   - Returns data to client
4. **Cache Expiration:** Data expires after configured TTL (default: 30 minutes)

## Running Tests

```bash
# Run all tests
./mvnw test

# Run specific test class
./mvnw test -Dtest=WeatherServiceTest
```


## Performance Benefits

- **Reduced API calls:** Subsequent requests for the same location are served from cache
- **Faster response times:** Redis cache typically responds in <10ms vs 200-500ms for external API
- **Cost savings:** Fewer calls to paid Visual Crossing API
- **Rate limit protection:** Prevents hitting API rate limits

## Monitoring Cache Performance

Check application logs for cache hit/miss information:

```
INFO  c.a.w.service.WeatherService - Cache HIT for location: Manila
INFO  c.a.w.service.WeatherService - Cache MISS for location: Tokyo
INFO  c.a.w.service.WeatherService - Cached weather data for location: Tokyo
```

## License

This project is open source and available under the MIT License.

## Author

Built with GitHub Copilot CLI
