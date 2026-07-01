package com.ideavault.backend.controller;

import com.ideavault.backend.dto.ActivityLogResponse;
import com.ideavault.backend.dto.IdeaRequest;
import com.ideavault.backend.dto.IdeaResponse;
import com.ideavault.backend.dto.StatsResponse;
import com.ideavault.backend.entity.ActivityLog;
import com.ideavault.backend.service.ExportService;
import com.ideavault.backend.service.IdeaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayInputStream;
import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ideas")
public class IdeaController {

    @Autowired
    private IdeaService ideaService;

    @Autowired
    private ExportService exportService;

    @PostMapping
    public ResponseEntity<IdeaResponse> createIdea(Principal principal, @Valid @RequestBody IdeaRequest request) {
        IdeaResponse response = ideaService.createIdea(principal.getName(), request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<IdeaResponse> getIdea(Principal principal, @PathVariable Long id) {
        IdeaResponse response = ideaService.getIdea(principal.getName(), id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<Page<IdeaResponse>> getAllIdeas(
            Principal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        
        Sort sort = direction.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<IdeaResponse> ideas = ideaService.getAllIdeas(principal.getName(), pageable);
        return ResponseEntity.ok(ideas);
    }

    @PutMapping("/{id}")
    public ResponseEntity<IdeaResponse> updateIdea(
            Principal principal,
            @PathVariable Long id,
            @Valid @RequestBody IdeaRequest request) {
        IdeaResponse response = ideaService.updateIdea(principal.getName(), id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteIdea(Principal principal, @PathVariable Long id) {
        ideaService.deleteIdea(principal.getName(), id);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Idea deleted successfully (soft deleted).");
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/favorite")
    public ResponseEntity<IdeaResponse> toggleFavorite(Principal principal, @PathVariable Long id) {
        IdeaResponse response = ideaService.toggleFavorite(principal.getName(), id);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/pin")
    public ResponseEntity<IdeaResponse> togglePin(Principal principal, @PathVariable Long id) {
        IdeaResponse response = ideaService.togglePin(principal.getName(), id);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/duplicate")
    public ResponseEntity<IdeaResponse> duplicateIdea(Principal principal, @PathVariable Long id) {
        IdeaResponse response = ideaService.duplicateIdea(principal.getName(), id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    public ResponseEntity<Page<IdeaResponse>> searchIdeas(
            Principal principal,
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        
        Sort sort = direction.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<IdeaResponse> ideas = ideaService.searchIdeas(principal.getName(), query, pageable);
        return ResponseEntity.ok(ideas);
    }

    @GetMapping("/filter")
    public ResponseEntity<Page<IdeaResponse>> filterIdeas(
            Principal principal,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Boolean favorite,
            @RequestParam(required = false) String dateRange,
            @RequestParam(required = false) String dateFrom,
            @RequestParam(required = false) String dateTo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        
        Sort sort = direction.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<IdeaResponse> ideas = ideaService.filterIdeas(
                principal.getName(), status, priority, category, favorite, dateRange, dateFrom, dateTo, pageable);
        return ResponseEntity.ok(ideas);
    }

    @GetMapping("/stats")
    public ResponseEntity<StatsResponse> getStats(Principal principal) {
        StatsResponse stats = ideaService.getStats(principal.getName());
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/activities")
    public ResponseEntity<List<ActivityLogResponse>> getActivities(Principal principal) {
        List<ActivityLogResponse> logs = ideaService.getRecentActivities(principal.getName());
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/recent")
    public ResponseEntity<List<IdeaResponse>> getRecentIdeas(Principal principal) {
        List<IdeaResponse> recent = ideaService.getRecentIdeas(principal.getName());
        return ResponseEntity.ok(recent);
    }

    @GetMapping("/favorites")
    public ResponseEntity<List<IdeaResponse>> getFavorites(Principal principal) {
        List<IdeaResponse> favorites = ideaService.getFavorites(principal.getName());
        return ResponseEntity.ok(favorites);
    }

    @GetMapping("/calendar")
    public ResponseEntity<List<IdeaResponse>> getCalendarIdeas(Principal principal) {
        List<IdeaResponse> calendarIdeas = ideaService.getCalendarIdeas(principal.getName());
        return ResponseEntity.ok(calendarIdeas);
    }

    @GetMapping("/export/pdf")
    public ResponseEntity<InputStreamResource> exportPdf(@RequestParam String email) {
        // Authenticated or parameter-based user verification
        ByteArrayInputStream bis = exportService.exportToPdf(email);
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "attachment; filename=ideas.pdf");

        return ResponseEntity
                .ok()
                .headers(headers)
                .contentType(MediaType.APPLICATION_PDF)
                .body(new InputStreamResource(bis));
    }

    @GetMapping("/export/excel")
    public ResponseEntity<InputStreamResource> exportExcel(@RequestParam String email) {
        ByteArrayInputStream bis = exportService.exportToExcel(email);
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "attachment; filename=ideas.xlsx");

        return ResponseEntity
                .ok()
                .headers(headers)
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(new InputStreamResource(bis));
    }

    @GetMapping("/export/csv")
    public ResponseEntity<InputStreamResource> exportCsv(@RequestParam String email) {
        ByteArrayInputStream bis = exportService.exportToCsv(email);
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "attachment; filename=ideas.csv");

        return ResponseEntity
                .ok()
                .headers(headers)
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(new InputStreamResource(bis));
    }
}
