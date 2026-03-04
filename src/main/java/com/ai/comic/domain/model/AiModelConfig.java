package com.ai.comic.domain.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "ai_model_configs", 
       uniqueConstraints = @UniqueConstraint(
           name = "uk_user_type_default",
           columnNames = {"user_id", "config_type", "is_default"}
       ))
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiModelConfig {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "config_type", nullable = false)
    private ConfigType configType;
    
    @Column(nullable = false, length = 50)
    @Builder.Default
    private String provider = "openai";
    
    @Column(name = "api_key", length = 500)
    private String apiKey;
    
    @Column(name = "base_url", length = 500)
    private String baseUrl;
    
    @Column(name = "model_name", length = 100)
    private String modelName;
    
    @Column(name = "config_params", columnDefinition = "JSON")
    private String configParams; // JSON格式的配置参数
    
    @Column(nullable = false)
    @Builder.Default
    private Boolean enabled = true;
    
    @Column(name = "is_default", nullable = false)
    @Builder.Default
    private Boolean isDefault = false;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
    
    @Column(name = "updated_at", nullable = false)
    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();
    
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
    
    public enum ConfigType {
        TEXT_TO_IMAGE("text_to_image", "文生图"),
        IMAGE_TO_ANIMATION("image_to_animation", "图变动画"),
        TEXT_TO_SPEECH("text_to_speech", "文本转语音"),
        SCRIPT_GENERATION("script_generation", "剧本生成");
        
        private final String code;
        private final String description;
        
        ConfigType(String code, String description) {
            this.code = code;
            this.description = description;
        }
        
        public String getCode() {
            return code;
        }
        
        public String getDescription() {
            return description;
        }
    }
}
