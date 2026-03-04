package com.ai.comic.application.service;

import com.ai.comic.domain.model.*;
import com.ai.comic.infrastructure.ai.service.*;
import com.ai.comic.infrastructure.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class VideoGenerationService {
    
    private final ProjectRepository projectRepository;
    private final ScriptRepository scriptRepository;
    private final ImageRepository imageRepository;
    private final AnimationRepository animationRepository;
    private final VoiceOverRepository voiceOverRepository;
    private final VideoRepository videoRepository;
    private final TaskRepository taskRepository;
    
    private final TextToImageService textToImageService;
    private final ImageToAnimationService imageToAnimationService;
    private final TextToSpeechService textToSpeechService;
    private final VideoCompositionService videoCompositionService;
    
    /**
     * 异步生成视频
     */
    @Async
    @Transactional
    public void generateVideoAsync(Long projectId) {
        try {
            Project project = projectRepository.findById(projectId)
                    .orElseThrow(() -> new RuntimeException("项目不存在: " + projectId));
            
            log.info("开始生成视频，项目ID: {}", projectId);
            
            // 1. 文生图
            List<Image> images = generateImages(project);
            
            // 2. 图变动画
            List<Animation> animations = generateAnimations(project, images);
            
            // 3. 文本转语音
            List<VoiceOver> voiceOvers = generateVoiceOvers(project);
            
            // 4. 视频合成
            Video video = composeVideo(project, animations, voiceOvers);
            
            project.setVideoUrl(video.getVideoUrl());
            project.markAsCompleted();
            projectRepository.save(project);
            
            log.info("视频生成完成，项目ID: {}", projectId);
        } catch (Exception e) {
            log.error("视频生成失败，项目ID: " + projectId, e);
            Project project = projectRepository.findById(projectId).orElse(null);
            if (project != null) {
                project.markAsFailed();
                projectRepository.save(project);
            }
        }
    }
    
    /**
     * 生成图片
     */
    private List<Image> generateImages(Project project) {
        List<Script> scripts = scriptRepository.findByProjectIdOrderBySceneNumberAsc(project.getId());
        List<Image> images = new ArrayList<>();
        
        for (Script script : scripts) {
            try {
                log.info("生成图片，场景: {}", script.getSceneNumber());
                
                Image image = Image.builder()
                        .project(project)
                        .script(script)
                        .sceneNumber(script.getSceneNumber())
                        .prompt(buildImagePrompt(script))
                        .status(Image.ProcessingStatus.PROCESSING)
                        .build();
                
                image.markAsProcessing();
                image = imageRepository.save(image);
                
                // 调用AI服务生成图片
                String imageUrl = textToImageService.generateImage(image.getPrompt());
                image.setImageUrl(imageUrl);
                image.setModelName("dall-e-3");
                image.markAsCompleted();
                image = imageRepository.save(image);
                
                images.add(image);
            } catch (Exception e) {
                log.error("图片生成失败，场景: " + script.getSceneNumber(), e);
                // 继续处理下一个场景
            }
        }
        
        return images;
    }
    
    /**
     * 生成动画
     */
    private List<Animation> generateAnimations(Project project, List<Image> images) {
        List<Animation> animations = new ArrayList<>();
        
        for (Image image : images) {
            try {
                log.info("生成动画，图片ID: {}", image.getId());
                
                Animation animation = Animation.builder()
                        .project(project)
                        .image(image)
                        .status(Animation.ProcessingStatus.PROCESSING)
                        .fps(24)
                        .build();
                
                animation.markAsProcessing();
                animation = animationRepository.save(animation);
                
                // 调用AI服务生成动画
                String animationUrl = imageToAnimationService.generateAnimation(image.getImageUrl());
                animation.setAnimationUrl(animationUrl);
                animation.setModelName("leonardo");
                animation.setDurationSeconds(BigDecimal.valueOf(3.0));
                animation.markAsCompleted();
                animation = animationRepository.save(animation);
                
                animations.add(animation);
            } catch (Exception e) {
                log.error("动画生成失败，图片ID: " + image.getId(), e);
                // 继续处理下一个
            }
        }
        
        return animations;
    }
    
    /**
     * 生成配音
     */
    private List<VoiceOver> generateVoiceOvers(Project project) {
        List<Script> scripts = scriptRepository.findByProjectIdOrderBySceneNumberAsc(project.getId());
        List<VoiceOver> voiceOvers = new ArrayList<>();
        
        for (Script script : scripts) {
            try {
                log.info("生成配音，场景: {}", script.getSceneNumber());
                
                VoiceOver voiceOver = VoiceOver.builder()
                        .project(project)
                        .script(script)
                        .textContent(script.getTextContent())
                        .voiceType("alloy")
                        .language("zh-CN")
                        .status(VoiceOver.ProcessingStatus.PROCESSING)
                        .build();
                
                voiceOver.markAsProcessing();
                voiceOver = voiceOverRepository.save(voiceOver);
                
                // 生成音频文件路径
                String audioPath = Paths.get("uploads", "audio", 
                        project.getId() + "_" + script.getSceneNumber() + ".mp3").toString();
                
                // 调用AI服务生成语音
                String generatedPath = textToSpeechService.generateSpeech(
                        script.getTextContent(), audioPath);
                voiceOver.setAudioUrl(generatedPath);
                voiceOver.setModelName("tts-1");
                voiceOver.markAsCompleted();
                voiceOver = voiceOverRepository.save(voiceOver);
                
                voiceOvers.add(voiceOver);
            } catch (Exception e) {
                log.error("配音生成失败，场景: " + script.getSceneNumber(), e);
                // 继续处理下一个
            }
        }
        
        return voiceOvers;
    }
    
    /**
     * 合成视频
     */
    private Video composeVideo(Project project, List<Animation> animations, 
                               List<VoiceOver> voiceOvers) {
        try {
            log.info("合成视频，项目ID: {}", project.getId());
            
            Video video = Video.builder()
                    .project(project)
                    .status(Video.ProcessingStatus.PROCESSING)
                    .format("mp4")
                    .build();
            
            video.markAsProcessing();
            video = videoRepository.save(video);
            
            // 准备文件路径
            List<String> animationPaths = animations.stream()
                    .map(Animation::getAnimationUrl)
                    .collect(Collectors.toList());
            
            List<String> audioPaths = voiceOvers.stream()
                    .map(VoiceOver::getAudioUrl)
                    .collect(Collectors.toList());
            
            // 生成输出视频路径
            String outputPath = Paths.get("uploads", "videos", 
                    project.getId() + "_final.mp4").toString();
            
            // 调用视频合成服务
            String finalVideoPath = videoCompositionService.composeVideo(
                    animationPaths, audioPaths, outputPath);
            
            video.setVideoUrl(finalVideoPath);
            video.setStatus(Video.ProcessingStatus.COMPLETED);
            video.markAsCompleted();
            video = videoRepository.save(video);
            
            return video;
        } catch (Exception e) {
            log.error("视频合成失败", e);
            throw new RuntimeException("视频合成失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 构建图片生成提示词
     */
    private String buildImagePrompt(Script script) {
        StringBuilder prompt = new StringBuilder();
        
        if (script.getCharacterName() != null) {
            prompt.append(script.getCharacterName()).append(", ");
        }
        
        prompt.append(script.getTextContent());
        
        if (script.getEmotion() != null) {
            prompt.append(", emotion: ").append(script.getEmotion());
        }
        
        return prompt.toString();
    }
}
