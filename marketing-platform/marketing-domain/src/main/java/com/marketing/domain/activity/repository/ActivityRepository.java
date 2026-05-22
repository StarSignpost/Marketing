package com.marketing.domain.activity.repository;

import com.marketing.api.enums.ActivityStatus;
import com.marketing.domain.activity.model.Activity;
import java.util.List;

public interface ActivityRepository {
    Activity findById(Long id);
    List<Activity> findByStatus(ActivityStatus status);
    void save(Activity activity);
    void update(Activity activity);
    void deleteById(Long id);
}
