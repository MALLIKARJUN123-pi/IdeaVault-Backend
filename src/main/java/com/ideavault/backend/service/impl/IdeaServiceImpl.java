package com.ideavault.backend.service.impl;

import com.ideavault.backend.dto.ActivityLogResponse;
import com.ideavault.backend.dto.IdeaRequest;
import com.ideavault.backend.dto.IdeaResponse;
import com.ideavault.backend.dto.StatsResponse;
import com.ideavault.backend.entity.ActivityLog;
import com.ideavault.backend.entity.Idea;
import com.ideavault.backend.entity.User;
import com.ideavault.backend.exception.BadRequestException;
import com.ideavault.backend.exception.ResourceNotFoundException;
import com.ideavault.backend.mapper.IdeaMapper;
import com.ideavault.backend.repository.ActivityLogRepository;
import com.ideavault.backend.repository.IdeaRepository;
import com.ideavault.backend.repository.UserRepository;
import com.ideavault.backend.service.IdeaService;
import jakarta.persistence.criteria.Predicate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class IdeaServiceImpl implements IdeaService {

    @Autowired
    private IdeaRepository ideaRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ActivityLogRepository activityLogRepository;

    @Autowired
    private IdeaMapper ideaMapper;

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }

    private Idea getIdeaByIdAndUser(Long id, User user) {
        return ideaRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Idea not found or access denied for ID: " + id));
    }

    private void logActivity(User user, Idea idea, String action, String details) {
        ActivityLog log = ActivityLog.builder()
                .user(user)
                .idea(idea)
                .action(action)
                .details(details)
                .build();
        activityLogRepository.save(log);
    }

    @Override
    public IdeaResponse createIdea(String email, IdeaRequest request) {
        User user = getUserByEmail(email);
        Idea idea = ideaMapper.toEntity(request, user);
        Idea savedIdea = ideaRepository.save(idea);
        
        logActivity(user, savedIdea, "CREATED", "Created idea: " + idea.getTitle());
        return ideaMapper.toResponse(savedIdea);
    }

    @Override
    public IdeaResponse getIdea(String email, Long id) {
        User user = getUserByEmail(email);
        Idea idea = getIdeaByIdAndUser(id, user);
        return ideaMapper.toResponse(idea);
    }

    @Override
    public Page<IdeaResponse> getAllIdeas(String email, Pageable pageable) {
        User user = getUserByEmail(email);
        return ideaRepository.findAllByUserId(user.getId(), pageable)
                .map(ideaMapper::toResponse);
    }

    @Override
    public List<IdeaResponse> getAllIdeasForExport(String email) {
        User user = getUserByEmail(email);
        return ideaRepository.findAllByUserId(user.getId())
                .stream()
                .map(ideaMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public IdeaResponse updateIdea(String email, Long id, IdeaRequest request) {
        User user = getUserByEmail(email);
        Idea idea = getIdeaByIdAndUser(id, user);
        
        ideaMapper.updateEntityFromRequest(request, idea);
        Idea updatedIdea = ideaRepository.save(idea);
        
        logActivity(user, updatedIdea, "UPDATED", "Updated idea: " + idea.getTitle());
        return ideaMapper.toResponse(updatedIdea);
    }

    @Override
    public void deleteIdea(String email, Long id) {
        User user = getUserByEmail(email);
        Idea idea = getIdeaByIdAndUser(id, user);
        
        // This will trigger soft delete due to @SQLDelete(sql = "UPDATE ideas SET deleted = true WHERE id = ?")
        ideaRepository.delete(idea);
        
        logActivity(user, null, "DELETED", "Deleted idea: " + idea.getTitle() + " (ID: " + id + ")");
    }

    @Override
    public IdeaResponse toggleFavorite(String email, Long id) {
        User user = getUserByEmail(email);
        Idea idea = getIdeaByIdAndUser(id, user);
        
        idea.setFavorite(!idea.getFavorite());
        Idea updated = ideaRepository.save(idea);
        
        String action = updated.getFavorite() ? "FAVORITED" : "UNFAVORITED";
        logActivity(user, updated, action, action + " idea: " + idea.getTitle());
        
        return ideaMapper.toResponse(updated);
    }

    @Override
    public IdeaResponse togglePin(String email, Long id) {
        User user = getUserByEmail(email);
        Idea idea = getIdeaByIdAndUser(id, user);
        
        idea.setPinned(!idea.getPinned());
        Idea updated = ideaRepository.save(idea);
        
        String action = updated.getPinned() ? "PINNED" : "UNPINNED";
        logActivity(user, updated, action, action + " idea: " + idea.getTitle());
        
        return ideaMapper.toResponse(updated);
    }

    @Override
    public IdeaResponse duplicateIdea(String email, Long id) {
        User user = getUserByEmail(email);
        Idea original = getIdeaByIdAndUser(id, user);
        
        Idea duplicate = Idea.builder()
                .user(user)
                .title("Copy of " + original.getTitle())
                .description(original.getDescription())
                .category(original.getCategory())
                .tags(original.getTags())
                .status(original.getStatus())
                .priority(original.getPriority())
                .notes(original.getNotes())
                .favorite(original.getFavorite())
                .pinned(original.getPinned())
                .color(original.getColor())
                .deleted(false)
                .build();
                
        Idea saved = ideaRepository.save(duplicate);
        logActivity(user, saved, "DUPLICATED", "Duplicated idea from ID: " + id + " as Copy of " + original.getTitle());
        
        return ideaMapper.toResponse(saved);
    }

    @Override
    public Page<IdeaResponse> searchIdeas(String email, String query, Pageable pageable) {
        User user = getUserByEmail(email);
        
        Specification<Idea> spec = (root, q, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("user").get("id"), user.getId()));
            
            if (query != null && !query.trim().isEmpty()) {
                String searchPattern = "%" + query.trim().toLowerCase() + "%";
                Predicate titlePred = cb.like(cb.lower(root.get("title")), searchPattern);
                Predicate descPred = cb.like(cb.lower(root.get("description")), searchPattern);
                Predicate catPred = cb.like(cb.lower(root.get("category")), searchPattern);
                Predicate tagsPred = cb.like(cb.lower(root.get("tags")), searchPattern);
                Predicate notesPred = cb.like(cb.lower(root.get("notes")), searchPattern);
                
                predicates.add(cb.or(titlePred, descPred, catPred, tagsPred, notesPred));
            }
            
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        
        return ideaRepository.findAll(spec, pageable).map(ideaMapper::toResponse);
    }

    @Override
    public Page<IdeaResponse> filterIdeas(String email, String status, String priority, String category, 
                                         Boolean favorite, String dateRange, String dateFrom, String dateTo, 
                                         Pageable pageable) {
        User user = getUserByEmail(email);
        
        Specification<Idea> spec = (root, q, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("user").get("id"), user.getId()));
            
            if (status != null && !status.isEmpty()) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (priority != null && !priority.isEmpty()) {
                predicates.add(cb.equal(root.get("priority"), priority));
            }
            if (category != null && !category.isEmpty()) {
                predicates.add(cb.equal(root.get("category"), category));
            }
            if (favorite != null) {
                predicates.add(cb.equal(root.get("favorite"), favorite));
            }
            
            // Date Filter Parsing
            if (dateRange != null && !dateRange.isEmpty()) {
                LocalDateTime start = null;
                LocalDateTime end = LocalDateTime.now();
                LocalDate today = LocalDate.now();
                
                switch (dateRange) {
                    case "Today":
                        start = today.atStartOfDay();
                        break;
                    case "Yesterday":
                        start = today.minusDays(1).atStartOfDay();
                        end = today.minusDays(1).atTime(LocalTime.MAX);
                        break;
                    case "This Week":
                        start = today.with(DayOfWeek.MONDAY).atStartOfDay();
                        break;
                    case "This Month":
                        start = today.withDayOfMonth(1).atStartOfDay();
                        break;
                    case "Custom":
                        if (dateFrom != null && !dateFrom.isEmpty()) {
                            start = LocalDate.parse(dateFrom).atStartOfDay();
                        }
                        if (dateTo != null && !dateTo.isEmpty()) {
                            end = LocalDate.parse(dateTo).atTime(LocalTime.MAX);
                        }
                        break;
                }
                
                if (start != null) {
                    predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), start));
                }
                if (end != null) {
                    predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), end));
                }
            }
            
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        
        return ideaRepository.findAll(spec, pageable).map(ideaMapper::toResponse);
    }

    @Override
    public StatsResponse getStats(String email) {
        User user = getUserByEmail(email);
        Long userId = user.getId();
        
        long total = ideaRepository.countByUserId(userId);
        long favorite = ideaRepository.countByUserIdAndFavoriteTrue(userId);
        
        LocalDate today = LocalDate.now();
        long todayCount = ideaRepository.countByUserIdAndCreatedAtGreaterThanEqual(userId, today.atStartOfDay());
        long weekCount = ideaRepository.countByUserIdAndCreatedAtGreaterThanEqual(userId, today.with(DayOfWeek.MONDAY).atStartOfDay());
        long monthCount = ideaRepository.countByUserIdAndCreatedAtGreaterThanEqual(userId, today.withDayOfMonth(1).atStartOfDay());
        
        // Pin count using JPA specifications since custom JPQL is simpler
        Specification<Idea> pinSpec = (root, q, cb) -> cb.and(
                cb.equal(root.get("user").get("id"), userId),
                cb.equal(root.get("pinned"), true)
        );
        long pinnedCount = ideaRepository.count(pinSpec);

        // Group distributions
        Map<String, Long> categoryDistribution = new HashMap<>();
        for (Object[] row : ideaRepository.countIdeasGroupedByCategory(userId)) {
            String cat = row[0] != null ? (String) row[0] : "Uncategorized";
            categoryDistribution.put(cat, (Long) row[1]);
        }

        Map<String, Long> statusDistribution = new HashMap<>();
        for (Object[] row : ideaRepository.countIdeasGroupedByStatus(userId)) {
            String status = row[0] != null ? (String) row[0] : "Unknown";
            statusDistribution.put(status, (Long) row[1]);
        }

        return StatsResponse.builder()
                .totalIdeas(total)
                .createdToday(todayCount)
                .createdThisWeek(weekCount)
                .createdThisMonth(monthCount)
                .favoritesCount(favorite)
                .pinnedCount(pinnedCount)
                .categoryDistribution(categoryDistribution)
                .statusDistribution(statusDistribution)
                .build();
    }

    @Override
    public List<ActivityLogResponse> getRecentActivities(String email) {
        User user = getUserByEmail(email);
        return activityLogRepository.findTop10ByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(log -> ActivityLogResponse.builder()
                        .id(log.getId())
                        .userId(log.getUser() != null ? log.getUser().getId() : null)
                        .ideaId(log.getIdea() != null ? log.getIdea().getId() : null)
                        .action(log.getAction())
                        .details(log.getDetails())
                        .createdAt(log.getCreatedAt())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public List<IdeaResponse> getRecentIdeas(String email) {
        User user = getUserByEmail(email);
        return ideaRepository.findTop5ByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(ideaMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<IdeaResponse> getFavorites(String email) {
        User user = getUserByEmail(email);
        return ideaRepository.findAllByUserIdAndFavoriteTrue(user.getId())
                .stream()
                .map(ideaMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<IdeaResponse> getCalendarIdeas(String email) {
        User user = getUserByEmail(email);
        return ideaRepository.findAllByUserId(user.getId())
                .stream()
                .map(ideaMapper::toResponse)
                .collect(Collectors.toList());
    }
}
