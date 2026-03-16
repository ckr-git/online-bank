CREATE TABLE t_admin_permission (
    id BIGINT PRIMARY KEY,
    perm_code VARCHAR(100) NOT NULL,
    perm_name VARCHAR(100) NOT NULL,
    resource_type VARCHAR(50),
    description VARCHAR(500),
    deleted SMALLINT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE t_admin_permission IS '管理员权限表';

CREATE UNIQUE INDEX idx_admin_perm_code ON t_admin_permission(perm_code);

INSERT INTO t_admin_permission (id, perm_code, perm_name, resource_type, description) VALUES
(1, 'workflow:approve', '审批操作', 'workflow', '审批/拒绝工单'),
(2, 'workflow:view', '查看工单', 'workflow', '查看待办/已办工单'),
(3, 'customer:view', '查看客户', 'customer', '查看客户列表和详情'),
(4, 'customer:manage', '管理客户', 'customer', '冻结/解冻客户账户'),
(5, 'audit:view', '查看审计日志', 'audit', '查看操作审计记录'),
(6, 'system:config', '系统配置', 'system', '修改系统参数'),
(7, 'risk:view', '查看风控', 'risk', '查看风险预警'),
(8, 'risk:manage', '管理风控', 'risk', '管理风控规则和黑名单'),
(9, 'report:view', '查看报表', 'report', '查看运营报表');
