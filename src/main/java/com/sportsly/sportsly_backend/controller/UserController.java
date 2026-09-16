package com.sportsly.sportsly_backend.controller;

import com.sportsly.sportsly_backend.entity.User;
import com.sportsly.sportsly_backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private com.sportsly.sportsly_backend.repository.FollowerRepository followerRepository;

    // Retrieves profile details of a specific user
    @GetMapping("/{userId}")
    public ResponseEntity<User> getUserProfile(@PathVariable Long userId) {
        return userRepository.findById(userId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Toggle follow status
    @PostMapping("/{followedId}/follow")
    public ResponseEntity<Void> toggleFollow(@PathVariable Long followedId, @RequestParam Long followerId) {
        User followed = userRepository.findById(followedId).orElseThrow();
        User follower = userRepository.findById(followerId).orElseThrow();
        
        followerRepository.findByFollowerUserAndFollowedUser(follower, followed).ifPresentOrElse(
                followerRepository::delete,
                () -> {
                    com.sportsly.sportsly_backend.entity.Follower follow = com.sportsly.sportsly_backend.entity.Follower.builder()
                            .followerUser(follower)
                            .followedUser(followed)
                            .build();
                    followerRepository.save(follow);
                }
        );
        return ResponseEntity.ok().build();
    }

    // Endpoint to retrieve a list of all registered users
    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userRepository.findAll());
    }

    // Endpoint to update a specific user's profile information
    @PutMapping("/{id}")
    public ResponseEntity<User> updateUserProfile(@PathVariable Long id, @RequestBody User userDetails) {
        return userRepository.findById(id)
                .map(user -> {
                    user.setFullName(userDetails.getFullName());
                    user.setAvatarUrl(userDetails.getAvatarUrl());
                    user.setVerified(userDetails.isVerified());
                    return ResponseEntity.ok(userRepository.save(user));
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
