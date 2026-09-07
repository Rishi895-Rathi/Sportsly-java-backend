package com.sportsly.sportsly_backend.controller;

import com.sportsly.sportsly_backend.dto.AuthResponseDTO;
import com.sportsly.sportsly_backend.dto.LoginRequestDTO;
import com.sportsly.sportsly_backend.dto.SignupRequestDTO;
import com.sportsly.sportsly_backend.entity.User;
import com.sportsly.sportsly_backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    // Endpoint to authenticate a user and return a token
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequestDTO request) {
        Optional<User> userOpt = userRepository.findByUsername(request.getUsername());
        if (userOpt.isPresent() && userOpt.get().getPassword().equals(request.getPassword())) {
            return ResponseEntity.ok(AuthResponseDTO.builder()
                    .token(UUID.randomUUID().toString()) // Mock token
                    .user(userOpt.get())
                    .build());
        }
        return ResponseEntity.status(401).body("Invalid credentials");
    }

    // Endpoint to register a new user account
    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody SignupRequestDTO request) {
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            return ResponseEntity.badRequest().body("Username already exists");
        }

        User user = User.builder()
                .username(request.getUsername())
                .password(request.getPassword()) // In production, this should be encoded
                .email(request.getEmail())
                .fullName(request.getFullName())
                .isVerified(false)
                .build();
        
        userRepository.save(user);

        return ResponseEntity.ok(AuthResponseDTO.builder()
                .token(UUID.randomUUID().toString())
                .user(user)
                .build());
    }
}
