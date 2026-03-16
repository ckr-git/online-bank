# Implementation Plan: 企业级银行系统转型

## Task Type
- [x] Fullstack (→ Parallel: Backend Codex + Frontend Gemini)

## 项目定位转变

```
当前: 中级教学/演示项目（12表, 7模块, 单角色, 无流程引擎）
目标: 准企业级银行核心系统（40-46表, 15+模块, 多角色, 全流程覆盖）
```

## 技术方案总览（Codex + Gemini 共识）

### 架构演进路线

```
Phase 1 (当前):
  React SPA → Gateway → bank-auth + bank-account(单体业务桶)

Phase 2 (Tier 1 完成后):
  React SPA (客户端)
  React Admin (管理后台)  ← 新增
    → Gateway (增强: RBAC + 限流)
      → bank-auth (扩展: 多角色)
      → bank-account (保留, 但剥离审批/审计职责)
      → bank-workflow ← 新增
      → bank-notification ← 新增

Phase 3 (Tier 2 完成后):
  ... → Gateway
      → bank-auth
      → bank-account (精简为账户+存款)
      → bank-loan ← 从 bank-account 提取
      → bank-credit-card ← 从 bank-account 提取
      → bank-workflow
      → bank-notification
      → bank-risk ← 新增
      → bank-ledger ← 新增

Phase 4 (Tier 3 完成后):
  + bank-reporting ← 新增
  + 全链路追踪、限流降级、幂等保障
```

---

## Tier 1: 让"银行味"出来（复杂度 ×2）

> 目标: 从 "CRUD demo" 变成 "看起来像真银行"
> 预计新增: 8-10 张表, 2 个新微服务, 管理后台骨架

### Step 1.1 — 平台基础设施（所有后续的前置依赖） ✅ DONE

**状态**: 已完成 (2026-03-15)
**交付物**: 迁移框架 + 请求追踪 + 幂等键 + 事件发件箱 + MQ 补全

**已实现内容**:
- Flyway 10.4.1 迁移框架（bank-account baseline=7, bank-auth baseline=2, 独立 history table）
- RequestIdFilter + TraceContext（X-Request-Id 生成/传播）
- IdempotencyService（原子 INSERT ON CONFLICT 去重 + 定时清理过期记录）
- OutboxEvent + OutboxPoller（带重试机制, 默认关闭, 通过 bank.outbox.poller.enabled 启用）
- LoggingOutboxPublisher（NOOP 占位, 待 RocketMQ 集成后替换）
- Redis 客户端已配置到 bank-account
- RocketMQ Broker 已添加到 docker-compose
- 修复了原有 SQL 的 MySQL COMMENT 语法 → PostgreSQL COMMENT ON
- Codex 审计通过（6项问题已全部修复）

```
新增/修改:
├── bank-common/
│   ├── IdempotencyService.java          — 幂等检查(requestId去重)
│   ├── OutboxEvent.java                 — 发件箱事件实体
│   ├── OutboxRepository.java            — 发件箱持久化
│   ├── RequestIdFilter.java             — X-Request-Id 生成/传播
│   └── TraceContext.java                — traceId/spanId 上下文
├── bank-account/pom.xml                 — 添加 Flyway + Redis 客户端
├── db/migration/
│   └── V20__create_outbox_table.sql
│   └── V21__create_idempotency_table.sql
└── docker-compose.yml                   — 补全 RocketMQ Broker
```

新增表:
| 表名 | 关键字段 |
|------|---------|
| t_outbox_event | id, aggregate_type, aggregate_id, event_type, payload(jsonb), status, created_at, sent_at |
| t_idempotency_record | request_id, biz_type, user_id, result(jsonb), created_at, expire_at |

### Step 1.2 — 多角色身份与权限体系 ✅ DONE

**状态**: 已完成 (2026-03-15)
**交付物**: 管理员RBAC + 网关权限传播 + Codex审计通过(5项问题已全部修复)

**已实现内容**:
- AdminUser/AdminRole/AdminPermission 实体 + AdminUserRole/AdminRolePermission 关联实体
- AdminUserMapper/AdminRoleMapper/AdminPermissionMapper/AdminUserRoleMapper(角色查询)/AdminRolePermissionMapper(权限查询)
- AdminLoginRequest/AdminLoginResponse DTOs
- AdminAuthService + AdminAuthServiceImpl (管理员登录+角色权限查询+账户锁定)
- AdminAuthController (POST /api/v1/admin/auth/login, GET /api/v1/admin/auth/info)
- JwtUtil 增强: generateAdminToken (roles+userType claims), getUserType, getRoles
- Gateway AuthFilter 增强: 解析 roles/userType claims, 注入 X-User-Type/X-User-Roles 头
- Gateway 路由: 新增 /api/v1/admin/** → auth-service
- Flyway 迁移 V3-V6: 5张新表 + 种子角色/权限/默认管理员
- ResultCode: ADMIN_NOT_FOUND(1010), ADMIN_ACCOUNT_LOCKED(1011)
- Codex 审计修复: JWT直接验证(防绕过网关)、权限查询过滤disabled角色、空角色拦截、反向索引

```
新增:
├── bank-auth/
│   ├── entity/AdminUser.java
│   ├── entity/AdminRole.java
│   ├── entity/AdminPermission.java
│   ├── service/AdminAuthService.java    — 管理员登录/权限校验
│   └── controller/AdminAuthController.java
├── bank-gateway/
│   └── AuthFilter.java                  — 扩展: 解析角色声明, 注入 X-User-Role
└── db/migration/
    ├── V22__create_admin_user.sql
    ├── V23__create_admin_role.sql
    ├── V24__create_admin_permission.sql
    └── V25__create_admin_user_role.sql
```

新增表:
| 表名 | 关键字段 |
|------|---------|
| t_admin_user | id, username, password, salt, real_name, status, last_login_at |
| t_admin_role | id, role_code, role_name, description |
| t_admin_permission | id, perm_code, perm_name, resource_type |
| t_admin_user_role | user_id, role_id |
| t_admin_role_permission | role_id, permission_id |

角色定义:
- `ROLE_CUSTOMER` — 零售客户（现有）
- `ROLE_MANAGER` — 客户经理（审批贷款、信用卡）
- `ROLE_RISK_OFFICER` — 风控专员（审批高风险交易）
- `ROLE_ADMIN` — 系统管理员（用户管理、参数配置）

### Step 1.3 — 审批流程引擎（bank-workflow 微服务） ✅ DONE

**状态**: 已完成 (2026-03-15)
**交付物**: 通用状态机 + 审批链微服务 + Codex审计通过(5项问题已全部修复)

**已实现内容**:
- 新微服务 bank-workflow (port 8084)，完整POM/Application/application.yml
- Flyway V1-V5: 4张新表(t_workflow_definition/instance/task/action) + 3个种子流程定义
- WorkflowDefinition/Instance/Task/Action 实体类
- WorkflowTaskMapper: lockById + lockPendingByInstanceId (FOR UPDATE)
- WorkflowEngine: startWorkflow/approve/reject/returnTask/cancel，Jackson解析JSONB转换规则
- WorkflowQueryService: getPendingTasks/getProcessedTasks/getInstanceDetail，批量查询优化
- WorkflowController + WorkflowAdminController (admin-only access enforced)
- Gateway路由: /api/v1/workflow/** + /api/v1/admin/workflow/**
- Docker-compose: bank-workflow 服务
- ResultCode 8xxx: 6个工作流错误码
- Codex审计修复: admin权限校验、操作人角色授权、resolveStateAssigneeRole修正、cancel并发安全(lockPending)、复合索引

**种子流程定义**:
- LOAN_APPROVAL: 风控初审→经理复审→批准/拒绝
- CARD_APPROVAL: 征信检查→经理审批→批准/拒绝
- HIGH_VALUE_TRANSFER: 风控→经理→批准/拒绝

```
新增微服务: bank-workflow (port: 8084)
├── entity/
│   ├── WorkflowDefinition.java     — 流程定义(状态+转换规则)
│   ├── WorkflowInstance.java       — 流程实例(绑定业务单号)
│   ├── WorkflowTask.java           — 待办任务(指派给角色/个人)
│   └── WorkflowAction.java        — 操作记录(审批/拒绝/退回+意见)
├── service/
│   ├── WorkflowEngine.java         — 状态转换+任务分发
│   └── WorkflowQueryService.java   — 待办/已办/流程历史查询
├── controller/
│   ├── WorkflowController.java     — REST API
│   └── WorkflowAdminController.java
└── resources/
    └── workflow-definitions/
        ├── loan-approval.json      — 贷款: 风控初审→经理复审→放款
        ├── card-approval.json      — 信用卡: 征信检查→经理审批→制卡
        └── high-value-transfer.json — 大额转账: 风控→经理放行
```

新增表:
| 表名 | 关键字段 |
|------|---------|
| t_workflow_definition | id, name, biz_type, states(jsonb), transitions(jsonb), version |
| t_workflow_instance | id, definition_id, biz_type, biz_id, current_state, initiator_id, created_at |
| t_workflow_task | id, instance_id, task_name, assignee_role, assignee_id, status, due_at |
| t_workflow_action | id, task_id, operator_id, action_type, comment, created_at |

现有表修改:
- `t_loan` 添加: `workflow_instance_id`, `risk_decision_id`, `approved_amount`, `approved_rate`, `disbursement_status`
- `t_credit_card` 添加: `workflow_instance_id`, `risk_decision_id`

贷款审批流程伪代码:
```java
// LoanServiceImpl.apply() 改造
public LoanApplyResult apply(LoanApplyCommand cmd) {
    // 1. 幂等检查
    idempotencyService.check("LOAN_APPLY", cmd.requestId());

    // 2. 创建贷款记录 (status=PENDING_REVIEW)
    Loan loan = loanRepo.create(cmd, LoanStatus.PENDING_REVIEW);

    // 3. 启动审批流程
    WorkflowInstance wf = workflowEngine.start(
        "LOAN_APPROVAL",
        "LOAN",
        loan.getLoanNo(),
        cmd.getUserId()
    );
    loan.setWorkflowInstanceId(wf.getId());
    loanRepo.update(loan);

    // 4. 自动创建风控初审任务 (分配给 ROLE_RISK_OFFICER)
    workflowEngine.createTask(wf, "RISK_REVIEW", "ROLE_RISK_OFFICER");

    // 5. 发送通知
    outboxRepo.save(NotificationEvent.loanSubmitted(loan));

    return idempotencyService.storeSuccess(cmd.requestId(), LoanApplyResult.pending(loan));
}

// WorkflowEngine.approve() — 审批通过后自动推进
public void approve(Long taskId, Long operatorId, String comment) {
    WorkflowTask task = taskRepo.lockById(taskId);
    WorkflowInstance instance = instanceRepo.getById(task.getInstanceId());

    // 记录操作
    actionRepo.save(new WorkflowAction(task, operatorId, APPROVE, comment));

    // 状态转换: 查找下一个状态
    String nextState = definitionService.getNextState(
        instance.getDefinitionId(),
        instance.getCurrentState(),
        "APPROVE"
    );

    instance.setCurrentState(nextState);
    instanceRepo.update(instance);
    task.setStatus(COMPLETED);
    taskRepo.update(task);

    // 如果还有下一个任务节点 → 创建新任务
    // 如果已到终态 → 触发业务回调(如放款)
    if (definitionService.isFinalState(nextState)) {
        businessCallbackService.onWorkflowComplete(instance);
    } else {
        String nextRole = definitionService.getAssigneeRole(nextState);
        workflowEngine.createTask(instance, nextState, nextRole);
    }

    outboxRepo.save(AuditEvent.workflowApproved(instance, operatorId));
}
```

### Step 1.4 — 定时任务引擎 ✅ DONE

**状态**: 已完成 (2026-03-15)
**交付物**: @Scheduled + ShedLock 分布式锁 + 6个批处理任务 + Codex审计通过(6项已修复/标记)

**已实现内容**:
- ShedLock 5.10.0 (shedlock-spring + shedlock-provider-jdbc-template)
- ShedLockConfig: @EnableSchedulerLock + JdbcTemplateLockProvider(usingDbTime)
- Flyway V22-V24: shedlock表 + t_job_execution_log + 唯一约束和复合索引
- AbstractScheduledJob 基类: startLog/completeLog/failLog 模板
- 6个定时任务:
  - CreditBillGenerationJob (00:05): 信用卡出账单 → status=2(待还款)
  - LoanOverdueCheckJob (00:30): 逾期检测 → repayment_plan status=3(逾期)
  - DepositMaturityJob (01:00): 定期到期 → 本息入账 + status=2(已到期)
  - DailyInterestAccrualJob (02:00): 活期利息日结(信息记录)
  - RepaymentAutoDebitJob (08:00): 自动扣款 + 贷款结清检查
  - RepaymentPlanGenerationJob (5min): 还款计划生成(等额本息/等额本金/先息后本)
- Codex审计修复: 账单状态对齐(1→2)、贷款status=5风险规避、唯一约束防重复、复合索引

```
新增:
├── bank-account/
│   ├── job/
│   │   ├── CreditBillGenerationJob.java   — 每月信用卡出账单
│   │   ├── LoanOverdueCheckJob.java       — 每日逾期检测+罚息
│   │   ├── DepositMaturityJob.java        — 定期存款到期处理
│   │   ├── RepaymentAutoDebitJob.java     — 自动扣款(还款日)
│   │   ├── DailyInterestAccrualJob.java   — 活期利息日结
│   │   └── RepaymentPlanGenerationJob.java — 贷款审批后生成还款计划
│   └── config/ShedLockConfig.java
├── pom.xml — 添加 shedlock-spring + shedlock-provider-jdbc-template
└── db/migration/
    └── V26__create_shedlock_table.sql
    └── V27__create_job_execution_log.sql
```

新增表:
| 表名 | 关键字段 |
|------|---------|
| shedlock | name, lock_until, locked_at, locked_by |
| t_job_execution_log | id, job_name, start_time, end_time, status, processed_count, error_msg |

信用卡出账单伪代码:
```java
@Scheduled(cron = "0 5 0 * * ?") // 每日00:05
@SchedulerLock(name = "creditBillGeneration", lockAtMostFor = "PT30M")
public void generateCreditBills() {
    int today = LocalDate.now().getDayOfMonth();

    while (true) {
        // 查找今天是账单日且本月未出账的卡, FOR UPDATE SKIP LOCKED 防并发
        List<CreditCard> cards = cardRepo.findDueForBilling(today, 500);
        if (cards.isEmpty()) break;

        for (CreditCard card : cards) {
            txTemplate.executeWithoutResult(tx -> {
                YearMonth billMonth = YearMonth.now().minusMonths(1);
                // 汇总上个账期的消费
                BigDecimal consumption = transactionRepo.sumCardConsumption(
                    card.getId(), billMonth);
                BigDecimal interest = interestEngine.calculate(card, billMonth);

                CreditBill bill = new CreditBill();
                bill.setCardId(card.getId());
                bill.setBillMonth(billMonth.toString());
                bill.setBillAmount(consumption.add(interest));
                bill.setMinPayment(bill.getBillAmount()
                    .multiply(new BigDecimal("0.1"))
                    .max(new BigDecimal("10")));
                bill.setDueDate(LocalDate.now().plusDays(card.getDueDay() - card.getBillDay()));
                bill.setStatus(1); // 未还

                creditBillRepo.insert(bill);
                outboxRepo.save(NotificationEvent.billGenerated(card.getUserId(), bill));
            });
        }
    }
}
```

### Step 1.5 — 审计日志系统 ✅ DONE

**状态**: 已完成 (2026-03-15)
**交付物**: 不可篡改审计记录 + AOP自动采集 + 管理后台查询

**已实现内容**:
- AuditEvent 实体 (append-only, BIGSERIAL PK, 无软删除)
- AuditEventMapper + AuditEventRepository (TraceContext集成, JSON序列化, 2000字符截断)
- @Audited 注解 + AuditAspect (AOP自动采集: userId/userType/ip/device/resourceId/requestId)
- AuditController (/api/v1/admin/audit/logs, 分页+多条件过滤, admin-only)
- Flyway V25: t_audit_event 表 + 5个索引
- Gateway路由: /api/v1/admin/audit/** → account-service
- bank-common POM: +spring-boot-starter-aop
- 13个 @Audited 注解分布在 8 个控制器:
  - bank-auth: USER_LOGIN, USER_REGISTER, ADMIN_LOGIN
  - bank-account: TRANSFER_EXECUTE, LOAN_APPLY, LOAN_REPAY, DEPOSIT_CREATE, DEPOSIT_WITHDRAW, CREDIT_CARD_APPLY, CREDIT_CARD_REPAY, FINANCE_BUY, FINANCE_REDEEM
  - bank-workflow: WORKFLOW_APPROVE, WORKFLOW_REJECT, WORKFLOW_RETURN, WORKFLOW_CANCEL

```
新增:
├── bank-common/
│   ├── audit/AuditEvent.java           — 审计事件实体
│   ├── audit/AuditAspect.java          — AOP 自动采集
│   └── audit/AuditEventRepository.java
├── bank-account/
│   └── controller/AuditController.java  — 管理后台查询审计日志
└── db/migration/
    └── V28__create_audit_event.sql
```

新增表:
| 表名 | 关键字段 |
|------|---------|
| t_audit_event | id, user_id, user_type, action, resource_type, resource_id, detail(jsonb), ip, device, created_at |

审计点:
- 登录/登出, 密码修改, 身份认证
- 转账(成功/失败), 大额交易
- 贷款申请/审批/放款/还款
- 信用卡申请/审批/还款
- 理财购买/赎回
- 管理员操作(参数修改, 用户冻结, 审批)

### Step 1.6 — 消息通知服务（bank-notification 微服务） ✅ DONE

**状态**: 已完成 (2026-03-15)
**交付物**: 模板化站内信 + REST API + 种子模板

```
新增微服务: bank-notification (port: 8085)
├── entity/
│   ├── NotificationTemplate.java    — 通知模板(短信/站内信/邮件)
│   └── NotificationMessage.java     — 通知记录
├── consumer/
│   └── NotificationConsumer.java    — 消费 RocketMQ 消息
├── service/
│   ├── SmsService.java              — 短信发送(可对接第三方)
│   ├── InAppNotificationService.java — 站内信
│   └── EmailService.java            — 邮件(可选)
├── controller/
│   └── NotificationController.java  — 用户查询站内信
└── db/migration/
    ├── V29__create_notification_template.sql
    └── V30__create_notification_message.sql
```

新增表:
| 表名 | 关键字段 |
|------|---------|
| t_notification_template | id, template_code, channel(sms/in_app/email), title_template, content_template, biz_type |
| t_notification_message | id, user_id, channel, title, content, status(unread/read), biz_type, biz_id, created_at, read_at |

### Step 1.7 — 管理后台前端（React Admin Portal） ✅ DONE

**状态**: 已完成 (2026-03-15)
**交付物**: 同项目子路由管理后台 (6个页面 + AdminLayout + AdminGuard + adminStore)

```
新增:
├── frontend-admin/                      — 或 frontend/src/admin/ (同项目子路由)
│   ├── pages/
│   │   ├── dashboard/AdminDashboard.tsx — 运营概览(ECharts)
│   │   ├── workflow/
│   │   │   ├── PendingList.tsx          — 待审批列表
│   │   │   ├── ApprovalDetail.tsx       — 审批详情+操作
│   │   │   └── WorkflowHistory.tsx      — 流程历史
│   │   ├── user/
│   │   │   ├── CustomerList.tsx         — 客户管理
│   │   │   └── CustomerDetail.tsx       — 客户详情+账户+操作记录
│   │   ├── audit/AuditLogList.tsx       — 审计日志查询
│   │   ├── risk/AlertList.tsx           — 风险预警(Tier2时完善)
│   │   └── settings/SystemConfig.tsx    — 系统参数配置
│   ├── layouts/AdminLayout.tsx          — 管理后台布局
│   └── stores/adminStore.ts             — 管理端状态
```

Gemini 建议的管理后台 UX 模式:
- 审批页面: 左侧待办队列 + 右侧详情面板(Master-Detail)
- 审批操作: "通过"/"拒绝"/"退回" 按钮，拒绝时强制填写原因
- 审批历史: Timeline 组件展示完整流转过程
- 仪表盘 KPI: 待审批数、今日交易量、新开户数、逾期率

---

## Tier 2: 核心金融能力（复杂度 ×3）

> 目标: 从 "像银行" 变成 "有银行核心能力"
> 预计新增: 14-16 张表, 2 个新微服务(bank-risk, bank-ledger)
> 前置: Tier 1 全部完成

### Step 2.1 — 风控规则引擎（bank-risk 微服务） ✅ DONE

**状态**: 已完成 (2026-03-16)
**交付物**: 实时规则检查 + DB频次计数 + 黑名单匹配 + 人工审核集成

**已实现内容**:
- 新微服务 bank-risk (port 8086), 完整 POM/Application/application.yml
- Flyway V1-V5: 4张新表 + 8条种子规则
- RiskRule/RiskBlacklist/RiskDecision/RiskFeatureSnapshot 实体
- RiskEngine: 规则优先级执行, HARD/THRESHOLD/FREQUENCY/GEO/DEVICE 五类规则
- BlacklistService: 用户/IP/设备/账户黑名单(含过期检查)
- RiskAdminService: 规则CRUD + 黑名单管理 + 决策历史查询
- RiskCheckController + RiskAdminController (admin-only)
- Gateway路由: /api/v1/risk/** + /api/v1/admin/risk/**
- Docker-compose: bank-risk 服务
- ResultCode 9xxx: 6个风控错误码
- 审计修复: userId控制器前置校验, 幂等集成

```
新增微服务: bank-risk (port: 8086)
├── entity/
│   ├── RiskRule.java            — 规则定义(限额/频次/地理/黑名单)
│   ├── RiskBlacklist.java       — 黑名单(用户/IP/设备)
│   ├── RiskDecision.java        — 决策记录(通过/拦截/人审)
│   └── RiskFeatureSnapshot.java — 特征快照(用于事后分析)
├── service/
│   ├── RiskEngine.java          — 规则执行引擎
│   ├── FeatureService.java      — Redis热计数(小时转账次数等)
│   ├── BlacklistService.java    — 黑名单匹配
│   └── GeoService.java          — IP地理异常检测
├── controller/
│   ├── RiskCheckController.java  — 内部RPC(供转账/贷款调用)
│   └── RiskAdminController.java  — 规则管理+黑名单管理
```

新增表:
| 表名 | 关键字段 |
|------|---------|
| t_risk_rule | id, rule_code, rule_type, biz_type, threshold, action(pass/block/review), priority, status |
| t_risk_blacklist | id, type(user/ip/device/account), value, reason, expire_at |
| t_risk_decision | id, request_id, user_id, biz_type, biz_id, score, decision, matched_rules(jsonb), created_at |
| t_risk_feature_snapshot | id, decision_id, features(jsonb), created_at |

规则类型:
```yaml
硬规则(立即拦截):
  - 黑名单命中 → REJECT
  - 账户冻结 → REJECT
  - 证件过期 → REJECT

阈值规则(超限人审):
  - 单笔 > 5万 → MANUAL_REVIEW (已有, 但需要接入 workflow)
  - 日累计 > 20万 → MANUAL_REVIEW
  - 月累计 > 100万 → MANUAL_REVIEW

频次规则(异常检测):
  - 1小时内转账 > 10次 → MANUAL_REVIEW
  - 1天内新增收款人 > 5个 → CHALLENGE(二次验证)

地理规则:
  - 与上次登录城市不同且间隔<2小时 → CHALLENGE
  - 高风险国家IP → BLOCK

设备规则:
  - 新设备首次登录 → CHALLENGE
  - 同设备关联 > 3个账户 → MANUAL_REVIEW
```

现有表修改:
- `t_transaction` 添加: `request_id`, `risk_decision_id`, `channel`, `device_fingerprint`, `ip_address`
- `t_user` 添加: `customer_no`, `kyc_level`, `risk_level`, `last_login_ip`, `last_login_device`

### Step 2.2 — 复式记账引擎（bank-ledger 微服务） ✅ DONE

**状态**: 已完成 (2026-03-16)
**交付物**: 会计科目表 + 双向分录 + 借贷平衡校验 + 余额投影

**已实现内容**:
- 新微服务 bank-ledger (port 8087), 完整 POM/Application/application.yml
- Flyway V1-V7: 5张新表 + 8个科目 + 7条记账策略种子数据
- GlAccount/GlJournal/GlEntry/AccountingPolicy/BalanceProjection 实体
- LedgerService: 过账(借贷平衡预校验 → 插入 → 余额更新) + 凭证冲销(admin-only)
- BalanceProjectionService: 乐观锁3次重试 + ON CONFLICT初始化
- AccountingPolicyService: 业务类型→科目映射CRUD
- LedgerQueryService: 凭证查询 + 试算平衡表
- LedgerController + LedgerQueryController (admin-only)
- Gateway路由: /api/v1/ledger/** + /api/v1/admin/ledger/**
- Docker-compose: bank-ledger 服务
- ResultCode 10xxx: 7个记账错误码
- 审计修复: 借贷预校验移到INSERT前, 乐观锁重试, 冲销admin授权, 网关catch-all路由移到最后

**交付物**: 会计科目表 + 双向分录 + 借贷平衡校验

```
新增微服务: bank-ledger (port: 8087)
├── entity/
│   ├── GlAccount.java           — 会计科目(资产/负债/收入/支出)
│   ├── GlJournal.java           — 会计凭证(一次业务操作)
│   ├── GlEntry.java             — 会计分录(每条凭证的借贷明细)
│   └── AccountingPolicy.java   — 记账策略(不同业务类型的科目映射)
├── service/
│   ├── LedgerService.java       — 过账(强制借贷平衡)
│   ├── AccountingPolicyService.java — 根据业务类型生成分录
│   └── BalanceProjectionService.java — 余额投影(替代直接UPDATE余额)
├── controller/
│   └── LedgerQueryController.java  — 查询凭证/科目余额
```

新增表:
| 表名 | 关键字段 |
|------|---------|
| t_gl_account | id, account_code, account_name, account_type(ASSET/LIABILITY/INCOME/EXPENSE), parent_id, level, currency |
| t_gl_journal | id, journal_no, event_id(幂等), biz_type, biz_id, post_date, status, created_at |
| t_gl_entry | id, journal_id, gl_account_id, debit_amount, credit_amount, currency, summary |
| t_accounting_policy | id, biz_type, event_type, debit_account_code, credit_account_code, description |
| t_balance_projection | account_id, gl_account_id, available_balance, frozen_balance, version, updated_at |

科目表示例:
```
1001 — 客户活期存款 (LIABILITY)
1002 — 客户定期存款 (LIABILITY)
2001 — 贷款本金 (ASSET)
2002 — 应收利息 (ASSET)
3001 — 利息收入 (INCOME)
3002 — 手续费收入 (INCOME)
4001 — 利息支出 (EXPENSE)
5001 — 内部往来 (清算科目)
```

转账记账示例:
```
转账 A→B 10000元:
  借: 1001-客户存款(A)  10000  — A的负债减少
  贷: 1001-客户存款(B)  10000  — B的负债增加
  (借贷相等, 平衡 ✓)

贷款放款 50000元:
  借: 2001-贷款本金       50000  — 银行资产增加
  贷: 1001-客户活期存款   50000  — 客户负债增加(入账)

贷款还款(本金4000 + 利息500):
  借: 1001-客户活期存款  4500   — 从客户账户扣款
  贷: 2001-贷款本金      4000   — 银行资产减少
  贷: 3001-利息收入       500   — 银行收入增加
```

### Step 2.3 — 对账系统 ✅ DONE

**状态**: 已完成 (2026-03-16)
**交付物**: 日终对账跑批 + 差异记录 + 管理端查询 + ShedLock定时任务

**已实现内容**:
- ReconciliationTask/ReconciliationDetail 实体 (append-only, BIGSERIAL)
- AccountBalanceMapper: 跨服务查询 t_account.balance (共享DB)
- ReconciliationServiceImpl: 运营余额 vs 账务余额(t_balance_projection)逐账户对比
- ReconciliationController: /api/v1/admin/ledger/reconciliation (admin-only: 触发/查询/详情)
- ReconciliationJob: @Scheduled(cron="0 0 2 * * ?") + @SchedulerLock(lockAtMostFor=30min)
- ShedLockConfig + shedlock-spring/jdbc-template 依赖 (bank-ledger)
- Flyway V8-V9: 2张新表
- LedgerApplication @MapperScan 扩展 reconciliation.mapper

**交付物**: 日终跑批，运营余额 vs 账务余额校验

```
新增:
├── bank-ledger/
│   ├── reconciliation/
│   │   ├── ReconciliationJob.java     — 日终对账任务
│   │   ├── ReconciliationTask.java    — 对账任务实体
│   │   └── ReconciliationDetail.java  — 差异明细
│   └── db/migration/
│       ├── V40__create_reconciliation_task.sql
│       └── V41__create_reconciliation_detail.sql
```

新增表:
| 表名 | 关键字段 |
|------|---------|
| t_reconciliation_task | id, recon_type, biz_date, status, total_count, diff_count, started_at, finished_at |
| t_reconciliation_detail | id, task_id, account_id, operational_balance, ledger_balance, diff_amount, status |

对账类型:
- 内部对账: t_account.balance vs t_balance_projection (每日)
- 产品对账: 存款/贷款/信用卡余额一致性 (每日)
- 差异处理: 不平时自动创建审批工单 (接入 workflow)

### Step 2.4 — 现有表结构增强 ✅ DONE

**状态**: 已完成 (2026-03-16)
**交付物**: 11张表共新增42个字段 + 6个索引

**已实现内容**:
- V26: t_account +7列 (currency, available/frozen_balance, account_category, ledger_account_id, version, branch_code) + 数据迁移
- V27: t_transaction +8列 (biz_type, biz_id, request_id, idempotency_key, channel, risk_decision_id, workflow_instance_id, failure_reason) +3索引
- V28: t_deposit +4列, t_loan +7列 +2索引, t_repayment_plan +5列
- V29: t_credit_card +4列 +1索引, t_credit_bill +7列
- V30: t_finance_product +3列, t_finance_holding +4列, t_payee +3列
- V3(auth): t_user +5列 +1唯一索引(customer_no partial)
- 全部使用 IF NOT EXISTS 确保幂等

现有12张表需要的字段增强（Codex 详细分析）:

| 表 | 新增字段 |
|----|---------|
| t_account | currency, available_balance, frozen_balance, account_category, ledger_account_id, version, branch_code |
| t_transaction | biz_type, biz_id, request_id, idempotency_key, channel, risk_decision_id, workflow_instance_id, failure_reason |
| t_deposit | maturity_status, interest_settlement_status, ledger_ref_no, last_settlement_date |
| t_loan | workflow_instance_id, risk_decision_id, approved_amount, approved_rate, disbursement_status, ledger_ref_no, overdue_status |
| t_repayment_plan | penalty_interest, overdue_days, ledger_ref_no, batch_no, auto_debit_status |
| t_credit_card | workflow_instance_id, risk_decision_id, cash_limit, billing_status |
| t_credit_bill | statement_date, close_date, interest_amount, fee_amount, late_fee, auto_debit_result, ledger_ref_no |
| t_finance_product | approval_status, sale_start_at, sale_end_at |
| t_finance_holding | settlement_status, nav_date, cost_basis, ledger_ref_no |
| t_payee | bank_code, verified_status, verified_at |
| t_user | customer_no, kyc_level, risk_level, last_login_at, last_login_ip |

---

## Tier 3: 企业级工程能力（复杂度 ×5）

> 目标: 从 "有能力" 变成 "可运维、可扩展、可监控"
> 预计新增: 6-8 张表, 1 个新微服务(bank-reporting)
> 前置: Tier 1 + Tier 2 核心完成

### Step 3.1 — 分布式事务（Saga 模式） ✅ DONE

**状态**: 已完成 (2026-03-16)
**交付物**: SagaCoordinator + RocketMQ OutboxPublisher + 3种预定义Saga + Codex审计修复

**适用场景**: 提取 bank-loan/bank-credit-card 为独立服务后，跨服务转账、贷款放款等

```
方案: 基于 Outbox + MQ 的编排式 Saga（不用 Seata AT）
理由(Codex 共识): Seata AT 模式在资金场景容易产生中间不一致状态

流程:
  1. 协调者发起 Saga
  2. 每个参与者执行本地事务 + 写 outbox
  3. 失败时发布补偿事件
  4. 所有参与者补偿完成 → Saga 标记失败
```

### Step 3.2 — 报表中心（bank-reporting） ✅ DONE

**状态**: 已完成 (2026-03-16)
**交付物**: bank-reporting微服务(port 8088) + ECharts前端报表 + PDF/Excel导出 + Codex+Gemini审计修复

**交付物**: 读写分离 + ECharts 可视化 + PDF/Excel 导出

```
新增微服务: bank-reporting (port: 8088)
├── etl/
│   ├── TransactionEtlJob.java    — 从 outbox/CDC 同步交易数据
│   └── BalanceSnapshotJob.java   — 日终余额快照
├── service/
│   ├── ReportService.java        — 报表查询
│   └── ExportService.java        — PDF/Excel 生成
├── controller/
│   └── ReportController.java     — 报表API

新增表:
  t_report_job | id, report_type, params(jsonb), status, file_path, created_at
  t_report_snapshot | id, snapshot_type, biz_date, data(jsonb), created_at
  t_export_file | id, user_id, report_type, format, file_path, expire_at
```

前端报表（Gemini 建议）:
- 客户端: 资产趋势图、收支分析饼图、月度账单
- 管理端: 交易量趋势、新开户趋势、逾期率曲线、产品销售排行

### Step 3.3 — 限流降级 ✅ DONE

**状态**: 已完成 (2026-03-16)
**交付物**: Spring Cloud Gateway RequestRateLimiter(Redis) + Resilience4j CircuitBreaker + Fallback Controllers

```
方案: Spring Cloud Gateway + Sentinel
├── 网关层限流:
│   ├── 全局 QPS 限制
│   ├── 按用户限流(防爬虫/暴力破解)
│   └── 按 API 限流(敏感接口低阈值)
├── 服务层降级:
│   ├── 非核心服务不可用时降级(通知/报表)
│   └── 核心服务熔断保护(转账/还款)
```

### Step 3.4 — 全链路可观测性 ✅ DONE

**状态**: 已完成 (2026-03-16)
**交付物**: Micrometer+Prometheus指标 + BusinessMetrics(4指标) + Prometheus/Grafana容器 + JSON结构化日志

```
方案: Micrometer + Prometheus + Grafana (指标)
     + OpenTelemetry (链路追踪)
     + ELK/Loki (日志)

关键指标:
  - 交易 TPS / 延迟 P99
  - 风控拦截率
  - 批处理任务执行时间
  - 对账差异数量
  - API 错误率
```

### Step 3.5 — 前端企业级增强（Gemini 方案） ✅ DONE

**状态**: 已完成 (2026-03-16)
**交付物**: i18n(zh-CN/en-US) + 深色模式 + 响应式折叠菜单 + 语言切换 + skip-to-content + aria-labels

```
1. 国际化 (i18n):
   - react-i18next + JSON locale files (zh-CN, en-US)
   - 语言切换器(Header)

2. 主题系统:
   - Ant Design ConfigProvider 自定义主题
   - 暗色模式支持
   - 品牌色配置

3. 骨架屏 + 空状态:
   - 所有列表页 Skeleton Loading
   - 空状态插图 + 引导操作

4. 实时更新策略(Gemini 建议的混合方案):
   - SSE: 交易通知、审批状态推送
   - React Query/SWR: 余额、列表自动刷新(30s)
   - WebSocket: 仅在线客服场景

5. 响应式增强:
   - 移动端适配(375px断点)
   - 关键流程支持手机操作

6. 可访问性(WCAG 2.1 AA):
   - 表单 aria-label
   - 键盘导航
   - 高对比度
```

---

## 数据库演进总览

| 阶段 | 新增表数 | 修改表数 | 累计总表数 |
|------|---------|---------|-----------|
| 当前 | 0 | 0 | 12 |
| Tier 1 | 12 | 2 | 24 |
| Tier 2 | 11 | 11 | 35 |
| Tier 3 | 5 | 0 | 40 |

数据迁移策略（Codex 核心建议）:
```
1. 设定切换日 T0
2. T0 前: 旧数据保留为历史查询, 不重建会计历史
3. T0 时: 为所有存续业务(活跃贷款/存款/持仓)生成开业分录
4. T0 后: 所有新业务走完整的流程引擎+复式记账
5. 过渡期: 双视图(旧交易查询+新账务查询)
```

---

## 实施依赖关系

```
                    ┌─ 1.1 平台基础 ──────────────────────────────┐
                    │                                              │
              ┌─────┤                                              │
              │     └──→ 1.2 多角色RBAC ──→ 1.3 审批流程引擎      │
              │                              │                     │
              │     1.4 定时任务 ◄────────────┘                    │
              │     1.5 审计日志                                    │
              │     1.6 消息通知 ◄── MQ补全(1.1)                   │
              │     1.7 管理后台前端 ◄── 1.2 + 1.3                 │
              │                                                     │
              │     ════════════ Tier 1 完成线 ════════════         │
              │                                                     │
              ├──→ 2.1 风控引擎 ◄── 幂等(1.1) + 审批(1.3)         │
              ├──→ 2.2 复式记账 ◄── 幂等(1.1) + 事件定义(1.1)     │
              ├──→ 2.3 对账系统 ◄── 2.2                            │
              └──→ 2.4 表结构增强 (贯穿 Tier 1-2)                  │
                                                                    │
                    ════════════ Tier 2 完成线 ════════════         │
                                                                    │
                    3.1 分布式事务 ◄── 服务拆分(2.x后)             │
                    3.2 报表中心 ◄── 稳定事件模式(1.1+2.2)         │
                    3.3 限流降级                                    │
                    3.4 可观测性                                    │
                    3.5 前端增强                                    │
```

---

## 风险与缓解

| 风险 | 缓解措施 |
|------|---------|
| 复式记账引入后数据迁移复杂 | 设定 T0 切换日, 不重写历史; 过渡期双视图 |
| 微服务拆分引入分布式事务问题 | 延迟拆分, Tier 1 保持 bank-account 不拆; 用 Outbox+Saga 替代 Seata AT |
| 定时任务并发执行 | ShedLock 分布式锁 + FOR UPDATE SKIP LOCKED |
| 风控规则误杀正常交易 | 初期以 MANUAL_REVIEW 为主, 不直接 REJECT; 灰度上线 |
| RocketMQ 消息丢失 | Outbox 模式保证至少一次投递; 消费端幂等 |
| 前端两套 Portal 维护成本 | 共享组件库 + 统一主题系统; 考虑同项目子路由方案 |
| 团队对金融领域不熟悉 | 先做 Tier 1 积累经验, Tier 2 的记账/对账可参考开源(如 Apache Fineract) |

---

## SESSION_ID (for /ccg:execute use)
- CODEX_SESSION: 019cf0f9-ab59-74e2-939b-c880d890fdb5
- GEMINI_SESSION: c0f614c3-0215-4b8b-8676-8b32f90773f9
