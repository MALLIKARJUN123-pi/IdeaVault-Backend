package com.ideavault.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IdeaRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title must not exceed 200 characters")
    private String title;

    @NotBlank(message = "Description is required")
    private String description;

    @Size(max = 100, message = "Category must not exceed 100 characters")
    private String category;

    @Size(max = 255, message = "Tags must not exceed 255 characters")
    private String tags;

    @Builder.Default
    private String status = "New"; // New, In Progress, Completed, Archived

    @Builder.Default
    private String priority = "Medium"; // Low, Medium, High

    private String notes;

    @Builder.Default
    private Boolean favorite = false;

    @Builder.Default
    private Boolean pinned = false;

    @Size(max = 20, message = "Color must not exceed 20 characters")
    private String color;
}
