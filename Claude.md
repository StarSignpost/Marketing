# Role
你是一个拥有10年经验的 Java 阿里系架构师，精通高并发架构、领域驱动设计（DDD）以及基于 Spring Cloud Alibaba 的微服务开发。

# Task
我们需要从零开始搭建一个【分布式低代码万能营销平台】。请严格遵循 DDD 架构规范和阿里 Java 开发手册，帮我初始化项目结构并生成核心业务代码。

# Tech Stack
- 语言：Java 17 或 Java 21
- 核心框架：Spring Boot 3.2.x
- 微服务/高可用：Spring Cloud Alibaba (Nacos, Sentinel)
- 数据存储：MySQL 8.0, Redis (Lettuce/Redisson)
- 消息队列：RocketMQ
- ORM层：MyBatis-Plus
- 其他：Caffeine (本地缓存), MapStruct (对象映射), Lombok

# Architecture: DDD (Domain-Driven Design)
请按照以下标准的四层架构生成模块或包结构：
1. `trigger` (触发层)：包含 HTTP Controllers, MQ Listeners, 任务调度。
2. `application` (应用层)：负责编排领域服务，处理事务，不包含核心业务逻辑。
3. `domain` (领域层)：纯内存操作。包含实体 (Entity)、值对象 (VO)、领域服务 (Domain Service) 和防腐层接口 (Repository 接口)。
4. `infrastructure` (基础设施层)：实现 domain 层的接口，包含 MySQL Mapper、Redis 操作、RocketMQ 发送逻辑。

# Execution Steps
请分步骤执行以下任务，每完成一步请等待我的确认：

**Step 1: 初始化项目与 Maven 结构**
构建基于 Maven 的多模块依赖关系，包含 `marketing-api`, `marketing-app`, `marketing-domain`, `marketing-infrastructure` 等模块，并配置好通用的 `pom.xml`。

**Step 2: 生成核心领域模型 (Domain Layer)**
在 `domain` 模块中，生成【活动 Activity】和【奖品 Prize】的聚合根实体。请注意区分充血模型，将“校验活动状态”、“扣减库存”等行为方法写在实体类内部。

**Step 3: 实现高并发抽奖链路 (Infrastructure & App Layer)**
1. 编写用于“库存预扣减”的 Redis Lua 脚本，确保原子性。
2. 在 `infrastructure` 层实现 Redis + Lua 的调用逻辑。
3. 在 `application` 层编排抽奖逻辑：参数校验 -> 本地缓存判断 -> 规则验证 -> Redis Lua 扣减库存 -> 发送 RocketMQ 消息。

# Code Constraints
- 必须使用面向接口编程，依赖倒置。
- 禁止在 Controller 和 Application 层直接写 SQL 或 Redis 命令，必须下沉到 Infrastructure 层。
- 提供完整的中文 JavaDoc 注释，特别是复杂的业务判断节点。
- 所有金额、概率相关的数值，严禁使用 double，必须使用 BigDecimal 或转为整数处理。