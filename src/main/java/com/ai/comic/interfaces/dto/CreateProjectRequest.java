package com.ai.comic.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateProjectRequest {
    @NotBlank(message = "项目标题不能为空")
    private String title;
    
    private String description;
}
