package com.sportsly.sportsly_backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.sportsly.sportsly_backend.enums.NotificationType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private User user; // The user receiving the notification

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "actor_id")
    private User actor; // The user triggering the notification

    @Enumerated(EnumType.STRING)
    private NotificationType type;

    private String entityId;

    @Column(name = "is_read", nullable = false)
    @Builder.Default
    private boolean read = false;

    @Column(columnDefinition = "TEXT")
    private String message;

    private String action; // e.g., 'reacted to your training video:'
    
    @Column(columnDefinition = "TEXT")
    private String content; // Details or body of the notification
    
    private String triggerUser; // E.g., 'Rahul Sharma', 'Sports Authority'
    
    private String triggerAvatar; // Avatar URL of the user triggering it
    
    private String buttonText; // E.g., 'View tournaments', 'View details'

    @CreationTimestamp
    private LocalDateTime createdAt;
}
