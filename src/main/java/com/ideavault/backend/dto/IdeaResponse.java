package com.ideavault.backend.dto;

import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IdeaResponse {
    private Long id;
    private Long userId;
    private String title;
    private String description;
    private String category;
    private String tags;
    private String status;
    private String priority;
    private String notes;
    private Boolean favorite;
    private Boolean pinned;
    private String color;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
