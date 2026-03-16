# Implementation Plan: 跨服务集成 — 打通断裂带

## Status: ✅ COMPLETED

## Task Type
- [x] Fullstack (→ Parallel: Backend Codex + Frontend Gemini)

## 目标

```
当前: 8个微服务独立运行，互不通信（准企业级 ~50%）
目标: 跨服务调用 + 事件驱动 + Saga 全部打通（准企业级 ~80%+）
结果: ✅ 全部实现，mvn compile 零错误，Codex 审计通过
```

## 技术决策总结（Codex + Gemini 共识）

| 决策点 | 方案 | 理由 |
|--------|------|------|
| 跨服务同步调用 | OpenFeign | 匹配当前 Spring MVC 栈，Spring Cloud BOM 已有 |
| 工作流启动 | Outbox + MQ 异步 | 避免在本地事务中嵌入远程 HTTP 写操作 |
| 风控调用位置 | 在获取行锁**之前**同步调用 | 避免长时间持有 DB 锁 |
| 风控不可用时 | Fail-closed (拒绝/挂起) | 资金安全 > 可用性 |
| 通知消费 | 域事件(TRANSFER_SUCCESS)而非通用 WORKFLOW_COMPLETED | 域事件携带完整业务参数，匹配通知模板 |
| 通知推送 | 前端轮询(30s) | 实现简单，SSE 后续可选 |
| Saga 步骤处理器 | 在拥有写模型的服务中实现 | bank-account 处理账户/贷款/卡，bank-ledger 处理记账 |
| 内部调用认证 | Feign 拦截器注入 X-User-Type: INTERNAL + X-Service-Name | 区分人工管理员和系统调用 |

---

## 实施顺序（Codex 推荐，最小化中间断裂）

```
✅ Step 1: 修复 MQ 管道 (Docker + 依赖)          ← 所有异步通信的前提
✅ Step 2: 工作流回调消费者 (bank-account)        ← 审批完成后业务动作
✅ Step 3: 域事件发射 (bank-account 业务方法)     ← 为通知和记账提供事件源
✅ Step 4: 通知 MQ 消费者 (bank-notification)     ← 消费域事件发送站内信
✅ Step 5: 风控集成 (OpenFeign + bank-account)    ← 同步风控前置检查
✅ Step 6: 工作流启动集成 (Outbox 异步)           ← 贷款/信用卡/大额转账走审批
✅ Step 7: Saga 步骤处理器                        ← 分布式事务完整闭环
✅ Step 8: 前端适配                               ← 反映新的业务流程和状态
```

---

## Step 1 — 修复 MQ 管道

**交付物**: 所有服务都能通过 RocketMQ 通信

### 1.1 Docker Compose 补全环境变量

```yaml
# docker/docker-compose.yml 修改
# 所有使用 outbox/MQ 的服务都需要添加:
services:
  bank-account:
    environment:
      ROCKETMQ_NAMESRV: rocketmq-namesrv:9876  # ← 新增
  bank-workflow:
    environment:
      ROCKETMQ_NAMESRV: rocketmq-namesrv:9876  # ← 新增
  bank-notification:
    environment:
      ROCKETMQ_NAMESRV: rocketmq-namesrv:9876  # ← 新增
  bank-risk:
    environment:
      ROCKETMQ_NAMESRV: rocketmq-namesrv:9876  # ← 新增
  bank-ledger:
    environment:
      ROCKETMQ_NAMESRV: rocketmq-namesrv:9876  # ← 新增
```

### 1.2 确保 rocketmq-spring-boot-starter 在消费者服务中生效

```xml
<!-- bank-notification/pom.xml — 显式添加（bank-common 中是 optional） -->
<dependency>
    <groupId>org.apache.rocketmq</groupId>
    <artifactId>rocketmq-spring-boot-starter</artifactId>
    <version>2.3.1</version>
</dependency>

<!-- bank-account/pom.xml — 同样显式添加 -->
<dependency>
    <groupId>org.apache.rocketmq</groupId>
    <artifactId>rocketmq-spring-boot-starter</artifactId>
    <version>2.3.1</version>
</dependency>
```

### 1.3 各服务 application.yml 补全 rocketmq 配置

```yaml
# bank-notification/application.yml
rocketmq:
  name-server: ${ROCKETMQ_NAMESRV:localhost:19876}
  consumer:
    group: notification-consumer-group

# bank-account/application.yml (已有 name-server，需确认 consumer group)
rocketmq:
  name-server: ${ROCKETMQ_NAMESRV:localhost:19876}
  consumer:
    group: account-consumer-group
```

### 关键文件

| 文件 | 操作 | 描述 |
|------|------|------|
| docker/docker-compose.yml | Modify | 所有服务添加 ROCKETMQ_NAMESRV 环境变量 |
| backend/bank-notification/pom.xml | Modify | 显式添加 rocketmq-spring-boot-starter |
| backend/bank-account/pom.xml | Modify | 显式添加 rocketmq-spring-boot-starter |
| backend/bank-notification/src/main/resources/application.yml | Modify | 添加 rocketmq 消费者配置 |

---

## Step 2 — 工作流回调消费者

**交付物**: bank-account 监听 WORKFLOW_COMPLETED 事件，触发业务回调

### 2.1 新建 WorkflowCallbackConsumer

```java
// bank-account/.../consumer/WorkflowCallbackConsumer.java
@Component
@RocketMQMessageListener(
    topic = "WORKFLOW_COMPLETED",
    consumerGroup = "account-workflow-callback-group"
)
public class WorkflowCallbackConsumer implements RocketMQListener<String> {

    @Override
    public void onMessage(String message) {
        Map<String,Object> payload = JSON.parseObject(message);
        String bizType = (String) payload.get("bizType");
        String bizId   = (String) payload.get("bizId");
        String state   = (String) payload.get("state");

        // 幂等检查
        String idempotencyKey = bizType + ":" + bizId + ":" + state;
        if (idempotencyService.check("WORKFLOW_CALLBACK", idempotencyKey) != null) return;

        switch (bizType) {
            case "LOAN":
                if ("APPROVED".equals(state)) loanService.onApproved(bizId);
                else if ("REJECTED".equals(state)) loanService.onRejected(bizId);
                break;
            case "CREDIT_CARD":
                if ("APPROVED".equals(state)) creditCardService.onApproved(bizId);
                else if ("REJECTED".equals(state)) creditCardService.onRejected(bizId);
                break;
            case "TRANSFER":
                if ("APPROVED".equals(state)) transferService.onApproved(bizId);
                else if ("REJECTED".equals(state)) transferService.onRejected(bizId);
                break;
        }

        idempotencyService.store("WORKFLOW_CALLBACK", idempotencyKey, "DONE");
    }
}
```

### 2.2 在 Service 中添加回调方法

```java
// LoanServiceImpl 新增方法
public void onApproved(String loanNo) {
    Loan loan = loanMapper.selectByLoanNo(loanNo);
    loan.setStatus(2);  // 放款中
    loan.setApproveDate(LocalDate.now());
    loanMapper.updateById(loan);

    // 生成还款计划（如果还没生成）
    repaymentPlanService.generateIfAbsent(loan);

    // 放款：贷款金额入账到用户活期账户
    accountService.credit(loan.getUserId(), loan.getAmount(), "LOAN_DISBURSEMENT", loanNo);

    // 发射域事件（Step 3 实现）
    outboxRepository.save("LOAN", loanNo, "LOAN_APPROVED", Map.of(
        "userId", loan.getUserId(),
        "loanNo", loanNo,
        "amount", loan.getAmount(),
        "rate", loan.getRate()
    ));
}

// CreditCardServiceImpl 新增方法
public void onApproved(String cardId) {
    CreditCard card = creditCardMapper.selectById(Long.parseLong(cardId));
    card.setStatus(2);  // 正常（激活）
    card.setApproveDate(LocalDate.now());
    creditCardMapper.updateById(card);

    outboxRepository.save("CREDIT_CARD", cardId, "CARD_APPROVED", Map.of(
        "userId", card.getUserId(),
        "cardNo", card.getCardNo(),
        "cardType", card.getCardType(),
        "creditLimit", card.getCreditLimit()
    ));
}
```

### 关键文件

| 文件 | 操作 | 描述 |
|------|------|------|
| bank-account/.../consumer/WorkflowCallbackConsumer.java | Create | WORKFLOW_COMPLETED 消费者 |
| bank-account/.../service/impl/LoanServiceImpl.java | Modify | 添加 onApproved/onRejected |
| bank-account/.../service/impl/CreditCardServiceImpl.java | Modify | 添加 onApproved/onRejected |
| bank-account/.../service/impl/TransferServiceImpl.java | Modify | 添加 onApproved/onRejected |

---

## Step 3 — 域事件发射

**交付物**: 所有关键业务操作完成后发射域事件到 outbox

### 3.1 TransferServiceImpl 发射 TRANSFER_SUCCESS

```java
// transfer() 方法末尾，return txNo 之前:
outboxRepository.save("TRANSFER", txNo, "TRANSFER_SUCCESS", Map.of(
    "userId", userId,
    "txNo", txNo,
    "fromAccount", request.getFromAccountId(),
    "toAccount", request.getToAccount(),
    "amount", request.getAmount(),
    "payeeName", payeeName  // 如果有
));
```

### 3.2 其他业务方法发射域事件

```
LoanServiceImpl.apply()     → LOAN_SUBMITTED
LoanServiceImpl.repay()     → LOAN_REPAID
DepositServiceImpl.create() → DEPOSIT_CREATED
DepositServiceImpl.withdraw() → DEPOSIT_WITHDRAWN
CreditCardServiceImpl.apply() → CARD_SUBMITTED
CreditCardServiceImpl.repay() → CARD_REPAID
FinanceServiceImpl.buy()     → FINANCE_PURCHASED
FinanceServiceImpl.redeem()  → FINANCE_REDEEMED
```

### 3.3 注入 OutboxRepository

所有 ServiceImpl 需要注入 `OutboxRepository`（来自 bank-common）。

### 关键文件

| 文件 | 操作 | 描述 |
|------|------|------|
| bank-account/.../service/impl/TransferServiceImpl.java | Modify | 注入 OutboxRepository + 发射 TRANSFER_SUCCESS |
| bank-account/.../service/impl/LoanServiceImpl.java | Modify | 发射 LOAN_SUBMITTED / LOAN_REPAID |
| bank-account/.../service/impl/DepositServiceImpl.java | Modify | 发射 DEPOSIT_CREATED / DEPOSIT_WITHDRAWN |
| bank-account/.../service/impl/CreditCardServiceImpl.java | Modify | 发射 CARD_SUBMITTED / CARD_REPAID |
| bank-account/.../service/impl/FinanceServiceImpl.java | Modify | 发射 FINANCE_PURCHASED / FINANCE_REDEEMED |

---

## Step 4 — 通知 MQ 消费者

**交付物**: bank-notification 消费域事件，自动发送站内信

### 4.1 新建 NotificationEventConsumer

```java
// bank-notification/.../consumer/NotificationEventConsumer.java
// 为每类域事件创建独立监听器（匹配 RocketMQ 注解模型）

@Component
@RocketMQMessageListener(
    topic = "TRANSFER_SUCCESS",
    consumerGroup = "notification-transfer-group"
)
public class TransferSuccessConsumer implements RocketMQListener<String> {
    @Autowired private InAppNotificationService notificationService;

    @Override
    public void onMessage(String message) {
        Map<String,Object> payload = JSON.parseObject(message);
        Long userId = ((Number) payload.get("userId")).longValue();
        notificationService.send(userId, "TRANSFER_SUCCESS", Map.of(
            "txNo", String.valueOf(payload.get("txNo")),
            "amount", String.valueOf(payload.get("amount")),
            "payeeName", String.valueOf(payload.getOrDefault("payeeName", ""))
        ));
    }
}

// 同样为 LOAN_SUBMITTED, LOAN_APPROVED, CARD_APPROVED, BILL_GENERATED 等创建消费者
// 或者用一个路由器模式:
```

### 4.2 路由器模式（推荐，减少类数量）

```java
// 创建一个共享基类或通用分发器
@Component
public class NotificationEventRouter {
    @Autowired private InAppNotificationService notificationService;

    // 事件类型 → 模板代码映射
    private static final Map<String, String> EVENT_TEMPLATE_MAP = Map.of(
        "TRANSFER_SUCCESS", "TRANSFER_SUCCESS",
        "LOAN_SUBMITTED", "LOAN_SUBMITTED",
        "LOAN_APPROVED", "LOAN_APPROVED",
        "LOAN_REJECTED", "LOAN_REJECTED",
        "CARD_APPROVED", "CARD_APPROVED",
        "BILL_GENERATED", "BILL_GENERATED"
    );

    public void dispatch(String eventType, String messageBody) {
        String templateCode = EVENT_TEMPLATE_MAP.get(eventType);
        if (templateCode == null) return;

        Map<String,Object> payload = JSON.parseObject(messageBody);
        Long userId = ((Number) payload.get("userId")).longValue();

        // 将 payload 转为 Map<String,String> 供模板渲染
        Map<String,String> params = new HashMap<>();
        payload.forEach((k, v) -> { if (v != null) params.put(k, v.toString()); });

        notificationService.send(userId, templateCode, params);
    }
}

// 各 topic 的消费者直接委托给 router:
@Component
@RocketMQMessageListener(topic = "TRANSFER_SUCCESS", consumerGroup = "notification-transfer-group")
public class TransferSuccessConsumer implements RocketMQListener<String> {
    @Autowired private NotificationEventRouter router;
    @Override
    public void onMessage(String msg) { router.dispatch("TRANSFER_SUCCESS", msg); }
}
```

### 关键文件

| 文件 | 操作 | 描述 |
|------|------|------|
| bank-notification/.../consumer/NotificationEventRouter.java | Create | 通知分发路由器 |
| bank-notification/.../consumer/TransferSuccessConsumer.java | Create | TRANSFER_SUCCESS 监听 |
| bank-notification/.../consumer/LoanEventConsumer.java | Create | LOAN_* 监听 |
| bank-notification/.../consumer/CardEventConsumer.java | Create | CARD_* 监听 |
| bank-notification/.../consumer/BillEventConsumer.java | Create | BILL_GENERATED 监听 |
| bank-notification/pom.xml | Modify | 确认 rocketmq-spring-boot-starter |
| bank-notification/application.yml | Modify | 添加 rocketmq consumer 配置 |

---

## Step 5 — 风控集成 (OpenFeign)

**交付物**: bank-account 调用 bank-risk 进行前置风控检查

### 5.1 添加 OpenFeign 依赖

```xml
<!-- bank-account/pom.xml -->
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-openfeign</artifactId>
</dependency>
```

### 5.2 Feign Client 定义

```java
// bank-account/.../client/RiskServiceClient.java
@FeignClient(
    name = "bank-risk",
    url = "${service.risk.url:http://localhost:8086}",
    fallbackFactory = RiskServiceFallbackFactory.class
)
public interface RiskServiceClient {
    @PostMapping("/api/v1/risk/evaluate")
    Result<RiskEvaluateResponse> evaluate(@RequestBody RiskEvaluateRequest request);
}

// DTO (可共享或在 bank-account 中定义副本)
@Data
public class RiskEvaluateRequest {
    private String requestId;
    private String bizType;    // "TRANSFER" / "LOAN" / "CREDIT_CARD"
    private String bizId;
    private Long userId;
    private BigDecimal amount;
    private String channel;
    private String ipAddress;
    private String deviceFingerprint;
}

@Data
public class RiskEvaluateResponse {
    private Long decisionId;
    private String decision;      // "PASS" / "REJECT" / "REVIEW"
    private BigDecimal score;
    private List<String> matchedRules;
}
```

### 5.3 降级工厂（风控不可用时 fail-closed）

```java
// bank-account/.../client/RiskServiceFallbackFactory.java
@Component
public class RiskServiceFallbackFactory implements FallbackFactory<RiskServiceClient> {
    @Override
    public RiskServiceClient create(Throwable cause) {
        return request -> {
            // Fail-closed: 资金操作时风控不可用 → 拒绝或挂起
            RiskEvaluateResponse response = new RiskEvaluateResponse();
            response.setDecision("REVIEW");  // 降级到人工审核
            response.setMatchedRules(List.of("RISK_SERVICE_UNAVAILABLE"));
            return Result.success(response);
        };
    }
}
```

### 5.4 集成到 TransferServiceImpl

```java
// TransferServiceImpl.transfer() 改造
public String transfer(Long userId, TransferRequest request) {
    // 1. 风控前置检查 (在获取行锁之前！)
    RiskEvaluateRequest riskReq = new RiskEvaluateRequest();
    riskReq.setRequestId(UUID.randomUUID().toString());
    riskReq.setBizType("TRANSFER");
    riskReq.setUserId(userId);
    riskReq.setAmount(request.getAmount());

    Result<RiskEvaluateResponse> riskResult = riskServiceClient.evaluate(riskReq);
    RiskEvaluateResponse riskDecision = riskResult.getData();

    if ("REJECT".equals(riskDecision.getDecision())) {
        throw new BizException(ResultCode.TRANSFER_RISK_REJECTED);
    }
    if ("REVIEW".equals(riskDecision.getDecision())) {
        // 创建待审核转账记录 + 启动工作流（Step 6）
        return createPendingTransfer(userId, request, riskDecision);
    }

    // 2. PASS → 正常执行原有转账逻辑
    // ... (原有的悲观锁 + 扣款 + 入账逻辑)

    // 3. 发射域事件
    outboxRepository.save("TRANSFER", txNo, "TRANSFER_SUCCESS", ...);
    return txNo;
}
```

### 5.5 集成到 LoanServiceImpl 和 CreditCardServiceImpl

```java
// LoanServiceImpl.apply() 改造
public Long apply(Long userId, LoanApplyRequest request) {
    // 1. 风控检查
    RiskEvaluateResponse riskDecision = riskCheck("LOAN", userId, request.getAmount());

    if ("REJECT".equals(riskDecision.getDecision())) {
        throw new BizException(ResultCode.LOAN_RISK_REJECTED);
    }

    // 2. 创建贷款记录 (status=PENDING_REVIEW)
    Loan loan = createLoan(userId, request, riskDecision.getDecisionId());

    // 3. 通过 outbox 异步启动工作流（Step 6）
    outboxRepository.save("LOAN", loan.getLoanNo(), "WORKFLOW_START_REQUEST", Map.of(
        "definitionName", "LOAN_APPROVAL",
        "bizType", "LOAN",
        "bizId", loan.getLoanNo(),
        "initiatorId", userId
    ));

    // 4. 发射域事件
    outboxRepository.save("LOAN", loan.getLoanNo(), "LOAN_SUBMITTED", Map.of(...));

    return loan.getId();
}
```

### 5.6 启用 Feign 和 CircuitBreaker

```java
// AccountApplication.java
@EnableFeignClients(basePackages = "com.onlinebank.account.client")
```

```yaml
# bank-account/application.yml
service:
  risk:
    url: ${SERVICE_RISK_URL:http://localhost:8086}
  workflow:
    url: ${SERVICE_WORKFLOW_URL:http://localhost:8084}

spring.cloud.openfeign.circuitbreaker.enabled: true

resilience4j.circuitbreaker:
  instances:
    bank-risk:
      slidingWindowSize: 10
      failureRateThreshold: 50
      waitDurationInOpenState: 30s
```

### 关键文件

| 文件 | 操作 | 描述 |
|------|------|------|
| bank-account/pom.xml | Modify | 添加 spring-cloud-starter-openfeign |
| bank-account/.../client/RiskServiceClient.java | Create | 风控 Feign Client |
| bank-account/.../client/RiskServiceFallbackFactory.java | Create | 降级工厂 |
| bank-account/.../client/dto/RiskEvaluateRequest.java | Create | 请求 DTO |
| bank-account/.../client/dto/RiskEvaluateResponse.java | Create | 响应 DTO |
| bank-account/.../AccountApplication.java | Modify | @EnableFeignClients |
| bank-account/.../service/impl/TransferServiceImpl.java | Modify | 风控前置 + 条件分支 |
| bank-account/.../service/impl/LoanServiceImpl.java | Modify | 风控前置 |
| bank-account/.../service/impl/CreditCardServiceImpl.java | Modify | 风控前置 |
| bank-account/application.yml | Modify | 服务 URL + CircuitBreaker |
| docker/docker-compose.yml | Modify | 添加 SERVICE_RISK_URL 环境变量 |

---

## Step 6 — 工作流启动集成 (Outbox 异步)

**交付物**: 贷款/信用卡/大额转账通过 outbox 异步启动审批流程

### 6.1 工作流启动消费者（在 bank-workflow 或独立组件中）

```java
// bank-workflow/.../consumer/WorkflowStartConsumer.java
@Component
@RocketMQMessageListener(
    topic = "WORKFLOW_START_REQUEST",
    consumerGroup = "workflow-start-group"
)
public class WorkflowStartConsumer implements RocketMQListener<String> {
    @Autowired private WorkflowEngine workflowEngine;

    @Override
    public void onMessage(String message) {
        Map<String,Object> payload = JSON.parseObject(message);
        String definitionName = (String) payload.get("definitionName");
        String bizType = (String) payload.get("bizType");
        String bizId = (String) payload.get("bizId");
        Long initiatorId = ((Number) payload.get("initiatorId")).longValue();

        // 幂等: 检查是否已有此 bizType+bizId 的活跃实例
        if (workflowEngine.hasActiveInstance(bizType, bizId)) return;

        workflowEngine.startWorkflow(definitionName, bizType, bizId, initiatorId);
    }
}
```

### 6.2 bank-workflow 添加 MQ 依赖和配置

```xml
<!-- bank-workflow/pom.xml -->
<dependency>
    <groupId>org.apache.rocketmq</groupId>
    <artifactId>rocketmq-spring-boot-starter</artifactId>
    <version>2.3.1</version>
</dependency>
```

```yaml
# bank-workflow/application.yml
rocketmq:
  name-server: ${ROCKETMQ_NAMESRV:localhost:19876}
  consumer:
    group: workflow-consumer-group
```

### 6.3 工作流引擎添加幂等检查方法

```java
// WorkflowEngine 接口新增
boolean hasActiveInstance(String bizType, String bizId);

// WorkflowEngineImpl 实现
public boolean hasActiveInstance(String bizType, String bizId) {
    return workflowInstanceMapper.selectCount(
        new LambdaQueryWrapper<WorkflowInstance>()
            .eq(WorkflowInstance::getBizType, bizType)
            .eq(WorkflowInstance::getBizId, bizId)
            .eq(WorkflowInstance::getStatus, STATUS_ACTIVE)
    ) > 0;
}
```

### 关键文件

| 文件 | 操作 | 描述 |
|------|------|------|
| bank-workflow/.../consumer/WorkflowStartConsumer.java | Create | WORKFLOW_START_REQUEST 消费者 |
| bank-workflow/pom.xml | Modify | 添加 rocketmq-spring-boot-starter |
| bank-workflow/application.yml | Modify | 添加 rocketmq 配置 |
| bank-workflow/.../service/WorkflowEngine.java | Modify | 添加 hasActiveInstance 方法 |
| bank-workflow/.../service/impl/WorkflowEngineImpl.java | Modify | 实现 hasActiveInstance |

---

## Step 7 — Saga 步骤处理器

**交付物**: 3 种 Saga 类型的完整处理器实现

### 7.1 bank-account 中的 Saga 步骤处理器

```java
// 跨行转账 Saga: DEBIT_SOURCE_ACCOUNT 步骤
@Component
@RocketMQMessageListener(topic = "saga.transfer.debit", consumerGroup = "saga-transfer-debit-group")
public class TransferDebitStepHandler implements RocketMQListener<String>, SagaEventListener {
    @Override public String sagaType() { return "CROSS_SERVICE_TRANSFER"; }
    @Override public String stepName() { return "DEBIT_SOURCE_ACCOUNT"; }

    @Override
    public Map<String,Object> execute(Long sagaInstanceId, Integer stepOrder, Map<String,Object> payload) {
        Long accountId = ((Number) payload.get("fromAccountId")).longValue();
        BigDecimal amount = new BigDecimal(payload.get("amount").toString());

        // 扣款（原子 SQL）
        int rows = accountMapper.deductBalance(accountId, amount);
        if (rows == 0) throw new BizException("INSUFFICIENT_BALANCE");

        return Map.of("debitedAccountId", accountId, "amount", amount);
    }

    @Override
    public Map<String,Object> compensate(Long sagaInstanceId, Integer stepOrder, Map<String,Object> payload) {
        // 退款补偿
        Long accountId = ((Number) payload.get("debitedAccountId")).longValue();
        BigDecimal amount = new BigDecimal(payload.get("amount").toString());
        accountMapper.creditBalance(accountId, amount);
        return Map.of("compensated", true);
    }

    @Override
    public void onMessage(String message) {
        // 由 SagaCoordinator 的 outbox 发出 → 消费后调用 execute 或 compensate
        sagaStepDispatcher.dispatch(this, message);
    }
}
```

### 7.2 bank-ledger 中的 Saga 步骤处理器

```java
// CREATE_LEDGER_ENTRY 步骤
@Component
@RocketMQMessageListener(topic = "saga.ledger.post", consumerGroup = "saga-ledger-post-group")
public class LedgerPostStepHandler implements RocketMQListener<String>, SagaEventListener {
    @Override public String sagaType() { return "*"; } // 通用
    @Override public String stepName() { return "CREATE_LEDGER_ENTRY"; }

    @Override
    public Map<String,Object> execute(Long sagaInstanceId, Integer stepOrder, Map<String,Object> payload) {
        String bizType = (String) payload.get("bizType");
        String bizId = (String) payload.get("bizId");
        // 调用 LedgerService.post() 创建会计分录
        ledgerService.postByPolicy(bizType, bizId, payload);
        return Map.of("journalId", journalId);
    }

    @Override
    public Map<String,Object> compensate(Long sagaInstanceId, Integer stepOrder, Map<String,Object> payload) {
        // 冲销分录
        Long journalId = ((Number) payload.get("journalId")).longValue();
        ledgerService.reverse(journalId, "SAGA_COMPENSATION");
        return Map.of("reversed", true);
    }
}
```

### 7.3 Saga 步骤分发器（bank-common）

```java
// bank-common/.../saga/SagaStepDispatcher.java
@Component
public class SagaStepDispatcher {
    @Autowired private SagaCoordinator sagaCoordinator;

    public void dispatch(SagaEventListener handler, String message) {
        Map<String,Object> envelope = JSON.parseObject(message);
        Long sagaInstanceId = ((Number) envelope.get("sagaInstanceId")).longValue();
        Integer stepOrder = ((Number) envelope.get("stepOrder")).intValue();
        String action = (String) envelope.get("action"); // "EXECUTE" or "COMPENSATE"
        Map<String,Object> payload = (Map<String,Object>) envelope.get("payload");

        try {
            Map<String,Object> result;
            if ("COMPENSATE".equals(action)) {
                result = handler.compensate(sagaInstanceId, stepOrder, payload);
            } else {
                result = handler.execute(sagaInstanceId, stepOrder, payload);
                sagaCoordinator.onStepCompleted(sagaInstanceId, stepOrder, result);
            }
        } catch (Exception e) {
            sagaCoordinator.onStepFailed(sagaInstanceId, stepOrder, e.getMessage());
        }
    }
}
```

### 关键文件

| 文件 | 操作 | 描述 |
|------|------|------|
| bank-common/.../saga/SagaStepDispatcher.java | Create | 通用步骤分发 |
| bank-account/.../saga/TransferDebitStepHandler.java | Create | 转账扣款步骤 |
| bank-account/.../saga/TransferCreditStepHandler.java | Create | 转账入账步骤 |
| bank-account/.../saga/LoanDisbursementHandler.java | Create | 贷款放款步骤 |
| bank-account/.../saga/LoanRepaymentHandler.java | Create | 贷款还款步骤 |
| bank-ledger/.../saga/LedgerPostStepHandler.java | Create | 记账步骤 |
| bank-ledger/pom.xml | Modify | 添加 rocketmq-spring-boot-starter |
| bank-ledger/application.yml | Modify | 添加 rocketmq consumer 配置 |

---

## Step 8 — 前端适配（Gemini 方案）

**交付物**: 前端反映新的审批流程、风控结果和通知系统

### 8.1 共享组件

```typescript
// frontend/src/components/WorkflowStatusTag.tsx — 新建
// 将状态码映射为 Ant Design Tag 颜色
const STATUS_MAP = {
  PENDING_REVIEW: { color: 'processing', label: t('workflow.status.PENDING_REVIEW') },
  RISK_CHECK:     { color: 'warning',    label: t('workflow.status.RISK_CHECK') },
  MANAGER_REVIEW: { color: 'purple',     label: t('workflow.status.MANAGER_REVIEW') },
  APPROVED:       { color: 'success',    label: t('workflow.status.APPROVED') },
  REJECTED:       { color: 'error',      label: t('workflow.status.REJECTED') },
};

// frontend/src/components/WorkflowTimeline.tsx — 新建
// 审批进度时间线 (Ant Design Timeline 组件)

// frontend/src/components/NotificationBell.tsx — 新建
// Header 通知铃铛 + Popover 下拉列表 + 未读计数 Badge
```

### 8.2 贷款/信用卡申请结果页改造

```
LoanApply.tsx:
  提交成功后 → 不再显示简单的 ✓ 成功
  → 显示 Result(status="info") + WorkflowTimeline(steps=["已提交","风控审核","经理审批","结果"])
  → 显示: "您的贷款申请已提交，正在审核中"

CardApply.tsx:
  同样改造
```

### 8.3 转账页风控响应处理

```
Transfer.tsx:
  提交后根据 response.riskDecision.decision:
    PASS → 显示成功 + 交易号
    REVIEW → 显示 Modal(type="warning"): "您的转账已提交人工审核，预计24小时内处理"
    REJECT → 显示 Modal(type="error"): "转账被风控拒绝" + 友好原因
```

### 8.4 通知系统

```
MainLayout.tsx Header:
  添加 NotificationBell 组件 (轮询 /api/v1/notification/unread-count 每30s)
  点击展开 Popover: 最近5条未读 + "查看全部"链接

新增路由 /notifications:
  NotificationList 页面 (分页 + 已读/未读筛选 + 一键全部已读)
```

### 8.5 API 层新增

```typescript
// frontend/src/api/notification.ts — 新建
export const getUnreadCount = () => request.get('/notification/unread-count');
export const getUnread = (page: number) => request.get('/notification/unread', { params: { page } });
export const getAll = (page: number) => request.get('/notification/list', { params: { page } });
export const markRead = (id: number) => request.post(`/notification/${id}/read`);
export const markAllRead = () => request.post('/notification/read-all');
```

### 8.6 i18n 新增键

```json
// zh-CN.json 新增
{
  "workflow.status.PENDING_REVIEW": "审核中",
  "workflow.status.RISK_CHECK": "风控审核",
  "workflow.status.MANAGER_REVIEW": "经理审批",
  "workflow.status.APPROVED": "已通过",
  "workflow.status.REJECTED": "已拒绝",
  "risk.decision.REVIEW": "您的操作需要人工审核，请耐心等待",
  "risk.decision.REJECT": "操作被风控系统拒绝",
  "notification.title": "通知中心",
  "notification.markAllRead": "全部已读",
  "notification.empty": "暂无通知"
}
```

### 关键文件

| 文件 | 操作 | 描述 |
|------|------|------|
| frontend/src/components/WorkflowStatusTag.tsx | Create | 状态标签组件 |
| frontend/src/components/WorkflowTimeline.tsx | Create | 审批时间线组件 |
| frontend/src/components/NotificationBell.tsx | Create | 通知铃铛组件 |
| frontend/src/api/notification.ts | Create | 通知 API |
| frontend/src/pages/notification/NotificationList.tsx | Create | 通知列表页 |
| frontend/src/pages/loan/LoanApply.tsx | Modify | 审批中结果 |
| frontend/src/pages/creditCard/CardApply.tsx | Modify | 审批中结果 |
| frontend/src/pages/transfer/Transfer.tsx | Modify | 风控结果处理 |
| frontend/src/pages/loan/LoanList.tsx | Modify | 新状态标签 |
| frontend/src/pages/creditCard/CardList.tsx | Modify | 新状态标签 |
| frontend/src/layouts/MainLayout.tsx | Modify | 添加 NotificationBell |
| frontend/src/router/index.tsx | Modify | 添加 /notifications 路由 |
| frontend/src/i18n/locales/zh-CN.json | Modify | 新增翻译键 |
| frontend/src/i18n/locales/en-US.json | Modify | 新增翻译键 |

---

## 实施依赖关系

```
Step 1: MQ 管道修复 ─────────────────────────┐
                                               │
Step 2: 工作流回调消费者 ◄─── Step 1           │
Step 3: 域事件发射 ◄─── Step 1                 │
                                               │
Step 4: 通知消费者 ◄─── Step 1 + Step 3        │
Step 5: 风控集成 (独立, 仅需 OpenFeign)        │
                                               │
Step 6: 工作流启动集成 ◄─── Step 1 + Step 2    │
Step 7: Saga 步骤处理器 ◄─── Step 1 + Step 3   │
                                               │
Step 8: 前端适配 ◄─── Step 5 + Step 6          │
```

**可并行的组**:
- Step 2 + Step 3 + Step 5 可在 Step 1 完成后并行
- Step 4 + Step 6 可在 Step 3 完成后并行
- Step 7 + Step 8 可并行（Saga 对前端透明）

---

## 风险与缓解

| 风险 | 缓解措施 |
|------|---------|
| RocketMQ 消息丢失 | Outbox 保证至少一次投递 + 消费端幂等 |
| 风控服务不可用 | OpenFeign CircuitBreaker + FallbackFactory(降级到 REVIEW) |
| 工作流启动失败 | Outbox 重试机制（指数退避, 最多 16 次） |
| Saga 步骤失败 | SagaCoordinator 自动触发反向补偿 |
| MQ 消费者重复消费 | IdempotencyService 去重 |
| 内部调用认证绕过 | Feign 拦截器注入 X-User-Type: INTERNAL 而非 ADMIN |
| 前端轮询性能 | 30s 间隔 + tab 不可见时暂停 + 可切换 SSE |

---

## SESSION_ID (for /ccg:execute use)
- CODEX_SESSION: 019cf5f7-debf-7650-825c-f1dd295ac8ed
- GEMINI_SESSION: c5c664a7-9815-4f24-a476-96f8aafa8871
