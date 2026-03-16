# 系统完善文档

## 项目: Online Bank System
## 日期: 2026-03-16

## 一、缺失功能（应有但未实现）

| 功能 | 来源 | 影响 | 建议优先级 |
|------|------|------|-----------|
| 无 | - | - | - |

所有计划中的 16 个 Step 均已实现代码，无缺失功能。

## 二、不完整功能（已实现但有缺陷）

| 功能 | 现状 | 缺陷 | 修复建议 |
|------|------|------|---------|
| Docker部署 | 仅bank-auth镜像已重建 | 其余7个后端服务镜像为旧版本，不含Tier 1-3新增代码 | `docker-compose build` 重建所有服务镜像 |
| 管理后台API | 网关返回404 | 网关Docker镜像不含新路由(reporting/workflow等) | 重建bank-gateway镜像 |
| Flyway迁移 | bank-auth V3冲突已修复(→V7-V10) | Docker容器中的其他服务迁移可能存在类似问题 | 重建所有镜像后验证Flyway执行日志 |
| antd message | 使用静态方法 | 控制台Warning: Static function call | 改用App.useApp()钩子获取message实例 |

## 三、跳过项汇总

| 测试点 | 跳过原因 | 是否需要用户处理 |
|--------|---------|----------------|
| 实际转账操作 | 新注册用户无账户和余额 | 否(需种子数据) |
| Dashboard图表数据 | 报表服务API无法通过旧版网关访问 | 是(需 docker-compose build) |
| 审批流程操作 | 工作流服务API无法通过旧版网关访问 | 是(需 docker-compose build) |
| 报表页面数据 | 报表服务Docker镜像未构建 | 是(需 docker-compose build bank-reporting) |
| 审计日志查询 | 审计事件表在Docker容器DB中未创建 | 是(需重建bank-account镜像) |

## 四、改进建议（非阻塞，提升质量）

| 类别 | 建议 | 理由 |
|------|------|------|
| 部署 | 执行 `docker-compose build && docker-compose up -d` 重建所有服务 | 当前Docker镜像为开发早期版本，不含Tier 1-3代码 |
| 部署 | 构建后验证所有Flyway迁移执行成功 | 确保所有40张表正确创建 |
| 体验 | 添加种子数据(测试账户、交易记录) | 新用户看到全空页面体验差 |
| 体验 | antd message改为App.useApp()方式 | 消除控制台Warning |
| 安全 | Admin登录页应使用独立的admin request实例(admin_token) | 当前admin API使用用户token key可能导致权限混淆 |
| 可访问性 | 所有列表页添加PageSkeleton组件 | 已创建组件但未集成到列表页 |
