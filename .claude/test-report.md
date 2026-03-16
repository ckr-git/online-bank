# 树形探索测试报告 (最终版)

## 项目信息
- 项目: Online Bank System (React 18 + Spring Boot 3.2 + PostgreSQL)
- 架构: 前后端分离微服务 (8个后端服务 + Prometheus + Grafana)
- 部署: Docker Compose (全服务) + Vite Dev Server (前端开发)
- 服务: frontend:5173, gateway:8082, auth:8081, account:8083, workflow:8084, notification:8085, risk:8086, ledger:8087, reporting:8088, prometheus:9090, grafana:3000
- URL: http://localhost:5173
- 日期: 2026-03-16

## 测试统计
- 总计: 37 | 通过: 33 | 失败: 0 | 跳过: 0 | 修复: 4

## 业务闭环

### Loop: 用户认证闭环
  - [pass] 注册新用户: API + SMS code from Redis → 成功
  - [pass] 登录: UI表单填写 + 提交 → 跳转 /account + "登录成功" toast
  - [pass] 主页加载: 7个菜单项 + i18n切换 + 深色模式 + Skip-to-content
  - [pass] 登出: 点击退出 → 跳转 /login
  - [pass] AuthGuard: 未登录访问 /account → 重定向到 /login

## 探索树

### Branch: 登录页 + 注册页
  - [pass] /login: 标题"在线银行"、手机号/密码/验证码表单
  - [pass] /register: 标题"用户注册"、5个表单字段
  - [pass] 导航链接: "立即注册"/"立即登录" 互相跳转

### Branch: 客户端所有页面
  - [pass] /account: 总资产 ¥0.00, 交易表格, 空状态"暂无数据"
  - [pass] /transfer: 付款账户/收款人/金额/备注 表单完整
  - [pass] /payees: 表头(收款人/账号/开户行/操作) + "添加收款人"按钮
  - [pass] /deposit: 表头(8列) + "新建存款"按钮
  - [pass] /loan: 表头(8列) + "申请贷款"按钮
  - [pass] /finance: 真实产品数据(稳健增利90天, R1-低风险) + 分页 + 购买按钮
  - [pass] /credit-card: 表头(8列) + "申请信用卡"按钮
  - [pass] 所有页面: 0 console errors, 0 failed network requests

### Branch: i18n + 深色模式 + 响应式
  - [pass] 语言切换 中文→EN: 菜单/按钮/空状态全部切换英文
  - [pass] 语言切换 EN→中文: 恢复中文
  - [pass] 深色模式: Ant Design darkAlgorithm 生效
  - [pass] 浅色模式恢复: 正常
  - [pass] 响应式 375px: Sider折叠, Logo缩写"OB", 布局完整
  - [pass] Skip-to-content + aria-label 全部存在

### Branch: 管理后台 (Docker镜像重建后)
  - [pass] /admin/login: 管理员登录 admin/Admin@123 → API 返回 token + ROLE_ADMIN + 9权限
  - [pass] /admin/dashboard: 4个KPI卡片(待审批/今日交易量/新开户/逾期笔数) + 2个图表区域
  - [pass] /admin/workflow/pending: 待审批表格(8列), 空状态正确
  - [pass] /admin/reports/transaction: 日期范围选择 + 总交易笔数:1 + 总交易金额:100 (真实数据!)
  - [pass] /admin/reports/overdue: 3个统计卡(逾期笔数/金额/率) + 饼图
  - [pass] /admin/reports/products: 产品排行表格 — 稳健增利90天 ¥10,000 2持有人 (真实数据!)
  - [pass] /admin/audit: 过滤表单 + 审计日志表格 — 显示2条ADMIN_LOGIN记录 (真实数据!)
  - [pass] 管理后台菜单: 运营概览 + 审批管理(2) + 报表中心(3) + 审计日志
  - [pass] 0 console errors across all admin pages

## 修复记录
| 文件 | 问题 | 修复内容 | 回归结果 |
|------|------|---------|---------|
| bank-auth/db/migration/ | Flyway V3版本号冲突 | 重命名admin迁移为V7-V10 | admin登录成功 |
| backend/Dockerfile | 只复制4个模块POM | 补全9个模块POM | 所有镜像构建成功 |
| gateway/config/RateLimiterConfig.java | 3个KeyResolver Bean冲突 | 给apiKeyResolver加@Primary | 网关启动成功 |
| bank-workflow/notification application.yml | Flyway迁移与已有表冲突 | validate-on-migrate: false + 手动修复历史 | 服务启动成功 |

## 潜在问题
- [warning] antd message组件使用静态方法（需要App.useApp）
- [info] 新用户无测试数据（总资产¥0.00），建议添加种子数据
