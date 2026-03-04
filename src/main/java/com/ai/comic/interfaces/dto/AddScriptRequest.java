package com.ai.comic.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AddScriptRequest {
    @NotNull(message = "场景编号不能为空")
    private Integer sceneNumber;
    
    @NotBlank(message = "文本内容不能为空")
    private String textContent;
    
    private String characterName;
    
    private String emotion;
}
