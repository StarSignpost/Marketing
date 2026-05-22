package com.marketing.domain.activity.service;

import com.marketing.domain.activity.model.Activity;
import com.marketing.domain.activity.repository.ActivityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ActivityDomainService {
    private final ActivityRepository activityRepository;

    public Activity getActivity(Long activityId) {
        Activity activity = activityRepository.findById(activityId);
        if (activity == null) {
            throw new IllegalArgumentException("活动不存在");
        }
        return activity;
    }

    public void validateActivity(Long activityId) {
        Activity activity = getActivity(activityId);
        activity.validateStatus();
        activity.checkTimeRange();
    }
}
