package com.sportsly.sportsly_backend.dto;

import lombok.Data;

@Data
public class SendMessageDTO {
    private Long conversationId;
    private Long senderId;
    private Long receiverId;
    private String content;
}
