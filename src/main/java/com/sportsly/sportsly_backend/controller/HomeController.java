package com.sportsly.sportsly_backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
public class HomeController {

    // Returns service metadata and available REST API routes for the root endpoint
    @GetMapping("/")
    public ResponseEntity<Map<String, Object>> home() {
        return ResponseEntity.ok(Map.of(
                "service", "sportsly-backend",
                "status", "UP",
                "endpoints", List.of(
                        "/api/auth",
                        "/api/users",
                        "/api/posts",
                        "/api/tournaments",
                        "/api/achievements",
                        "/api/notifications",
                        "/api/groups",
                        "/api/messages",
                        "/api/events",
                        "/api/tags",
                        "/api/search"
                )
        ));
    }

    // Returns a lightweight health status response for readiness checks
    @GetMapping("/api/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP"));
    }
}
