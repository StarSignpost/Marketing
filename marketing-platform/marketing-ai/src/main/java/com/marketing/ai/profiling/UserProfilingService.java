package com.marketing.ai.profiling;

import com.marketing.domain.lottery.repository.WinRecordRepository;
import com.marketing.domain.user.model.User;
import com.marketing.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserProfilingService {
    private final UserRepository userRepository;
    private final WinRecordRepository winRecordRepository;

    /**
     * 获取用户画像数据（用于规则引擎决策）
     */
    public Map<String, Object> getUserProfile(Long userId) {
        User user = userRepository.findById(userId);
        if (user == null) {
            return Map.of("isNewUser", true);
        }

        Map<String, Object> profile = new HashMap<>();
        profile.put("userId", userId);
        profile.put("level", user.getLevel().name());
        profile.put("points", user.getPoints());
        profile.put("isNewUser", user.getPoints() == 0);

        // 统计参与次数
        int totalParticipations = winRecordRepository.countByUserIdAndActivityId(userId, null);
        profile.put("totalParticipations", totalParticipations);
        profile.put("isFrequentUser", totalParticipations > 10);

        return profile;
    }

    /**
     * 计算用户价值得分
     */
    public int calculateUserValue(Long userId) {
        Map<String, Object> profile = getUserProfile(userId);

        int score = 0;

        // 基础分
        Integer points = (Integer) profile.get("points");
        score += Math.min(points / 100, 50);

        // 活跃度分
        Integer participations = (Integer) profile.get("totalParticipations");
        score += Math.min(participations * 5, 30);

        // 等级分
        String level = (String) profile.get("level");
        switch (level) {
            case "VIP" -> score += 20;
            case "SVIP" -> score += 30;
            default -> score += 10;
        }

        return Math.min(score, 100);
    }
}
