package com.marketing.domain.activity.model;

import lombok.Data;

@Data
public class Rule {
    private Long ruleId;
    private String type;
    private String condition;
    private String action;
    private Integer priority;
    private Boolean enabled;
}
