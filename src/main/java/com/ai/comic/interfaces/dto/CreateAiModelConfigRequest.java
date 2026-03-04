package com.ai.comic.interfaces.dto;

import com.ai.comic.domain.model.AiModelConfig;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Map;

@Data
public class CreateAiModelConfigRequest {
    @NotNull(message = "配置类型不能为空")
    private AiModelConfig.ConfigType configType;
    
    @NotBlank(message = "提供商不能为空")
    private String provider;
    
    private String apiKey;
    
    private String baseUrl;
    
    private String modelName;
    
    private Map<String, Object> configParams;
    
    private Boolean enabled = true;
    
    private Boolean isDefault = false;
}
