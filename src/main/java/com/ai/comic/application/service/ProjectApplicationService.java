package com.ai.comic.application.service;

import com.ai.comic.domain.model.*;
import com.ai.comic.infrastructure.ai.service.ScriptGenerationService;
import com.ai.comic.infrastructure.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProjectApplicationService {
    
    private final ProjectRepository projectRepository;
    private final ScriptRepository scriptRepository;
    private final VideoGenerationService videoGenerationService;
    private final ScriptGenerationService scriptGenerationService;
    
    /**
     * 创建项目
     */
    @Transactional
    public Project createProject(Long userId, String title, String description) {
        Project project = Project.builder()
                .userId(userId)
                .title(title)
                .description(description)
                .status(Project.ProjectStatus.DRAFT)
                .build();
        
        return projectRepository.save(project);
    }
    
    /**
     * 获取用户的所有项目
     */
    public List<Project> getUserProjects(Long userId) {
        return projectRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }
    
    /**
     * 获取项目详情
     */
    public Project getProject(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("项目不存在: " + projectId));
    }
    
    /**
     * 添加剧本
     */
    @Transactional
    public Script addScript(Long projectId, Integer sceneNumber, String textContent, 
                           String characterName, String emotion) {
        Project project = getProject(projectId);
        
        Script script = Script.builder()
                .project(project)
                .sceneNumber(sceneNumber)
                .textContent(textContent)
                .characterName(characterName)
                .emotion(emotion)
                .build();
        
        project.addScript(script);
        return scriptRepository.save(script);
    }
    
    /**
     * 获取项目的所有剧本
     */
    public List<Script> getProjectScripts(Long projectId) {
        return scriptRepository.findByProjectIdOrderBySceneNumberAsc(projectId);
    }
    
    /**
     * 开始生成视频
     */
    @Transactional
    public void startVideoGeneration(Long projectId) {
        Project project = getProject(projectId);
        
        if (project.getStatus() == Project.ProjectStatus.PROCESSING) {
            throw new RuntimeException("项目正在处理中，请稍候");
        }
        
        project.markAsProcessing();
        projectRepository.save(project);
        
        // 异步生成视频
        videoGenerationService.generateVideoAsync(projectId);
    }
    
    /**
     * AI生成剧本
     */
    @Transactional
    public List<Script> generateScriptsWithAI(Long projectId, String userInput, Integer sceneCount) {
        Project project = getProject(projectId);
        
        // 调用AI服务生成剧本
        List<ScriptGenerationService.GeneratedScript> generatedScripts = 
                scriptGenerationService.generateScripts(userInput, sceneCount);
        
        // 将生成的剧本保存到数据库
        List<Script> scripts = new ArrayList<>();
        for (ScriptGenerationService.GeneratedScript generated : generatedScripts) {
            Script script = Script.builder()
                    .project(project)
                    .sceneNumber(generated.getSceneNumber())
                    .textContent(generated.getTextContent())
                    .characterName(generated.getCharacterName())
                    .emotion(generated.getEmotion())
                    .build();
            
            project.addScript(script);
            script = scriptRepository.save(script);
            scripts.add(script);
        }
        
        return scripts;
    }
    
    /**
     * 删除项目
     */
    @Transactional
    public void deleteProject(Long projectId) {
        projectRepository.deleteById(projectId);
    }
}
