package com.sportsly.sportsly_backend.controller;

import com.sportsly.sportsly_backend.dto.AuthResponseDTO;
import com.sportsly.sportsly_backend.dto.ChangePasswordRequestDTO;
import com.sportsly.sportsly_backend.dto.LoginRequestDTO;
import com.sportsly.sportsly_backend.dto.SignupRequestDTO;
import com.sportsly.sportsly_backend.dto.UsernameCheckResponseDTO;
import com.sportsly.sportsly_backend.entity.User;
import com.sportsly.sportsly_backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9._-]{3,30}$");
    private static final Pattern PASSWORD_SYMBOL_OR_DIGIT = Pattern.compile("[0-9!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?]");

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Normalizes a raw username by trimming whitespace, stripping leading '@', and converting to lowercase
    private String normalizeUsername(String raw) {
        if (raw == null) {
            return "";
        }
        String trimmed = raw.trim();
        return (trimmed.startsWith("@") ? trimmed.substring(1) : trimmed).toLowerCase();
    }

    // Verifies whether a candidate username meets format rules and is not already taken
    @GetMapping("/check-username")
    public ResponseEntity<UsernameCheckResponseDTO> checkUsernameAvailability(@RequestParam String username) {
        String normalized = normalizeUsername(username);
        if (normalized.isEmpty()) {
            return ResponseEntity.ok(UsernameCheckResponseDTO.builder()
                    .available(false)
                    .error("Username is required")
                    .build());
        }
        if (!USERNAME_PATTERN.matcher(normalized).matches()) {
            return ResponseEntity.ok(UsernameCheckResponseDTO.builder()
                    .available(false)
                    .error("3–30 chars: letters, numbers, dots (.), underscores (_), or hyphens (-)")
                    .build());
        }
        if (userRepository.findByUsernameIgnoreCase(normalized).isPresent()) {
            return ResponseEntity.ok(UsernameCheckResponseDTO.builder()
                    .available(false)
                    .error("Username is already taken")
                    .build());
        }
        return ResponseEntity.ok(UsernameCheckResponseDTO.builder()
                .available(true)
                .username(normalized)
                .build());
    }

    // Authenticates a user by email or username and returns an auth token with user details
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequestDTO request) {
        String rawIdentifier = request.getIdentifier();
        if (rawIdentifier == null || rawIdentifier.isBlank()) {
            rawIdentifier = request.getEmail() != null && !request.getEmail().isBlank()
                    ? request.getEmail()
                    : request.getUsername();
        }
        if (rawIdentifier == null || rawIdentifier.isBlank() || request.getPassword() == null) {
            return ResponseEntity.badRequest().body("Missing email/username or password");
        }

        String trimmed = rawIdentifier.trim();
        boolean isEmail = trimmed.contains("@") && !trimmed.startsWith("@");
        Optional<User> userOpt;
        if (isEmail) {
            String cleanEmail = trimmed.toLowerCase();
            userOpt = userRepository.findByEmailIgnoreCase(cleanEmail);
        } else {
            String cleanUsername = normalizeUsername(trimmed);
            userOpt = userRepository.findByUsernameIgnoreCase(cleanUsername);
        }

        if (userOpt.isPresent() && userOpt.get().getPassword() != null) {
            String storedPassword = userOpt.get().getPassword();
            boolean matches = passwordEncoder.matches(request.getPassword(), storedPassword)
                    || storedPassword.equals(request.getPassword());
            if (matches) {
                return ResponseEntity.ok(AuthResponseDTO.builder()
                        .token(UUID.randomUUID().toString())
                        .user(userOpt.get())
                        .build());
            }
        }
        return ResponseEntity.status(401).body("Invalid credentials");
    }

    // Registers a new user account after validating username format, uniqueness, and hashing the password
    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody SignupRequestDTO request) {
        String email = request.getEmail() != null ? request.getEmail().trim().toLowerCase() : "";
        String username = normalizeUsername(request.getUsername());
        String password = request.getPassword();
        String fullName = request.getFullName() != null && !request.getFullName().isBlank()
                ? request.getFullName().trim()
                : "New User";

        if (email.isEmpty() || username.isEmpty() || password == null || password.isEmpty()) {
            return ResponseEntity.badRequest().body("Name, username, email, and password are required");
        }
        if (!USERNAME_PATTERN.matcher(username).matches()) {
            return ResponseEntity.badRequest().body("Username must be 3–30 characters and can only contain letters, numbers, dots (.), underscores (_), and hyphens (-)");
        }
        if (userRepository.findByEmailIgnoreCase(email).isPresent()) {
            return ResponseEntity.badRequest().body("Email is already in use");
        }
        if (userRepository.findByUsernameIgnoreCase(username).isPresent()) {
            return ResponseEntity.badRequest().body("Username is already taken. Please choose a different username.");
        }

        User user = User.builder()
                .username(username)
                .password(passwordEncoder.encode(password))
                .email(email)
                .fullName(fullName)
                .sports(new ArrayList<>())
                .isVerified(false)
                .build();

        userRepository.save(user);

        return ResponseEntity.ok(AuthResponseDTO.builder()
                .token(UUID.randomUUID().toString())
                .user(user)
                .build());
    }

    // Updates a user's password after verifying their current password and enforcing complexity requirements
    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestBody ChangePasswordRequestDTO request) {
        if (request.getUserId() == null) {
            return ResponseEntity.status(401).body("You must be signed in to change your password.");
        }
        if (request.getCurrentPassword() == null || request.getCurrentPassword().isEmpty()
                || request.getNewPassword() == null || request.getNewPassword().isEmpty()) {
            return ResponseEntity.badRequest().body("Please fill in all password fields.");
        }
        if (request.getNewPassword().length() < 8
                || !PASSWORD_SYMBOL_OR_DIGIT.matcher(request.getNewPassword()).find()) {
            return ResponseEntity.badRequest().body("New password must be at least 8 characters long and contain a number or symbol.");
        }

        Optional<User> userOpt = userRepository.findById(request.getUserId());
        if (userOpt.isEmpty() || userOpt.get().getPassword() == null) {
            return ResponseEntity.status(404).body("Account not found.");
        }

        User user = userOpt.get();
        boolean isCurrentValid = passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())
                || user.getPassword().equals(request.getCurrentPassword());
        if (!isCurrentValid) {
            return ResponseEntity.badRequest().body("Current password is incorrect.");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        return ResponseEntity.ok().build();
    }
}
