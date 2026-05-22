package com.marketing.domain.lottery.repository;

import com.marketing.domain.lottery.model.WinRecord;
import java.util.List;

public interface WinRecordRepository {
    void save(WinRecord record);
    WinRecord findById(Long id);
    List<WinRecord> findByUserId(Long userId);
    List<WinRecord> findByUserIdAndActivityId(Long userId, Long activityId);
    Integer countByUserIdAndActivityId(Long userId, Long activityId);
    void update(WinRecord record);
}
