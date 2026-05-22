package com.marketing.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.marketing.api.enums.WinStatus;
import com.marketing.domain.lottery.model.WinRecord;
import com.marketing.domain.lottery.repository.WinRecordRepository;
import com.marketing.infrastructure.persistence.entity.WinRecordDO;
import com.marketing.infrastructure.persistence.mapper.WinRecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class WinRecordRepositoryImpl implements WinRecordRepository {
    private final WinRecordMapper winRecordMapper;

    @Override
    public void save(WinRecord record) {
        WinRecordDO recordDO = convertToEntity(record);
        winRecordMapper.insert(recordDO);
        record.setRecordId(recordDO.getId());
    }

    @Override
    public WinRecord findById(Long id) {
        WinRecordDO recordDO = winRecordMapper.selectById(id);
        return convertToDomain(recordDO);
    }

    @Override
    public List<WinRecord> findByUserId(Long userId) {
        LambdaQueryWrapper<WinRecordDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WinRecordDO::getUserId, userId);
        List<WinRecordDO> list = winRecordMapper.selectList(wrapper);
        return list.stream().map(this::convertToDomain).collect(Collectors.toList());
    }

    @Override
    public List<WinRecord> findByUserIdAndActivityId(Long userId, Long activityId) {
        LambdaQueryWrapper<WinRecordDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WinRecordDO::getUserId, userId);
        if (activityId != null) {
            wrapper.eq(WinRecordDO::getActivityId, activityId);
        }
        List<WinRecordDO> list = winRecordMapper.selectList(wrapper);
        return list.stream().map(this::convertToDomain).collect(Collectors.toList());
    }

    @Override
    public Integer countByUserIdAndActivityId(Long userId, Long activityId) {
        LambdaQueryWrapper<WinRecordDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WinRecordDO::getUserId, userId);
        if (activityId != null) {
            wrapper.eq(WinRecordDO::getActivityId, activityId);
        }
        return Math.toIntExact(winRecordMapper.selectCount(wrapper));
    }

    @Override
    public void update(WinRecord record) {
        WinRecordDO recordDO = convertToEntity(record);
        winRecordMapper.updateById(recordDO);
    }

    private WinRecord convertToDomain(WinRecordDO recordDO) {
        if (recordDO == null) {
            return null;
        }
        WinRecord record = new WinRecord();
        record.setRecordId(recordDO.getId());
        record.setUserId(recordDO.getUserId());
        record.setActivityId(recordDO.getActivityId());
        record.setPrizeId(recordDO.getPrizeId());
        record.setWinTime(recordDO.getWinTime());
        record.setClaimTime(recordDO.getClaimTime());
        record.setStatus(WinStatus.valueOf(recordDO.getStatus()));
        record.setTransactionId(recordDO.getTransactionId());
        return record;
    }

    private WinRecordDO convertToEntity(WinRecord record) {
        WinRecordDO recordDO = new WinRecordDO();
        recordDO.setId(record.getRecordId());
        recordDO.setUserId(record.getUserId());
        recordDO.setActivityId(record.getActivityId());
        recordDO.setPrizeId(record.getPrizeId());
        recordDO.setWinTime(record.getWinTime());
        recordDO.setClaimTime(record.getClaimTime());
        recordDO.setStatus(record.getStatus().getCode());
        recordDO.setTransactionId(record.getTransactionId());
        return recordDO;
    }
}
