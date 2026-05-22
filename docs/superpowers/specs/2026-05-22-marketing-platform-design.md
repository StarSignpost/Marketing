# 分布式低代码万能营销平台 - 设计文档

## 1. 项目概述

### 1.1 项目目标
构建一个分布式低代码万能营销平台，支持运营人员通过自然语言或可视化配置快速创建和管理营销活动。

### 1.2 核心特性
- **低代码配置**：零代码创建营销活动
- **AI智能助手**：自然语言 → 可视化活动
- **高并发支持**：毫秒级抽奖响应
- **分布式架构**：高可用、可扩展

---

## 2. 整体架构

### 2.1 架构分层

```
┌─────────────────────────────────────────────────────────────┐
│                      客户端层                                │
│         Web管理后台 │ H5/小程序 │ Open API                   │
└─────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────┐
│                      API网关层                               │
│            路由转发 │ 限流熔断 │ 鉴权认证                     │
└─────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────┐
│                      微服务层                                │
│  活动服务 │ 抽奖服务 │ 奖品服务 │ 用户服务 │ AI服务 │ 模板服务  │
└─────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────┐
│                      基础设施层                              │
│    Nacos │ Sentinel │ RocketMQ │ MySQL │ Redis │ Caffeine    │
└─────────────────────────────────────────────────────────────┘
```

### 2.2 微服务划分

| 服务名称 | 职责 | 技术栈 |
|---------|------|--------|
| activity-service | 活动管理、规则配置 | Spring Boot + MyBatis-Plus |
| lottery-service | 高并发抽奖、库存扣减 | Spring Boot + Redis Lua |
| prize-service | 奖品管理、库存管理 | Spring Boot + MyBatis-Plus |
| user-service | 用户信息、参与记录 | Spring Boot + MyBatis-Plus |
| template-service | 低代码模板、流程编排 | Spring Boot + 模板引擎 |
| notification-service | 消息推送、短信邮件 | Spring Boot + RocketMQ |
| ai-decision-engine | 智能决策、概率优化 | Spring Boot + LangChain4j |
| ai-marketing-assistant | 智能配置助手 | Spring Boot + 大模型API |
| ai-user-profiling | 用户画像分析 | Spring Boot + 数据分析 |

---

## 3. DDD领域设计

### 3.1 依赖倒置原则

```
Trigger层 → Application层 → Domain层 ← Infrastructure层
                              ↑
                        定义接口，由Infrastructure实现
```

**核心原则**：
- Domain层定义Repository接口
- Infrastructure层实现Repository接口
- Domain层不依赖任何外层

### 3.2 聚合根设计

#### Activity（活动聚合根）
```java
public class Activity {
    private Long activityId;
    private String name;
    private ActivityType type;
    private ActivityStatus status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private List<Long> prizeIds;  // 通过ID引用，不直接包含
    private List<Rule> rules;     // Rule是实体，不是值对象

    // 行为方法（充血模型）
    public void validateStatus() { }
    public void checkTimeRange() { }
    public void addRule(Rule rule) { }
    public void disableRule(Long ruleId) { }
}
```

#### Prize（奖品聚合根）
```java
public class Prize {
    private Long prizeId;
    private String name;
    private PrizeType type;
    private Integer totalStock;
    private Integer availableStock;
    private BigDecimal probability;  // 使用BigDecimal，禁止double
    private BigDecimal value;
    private Long activityId;  // 通过ID关联

    // 行为方法
    public void deductStock() { }
    public void restoreStock() { }
    public boolean checkAvailability() { }
}
```

#### User（用户聚合根）
```java
public class User {
    private Long userId;
    private String nickname;
    private String phone;
    private UserLevel level;
    private Integer points;

    // 注意：participationCount不存储，通过查询计算
    // 行为方法
    public void addPoints(int points) { }
    public void deductPoints(int points) { }
}
```

#### WinRecord（中奖记录聚合根）- 实体，不是值对象
```java
public class WinRecord {
    private Long recordId;      // 唯一标识
    private Long userId;        // 通过ID引用
    private Long activityId;    // 通过ID引用
    private Long prizeId;       // 通过ID引用
    private LocalDateTime winTime;
    private LocalDateTime claimTime;
    private WinStatus status;   // 可变状态：PENDING/CLAIMED/EXPIRED
    private String transactionId;

    // 行为方法
    public void claim() { }
    public void expire() { }
    public boolean isClaimable() { }
}
```

### 3.3 Repository接口（Domain层定义）

```java
public interface ActivityRepository {
    Activity findById(Long id);
    List<Activity> findByStatus(ActivityStatus status);
    void save(Activity activity);
    void update(Activity activity);
}

public interface PrizeRepository {
    Prize findById(Long id);
    List<Prize> findByActivityId(Long activityId);
    void deductStock(Long prizeId, Integer quantity);
    void restoreStock(Long prizeId, Integer quantity);
}

public interface WinRecordRepository {
    void save(WinRecord record);
    List<WinRecord> findByUserId(Long userId);
    Integer countByUserIdAndActivityId(Long userId, Long activityId);
}
```

---

## 4. 高并发抽奖链路

### 4.1 同步路径（< 20ms）

```
用户请求
    ↓
1. 参数校验 & Sentinel限流 (< 1ms)
    ↓
2. Caffeine本地缓存判断 (< 1ms)
    ↓
3. 轻量级规则引擎验证（SpEL预编译）(< 5ms)
    ↓
4. Redis Lua原子扣减库存 (1-3ms)
    ↓
5. 发送RocketMQ事务消息 (5-10ms)
    ↓
6. 返回抽奖结果
```

### 4.2 Redis Lua脚本（原子扣减）

```lua
-- Lua脚本：原子性扣减库存
local stockKey = KEYS[1]
local userKey = KEYS[2]
local userId = ARGV[1]

-- 1. 检查用户是否已参与
local hasParticipated = redis.call('hexists', userKey, userId)
if hasParticipated == 1 then
    return -1  -- 已参与
end

-- 2. 检查并扣减库存
local stock = redis.call('get', stockKey)
if stock == false or tonumber(stock) <= 0 then
    return 0  -- 库存不足
end

redis.call('decr', stockKey)
redis.call('hset', userKey, userId, ARGV[2])

return 1  -- 成功
```

### 4.3 RocketMQ事务消息

```
1. 发送半消息（Half Message）
2. 执行本地事务（保存中奖记录）
3. 提交/回滚消息
4. 事务回查机制（兜底）
```

---

## 5. 低代码平台设计

### 5.1 AI智能配置助手

**交互流程**：
1. 运营输入需求："帮我建一个中秋拉新抽奖，一等奖月饼，新用户概率翻倍"
2. AI大模型解析意图
3. 生成完整配置JSON
4. 可视化画布渲染
5. 一键发布

**AI Prompt设计**：
```
你是一个营销活动配置专家。
用户会用自然语言描述营销需求，你需要：
1. 识别活动类型（抽奖/促销/签到/互动）
2. 提取关键信息（主题、奖品、规则）
3. 生成符合JSON Schema的配置
4. 概率使用整数万分比，避免浮点数
5. 补充合理的默认值
```

### 5.2 JSON Schema设计（避免浮点数）

```json
{
  "probability": {
    "type": "integer",
    "minimum": 0,
    "maximum": 10000,
    "description": "中奖概率，万分比表示，10000=100%"
  },
  "value": {
    "type": "string",
    "pattern": "^\\d+(\\.\\d{1,2})?$",
    "description": "奖品价值，单位：元"
  }
}
```

### 5.3 规则预编译（SpEL）

```java
@Service
public class RuleEngine {
    private final Map<String, CompiledRule> ruleCache = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        // 启动时预编译规则
        List<Rule> rules = ruleRepository.findAll();
        for (Rule rule : rules) {
            Expression exp = parser.parseExpression(rule.getCondition());
            ruleCache.put(rule.getId(), new CompiledRule(exp, rule.getAction()));
        }
    }

    // 执行规则（< 0.1ms）
    public RuleResult execute(String ruleId, EvaluationContext context) {
        CompiledRule rule = ruleCache.get(ruleId);
        boolean matched = rule.getExpression().getValue(context, Boolean.class);
        return matched ? RuleResult.ALLOW : RuleResult.DENY;
    }
}
```

---

## 6. 技术栈

### 6.1 核心框架
- Java 17/21（LTS）
- Spring Boot 3.2.x
- Spring Cloud 2023.x
- Spring Cloud Alibaba 2023.x
- MyBatis-Plus 3.5.x

### 6.2 数据存储
- MySQL 8.0+
- Redis 7.x（Lettuce/Redisson）
- Caffeine 3.x（本地缓存）

### 6.3 消息队列
- RocketMQ 5.x（事务消息）

### 6.4 微服务治理
- Nacos 2.x（注册/配置中心）
- Sentinel 1.8.x（限流熔断）

### 6.5 AI相关
- LangChain4j 0.28.x（大模型集成）
- 通义千问/文心一言 API

---

## 7. 项目结构

### 7.1 Maven模块（10个）

```
marketing-platform/
├── marketing-bootstrap/        # 启动组装层
│   ├── MainApplication.java
│   └── application.yml
├── marketing-api/              # API接口定义
├── marketing-trigger/          # 触发层
├── marketing-application/      # 应用层
├── marketing-domain/           # 领域层（核心）
├── marketing-infrastructure/   # 基础设施层
├── marketing-ai/               # AI智能体服务
├── marketing-template/         # 低代码模板服务
└── marketing-common/           # 公共模块
```

### 7.2 模块依赖关系

```
marketing-bootstrap
    ↓ 依赖
marketing-trigger, marketing-application, marketing-ai, marketing-template
    ↓ 依赖
marketing-domain（定义接口）
    ↓ 依赖（通过接口实现）
marketing-infrastructure
    ↓ 依赖
marketing-common, marketing-api
```

---

## 8. 部署架构

### 8.1 本地开发环境

```yaml
# docker-compose.yml
version: '3.8'
services:
  mysql:
    image: mysql:8.0
    ports: ["3306:3306"]
  redis:
    image: redis:7-alpine
    ports: ["6379:6379"]
  nacos:
    image: nacos/nacos-server:v2.3.0
    ports: ["8848:8848"]
  rocketmq:
    image: apache/rocketmq:5.1.0
    ports: ["9876:9876"]
```

### 8.2 启动顺序
1. `docker-compose up -d` 启动基础设施
2. 启动 Nacos、Sentinel 控制台
3. 启动 marketing-bootstrap（主应用）

---

## 9. 关键设计决策

### 9.1 为什么用整数万分比表示概率？
- 避免JSON浮点数精度丢失
- 数据库存储为整数，计算精确
- 前端展示时除以10000即可

### 9.2 为什么规则要预编译？
- 动态解析字符串规则：5-10ms
- 预编译后执行：< 0.1ms
- 性能提升50倍以上

### 9.3 为什么需要独立的Bootstrap模块？
- 职责单一：只负责启动和组装
- 配置隔离：所有配置集中在Bootstrap
- 部署灵活：可打包为jar或Docker镜像
- 测试友好：单元测试不需要启动整个应用

### 9.4 为什么AI智能体放在异步路径？
- AI调用延迟高（几百毫秒~几秒）
- 抽奖要求极低延迟（毫秒级）
- 解决方案：AI预计算 + Redis缓存

---

## 10. 后续计划

### Phase 1：基础框架搭建
- 初始化Maven项目结构
- 搭建基础设施（MySQL、Redis、Nacos）
- 实现核心领域模型

### Phase 2：高并发抽奖链路
- 实现Redis Lua库存扣减
- 实现RocketMQ事务消息
- 实现多级缓存架构

### Phase 3：低代码平台
- 实现模板引擎
- 实现AI智能配置助手
- 实现可视化画布

### Phase 4：生产就绪
- 完善监控告警
- 性能压测优化
- 文档和培训