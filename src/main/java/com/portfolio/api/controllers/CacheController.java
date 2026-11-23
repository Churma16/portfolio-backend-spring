package com.portfolio.api.controllers;

import com.portfolio.api.dtos.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

@Slf4j
@RestController
@RequestMapping("/cache")
@RequiredArgsConstructor
public class CacheController {

    private final RedisConnectionFactory redisConnectionFactory;

    @PostMapping("/flush")
    public ResponseEntity<ApiResponse<Map<String, Object>>> flushCache(
            @RequestBody(required = false) Map<String, String> requestPayload) {
        boolean redisFlushed = false;
        String prefix = (requestPayload != null && requestPayload.get("prefix") != null) 
                ? requestPayload.get("prefix") 
                : "all";

        try {
            if (redisConnectionFactory != null) {
                try (RedisConnection redisConnection = redisConnectionFactory.getConnection()) {
                    if ("all".equalsIgnoreCase(prefix) || prefix.isBlank()) {
                        redisConnection.serverCommands().flushDb();
                    } else {
                        byte[] patternBytes = (prefix + "*").getBytes(StandardCharsets.UTF_8);
                        Set<byte[]> matchedKeys = redisConnection.keyCommands().keys(patternBytes);
                        if (matchedKeys != null && !matchedKeys.isEmpty()) {
                            byte[][] keysArray = matchedKeys.toArray(new byte[0][]);
                            redisConnection.keyCommands().del(keysArray);
                        }
                    }
                    redisFlushed = true;
                    log.info("Redis cache successfully invalidated for Java backend with scope: {}", prefix);
                }
            }
        } catch (Exception exception) {
            log.warn("Redis flush execution failed: {}", exception.getMessage());
            redisFlushed = false;
        }

        Map<String, Object> responseData = new LinkedHashMap<>();
        responseData.put("backend", "spring");
        responseData.put("prefix", prefix);
        responseData.put("redis_flushed", redisFlushed);
        responseData.put("flushed_at", Instant.now().toString());

        return ResponseEntity.ok(ApiResponse.success(200, "Java cache flushed successfully", responseData));
    }
}
