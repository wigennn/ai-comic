package com.ai.comic.infrastructure.ai.service;

import com.ai.comic.application.service.AiModelConfigService;
import com.ai.comic.domain.model.AiModelConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

/**
 * AI配置提供者
 * 负责从数据库获取用户配置，如果没有则使用默认配置
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AiConfigProvider {
    
    private final AiModelConfigService configService;
    private final ObjectMapper objectMapper;
    
    // 默认配置（从application.yml读取）
    @Value("${langchain4j.open-ai.chat-model.api-key:}")
    private String defaultChatApiKey;
    
    @Value("${langchain4j.open-ai.chat-model.base-url:https://api.openai.com/v1}")
    private String defaultChatBaseUrl;
    
    @Value("${langchain4j.open-ai.chat-model.model-name:gpt-4}")
    private String defaultChatModelName;
    
    @Value("${langchain4j.open-ai.image-model.api-key:}")
    private String defaultImageApiKey;
    
    @Value("${langchain4j.open-ai.image-model.base-url:https://api.openai.com/v1}")
    private String defaultImageBaseUrl;
    
    @Value("${langchain4j.open-ai.image-model.model-name:dall-e-3}")
    private String defaultImageModelName;
    
    @Value("${langchain4j.open-ai.speech-model.api-key:}")
    private String defaultSpeechApiKey;
    
    @Value("${langchain4j.open-ai.speech-model.base-url:https://api.openai.com/v1}")
    private String defaultSpeechBaseUrl;
    
    @Value("${langchain4j.open-ai.speech-model.model-name:tts-1}")
    private String defaultSpeechModelName;
    
    @Value("${ai.services.image-to-animation.api-key:}")
    private String defaultAnimationApiKey;
    
    @Value("${ai.services.image-to-animation.base-url:https://cloud.leonardo.ai/api/rest/v1}")
    private String defaultAnimationBaseUrl;
    
    /**
     * 获取用户配置，如果没有则返回默认配置
     */
    public AiServiceConfig getConfig(Long userId, AiModelConfig.ConfigType configType) {
        // 尝试从数据库获取用户配置
        Optional<AiModelConfig> userConfig = configService.getDefaultConfig(userId, configType);
        
        if (userConfig.isPresent() && userConfig.get().getEnabled()) {
            AiModelConfig config = userConfig.get();
            log.info("Using user config for userId: {}, type: {}", userId, configType);
            
            Map<String, Object> params = configService.getConfigParamsMap(config);
            
            return AiServiceConfig.builder()
                    .apiKey(config.getApiKey())
                    .baseUrl(config.getBaseUrl())
                    .modelName(config.getModelName())
                    .provider(config.getProvider())
                    .configParams(params)
                    .build();
        }
        
        // 使用默认配置
        log.info("Using default config for type: {}", configType);
        return getDefaultConfig(configType);
    }
    
    /**
     * 获取默认配置
     */
    private AiServiceConfig getDefaultConfig(AiModelConfig.ConfigType configType) {
        switch (configType) {
            case SCRIPT_GENERATION:
                return AiServiceConfig.builder()
                        .apiKey(defaultChatApiKey)
                        .baseUrl(defaultChatBaseUrl)
                        .modelName(defaultChatModelName)
                        .provider("openai")
                        .configParams(Map.of("temperature", 0.7))
                        .build();
            
            case TEXT_TO_IMAGE:
                return AiServiceConfig.builder()
                        .apiKey(defaultImageApiKey)
                        .baseUrl(defaultImageBaseUrl)
                        .modelName(defaultImageModelName)
                        .provider("openai")
                        .configParams(Map.of("size", "1024x1024", "quality", "standard"))
                        .build();
            
            case TEXT_TO_SPEECH:
                return AiServiceConfig.builder()
                        .apiKey(defaultSpeechApiKey)
                        .baseUrl(defaultSpeechBaseUrl)
                        .modelName(defaultSpeechModelName)
                        .provider("openai")
                        .configParams(Map.of("voice", "alloy", "language", "zh-CN"))
                        .build();
            
            case IMAGE_TO_ANIMATION:
                return AiServiceConfig.builder()
                        .apiKey(defaultAnimationApiKey)
                        .baseUrl(defaultAnimationBaseUrl)
                        .provider("leonardo")
                        .build();
            
            default:
                throw new IllegalArgumentException("Unsupported config type: " + configType);
        }
    }
    
    /**
     * AI服务配置
     */
    @lombok.Data
    @lombok.Builder
    public static class AiServiceConfig {
        private String apiKey;
        private String baseUrl;
        private String modelName;
        private String provider;
        private Map<String, Object> configParams;
    }
}
