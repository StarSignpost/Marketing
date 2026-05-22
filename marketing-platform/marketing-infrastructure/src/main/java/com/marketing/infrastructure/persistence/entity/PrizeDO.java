package com.marketing.infrastructure.persistence.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_prize")
public class PrizeDO {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long activityId;
    private String name;
    private String type;
    private Integer totalStock;
    private Integer availableStock;
    private Integer probability;
    private BigDecimal value;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
