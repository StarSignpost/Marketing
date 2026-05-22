package com.marketing.infrastructure.persistence.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("t_win_record")
public class WinRecordDO {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long activityId;
    private Long prizeId;
    private LocalDateTime winTime;
    private LocalDateTime claimTime;
    private String status;
    private String transactionId;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
