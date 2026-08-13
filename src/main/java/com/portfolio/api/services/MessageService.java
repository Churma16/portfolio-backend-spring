package com.portfolio.api.services;

import com.portfolio.api.models.Message;
import com.portfolio.api.repositories.MessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageRepository repository;

    public List<Message> getAllMessages() {
        return repository.findAllByOrderByCreatedAtDesc();
    }

    public Message saveMessage(Message message) {
        return repository.save(message);
    }

    public Optional<Message> getMessageById(Long id) {
        return repository.findById(id);
    }

    public void deleteMessage(Long id) {
        repository.deleteById(id);
    }
}
