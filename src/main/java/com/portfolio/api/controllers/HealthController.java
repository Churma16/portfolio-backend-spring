package com.portfolio.api.controllers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("")
@RequiredArgsConstructor
public class HealthController {

    private final RedisConnectionFactory redisConnectionFactory;

    @GetMapping
    public ResponseEntity<Map<String, String>> root() {
        return ResponseEntity.ok(Map.of("message", "API is running (Java Spring Boot)"));
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        boolean isRedisAlive = false;
        long startTimeNano = System.nanoTime();

        try {
            if (redisConnectionFactory != null) {
                try (RedisConnection redisConnection = redisConnectionFactory.getConnection()) {
                    String pingResult = redisConnection.ping();
                    isRedisAlive = "PONG".equalsIgnoreCase(pingResult);
                }
            }
        } catch (Exception exception) {
            log.warn("Redis health check connection failed: {}", exception.getMessage());
            isRedisAlive = false;
        }

        long endTimeNano = System.nanoTime();
        double durationMilliseconds = (endTimeNano - startTimeNano) / 1_000_000.0;
        double roundedProcessingTime = BigDecimal.valueOf(durationMilliseconds)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();

        Map<String, Object> responsePayload = new LinkedHashMap<>();
        responsePayload.put("status", "ok");
        responsePayload.put("redis_alive", isRedisAlive);
        responsePayload.put("server_time", Instant.now().getEpochSecond());
        responsePayload.put("redis_processing_time", roundedProcessingTime);

        return ResponseEntity.ok(responsePayload);
    }
}
