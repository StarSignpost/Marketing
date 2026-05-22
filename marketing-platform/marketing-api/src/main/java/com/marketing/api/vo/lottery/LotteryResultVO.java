package com.marketing.api.vo.lottery;

import com.marketing.api.enums.PrizeType;
import lombok.Data;

@Data
public class LotteryResultVO {
    private boolean win;
    private String prizeName;
    private PrizeType prizeType;

    public static LotteryResultVO win(String prizeName, PrizeType prizeType) {
        LotteryResultVO result = new LotteryResultVO();
        result.setWin(true);
        result.setPrizeName(prizeName);
        result.setPrizeType(prizeType);
        return result;
    }

    public static LotteryResultVO notWin() {
        LotteryResultVO result = new LotteryResultVO();
        result.setWin(false);
        return result;
    }
}
