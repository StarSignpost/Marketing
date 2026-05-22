package com.marketing.api.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum WinStatus {
    PENDING("PENDING", "待领奖"),
    CLAIMED("CLAIMED", "已领奖"),
    EXPIRED("EXPIRED", "已过期");

    private final String code;
    private final String desc;
}
