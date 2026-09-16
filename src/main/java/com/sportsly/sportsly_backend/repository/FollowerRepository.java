package com.sportsly.sportsly_backend.repository;

import com.sportsly.sportsly_backend.entity.Follower;
import com.sportsly.sportsly_backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FollowerRepository extends JpaRepository<Follower, Long> {
    List<Follower> findByFollowerUser(User follower);
    List<Follower> findByFollowedUser(User followed);
    Optional<Follower> findByFollowerUserAndFollowedUser(User follower, User followed);
}
