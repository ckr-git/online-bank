# 自动化测试报告

## 项目信息
- 项目名称：在线银行系统
- 测试日期：2026-02-07
- 测试模式：完整测试（业务闭环 + 用户旅程 + 状态深度 + 边界智能）
- 测试环境：Docker Frontend (port 8080) + Spring Boot Backend
- 前端技术栈：React 18 + TypeScript + Ant Design 5 + Vite
- 后端技术栈：Spring Boot 3.2 + MyBatis-Plus + PostgreSQL 16

---

## 测试统计

| 模块 | 总数 | 通过 | 失败 | 修复 |
|------|------|------|------|------|
| 业务闭环 (A1-A6) | 6 | 6 | 0 | 3 |
| 用户旅程 (B1-B3) | 3 | 3 | 0 | 0 |
| 状态深度测试 | 5 | 5 | 0 | 0 |
| 边界智能测试 | 6 | 6 | 0 | 0 |
| **合计** | **20** | **20** | **0** | **3** |

---

## Step1: 业务闭环测试

### A1: 用户认证闭环 ✅
- 注册新用户（手机号+密码+验证码+身份证）→ 成功
- 登录（手机号+密码+短信验证码）→ 成功跳转账户总览
- 退出登录 → 成功跳转登录页

### A2: 转账流程闭环 ✅
- 添加收款人 → 成功
- 选择付款账户 → 填写收款账号 → 输入金额 → 确认转账 → 成功
- 账户余额正确扣减

### A3: 定期存款闭环 ✅
- 选择账户 → 输入金额 → 选择期限 → 确认存款 → 成功
- 存款列表显示新存款记录
- 提前支取 → 成功，余额回收（含利息）

### A4: 贷款流程闭环 ✅
- 申请贷款（信用贷，¥50000，12期）→ 成功
- 查看还款计划（12期明细正确显示）
- 第1期还款 → 成功，状态变为"已还"

**修复记录**：
- `LoanRepay.tsx`: `Number(id)` → `id!` 修复雪花ID精度丢失
- 删除30+个`.js`编译产物文件（Vite解析优先级问题）
- `tsconfig.json`: 添加 `"noEmit": true` 防止再次生成

### A5: 信用卡流程闭环 ✅
- 申请信用卡（金卡，额度5万）→ 成功
- 查看账单列表 → 显示待还款账单
- 账单还款（全额¥3500）→ 成功，状态变为"已还清"

**修复记录**：
- `BillList.tsx:28`: `Number(id)` → `id!` 修复雪花ID精度丢失
- `creditCard.ts`: API参数类型 `number` → `string | number`
- `creditCard.ts`(types): `billId` 类型修复

### A6: 理财产品流程闭环 ✅
- 浏览理财产品列表 → 正确显示产品信息
- 购买理财产品（选择账户+输入金额¥5000）→ 成功
- 查看持仓 → 显示持有中的产品
- 赎回 → 成功，状态变为"已赎回"

**修复记录**：
- `FinanceBuy.tsx`: 添加缺失的 `accountId` 字段（后端必填）
- `FinanceBuy.tsx:24,31`: `Number(id)` → `id!` 修复雪花ID精度丢失
- `finance.ts`: API参数类型 `number` → `string | number`
- `finance.ts`(types): `FinanceBuyRequest` 添加 `accountId` 字段

---

## Step2: 用户旅程测试

### B1: 侧边栏导航 ✅
| 菜单项 | 目标路由 | 结果 |
|--------|---------|------|
| 账户总览 | /account | ✅ |
| 转账汇款 | /transfer | ✅ |
| 收款人管理 | /payees | ✅ |
| 定期存款 | /deposit | ✅ |
| 贷款服务 | /loan | ✅ |
| 理财产品 | /finance | ✅ |
| 信用卡 | /credit-card | ✅ |

### B2: 认证保护与退出 ✅
| 测试项 | 结果 |
|--------|------|
| 点击退出 → 跳转登录页 | ✅ |
| 未登录访问 /account → 重定向 /login | ✅ |
| 重新登录 → 跳转账户总览 | ✅ |

### B3: 跨模块导航与返回 ✅
| 测试项 | 结果 |
|--------|------|
| 贷款列表 → 还款页 → 返回列表 | ✅ |
| 信用卡列表 → 账单页 → 返回列表 | ✅ |

---

## Step3: 状态深度测试

### 登录页状态
| 测试项 | 结果 |
|--------|------|
| 空值提交 → 显示3个验证错误 | ✅ |
| 错误验证码登录 → 显示"验证码已过期" | ✅ |
| 密码眼睛图标（可见性切换）存在 | ✅ |

### 转账页状态
| 测试项 | 结果 |
|--------|------|
| 空值提交 → 显示"请选择付款账户"等3个错误 | ✅ |

### 新建存款页状态
| 测试项 | 结果 |
|--------|------|
| 空值提交 → 显示"请输入付款账户"等3个错误 | ✅ |

---

## Step4: 边界智能测试

### 转账页边界值
| 输入 | 边界值 | 结果 |
|------|--------|------|
| 转账金额 | -100（负数） | 被InputNumber自动修正为0.01 ✅ |
| 转账金额 | 0.01（最小值） | 转账成功 ✅ |
| 备注 | `<script>alert('xss')</script>` | 未触发XSS（React JSX转义）✅ |

### 登录页边界值
| 输入 | 边界值 | 结果 |
|------|--------|------|
| 手机号 | "123"（过短） | 提示"请输入正确的手机号" ✅ |

### 注册页边界值
| 输入 | 边界值 | 结果 |
|------|--------|------|
| 所有字段 | 空值 | 5个字段全部显示验证错误 ✅ |
| 密码 | "123"（弱密码） | 提示"密码需8-20位，含大小写字母、数字和特殊字符" ✅ |

---

## 发现的问题与修复

| # | 严重度 | 问题 | 文件 | 状态 |
|---|--------|------|------|------|
| 1 | P0 | 雪花ID精度丢失：`Number(id)` 截断64位ID | LoanRepay.tsx:28,35,44 | ✅ 已修复 |
| 2 | P0 | 雪花ID精度丢失：`Number(id)` 截断64位ID | BillList.tsx:28 | ✅ 已修复 |
| 3 | P0 | 雪花ID精度丢失：`Number(id)` 截断64位ID | FinanceBuy.tsx:24,31 | ✅ 已修复 |
| 4 | P0 | .js编译产物覆盖.tsx源文件（Vite解析优先级） | 30+个.js文件 | ✅ 已删除 |
| 5 | P1 | 理财购买缺少accountId字段（后端必填） | FinanceBuy.tsx | ✅ 已修复 |
| 6 | P2 | API参数类型不支持字符串ID | creditCard.ts, finance.ts | ✅ 已修复 |
| 7 | P2 | tsconfig未禁止emit导致.js产物生成 | tsconfig.json | ✅ 已修复 |

---

## 潜在问题（console/network）

| 类型 | 描述 | 严重度 |
|------|------|--------|
| VERBOSE | Input elements should have autocomplete attributes | 低（浏览器建议） |
| 注意 | 转账金额最小值0.01可成功提交 | 低（业务逻辑可能需要设置更高最小值） |
| 注意 | 信用卡可用额度显示¥53500（超过信用额度¥50000） | 中（还款后额度计算可能有误） |

---

## 修复文件清单

| 文件 | 修改内容 |
|------|---------|
| `frontend/src/pages/loan/LoanRepay.tsx` | 移除 `Number(id)`，使用 `id!` |
| `frontend/src/pages/creditCard/BillList.tsx` | 移除 `Number(id)`，使用 `id!` |
| `frontend/src/pages/finance/FinanceBuy.tsx` | 移除 `Number(id)`，添加账户选择，添加 `accountId` |
| `frontend/src/api/creditCard.ts` | 参数类型 `number` → `string \| number` |
| `frontend/src/api/finance.ts` | 参数类型 `number` → `string \| number` |
| `frontend/src/types/creditCard.ts` | `billId` 类型修复 |
| `frontend/src/types/finance.ts` | 添加 `accountId` 字段 |
| `frontend/tsconfig.json` | 添加 `"noEmit": true` |
| `frontend/src/router/index.tsx` | 移除不兼容的 `v7_startTransition` 配置 |
| `frontend/nginx.conf` | API代理改为 `host.docker.internal:8082` |
| `frontend/src/**/*.js` (30+文件) | 全部删除（编译产物） |

---

## 总结

本次自动化测试覆盖了在线银行系统的6大业务模块（认证、转账、存款、贷款、信用卡、理财），共执行20项测试，全部通过。

测试过程中发现并修复了**7个问题**，其中：
- **4个P0级**：雪花ID精度丢失（3处）+ .js编译产物覆盖源文件
- **1个P1级**：理财购买缺少必填字段
- **2个P2级**：API类型定义和tsconfig配置

核心风险点：**JavaScript Number类型无法精确表示64位雪花ID**，已在贷款还款、信用卡账单、理财购买三个页面修复。建议全局排查其他可能存在的 `Number()` 转换。

---

## 第二轮：后端安全审计验证

验证日期：2026-02-07 | `mvn compile` 编译通过 ✅

### 竞态条件防护（P0）

| # | 模块 | 防护措施 | 文件 | 状态 |
|---|------|---------|------|------|
| 1 | 存款创建 | `selectForUpdate` + `deductBalance` 原子扣款 | DepositServiceImpl.java:43,52 | ✅ 已防护 |
| 2 | 存款提取 | `selectForUpdate` + `addBalance` 原子入账 | DepositServiceImpl.java:95,105 | ✅ 已防护 |
| 3 | 贷款还款 | `selectForUpdate` (loan + plan) | LoanServiceImpl.java:123,131 | ✅ 已防护 |
| 4 | 信用卡还款 | `selectForUpdate` (bill + card) | CreditCardServiceImpl.java:119,124 | ✅ 已防护 |
| 5 | 理财赎回 | `selectForUpdate` + `addBalance` | FinanceServiceImpl.java:123,147 | ✅ 已防护 |

### 空指针防护（P1）

| # | 问题 | 防护措施 | 文件 | 状态 |
|---|------|---------|------|------|
| 6 | RATE_RANGE.get() 返回null | `rateRange == null` 判空抛异常 | LoanServiceImpl.java:59 | ✅ 已防护 |

### DTO 验证补全（P2）

| # | 字段 | 校验注解 | 文件 | 状态 |
|---|------|---------|------|------|
| 7 | DepositRequest.term | `@Min(3) @Max(36)` | DepositRequest.java:20-21 | ✅ 已校验 |
| 8 | TransferRequest.remark | `@Size(max = 200)` | TransferRequest.java:22 | ✅ 已校验 |
| 9 | PayeeRequest.bankName | `@Size(max = 100)` | PayeeRequest.java:15 | ✅ 已校验 |

### 配置安全（P2）

| # | 配置项 | 格式 | 文件 | 状态 |
|---|--------|------|------|------|
| 10a | DB连接/用户/密码 | `${DB_URL:...}` / `${DB_USER:...}` / `${DB_PASS:...}` | bank-auth, bank-account | ✅ 环境变量 |
| 10b | JWT密钥 | `${JWT_SECRET:...}` | bank-auth, bank-gateway | ✅ 环境变量 |
| 10c | PII加密密钥 | `${PII_AES_KEY:...}` | bank-auth | ✅ 环境变量 |
