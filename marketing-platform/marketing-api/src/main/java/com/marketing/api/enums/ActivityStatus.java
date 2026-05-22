package com.marketing.api.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ActivityStatus {
    DRAFT("DRAFT", "草稿"),
    PUBLISHED("PUBLISHED", "已发布"),
    ACTIVE("ACTIVE", "进行中"),
    ENDED("ENDED", "已结束"),
    CANCELLED("CANCELLED", "已取消");

    private final String code;
    private final String desc;
}
