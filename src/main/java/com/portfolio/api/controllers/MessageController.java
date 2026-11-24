package com.portfolio.api.controllers;

import com.portfolio.api.dtos.ApiResponse;
import com.portfolio.api.models.Message;
import com.portfolio.api.services.MessageService;
import com.portfolio.api.services.RateLimiterService;
import com.portfolio.api.services.TelemetryService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService service;
    private final RateLimiterService rateLimiterService;
    private final TelemetryService telemetryService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Message>>> getAllMessages() {
        List<Message> list = service.getAllMessages();
        return ResponseEntity.ok(ApiResponse.successWithCount(
                200,
                "Messages retrieved successfully",
                list,
                list.size()
        ));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Message>> createMessage(
            @Valid @RequestBody Message message,
            HttpServletRequest request) {
        String clientIp = extractClientIp(request);
        if (!rateLimiterService.tryAcquire(clientIp)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(ApiResponse.error(429, "Too many requests. Please try again later."));
        }

        if (message.getGotcha() != null && !message.getGotcha().trim().isEmpty()) {
            if (telemetryService != null) {
                telemetryService.sendSpamBlocked("honeypot");
            }
            return ResponseEntity.ok(ApiResponse.success(200, "Message sent successfully", message));
        }

        Message saved = service.saveMessage(message);
        if (telemetryService != null) {
            telemetryService.sendContactSubmit();
        }
        return ResponseEntity.ok(ApiResponse.success(200, "Message sent successfully", saved));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteMessage(@PathVariable Long id) {
        if (service.getMessageById(id).isPresent()) {
            service.deleteMessage(id);
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error(404, "Message not found"));
    }

    private String extractClientIp(HttpServletRequest request) {
        if (request == null) {
            return "127.0.0.1";
        }
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isBlank()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr() != null ? request.getRemoteAddr() : "127.0.0.1";
    }
}
