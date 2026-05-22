package com.marketing.ai.decision;

import lombok.Data;

@Data
public class RuleResult {
    private boolean matched;
    private String action;

    public static RuleResult allow(String action) {
        RuleResult result = new RuleResult();
        result.matched = true;
        result.action = action;
        return result;
    }

    public static RuleResult deny() {
        RuleResult result = new RuleResult();
        result.matched = false;
        return result;
    }

    public static RuleResult skip() {
        RuleResult result = new RuleResult();
        result.matched = false;
        return result;
    }
}
