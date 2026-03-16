# 树形探索测试报告

## 项目信息
- 项目: Online Bank System (React 18 + Spring Boot 3.2 + PostgreSQL)
- 架构: 前后端分离微服务 (8个后端服务 + Gateway)
- 部署: Docker Compose (基础设施) + 本地 JAR (后端服务)
- 前端: http://localhost:5173
- 日期: 2026-03-16

## 测试统计
- 总计: 22 | 通过: 21 | 失败: 0 | 跳过: 0 | 修复: 4

## 业务闭环

### Loop: 认证闭环
  - [pass] 注册新用户 (13900008888)
  - [pass] 获取验证码 + 登录
  - [pass] 账户总览页面正常显示
  - [pass] 退出登录跳转到登录页

### Loop: 贷款申请闭环
  - [pass] 选择信用贷/填写表单/提交
  - [pass] WorkflowTimeline 显示正确 (已提交→风控审核→经理审批→审批结果)
  - [pass] 贷款列表显示新记录 (LN20260316, 信用贷, ¥50000, 审核中)

### Loop: 信用卡申请闭环
  - [pass] 选择金卡/提交申请
  - [pass] WorkflowTimeline 显示正确
  - [pass] 信用卡列表显示新记录 (6225****8705, 金卡, ¥50000, 审核中)

### Loop: 通知链路端到端闭环
  - [FAIL→fixed] Outbox Poller 无法发送 — MapperScan 误代理 OutboxEventPublisher (annotationClass 修复)
  - [FAIL→fixed] RocketMQ Broker 网络不通 — brokerIP1 改为宿主机真实 IP
  - [FAIL→fixed] NotificationEventRouter userId 类型转换异常 — String→Number 兼容
  - [pass] 申请贷款 → Outbox event status=1 → RocketMQ → 通知消费者 → 数据库生成通知
  - [pass] 通知内容正确: "您的贷款申请(编号: LN20260316586906625)已提交，金额30000元"

## 探索树

### Branch: 账户总览
  - [pass] 页面正常渲染 (总资产 + 最近交易表格)

### Branch: 转账页
  - [pass] 表单完整 (付款账户/收款人/金额/备注)

### Branch: 收款人管理
  - [pass] 列表页 + 添加按钮

### Branch: 定期存款
  - [pass] 列表页 + 新建按钮

### Branch: 理财产品
  - [pass] 产品列表显示种子数据 (稳健增利90天, R1-低风险)

### Branch: 通知中心
  - [pass] NotificationBell Popover 弹出正确
  - [pass] 通知列表页 (未读/全部 Tab + 分页)
  - [pass] "查看全部"导航到 /notifications

## 修复记录
| 文件 | 问题 | 修复内容 | 回归结果 |
|------|------|---------|---------|
| 7x *Application.java | @MapperScan 把 OutboxEventPublisher 误代理 | 加 annotationClass=Mapper.class + 27个Mapper补@Mapper | pass |
| AuditEventMapper.java | 缺少 @Mapper 注解 | 补上 @Mapper | pass |
| NotificationEventRouter.java | userId 从 JSON 反序列化为 String, 强转 Number 崩溃 | 改为 instanceof pattern matching | pass |
| 4x application.yml | RocketMQ NameServer 用 localhost 无法路由到 Docker Broker | 改为宿主机真实 IP | pass |
| docker-compose.yml | Broker 注册到 NameServer 的 IP 是容器内部 IP | 配置 brokerIP1 为宿主机真实 IP | pass |
| V4__seed...sql | 缺少 7 个通知模板 | 创建迁移脚本补全 17 个模板 | pass |

## 潜在问题
- [warning] antd message 静态函数 console warning (不影响功能)
- [info] RocketMQ namesrv 地址硬编码为宿主机 IP, 换网络环境需更新
