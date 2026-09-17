package com.sportsly.sportsly_backend.controller;

import com.sportsly.sportsly_backend.entity.Achievement;
import com.sportsly.sportsly_backend.entity.User;
import com.sportsly.sportsly_backend.repository.AchievementRepository;
import com.sportsly.sportsly_backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/achievements")
@CrossOrigin(origins = "*")
public class AchievementController {

    @Autowired
    private AchievementRepository achievementRepository;

    @Autowired
    private UserRepository userRepository;

    // Get all achievements for a user
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Achievement>> getUserAchievements(@PathVariable Long userId) {
        User user = userRepository.findById(userId).orElseThrow();
        return ResponseEntity.ok(achievementRepository.findByUser(user));
    }

    // Add a new achievement
    @PostMapping
    public ResponseEntity<Achievement> addAchievement(@RequestParam Long userId, @RequestBody Achievement achievement) {
        User user = userRepository.findById(userId).orElseThrow();
        achievement.setUser(user);
        return ResponseEntity.ok(achievementRepository.save(achievement));
    }

    // Edit an achievement
    @PutMapping("/{id}")
    public ResponseEntity<Achievement> updateAchievement(@PathVariable Long id, @RequestBody Achievement updatedAchievement) {
        Achievement achievement = achievementRepository.findById(id).orElseThrow();
        achievement.setTitle(updatedAchievement.getTitle());
        achievement.setYear(updatedAchievement.getYear());
        achievement.setMedal(updatedAchievement.getMedal());
        return ResponseEntity.ok(achievementRepository.save(achievement));
    }

    // Delete an achievement
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAchievement(@PathVariable Long id) {
        achievementRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }
}
