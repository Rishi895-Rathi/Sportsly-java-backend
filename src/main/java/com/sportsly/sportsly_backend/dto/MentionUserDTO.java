package com.sportsly.sportsly_backend.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MentionUserDTO {
    private Long id;
    private String username;
    private String name;
    private String avatar;
}
