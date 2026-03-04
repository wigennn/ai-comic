package com.ai.comic.infrastructure.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "jwt")
@Data
public class JwtConfig {
    
    private String secret = "your-secret-key-change-in-production-use-long-random-string";
    private Long expiration = 86400000L; // 24小时，单位：毫秒
}
