package com.ai.comic.infrastructure.repository;

import com.ai.comic.domain.model.VoiceOver;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VoiceOverRepository extends JpaRepository<VoiceOver, Long> {
    
    List<VoiceOver> findByProjectIdOrderByCreatedAtAsc(Long projectId);
    
    List<VoiceOver> findByScriptId(Long scriptId);
    
    List<VoiceOver> findByProjectIdAndStatus(Long projectId, VoiceOver.ProcessingStatus status);
}
