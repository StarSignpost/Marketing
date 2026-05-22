package com.marketing.api.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ActivityType {
    LOTTERY("LOTTERY", "抽奖活动"),
    PROMOTION("PROMOTION", "促销活动"),
    CHECK_IN("CHECK_IN", "签到活动"),
    INTERACTIVE("INTERACTIVE", "互动活动");

    private final String code;
    private final String desc;
}
