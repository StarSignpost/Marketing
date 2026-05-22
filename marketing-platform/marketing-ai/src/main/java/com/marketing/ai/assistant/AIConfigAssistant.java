package com.marketing.ai.assistant;

import com.marketing.ai.assistant.prompt.PromptTemplates;
import com.marketing.api.dto.ai.AIConfigResponseDTO;
import com.marketing.common.exception.BusinessException;
import com.marketing.common.exception.ErrorCode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Service
@RequiredArgsConstructor
public class AIConfigAssistant {
    private final ObjectMapper objectMapper;

    /**
     * 根据用户输入生成活动配置
     * 实际实现中会调用大模型API（如通义千问、文心一言）
     */
    public AIConfigResponseDTO generateConfig(String userInput) {
        String prompt = buildPrompt(userInput);

        try {
            // 调用大模型API
            String response = callLLMApi(prompt);

            // 解析AI返回的JSON
            return parseResponse(response);
        } catch (Exception e) {
            log.error("AI配置生成失败", e);
            throw new BusinessException(ErrorCode.AI_SERVICE_ERROR, "AI配置生成失败: " + e.getMessage());
        }
    }

    private String buildPrompt(String userInput) {
        return PromptTemplates.CONFIG_GENERATION
            .replace("{userInput}", userInput)
            .replace("{currentTime}", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
            .replace("{availableTemplates}", "lottery-wheel,scratch-card,turntable");
    }

    private String callLLMApi(String prompt) {
        // 实际实现中调用LangChain4j或直接调用大模型API
        // 这里返回示例响应
        log.info("调用LLM API，prompt长度: {}", prompt.length());
        return """
            {
                "activityName": "中秋拉新抽奖活动",
                "activityType": "LOTTERY",
                "theme": "MID_AUTUMN",
                "startTime": "2024-09-10 00:00:00",
                "endTime": "2024-09-17 23:59:59",
                "prizes": [
                    {"name": "月饼礼盒", "level": "FIRST", "probability": 10, "value": "299.00"},
                    {"name": "优惠券", "level": "SECOND", "probability": 500, "value": "50.00"},
                    {"name": "积分", "level": "THIRD", "probability": 2000, "value": "10.00"}
                ],
                "rules": [
                    {"type": "NEW_USER_BOOST", "condition": "#user.isNewUser == true", "action": "MULTIPLY_PROBABILITY", "multiplier": 2}
                ],
                "uiConfig": {"templateId": "lottery-wheel", "primaryColor": "#d4a017"}
            }
            """;
    }

    private AIConfigResponseDTO parseResponse(String response) {
        try {
            return objectMapper.readValue(response, AIConfigResponseDTO.class);
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.CONFIG_PARSE_ERROR, "AI响应解析失败");
        }
    }
}
