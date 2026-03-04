package com.ai.comic.interfaces.dto;

import com.ai.comic.domain.model.AiModelConfig;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiModelConfigDTO {
    private Long id;
    private Long userId;
    private String configType;
    private String provider;
    private String apiKey; // 注意：实际返回时应该隐藏部分内容
    private String baseUrl;
    private String modelName;
    private Map<String, Object> configParams;
    private Boolean enabled;
    private Boolean isDefault;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public static AiModelConfigDTO fromEntity(AiModelConfig config) {
        AiModelConfigDTO dto = AiModelConfigDTO.builder()
                .id(config.getId())
                .userId(config.getUserId())
                .configType(config.getConfigType().getCode())
                .provider(config.getProvider())
                .baseUrl(config.getBaseUrl())
                .modelName(config.getModelName())
                .enabled(config.getEnabled())
                .isDefault(config.getIsDefault())
                .createdAt(config.getCreatedAt())
                .updatedAt(config.getUpdatedAt())
                .build();
        
        // 隐藏API密钥的部分内容（只显示前后几位）
        if (config.getApiKey() != null && config.getApiKey().length() > 8) {
            String masked = config.getApiKey().substring(0, 4) + "****" + 
                          config.getApiKey().substring(config.getApiKey().length() - 4);
            dto.setApiKey(masked);
        } else {
            dto.setApiKey(config.getApiKey());
        }
        
        // 解析configParams JSON
        if (config.getConfigParams() != null) {
            try {
                com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                dto.setConfigParams(mapper.readValue(config.getConfigParams(), Map.class));
            } catch (Exception e) {
                // 忽略解析错误
            }
        }
        
        return dto;
    }
}
