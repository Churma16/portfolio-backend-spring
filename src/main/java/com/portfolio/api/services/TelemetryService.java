package com.portfolio.api.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
public class TelemetryService {

    private final String monitorUrl;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    @Autowired
    public TelemetryService(
            ObjectMapper objectMapper,
            @Value("${portfolio.monitor.url:${MONITOR_URL:}}") String monitorUrl) {
        this(objectMapper, monitorUrl, HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(100))
                .build());
    }

    public TelemetryService(ObjectMapper objectMapper, String monitorUrl, HttpClient httpClient) {
        this.objectMapper = objectMapper;
        this.monitorUrl = monitorUrl != null ? monitorUrl.trim() : "";
        this.httpClient = httpClient;
    }

    public CompletableFuture<Void> sendHttpRequestTelemetry(String endpoint, int statusCode, long durationMs) {
        if (!isEnabled()) {
            return CompletableFuture.completedFuture(null);
        }
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("source", "spring");
        payload.put("type", "http_request");
        payload.put("endpoint", endpoint != null ? endpoint : "");
        payload.put("status_code", statusCode);
        payload.put("duration_ms", durationMs);
        return dispatchAsync(payload);
    }

    public CompletableFuture<Void> sendEvent(String type, Map<String, Object> metadata) {
        if (!isEnabled()) {
            return CompletableFuture.completedFuture(null);
        }
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("source", "spring");
        payload.put("type", type);
        if (metadata != null && !metadata.isEmpty()) {
            payload.put("metadata", metadata);
        }
        return dispatchAsync(payload);
    }

    public CompletableFuture<Void> sendContactSubmit() {
        return sendEvent("contact_submit", null);
    }

    public CompletableFuture<Void> sendSpamBlocked(String reason) {
        Map<String, Object> metadata = reason != null ? Map.of("reason", reason) : Collections.emptyMap();
        return sendEvent("spam_blocked", metadata);
    }

    public boolean isEnabled() {
        return monitorUrl != null && !monitorUrl.isEmpty();
    }

    public String getMonitorUrl() {
        return monitorUrl;
    }

    private CompletableFuture<Void> dispatchAsync(Map<String, Object> payload) {
        return CompletableFuture.runAsync(() -> {
            try {
                String json = objectMapper.writeValueAsString(payload);
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(monitorUrl))
                        .header("Content-Type", "application/json")
                        .timeout(Duration.ofMillis(100))
                        .POST(HttpRequest.BodyPublishers.ofString(json))
                        .build();

                httpClient.send(request, HttpResponse.BodyHandlers.discarding());
            } catch (Exception e) {
                log.debug("Telemetry dispatch error (swallowed): {}", e.getMessage());
            }
        });
    }
}
