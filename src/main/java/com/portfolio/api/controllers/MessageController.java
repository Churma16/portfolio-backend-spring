package com.portfolio.api.controllers;

import com.portfolio.api.dtos.ApiResponse;
import com.portfolio.api.models.Message;
import com.portfolio.api.services.MessageService;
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
    public ResponseEntity<ApiResponse<Message>> createMessage(@Valid @RequestBody Message message) {
        Message saved = service.saveMessage(message);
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
}
