package com.marketing.common.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ErrorCode {
    SUCCESS(0, "成功"),
    SYSTEM_ERROR(10000, "系统错误"),
    PARAM_ERROR(10001, "参数错误"),
    NOT_FOUND(10002, "数据不存在"),

    // 业务错误码
    ACTIVITY_NOT_FOUND(20001, "活动不存在"),
    ACTIVITY_EXPIRED(20002, "活动已结束"),
    PRIZE_NOT_FOUND(20003, "奖品不存在"),
    STOCK_NOT_ENOUGH(20004, "库存不足"),
    ALREADY_PARTICIPATED(20005, "已参与过该活动"),

    // AI相关错误码
    AI_SERVICE_ERROR(30001, "AI服务调用失败"),
    TEMPLATE_NOT_FOUND(30002, "模板不存在"),
    CONFIG_PARSE_ERROR(30003, "配置解析失败");

    private final int code;
    private final String message;
}
