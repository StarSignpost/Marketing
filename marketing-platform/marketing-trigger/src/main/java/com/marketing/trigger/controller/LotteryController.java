package com.marketing.trigger.controller;

import com.marketing.api.dto.lottery.LotteryRequestDTO;
import com.marketing.api.vo.lottery.LotteryResultVO;
import com.marketing.application.service.LotteryAppService;
import com.marketing.common.result.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/lottery")
@RequiredArgsConstructor
public class LotteryController {
    private final LotteryAppService lotteryAppService;

    @PostMapping
    public Result<LotteryResultVO> lottery(@Valid @RequestBody LotteryRequestDTO dto) {
        LotteryResultVO vo = lotteryAppService.lottery(dto);
        return Result.success(vo);
    }
}
