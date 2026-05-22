package com.marketing.application.service;

import com.marketing.api.dto.activity.ActivityCreateDTO;
import com.marketing.api.enums.ActivityStatus;
import com.marketing.api.vo.activity.ActivityVO;
import com.marketing.domain.activity.model.Activity;
import com.marketing.domain.activity.repository.ActivityRepository;
import com.marketing.domain.activity.service.ActivityDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ActivityAppService {
    private final ActivityRepository activityRepository;
    private final ActivityDomainService activityDomainService;

    @Transactional
    public ActivityVO createActivity(ActivityCreateDTO dto) {
        Activity activity = new Activity();
        activity.setName(dto.getName());
        activity.setType(dto.getType());
        activity.setStatus(ActivityStatus.DRAFT);
        activity.setStartTime(dto.getStartTime());
        activity.setEndTime(dto.getEndTime());
        activity.setPrizeIds(dto.getPrizeIds());

        activityRepository.save(activity);

        return convertToVO(activity);
    }

    public ActivityVO getActivity(Long activityId) {
        Activity activity = activityDomainService.getActivity(activityId);
        return convertToVO(activity);
    }

    public List<ActivityVO> listActivities(ActivityStatus status) {
        List<Activity> activities = activityRepository.findByStatus(status);
        return activities.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    @Transactional
    public void publishActivity(Long activityId) {
        Activity activity = activityDomainService.getActivity(activityId);
        activity.setStatus(ActivityStatus.PUBLISHED);
        activityRepository.update(activity);
    }

    @Transactional
    public void deleteActivity(Long activityId) {
        activityDomainService.getActivity(activityId);
        activityRepository.deleteById(activityId);
    }

    private ActivityVO convertToVO(Activity activity) {
        ActivityVO vo = new ActivityVO();
        vo.setActivityId(activity.getActivityId());
        vo.setName(activity.getName());
        vo.setType(activity.getType());
        vo.setStatus(activity.getStatus());
        vo.setStartTime(activity.getStartTime());
        vo.setEndTime(activity.getEndTime());
        vo.setPrizeIds(activity.getPrizeIds());
        vo.setCreateTime(activity.getCreateTime());
        vo.setUpdateTime(activity.getUpdateTime());
        return vo;
    }
}
