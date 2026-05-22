package com.marketing.api.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PrizeType {
    PHYSICAL("PHYSICAL", "实物奖品"),
    COUPON("COUPON", "优惠券"),
    RED_PACKET("RED_PACKET", "红包"),
    POINTS("POINTS", "积分"),
    VIRTUAL("VIRTUAL", "虚拟商品");

    private final String code;
    private final String desc;
}
