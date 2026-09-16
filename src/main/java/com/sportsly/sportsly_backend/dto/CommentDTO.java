package com.sportsly.sportsly_backend.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CommentDTO {
    private Long id;
    private String name;
    private String avatar;
    private String text;
}
