package com.marketing.infrastructure.cache;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.scripting.support.ResourceScriptSource;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RedisService {
    private final StringRedisTemplate redisTemplate;
    private DefaultRedisScript<Long> stockDeductScript;

    @PostConstruct
    public void init() {
        stockDeductScript = new DefaultRedisScript<>();
        stockDeductScript.setScriptSource(new ResourceScriptSource(new ClassPathResource("lua/stock_deduct.lua")));
        stockDeductScript.setResultType(Long.class);
    }

    /**
     * 原子性扣减库存
     * @return 1:成功, 0:库存不足, -1:已参与
     */
    public Long deductStock(Long prizeId, Long userId) {
        String stockKey = "prize:stock:" + prizeId;
        String userKey = "prize:user:" + prizeId;
        List<String> keys = Arrays.asList(stockKey, userKey);
        return redisTemplate.execute(stockDeductScript, keys, userId.toString(), String.valueOf(System.currentTimeMillis()));
    }

    /**
     * 设置库存
     */
    public void setStock(Long prizeId, Integer stock) {
        String stockKey = "prize:stock:" + prizeId;
        redisTemplate.opsForValue().set(stockKey, stock.toString());
    }

    /**
     * 获取库存
     */
    public Integer getStock(Long prizeId) {
        String stockKey = "prize:stock:" + prizeId;
        String value = redisTemplate.opsForValue().get(stockKey);
        return value != null ? Integer.parseInt(value) : 0;
    }
}
