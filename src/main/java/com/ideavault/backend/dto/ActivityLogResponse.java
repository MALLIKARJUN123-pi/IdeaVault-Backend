package com.ideavault.backend.dto;

import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ActivityLogResponse {
    private Long id;
    private Long userId;
    private Long ideaId;
    private String action;
    private String details;
    private LocalDateTime createdAt;
}
