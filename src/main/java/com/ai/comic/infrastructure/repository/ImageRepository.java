package com.ai.comic.infrastructure.repository;

import com.ai.comic.domain.model.Image;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ImageRepository extends JpaRepository<Image, Long> {
    
    List<Image> findByProjectIdOrderBySceneNumberAsc(Long projectId);
    
    List<Image> findByProjectIdAndStatus(Long projectId, Image.ProcessingStatus status);
}
