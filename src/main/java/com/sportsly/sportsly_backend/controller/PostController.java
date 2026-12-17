package com.sportsly.sportsly_backend.controller;

import com.sportsly.sportsly_backend.dto.CreatePostRequestDTO;
import com.sportsly.sportsly_backend.dto.PostResponseDTO;
import com.sportsly.sportsly_backend.security.SecurityUtils;
import com.sportsly.sportsly_backend.service.PostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/posts")
@CrossOrigin(origins = "*")
public class PostController {

    @Autowired
    private PostService postService;

    // Endpoint to retrieve the main post feed using the authenticated viewer if signed in
    @GetMapping("/feed")
    public ResponseEntity<List<PostResponseDTO>> getFeed() {
        List<PostResponseDTO> feed = postService.getFeed(SecurityUtils.getCurrentUserId());
        return ResponseEntity.ok(feed);
    }

    // Endpoint to retrieve posts authored by a specific user ID or username
    @GetMapping("/user/{userIdOrUsername}")
    public ResponseEntity<List<PostResponseDTO>> getUserPosts(@PathVariable String userIdOrUsername) {
        return ResponseEntity.ok(postService.getUserPosts(userIdOrUsername, SecurityUtils.getCurrentUserId()));
    }

    // Endpoint to create a new post owned by the authenticated user
    @PostMapping
    public ResponseEntity<PostResponseDTO> createPost(@RequestBody CreatePostRequestDTO request) {
        PostResponseDTO newPost = postService.createPost(SecurityUtils.requireCurrentUserId(), request);
        return ResponseEntity.ok(newPost);
    }

    // Endpoint to toggle the like status of a specific post for the authenticated user
    @PostMapping("/{postId}/like")
    public ResponseEntity<Void> toggleLike(@PathVariable Long postId) {
        postService.toggleLike(postId, SecurityUtils.requireCurrentUserId());
        return ResponseEntity.ok().build();
    }

    // Endpoint to add a comment to a specific post authored by the authenticated user
    @PostMapping("/{postId}/comment")
    public ResponseEntity<Void> addComment(@PathVariable Long postId, @RequestBody String content) {
        postService.addComment(postId, SecurityUtils.requireCurrentUserId(), content);
        return ResponseEntity.ok().build();
    }
}
