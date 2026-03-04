package com.ai.comic.interfaces.controller;

import com.ai.comic.application.service.ProjectApplicationService;
import com.ai.comic.domain.model.Project;
import com.ai.comic.domain.model.Script;
import com.ai.comic.interfaces.annotation.RequireAuth;
import com.ai.comic.interfaces.dto.*;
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
@RequestMapping("/projects")
@RequiredArgsConstructor
@Tag(name = "项目管理", description = "项目相关API")
public class ProjectController {
    
    private final ProjectApplicationService projectApplicationService;
    
    @PostMapping
    @RequireAuth
    @Operation(summary = "创建项目")
    public ResponseEntity<ProjectDTO> createProject(
            HttpServletRequest request,
            @Valid @RequestBody CreateProjectRequest createRequest) {
        Long userId = (Long) request.getAttribute("userId");
        Project project = projectApplicationService.createProject(
                userId, createRequest.getTitle(), createRequest.getDescription());
        return ResponseEntity.ok(ProjectDTO.fromEntity(project));
    }
    
    @GetMapping("/user/{userId}")
    @RequireAuth
    @Operation(summary = "获取用户项目列表")
    public ResponseEntity<List<ProjectDTO>> getUserProjects(
            HttpServletRequest request,
            @PathVariable Long userId) {
        // 权限检查：只能查看自己的项目
        Long currentUserId = (Long) request.getAttribute("userId");
        if (!currentUserId.equals(userId)) {
            return ResponseEntity.status(403).build();
        }
        
        List<Project> projects = projectApplicationService.getUserProjects(userId);
        List<ProjectDTO> dtos = projects.stream()
                .map(ProjectDTO::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }
    
    @GetMapping("/{projectId}")
    @RequireAuth
    @Operation(summary = "获取项目详情")
    public ResponseEntity<ProjectDTO> getProject(
            HttpServletRequest request,
            @PathVariable Long projectId) {
        Long userId = (Long) request.getAttribute("userId");
        Project project = projectApplicationService.getProject(projectId);
        
        // 权限检查：只能查看自己的项目
        if (!project.getUserId().equals(userId)) {
            return ResponseEntity.status(403).build();
        }
        
        return ResponseEntity.ok(ProjectDTO.fromEntity(project));
    }
    
    @PostMapping("/{projectId}/scripts")
    @RequireAuth
    @Operation(summary = "添加剧本")
    public ResponseEntity<ScriptDTO> addScript(
            HttpServletRequest request,
            @PathVariable Long projectId,
            @Valid @RequestBody AddScriptRequest addRequest) {
        Long userId = (Long) request.getAttribute("userId");
        
        // 权限检查：只能操作自己的项目
        Project project = projectApplicationService.getProject(projectId);
        if (!project.getUserId().equals(userId)) {
            return ResponseEntity.status(403).build();
        }
        
        Script script = projectApplicationService.addScript(
                projectId,
                addRequest.getSceneNumber(),
                addRequest.getTextContent(),
                addRequest.getCharacterName(),
                addRequest.getEmotion()
        );
        return ResponseEntity.ok(ScriptDTO.fromEntity(script));
    }
    
    @GetMapping("/{projectId}/scripts")
    @RequireAuth
    @Operation(summary = "获取项目剧本列表")
    public ResponseEntity<List<ScriptDTO>> getProjectScripts(
            HttpServletRequest request,
            @PathVariable Long projectId) {
        Long userId = (Long) request.getAttribute("userId");
        
        // 权限检查：只能查看自己的项目
        Project project = projectApplicationService.getProject(projectId);
        if (!project.getUserId().equals(userId)) {
            return ResponseEntity.status(403).build();
        }
        
        List<Script> scripts = projectApplicationService.getProjectScripts(projectId);
        List<ScriptDTO> dtos = scripts.stream()
                .map(ScriptDTO::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }
    
    @PostMapping("/{projectId}/generate-scripts")
    @RequireAuth
    @Operation(summary = "AI生成剧本")
    public ResponseEntity<List<ScriptDTO>> generateScripts(
            HttpServletRequest request,
            @PathVariable Long projectId,
            @Valid @RequestBody GenerateScriptRequest generateRequest) {
        Long userId = (Long) request.getAttribute("userId");
        
        // 权限检查：只能操作自己的项目
        Project project = projectApplicationService.getProject(projectId);
        if (!project.getUserId().equals(userId)) {
            return ResponseEntity.status(403).build();
        }
        
        List<Script> scripts = projectApplicationService.generateScriptsWithAI(
                projectId, generateRequest.getUserInput(), generateRequest.getSceneCount());
        List<ScriptDTO> dtos = scripts.stream()
                .map(ScriptDTO::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }
    
    @PostMapping("/{projectId}/generate")
    @RequireAuth
    @Operation(summary = "开始生成视频")
    public ResponseEntity<String> startVideoGeneration(
            HttpServletRequest request,
            @PathVariable Long projectId) {
        Long userId = (Long) request.getAttribute("userId");
        
        // 权限检查：只能操作自己的项目
        Project project = projectApplicationService.getProject(projectId);
        if (!project.getUserId().equals(userId)) {
            return ResponseEntity.status(403).build();
        }
        
        projectApplicationService.startVideoGeneration(projectId);
        return ResponseEntity.ok("视频生成任务已启动");
    }
    
    @DeleteMapping("/{projectId}")
    @RequireAuth
    @Operation(summary = "删除项目")
    public ResponseEntity<Void> deleteProject(
            HttpServletRequest request,
            @PathVariable Long projectId) {
        Long userId = (Long) request.getAttribute("userId");
        
        // 权限检查：只能删除自己的项目
        Project project = projectApplicationService.getProject(projectId);
        if (!project.getUserId().equals(userId)) {
            return ResponseEntity.status(403).build();
        }
        
        projectApplicationService.deleteProject(projectId);
        return ResponseEntity.noContent().build();
    }
}
