package com.sportsly.sportsly_backend.dto;

import lombok.Data;

@Data
public class SignupRequestDTO {
    private String username;
    private String password;
    private String fullName;
    private String email;
}
