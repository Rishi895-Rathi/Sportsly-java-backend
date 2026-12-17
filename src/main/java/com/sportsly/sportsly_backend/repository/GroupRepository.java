package com.sportsly.sportsly_backend.repository;

import com.sportsly.sportsly_backend.entity.Group;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GroupRepository extends JpaRepository<Group, Long> {
    List<Group> findAllByOrderByCreatedAtDesc();
    List<Group> findByNameContainingIgnoreCaseOrSportContainingIgnoreCase(String name, String sport);
}
