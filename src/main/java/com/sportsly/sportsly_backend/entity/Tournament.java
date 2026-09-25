package com.sportsly.sportsly_backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "tournaments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Tournament {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    
    private String sport;
    
    private String date;
    
    private String time;
    
    private String location;
    
    private Integer participants;
    
    private String regStart;
    
    private String regEnd;
    
    @Column(columnDefinition = "TEXT")
    private String description;

    private String img;

    @Enumerated(EnumType.STRING)
    private com.sportsly.sportsly_backend.enums.TournamentLifecycle lifecycle;

    // Eligibility Criteria
    private Integer minAge;
    
    private Integer maxAge;
    
    @Enumerated(EnumType.STRING)
    private com.sportsly.sportsly_backend.enums.GenderRequirement gender;
    
    @Enumerated(EnumType.STRING)
    private com.sportsly.sportsly_backend.enums.ExperienceLevel experienceLevel;
    
    private Integer minYearsExperience;
    
    private String reqLocation;

    @Column(columnDefinition = "TEXT")
    private String customQuestions; // JSON string of custom questions

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "organizer_id")
    private User organizer;

    @CreationTimestamp
    private LocalDateTime createdAt;
}
