package com.ai.comic.infrastructure.ai.service;

import dev.langchain4j.model.openai.OpenAiStreamingChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;

@Service
@Slf4j
public class TextToSpeechService {
    
    private final String apiKey;
    private final String baseUrl;
    private final String model;
    private final String voice;
    private final HttpClient httpClient;
    
    public TextToSpeechService(
            @Value("${langchain4j.open-ai.speech-model.api-key}") String apiKey,
            @Value("${langchain4j.open-ai.speech-model.base-url}") String baseUrl,
            @Value("${langchain4j.open-ai.speech-model.model-name:tts-1}") String model,
            @Value("${langchain4j.open-ai.speech-model.voice:alloy}") String voice) {
        this.apiKey = apiKey;
        this.baseUrl = baseUrl;
        this.model = model;
        this.voice = voice;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(30))
                .build();
    }
    
    /**
     * 将文本转换为语音
     * @param text 要转换的文本
     * @param outputPath 输出文件路径
     * @return 音频文件路径
     */
    public String generateSpeech(String text, String outputPath) {
        try {
            log.info("Generating speech for text: {}", text);
            
            String requestBody = String.format(
                "{\"model\":\"%s\",\"input\":\"%s\",\"voice\":\"%s\"}",
                model, escapeJson(text), voice
            );
            
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/audio/speech"))
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .timeout(Duration.ofSeconds(60))
                    .build();
            
            HttpResponse<InputStream> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofInputStream()
            );
            
            if (response.statusCode() == 200) {
                // 保存音频文件
                Path path = Paths.get(outputPath);
                Files.createDirectories(path.getParent());
                
                try (InputStream inputStream = response.body();
                     FileOutputStream outputStream = new FileOutputStream(outputPath)) {
                    inputStream.transferTo(outputStream);
                }
                
                log.info("Speech generated successfully: {}", outputPath);
                return outputPath;
            } else {
                throw new RuntimeException("TTS请求失败，状态码: " + response.statusCode());
            }
        } catch (Exception e) {
            log.error("Failed to generate speech", e);
            throw new RuntimeException("语音生成失败: " + e.getMessage(), e);
        }
    }
    
    private String escapeJson(String text) {
        return text.replace("\"", "\\\"")
                   .replace("\n", "\\n")
                   .replace("\r", "\\r")
                   .replace("\t", "\\t");
    }
}
