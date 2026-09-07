package com.sportsly.sportsly_backend.repository;

import com.sportsly.sportsly_backend.entity.Post;
import com.sportsly.sportsly_backend.entity.PostLike;
import com.sportsly.sportsly_backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PostLikeRepository extends JpaRepository<PostLike, Long> {
    Optional<PostLike> findByUserAndPost(User user, Post post);
    long countByPost(Post post);
    boolean existsByUserAndPost(User user, Post post);
}
