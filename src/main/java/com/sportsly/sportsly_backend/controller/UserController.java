package com.sportsly.sportsly_backend.controller;

import com.sportsly.sportsly_backend.entity.Follower;
import com.sportsly.sportsly_backend.entity.Notification;
import com.sportsly.sportsly_backend.entity.User;
import com.sportsly.sportsly_backend.enums.NotificationType;
import com.sportsly.sportsly_backend.repository.FollowerRepository;
import com.sportsly.sportsly_backend.repository.NotificationRepository;
import com.sportsly.sportsly_backend.repository.UserRepository;
import com.sportsly.sportsly_backend.security.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9._-]{3,30}$");

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FollowerRepository followerRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    // Retrieves the currently authenticated user's profile
    @GetMapping("/me")
    public ResponseEntity<User> getCurrentUserProfile() {
        Long currentUserId = SecurityUtils.requireCurrentUserId();
        return userRepository.findById(currentUserId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Retrieves profile details of a user by numeric ID or username (ignoring optional leading '@')
    @GetMapping("/{userIdOrUsername}")
    public ResponseEntity<User> getUserProfile(@PathVariable String userIdOrUsername) {
        String cleanKey = userIdOrUsername.startsWith("@") ? userIdOrUsername.substring(1) : userIdOrUsername;
        Optional<User> userOpt = Optional.empty();
        try {
            Long id = Long.parseLong(cleanKey);
            userOpt = userRepository.findById(id);
        } catch (NumberFormatException ignored) {
            // Fall through to username lookup when identifier is not numeric
        }
        if (userOpt.isEmpty()) {
            userOpt = userRepository.findByUsernameIgnoreCase(cleanKey);
        }
        return userOpt.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Retrieves the authenticated user's record by email address, preventing lookups of other users' emails
    @GetMapping("/by-email")
    public ResponseEntity<User> getUserByEmail(@RequestParam String email) {
        if (email == null || email.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        User target = userRepository.findByEmailIgnoreCase(email.trim().toLowerCase()).orElse(null);
        if (target == null) {
            return ResponseEntity.notFound().build();
        }
        SecurityUtils.assertOwner(target.getId());
        return ResponseEntity.ok(target);
    }

    // Retrieves suggested athletes excluding the authenticated user up to the requested limit
    @GetMapping("/suggested")
    public ResponseEntity<List<User>> getSuggestedAthletes(@RequestParam(defaultValue = "5") int limit) {
        Long currentUserId = SecurityUtils.requireCurrentUserId();
        int fetchSize = Math.max(1, Math.min(limit, 50));
        List<User> athletes = userRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(0, fetchSize))
                .stream()
                .filter(u -> !u.getId().equals(currentUserId))
                .collect(Collectors.toList());
        return ResponseEntity.ok(athletes);
    }

    // Toggles follow status from the authenticated user to the target user and sends a follow notification
    @PostMapping("/{followedId}/follow")
    public ResponseEntity<Void> toggleFollow(@PathVariable Long followedId) {
        Long followerId = SecurityUtils.requireCurrentUserId();
        if (followerId.equals(followedId)) {
            return ResponseEntity.badRequest().build();
        }
        User followed = userRepository.findById(followedId).orElseThrow();
        User follower = userRepository.findById(followerId).orElseThrow();

        followerRepository.findByFollowerUserAndFollowedUser(follower, followed).ifPresentOrElse(
                followerRepository::delete,
                () -> {
                    Follower follow = Follower.builder()
                            .followerUser(follower)
                            .followedUser(followed)
                            .build();
                    followerRepository.save(follow);
                    notificationRepository.save(Notification.builder()
                            .user(followed)
                            .actor(follower)
                            .type(NotificationType.FOLLOW)
                            .build());
                }
        );
        return ResponseEntity.ok().build();
    }

    // Retrieves a list of all registered users for authenticated requests
    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userRepository.findAll());
    }

    // Updates the authenticated user's own profile fields and validates username changes
    @PutMapping("/{id}")
    public ResponseEntity<?> updateUserProfile(@PathVariable Long id, @RequestBody User userDetails) {
        SecurityUtils.assertOwner(id);
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        User user = userOpt.get();

        if (userDetails.getUsername() != null && !userDetails.getUsername().isBlank()) {
            String trimmed = userDetails.getUsername().trim();
            String cleanUsername = (trimmed.startsWith("@") ? trimmed.substring(1) : trimmed).toLowerCase();
            if (!USERNAME_PATTERN.matcher(cleanUsername).matches()) {
                return ResponseEntity.badRequest().body("Username must be 3–30 characters and can only contain letters, numbers, dots (.), underscores (_), and hyphens (-)");
            }
            Optional<User> conflict = userRepository.findByUsernameIgnoreCase(cleanUsername);
            if (conflict.isPresent() && !conflict.get().getId().equals(id)) {
                return ResponseEntity.badRequest().body("Username is already taken");
            }
            user.setUsername(cleanUsername);
        }

        if (userDetails.getFullName() != null) user.setFullName(userDetails.getFullName());
        if (userDetails.getAvatarUrl() != null) user.setAvatarUrl(userDetails.getAvatarUrl());
        if (userDetails.getSubtitle() != null) user.setSubtitle(userDetails.getSubtitle());
        if (userDetails.getLocation() != null) user.setLocation(userDetails.getLocation());
        if (userDetails.getAbout() != null) user.setAbout(userDetails.getAbout());
        if (userDetails.getSports() != null) user.setSports(userDetails.getSports());
        if (userDetails.getAge() != null) user.setAge(userDetails.getAge());
        if (userDetails.getGender() != null) user.setGender(userDetails.getGender());
        if (userDetails.getExperienceLevel() != null) user.setExperienceLevel(userDetails.getExperienceLevel());
        if (userDetails.getYearsExperience() != null) user.setYearsExperience(userDetails.getYearsExperience());

        return ResponseEntity.ok(userRepository.save(user));
    }
}
