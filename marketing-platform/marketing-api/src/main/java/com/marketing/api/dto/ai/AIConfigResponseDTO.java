package com.marketing.api.dto.ai;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class AIConfigResponseDTO {
    private String activityName;
    private String activityType;
    private String theme;
    private String startTime;
    private String endTime;
    private List<PrizeConfig> prizes;
    private List<RuleConfig> rules;
    private Map<String, Object> uiConfig;

    @Data
    public static class PrizeConfig {
        private String name;
        private String level;
        private Integer probability;  // 万分比
        private String value;
    }

    @Data
    public static class RuleConfig {
        private String type;
        private String condition;
        private String action;
        private Integer multiplier;
    }
}
