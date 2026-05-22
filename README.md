# Marketing Platform - 分布式低代码万能营销平台

一个面向运营团队的全栈营销活动平台，支持抽奖、促销、签到、互动活动等多种营销场景的快速创建与管理。

## 核心特性

- **高并发抽奖引擎** — Redis Lua 原子库存扣减 + RocketMQ 事务消息，响应时间 < 20ms
- **AI 低代码配置** — 运营人员用自然语言描述活动需求，AI 自动生成完整活动配置，可视化渲染后一键发布
- **DDD 四层架构** — 严格的领域驱动设计，依赖倒置，业务逻辑与基础设施解耦
- **SpEL 规则引擎** — 基于 Spring Expression Language 的预编译规则，支持灵活的活动规则配置

## 技术栈

### 后端

| 层级 | 技术 |
|------|------|
| 语言 | Java 17 |
| 框架 | Spring Boot 3.2.5 |
| 微服务治理 | Spring Cloud 2023.0.1 + Spring Cloud Alibaba 2023.0.1.0 (Nacos / Sentinel) |
| ORM | MyBatis-Plus 3.5.6 |
| 数据库 | MySQL 8.0 |
| 缓存 | Redis 7 + Caffeine |
| 消息队列 | RocketMQ 5.x |
| AI 集成 | LangChain4j 1.0.0-beta5 |

### 前端

| 层级 | 技术 |
|------|------|
| 语言 | TypeScript |
| 框架 | Vue 3.5 (Composition API) |
| 构建工具 | Vite 8.x |
| UI 组件库 | Element Plus 2.14 |
| 状态管理 | Pinia 3.x |
| 图表 | ECharts 6.x |

## 项目结构

```
marketing-platform/                 # 后端 (Java / Spring Boot)
├── marketing-bootstrap/            # 启动模块
├── marketing-common/               # 公共模块 (异常、常量、统一返回)
├── marketing-api/                  # DTO / VO / 枚举定义
├── marketing-domain/               # 领域层 (聚合根、仓储接口、领域服务)
├── marketing-infrastructure/       # 基础设施层 (MyBatis-Plus、Redis Lua 脚本)
├── marketing-trigger/              # 触发层 (REST Controller)
├── marketing-application/          # 应用服务层 (事务编排)
├── marketing-ai/                   # AI 模块 (LangChain4j、规则引擎)
├── marketing-template/             # 低代码模板引擎
└── sql/                            # 数据库初始化脚本

marketing-frontend/                 # 前端 (Vue 3 + TypeScript)
├── src/api/                        # API 接口封装
├── src/views/                      # 页面视图
│   ├── dashboard/                  # 数据看板
│   ├── activity/                   # 活动管理
│   ├── lottery/                    # 抽奖管理
│   ├── ai/                         # AI 助手
│   └── c/                          # C 端用户页面
├── src/components/                 # 公共组件
├── src/stores/                     # Pinia 状态管理
└── src/types/                      # TypeScript 类型定义
```

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.8+
- Node.js 18+ / pnpm
- Docker & Docker Compose

### 1. 启动基础设施

```bash
cd marketing-platform
docker-compose up -d
```

启动 MySQL 8.0 和 Redis 7。

### 2. 初始化数据库

数据库脚本位于 `marketing-platform/sql/V1__create_tables.sql`，包含以下表：

| 表名 | 说明 |
|------|------|
| `t_activity` | 活动定义 |
| `t_prize` | 奖品配置 (库存、概率) |
| `t_win_record` | 中奖记录 |
| `t_user` | 用户信息 |
| `t_rule` | 活动规则 (SpEL) |

### 3. 启动后端

```bash
cd marketing-platform
mvn clean package -DskipTests
java -jar marketing-bootstrap/target/marketing-bootstrap-1.0.0-SNAPSHOT.jar
```

后端默认运行在 `http://localhost:8080`。

### 4. 启动前端

```bash
cd marketing-frontend
pnpm install
pnpm dev
```

前端默认运行在 `http://localhost:5173`。

## API 接口

所有接口统一前缀 `/api/`：

| 模块 | 路径 | 说明 |
|------|------|------|
| 活动管理 | `/api/activity` | 活动 CRUD、发布 |
| 抽奖 | `/api/lottery` | 抽奖参与、结果查询 |
| AI 配置 | `/api/ai/config` | 自然语言生成活动配置 |

## 架构设计

### DDD 四层架构

```
Trigger (Controller) → Application (AppService) → Domain (Aggregate Root) → Infrastructure (Repository Impl)
```

- **Trigger 层**：接收 HTTP 请求，参数校验，委托应用层处理
- **Application 层**：事务编排，调用领域服务，不包含核心业务逻辑
- **Domain 层**：纯业务逻辑，聚合根包含行为方法，定义仓储接口
- **Infrastructure 层**：实现仓储接口，MyBatis-Plus 持久化，Redis 缓存

### 高并发抽奖流程

```
用户请求 → Redis Lua 原子扣减库存 → 发送 RocketMQ 事务消息 → 消费者落库 → 返回结果
```

- Redis Lua 脚本保证库存扣减的原子性
- RocketMQ 事务消息确保数据最终一致性
- 支持一人一奖、概率控制、库存管理

## License

MIT
