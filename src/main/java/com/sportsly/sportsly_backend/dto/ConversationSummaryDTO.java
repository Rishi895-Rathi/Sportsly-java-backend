package com.sportsly.sportsly_backend.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ConversationSummaryDTO {
    private Long id;
    private String name;
    private String avatar;
    private String lastMessage;
    private LocalDateTime time;
    private Integer unread;
    private boolean isGroup;
}
