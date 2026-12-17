package com.sportsly.sportsly_backend.repository;

import com.sportsly.sportsly_backend.entity.Tournament;
import com.sportsly.sportsly_backend.enums.TournamentLifecycle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TournamentRepository extends JpaRepository<Tournament, Long> {
    List<Tournament> findAllByOrderByCreatedAtDesc();
    List<Tournament> findByLifecycleInOrderByCreatedAtDesc(List<TournamentLifecycle> lifecycles);
    List<Tournament> findByTitleContainingIgnoreCaseOrSportContainingIgnoreCase(String title, String sport);
}
