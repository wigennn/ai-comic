package com.ai.comic.interfaces.dto;

import com.ai.comic.domain.model.Project;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectDTO {
    private Long id;
    private Long userId;
    private String title;
    private String description;
    private String coverImageUrl;
    private String status;
    private String videoUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public static ProjectDTO fromEntity(Project project) {
        return ProjectDTO.builder()
                .id(project.getId())
                .userId(project.getUserId())
                .title(project.getTitle())
                .description(project.getDescription())
                .coverImageUrl(project.getCoverImageUrl())
                .status(project.getStatus().name())
                .videoUrl(project.getVideoUrl())
                .createdAt(project.getCreatedAt())
                .updatedAt(project.getUpdatedAt())
                .build();
    }
}
