package com.sportsly.sportsly_backend.dto;

import lombok.Data;

@Data
public class ChangePasswordRequestDTO {
    private Long userId;
    private String currentPassword;
    private String newPassword;
}
