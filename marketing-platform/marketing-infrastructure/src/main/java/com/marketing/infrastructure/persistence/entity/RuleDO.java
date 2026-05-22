package com.marketing.infrastructure.persistence.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("t_rule")
public class RuleDO {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long activityId;
    private String type;
    private String conditionExpr;
    private String action;
    private Integer priority;
    private Boolean enabled;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
