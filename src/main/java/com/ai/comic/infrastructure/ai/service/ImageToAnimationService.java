package com.ai.comic.infrastructure.ai.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class ImageToAnimationService {
    
    private final OkHttpClient httpClient;
    private final String apiKey;
    private final String baseUrl;
    private final ObjectMapper objectMapper;
    
    public ImageToAnimationService(
            @Value("${ai.services.image-to-animation.api-key}") String apiKey,
            @Value("${ai.services.image-to-animation.base-url}") String baseUrl) {
        this.apiKey = apiKey;
        this.baseUrl = baseUrl;
        this.objectMapper = new ObjectMapper();
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(300, TimeUnit.SECONDS)
                .writeTimeout(300, TimeUnit.SECONDS)
                .build();
    }
    
    /**
     * 将图片转换为动画
     * @param imageUrl 图片URL
     * @return 动画URL
     */
    public String generateAnimation(String imageUrl) {
        try {
            log.info("Generating animation from image: {}", imageUrl);
            
            // 创建动画生成请求
            String generationId = createAnimationGeneration(imageUrl);
            
            // 轮询等待生成完成
            String animationUrl = pollForCompletion(generationId);
            
            log.info("Animation generated successfully: {}", animationUrl);
            return animationUrl;
        } catch (Exception e) {
            log.error("Failed to generate animation", e);
            throw new RuntimeException("动画生成失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 创建动画生成任务
     */
    private String createAnimationGeneration(String imageUrl) throws IOException {
        String url = baseUrl + "/generations";
        
        String jsonBody = String.format(
            "{\"imageUrl\":\"%s\",\"motionStrength\":5,\"duration\":3}",
            imageUrl
        );
        
        RequestBody body = RequestBody.create(
            jsonBody,
            MediaType.get("application/json; charset=utf-8")
        );
        
        Request request = new Request.Builder()
                .url(url)
                .header("Authorization", "Bearer " + apiKey)
                .post(body)
                .build();
        
        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Unexpected code " + response);
            }
            
            JsonNode jsonNode = objectMapper.readTree(response.body().string());
            return jsonNode.get("generationId").asText();
        }
    }
    
    /**
     * 轮询等待动画生成完成
     */
    private String pollForCompletion(String generationId) throws IOException, InterruptedException {
        String url = baseUrl + "/generations/" + generationId;
        
        int maxAttempts = 60; // 最多等待5分钟
        int attempt = 0;
        
        while (attempt < maxAttempts) {
            Request request = new Request.Builder()
                    .url(url)
                    .header("Authorization", "Bearer " + apiKey)
                    .get()
                    .build();
            
            try (Response response = httpClient.newCall(request).execute()) {
                if (response.isSuccessful()) {
                    JsonNode jsonNode = objectMapper.readTree(response.body().string());
                    String status = jsonNode.get("status").asText();
                    
                    if ("COMPLETE".equals(status)) {
                        return jsonNode.get("url").asText();
                    } else if ("FAILED".equals(status)) {
                        throw new RuntimeException("动画生成失败");
                    }
                }
            }
            
            Thread.sleep(5000); // 等待5秒后重试
            attempt++;
        }
        
        throw new RuntimeException("动画生成超时");
    }
}
