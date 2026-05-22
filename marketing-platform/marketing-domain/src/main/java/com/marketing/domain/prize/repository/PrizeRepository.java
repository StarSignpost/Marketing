package com.marketing.domain.prize.repository;

import com.marketing.domain.prize.model.Prize;
import java.util.List;

public interface PrizeRepository {
    Prize findById(Long id);
    List<Prize> findByIds(List<Long> ids);
    List<Prize> findByActivityId(Long activityId);
    void save(Prize prize);
    void update(Prize prize);
    void deductStock(Long prizeId, Integer quantity);
    void restoreStock(Long prizeId, Integer quantity);
}
