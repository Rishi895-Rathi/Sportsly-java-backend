package com.sportsly.sportsly_backend.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UsernameCheckResponseDTO {
    private boolean available;
    private String username;
    private String error;
}
