package com.marketing.ai.decision;

import lombok.Data;
import org.springframework.expression.Expression;

@Data
public class CompiledRule {
    private Long ruleId;
    private String type;
    private Expression expression;
    private String action;
    private Integer priority;

    public CompiledRule(Long ruleId, String type, Expression expression, String action, Integer priority) {
        this.ruleId = ruleId;
        this.type = type;
        this.expression = expression;
        this.action = action;
        this.priority = priority;
    }
}
