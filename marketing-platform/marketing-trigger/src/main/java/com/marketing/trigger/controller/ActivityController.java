package com.marketing.trigger.controller;

import com.marketing.api.dto.activity.ActivityCreateDTO;
import com.marketing.api.enums.ActivityStatus;
import com.marketing.api.vo.activity.ActivityVO;
import com.marketing.application.service.ActivityAppService;
import com.marketing.common.result.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/activity")
@RequiredArgsConstructor
public class ActivityController {
    private final ActivityAppService activityAppService;

    @PostMapping
    public Result<ActivityVO> createActivity(@Valid @RequestBody ActivityCreateDTO dto) {
        ActivityVO vo = activityAppService.createActivity(dto);
        return Result.success(vo);
    }

    @GetMapping("/{activityId}")
    public Result<ActivityVO> getActivity(@PathVariable(name = "activityId") Long activityId) {
        ActivityVO vo = activityAppService.getActivity(activityId);
        return Result.success(vo);
    }

    @GetMapping("/list")
    public Result<List<ActivityVO>> listActivities(@RequestParam(required = false, name = "status") ActivityStatus status) {
        List<ActivityVO> list = activityAppService.listActivities(status);
        return Result.success(list);
    }

    @PostMapping("/{activityId}/publish")
    public Result<Void> publishActivity(@PathVariable(name = "activityId") Long activityId) {
        activityAppService.publishActivity(activityId);
        return Result.success(null);
    }

    @DeleteMapping("/{activityId}")
    public Result<Void> deleteActivity(@PathVariable(name = "activityId") Long activityId) {
        activityAppService.deleteActivity(activityId);
        return Result.success(null);
    }
}
