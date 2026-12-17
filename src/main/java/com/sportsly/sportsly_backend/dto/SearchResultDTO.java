package com.sportsly.sportsly_backend.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SearchResultDTO {
    private String id;
    private String type; // user, tournament, group, tag
    private String name;
    private String subtitle;
    private String image;
}
