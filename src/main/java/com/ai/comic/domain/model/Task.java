package com.ai.comic.domain.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "tasks")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Task {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "project_id", nullable = false)
    private Long projectId;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "task_type", nullable = false)
    private TaskType taskType;
    
    @Column(name = "task_data", columnDefinition = "JSON")
    private String taskData;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private TaskStatus status = TaskStatus.PENDING;
    
    @Column
    @Builder.Default
    private Integer progress = 0;
    
    @Column(name = "result_data", columnDefinition = "JSON")
    private String resultData;
    
    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
    
    @Column(name = "updated_at", nullable = false)
    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();
    
    @Column(name = "completed_at")
    private LocalDateTime completedAt;
    
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
    
    public void markAsProcessing() {
        this.status = TaskStatus.PROCESSING;
        this.updatedAt = LocalDateTime.now();
    }
    
    public void markAsCompleted(String resultData) {
        this.status = TaskStatus.COMPLETED;
        this.resultData = resultData;
        this.completedAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    public void markAsFailed(String errorMessage) {
        this.status = TaskStatus.FAILED;
        this.errorMessage = errorMessage;
        this.completedAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    public void updateProgress(Integer progress) {
        this.progress = progress;
        this.updatedAt = LocalDateTime.now();
    }
    
    public enum TaskType {
        TEXT_TO_IMAGE, IMAGE_TO_ANIMATION, TEXT_TO_SPEECH, VIDEO_COMPOSE
    }
    
    public enum TaskStatus {
        PENDING, PROCESSING, COMPLETED, FAILED
    }
}
