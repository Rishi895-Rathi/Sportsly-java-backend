package com.sportsly.sportsly_backend.controller;

import com.sportsly.sportsly_backend.entity.Tag;
import com.sportsly.sportsly_backend.repository.TagRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tags")
@CrossOrigin(origins = "*")
public class TagController {

    @Autowired
    private TagRepository tagRepository;

    // Retrieve trending tags
    @GetMapping("/trending")
    public ResponseEntity<List<Tag>> getTrendingTags() {
        return ResponseEntity.ok(tagRepository.findTop10ByOrderByTrendingScoreDesc());
    }
}
