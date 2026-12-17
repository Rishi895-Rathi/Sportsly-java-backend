package com.sportsly.sportsly_backend.entity;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;

    private String email;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    private String fullName;
    
    private String avatarUrl;
    
    @JsonProperty("verified")
    @JsonAlias("isVerified")
    private Boolean isVerified;
    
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

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
