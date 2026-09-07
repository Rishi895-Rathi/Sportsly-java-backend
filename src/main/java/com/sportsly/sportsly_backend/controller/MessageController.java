package com.sportsly.sportsly_backend.controller;

import com.sportsly.sportsly_backend.dto.SendMessageDTO;
import com.sportsly.sportsly_backend.entity.Message;
import com.sportsly.sportsly_backend.entity.User;
import com.sportsly.sportsly_backend.repository.MessageRepository;
import com.sportsly.sportsly_backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/messages")
@CrossOrigin(origins = "*")
public class MessageController {

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private UserRepository userRepository;

    // Endpoint to retrieve the chat history between two specific users
    @GetMapping("/conversation")
    public ResponseEntity<List<Message>> getConversation(@RequestParam Long user1Id, @RequestParam Long user2Id) {
        User user1 = userRepository.findById(user1Id).orElseThrow();
        User user2 = userRepository.findById(user2Id).orElseThrow();

        List<Message> messages = messageRepository.findBySenderAndReceiverOrReceiverAndSenderOrderByTimestampAsc(user1, user2, user1, user2);
        return ResponseEntity.ok(messages);
    }

    // Endpoint to send a direct message from one user to another
    @PostMapping
    public ResponseEntity<Message> sendMessage(@RequestBody SendMessageDTO request) {
        User sender = userRepository.findById(request.getSenderId()).orElseThrow();
        User receiver = userRepository.findById(request.getReceiverId()).orElseThrow();

        Message message = Message.builder()
                .sender(sender)
                .receiver(receiver)
                .content(request.getContent())
                .build();

        return ResponseEntity.ok(messageRepository.save(message));
    }
}
