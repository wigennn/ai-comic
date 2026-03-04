package com.ai.comic.infrastructure.ai.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Slf4j
public class ScriptGenerationService {
    
    private final ChatLanguageModel chatModel;
    private final ObjectMapper objectMapper;
    
    public ScriptGenerationService(
            @Value("${langchain4j.open-ai.chat-model.api-key}") String apiKey,
            @Value("${langchain4j.open-ai.chat-model.base-url}") String baseUrl,
            @Value("${langchain4j.open-ai.chat-model.model-name:gpt-4}") String modelName,
            @Value("${langchain4j.open-ai.chat-model.temperature:0.7}") double temperature,
            ObjectMapper objectMapper) {
        
        this.chatModel = OpenAiChatModel.builder()
                .apiKey(apiKey)
                .baseUrl(baseUrl)
                .modelName(modelName)
                .temperature(temperature)
                .timeout(Duration.ofSeconds(60))
                .build();
        this.objectMapper = objectMapper;
    }
    
    /**
     * 根据用户输入的文字描述生成剧本
     * @param userInput 用户输入的文字描述
     * @param sceneCount 期望的场景数量
     * @return 生成的剧本场景列表
     */
    public List<GeneratedScript> generateScripts(String userInput, Integer sceneCount) {
        try {
            log.info("Generating scripts from user input: {}", userInput);
            
            String prompt = buildPrompt(userInput, sceneCount);
            String response = chatModel.generate(prompt);
            
            log.info("AI response received, parsing scripts...");
            List<GeneratedScript> scripts = parseScripts(response);
            
            log.info("Generated {} scripts successfully", scripts.size());
            return scripts;
        } catch (Exception e) {
            log.error("Failed to generate scripts", e);
            throw new RuntimeException("剧本生成失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 构建生成剧本的提示词
     */
    private String buildPrompt(String userInput, Integer sceneCount) {
        return String.format(
            "你是一个专业的漫剧编剧。请根据以下描述，生成一个包含%d个场景的漫剧剧本。\n\n" +
            "用户描述：%s\n\n" +
            "要求：\n" +
            "1. 每个场景要有清晰的场景编号（从1开始）\n" +
            "2. 每个场景包含文本内容、角色名称和情绪\n" +
            "3. 文本内容要生动有趣，适合制作成漫画动画\n" +
            "4. 场景之间要有连贯性\n" +
            "5. 使用JSON格式输出，格式如下：\n" +
            "[\n" +
            "  {\"sceneNumber\": 1, \"textContent\": \"场景文本内容\", \"characterName\": \"角色名\", \"emotion\": \"情绪\"},\n" +
            "  {\"sceneNumber\": 2, \"textContent\": \"场景文本内容\", \"characterName\": \"角色名\", \"emotion\": \"情绪\"}\n" +
            "]\n\n" +
            "请直接输出JSON数组，不要包含其他文字说明。",
            sceneCount != null ? sceneCount : 5,
            userInput
        );
    }
    
    /**
     * 解析AI返回的剧本内容
     */
    private List<GeneratedScript> parseScripts(String response) {
        List<GeneratedScript> scripts = new ArrayList<>();
        
        try {
            // 尝试提取JSON数组部分
            String jsonContent = extractJsonArray(response);
            
            // 使用Jackson解析JSON
            try {
                scripts = objectMapper.readValue(
                    jsonContent,
                    new TypeReference<List<GeneratedScript>>() {}
                );
                log.info("Successfully parsed {} scripts using Jackson", scripts.size());
            } catch (Exception e) {
                log.warn("Failed to parse JSON with Jackson, trying regex fallback", e);
                // 如果Jackson解析失败，尝试正则表达式
                scripts = parseScriptsWithRegex(jsonContent);
            }
            
            // 如果解析失败，尝试更宽松的解析
            if (scripts.isEmpty()) {
                scripts = parseScriptsFallback(response);
            }
            
        } catch (Exception e) {
            log.warn("Failed to parse scripts, trying fallback method", e);
            scripts = parseScriptsFallback(response);
        }
        
        // 确保至少有一个场景
        if (scripts.isEmpty()) {
            GeneratedScript defaultScript = new GeneratedScript();
            defaultScript.setSceneNumber(1);
            defaultScript.setTextContent(response.length() > 200 ? response.substring(0, 200) : response);
            defaultScript.setCharacterName(null);
            defaultScript.setEmotion(null);
            scripts.add(defaultScript);
        }
        
        return scripts;
    }
    
    /**
     * 使用正则表达式解析剧本（备用方法）
     */
    private List<GeneratedScript> parseScriptsWithRegex(String jsonContent) {
        List<GeneratedScript> scripts = new ArrayList<>();
        Pattern pattern = Pattern.compile(
            "\\{\\s*\"sceneNumber\"\\s*:\\s*(\\d+)\\s*,\\s*\"textContent\"\\s*:\\s*\"([^\"]+)\"\\s*,\\s*\"characterName\"\\s*:\\s*\"([^\"]*)\"\\s*,\\s*\"emotion\"\\s*:\\s*\"([^\"]*)\"\\s*\\}",
            Pattern.CASE_INSENSITIVE
        );
        
        Matcher matcher = pattern.matcher(jsonContent);
        while (matcher.find()) {
            GeneratedScript script = new GeneratedScript();
            script.setSceneNumber(Integer.parseInt(matcher.group(1)));
            script.setTextContent(matcher.group(2));
            script.setCharacterName(matcher.group(3).isEmpty() ? null : matcher.group(3));
            script.setEmotion(matcher.group(4).isEmpty() ? null : matcher.group(4));
            scripts.add(script);
        }
        return scripts;
    }
    
    /**
     * 提取JSON数组内容
     */
    private String extractJsonArray(String text) {
        int start = text.indexOf('[');
        int end = text.lastIndexOf(']');
        if (start >= 0 && end > start) {
            return text.substring(start, end + 1);
        }
        return text;
    }
    
    /**
     * 备用解析方法：按行解析场景
     */
    private List<GeneratedScript> parseScriptsFallback(String response) {
        List<GeneratedScript> scripts = new ArrayList<>();
        String[] lines = response.split("\n");
        int sceneNumber = 1;
        
        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty() || line.startsWith("#") || line.startsWith("//")) {
                continue;
            }
            
            // 尝试提取场景信息
            if (line.contains("场景") || line.contains("Scene") || line.length() > 10) {
                GeneratedScript script = new GeneratedScript();
                script.setSceneNumber(sceneNumber++);
                
                // 提取文本内容
                String textContent = line
                    .replaceAll("场景\\d+[:：]?", "")
                    .replaceAll("Scene\\s*\\d+[:：]?", "")
                    .trim();
                
                if (textContent.length() > 5) {
                    script.setTextContent(textContent);
                    scripts.add(script);
                }
            }
        }
        
        return scripts;
    }
    
    /**
     * 生成的剧本场景
     */
    public static class GeneratedScript {
        private Integer sceneNumber;
        private String textContent;
        private String characterName;
        private String emotion;
        
        public Integer getSceneNumber() {
            return sceneNumber;
        }
        
        public void setSceneNumber(Integer sceneNumber) {
            this.sceneNumber = sceneNumber;
        }
        
        public String getTextContent() {
            return textContent;
        }
        
        public void setTextContent(String textContent) {
            this.textContent = textContent;
        }
        
        public String getCharacterName() {
            return characterName;
        }
        
        public void setCharacterName(String characterName) {
            this.characterName = characterName;
        }
        
        public String getEmotion() {
            return emotion;
        }
        
        public void setEmotion(String emotion) {
            this.emotion = emotion;
        }
    }
}
