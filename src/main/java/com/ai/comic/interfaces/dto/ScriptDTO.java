package com.ai.comic.interfaces.dto;

import com.ai.comic.domain.model.Script;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScriptDTO {
    private Long id;
    private Long projectId;
    private Integer sceneNumber;
    private String textContent;
    private String characterName;
    private String emotion;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public static ScriptDTO fromEntity(Script script) {
        return ScriptDTO.builder()
                .id(script.getId())
                .projectId(script.getProject().getId())
                .sceneNumber(script.getSceneNumber())
                .textContent(script.getTextContent())
                .characterName(script.getCharacterName())
                .emotion(script.getEmotion())
                .createdAt(script.getCreatedAt())
                .updatedAt(script.getUpdatedAt())
                .build();
    }
}
