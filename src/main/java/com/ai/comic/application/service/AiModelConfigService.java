package com.ai.comic.application.service;

import com.ai.comic.domain.model.AiModelConfig;
import com.ai.comic.infrastructure.repository.AiModelConfigRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AiModelConfigService {
    
    private final AiModelConfigRepository configRepository;
    private final ObjectMapper objectMapper;
    
    /**
     * 获取用户的所有配置
     */
    public List<AiModelConfig> getUserConfigs(Long userId) {
        return configRepository.findByUserIdOrderByConfigTypeAsc(userId);
    }
    
    /**
     * 获取用户指定类型的配置列表
     */
    public List<AiModelConfig> getConfigsByType(Long userId, AiModelConfig.ConfigType configType) {
        return configRepository.findByUserIdAndConfigTypeAndEnabledTrue(userId, configType);
    }
    
    /**
     * 获取用户指定类型的默认配置
     */
    public Optional<AiModelConfig> getDefaultConfig(Long userId, AiModelConfig.ConfigType configType) {
        return configRepository.findDefaultByUserIdAndConfigType(userId, configType);
    }
    
    /**
     * 根据ID获取配置
     */
    public AiModelConfig getConfigById(Long configId) {
        return configRepository.findById(configId)
                .orElseThrow(() -> new RuntimeException("配置不存在: " + configId));
    }
    
    /**
     * 创建配置
     */
    @Transactional
    public AiModelConfig createConfig(AiModelConfig config) {
        // 如果设置为默认配置，需要取消同类型的其他默认配置
        if (config.getIsDefault() != null && config.getIsDefault()) {
            cancelOtherDefaults(config.getUserId(), config.getConfigType());
        }
        
        return configRepository.save(config);
    }
    
    /**
     * 更新配置
     */
    @Transactional
    public AiModelConfig updateConfig(Long configId, AiModelConfig updatedConfig) {
        AiModelConfig config = configRepository.findById(configId)
                .orElseThrow(() -> new RuntimeException("配置不存在: " + configId));
        
        // 更新字段
        config.setProvider(updatedConfig.getProvider());
        config.setApiKey(updatedConfig.getApiKey());
        config.setBaseUrl(updatedConfig.getBaseUrl());
        config.setModelName(updatedConfig.getModelName());
        config.setConfigParams(updatedConfig.getConfigParams());
        config.setEnabled(updatedConfig.getEnabled());
        
        // 如果设置为默认配置，需要取消同类型的其他默认配置
        if (updatedConfig.getIsDefault() != null && updatedConfig.getIsDefault()) {
            cancelOtherDefaults(config.getUserId(), updatedConfig.getConfigType(), configId);
            config.setIsDefault(true);
        } else {
            config.setIsDefault(updatedConfig.getIsDefault());
        }
        
        return configRepository.save(config);
    }
    
    /**
     * 删除配置
     */
    @Transactional
    public void deleteConfig(Long configId) {
        configRepository.deleteById(configId);
    }
    
    /**
     * 设置默认配置
     */
    @Transactional
    public AiModelConfig setAsDefault(Long configId) {
        AiModelConfig config = configRepository.findById(configId)
                .orElseThrow(() -> new RuntimeException("配置不存在: " + configId));
        
        // 取消同类型的其他默认配置
        cancelOtherDefaults(config.getUserId(), config.getConfigType(), configId);
        
        config.setIsDefault(true);
        return configRepository.save(config);
    }
    
    /**
     * 取消其他默认配置
     */
    private void cancelOtherDefaults(Long userId, AiModelConfig.ConfigType configType) {
        cancelOtherDefaults(userId, configType, null);
    }
    
    /**
     * 取消其他默认配置（排除指定ID）
     */
    private void cancelOtherDefaults(Long userId, AiModelConfig.ConfigType configType, Long excludeId) {
        List<AiModelConfig> defaults = configRepository.findByUserIdAndConfigType(userId, configType);
        defaults.stream()
                .filter(c -> c.getIsDefault() && (excludeId == null || !c.getId().equals(excludeId)))
                .forEach(c -> {
                    c.setIsDefault(false);
                    configRepository.save(c);
                });
    }
    
    /**
     * 获取配置参数Map
     */
    public Map<String, Object> getConfigParamsMap(AiModelConfig config) {
        if (config.getConfigParams() == null || config.getConfigParams().isEmpty()) {
            return new HashMap<>();
        }
        
        try {
            return objectMapper.readValue(config.getConfigParams(), Map.class);
        } catch (Exception e) {
            log.warn("Failed to parse config params", e);
            return new HashMap<>();
        }
    }
}
