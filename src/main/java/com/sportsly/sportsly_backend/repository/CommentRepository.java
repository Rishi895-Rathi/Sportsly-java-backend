package com.sportsly.sportsly_backend.repository;

import com.sportsly.sportsly_backend.entity.Comment;
import com.sportsly.sportsly_backend.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findByPostOrderByCreatedAtAsc(Post post);
}
