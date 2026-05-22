package com.marketing.api.dto.ai;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AIConfigRequestDTO {
    @NotBlank(message = "用户需求不能为空")
    private String userInput;

    private String currentTemplateId;
}
