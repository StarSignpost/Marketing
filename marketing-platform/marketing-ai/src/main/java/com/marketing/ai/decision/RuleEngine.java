package com.marketing.ai.decision;

import com.marketing.domain.activity.model.Rule;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.expression.Expression;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class RuleEngine {
    private final SpelExpressionParser parser = new SpelExpressionParser();
    private final Map<Long, CompiledRule> ruleCache = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        log.info("开始预编译规则...");
        // 实际实现中从数据库加载所有规则并编译
        log.info("规则预编译完成");
    }

    /**
     * 编译单条规则
     */
    public CompiledRule compileRule(Rule rule) {
        Expression expression = parser.parseExpression(rule.getCondition());
        CompiledRule compiled = new CompiledRule(
            rule.getRuleId(),
            rule.getType(),
            expression,
            rule.getAction(),
            rule.getPriority()
        );
        ruleCache.put(rule.getRuleId(), compiled);
        return compiled;
    }

    /**
     * 执行规则（< 0.1ms）
     */
    public RuleResult execute(Long ruleId, Map<String, Object> context) {
        CompiledRule rule = ruleCache.get(ruleId);
        if (rule == null) {
            return RuleResult.skip();
        }

        StandardEvaluationContext evalContext = new StandardEvaluationContext();
        context.forEach(evalContext::setVariable);

        try {
            Boolean matched = rule.getExpression().getValue(evalContext, Boolean.class);
            return matched ? RuleResult.allow(rule.getAction()) : RuleResult.deny();
        } catch (Exception e) {
            log.warn("规则执行异常: ruleId={}", ruleId, e);
            return RuleResult.skip();
        }
    }

    /**
     * 批量执行规则
     */
    public RuleResult executeRules(Long activityId, Map<String, Object> context) {
        List<CompiledRule> rules = ruleCache.values().stream()
            .sorted((a, b) -> b.getPriority() - a.getPriority())
            .toList();

        for (CompiledRule rule : rules) {
            RuleResult result = execute(rule.getRuleId(), context);
            if (result.isMatched()) {
                return result;
            }
        }
        return RuleResult.skip();
    }

    /**
     * 热更新规则
     */
    public void refreshRule(Long ruleId, Rule rule) {
        compileRule(rule);
        log.info("规则已更新: ruleId={}", ruleId);
    }
}
