package com.sportsly.sportsly_backend.dto;

import com.sportsly.sportsly_backend.entity.PostType;
import lombok.Data;

@Data
public class CreatePostRequestDTO {
    private PostType postType;
    private String content;
    private String imageUrl;
    private String tournamentName;
    private Long userId; // For mock authentication
}
