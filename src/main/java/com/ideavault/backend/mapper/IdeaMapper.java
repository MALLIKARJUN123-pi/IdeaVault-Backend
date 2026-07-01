package com.ideavault.backend.mapper;

import com.ideavault.backend.dto.IdeaRequest;
import com.ideavault.backend.dto.IdeaResponse;
import com.ideavault.backend.entity.Idea;
import com.ideavault.backend.entity.User;
import org.springframework.stereotype.Component;

@Component
public class IdeaMapper {

    public IdeaResponse toResponse(Idea idea) {
        if (idea == null) {
            return null;
        }

        return IdeaResponse.builder()
                .id(idea.getId())
                .userId(idea.getUser() != null ? idea.getUser().getId() : null)
                .title(idea.getTitle())
                .description(idea.getDescription())
                .category(idea.getCategory())
                .tags(idea.getTags())
                .status(idea.getStatus())
                .priority(idea.getPriority())
                .notes(idea.getNotes())
                .favorite(idea.getFavorite())
                .pinned(idea.getPinned())
                .color(idea.getColor())
                .createdAt(idea.getCreatedAt())
                .updatedAt(idea.getUpdatedAt())
                .build();
    }

    public Idea toEntity(IdeaRequest request, User user) {
        if (request == null) {
            return null;
        }

        return Idea.builder()
                .user(user)
                .title(request.getTitle())
                .description(request.getDescription())
                .category(request.getCategory())
                .tags(request.getTags())
                .status(request.getStatus())
                .priority(request.getPriority())
                .notes(request.getNotes())
                .favorite(request.getFavorite() != null && request.getFavorite())
                .pinned(request.getPinned() != null && request.getPinned())
                .color(request.getColor())
                .deleted(false)
                .build();
    }

    public void updateEntityFromRequest(IdeaRequest request, Idea idea) {
        if (request == null || idea == null) {
            return;
        }

        idea.setTitle(request.getTitle());
        idea.setDescription(request.getDescription());
        idea.setCategory(request.getCategory());
        idea.setTags(request.getTags());
        idea.setStatus(request.getStatus());
        idea.setPriority(request.getPriority());
        idea.setNotes(request.getNotes());
        
        if (request.getFavorite() != null) {
            idea.setFavorite(request.getFavorite());
        }
        if (request.getPinned() != null) {
            idea.setPinned(request.getPinned());
        }
        idea.setColor(request.getColor());
    }
}
