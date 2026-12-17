package com.sportsly.sportsly_backend.dto;

import lombok.Data;

@Data
public class LoginRequestDTO {
    private String identifier;
    private String email;
    private String username;
    private String password;
}
