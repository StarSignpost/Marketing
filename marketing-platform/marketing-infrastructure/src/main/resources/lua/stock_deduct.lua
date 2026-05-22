-- stock_deduct.lua
-- KEYS[1]: 库存key
-- KEYS[2]: 用户参与记录key
-- ARGV[1]: 用户ID
-- ARGV[2]: 时间戳

local stockKey = KEYS[1]
local userKey = KEYS[2]
local userId = ARGV[1]

-- 检查用户是否已参与
local hasParticipated = redis.call('hexists', userKey, userId)
if hasParticipated == 1 then
    return -1
end

-- 检查并扣减库存
local stock = redis.call('get', stockKey)
if stock == false or tonumber(stock) <= 0 then
    return 0
end

redis.call('decr', stockKey)
redis.call('hset', userKey, userId, ARGV[2])
redis.call('expire', userKey, 86400)

return 1
