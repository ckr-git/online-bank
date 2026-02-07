# 后端计划文档

## 1. 技术栈

| 类别 | 技术 | 版本 |
|------|------|------|
| 框架 | Spring Boot | 3.2.x |
| 语言 | Java | 17 |
| ORM | MyBatis Plus | 3.5.x |
| 数据库 | PostgreSQL | 16.x |
| 缓存 | Redis | 7.x |
| 消息队列 | RocketMQ | 5.x |
| 网关 | Spring Cloud Gateway | 4.x |
| 注册中心 | Nacos | 2.3.x |
| 配置中心 | Nacos | 2.3.x |
| 链路追踪 | SkyWalking | 9.x |

---

## 2. 微服务架构

### 2.1 服务划分
| 服务 | 端口 | 职责 |
|------|------|------|
| gateway-service | 8080 | API网关 |
| auth-service | 8081 | 认证授权 |
| user-service | 8082 | 用户管理 |
| account-service | 8083 | 账户管理 |
| transaction-service | 8084 | 交易处理 |
| risk-service | 8085 | 风控引擎 |
| notification-service | 8086 | 消息通知 |
| loan-service | 8087 | 贷款业务 |
| finance-service | 8088 | 理财业务 |
| credit-service | 8089 | 信用卡 |
| admin-service | 8090 | 运营后台 |

### 2.2 架构图
```
                    ┌─────────────┐
                    │   Nginx     │
                    └──────┬──────┘
                           │
                    ┌──────▼──────┐
                    │   Gateway   │
                    └──────┬──────┘
                           │
        ┌──────────────────┼──────────────────┐
        │                  │                  │
   ┌────▼────┐       ┌─────▼─────┐      ┌─────▼─────┐
   │  Auth   │       │  Account  │      │Transaction│
   └─────────┘       └───────────┘      └───────────┘
```

---

## 3. 项目结构

```
backend/
├── bank-gateway/          # 网关服务
├── bank-auth/             # 认证服务
├── bank-user/             # 用户服务
├── bank-account/          # 账户服务
├── bank-transaction/      # 交易服务
├── bank-risk/             # 风控服务
├── bank-notification/     # 通知服务
├── bank-loan/             # 贷款服务
├── bank-finance/          # 理财服务
├── bank-credit/           # 信用卡服务
├── bank-admin/            # 运营后台
├── bank-common/           # 公共模块
└── pom.xml
```

---

## 4. 数据库设计

### 4.1 用户表 (t_user)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键 |
| phone | varchar(11) | 手机号 |
| password | varchar(128) | 密码哈希 |
| id_card | varchar(18) | 身份证号(加密) |
| real_name | varchar(50) | 真实姓名(加密) |
| status | tinyint | 状态 |
| created_at | timestamp | 创建时间 |

### 4.2 账户表 (t_account)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键 |
| user_id | bigint | 用户ID |
| account_no | varchar(20) | 账号 |
| account_type | tinyint | 账户类型 |
| balance | decimal(18,2) | 余额 |
| status | tinyint | 状态 |

### 4.3 交易表 (t_transaction)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键 |
| tx_no | varchar(32) | 交易流水号 |
| from_account | varchar(20) | 付款账号 |
| to_account | varchar(20) | 收款账号 |
| amount | decimal(18,2) | 金额 |
| tx_type | tinyint | 交易类型 |
| status | tinyint | 状态 |
| created_at | timestamp | 创建时间 |

---

## 5. API 设计

### 5.1 认证接口
| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /auth/register | 用户注册 |
| POST | /auth/login | 用户登录 |
| POST | /auth/logout | 退出登录 |
| POST | /auth/refresh | 刷新Token |
| POST | /auth/sms/send | 发送验证码 |

### 5.2 账户接口
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /account/list | 账户列表 |
| GET | /account/{id} | 账户详情 |
| GET | /account/{id}/transactions | 交易明细 |

### 5.3 转账接口
| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /transfer | 发起转账 |
| POST | /transfer/batch | 批量转账 |
| GET | /transfer/{id} | 转账状态 |

---

## 6. 分布式事务

### 6.1 方案选择
采用 Seata AT 模式处理跨服务事务

### 6.2 转账事务流程
```
1. 风控校验
2. 扣款方账户扣款
3. 收款方账户入账
4. 记录交易流水
5. 发送通知
```

---

## 7. 消息队列

### 7.1 Topic 设计
| Topic | 用途 |
|-------|------|
| TRANSACTION_TOPIC | 交易消息 |
| NOTIFICATION_TOPIC | 通知消息 |
| AUDIT_TOPIC | 审计日志 |

---

## 8. 缓存设计

| Key | 用途 | 过期时间 |
|-----|------|----------|
| user:{id} | 用户信息 | 30分钟 |
| account:{id} | 账户信息 | 5分钟 |
| sms:{phone} | 验证码 | 5分钟 |

---

## 9. Docker 部署

### 9.1 Dockerfile (多模块支持)
```dockerfile
FROM maven:3.9-eclipse-temurin-17 AS builder
WORKDIR /app
COPY pom.xml .
COPY bank-common/pom.xml bank-common/
COPY bank-gateway/pom.xml bank-gateway/
COPY bank-auth/pom.xml bank-auth/
COPY bank-account/pom.xml bank-account/
RUN mvn dependency:go-offline -B
COPY . .
ARG MODULE=bank-auth
RUN mvn clean package -DskipTests -pl ${MODULE} -am

FROM eclipse-temurin:17-jre
WORKDIR /app
ARG MODULE=bank-auth
COPY --from=builder /app/${MODULE}/target/${MODULE}-1.0.0.jar app.jar
EXPOSE 8081 8083
ENTRYPOINT ["java", "-jar", "app.jar"]
```

### 9.2 Docker Compose 服务
| 服务 | 容器名 | 端口 | 说明 |
|------|--------|------|------|
| postgres | bank-postgres | 15432:5432 | PostgreSQL 数据库 |
| redis | bank-redis | 16379:6379 | Redis 缓存 |
| nacos | bank-nacos | 18848:8848 | 注册/配置中心 |
| rocketmq-namesrv | bank-rocketmq-namesrv | 19876:9876 | 消息队列 |
| bank-auth | bank-auth | 8081:8081 | 认证服务 |
| bank-account | bank-account | 8083:8083 | 账户服务 |
| frontend | bank-frontend | 8080:80 | 前端服务 |

### 9.3 环境变量
| 变量 | 说明 | 默认值 |
|------|------|--------|
| SPRING_DATASOURCE_URL | 数据库连接 | jdbc:postgresql://postgres:5432/online_bank |
| SPRING_DATASOURCE_USERNAME | 数据库用户 | bank_user |
| SPRING_DATASOURCE_PASSWORD | 数据库密码 | bank_pass_123 |
| SPRING_DATA_REDIS_HOST | Redis 主机 | redis |
| SPRING_DATA_REDIS_PORT | Redis 端口 | 6379 |
| SPRING_DATA_REDIS_PASSWORD | Redis 密码 | redis_pass_123 |

### 9.4 启动命令
```bash
# 启动所有服务
cd docker && docker-compose up -d

# 查看服务状态
docker ps

# 查看服务日志
docker logs bank-account --tail 50
```
