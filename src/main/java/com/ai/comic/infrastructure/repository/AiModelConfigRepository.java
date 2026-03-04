package com.ai.comic.infrastructure.repository;

import com.ai.comic.domain.model.AiModelConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AiModelConfigRepository extends JpaRepository<AiModelConfig, Long> {
    
    /**
     * 查询用户的所有配置
     */
    List<AiModelConfig> findByUserIdOrderByConfigTypeAsc(Long userId);
    
    /**
     * 查询用户指定类型的配置
     */
    List<AiModelConfig> findByUserIdAndConfigType(Long userId, AiModelConfig.ConfigType configType);
    
    /**
     * 查询用户指定类型的默认配置
     */
    @Query("SELECT c FROM AiModelConfig c WHERE c.userId = :userId AND c.configType = :configType AND c.isDefault = true AND c.enabled = true")
    Optional<AiModelConfig> findDefaultByUserIdAndConfigType(Long userId, AiModelConfig.ConfigType configType);
    
    /**
     * 查询用户指定类型的启用配置
     */
    List<AiModelConfig> findByUserIdAndConfigTypeAndEnabledTrue(Long userId, AiModelConfig.ConfigType configType);
    
    /**
     * 检查用户是否已有默认配置
     */
    boolean existsByUserIdAndConfigTypeAndIsDefaultTrue(Long userId, AiModelConfig.ConfigType configType);
    
    /**
     * 删除用户的所有配置
     */
    void deleteByUserId(Long userId);
}
