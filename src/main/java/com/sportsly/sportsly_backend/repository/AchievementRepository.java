package com.sportsly.sportsly_backend.repository;

import com.sportsly.sportsly_backend.entity.Achievement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import com.sportsly.sportsly_backend.entity.User;

@Repository
public interface AchievementRepository extends JpaRepository<Achievement, Long> {
    List<Achievement> findByUser(User user);
}
