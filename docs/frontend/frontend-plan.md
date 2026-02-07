# 前端计划文档

## 1. 技术栈

| 类别 | 技术 | 版本 |
|------|------|------|
| 框架 | React | 18.x |
| 语言 | TypeScript | 5.x |
| 构建 | Vite | 5.x |
| 状态管理 | Zustand | 4.x |
| 路由 | React Router | 6.x |
| UI组件 | Ant Design | 5.x |
| HTTP | Axios | 1.x |
| 表单 | React Hook Form | 7.x |
| 图表 | ECharts | 5.x |

---

## 2. 项目结构

```
frontend/
├── public/
├── src/
│   ├── api/              # API 接口
│   ├── assets/           # 静态资源
│   ├── components/       # 公共组件
│   ├── hooks/            # 自定义 Hooks
│   ├── layouts/          # 布局组件
│   ├── pages/            # 页面组件
│   ├── router/           # 路由配置
│   ├── stores/           # 状态管理
│   ├── styles/           # 全局样式
│   ├── types/            # 类型定义
│   ├── utils/            # 工具函数
│   ├── App.tsx
│   └── main.tsx
├── package.json
├── tsconfig.json
└── vite.config.ts
```

---

## 3. 页面模块

### 3.1 用户中心
| 页面 | 路由 | 功能 |
|------|------|------|
| 登录 | /login | 密码+短信/TOTP/生物识别 |
| 注册 | /register | 手机号注册+实名认证 |
| 个人中心 | /profile | 个人信息管理 |
| 安全设置 | /security | 密码修改、TOTP绑定 |

### 3.2 账户管理
| 页面 | 路由 | 功能 |
|------|------|------|
| 账户总览 | /account | 所有账户余额汇总 |
| 账户详情 | /account/:id | 单账户详情+交易明细 |
| 交易明细 | /transactions | 交易记录查询 |

### 3.3 转账汇款
| 页面 | 路由 | 功能 |
|------|------|------|
| 转账 | /transfer | 行内/跨行转账 |
| 批量转账 | /transfer/batch | 批量转账 |
| 收款人管理 | /payees | 常用收款人 |

### 3.4 存款业务
| 页面 | 路由 | 功能 |
|------|------|------|
| 定期存款 | /deposit/fixed | 定期存款办理 |
| 存款记录 | /deposit/list | 存款记录查询 |

### 3.5 贷款业务
| 页面 | 路由 | 功能 |
|------|------|------|
| 贷款申请 | /loan/apply | 贷款产品申请 |
| 贷款列表 | /loan/list | 我的贷款 |
| 还款 | /loan/repay | 贷款还款 |

### 3.6 理财产品
| 页面 | 路由 | 功能 |
|------|------|------|
| 产品列表 | /finance | 理财产品展示 |
| 产品详情 | /finance/:id | 产品详情+购买 |
| 我的理财 | /finance/mine | 持有产品列表 |

### 3.7 信用卡
| 页面 | 路由 | 功能 |
|------|------|------|
| 信用卡申请 | /credit/apply | 在线申请 |
| 账单查询 | /credit/bill | 账单明细 |
| 信用卡还款 | /credit/repay | 还款操作 |

---

## 4. 公共组件

| 组件 | 功能 |
|------|------|
| AuthGuard | 路由鉴权守卫 |
| SecondAuth | 二次验证弹窗 |
| AmountInput | 金额输入框 |
| AccountSelect | 账户选择器 |
| TransactionList | 交易列表 |
| PasswordInput | 安全密码输入 |

---

## 5. 安全设计

### 5.1 Token 管理
- JWT Token 存储于 httpOnly Cookie
- Access Token 有效期 30 分钟
- Refresh Token 有效期 7 天
- 自动刷新机制

### 5.2 XSS 防护
- 输入内容转义
- CSP 策略配置
- 禁止 innerHTML

### 5.3 会话管理
- 无操作 15 分钟自动登出
- 多标签页会话同步
- 登出时清除所有敏感数据

---

## 6. 状态管理

### 6.1 Store 划分
| Store | 职责 |
|-------|------|
| userStore | 用户信息、认证状态 |
| accountStore | 账户列表、余额 |
| transactionStore | 交易记录 |
| notificationStore | 消息通知 |

---

## 7. API 设计

### 7.1 请求封装
- 统一请求拦截器（添加 Token）
- 统一响应拦截器（错误处理）
- 请求重试机制
- 请求取消机制

### 7.2 API 模块
| 模块 | 文件 |
|------|------|
| 认证 | api/auth.ts |
| 账户 | api/account.ts |
| 转账 | api/transfer.ts |
| 存款 | api/deposit.ts |
| 贷款 | api/loan.ts |
| 理财 | api/finance.ts |
| 信用卡 | api/credit.ts |

---

## 8. Docker 部署

### 8.1 Dockerfile
```dockerfile
FROM node:20-alpine AS builder
WORKDIR /app
COPY package*.json ./
RUN npm install
COPY . .
RUN npm run build

FROM nginx:alpine
COPY --from=builder /app/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
```

### 8.2 Nginx 配置
- 静态文件服务
- SPA 路由支持（try_files）
- API 反向代理到后端服务
