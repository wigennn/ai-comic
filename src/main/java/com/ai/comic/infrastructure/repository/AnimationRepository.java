package com.ai.comic.infrastructure.repository;

import com.ai.comic.domain.model.Animation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnimationRepository extends JpaRepository<Animation, Long> {
    
    List<Animation> findByProjectIdOrderByCreatedAtAsc(Long projectId);
    
    List<Animation> findByImageId(Long imageId);
    
    List<Animation> findByProjectIdAndStatus(Long projectId, Animation.ProcessingStatus status);
}
