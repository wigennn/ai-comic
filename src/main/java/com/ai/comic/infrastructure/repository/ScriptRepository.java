package com.ai.comic.infrastructure.repository;

import com.ai.comic.domain.model.Script;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ScriptRepository extends JpaRepository<Script, Long> {
    
    List<Script> findByProjectIdOrderBySceneNumberAsc(Long projectId);
    
    void deleteByProjectId(Long projectId);
}
