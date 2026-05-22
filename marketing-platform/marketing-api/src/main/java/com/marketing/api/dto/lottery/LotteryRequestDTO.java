package com.marketing.api.dto.lottery;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class LotteryRequestDTO {
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    @NotNull(message = "活动ID不能为空")
    private Long activityId;
}
