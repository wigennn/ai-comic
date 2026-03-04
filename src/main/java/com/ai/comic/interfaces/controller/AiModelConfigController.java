package com.ai.comic.interfaces.controller;

import com.ai.comic.application.service.AiModelConfigService;
import com.ai.comic.domain.model.AiModelConfig;
import com.ai.comic.interfaces.annotation.RequireAuth;
import com.ai.comic.interfaces.dto.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/ai-configs")
@RequiredArgsConstructor
@Tag(name = "AI模型配置管理", description = "用户级别的AI模型配置管理API")
public class AiModelConfigController {
    
    private final AiModelConfigService configService;
    private final ObjectMapper objectMapper;
    
    @GetMapping("/user/{userId}")
    @RequireAuth
    @Operation(summary = "获取用户的所有配置")
    public ResponseEntity<List<AiModelConfigDTO>> getUserConfigs(
            HttpServletRequest request,
            @PathVariable Long userId) {
        // 权限检查：只能查看自己的配置
        Long currentUserId = (Long) request.getAttribute("userId");
        if (!currentUserId.equals(userId)) {
            return ResponseEntity.status(403).build();
        }
        
        List<AiModelConfig> configs = configService.getUserConfigs(userId);
        List<AiModelConfigDTO> dtos = configs.stream()
                .map(AiModelConfigDTO::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }
    
    @GetMapping("/user/{userId}/type/{configType}")
    @RequireAuth
    @Operation(summary = "获取用户指定类型的配置")
    public ResponseEntity<List<AiModelConfigDTO>> getConfigsByType(
            HttpServletRequest request,
            @PathVariable Long userId,
            @PathVariable String configType) {
        // 权限检查：只能查看自己的配置
        Long currentUserId = (Long) request.getAttribute("userId");
        if (!currentUserId.equals(userId)) {
            return ResponseEntity.status(403).build();
        }
        
        AiModelConfig.ConfigType type = AiModelConfig.ConfigType.valueOf(configType.toUpperCase());
        List<AiModelConfig> configs = configService.getConfigsByType(userId, type);
        List<AiModelConfigDTO> dtos = configs.stream()
                .map(AiModelConfigDTO::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }
    
    @GetMapping("/user/{userId}/type/{configType}/default")
    @RequireAuth
    @Operation(summary = "获取用户指定类型的默认配置")
    public ResponseEntity<AiModelConfigDTO> getDefaultConfig(
            HttpServletRequest request,
            @PathVariable Long userId,
            @PathVariable String configType) {
        // 权限检查：只能查看自己的配置
        Long currentUserId = (Long) request.getAttribute("userId");
        if (!currentUserId.equals(userId)) {
            return ResponseEntity.status(403).build();
        }
        
        AiModelConfig.ConfigType type = AiModelConfig.ConfigType.valueOf(configType.toUpperCase());
        return configService.getDefaultConfig(userId, type)
                .map(AiModelConfigDTO::fromEntity)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping("/user/{userId}")
    @RequireAuth
    @Operation(summary = "创建配置")
    public ResponseEntity<AiModelConfigDTO> createConfig(
            HttpServletRequest request,
            @PathVariable Long userId,
            @Valid @RequestBody CreateAiModelConfigRequest createRequest) throws Exception {
        // 权限检查：只能创建自己的配置
        Long currentUserId = (Long) request.getAttribute("userId");
        if (!currentUserId.equals(userId)) {
            return ResponseEntity.status(403).build();
        }
        AiModelConfig config = AiModelConfig.builder()
                .userId(userId)
                .configType(createRequest.getConfigType())
                .provider(createRequest.getProvider())
                .apiKey(createRequest.getApiKey())
                .baseUrl(createRequest.getBaseUrl())
                .modelName(createRequest.getModelName())
                .configParams(createRequest.getConfigParams() != null ? 
                        objectMapper.writeValueAsString(createRequest.getConfigParams()) : null)
                .enabled(createRequest.getEnabled() != null ? createRequest.getEnabled() : true)
                .isDefault(createRequest.getIsDefault() != null ? createRequest.getIsDefault() : false)
                .build();
        
        AiModelConfig savedConfig = configService.createConfig(config);
        return ResponseEntity.ok(AiModelConfigDTO.fromEntity(savedConfig));
    }
    
    @PutMapping("/{configId}")
    @RequireAuth
    @Operation(summary = "更新配置")
    public ResponseEntity<AiModelConfigDTO> updateConfig(
            HttpServletRequest request,
            @PathVariable Long configId,
            @Valid @RequestBody UpdateAiModelConfigRequest updateRequest) throws Exception {
        // 权限检查：只能更新自己的配置
        Long currentUserId = (Long) request.getAttribute("userId");
        AiModelConfig existingConfig = configService.getConfigById(configId);
        if (!existingConfig.getUserId().equals(currentUserId)) {
            return ResponseEntity.status(403).build();
        }
        
        AiModelConfig updatedConfig = AiModelConfig.builder()
                .provider(updateRequest.getProvider())
                .apiKey(updateRequest.getApiKey())
                .baseUrl(updateRequest.getBaseUrl())
                .modelName(updateRequest.getModelName())
                .configParams(updateRequest.getConfigParams() != null ? 
                        objectMapper.writeValueAsString(updateRequest.getConfigParams()) : null)
                .enabled(updateRequest.getEnabled())
                .isDefault(updateRequest.getIsDefault())
                .build();
        
        AiModelConfig config = configService.updateConfig(configId, updatedConfig);
        return ResponseEntity.ok(AiModelConfigDTO.fromEntity(config));
    }
    
    @DeleteMapping("/{configId}")
    @RequireAuth
    @Operation(summary = "删除配置")
    public ResponseEntity<Void> deleteConfig(
            HttpServletRequest request,
            @PathVariable Long configId) {
        // 权限检查：只能删除自己的配置
        Long currentUserId = (Long) request.getAttribute("userId");
        AiModelConfig existingConfig = configService.getConfigById(configId);
        if (!existingConfig.getUserId().equals(currentUserId)) {
            return ResponseEntity.status(403).build();
        }
        
        configService.deleteConfig(configId);
        return ResponseEntity.noContent().build();
    }
    
    @PutMapping("/{configId}/set-default")
    @RequireAuth
    @Operation(summary = "设置为默认配置")
    public ResponseEntity<AiModelConfigDTO> setAsDefault(
            HttpServletRequest request,
            @PathVariable Long configId) {
        // 权限检查：只能设置自己的配置
        Long currentUserId = (Long) request.getAttribute("userId");
        AiModelConfig existingConfig = configService.getConfigById(configId);
        if (!existingConfig.getUserId().equals(currentUserId)) {
            return ResponseEntity.status(403).build();
        }
        
        AiModelConfig config = configService.setAsDefault(configId);
        return ResponseEntity.ok(AiModelConfigDTO.fromEntity(config));
    }
}
