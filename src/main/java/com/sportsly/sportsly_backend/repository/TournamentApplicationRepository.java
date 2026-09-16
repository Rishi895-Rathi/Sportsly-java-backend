package com.sportsly.sportsly_backend.repository;

import com.sportsly.sportsly_backend.entity.Tournament;
import com.sportsly.sportsly_backend.entity.TournamentApplication;
import com.sportsly.sportsly_backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TournamentApplicationRepository extends JpaRepository<TournamentApplication, Long> {
    List<TournamentApplication> findByTournament(Tournament tournament);
    List<TournamentApplication> findByUser(User user);
    Optional<TournamentApplication> findByTournamentAndUser(Tournament tournament, User user);
}
