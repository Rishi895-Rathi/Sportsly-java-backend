package com.sportsly.sportsly_backend.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PostResponseDTO {
    private Long id;
    private String img;
    private String avatar;
    private String name;
    private boolean verified;
    private String caption;
    private long likes;
    private boolean hasLiked;
    private java.util.List<CommentDTO> commentsList;
}
