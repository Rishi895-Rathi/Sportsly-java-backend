package com.sportsly.sportsly_backend.controller;

import com.sportsly.sportsly_backend.entity.Tournament;
import com.sportsly.sportsly_backend.repository.TournamentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tournaments")
@CrossOrigin(origins = "*")
public class TournamentController {

    @Autowired
    private TournamentRepository tournamentRepository;

    @Autowired
    private com.sportsly.sportsly_backend.repository.TournamentApplicationRepository applicationRepository;
    
    @Autowired
    private com.sportsly.sportsly_backend.repository.UserRepository userRepository;

    // Retrieves a list of all tournaments
    @GetMapping
    public ResponseEntity<List<Tournament>> getAllTournaments() {
        return ResponseEntity.ok(tournamentRepository.findAll());
    }

    // Creates a new tournament
    @PostMapping
    public ResponseEntity<Tournament> createTournament(@RequestBody Tournament tournament) {
        return ResponseEntity.ok(tournamentRepository.save(tournament));
    }

    // Updates a tournament
    @PutMapping("/{tournamentId}")
    public ResponseEntity<Tournament> updateTournament(
            @PathVariable Long tournamentId,
            @RequestBody Tournament tournamentDetails) {
        Tournament tournament = tournamentRepository.findById(tournamentId).orElseThrow();
        
        tournament.setCustomQuestions(tournamentDetails.getCustomQuestions());
        tournament.setLifecycle(tournamentDetails.getLifecycle());
        // Additional updates can be applied here
        
        return ResponseEntity.ok(tournamentRepository.save(tournament));
    }

    // Apply to a tournament
    @PostMapping("/{tournamentId}/apply")
    public ResponseEntity<com.sportsly.sportsly_backend.entity.TournamentApplication> applyToTournament(
            @PathVariable Long tournamentId, 
            @RequestParam Long userId, 
            @RequestBody String answers) {
            
        Tournament tournament = tournamentRepository.findById(tournamentId).orElseThrow();
        com.sportsly.sportsly_backend.entity.User user = userRepository.findById(userId).orElseThrow();
        
        com.sportsly.sportsly_backend.entity.TournamentApplication application = com.sportsly.sportsly_backend.entity.TournamentApplication.builder()
                .tournament(tournament)
                .user(user)
                .status(com.sportsly.sportsly_backend.enums.ApplicationStatus.PENDING_REVIEW)
                .customAnswers(answers)
                .build();
                
        return ResponseEntity.ok(applicationRepository.save(application));
    }
    
    // Get applications for a tournament
    @GetMapping("/{tournamentId}/applications")
    public ResponseEntity<List<com.sportsly.sportsly_backend.entity.TournamentApplication>> getApplications(@PathVariable Long tournamentId) {
        Tournament tournament = tournamentRepository.findById(tournamentId).orElseThrow();
        return ResponseEntity.ok(applicationRepository.findByTournament(tournament));
    }

    // Update application status
    @PostMapping("/applications/{applicationId}/status")
    public ResponseEntity<com.sportsly.sportsly_backend.entity.TournamentApplication> updateApplicationStatus(
            @PathVariable Long applicationId,
            @RequestParam String status) {
        com.sportsly.sportsly_backend.entity.TournamentApplication application = applicationRepository.findById(applicationId).orElseThrow();
        application.setStatus(com.sportsly.sportsly_backend.enums.ApplicationStatus.valueOf(status));
        return ResponseEntity.ok(applicationRepository.save(application));
    }
}
