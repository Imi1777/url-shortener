# ShortLink — URL Shortener & Analytics

A full-stack URL shortening application that generates short links,
redirects users to their original URLs, and tracks click counts.

## Features

- Generate eight-character short URL codes
- Redirect users to their original URLs
- Track click counts
- Store URL mappings persistently in PostgreSQL
- Cache frequently accessed URLs using Redis
- Handle duplicate short codes
- Validate incoming URLs
- Provide a browser-based user interface

## Technologies Used

| Technology | Purpose |
|---|---|
| Java | Backend programming language |
| Spring Boot | REST API and application server |
| PostgreSQL | Persistent data storage |
| Redis | URL caching |
| JdbcTemplate | Database operations |
| Docker | Database and cache containers |
| HTML, CSS, JavaScript | Frontend interface |
| Maven | Dependency and build management |

## System Architecture

Browser → Spring Boot → PostgreSQL
                  ↓
                Redis

PostgreSQL stores URL mappings and click counts.
Redis caches URL mappings for 10 minutes.

When a short URL is accessed, the application checks Redis first.
If the URL is not cached, it retrieves the original URL from PostgreSQL
and stores it in Redis.

The click count is updated in PostgreSQL on both cache hits and misses.

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | /shorten | Generate a short URL |
| GET | /{shortCode} | Redirect to the original URL |
| GET | /analytics/{shortCode} | Retrieve click count |

## Database Schema

The PostgreSQL `urls` table contains:

- id — Primary key
- short_code — Unique short URL identifier
- original_url — Original destination
- click_count — Number of redirect requests
- created_at — Creation timestamp

## Running Locally

Prerequisites:
- Java 21 or compatible newer JDK
- Docker
- Configured PostgreSQL and Redis containers

Start the existing containers:

```bash
docker start url-shortener-db
docker start url-shortener-redis
```

Set the local database password and start the application:

```bash
export DB_PASSWORD="your-local-database-password"
./mvnw spring-boot:run
```

Open http://localhost:8080 in your browser.

## Testing

Manually verified:

- Successful URL shortening
- HTTP 302 redirects
- HTTP 400 for invalid URLs
- HTTP 404 for nonexistent short codes
- Persistence after application restart
- Redis cache hits and misses
- Click count updates

## What I Learned

- Building REST APIs with Spring Boot
- Integrating relational databases
- Handling short-code collisions
- Implementing cache-aside caching
- Connecting frontend and backend components
- Debugging application and database issues

## Future Improvements

- Automated integration testing
- Rate limiting
- Custom short links
- Redis failure handling
- Performance benchmarking
- Cloud deployment

## Author

Imran Hamad

Computer Science student at The Ohio State University

