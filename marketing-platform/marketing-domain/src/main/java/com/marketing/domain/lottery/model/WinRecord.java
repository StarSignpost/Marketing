package com.marketing.domain.lottery.model;

import com.marketing.api.enums.WinStatus;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class WinRecord {
    private Long recordId;
    private Long userId;
    private Long activityId;
    private Long prizeId;
    private LocalDateTime winTime;
    private LocalDateTime claimTime;
    private WinStatus status;
    private String transactionId;

    public void claim() {
        if (status != WinStatus.PENDING) {
            throw new IllegalStateException("该记录不可领奖");
        }
        this.status = WinStatus.CLAIMED;
        this.claimTime = LocalDateTime.now();
    }

    public void expire() {
        if (status == WinStatus.PENDING) {
            this.status = WinStatus.EXPIRED;
        }
    }

    public boolean isClaimable() {
        return status == WinStatus.PENDING;
    }
}
