package com.marketing.application.service;

import com.marketing.ai.assistant.AIConfigAssistant;
import com.marketing.api.dto.ai.AIConfigRequestDTO;
import com.marketing.api.dto.ai.AIConfigResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AIConfigAppService {
    private final AIConfigAssistant aiConfigAssistant;

    public AIConfigResponseDTO generateConfig(AIConfigRequestDTO request) {
        return aiConfigAssistant.generateConfig(request.getUserInput());
    }
}
