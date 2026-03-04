package com.ai.comic.infrastructure.ai.service;

import dev.langchain4j.model.image.ImageModel;
import dev.langchain4j.model.openai.OpenAiImageModel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.time.Duration;

@Service
@Slf4j
public class TextToImageService {
    
    private final ImageModel imageModel;
    
    public TextToImageService(
            @Value("${langchain4j.open-ai.image-model.api-key}") String apiKey,
            @Value("${langchain4j.open-ai.image-model.base-url}") String baseUrl,
            @Value("${langchain4j.open-ai.image-model.model-name:dall-e-3}") String modelName,
            @Value("${langchain4j.open-ai.image-model.size:1024x1024}") String size) {
        
        this.imageModel = OpenAiImageModel.builder()
                .apiKey(apiKey)
                .baseUrl(baseUrl)
                .modelName(modelName)
                .size(size)
                .timeout(Duration.ofSeconds(120))
                .build();
    }
    
    /**
     * 根据提示词生成图片
     * @param prompt 图片生成提示词
     * @return 图片URL
     */
    public String generateImage(String prompt) {
        try {
            log.info("Generating image with prompt: {}", prompt);
            
            // 增强提示词，添加漫画风格
            String enhancedPrompt = enhancePromptForComic(prompt);
            
            var response = imageModel.generate(enhancedPrompt);
            URI imageUri = response.content().url();
            
            log.info("Image generated successfully: {}", imageUri);
            return imageUri.toString();
        } catch (Exception e) {
            log.error("Failed to generate image", e);
            throw new RuntimeException("图片生成失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 增强提示词，添加漫画风格描述
     */
    private String enhancePromptForComic(String originalPrompt) {
        return String.format(
            "A comic book style illustration, %s, high quality, detailed, vibrant colors, manga style, professional artwork",
            originalPrompt
        );
    }
}
