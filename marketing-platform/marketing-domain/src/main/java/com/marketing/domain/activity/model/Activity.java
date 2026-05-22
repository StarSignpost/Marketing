package com.marketing.domain.activity.model;

import com.marketing.api.enums.ActivityStatus;
import com.marketing.api.enums.ActivityType;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class Activity {
    private Long activityId;
    private String name;
    private ActivityType type;
    private ActivityStatus status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private List<Long> prizeIds;
    private List<Rule> rules;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public void validateStatus() {
        if (status != ActivityStatus.ACTIVE) {
            throw new IllegalStateException("活动未开始或已结束");
        }
    }

    public void checkTimeRange() {
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(startTime)) {
            throw new IllegalStateException("活动未开始");
        }
        if (now.isAfter(endTime)) {
            throw new IllegalStateException("活动已结束");
        }
    }

    public void addRule(Rule rule) {
        if (rules == null) {
            rules = new ArrayList<>();
        }
        rules.add(rule);
    }

    public void disableRule(Long ruleId) {
        if (rules != null) {
            rules.stream()
                .filter(r -> r.getRuleId().equals(ruleId))
                .findFirst()
                .ifPresent(r -> r.setEnabled(false));
        }
    }
}
