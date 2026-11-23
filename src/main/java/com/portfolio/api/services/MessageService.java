package com.portfolio.api.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.portfolio.api.models.Message;
import com.portfolio.api.repositories.MessageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageRepository repository;
    private final ObjectMapper objectMapper;

    @Value("${NOTIFIER_URL:http://portfolio-notifier:8080/api/notify}")
    private String notifierUrl;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    public List<Message> getAllMessages() {
        return repository.findAllByOrderByCreatedAtDesc();
    }

    public Message saveMessage(Message message) {
        Message saved = repository.save(message);
        dispatchNotificationAsync(saved.getName(), saved.getEmail(), saved.getContent());
        return saved;
    }

    public void dispatchNotificationAsync(String name, String email, String content) {
        CompletableFuture.runAsync(() -> {
            try {
                Map<String, String> payload = Map.of(
                        "name", name != null ? name : "",
                        "email", email != null ? email : "",
                        "message", content != null ? content : "",
                        "source", "spring"
                );
                String json = objectMapper.writeValueAsString(payload);

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(notifierUrl))
                        .header("Content-Type", "application/json")
                        .timeout(Duration.ofSeconds(5))
                        .POST(HttpRequest.BodyPublishers.ofString(json))
                        .build();

                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() >= 200 && response.statusCode() < 300) {
                    log.info("Contact notification sent to portfolio-notifier for: {}", email);
                } else {
                    log.warn("portfolio-notifier returned non-2xx status: {}", response.statusCode());
                }
            } catch (Exception e) {
                log.warn("Failed to dispatch notification to portfolio-notifier: {}", e.getMessage());
            }
        });
    }

    public Optional<Message> getMessageById(Long id) {
        return repository.findById(id);
    }

    public void deleteMessage(Long id) {
        repository.deleteById(id);
    }
}
