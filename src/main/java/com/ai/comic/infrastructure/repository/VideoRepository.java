package com.ai.comic.infrastructure.repository;

import com.ai.comic.domain.model.Video;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VideoRepository extends JpaRepository<Video, Long> {
    
    List<Video> findByProjectIdOrderByCreatedAtDesc(Long projectId);
    
    Optional<Video> findFirstByProjectIdAndStatusOrderByCreatedAtDesc(Long projectId, Video.ProcessingStatus status);
}
