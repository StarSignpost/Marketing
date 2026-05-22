package com.marketing.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.marketing.infrastructure.persistence.entity.PrizeDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PrizeMapper extends BaseMapper<PrizeDO> {
}
