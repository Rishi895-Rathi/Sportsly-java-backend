package com.sportsly.sportsly_backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "groups") // 'groups' might be a reserved keyword in some DBs, but Hibernate should quote it or we can rename to sports_groups. Let's use 'sports_groups' just in case.
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Group {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    
    private String members; // e.g., '12.5k'
    
    private String type; // 'Public' or 'Private'
    
    private String sport;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String avatarUrl;
}
