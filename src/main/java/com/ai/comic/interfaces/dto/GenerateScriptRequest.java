package com.ai.comic.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class GenerateScriptRequest {
    @NotBlank(message = "输入内容不能为空")
    private String userInput;
    
    @Min(value = 1, message = "场景数量至少为1")
    private Integer sceneCount = 5; // 默认5个场景
}
