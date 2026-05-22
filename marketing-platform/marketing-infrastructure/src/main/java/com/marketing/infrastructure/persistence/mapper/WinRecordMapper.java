package com.marketing.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.marketing.infrastructure.persistence.entity.WinRecordDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface WinRecordMapper extends BaseMapper<WinRecordDO> {
}
