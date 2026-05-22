package com.marketing.application.service;

import com.marketing.api.dto.lottery.LotteryRequestDTO;
import com.marketing.api.enums.WinStatus;
import com.marketing.api.vo.lottery.LotteryResultVO;
import com.marketing.common.exception.BusinessException;
import com.marketing.common.exception.ErrorCode;
import com.marketing.domain.activity.model.Activity;
import com.marketing.domain.activity.service.ActivityDomainService;
import com.marketing.domain.lottery.model.WinRecord;
import com.marketing.domain.lottery.repository.WinRecordRepository;
import com.marketing.domain.prize.model.Prize;
import com.marketing.domain.prize.repository.PrizeRepository;
import com.marketing.infrastructure.cache.RedisService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class LotteryAppService {
    private final ActivityDomainService activityDomainService;
    private final PrizeRepository prizeRepository;
    private final WinRecordRepository winRecordRepository;
    private final RedisService redisService;

    @Transactional
    public LotteryResultVO lottery(LotteryRequestDTO dto) {
        Long userId = dto.getUserId();
        Long activityId = dto.getActivityId();

        // 1. 校验活动
        Activity activity = activityDomainService.getActivity(activityId);
        activity.validateStatus();
        activity.checkTimeRange();

        // 2. 查询活动关联的奖品
        List<Prize> prizes = prizeRepository.findByIds(activity.getPrizeIds());
        if (prizes.isEmpty()) {
            throw new BusinessException(ErrorCode.PRIZE_NOT_FOUND);
        }

        // 3. 随机选择奖品（基于概率）
        Prize selectedPrize = selectPrizeByProbability(prizes);
        if (selectedPrize == null) {
            return LotteryResultVO.notWin();
        }

        // 4. Redis Lua扣减库存
        Long result = redisService.deductStock(selectedPrize.getPrizeId(), userId);
        if (result == 0) {
            return LotteryResultVO.notWin();
        }
        if (result == -1) {
            throw new BusinessException(ErrorCode.ALREADY_PARTICIPATED);
        }

        // 5. 保存中奖记录
        WinRecord winRecord = new WinRecord();
        winRecord.setUserId(userId);
        winRecord.setActivityId(activityId);
        winRecord.setPrizeId(selectedPrize.getPrizeId());
        winRecord.setWinTime(LocalDateTime.now());
        winRecord.setStatus(WinStatus.PENDING);
        winRecordRepository.save(winRecord);

        return LotteryResultVO.win(selectedPrize.getName(), selectedPrize.getType());
    }

    private Prize selectPrizeByProbability(List<Prize> prizes) {
        int totalProbability = prizes.stream().mapToInt(Prize::getProbability).sum();
        if (totalProbability <= 0) {
            return null;
        }
        int random = ThreadLocalRandom.current().nextInt(totalProbability);

        int cumulative = 0;
        for (Prize prize : prizes) {
            cumulative += prize.getProbability();
            if (random < cumulative) {
                return prize;
            }
        }
        return null;
    }
}
