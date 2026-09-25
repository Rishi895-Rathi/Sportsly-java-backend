package com.sportsly.sportsly_backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;

    private String email;

    private String password;

    private String fullName;
    
    private String avatarUrl;
    
    private boolean isVerified;
    
    private String subtitle;
    
    private String location;
    
    @ElementCollection(fetch = FetchType.EAGER)
    private java.util.List<String> sports;
    
    @Column(columnDefinition = "TEXT")
    private String about;

    private Integer age;

    @Enumerated(EnumType.STRING)
    private com.sportsly.sportsly_backend.enums.GenderRequirement gender;

    @Enumerated(EnumType.STRING)
    private com.sportsly.sportsly_backend.enums.ExperienceLevel experienceLevel;

    private Integer yearsExperience;
}
