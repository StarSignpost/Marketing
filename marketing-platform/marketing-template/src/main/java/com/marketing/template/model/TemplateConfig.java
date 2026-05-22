package com.marketing.template.model;

import lombok.Data;
import java.util.Map;

@Data
public class TemplateConfig {
    private String templateId;
    private String name;
    private String type;
    private Map<String, Object> defaultConfig;
    private String htmlTemplate;
    private String cssTemplate;
    private String jsTemplate;
}
