package com.sportsly.sportsly_backend.controller;

import com.sportsly.sportsly_backend.entity.Event;
import com.sportsly.sportsly_backend.entity.User;
import com.sportsly.sportsly_backend.repository.EventRepository;
import com.sportsly.sportsly_backend.repository.UserRepository;
import com.sportsly.sportsly_backend.security.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/events")
@CrossOrigin(origins = "*")
public class EventController {

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private UserRepository userRepository;

    // Endpoint to retrieve a list of all events/tournaments
    @GetMapping
    public ResponseEntity<List<Event>> getAllEvents() {
        return ResponseEntity.ok(eventRepository.findAll());
    }

    // Endpoint to create a new event hosted by the authenticated user
    @PostMapping
    public ResponseEntity<Event> createEvent(@RequestBody Event event) {
        User organizer = userRepository.findById(SecurityUtils.requireCurrentUserId()).orElseThrow();
        event.setOrganizer(organizer);
        return ResponseEntity.ok(eventRepository.save(event));
    }
}
