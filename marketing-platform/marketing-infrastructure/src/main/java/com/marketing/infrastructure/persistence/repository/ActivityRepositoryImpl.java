package com.marketing.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.marketing.api.enums.ActivityStatus;
import com.marketing.api.enums.ActivityType;
import com.marketing.domain.activity.model.Activity;
import com.marketing.domain.activity.repository.ActivityRepository;
import com.marketing.infrastructure.persistence.entity.ActivityDO;
import com.marketing.infrastructure.persistence.mapper.ActivityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class ActivityRepositoryImpl implements ActivityRepository {
    private final ActivityMapper activityMapper;

    @Override
    public Activity findById(Long id) {
        ActivityDO activityDO = activityMapper.selectById(id);
        return convertToDomain(activityDO);
    }

    @Override
    public List<Activity> findByStatus(ActivityStatus status) {
        LambdaQueryWrapper<ActivityDO> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(ActivityDO::getStatus, status.getCode());
        }
        List<ActivityDO> list = activityMapper.selectList(wrapper);
        return list.stream().map(this::convertToDomain).collect(Collectors.toList());
    }

    @Override
    public void save(Activity activity) {
        ActivityDO activityDO = convertToEntity(activity);
        activityMapper.insert(activityDO);
        activity.setActivityId(activityDO.getId());
    }

    @Override
    public void update(Activity activity) {
        ActivityDO activityDO = convertToEntity(activity);
        activityMapper.updateById(activityDO);
    }

    @Override
    public void deleteById(Long id) {
        activityMapper.deleteById(id);
    }

    private Activity convertToDomain(ActivityDO activityDO) {
        if (activityDO == null) {
            return null;
        }
        Activity activity = new Activity();
        activity.setActivityId(activityDO.getId());
        activity.setName(activityDO.getName());
        activity.setType(ActivityType.valueOf(activityDO.getType()));
        activity.setStatus(ActivityStatus.valueOf(activityDO.getStatus()));
        activity.setStartTime(activityDO.getStartTime());
        activity.setEndTime(activityDO.getEndTime());
        activity.setCreateTime(activityDO.getCreateTime());
        activity.setUpdateTime(activityDO.getUpdateTime());
        return activity;
    }

    private ActivityDO convertToEntity(Activity activity) {
        ActivityDO activityDO = new ActivityDO();
        activityDO.setId(activity.getActivityId());
        activityDO.setName(activity.getName());
        activityDO.setType(activity.getType().getCode());
        activityDO.setStatus(activity.getStatus().getCode());
        activityDO.setStartTime(activity.getStartTime());
        activityDO.setEndTime(activity.getEndTime());
        return activityDO;
    }
}
