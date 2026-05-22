package com.marketing.api.dto.activity;

import com.marketing.api.enums.ActivityType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ActivityCreateDTO {
    @NotBlank(message = "活动名称不能为空")
    private String name;

    @NotNull(message = "活动类型不能为空")
    private ActivityType type;

    @NotNull(message = "开始时间不能为空")
    private LocalDateTime startTime;

    @NotNull(message = "结束时间不能为空")
    private LocalDateTime endTime;

    private List<RuleDTO> rules;
    private List<Long> prizeIds;

    @Data
    public static class RuleDTO {
        private String type;
        private String condition;
        private String action;
    }
}
