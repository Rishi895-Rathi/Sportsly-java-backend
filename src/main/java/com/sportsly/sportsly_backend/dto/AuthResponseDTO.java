package com.sportsly.sportsly_backend.dto;

import com.sportsly.sportsly_backend.entity.User;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AuthResponseDTO {
    private String token; // Mock token for now
    private User user;
}
