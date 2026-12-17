package com.sportsly.sportsly_backend.controller;

import com.sportsly.sportsly_backend.dto.CreatePostRequestDTO;
import com.sportsly.sportsly_backend.dto.PostResponseDTO;
import com.sportsly.sportsly_backend.service.PostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/posts")
@CrossOrigin(origins = "*") // Allow requests from Next.js frontend
public class PostController {

    @Autowired
    private PostService postService;

    // Endpoint to retrieve the main post feed
    @GetMapping("/feed")
    public ResponseEntity<List<PostResponseDTO>> getFeed(@RequestParam(required = false) Long userId) {
        List<PostResponseDTO> feed = postService.getFeed(userId);
        return ResponseEntity.ok(feed);
    }

    // Endpoint to retrieve posts authored by a specific user ID or username
    @GetMapping("/user/{userIdOrUsername}")
    public ResponseEntity<List<PostResponseDTO>> getUserPosts(
            @PathVariable String userIdOrUsername,
            @RequestParam(required = false) Long viewerId) {
        return ResponseEntity.ok(postService.getUserPosts(userIdOrUsername, viewerId));
    }

    // Endpoint to create a new post
    @PostMapping
    public ResponseEntity<PostResponseDTO> createPost(@RequestBody CreatePostRequestDTO request) {
        PostResponseDTO newPost = postService.createPost(request);
        return ResponseEntity.ok(newPost);
    }

    // Endpoint to toggle the like status of a specific post
    @PostMapping("/{postId}/like")
    public ResponseEntity<Void> toggleLike(@PathVariable Long postId, @RequestParam Long userId) {
        postService.toggleLike(postId, userId);
        return ResponseEntity.ok().build();
    }

    // Endpoint to add a comment to a specific post
    @PostMapping("/{postId}/comment")
    public ResponseEntity<Void> addComment(@PathVariable Long postId, @RequestParam Long userId, @RequestBody String content) {
        postService.addComment(postId, userId, content);
        return ResponseEntity.ok().build();
    }
}
