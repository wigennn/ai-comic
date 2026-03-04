package com.ai.comic.infrastructure.repository;

import com.ai.comic.domain.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    
    List<Task> findByProjectIdOrderByCreatedAtDesc(Long projectId);
    
    List<Task> findByProjectIdAndStatus(Long projectId, Task.TaskStatus status);
    
    List<Task> findByStatusOrderByCreatedAtAsc(Task.TaskStatus status);
}
