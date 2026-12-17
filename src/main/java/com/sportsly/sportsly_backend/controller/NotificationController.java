package com.sportsly.sportsly_backend.controller;

import com.sportsly.sportsly_backend.entity.Notification;
import com.sportsly.sportsly_backend.entity.User;
import com.sportsly.sportsly_backend.repository.NotificationRepository;
import com.sportsly.sportsly_backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "*")
public class NotificationController {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UserRepository userRepository;

    // Retrieves notifications for a specific user ordered from newest to oldest
    @GetMapping("/{userId}")
    public ResponseEntity<List<Notification>> getUserNotifications(@PathVariable Long userId) {
        User user = userRepository.findById(userId).orElseThrow();
        return ResponseEntity.ok(notificationRepository.findByUserOrderByCreatedAtDesc(user));
    }

    // Checks whether a user has any unread notifications
    @GetMapping("/{userId}/unread")
    public ResponseEntity<Boolean> hasUnreadNotifications(@PathVariable Long userId) {
        User user = userRepository.findById(userId).orElseThrow();
        return ResponseEntity.ok(notificationRepository.existsByUserAndReadFalse(user));
    }

    // Marks all unread notifications as read for a specific user
    @PutMapping("/{userId}/read-all")
    public ResponseEntity<Boolean> markAllAsRead(@PathVariable Long userId) {
        User user = userRepository.findById(userId).orElseThrow();
        List<Notification> unread = notificationRepository.findByUserAndReadFalse(user);
        unread.forEach(n -> n.setRead(true));
        notificationRepository.saveAll(unread);
        return ResponseEntity.ok(true);
    }

    // Marks a single notification as read by its ID
    @PutMapping("/item/{id}/read")
    public ResponseEntity<Boolean> markAsRead(@PathVariable Long id) {
        Notification notification = notificationRepository.findById(id).orElseThrow();
        notification.setRead(true);
        notificationRepository.save(notification);
        return ResponseEntity.ok(true);
    }
}
