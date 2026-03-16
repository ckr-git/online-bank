# Online Bank System - 企业级银行核心系统

一个准企业级的在线银行系统，包含完整的客户端门户和管理后台，涵盖账户管理、转账、存款、贷款、理财、信用卡等核心银行业务。

## 技术栈

### 前端
- React 18 + TypeScript + Vite
- Ant Design 5 (UI 组件库)
- ECharts (数据可视化)
- react-i18next (国际化: 中文/英文)
- Zustand (状态管理)
- 深色模式 + 响应式布局

### 后端 (8 个微服务)
- Spring Boot 3.2 + Spring Cloud Gateway
- MyBatis-Plus + PostgreSQL 16
- Redis 7 (缓存/限流)
- RocketMQ 5.1 (消息队列)
- Flyway (数据库迁移)
- Resilience4j (熔断降级)
- Micrometer + Prometheus + Grafana (可观测性)

## 系统架构

```
Frontend (React SPA)
  ├── 客户端门户 (7 个功能模块)
  └── 管理后台 (6 个管理页面)
    → Nginx / Vite Dev Server
      → Spring Cloud Gateway (限流 + 熔断 + JWT 鉴权)
        ├── bank-auth       (8081) — 用户认证 + 管理员 RBAC
        ├── bank-account    (8083) — 账户/转账/存款/贷款/理财/信用卡
        ├── bank-workflow   (8084) — 审批流程引擎 (状态机)
        ├── bank-notification(8085) — 站内信通知
        ├── bank-risk       (8086) — 风控规则引擎
        ├── bank-ledger     (8087) — 复式记账 + 对账
        └── bank-reporting  (8088) — 报表中心 + PDF/Excel 导出
```

## 核心功能

### 客户端门户
- **账户管理** — 多账户总览、交易历史
- **转账汇款** — 收款人管理、实时转账、大额风控拦截
- **定期存款** — 新建/提前支取、到期自动结息
- **贷款服务** — 在线申请、审批流程、还款计划
- **理财产品** — 产品浏览/购买/持仓、收益计算
- **信用卡** — 申请/账单/还款、出账单批处理

### 管理后台
- **运营仪表盘** — KPI 卡片 + ECharts 趋势图
- **审批管理** — 贷款/信用卡/大额转账审批 (多角色)
- **报表中心** — 交易分析、逾期报告、产品排行
- **审计日志** — 全操作审计追踪 (AOP 自动采集)

### 企业级能力
- **多角色 RBAC** — 客户/经理/风控专员/管理员
- **审批流程引擎** — 通用状态机 (贷款/信用卡/大额转账)
- **风控规则引擎** — 硬规则/阈值/频次/地理/设备 5 类规则
- **复式记账** — 会计科目表 + 借贷平衡校验 + 余额投影
- **分布式事务** — Saga 协调器 + Outbox + RocketMQ
- **跨服务事件驱动** — 域事件 → Outbox → RocketMQ → 消费者 (通知/工作流/记账)
- **通知系统** — 17 种模板 + 站内信 + 前端轮询 + 铃铛实时提醒
- **OpenFeign 集成** — 风控服务调用 + CircuitBreaker 熔断降级
- **定时任务** — ShedLock 分布式锁 + 6 个批处理任务
- **限流降级** — Redis 令牌桶限流 + Resilience4j 熔断
- **可观测性** — Prometheus 指标 + Grafana 面板 + JSON 结构化日志
- **国际化** — 中英文切换 + 深色模式

## 数据库 (~40 张表)

| 服务 | 表数量 | 关键表 |
|------|--------|--------|
| bank-auth | 7 | t_user, t_admin_user, t_admin_role, t_admin_permission |
| bank-account | 12+| t_account, t_transaction, t_deposit, t_loan, t_credit_card, t_finance_* |
| bank-workflow | 4 | t_workflow_definition, t_workflow_instance, t_workflow_task |
| bank-notification | 2 | t_notification_template, t_notification_message |
| bank-risk | 4 | t_risk_rule, t_risk_blacklist, t_risk_decision |
| bank-ledger | 7 | t_gl_account, t_gl_journal, t_gl_entry, t_balance_projection |
| bank-reporting | 3 | t_report_job, t_report_snapshot, t_export_file |
| bank-common | 3 | t_outbox_event, t_idempotency_record, t_saga_instance |

## 快速开始

### 环境要求
- Docker + Docker Compose
- Node.js 18+ (前端开发)
- JDK 17 + Maven 3.9 (后端开发)

### Docker 一键启动

```bash
cd docker
docker-compose build
docker-compose up -d
```

等待所有服务启动后 (~90s):
- 前端: http://localhost:8080
- 网关: http://localhost:8082
- Prometheus: http://localhost:9090
- Grafana: http://localhost:3000

### 本地开发

```bash
# 启动基础设施 (PostgreSQL + Redis + RocketMQ)
cd docker && docker-compose up -d postgres redis rocketmq-namesrv rocketmq-broker

# 后端 — 构建全部模块
cd backend && mvn clean install -DskipTests

# 后端 — 启动各服务 (需设置环境变量)
export DB_URL="jdbc:postgresql://localhost:15432/online_bank"
export DB_USER="bank_user" DB_PASS="bank_pass_123"
export SPRING_DATA_REDIS_HOST="localhost" SPRING_DATA_REDIS_PORT="16379"
export SPRING_DATA_REDIS_PASSWORD="redis_pass_123"
# 注意: ROCKETMQ_NAMESRV 需使用宿主机真实 IP (非 localhost)
# 通过 ipconfig 获取本机 IP, 例如:
export ROCKETMQ_NAMESRV="<your-host-ip>:19876"

java -jar bank-auth/target/bank-auth-1.0.0.jar &
java -jar bank-account/target/bank-account-1.0.0.jar &
# ... 其他服务类似

# 前端
cd frontend && npm install && npm run dev
# 访问 http://localhost:5173
```

### 默认账号

| 角色 | 账号 | 密码 |
|------|------|------|
| 管理员 | admin | Admin@123 |
| 客户 | 需注册 | 需 SMS 验证码 |

## 项目结构

```
├── backend/
│   ├── bank-common/        — 公共模块 (审计/幂等/Outbox/Saga/指标)
│   ├── bank-gateway/       — API 网关 (限流/熔断/JWT)
│   ├── bank-auth/          — 认证服务 (用户+管理员RBAC)
│   ├── bank-account/       — 核心业务 (账户/转账/存贷/理财/信用卡)
│   ├── bank-workflow/      — 审批流程引擎
│   ├── bank-notification/  — 消息通知
│   ├── bank-risk/          — 风控引擎
│   ├── bank-ledger/        — 复式记账 + 对账
│   └── bank-reporting/     — 报表中心
├── frontend/
│   ├── src/
│   │   ├── pages/          — 客户端页面 (7模块)
│   │   ├── pages/admin/    — 管理后台 (6页面)
│   │   ├── layouts/        — MainLayout + AdminLayout
│   │   ├── i18n/           — 国际化 (zh-CN/en-US)
│   │   ├── components/     — 公共组件 (ThemeToggle/LanguageSwitcher/NotificationBell/WorkflowTimeline)
│   │   └── stores/         — Zustand 状态管理
│   └── package.json
├── docker/
│   ├── docker-compose.yml  — 全服务编排
│   └── prometheus/         — Prometheus 配置
└── screenshots/            — 系统截图
```

## License

MIT
