# 在线银行系统

企业级在线银行系统，基于微服务架构，符合等保三级安全标准。

## 技术栈

| 层级 | 技术 |
|------|------|
| 前端 | React 18 + TypeScript + Vite |
| 后端 | Java 17 + Spring Boot 3.2 |
| 数据库 | PostgreSQL 16 |
| 缓存 | Redis 7 (哨兵模式) |
| 消息队列 | RocketMQ 5 |
| 注册中心 | Nacos 2.3 |
| 部署 | Docker |

## 功能模块

- 用户中心：注册、登录、多因素认证
- 账户管理：开户、查询、冻结
- 转账汇款：行内/跨行转账、批量转账
- 存款业务：活期、定期存款
- 贷款业务：申请、还款
- 理财产品：购买、赎回
- 信用卡：申请、账单、还款

## 项目结构

```
├── frontend/          # 前端项目
├── backend/           # 后端微服务
├── docker/            # Docker 配置
└── docs/              # 项目文档
```

## 快速启动

### 环境要求
- Docker 24+

### Docker 一键启动（推荐）
```bash
cd docker
docker-compose up -d
```

启动后访问：
- 前端：http://localhost:8080
- 后端 API：http://localhost:8081
- Nacos 控制台：http://localhost:18848/nacos

### 本地开发启动

#### 环境要求
- Node.js 20+
- Java 17+
- Docker 24+

#### 启动基础设施
```bash
docker-compose -f docker/docker-compose.yml up -d postgres redis nacos rocketmq-namesrv
```

#### 启动后端
```bash
cd backend
mvn spring-boot:run
```

#### 启动前端
```bash
cd frontend
npm install
npm run dev
```

## 文档

- [需求文档](docs/requirements/requirements.md)
- [前端计划](docs/frontend/frontend-plan.md)
- [后端计划](docs/backend/backend-plan.md)
- [安全文档](docs/security/security.md)
