package com.portfolio.api.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.portfolio.api.models.Message;
import com.portfolio.api.repositories.MessageRepository;
import com.portfolio.api.services.RateLimiterService;
import com.portfolio.api.services.TelemetryService;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.io.InputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MessageTelemetryIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private RateLimiterService rateLimiterService;

    @Autowired
    private TelemetryService telemetryService;

    @Autowired
    private ObjectMapper objectMapper;

    private HttpServer mockMonitorServer;
    private final List<Map<String, Object>> capturedTelemetry = Collections.synchronizedList(new ArrayList<>());
    private CountDownLatch latch;

    @BeforeEach
    void setUp() throws Exception {
        messageRepository.deleteAll();
        rateLimiterService.reset();
        capturedTelemetry.clear();

        mockMonitorServer = HttpServer.create(new InetSocketAddress(0), 0);
        mockMonitorServer.createContext("/telemetry", exchange -> {
            try (InputStream is = exchange.getRequestBody()) {
                String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
                Map<String, Object> map = objectMapper.readValue(body, Map.class);
                capturedTelemetry.add(map);
            }
            exchange.sendResponseHeaders(200, 0);
            exchange.close();
            if (latch != null) {
                latch.countDown();
            }
        });
        mockMonitorServer.start();

        int port = mockMonitorServer.getAddress().getPort();
        ReflectionTestUtils.setField(telemetryService, "monitorUrl", "http://127.0.0.1:" + port + "/telemetry");
    }

    @AfterEach
    void tearDown() {
        ReflectionTestUtils.setField(telemetryService, "monitorUrl", "");
        if (mockMonitorServer != null) {
            mockMonitorServer.stop(0);
        }
    }

    @Test
    @DisplayName("Valid contact form POST emits contact_submit and http_request telemetry")
    void testValidContactEmitsTelemetry() throws Exception {
        // We expect at least 2 telemetry payloads: 1 contact_submit event + 1 http_request middleware interceptor
        latch = new CountDownLatch(2);

        Message validMessage = Message.builder()
                .name("Alice Contact")
                .email("alice@example.com")
                .content("Inquiring about collaboration")
                .build();

        mockMvc.perform(post("/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validMessage)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.code", is(200)));

        boolean reached = latch.await(3, TimeUnit.SECONDS);
        assertTrue(reached, "Expected at least 2 telemetry events dispatched");

        boolean hasContactSubmit = capturedTelemetry.stream()
                .anyMatch(t -> "spring".equals(t.get("source")) && "contact_submit".equals(t.get("type")));
        boolean hasHttpRequest = capturedTelemetry.stream()
                .anyMatch(t -> "spring".equals(t.get("source")) && "http_request".equals(t.get("type"))
                        && Integer.valueOf(200).equals(t.get("status_code")));

        assertTrue(hasContactSubmit, "Expected contact_submit event");
        assertTrue(hasHttpRequest, "Expected http_request event");
    }

    @Test
    @DisplayName("Honeypot form POST emits spam_blocked event with reason honeypot and strictly no PII")
    void testHoneypotEmitsSpamBlockedTelemetry() throws Exception {
        latch = new CountDownLatch(2);

        Message honeypotMessage = Message.builder()
                .name("Spammer")
                .email("spammer@evil.com")
                .content("Spam message content")
                .gotcha("https://spam.url")
                .build();

        mockMvc.perform(post("/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(honeypotMessage)))
                .andExpect(status().isOk());

        boolean reached = latch.await(3, TimeUnit.SECONDS);
        assertTrue(reached, "Expected spam_blocked and http_request telemetry events");

        Map<String, Object> spamEvent = capturedTelemetry.stream()
                .filter(t -> "spam_blocked".equals(t.get("type")))
                .findFirst()
                .orElse(null);

        assertNotNull(spamEvent, "Expected spam_blocked event");
        assertEquals("spring", spamEvent.get("source"));

        Map<?, ?> meta = (Map<?, ?>) spamEvent.get("metadata");
        assertNotNull(meta);
        assertEquals("honeypot", meta.get("reason"));
        assertNull(meta.get("email"), "Strictly NO email in metadata");
        assertNull(meta.get("name"), "Strictly NO name in metadata");
    }

    @Test
    @DisplayName("GET endpoint emits http_request telemetry via interceptor")
    void testGetEmitsHttpRequestTelemetry() throws Exception {
        latch = new CountDownLatch(1);

        mockMvc.perform(get("/health"))
                .andExpect(status().isOk());

        boolean reached = latch.await(3, TimeUnit.SECONDS);
        assertTrue(reached, "Expected http_request telemetry event for /health");

        Map<String, Object> httpTelemetry = capturedTelemetry.stream()
                .filter(t -> "http_request".equals(t.get("type")))
                .findFirst()
                .orElse(null);

        assertNotNull(httpTelemetry);
        assertEquals("spring", httpTelemetry.get("source"));
        assertEquals(200, httpTelemetry.get("status_code"));
        assertNotNull(httpTelemetry.get("endpoint"));
        assertNotNull(httpTelemetry.get("duration_ms"));
    }
}
