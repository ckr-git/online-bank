# 数据库设计文档

## 1. 设计规范

### 1.1 基础规范
- 主键：雪花算法 ID（bigint）
- 删除：软删除（deleted 字段）
- 时间：created_at, updated_at
- 分表：预留 sharding_key 字段

### 1.2 命名规范
- 表名：t_模块_实体（如 t_user_info）
- 字段：小写下划线
- 索引：idx_表名_字段

---

## 2. 用户模块

### 2.1 用户表 (t_user)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键 |
| phone | varchar(11) | 手机号 |
| password | varchar(128) | 密码哈希 |
| salt | varchar(32) | 盐值 |
| status | tinyint | 1正常 2冻结 |
| deleted | tinyint | 0正常 1删除 |
| created_at | timestamp | 创建时间 |
| updated_at | timestamp | 更新时间 |

### 2.2 用户详情表 (t_user_info)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键 |
| user_id | bigint | 用户ID |
| real_name | varchar(64) | 真实姓名(加密) |
| id_card | varchar(64) | 身份证(加密) |
| id_card_hash | varchar(64) | 身份证哈希 |

---

## 3. 账户模块

### 3.1 账户表 (t_account)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键 |
| user_id | bigint | 用户ID |
| account_no | varchar(19) | 账号 |
| account_type | tinyint | 1活期 2定期 |
| balance | decimal(18,2) | 余额 |
| status | tinyint | 1正常 2冻结 |

### 3.2 交易表 (t_transaction)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键 |
| tx_no | varchar(32) | 交易流水号 |
| from_account | varchar(19) | 付款账号 |
| to_account | varchar(19) | 收款账号 |
| amount | decimal(18,2) | 金额 |
| tx_type | tinyint | 1转账 2存款 3取款 |
| status | tinyint | 1处理中 2成功 3失败 |

---

## 4. 存款模块

### 4.1 定期存款表 (t_deposit)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键 |
| user_id | bigint | 用户ID |
| account_id | bigint | 账户ID |
| amount | decimal(18,2) | 本金 |
| rate | decimal(6,4) | 利率 |
| term | int | 期限(月) |
| start_date | date | 起息日 |
| end_date | date | 到期日 |

---

## 5. 贷款模块

### 5.1 贷款表 (t_loan)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键 |
| user_id | bigint | 用户ID |
| loan_no | varchar(32) | 贷款编号 |
| amount | decimal(18,2) | 贷款金额 |
| rate | decimal(6,4) | 年利率 |
| term | int | 期限(月) |
| status | tinyint | 1审核中 2放款 3结清 |

### 5.2 还款计划表 (t_repayment_plan)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键 |
| loan_id | bigint | 贷款ID |
| period | int | 期数 |
| principal | decimal(18,2) | 本金 |
| interest | decimal(18,2) | 利息 |
| due_date | date | 应还日期 |
| status | tinyint | 1待还 2已还 |

---

## 6. 索引设计

| 表 | 索引 | 字段 |
|------|------|------|
| t_user | idx_phone | phone |
| t_account | idx_user_id | user_id |
| t_account | idx_account_no | account_no |
| t_transaction | idx_tx_no | tx_no |
| t_transaction | idx_from | from_account |
