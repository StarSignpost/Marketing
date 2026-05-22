package com.marketing.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.marketing.api.enums.PrizeType;
import com.marketing.domain.prize.model.Prize;
import com.marketing.domain.prize.repository.PrizeRepository;
import com.marketing.infrastructure.persistence.entity.PrizeDO;
import com.marketing.infrastructure.persistence.mapper.PrizeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class PrizeRepositoryImpl implements PrizeRepository {
    private final PrizeMapper prizeMapper;

    @Override
    public Prize findById(Long id) {
        PrizeDO prizeDO = prizeMapper.selectById(id);
        return convertToDomain(prizeDO);
    }

    @Override
    public List<Prize> findByIds(List<Long> ids) {
        LambdaQueryWrapper<PrizeDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(PrizeDO::getId, ids);
        List<PrizeDO> list = prizeMapper.selectList(wrapper);
        return list.stream().map(this::convertToDomain).collect(Collectors.toList());
    }

    @Override
    public List<Prize> findByActivityId(Long activityId) {
        LambdaQueryWrapper<PrizeDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PrizeDO::getActivityId, activityId);
        List<PrizeDO> list = prizeMapper.selectList(wrapper);
        return list.stream().map(this::convertToDomain).collect(Collectors.toList());
    }

    @Override
    public void save(Prize prize) {
        PrizeDO prizeDO = convertToEntity(prize);
        prizeMapper.insert(prizeDO);
        prize.setPrizeId(prizeDO.getId());
    }

    @Override
    public void update(Prize prize) {
        PrizeDO prizeDO = convertToEntity(prize);
        prizeMapper.updateById(prizeDO);
    }

    @Override
    public void deductStock(Long prizeId, Integer quantity) {
        PrizeDO prizeDO = prizeMapper.selectById(prizeId);
        if (prizeDO != null && prizeDO.getAvailableStock() >= quantity) {
            prizeDO.setAvailableStock(prizeDO.getAvailableStock() - quantity);
            prizeMapper.updateById(prizeDO);
        }
    }

    @Override
    public void restoreStock(Long prizeId, Integer quantity) {
        PrizeDO prizeDO = prizeMapper.selectById(prizeId);
        if (prizeDO != null) {
            prizeDO.setAvailableStock(prizeDO.getAvailableStock() + quantity);
            prizeMapper.updateById(prizeDO);
        }
    }

    private Prize convertToDomain(PrizeDO prizeDO) {
        if (prizeDO == null) {
            return null;
        }
        Prize prize = new Prize();
        prize.setPrizeId(prizeDO.getId());
        prize.setName(prizeDO.getName());
        prize.setType(PrizeType.valueOf(prizeDO.getType()));
        prize.setTotalStock(prizeDO.getTotalStock());
        prize.setAvailableStock(prizeDO.getAvailableStock());
        prize.setProbability(prizeDO.getProbability());
        prize.setValue(prizeDO.getValue());
        prize.setActivityId(prizeDO.getActivityId());
        return prize;
    }

    private PrizeDO convertToEntity(Prize prize) {
        PrizeDO prizeDO = new PrizeDO();
        prizeDO.setId(prize.getPrizeId());
        prizeDO.setName(prize.getName());
        prizeDO.setType(prize.getType().getCode());
        prizeDO.setTotalStock(prize.getTotalStock());
        prizeDO.setAvailableStock(prize.getAvailableStock());
        prizeDO.setProbability(prize.getProbability());
        prizeDO.setValue(prize.getValue());
        prizeDO.setActivityId(prize.getActivityId());
        return prizeDO;
    }
}
