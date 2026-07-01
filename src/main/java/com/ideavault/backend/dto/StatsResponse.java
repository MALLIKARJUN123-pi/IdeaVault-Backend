package com.ideavault.backend.dto;

import lombok.*;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StatsResponse {
    private long totalIdeas;
    private long createdToday;
    private long createdThisWeek;
    private long createdThisMonth;
    private long favoritesCount;
    private long pinnedCount;
    private Map<String, Long> categoryDistribution;
    private Map<String, Long> statusDistribution;
}
