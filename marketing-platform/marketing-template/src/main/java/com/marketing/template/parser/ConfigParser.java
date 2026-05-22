package com.marketing.template.parser;

import com.marketing.api.dto.ai.AIConfigResponseDTO;
import com.marketing.template.model.TemplateConfig;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class ConfigParser {

    public Map<String, Object> parseToTemplateData(AIConfigResponseDTO config) {
        Map<String, Object> data = new HashMap<>();

        data.put("activityName", config.getActivityName());
        data.put("activityType", config.getActivityType());
        data.put("theme", config.getTheme());
        data.put("startTime", config.getStartTime());
        data.put("endTime", config.getEndTime());
        data.put("prizes", config.getPrizes());
        data.put("rules", config.getRules());
        data.put("uiConfig", config.getUiConfig());

        return data;
    }

    public TemplateConfig mergeWithTemplate(TemplateConfig template, Map<String, Object> data) {
        TemplateConfig merged = new TemplateConfig();
        merged.setTemplateId(template.getTemplateId());
        merged.setName(template.getName());
        merged.setType(template.getType());

        Map<String, Object> mergedConfig = new HashMap<>(template.getDefaultConfig());
        mergedConfig.putAll(data);
        merged.setDefaultConfig(mergedConfig);

        merged.setHtmlTemplate(template.getHtmlTemplate());
        merged.setCssTemplate(template.getCssTemplate());
        merged.setJsTemplate(template.getJsTemplate());

        return merged;
    }
}
