package com.sportsly.sportsly_backend.controller;

import com.sportsly.sportsly_backend.entity.Achievement;
import com.sportsly.sportsly_backend.entity.User;
import com.sportsly.sportsly_backend.repository.AchievementRepository;
import com.sportsly.sportsly_backend.repository.UserRepository;
import com.sportsly.sportsly_backend.security.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/achievements")
@CrossOrigin(origins = "*")
public class AchievementController {

    @Autowired
    private AchievementRepository achievementRepository;

    @Autowired
    private UserRepository userRepository;

    // Retrieves all achievements for a user ordered from newest to oldest
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Achievement>> getUserAchievements(@PathVariable Long userId) {
        User user = userRepository.findById(userId).orElseThrow();
        return ResponseEntity.ok(achievementRepository.findByUserOrderByCreatedAtDesc(user));
    }

    // Creates a new achievement owned by the authenticated user
    @PostMapping
    public ResponseEntity<Achievement> addAchievement(@RequestBody Achievement achievement) {
        User user = userRepository.findById(SecurityUtils.requireCurrentUserId()).orElseThrow();
        achievement.setUser(user);
        return ResponseEntity.ok(achievementRepository.save(achievement));
    }

    // Updates an existing achievement after verifying ownership by the authenticated user
    @PutMapping("/{id}")
    public ResponseEntity<Achievement> updateAchievement(@PathVariable Long id, @RequestBody Achievement updatedAchievement) {
        Achievement achievement = achievementRepository.findById(id).orElseThrow();
        SecurityUtils.assertOwner(achievement.getUser().getId());
        if (updatedAchievement.getTitle() != null) achievement.setTitle(updatedAchievement.getTitle());
        if (updatedAchievement.getYear() != null) achievement.setYear(updatedAchievement.getYear());
        if (updatedAchievement.getMedal() != null) achievement.setMedal(updatedAchievement.getMedal());
        if (updatedAchievement.getImg() != null) achievement.setImg(updatedAchievement.getImg());
        return ResponseEntity.ok(achievementRepository.save(achievement));
    }

    // Deletes an achievement after verifying ownership by the authenticated user
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAchievement(@PathVariable Long id) {
        Achievement achievement = achievementRepository.findById(id).orElseThrow();
        SecurityUtils.assertOwner(achievement.getUser().getId());
        achievementRepository.delete(achievement);
        return ResponseEntity.ok().build();
    }
}
