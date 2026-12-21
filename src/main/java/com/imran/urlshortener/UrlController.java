package com.imran.urlshortener;
import java.net.URI;
import java.util.UUID;
import java.util.List;
import java.time.Duration;


import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;


@RestController
public class UrlController {
   
   
private final JdbcTemplate jdbcTemplate;
private final StringRedisTemplate redisTemplate;

public UrlController(JdbcTemplate jdbcTemplate,
                     StringRedisTemplate redisTemplate) {
    this.jdbcTemplate = jdbcTemplate;
    this.redisTemplate = redisTemplate;
}

    @GetMapping("/hello")
public String hello() {
    return "Hello, Imran!";
}

@GetMapping("/db-check")
public Long checkDatabase() {
    return jdbcTemplate.queryForObject(
        "SELECT COUNT(*) FROM urls", Long.class
    );
}

@PostMapping("/shorten")
public ResponseEntity<String> shortenUrl(
        @RequestParam String originalUrl) {

    // Validate the original URL
    try {
        URI uri = URI.create(originalUrl);

        if (!("http".equalsIgnoreCase(uri.getScheme()) ||
              "https".equalsIgnoreCase(uri.getScheme())) ||
              uri.getHost() == null) {

            return ResponseEntity.badRequest()
                    .body("Invalid URL");
        }

    } catch (IllegalArgumentException e) {
        return ResponseEntity.badRequest()
                .body("Invalid URL");
    }

    // Generate and store the short code
    String shortCode;
    int rowsInserted;

    do {
        shortCode = UUID.randomUUID().toString().substring(0, 8);

        rowsInserted = jdbcTemplate.update(
            "INSERT INTO urls (short_code, original_url) VALUES (?, ?) " +
            "ON CONFLICT (short_code) DO NOTHING",
            shortCode,
            originalUrl
        );

    } while (rowsInserted == 0);

    return ResponseEntity.ok(shortCode);
}



    @GetMapping("/{shortCode:[0-9a-f]{8}}")
public ResponseEntity<Void> redirectToOriginalUrl(
        @PathVariable String shortCode) {

    String cacheKey = "url:" + shortCode;
    String originalUrl = redisTemplate.opsForValue().get(cacheKey);
    boolean cacheHit = originalUrl != null;

    if (cacheHit) {

        int updated = jdbcTemplate.update(
            "UPDATE urls SET click_count = click_count + 1 " +
            "WHERE short_code = ?",
            shortCode
        );

        if (updated == 0) {
            redisTemplate.delete(cacheKey);
            return ResponseEntity.notFound().build();
        }

    } else {

        List<String> results = jdbcTemplate.queryForList(
            "UPDATE urls SET click_count = click_count + 1 " +
            "WHERE short_code = ? RETURNING original_url",
            String.class,
            shortCode
        );

        if (results.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        originalUrl = results.get(0);

        redisTemplate.opsForValue().set(
            cacheKey, originalUrl, Duration.ofMinutes(10)
        );
    }

    return ResponseEntity.status(302)
            .header("X-Cache", cacheHit ? "HIT" : "MISS")
            .location(URI.create(originalUrl))
            .build();
}

@GetMapping("/analytics/{shortCode}")
public ResponseEntity<Long> getAnalytics(
        @PathVariable String shortCode) {

    List<Long> results = jdbcTemplate.queryForList(
        "SELECT click_count FROM urls WHERE short_code = ?",
        Long.class,
        shortCode
    );

    if (results.isEmpty()) {
        return ResponseEntity.notFound().build();
    }

    return ResponseEntity.ok(results.get(0));
}
}

