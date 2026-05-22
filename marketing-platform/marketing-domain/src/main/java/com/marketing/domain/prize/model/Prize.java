package com.marketing.domain.prize.model;

import com.marketing.api.enums.PrizeType;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class Prize {
    private Long prizeId;
    private String name;
    private PrizeType type;
    private Integer totalStock;
    private Integer availableStock;
    private Integer probability;  // 万分比
    private BigDecimal value;
    private Long activityId;

    public void deductStock() {
        if (availableStock <= 0) {
            throw new IllegalStateException("库存不足");
        }
        this.availableStock--;
    }

    public void restoreStock() {
        if (availableStock < totalStock) {
            this.availableStock++;
        }
    }

    public boolean checkAvailability() {
        return availableStock > 0;
    }
}
