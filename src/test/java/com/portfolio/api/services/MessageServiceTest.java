package com.portfolio.api.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.portfolio.api.models.Message;
import com.portfolio.api.repositories.MessageRepository;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.InputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MessageServiceTest {

    @Mock
    private MessageRepository repository;

    private ObjectMapper objectMapper = new ObjectMapper();
    private MessageService messageService;
    private HttpServer mockServer;
    private AtomicReference<Map<String, Object>> capturedPayload = new AtomicReference<>();
    private CountDownLatch latch = new CountDownLatch(1);

    @BeforeEach
    void setUp() throws Exception {
        mockServer = HttpServer.create(new InetSocketAddress(0), 0);
        mockServer.createContext("/api/notify", exchange -> {
            try (InputStream is = exchange.getRequestBody()) {
                String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
                Map<String, Object> map = objectMapper.readValue(body, Map.class);
                capturedPayload.set(map);
            }
            byte[] resp = "{\"success\":true}".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, resp.length);
            exchange.getResponseBody().write(resp);
            exchange.close();
            latch.countDown();
        });
        mockServer.start();

        messageService = new MessageService(repository, objectMapper);
        int port = mockServer.getAddress().getPort();
        ReflectionTestUtils.setField(messageService, "notifierUrl", "http://127.0.0.1:" + port + "/api/notify");
    }

    @AfterEach
    void tearDown() {
        if (mockServer != null) {
            mockServer.stop(0);
        }
    }

    @Test
    @DisplayName("saveMessage should persist message and dispatch notification to portfolio-notifier")
    void testSaveMessageDispatchesNotification() throws Exception {
        Message inputMessage = Message.builder()
                .name("Spring Client")
                .email("spring@example.com")
                .content("Hello from Spring Boot integration test")
                .build();

        when(repository.save(any(Message.class))).thenReturn(inputMessage);

        Message saved = messageService.saveMessage(inputMessage);
        assertNotNull(saved);
        verify(repository).save(inputMessage);

        boolean reached = latch.await(3, TimeUnit.SECONDS);
        assertTrue(reached, "Expected notification to be received by mock server within 3 seconds");

        Map<String, Object> payload = capturedPayload.get();
        assertNotNull(payload);
        assertEquals("Spring Client", payload.get("name"));
        assertEquals("spring@example.com", payload.get("email"));
        assertEquals("Hello from Spring Boot integration test", payload.get("message"));
        assertEquals("spring", payload.get("source"));
    }
}
