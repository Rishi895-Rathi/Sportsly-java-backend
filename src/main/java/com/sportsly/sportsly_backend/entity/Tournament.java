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

    private String lifecycle; // 'Active', 'Registration Closed', 'Ongoing', 'Completed'

    // Eligibility Criteria
    private Integer minAge;
    
    private Integer maxAge;
    
    private String gender; // 'Male', 'Female', 'Any'
    
    private String experienceLevel; // 'Beginner', 'Intermediate', 'Advanced', 'Professional', 'Any'
    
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
