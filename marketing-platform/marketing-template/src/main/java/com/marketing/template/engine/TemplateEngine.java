package com.marketing.template.engine;

import com.marketing.api.dto.ai.AIConfigResponseDTO;
import com.marketing.template.model.TemplateConfig;
import com.marketing.template.parser.ConfigParser;
import com.marketing.template.renderer.PageRenderer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class TemplateEngine {
    private final ConfigParser configParser;
    private final PageRenderer pageRenderer;
    private final Map<String, TemplateConfig> templateCache = new ConcurrentHashMap<>();

    public String renderActivityPage(String templateId, AIConfigResponseDTO config) {
        TemplateConfig template = templateCache.get(templateId);
        if (template == null) {
            throw new IllegalArgumentException("模板不存在: " + templateId);
        }

        Map<String, Object> data = configParser.parseToTemplateData(config);
        TemplateConfig merged = configParser.mergeWithTemplate(template, data);

        return pageRenderer.renderWithStyle(merged);
    }

    public void registerTemplate(TemplateConfig template) {
        templateCache.put(template.getTemplateId(), template);
    }

    public TemplateConfig getTemplate(String templateId) {
        return templateCache.get(templateId);
    }
}
