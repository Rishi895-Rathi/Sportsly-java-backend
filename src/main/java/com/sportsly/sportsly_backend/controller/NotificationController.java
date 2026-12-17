package com.sportsly.sportsly_backend.controller;

import com.sportsly.sportsly_backend.entity.Notification;
import com.sportsly.sportsly_backend.entity.User;
import com.sportsly.sportsly_backend.repository.NotificationRepository;
import com.sportsly.sportsly_backend.repository.UserRepository;
import com.sportsly.sportsly_backend.security.SecurityUtils;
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

    // Retrieves notifications for the currently authenticated user ordered from newest to oldest
    @GetMapping
    public ResponseEntity<List<Notification>> getMyNotifications() {
        User user = userRepository.findById(SecurityUtils.requireCurrentUserId()).orElseThrow();
        return ResponseEntity.ok(notificationRepository.findByUserOrderByCreatedAtDesc(user));
    }

    // Retrieves notifications for a user after verifying the caller owns that user ID
    @GetMapping("/{userId}")
    public ResponseEntity<List<Notification>> getUserNotifications(@PathVariable Long userId) {
        SecurityUtils.assertOwner(userId);
        User user = userRepository.findById(userId).orElseThrow();
        return ResponseEntity.ok(notificationRepository.findByUserOrderByCreatedAtDesc(user));
    }

    // Checks whether the currently authenticated user has any unread notifications
    @GetMapping("/unread")
    public ResponseEntity<Boolean> hasMyUnreadNotifications() {
        User user = userRepository.findById(SecurityUtils.requireCurrentUserId()).orElseThrow();
        return ResponseEntity.ok(notificationRepository.existsByUserAndReadFalse(user));
    }

    // Checks whether a user has unread notifications after verifying ownership
    @GetMapping("/{userId}/unread")
    public ResponseEntity<Boolean> hasUnreadNotifications(@PathVariable Long userId) {
        SecurityUtils.assertOwner(userId);
        User user = userRepository.findById(userId).orElseThrow();
        return ResponseEntity.ok(notificationRepository.existsByUserAndReadFalse(user));
    }

    // Marks all unread notifications as read for the currently authenticated user
    @PutMapping("/read-all")
    public ResponseEntity<Boolean> markAllMyNotificationsAsRead() {
        User user = userRepository.findById(SecurityUtils.requireCurrentUserId()).orElseThrow();
        List<Notification> unread = notificationRepository.findByUserAndReadFalse(user);
        unread.forEach(n -> n.setRead(true));
        notificationRepository.saveAll(unread);
        return ResponseEntity.ok(true);
    }

    // Marks all unread notifications as read for a user after verifying ownership
    @PutMapping("/{userId}/read-all")
    public ResponseEntity<Boolean> markAllAsRead(@PathVariable Long userId) {
        SecurityUtils.assertOwner(userId);
        User user = userRepository.findById(userId).orElseThrow();
        List<Notification> unread = notificationRepository.findByUserAndReadFalse(user);
        unread.forEach(n -> n.setRead(true));
        notificationRepository.saveAll(unread);
        return ResponseEntity.ok(true);
    }

    // Marks a single notification as read after verifying ownership by the authenticated user
    @PutMapping("/item/{id}/read")
    public ResponseEntity<Boolean> markAsRead(@PathVariable Long id) {
        Notification notification = notificationRepository.findById(id).orElseThrow();
        SecurityUtils.assertOwner(notification.getUser().getId());
        notification.setRead(true);
        notificationRepository.save(notification);
        return ResponseEntity.ok(true);
    }
}
