package com.marketing.api.vo.activity;

import com.marketing.api.enums.ActivityStatus;
import com.marketing.api.enums.ActivityType;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ActivityVO {
    private Long activityId;
    private String name;
    private ActivityType type;
    private ActivityStatus status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private List<Long> prizeIds;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
