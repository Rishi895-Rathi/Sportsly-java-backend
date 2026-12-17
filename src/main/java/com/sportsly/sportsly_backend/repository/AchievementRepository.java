package com.sportsly.sportsly_backend.repository;

import com.sportsly.sportsly_backend.entity.Achievement;
import com.sportsly.sportsly_backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AchievementRepository extends JpaRepository<Achievement, Long> {
    List<Achievement> findByUser(User user);
    List<Achievement> findByUserOrderByCreatedAtDesc(User user);
}
