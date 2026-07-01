package com.ideavault.backend.service;

import com.ideavault.backend.dto.ActivityLogResponse;
import com.ideavault.backend.dto.IdeaRequest;
import com.ideavault.backend.dto.IdeaResponse;
import com.ideavault.backend.dto.StatsResponse;
import com.ideavault.backend.entity.ActivityLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface IdeaService {
    IdeaResponse createIdea(String email, IdeaRequest request);
    
    IdeaResponse getIdea(String email, Long id);
    
    Page<IdeaResponse> getAllIdeas(String email, Pageable pageable);
    
    List<IdeaResponse> getAllIdeasForExport(String email);
    
    IdeaResponse updateIdea(String email, Long id, IdeaRequest request);
    
    void deleteIdea(String email, Long id);
    
    IdeaResponse toggleFavorite(String email, Long id);
    
    IdeaResponse togglePin(String email, Long id);
    
    IdeaResponse duplicateIdea(String email, Long id);
    
    Page<IdeaResponse> searchIdeas(String email, String query, Pageable pageable);
    
    Page<IdeaResponse> filterIdeas(String email, String status, String priority, String category, 
                                   Boolean favorite, String dateRange, String dateFrom, String dateTo, 
                                   Pageable pageable);
    
    StatsResponse getStats(String email);
    
    List<ActivityLogResponse> getRecentActivities(String email);
    
    List<IdeaResponse> getRecentIdeas(String email);
    
    List<IdeaResponse> getFavorites(String email);
    
    List<IdeaResponse> getCalendarIdeas(String email);
}
