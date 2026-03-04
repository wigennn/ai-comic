package com.ai.comic.interfaces.dto;

import lombok.Data;

import java.util.Map;

@Data
public class UpdateAiModelConfigRequest {
    private String provider;
    
    private String apiKey;
    
    private String baseUrl;
    
    private String modelName;
    
    private Map<String, Object> configParams;
    
    private Boolean enabled;
    
    private Boolean isDefault;
}
