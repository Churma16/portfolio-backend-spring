package com.portfolio.api.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class TelemetryServiceTest {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private HttpServer mockServer;
    private int mockPort;

    @BeforeEach
    void setUp() throws Exception {
        mockServer = HttpServer.create(new InetSocketAddress(0), 0);
        mockPort = mockServer.getAddress().getPort();
    }

    @AfterEach
    void tearDown() {
        if (mockServer != null) {
            mockServer.stop(0);
        }
    }

    @Test
    @DisplayName("Should be disabled and return completed future when monitor URL is empty or null")
    void testDisabledWhenMonitorUrlEmpty() {
        TelemetryService serviceEmpty = new TelemetryService(objectMapper, "");
        assertFalse(serviceEmpty.isEnabled());
        assertNull(serviceEmpty.sendHttpRequestTelemetry("/api/health", 200, 10).join());
        assertNull(serviceEmpty.sendContactSubmit().join());
        assertNull(serviceEmpty.sendSpamBlocked("honeypot").join());

        TelemetryService serviceNull = new TelemetryService(objectMapper, null);
        assertFalse(serviceNull.isEnabled());
        assertNull(serviceNull.sendHttpRequestTelemetry("/api/health", 200, 10).join());
    }

    @Test
    @DisplayName("Should send http_request telemetry with correct JSON payload")
    void testSendHttpRequestTelemetry() throws Exception {
        AtomicReference<Map<String, Object>> captured = new AtomicReference<>();
        CountDownLatch latch = new CountDownLatch(1);

        mockServer.createContext("/api/telemetry", exchange -> {
            try (InputStream is = exchange.getRequestBody()) {
                String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
                Map<String, Object> map = objectMapper.readValue(body, Map.class);
                captured.set(map);
            }
            byte[] resp = "{\"status\":\"ok\"}".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, resp.length);
            exchange.getResponseBody().write(resp);
            exchange.close();
            latch.countDown();
        });
        mockServer.start();

        String monitorUrl = "http://127.0.0.1:" + mockPort + "/api/telemetry";
        TelemetryService service = new TelemetryService(objectMapper, monitorUrl);

        assertTrue(service.isEnabled());
        CompletableFuture<Void> future = service.sendHttpRequestTelemetry("/api/messages", 200, 42);
        future.get(3, TimeUnit.SECONDS);

        assertTrue(latch.await(3, TimeUnit.SECONDS));
        Map<String, Object> payload = captured.get();
        assertNotNull(payload);
        assertEquals("spring", payload.get("source"));
        assertEquals("http_request", payload.get("type"));
        assertEquals("/api/messages", payload.get("endpoint"));
        assertEquals(200, payload.get("status_code"));
        assertEquals(42, payload.get("duration_ms"));
    }

    @Test
    @DisplayName("Should send contact_submit event payload")
    void testSendContactSubmit() throws Exception {
        AtomicReference<Map<String, Object>> captured = new AtomicReference<>();
        CountDownLatch latch = new CountDownLatch(1);

        mockServer.createContext("/api/telemetry", exchange -> {
            try (InputStream is = exchange.getRequestBody()) {
                String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
                Map<String, Object> map = objectMapper.readValue(body, Map.class);
                captured.set(map);
            }
            exchange.sendResponseHeaders(200, 0);
            exchange.close();
            latch.countDown();
        });
        mockServer.start();

        String monitorUrl = "http://127.0.0.1:" + mockPort + "/api/telemetry";
        TelemetryService service = new TelemetryService(objectMapper, monitorUrl);

        CompletableFuture<Void> future = service.sendContactSubmit();
        future.get(3, TimeUnit.SECONDS);

        assertTrue(latch.await(3, TimeUnit.SECONDS));
        Map<String, Object> payload = captured.get();
        assertNotNull(payload);
        assertEquals("spring", payload.get("source"));
        assertEquals("contact_submit", payload.get("type"));
        assertNull(payload.get("metadata"));
    }

    @Test
    @DisplayName("Should send spam_blocked event with reason honeypot and strictly no PII")
    void testSendSpamBlocked() throws Exception {
        AtomicReference<Map<String, Object>> captured = new AtomicReference<>();
        CountDownLatch latch = new CountDownLatch(1);

        mockServer.createContext("/api/telemetry", exchange -> {
            try (InputStream is = exchange.getRequestBody()) {
                String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
                Map<String, Object> map = objectMapper.readValue(body, Map.class);
                captured.set(map);
            }
            exchange.sendResponseHeaders(200, 0);
            exchange.close();
            latch.countDown();
        });
        mockServer.start();

        String monitorUrl = "http://127.0.0.1:" + mockPort + "/api/telemetry";
        TelemetryService service = new TelemetryService(objectMapper, monitorUrl);

        CompletableFuture<Void> future = service.sendSpamBlocked("honeypot");
        future.get(3, TimeUnit.SECONDS);

        assertTrue(latch.await(3, TimeUnit.SECONDS));
        Map<String, Object> payload = captured.get();
        assertNotNull(payload);
        assertEquals("spring", payload.get("source"));
        assertEquals("spam_blocked", payload.get("type"));
        Map<?, ?> meta = (Map<?, ?>) payload.get("metadata");
        assertNotNull(meta);
        assertEquals("honeypot", meta.get("reason"));
        assertNull(meta.get("email"));
        assertNull(meta.get("name"));
    }

    @Test
    @DisplayName("Should swallow exceptions silently when monitor is unreachable")
    void testSwallowUnreachableMonitor() {
        // Pointing to a dead port that is not listening
        String deadUrl = "http://127.0.0.1:54321/api/telemetry";
        TelemetryService service = new TelemetryService(objectMapper, deadUrl);

        assertDoesNotThrow(() -> {
            CompletableFuture<Void> future = service.sendHttpRequestTelemetry("/api/messages", 500, 100);
            future.get(2, TimeUnit.SECONDS);
        });
    }

    @Test
    @DisplayName("Should swallow exceptions silently when monitor times out (>100ms)")
    void testSwallowMonitorTimeout() {
        mockServer.createContext("/api/telemetry", exchange -> {
            try {
                // Sleep longer than the 100ms timeout
                Thread.sleep(300);
            } catch (InterruptedException ignored) {
            }
            exchange.sendResponseHeaders(200, 0);
            exchange.close();
        });
        mockServer.start();

        String slowUrl = "http://127.0.0.1:" + mockPort + "/api/telemetry";
        TelemetryService service = new TelemetryService(objectMapper, slowUrl);

        assertDoesNotThrow(() -> {
            CompletableFuture<Void> future = service.sendHttpRequestTelemetry("/api/slow", 200, 50);
            future.get(2, TimeUnit.SECONDS);
        });
    }
}
