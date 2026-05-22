package com.marketing.trigger.controller;

import com.marketing.api.dto.ai.AIConfigRequestDTO;
import com.marketing.api.dto.ai.AIConfigResponseDTO;
import com.marketing.application.service.AIConfigAppService;
import com.marketing.common.result.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AIConfigController {
    private final AIConfigAppService aiConfigAppService;

    @PostMapping("/generate-config")
    public Result<AIConfigResponseDTO> generateConfig(@Valid @RequestBody AIConfigRequestDTO request) {
        AIConfigResponseDTO response = aiConfigAppService.generateConfig(request);
        return Result.success(response);
    }
}
