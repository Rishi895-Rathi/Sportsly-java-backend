package com.sportsly.sportsly_backend.controller;

import com.sportsly.sportsly_backend.entity.Notification;
import com.sportsly.sportsly_backend.entity.Tournament;
import com.sportsly.sportsly_backend.entity.TournamentApplication;
import com.sportsly.sportsly_backend.entity.User;
import com.sportsly.sportsly_backend.enums.ApplicationStatus;
import com.sportsly.sportsly_backend.enums.NotificationType;
import com.sportsly.sportsly_backend.enums.TournamentLifecycle;
import com.sportsly.sportsly_backend.repository.NotificationRepository;
import com.sportsly.sportsly_backend.repository.TournamentApplicationRepository;
import com.sportsly.sportsly_backend.repository.TournamentRepository;
import com.sportsly.sportsly_backend.repository.UserRepository;
import com.sportsly.sportsly_backend.security.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/tournaments")
@CrossOrigin(origins = "*")
public class TournamentController {

    @Autowired
    private TournamentRepository tournamentRepository;

    @Autowired
    private TournamentApplicationRepository applicationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    // Retrieves a list of all tournaments ordered from newest to oldest
    @GetMapping
    public ResponseEntity<List<Tournament>> getAllTournaments() {
        return ResponseEntity.ok(tournamentRepository.findAllByOrderByCreatedAtDesc());
    }

    // Retrieves active and ongoing tournaments to populate live events
    @GetMapping("/live")
    public ResponseEntity<List<Tournament>> getLiveEvents() {
        return ResponseEntity.ok(tournamentRepository.findByLifecycleInOrderByCreatedAtDesc(
                List.of(TournamentLifecycle.ONGOING, TournamentLifecycle.ACTIVE)
        ));
    }

    // Creates a new tournament hosted by the authenticated user with default metadata when omitted
    @PostMapping
    public ResponseEntity<Tournament> createTournament(@RequestBody Tournament tournament) {
        User organizer = userRepository.findById(SecurityUtils.requireCurrentUserId()).orElseThrow();
        tournament.setOrganizer(organizer);
        if (tournament.getTitle() == null || tournament.getTitle().isBlank()) {
            tournament.setTitle("Untitled Tournament");
        }
        if (tournament.getSport() == null || tournament.getSport().isBlank()) {
            tournament.setSport("General");
        }
        if (tournament.getDate() == null || tournament.getDate().isBlank()) {
            tournament.setDate(LocalDate.now().toString());
        }
        if (tournament.getTime() == null || tournament.getTime().isBlank()) {
            tournament.setTime("10:00 AM");
        }
        if (tournament.getLocation() == null || tournament.getLocation().isBlank()) {
            tournament.setLocation("TBD");
        }
        if (tournament.getLifecycle() == null) {
            tournament.setLifecycle(TournamentLifecycle.ACTIVE);
        }
        return ResponseEntity.ok(tournamentRepository.save(tournament));
    }

    // Updates an existing tournament after verifying the authenticated user is the organizer
    @PutMapping("/{tournamentId}")
    public ResponseEntity<Tournament> updateTournament(
            @PathVariable Long tournamentId,
            @RequestBody Tournament tournamentDetails) {
        Tournament tournament = tournamentRepository.findById(tournamentId).orElseThrow();
        SecurityUtils.assertOwner(tournament.getOrganizer() != null ? tournament.getOrganizer().getId() : null);
        if (tournamentDetails.getCustomQuestions() != null) {
            tournament.setCustomQuestions(tournamentDetails.getCustomQuestions());
        }
        if (tournamentDetails.getLifecycle() != null) {
            tournament.setLifecycle(tournamentDetails.getLifecycle());
        }
        return ResponseEntity.ok(tournamentRepository.save(tournament));
    }

    // Updates only the lifecycle status of a tournament after verifying organizer ownership
    @PutMapping("/{tournamentId}/lifecycle")
    public ResponseEntity<Tournament> updateTournamentLifecycle(
            @PathVariable Long tournamentId,
            @RequestParam String lifecycle) {
        Tournament tournament = tournamentRepository.findById(tournamentId).orElseThrow();
        SecurityUtils.assertOwner(tournament.getOrganizer() != null ? tournament.getOrganizer().getId() : null);
        tournament.setLifecycle(TournamentLifecycle.valueOf(lifecycle));
        return ResponseEntity.ok(tournamentRepository.save(tournament));
    }

    // Submits an application for the authenticated user to a tournament if not already applied
    @PostMapping("/{tournamentId}/apply")
    public ResponseEntity<?> applyToTournament(
            @PathVariable Long tournamentId,
            @RequestBody(required = false) String answers) {
        Tournament tournament = tournamentRepository.findById(tournamentId).orElseThrow();
        User user = userRepository.findById(SecurityUtils.requireCurrentUserId()).orElseThrow();

        if (applicationRepository.findByTournamentAndUser(tournament, user).isPresent()) {
            return ResponseEntity.badRequest().body("Already applied");
        }

        TournamentApplication application = TournamentApplication.builder()
                .tournament(tournament)
                .user(user)
                .status(ApplicationStatus.PENDING_REVIEW)
                .customAnswers(answers)
                .build();

        TournamentApplication saved = applicationRepository.save(application);
        if (tournament.getOrganizer() != null && !tournament.getOrganizer().getId().equals(user.getId())) {
            notificationRepository.save(Notification.builder()
                    .user(tournament.getOrganizer())
                    .actor(user)
                    .type(NotificationType.TOURNAMENT_APPLICATION)
                    .entityId(String.valueOf(tournament.getId()))
                    .build());
        }
        return ResponseEntity.ok(saved);
    }

    // Retrieves all applications for a tournament after verifying the caller is the organizer
    @GetMapping("/{tournamentId}/applications")
    public ResponseEntity<List<TournamentApplication>> getApplications(@PathVariable Long tournamentId) {
        Tournament tournament = tournamentRepository.findById(tournamentId).orElseThrow();
        SecurityUtils.assertOwner(tournament.getOrganizer() != null ? tournament.getOrganizer().getId() : null);
        return ResponseEntity.ok(applicationRepository.findByTournament(tournament));
    }

    // Updates an application's status after verifying the authenticated user organizes the tournament
    @PostMapping("/applications/{applicationId}/status")
    public ResponseEntity<TournamentApplication> updateApplicationStatus(
            @PathVariable Long applicationId,
            @RequestParam String status) {
        TournamentApplication application = applicationRepository.findById(applicationId).orElseThrow();
        Long organizerId = application.getTournament() != null && application.getTournament().getOrganizer() != null
                ? application.getTournament().getOrganizer().getId()
                : null;
        SecurityUtils.assertOwner(organizerId);

        ApplicationStatus nextStatus = ApplicationStatus.valueOf(status);
        application.setStatus(nextStatus);
        TournamentApplication saved = applicationRepository.save(application);

        if (nextStatus == ApplicationStatus.ACCEPTED && application.getTournament() != null && application.getTournament().getOrganizer() != null) {
            notificationRepository.save(Notification.builder()
                    .user(application.getUser())
                    .actor(application.getTournament().getOrganizer())
                    .type(NotificationType.APPLICATION_ACCEPTED)
                    .entityId(String.valueOf(application.getTournament().getId()))
                    .build());
        }
        return ResponseEntity.ok(saved);
    }
}
