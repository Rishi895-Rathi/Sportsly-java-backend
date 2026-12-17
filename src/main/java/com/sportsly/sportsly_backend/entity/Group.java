package com.sportsly.sportsly_backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.sportsly.sportsly_backend.enums.GroupType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "sports_groups")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Group {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    
    private String members; // e.g., '12.5k'
    
    private String type; // 'Public' or 'Private'

    @Enumerated(EnumType.STRING)
    private GroupType groupType;
    
    private String sport;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String avatarUrl;

    private String img;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "creator_id")
    private User creator;

    @CreationTimestamp
    private LocalDateTime createdAt;
}
